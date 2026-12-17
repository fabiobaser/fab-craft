"""The Stamp Mill (GeckoLib): the smallest machine, with one stamp column. Fab Core's own renderer draws the bone
`stamp` once per stamp column and moves `frame_input` along (see mods/fab-core/docs/DESIGN.md).

    python -I stamp_mill.py <out.bbmodel> [<texture.png>]

Layout as a player standing in front of the machine sees it (front facing north, so the left is east), y from the
bottom:

    y4  [R][S][R]   roof
    y3  [K][=][R]   K = Create rotation input, = cam shaft
    y2  [R][S][R]   S = stamp
    y1  [R][S][C]   C = controller (model origin)
    y0  [R][M][R]   M = trough

The origin is the controller block: x -8..8, y 0..16, z -8..8. The stamps lie east of it (+x), so the machine spans
x -8..40, y -16..64, z -8..8. The model is built with the stamps to the west and mirrored at the end (mirror_x), which
keeps the numbers below simple.
The cam shaft lies on the block centre line of y3 (y 40, z 0), where a Create shaft attached to K turns.
"""
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from bbmodel import Model, Texture, hexc, shade  # noqa: E402

NAME = 'stamp_mill'

# ---------------------------------------------------------------- texture (128 x 128, named regions)
t = Texture(128, 128, seed=11)


def grain(name, x0, y0, w, h, cols, dark, vertical):
    """Rough-hewn timber: long streaks along the grain, a few knots, darker edges across the grain."""
    t.region(name, x0, y0, w, h)
    along, across = (h, w) if vertical else (w, h)
    for a in range(across):
        base = t.pick(cols)
        for b in range(along):
            c = base
            if t.rnd.random() < 0.18:
                c = shade(c, 0.9)
            if (a + b // 7) % 5 == 0:
                c = shade(c, 0.86)  # grain line
            if t.rnd.random() < 0.006:
                c = dark  # knot
            x, y = (a, b) if vertical else (b, a)
            t.put(x0 + x, y0 + y, c)


wood = [hexc(c) for c in ('#7a5634', '#6f4d2d', '#80593a', '#74512f')]
grain('wood_v', 0, 0, 16, 96, wood, hexc('#3e2a17'), vertical=True)
grain('wood_h', 16, 0, 80, 16, wood, hexc('#3e2a17'), vertical=False)
t.bricks('stone', 16, 16, 48, 48, [hexc(c) for c in ('#8c8781', '#827d77', '#79746e', '#918c85')], hexc('#4f4a45'),
         bh=8, bw=16)
t.cobble('cobble', 64, 16, 48, 32, [hexc(c) for c in ('#7a756f', '#6e6963', '#857f78', '#65605a')], hexc('#585350'))
t.planks('roof', 64, 48, 48, 16, [hexc('#6b4a2b'), hexc('#5f4126'), hexc('#664629')], hexc('#33220f'))
t.noise('iron', 96, 0, 32, 16, [hexc('#4a4d52'), hexc('#45484c'), hexc('#505357')], 0.06,
        [hexc('#6b4a33'), hexc('#5a3e2b')])
t.noise('ore', 112, 16, 16, 16, [hexc('#6e6a66'), hexc('#7d7873'), hexc('#5f5b57')], 0.15,
        [hexc('#a8735a'), hexc('#c9a061'), hexc('#8f8f8f')])
t.noise('dark', 112, 32, 16, 16, [hexc('#1a1817'), hexc('#211e1c'), hexc('#161413')])
t.metal_band('band', 16, 64, 48, 4)
t.noise('end_grain', 112, 48, 16, 16, [hexc('#8a6744'), hexc('#7d5c3b')], 0.1, [hexc('#5e4228')])
for r in (2, 5):  # rings on the end grain
    for x in range(16):
        for y in range(16):
            if abs(max(abs(x - 7.5), abs(y - 7.5)) - r) < 0.5:
                t.put(112 + x, 48 + y, hexc('#5e4228'))

# ---------------------------------------------------------------- model
m = Model(NAME, t, fmt='geckolib')
c, g = m.cube, m.group
POST = {'side': 'wood_v', 'up': 'end_grain', 'down': 'end_grain'}
BEAM_X = {'side': 'wood_h', 'east': 'end_grain', 'west': 'end_grain'}
LOG_X = {'side': 'wood_h', 'east': 'end_grain', 'west': 'end_grain'}

SHAFT_Y, SHAFT_R = 40, 2       # cam shaft centre and half thickness
LIFT = 5                       # how far the cam lifts a stamp (pixels)


def shaft(name, x0, x1):
    """An octagonal log along x: a square and the same square turned by 45 degrees."""
    r = SHAFT_R
    return [c(f'{name}_a', [x0, SHAFT_Y - r, -r], [x1, SHAFT_Y + r, r], LOG_X),
            c(f'{name}_b', [x0 + 0.01, SHAFT_Y - r, -r], [x1 - 0.01, SHAFT_Y + r, r], LOG_X,
              origin=[(x0 + x1) / 2, SHAFT_Y, 0], rotation=[45, 0, 0])]


def frame(name, cx, outer_plus):
    """A frame column centred on x = cx: stone pier closing the trough, front and back posts, braces, guide beams
    and roof. outer_plus: the braces go on the +x side (before mirroring), away from the stamps."""
    out = 1 if outer_plus else -1
    cubes = [
        c(f'{name}_pier', [cx - 7, -16, -8], [cx + 7, 0, 8], {'side': 'stone', 'up': 'cobble', 'down': 'cobble'}),
        c(f'{name}_post_front', [cx - 2.5, 0, -7.5], [cx + 2.5, 62, -2.5], POST),
        c(f'{name}_post_back', [cx - 2.5, 0, 2.5], [cx + 2.5, 62, 7.5], POST),
        c(f'{name}_sill', [cx - 7, 0, -8], [cx + 7, 3, 8], {'side': 'wood_h', 'up': 'wood_h'}),
        c(f'{name}_tie_low', [cx - 2, 20, -2.5], [cx + 2, 24, 2.5], BEAM_X),
        c(f'{name}_tie_high', [cx - 2, 50, -2.5], [cx + 2, 54, 2.5], BEAM_X),
        # outer braces from the sill up to the posts
        c(f'{name}_brace_front', [cx + out * 4, 2, -7], [cx + out * 6, 22, -3], POST,
          origin=[cx + out * 5, 12, -5], rotation=[0, 0, out * 22.5]),
        c(f'{name}_brace_back', [cx + out * 4, 2, 3], [cx + out * 6, 22, 7], POST,
          origin=[cx + out * 5, 12, 5], rotation=[0, 0, out * 22.5]),
        # guide beams and roof, as wide as the frame column, joining those of the stamp columns
        c(f'{name}_guide_low_front', [cx - 8, 20, -8], [cx + 8, 24, -6.5], BEAM_X),
        c(f'{name}_guide_low_back', [cx - 8, 20, -1.8], [cx + 8, 24, 0], BEAM_X),
        c(f'{name}_guide_high_front', [cx - 8, 50, -8], [cx + 8, 54, -6.5], BEAM_X),
        c(f'{name}_guide_high_back', [cx - 8, 50, -1.8], [cx + 8, 54, 0], BEAM_X),
        c(f'{name}_roof', [cx - 8.5, 62, -9], [cx + 8.5, 64, 9], {'side': 'roof', 'up': 'roof', 'down': 'roof'}),
        # bearing block of the cam shaft
        c(f'{name}_bearing', [cx - 4, SHAFT_Y - 5, -5], [cx + 4, SHAFT_Y + 5, 5], {'side': 'wood_h', 'up': 'wood_h'}),
        c(f'{name}_bearing_band', [cx - 4.3, SHAFT_Y - 1, -5.3], [cx + 4.3, SHAFT_Y + 1, 5.3], 'band'),
    ]
    return cubes


# Controller frame (west end of the machine). A wooden feed box at the front of y1 shows where items go in and out.
shaft_ctrl = g('shaft_controller', [0, SHAFT_Y, 0], shaft('shaft_controller', -8, 4))
frame_ctrl = g('frame_controller', [0, -16, 0], frame('controller', 0, True) + [
    c('feed_box', [-6, 3, -8], [6, 13, -4], {'side': 'wood_h', 'up': 'dark'}),
    c('feed_box_opening', [-4.5, 12.95, -7], [4.5, 13.05, -5], 'dark'),
    c('feed_box_band', [-6.3, 9, -8.3], [6.3, 10.5, -3.7], 'band'),
    shaft_ctrl,
])

# The stamp column (x -24..-8). Static parts, the turning cam and the moving stamp.
SX = -16
cam_lobe = c('cam_lobe', [SX - 1.5, SHAFT_Y, -1.5], [SX + 1.5, 48, 1.5], 'iron')
cam = g('cam', [SX, SHAFT_Y, 0], shaft('cam_shaft', -24, -8) + [cam_lobe])
stem = g('stem', [SX, -11, -4], [
    c('stamp_head', [SX - 3, -11, -7], [SX + 3, -5, -1], 'iron'),
    c('stamp_head_band', [SX - 3.3, -7, -7.3], [SX + 3.3, -6, -0.7], 'band'),
    c('stamp_stem', [SX - 2, -5, -6], [SX + 2, 57, -2.2], POST),
    c('tappet', [SX - 2.5, 43, -6.5], [SX + 2.5, 45.5, 1], {'side': 'wood_h', 'up': 'wood_h', 'down': 'iron'}),
])
stamp = g('stamp', [SX, -16, 0], [
    c('trough_floor', [-24, -16, -8], [-8, -11, 8], {'side': 'stone', 'up': 'ore', 'down': 'cobble'}),
    c('trough_front', [-24, -11, -8], [-8, -4, -7.3], {'side': 'stone', 'up': 'cobble'}),
    c('trough_back', [-24, -11, -0.6], [-8, -2, 8], {'side': 'stone', 'up': 'cobble'}),
    c('ore_bed', [-24, -11, -7.3], [-8, -10.2, -0.6], 'ore'),
    c('guide_low_front', [-24, 20, -8], [-8, 24, -6.5], BEAM_X),
    c('guide_low_back', [-24, 20, -1.8], [-8, 24, 0], BEAM_X),
    c('guide_high_front', [-24, 50, -8], [-8, 54, -6.5], BEAM_X),
    c('guide_high_back', [-24, 50, -1.8], [-8, 54, 0], BEAM_X),
    c('roof', [-24, 62, -9], [-8, 64, 9], {'side': 'roof', 'up': 'roof', 'down': 'roof'}),
    c('rafter', [-24, 58, 4], [-8, 62, 7], BEAM_X),
    cam,
    stem,
])

# Input frame (east end of the machine): the Create input K at y3. A Create shaft attached from the east turns the
# cam shaft.
shaft_in = g('shaft_input', [-32, SHAFT_Y, 0], shaft('shaft_input', -40, -24))
frame_in = g('frame_input', [-32, -16, 0], frame('input', -32, False) + [
    c('input_collar', [-40, SHAFT_Y - 4, -4], [-38, SHAFT_Y + 4, 4], 'iron'),
    shaft_in,
])

m.root(NAME, [frame_ctrl, stamp, frame_in])



def mirror_x(model):
    """Mirrors the whole model at x = 0 (east and west swap). Only for geometry built before the animations: their
    rotations about x and positions along y stay the same."""
    for e in model.elements:
        f, to = e['from'], e['to']
        f[0], to[0] = -to[0], -f[0]
        e['origin'][0] = -e['origin'][0]
        if 'rotation' in e:
            e['rotation'] = [e['rotation'][0], -e['rotation'][1], -e['rotation'][2]]
        faces = e['faces']
        faces['east'], faces['west'] = faces.pop('west', None), faces.pop('east', None)
        for k in ('east', 'west'):
            if faces[k] is None:
                del faces[k]

    def walk(group):
        group['origin'][0] = -group['origin'][0]
        if 'rotation' in group:
            group['rotation'] = [group['rotation'][0], -group['rotation'][1], -group['rotation'][2]]
        for ch in group['children']:
            if isinstance(ch, dict):
                walk(ch)
    for grp in model.outliner:
        walk(grp)


# ---------------------------------------------------------------- animations
# One turn of the cam shaft. The renderer sets the shaft angle from the Create speed and samples the stamp's lift
# from this animation at the cam angle, so `working` describes exactly one revolution (1 s here).
k = m.kf
# The cam lobe points up at t = 0.4 (rotation 0), lifting the tappet from t = 0.15; then it slips off and the stamp
# falls.
spin = [k('rotation', 0, -144, 0, 0), k('rotation', 1.0, 216, 0, 0)]
spin_shaft = [k('rotation', 0, 0, 0, 0), k('rotation', 1.0, 360, 0, 0)]
m.animation(f'animation.{NAME}.idle', 1.0, [])
m.animation(f'animation.{NAME}.working', 1.0, [
    (cam, spin),
    (shaft_ctrl, spin_shaft),
    (shaft_in, spin_shaft),
    (stem, [k('position', 0, 0, 0, 0), k('position', 0.15, 0, 0, 0, 'catmullrom'),
            k('position', 0.4, 0, LIFT, 0, 'catmullrom'), k('position', 0.46, 0, 0, 0),
            k('position', 0.5, 0, 0.6, 0), k('position', 0.54, 0, 0, 0), k('position', 1.0, 0, 0, 0)]),
])

mirror_x(m)
print(m.save(sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else None), 'cubes')
