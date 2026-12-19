"""Replaces the Wooden Sluice's hand lever with a crank drive worked by the Create shaft behind the tub.

The shaft (input block, z 24..40, centre x 0 y 8) continues into the model through a bearing on the tub's south
wall and ends in a crank disc. A pin on the disc drives a connecting rod, whose other end is pinned to an arm on
the cradle, so one turn of the shaft rocks the cradle once to each side.

It was applied once to the Blockbench model with the hand lever; run on the current model it fails (no lever).

    python -I sluice_drive.py <in.bbmodel> <out.bbmodel>
"""
import json
import math
import random
import sys
import uuid as uuidlib

rng = random.Random(7)


def uid():
    return str(uuidlib.UUID(int=rng.getrandbits(128)))


# texture regions (128 x 64): (u0, v0, u1, v1)
REG = {
    'wood': (0, 0, 32, 32),        # light planks
    'dark': (32, 0, 64, 32),       # dark wood
    'iron': (96, 0, 112, 16),
    'band': (64, 16, 96, 24),
}


def face_uv(region, w, h):
    u0, v0, u1, v1 = REG[region]
    w, h = max(w, 0.1), max(h, 0.1)
    u = u0 + rng.random() * max(0, (u1 - u0) - w)
    v = v0 + rng.random() * max(0, (v1 - v0) - h)
    u, v = round(u), round(v)
    return [u, v, round(u + w, 3), round(v + h, 3)]


def cube(name, frm, to, region, rotation=None, origin=None):
    dx, dy, dz = (to[i] - frm[i] for i in range(3))
    sizes = {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}
    e = {
        'name': name, 'box_uv': False, 'render_order': 'default', 'locked': False, 'export': True, 'scope': 0,
        'allow_mirror_modeling': True, 'from': frm, 'to': to, 'autouv': 0, 'color': 2,
        'origin': origin or [round((frm[i] + to[i]) / 2, 3) for i in range(3)],
        'faces': {f: {'uv': face_uv(region, *s), 'texture': 0} for f, s in sizes.items()},
        'type': 'cube', 'uuid': uid(),
    }
    if rotation:
        e['rotation'] = rotation
    return e


def group(name, origin):
    return {'name': name, 'uuid': uid(), 'export': True, 'locked': False, 'scope': 0, 'selected': False,
            'visibility': True, '_static': {'properties': {}, 'temp_data': {}}, 'origin': origin,
            'rotation': [0, 0, 0], 'color': 0, 'children': [], 'reset': False, 'shade': True, 'mirror_uv': False,
            'autouv': 0, 'isOpen': True, 'primary_selected': False}


# --- geometry --------------------------------------------------------------------------------------------------
C = (0.0, 8.0)          # shaft axis (x, y)
R = 0.75                # crank radius
P = (0.0, 1.0)          # cradle pivot (x, y), the cradle group's origin
PIN0 = (C[0], C[1] + R)  # crank pin at rest: on top, so the cradle is level at rest and rocks evenly
LUG = (-5.8, 8.0)       # rod end on the cradle arm, at rest
L = math.dist(LUG, PIN0)
ROD_REST = math.degrees(math.atan2(PIN0[1] - LUG[1], PIN0[0] - LUG[0]))  # rod's slope at rest
DISC_Z = (20.1, 21.1)
ROD_Z = (19.2, 20.0)
PIN_Z = 18.9

drive_frame = [  # static, on the tub's south wall
    cube('bearing_post', [-1.5, 3.5, 23], [1.5, 5, 23.9], 'dark'),
    cube('bearing', [-2.5, 5.5, 22.6], [2.5, 10.5, 23.9], 'wood'),
    cube('bearing_cap', [-2.7, 9.8, 22.4], [2.7, 10.8, 23.95], 'band'),
]
crankshaft = [
    cube('shaft', [-2, 6, DISC_Z[1]], [2, 10, 24], 'band'),
    cube('disc_a', [-3.2, 4.8, DISC_Z[0]], [3.2, 11.2, DISC_Z[1]], 'dark'),
    cube('disc_b', [-2.83, 5.17, DISC_Z[0] + 0.01], [2.83, 10.83, DISC_Z[1] - 0.01], 'dark',
         rotation=[0, 0, 45], origin=[0, 8, (DISC_Z[0] + DISC_Z[1]) / 2]),
    cube('crank_pin', [PIN0[0] - 0.6, PIN0[1] - 0.6, PIN_Z], [PIN0[0] + 0.6, PIN0[1] + 0.6, DISC_Z[0]], 'iron'),
]
conrod = [
    cube('rod', [PIN0[0] - L - 0.6, PIN0[1] - 0.5, ROD_Z[0]], [PIN0[0] + 0.8, PIN0[1] + 0.5, ROD_Z[1]], 'dark'),
    cube('rod_pin', [PIN0[0] - L - 0.4, PIN0[1] - 0.4, PIN_Z], [PIN0[0] - L + 0.4, PIN0[1] + 0.4, ROD_Z[1] + 0.9], 'iron'),
]
drive_arm = [  # part of the cradle
    cube('arm', [-6.6, 4.6, ROD_Z[1]], [-5.0, 10.6, ROD_Z[1] + 0.8], 'dark'),
    cube('arm_brace', [-5.4, 5, 16.5], [-4, 6.5, ROD_Z[1]], 'dark'),
]


# --- motion ------------------------------------------------------------------------------------------------------
def rot(v, a):
    return (v[0] * math.cos(a) - v[1] * math.sin(a), v[0] * math.sin(a) + v[1] * math.cos(a))


def solve(theta):
    """Crank turned by theta (three.js z, +x towards +y): cradle angle phi, pin offset, rod angle."""
    off = rot((PIN0[0] - C[0], PIN0[1] - C[1]), theta)
    pin = (C[0] + off[0], C[1] + off[1])
    rel = (LUG[0] - P[0], LUG[1] - P[1])

    def err(phi):
        r = rot(rel, phi)
        return math.dist((P[0] + r[0], P[1] + r[1]), pin) - L

    phi = min((k / 4000 for k in range(-1200, 1201)), key=lambda p: abs(err(p)))
    r = rot(rel, phi)
    lug = (P[0] + r[0], P[1] + r[1])
    alpha = math.atan2(lug[1] - pin[1], lug[0] - pin[0]) - math.atan2(LUG[1] - PIN0[1], LUG[0] - PIN0[0])
    alpha = (alpha + math.pi) % (2 * math.pi) - math.pi
    return phi, (pin[0] - PIN0[0], pin[1] - PIN0[1]), alpha


def kf(channel, t, x, y, z, interp='linear'):
    f = lambda v: str(round(v, 3) + 0.0)
    return {'channel': channel, 'data_points': [{'x': f(x), 'y': f(y), 'z': f(z)}], 'uuid': uid(), 'time': t,
            'color': -1, 'interpolation': interp}


def main(src, dst):
    m = json.load(open(src, encoding='utf-8'))
    groups = {g['name']: g for g in m['groups']}
    els = {e['name']: e for e in m['elements']}

    # remove the hand lever
    handle = groups['handle']
    gone = {e['uuid'] for e in m['elements'] if e['name'] in ('bracket', 'handle_bar', 'grip')}
    m['elements'] = [e for e in m['elements'] if e['uuid'] not in gone]
    m['groups'] = [g for g in m['groups'] if g['uuid'] != handle['uuid']]

    def strip(node):
        node['children'] = [c for c in node['children']
                            if not (isinstance(c, str) and c in gone)
                            and not (isinstance(c, dict) and c['uuid'] == handle['uuid'])]
        for c in node['children']:
            if isinstance(c, dict):
                strip(c)
    for n in m['outliner']:
        strip(n)
    for a in m['animations']:
        a['animators'].pop(handle['uuid'], None)

    def find(node, gid):
        if isinstance(node, dict):
            if node['uuid'] == gid:
                return node
            for c in node['children']:
                r = find(c, gid)
                if r:
                    return r

    root = m['outliner'][0]
    cradle_node = find(root, groups['cradle']['uuid'])

    def add_group(parent_node, name, origin, cubes, rotation=(0, 0, 0)):
        g = group(name, origin)
        g['rotation'] = list(rotation)
        m['groups'].append(g)
        m['elements'].extend(cubes)
        node = {'uuid': g['uuid'], 'isOpen': True, 'children': [e['uuid'] for e in cubes]}
        parent_node['children'].append(node)
        return g, node

    _, frame_node = add_group(root, 'drive_frame', [0, 8, 23], drive_frame)
    g_shaft, _ = add_group(root, 'crankshaft', [C[0], C[1], 22], crankshaft)
    g_rod, _ = add_group(root, 'conrod', [PIN0[0], PIN0[1], ROD_Z[0]], conrod, (0, 0, round(ROD_REST, 3)))
    add_group(cradle_node, 'drive_arm', [LUG[0], LUG[1], ROD_Z[1]], drive_arm)

    # working: one turn of the crank per second
    work = next(a for a in m['animations'] if a['name'].endswith('.working'))
    steps = 20
    shaft_k, rod_k, cradle_k = [], [], []
    max_phi = 0
    for i in range(steps + 1):
        t = round(i / steps, 3)
        theta = 2 * math.pi * i / steps
        phi, d, alpha = solve(theta)
        max_phi = max(max_phi, abs(phi))
        shaft_k.append(kf('rotation', t, 0, 0, math.degrees(theta)))
        rod_k.append(kf('position', t, -d[0], d[1], 0))   # Blockbench negates animation x positions
        rod_k.append(kf('rotation', t, 0, 0, math.degrees(alpha)))
        cradle_k.append(kf('rotation', t, 0, 0, math.degrees(phi)))
    work['animators'][g_shaft['uuid']] = {'name': 'crankshaft', 'type': 'bone', 'rotation_global': False,
                                          'quaternion_interpolation': False, 'keyframes': shaft_k}
    work['animators'][g_rod['uuid']] = {'name': 'conrod', 'type': 'bone', 'rotation_global': False,
                                        'quaternion_interpolation': False, 'keyframes': rod_k}
    work['animators'][groups['cradle']['uuid']]['keyframes'] = cradle_k
    # a jump as a step keyframe is exported wrongly by Blockbench (the keyframe before it is dropped): bit_2's jump
    # back to the top already has a linear keyframe 0.01 s before it, so make the jump itself linear
    for v in work['animators'].values():
        for k in v.get('keyframes', []):
            if k['interpolation'] == 'step' and k['time'] > 0:
                k['interpolation'] = 'linear'
    json.dump(m, open(dst, 'w', encoding='utf-8'), separators=(',', ':'))
    print('rod length', round(L, 2), 'max cradle angle', round(math.degrees(max_phi), 1))


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2])
