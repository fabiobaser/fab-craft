"""Export a Java Block/Item Blockbench project (.bbmodel) as a Java block model, without Blockbench: the model
(<name>.json) and the embedded texture (<name>.png).

    python -I javaexport.py <model.bbmodel> <out folder>

Supports what bbmodel.py writes with fmt='java_block': one texture, cubes with per-face UV (no box UV), a rotation
about one axis in steps of 22.5 degrees (-45 ... 45). Groups are flattened (Java block models have no bones).

- The texture is referred to as "<namespace>:<folder>/<name>" (from the project's texture), also as the particle.
- UVs are scaled from texture pixels to 0..16.
- Faces that lie on the block's boundary (0 or 16) of an unrotated cube inside the block get a cullface of that side.
- A cube with light_emission > 0 glows: NeoForge's "neoforge_data" with that block and sky light, and shade off.
- The parent is block/block, so the item uses the default block display (gui, hand, ground).
"""
import base64
import json
import os
import sys

ANGLES = (-45, -22.5, 0, 22.5, 45)
AXES = 'xyz'
SIDES = {('north', 2, 0): 'north', ('south', 2, 16): 'south', ('west', 0, 0): 'west', ('east', 0, 16): 'east',
         ('down', 1, 0): 'down', ('up', 1, 16): 'up'}


def num(v):
    v = float(v)
    r = round(v, 4)
    return int(r) if r == int(r) else r


def vec(v):
    return [num(x) for x in v]


def element(e, scale_u, scale_v):
    frm, to = e['from'], e['to']
    out = {'name': e['name'], 'from': vec(frm), 'to': vec(to)}
    rot = e.get('rotation') or [0, 0, 0]
    axes = [i for i in range(3) if rot[i]]
    if len(axes) > 1:
        raise ValueError(f"{e['name']}: rotation about more than one axis: {rot}")
    if axes:
        a = axes[0]
        if num(rot[a]) not in ANGLES:
            raise ValueError(f"{e['name']}: angle {rot[a]} is not one of {ANGLES}")
        out['rotation'] = {'angle': num(rot[a]), 'axis': AXES[a], 'origin': vec(e['origin'])}
    glow = int(e.get('light_emission') or 0)
    if glow:
        out['shade'] = False
        out['neoforge_data'] = {'block_light': min(15, glow), 'sky_light': min(15, glow)}
    elif e.get('shade') is False:
        out['shade'] = False
    inside = all(0 <= v <= 16 for v in list(frm) + list(to))  # a part outside the cell is never hidden by a neighbour
    faces = {}
    for name in ('north', 'east', 'south', 'west', 'up', 'down'):
        f = e['faces'].get(name)
        if not f or f.get('texture') is None:
            continue
        u0, v0, u1, v1 = f['uv']
        face = {'uv': vec([u0 * scale_u, v0 * scale_v, u1 * scale_u, v1 * scale_v]), 'texture': '#0'}
        if f.get('rotation'):
            face['rotation'] = f['rotation']
        if not axes and inside:
            for (side, axis, plane), cull in SIDES.items():
                coord = frm[axis] if side in ('north', 'west', 'down') else to[axis]
                if side == name and coord == plane:
                    face['cullface'] = cull
        faces[name] = face
    out['faces'] = faces
    return out


def export(path, out_dir):
    with open(path, encoding='utf-8') as f:
        d = json.load(f)
    if d['meta'].get('model_format') != 'java_block':
        raise ValueError(f"{path}: not a Java Block/Item project ({d['meta'].get('model_format')})")
    if len(d['textures']) != 1:
        raise ValueError(f'{path}: expected one texture, found {len(d["textures"])}')
    tex = d['textures'][0]
    tw, th = tex.get('uv_width', tex['width']), tex.get('uv_height', tex['height'])
    name = d['name']
    tex_name = tex['name'][:-4] if tex['name'].endswith('.png') else tex['name']
    ref = f"{tex['namespace']}:{tex['folder']}/{tex_name}"
    model = {
        'parent': 'block/block',
        'textures': {'0': ref, 'particle': ref},
        'elements': [element(e, 16 / tw, 16 / th) for e in d['elements']],
    }
    os.makedirs(out_dir, exist_ok=True)
    with open(os.path.join(out_dir, f'{name}.json'), 'w', encoding='utf-8', newline='\n') as f:
        json.dump(model, f, indent=1)
        f.write('\n')
    src = tex['source']
    with open(os.path.join(out_dir, f'{tex_name}.png'), 'wb') as f:
        f.write(base64.b64decode(src.split(',', 1)[1]))
    return model


def check(model):
    """Problems of a Java block model: coordinates outside -16..32, UVs outside 0..16, angles not allowed."""
    problems = []
    for e in model['elements']:
        for v in e['from'] + e['to']:
            if not -16 <= v <= 32:
                problems.append(f"{e.get('name')}: coordinate {v} outside -16..32")
        if any(e['from'][i] > e['to'][i] for i in range(3)):
            problems.append(f"{e.get('name')}: from > to")
        r = e.get('rotation')
        if r and (r['angle'] not in ANGLES or r['axis'] not in AXES):
            problems.append(f"{e.get('name')}: rotation {r}")
        for fn, f in e['faces'].items():
            if any(not 0 <= v <= 16 for v in f['uv']):
                problems.append(f"{e.get('name')}.{fn}: uv {f['uv']} outside 0..16")
    return problems


if __name__ == '__main__':
    m = export(sys.argv[1], sys.argv[2])
    for p in check(m):
        print('problem:', p)
    print(len(m['elements']), 'elements')
