"""Export a GeckoLib Blockbench project (.bbmodel) the way Blockbench's GeckoLib plugin does, without Blockbench:
the model (<name>.geo.json), the animations (<name>.animation.json) and the embedded texture (<name>.png).

    python -I geoexport.py <model.bbmodel> <out folder>

Writes <out>/<name>.geo.json, <out>/<name>.animation.json and <out>/<name>.png. Checked against Blockbench exports of
the Clay Kiln, Crude Blast Furnace and Stamp Mill (scripts/geoexport_check.py). Supports what bbmodel.py writes:
cubes with per-face UV (no box UV), cube and bone rotations, keyframes with linear and catmullrom interpolation.
Step keyframes other than a single keyframe are not supported (Blockbench writes them with pre/post values).

Bedrock's x axis is mirrored against Blockbench's: a cube's origin x becomes -(from.x + size.x), pivots -x, rotations
[-x, -y, z]; animation positions [-x, y, z] and rotations [-x, -y, z]; up and down faces have their UV flipped.
"""
import base64
import json
import os
import sys


def num(v):
    v = float(v)
    r = round(v, 4)
    return int(r) if r == int(r) else r


def vec(v):
    return [num(x) for x in v]


def face_uv(name, f):
    u0, v0, u1, v1 = f['uv']
    if name in ('up', 'down'):
        return {'uv': vec([u1, v1]), 'uv_size': vec([u0 - u1, v0 - v1])}
    return {'uv': vec([u0, v0]), 'uv_size': vec([u1 - u0, v1 - v0])}


def cube_json(e):
    frm, to = e['from'], e['to']
    size = [to[i] - frm[i] for i in range(3)]
    c = {'origin': vec([-(frm[0] + size[0]), frm[1], frm[2]]), 'size': vec(size)}
    rot = e.get('rotation')
    if rot and any(rot):
        o = e['origin']
        c['pivot'] = vec([-o[0], o[1], o[2]])
        c['rotation'] = vec([-rot[0], -rot[1], rot[2]])
    if e.get('inflate'):
        c['inflate'] = num(e['inflate'])
    uv = {}
    for fname in ('north', 'east', 'south', 'west', 'up', 'down'):
        f = e['faces'].get(fname)
        if f and f.get('texture') is not None:
            uv[fname] = face_uv(fname, f)
    c['uv'] = uv
    return c


def bones(outliner, elements, parent=None, out=None, groups=None):
    """Blockbench 4 keeps a group's fields in the outliner; Blockbench 5 keeps them in a list 'groups' and the
    outliner holds only uuid and children."""
    out = [] if out is None else out
    groups = groups or {}
    by_uuid = {e['uuid']: e for e in elements}
    for node in outliner:
        if not isinstance(node, dict):
            continue
        g = {**groups.get(node['uuid'], {}), **node}
        if g.get('export') is False:
            continue
        b = {'name': g['name']}
        if parent:
            b['parent'] = parent
        b['pivot'] = vec([-g['origin'][0], g['origin'][1], g['origin'][2]])
        rot = g.get('rotation')
        if rot and any(rot):
            b['rotation'] = vec([-rot[0], -rot[1], rot[2]])
        cubes = [cube_json(by_uuid[c]) for c in g['children'] if isinstance(c, str) and c in by_uuid]
        if cubes:
            b['cubes'] = cubes
        out.append(b)
        bones([c for c in g['children'] if isinstance(c, dict)], elements, g['name'], out, groups)
    return out


def bounds(elements):
    lo = [min(e['from'][i] for e in elements) for i in range(3)]
    hi = [max(e['to'][i] for e in elements) for i in range(3)]
    width = max(hi[0] - lo[0], hi[2] - lo[2]) / 16
    height = (hi[1] - lo[1]) / 16
    return width, height, (lo[1] + hi[1]) / 32


def geo(model):
    w, h, cy = bounds(model['elements'])
    res = model['resolution']
    return {
        'format_version': '1.12.0',
        'minecraft:geometry': [{
            'description': {
                'identifier': 'geometry.' + model.get('model_identifier', model['name']),
                'texture_width': res['width'], 'texture_height': res['height'],
                'visible_bounds_width': num(int(w) + 2), 'visible_bounds_height': num(int(h) + 1.5),
                'visible_bounds_offset': [0, num(cy), 0],
            },
            'bones': bones(model['outliner'], model['elements'],
                           groups={g['uuid']: g for g in model.get('groups', [])}),
        }],
    }


def key(t):
    s = repr(round(float(t), 4))
    return s if '.' in s else s + '.0'


def channel_json(name, frames):
    def value(k):
        p = k['data_points'][0]
        x, y, z = (float(p[a]) for a in 'xyz')
        if name == 'rotation':
            return vec([-x, -y, z])
        if name == 'position':
            return vec([-x, y, z])
        return vec([x, y, z])

    frames = sorted(frames, key=lambda k: k['time'])
    if len(frames) == 1 and frames[0]['time'] == 0:
        return {'vector': value(frames[0])}
    out = {}
    prev = None
    for k in frames:
        interp = k.get('interpolation', 'linear')
        if interp == 'catmullrom':
            v = {'post': {'vector': value(k)}, 'lerp_mode': 'catmullrom'}
            if prev == 'linear':  # Blockbench adds 'pre' where a smooth stretch follows a linear one
                v = {'pre': {'vector': value(k)}, **v}
            out[key(k['time'])] = v
        elif interp == 'linear':
            out[key(k['time'])] = {'vector': value(k)}
        else:
            raise ValueError(f'interpolation {interp} at {k["time"]} is not supported by geoexport')
        prev = interp
    return out


def animations(model):
    out = {}
    for a in model.get('animations', []):
        j = {}
        if a.get('loop') == 'loop':
            j['loop'] = True
        elif a.get('loop') == 'hold':
            j['loop'] = 'hold_on_last_frame'
        j['animation_length'] = num(a['length'])
        bones_j = {}
        for an in a.get('animators', {}).values():
            chans = {}
            for k in an.get('keyframes', []):
                chans.setdefault(k['channel'], []).append(k)
            if chans:
                bones_j[an['name']] = {c: channel_json(c, chans[c]) for c in ('rotation', 'position', 'scale') if c in chans}
        if bones_j:
            j['bones'] = bones_j
        out[a['name']] = j
    return {'format_version': '1.8.0', 'animations': out}


def dump(obj, path):
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(obj, f, indent='\t')
        f.write('\n')


def export(bbmodel, out_dir):
    with open(bbmodel, encoding='utf-8') as f:
        model = json.load(f)
    name = os.path.splitext(os.path.basename(bbmodel))[0]
    os.makedirs(out_dir, exist_ok=True)
    dump(geo(model), os.path.join(out_dir, f'{name}.geo.json'))
    if model.get('animations'):
        dump(animations(model), os.path.join(out_dir, f'{name}.animation.json'))
    src = model['textures'][0]['source']
    with open(os.path.join(out_dir, f'{name}.png'), 'wb') as f:
        f.write(base64.b64decode(src.split(',', 1)[1]))
    return name


if __name__ == '__main__':
    print(export(sys.argv[1], sys.argv[2]))
