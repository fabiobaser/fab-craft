"""First drafts of the GeckoLib models of the stage 4 (Steel) and stage 5 (Aluminium) multiblocks, as Blockbench
projects.

    python -I stage4_5_models.py <out dir>            writes <out>/<name>/<name>.bbmodel for every machine
    python -I stage4_5_models.py <out dir> <name>...  only these machines

Coordinates are Blockbench pixels in the centred GeckoLib grid: the controller block is x -8..8, y 0..16, z -8..8, the
front faces north (-z), +x is east. A machine of W x H x D blocks with the controller at the bottom of the front row in
the middle column spans x -8 - 16 * (W // 2) .. 8 + 16 * (W // 2), y 0 .. 16 * H, z -8 .. -8 + 16 * D.

Stage 4 is riveted iron of the steam era (dark iron plates, rivets, refractory bricks on the hot furnaces); stage 5 is
clean steel casing in the Mekanism Diesel Generators style, colour only for function. Every machine runs on
electricity and shows one energy port (stage 4: a cable junction box).

Each machine has the animations idle and working, built from linear and catmullrom keyframes only (plus a single step
keyframe at time 0 to hide a bone).
"""
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bbmodel import Model, Texture, hexc, shade  # noqa: E402
from stage2_3_models import flames, flicker, pulse, spin  # noqa: E402


# ================================================================ texture

def riveted(t, name, x0, y0, w, h, cols, rivet, soot=0.06):
    """Riveted iron plates of 16 x 16 texels: a dark seam, a lit top-left and shaded bottom-right edge, a row of
    rivets along each edge, some soot."""
    t.region(name, x0, y0, w, h)
    for y in range(h):
        for x in range(w):
            px, py = x % 16, y % 16
            c = hexc(cols[(x // 16 * 7 + y // 16 * 3) % len(cols)])
            if px == 15 or py == 15:
                c = shade(c, 0.62)
            elif px == 0 or py == 0:
                c = shade(c, 1.16)
            elif px == 14 or py == 14:
                c = shade(c, 0.82)
            elif ((py in (2, 12) and px % 4 == 2) or (px in (2, 12) and py % 4 == 2)) and 1 < px < 14 and 1 < py < 14:
                c = hexc(rivet)
            elif ((py in (3, 13) and px % 4 == 2) or (px in (3, 13) and py % 4 == 3)) and 1 < px < 14 and 1 < py < 14:
                c = shade(c, 0.78)  # rivet shadow
            else:
                c = shade(c, 0.96 + t.rnd.random() * 0.06)
                if t.rnd.random() < soot:
                    c = shade(c, 0.72)
            t.put(x0 + x, y0 + y, c)


def casing(t, name, x0, y0, w, h, cols, light, dark, seam, bolt):
    """Mekanism-like casing panels of 16 x 16 texels: plain face, lit top-left edge, shaded bottom-right edge, a dark
    seam and a bolt in each corner. No noise."""
    t.region(name, x0, y0, w, h)
    for y in range(h):
        for x in range(w):
            px, py = x % 16, y % 16
            c = hexc(cols[(x // 16 + y // 16) % len(cols)])
            if px == 15 or py == 15:
                c = hexc(seam)
            elif px == 0 or py == 0:
                c = hexc(light)
            elif px == 14 or py == 14:
                c = hexc(dark)
            elif px in (2, 12) and py in (2, 12):
                c = hexc(bolt)
            t.put(x0 + x, y0 + y, c)


def hazard(t, name, x0, y0, w, h):
    t.region(name, x0, y0, w, h)
    for y in range(h):
        for x in range(w):
            t.put(x0 + x, y0 + y, hexc('#ffc440') if ((x + y) // 3) % 2 == 0 else hexc('#2a2c30'))


def port(t, name, x0, y0, main, light, frame='#abb1b9'):
    """A 14 x 14 port marking: casing frame, a coloured square with a dark border, and a ring in the middle."""
    s = 14
    t.region(name, x0, y0, s, s)
    main, light, f = hexc(main), hexc(light), hexc(frame)
    dark = shade(main, 0.55)
    for y in range(s):
        for x in range(s):
            if x in (0, s - 1) or y in (0, s - 1):
                c = shade(f, 1.15) if x == 0 or y == 0 else shade(f, 0.7)
            elif x == 1 or y == 1 or x == s - 2 or y == s - 2:
                c = f
            elif x in (2, s - 3) or y in (2, s - 3):
                c = dark
            elif 5 <= x <= 8 and 5 <= y <= 8:
                c = light if 6 <= x <= 7 and 6 <= y <= 7 else dark
            else:
                c = main
            t.put(x0 + x, y0 + y, c)


def lamp(t, name, x0, y0, col):
    t.region(name, x0, y0, 8, 8)
    for y in range(8):
        for x in range(8):
            t.put(x0 + x, y0 + y, shade(hexc(col), 1.0 if 2 <= x <= 5 and 2 <= y <= 5 else 0.8))


def glass(t, name, x0, y0, w, h):
    t.region(name, x0, y0, w, h)
    for y in range(h):
        for x in range(w):
            c = hexc('#8fb4bf') if (x // 4 + y // 4) % 2 else hexc('#98bdc8')
            if (x - y) % 11 in (0, 1):
                c = hexc('#dceef3')
            t.put(x0 + x, y0 + y, c)


def grate(t, name, x0, y0, w, h):
    t.region(name, x0, y0, w, h)
    for y in range(h):
        for x in range(w):
            c = hexc('#5a5e64') if x % 4 == 0 or y % 4 == 0 else hexc('#1c1d20')
            if x % 4 == 0 and y % 4 == 0:
                c = hexc('#7a7f86')
            t.put(x0 + x, y0 + y, c)


def rod(t, name, x0, y0, w, h):
    """Polished steel, lit along one side, for piston rods."""
    t.region(name, x0, y0, w, h)
    cols = [hexc(c) for c in ('#e6ebf1', '#cfd5dc', '#c3c9d1', '#b3b9c1', '#a2a8b0', '#959ba3', '#868b92', '#6e7379')]
    for y in range(h):
        for x in range(w):
            t.put(x0 + x, y0 + y, cols[x % len(cols)])


def atlas(seed):
    """One 256 x 256 atlas per machine with every material of stages 4 and 5 (the five-block machines need regions of
    up to 96 texels, so 128 x 128 is too small)."""
    t = Texture(256, 256, seed=seed)
    # stage 4: dark riveted iron, refractory bricks, stone
    riveted(t, 'riveted', 0, 0, 96, 96, ('#4f4c49', '#54514d', '#4a4745', '#575350'), '#7d7873')
    t.bricks('refractory', 0, 96, 96, 96, [hexc(c) for c in ('#cfc8a8', '#c6bf9e', '#d6cfb0', '#bfb896')],
             hexc('#8f8870'), bh=8, bw=16, soot=0.18)
    t.noise('dark_iron', 192, 0, 64, 48, [hexc('#3c3a38'), hexc('#42403d'), hexc('#383634')], 0.04,
            [hexc('#5e4434'), hexc('#2a2827')])
    # stage 5: Mekanism steel, dark machine body, blue paint
    casing(t, 'steel', 96, 0, 96, 96, ('#b3b9c1', '#abb1b9'), '#ced5df', '#797d83', '#62666b', '#8d9299')
    casing(t, 'dark_steel', 192, 48, 64, 48, ('#3a3d42', '#36393e'), '#4d5157', '#2a2c30', '#222428', '#55595f')
    t.bricks('stone', 96, 96, 96, 48, [hexc(c) for c in ('#8c8781', '#827d77', '#79746e', '#918c85')],
             hexc('#4f4a45'), bh=8, bw=16)
    t.noise('concrete', 96, 144, 96, 48, [hexc('#a3a39f'), hexc('#9d9d99'), hexc('#a8a8a4')], 0.04,
            [hexc('#8a8a86'), hexc('#b4b4b0')])
    casing(t, 'blue_paint', 192, 96, 32, 64, ('#335b95',), '#3e6eb4', '#244069', '#1c3354', '#4a78bb')
    t.noise('pipe', 224, 96, 32, 64, [hexc('#9aa0a8'), hexc('#a3a9b1'), hexc('#959ba3')])
    # ports (14 x 14), lamps, piston rod
    port(t, 'port_energy', 193, 161, '#18dd87', '#27ffa1')
    port(t, 'port_fluid', 209, 161, '#6eebeb', '#148c96')
    port(t, 'port_gas', 225, 161, '#ffe65a', '#be9614')
    port(t, 'port_steam', 241, 161, '#b4b8bc', '#e4e6e8')
    lamp(t, 'lamp_green', 192, 176, '#3cff8a')
    lamp(t, 'lamp_red', 200, 176, '#ff4a3a')
    lamp(t, 'lamp_amber', 208, 176, '#ffb020')
    rod(t, 'rod', 216, 176, 8, 16)
    # bands and stripes
    t.metal_band('iron', 0, 192, 96, 4, base='#3f3d3b', light='#5c5955', dark='#2a2826', rivet='#7d7873',
                 rust='#5e4434', rust_chance=0.04)
    t.metal_band('copper', 0, 196, 96, 4, base='#c56b3f', light='#e2895a', dark='#8c4426', rivet='#f0a070',
                 rust='#b05a33', rust_chance=0.0)
    t.metal_band('steel_band', 0, 200, 96, 4, base='#8d939b', light='#ced5df', dark='#62666b', rivet='#ced5df',
                 rust_chance=0.0)
    hazard(t, 'hazard', 0, 204, 96, 8)
    t.noise('copper_sheet', 0, 212, 48, 44, [hexc('#c56b3f'), hexc('#bf6739'), hexc('#cb7144')], 0.03,
            [hexc('#e2895a')])
    t.gradient('molten', 48, 212, 48, 22, [hexc(c) for c in ('#fff0b0', '#ffc040', '#ff8a1a', '#e85a12')])
    t.gradient('glow', 48, 234, 48, 22, [hexc(c) for c in ('#ffd34d', '#ff9a1f', '#e8581a', '#b8300f', '#6a1a08')])
    # bulk materials
    t.noise('ore', 96, 192, 32, 32, [hexc('#7a4a38'), hexc('#6b4030'), hexc('#8a5640')], 0.12,
            [hexc('#5e5954'), hexc('#a06a50')])
    t.noise('coke', 128, 192, 32, 32, [hexc('#2b2b2e'), hexc('#333338'), hexc('#25252a')], 0.1, [hexc('#55555c')])
    t.noise('sinter', 160, 192, 32, 32, [hexc('#5a3a2e'), hexc('#4e3228'), hexc('#634034')], 0.08,
            [hexc('#ff8a2a'), hexc('#ffb13b')])
    t.noise('carbon', 192, 192, 32, 32, [hexc('#2a2a2c'), hexc('#303033'), hexc('#262628')], 0.05, [hexc('#45454a')])
    t.noise('aluminium', 224, 192, 32, 32, [hexc('#d9dde2'), hexc('#e3e7eb'), hexc('#ced3d9')])
    glass(t, 'glass', 96, 224, 32, 32)
    t.noise('rubber', 128, 224, 32, 32, [hexc('#1e1e1e'), hexc('#262626'), hexc('#1a1a1a')])
    grate(t, 'grate', 160, 224, 32, 32)
    t.noise('slurry', 192, 224, 32, 32, [hexc('#8a3b22'), hexc('#7e341e'), hexc('#944228')], 0.05, [hexc('#b0583a')])
    t.gradient('fire', 224, 224, 16, 16, [hexc(c) for c in ('#fff3a0', '#ffd34d', '#ff9a1f', '#e8581a', '#b8300f')])
    t.noise('steam', 240, 224, 16, 16, [hexc('#e8eaec'), hexc('#dfe2e5'), hexc('#f2f3f4')])
    t.noise('hole', 224, 240, 32, 16, [hexc('#141312'), hexc('#1a1817'), hexc('#100f0e')])
    return t


# ================================================================ helpers

def on_face(face, plane, u0, v0, u1, v1, d):
    """from/to of a slab of depth d on the face of a wall at plane. u is x (north/south) or z (east/west), v is y."""
    if face == 'north':
        return [u0, v0, plane - d], [u1, v1, plane]
    if face == 'south':
        return [u0, v0, plane], [u1, v1, plane + d]
    if face == 'west':
        return [plane - d, v0, u0], [plane, v1, u1]
    return [plane, v0, u0], [plane + d, v1, u1]


def port_panel(m, name, kind, face, plane, cu, cv, body='steel', d=1):
    """A 14 x 14 port panel (MDG port marking) standing d pixels proud of a wall."""
    frm, to = on_face(face, plane, cu - 7, cv - 7, cu + 7, cv + 7, d)
    return m.cube(name, frm, to, {'side': body, face: f'port_{kind}'})


def jbox(m, name, face, plane, cu, cv, conduit=10):
    """Stage 4 energy input: an iron cable junction box with the energy marking, and a rubber cable conduit running up
    the wall from it."""
    frm, to = on_face(face, plane, cu - 7, cv - 7, cu + 7, cv + 7, 3)
    out = [m.cube(name, frm, to, {'side': 'dark_iron', face: 'port_energy'})]
    if conduit:
        frm, to = on_face(face, plane, cu - 1, cv + 7, cu + 1, cv + 7 + conduit, 2)
        out.append(m.cube(f'{name}_cable', frm, to, 'rubber'))
    return out


def octagon(m, name, frm, to, tex, axis, angles=(45,)):
    """A box plus copies turned about its centre line along axis: an octagonal (or rounder) cylinder."""
    ctr = [(frm[i] + to[i]) / 2 for i in range(3)]
    out = [m.cube(name, frm, to, tex)]
    for a in angles:
        rot = [a if axis == 'x' else 0, a if axis == 'y' else 0, a if axis == 'z' else 0]
        out.append(m.cube(f'{name}_{a}', frm, to, tex, origin=ctr, rotation=rot))
    return out


def glint(m, bone, length, phase=0):
    """Linear flicker of a small glowing part (a tuyere eye, a peep hole)."""
    k = m.kf
    seq = (1.0, 1.25, 0.85, 1.15, 0.95, 1.0)
    n = len(seq) - 1
    frames = []
    for i, v in enumerate(seq):
        tt = round(length * i / n, 3)
        s = seq[(i + phase) % n] if 0 < i < n else 1.0
        frames.append(k('scale', tt, s, s, s))
    return bone, frames


def lamp_blink(m, bone, length):
    """A status lamp that is on most of the time and briefly dims."""
    k = m.kf
    return bone, [k('scale', 0, 1, 1, 1), k('scale', length * 0.7, 1, 1, 1), k('scale', length * 0.75, 1.4, 1.4, 1.4),
                  k('scale', length * 0.8, 1, 1, 1), k('scale', length, 1, 1, 1)]


R = 'riveted'
REF = 'refractory'


def band(main, plain='dark_iron'):
    """A band texture on the sides, a plain material on top and bottom (the band regions are only 4 texels high)."""
    return {'side': main, 'up': plain, 'down': plain}


IRON = band('iron', 'riveted')
STEEL_BAND = band('steel_band', 'dark_steel')


# ================================================================ stage 4

def jaw_crusher():
    """3 x 3 x 3. A Blake jaw crusher: two riveted cheek plates, the fixed jaw in front, the swing jaw (pitman) hung from
    the eccentric shaft at the back, two flywheels on the shaft ends, the feed hopper on top and the discharge chute
    in front of the controller."""
    name = 'jaw_crusher'
    m = Model(name, atlas(41))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], [
        c('base', [-24, 0, -8], [24, 6, 40], 'stone'),
        c('cheek_w', [-20, 6, 0], [-12, 38, 36], R),
        c('cheek_e', [12, 6, 0], [20, 38, 36], R),
        c('fixed_jaw', [-12, 16, 0], [12, 38, 4], R),
        c('fixed_jaw_band', [-12.3, 30, -0.3], [12.3, 32, 4], IRON),
        c('discharge', [-12, 6, -0.1], [12, 16, 0], 'hole'),
        c('toggle_seat', [-12, 6, 31], [12, 16, 36], R),
        c('tension_rod', [-1, 10, 36], [1, 12, 40], 'iron'),
        c('tension_spring', [-2.5, 9, 38], [2.5, 13, 40], 'dark_iron'),
        c('bearing_w', [-21, 26, 18], [-19, 34, 26], 'dark_iron'),
        c('bearing_e', [19, 26, 18], [21, 34, 26], 'dark_iron'),
        c('hopper_low', [-14, 38, 2], [14, 42, 34], R),
        c('hopper_mid', [-18, 42, -2], [18, 45, 38], R),
        c('hopper_top', [-22, 45, -6], [22, 46, 38], R),
        c('hopper_rim_n', [-22, 46, -6], [22, 48, -4], R),
        c('hopper_rim_s', [-22, 46, 36], [22, 48, 38], R),
        c('hopper_rim_w', [-22, 46, -4], [-20, 48, 36], R),
        c('hopper_rim_e', [20, 46, -4], [22, 48, 36], R),
        *[c(f'hopper_ore_{i}', [x, 46, z], [x + 20, 47, z + 20], 'ore')
          for i, (x, z) in enumerate(((-20, -4), (0, -4), (-20, 16), (0, 16)))],
        c('chute', [-9, 6, -8], [9, 7.5, 0], R),
        c('chute_w', [-10, 6, -8], [-9, 11, 0], R),
        c('chute_e', [9, 6, -8], [10, 11, 0], R),
        *jbox(m, 'energy', 'east', 20, 6, 12.5, conduit=5),
    ])
    jaw = g('jaw', [0, 30, 22], [
        c('pitman', [-11, 10, 18], [11, 38, 30], 'dark_iron'),
        c('pitman_rib', [-3, 12, 30], [3, 36, 31], R),
        c('toggle', [-8, 12, 30], [8, 14, 32], 'iron'),
    ])
    shaft = g('shaft', [0, 30, 22], [c('shaft', [-24, 28, 20], [24, 32, 24], 'iron')])
    wheels = []
    for side, x0, x1 in (('w', -24, -21), ('e', 21, 24)):
        xc = (x0 + x1) / 2
        wheels.append(g(f'flywheel_{side}', [xc, 30, 22], [
            *octagon(m, f'flywheel_{side}', [x0, 20, 12], [x1, 40, 32], 'dark_iron', 'x'),
            c(f'flywheel_{side}_hub', [x0 - 0.5, 27, 19], [x1 + 0.5, 33, 25], 'dark_iron'),
            c(f'flywheel_{side}_mark', [x0 - 0.2, 34, 21], [x1 + 0.2, 39, 23], 'hazard'),
        ]))
    output = g('output', [0, 7.5, -4], [c('crushed', [-7, 7.5, -7], [7, 8.5, -1], 'ore')])
    m.root(name, [body, jaw, shaft, *wheels, output])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(output, m.hide())])
    m.animation(f'animation.{name}.working', 1.0, [
        (jaw, [k('rotation', 0, 0, 0, 0, 'catmullrom'), k('rotation', 0.5, 5, 0, 0, 'catmullrom'),
               k('rotation', 1.0, 0, 0, 0, 'catmullrom')]),
        spin(m, shaft, 'x', 1.0), spin(m, wheels[0], 'x', 1.0), spin(m, wheels[1], 'x', 1.0),
        (output, [k('scale', 0, 1, 1, 1), k('scale', 0.25, 1, 1.6, 1), k('scale', 0.5, 1, 1, 1),
                  k('scale', 0.75, 1, 1.4, 1), k('scale', 1.0, 1, 1, 1)]),
    ])
    return m


def sinter_plant():
    """5 x 2 x 3. A sinter strand: grate pallets run west to east between two rails over the windboxes, under the feed
    bin, the glowing ignition hood and the long hood; the drive sprocket turns at the east end."""
    name = 'sinter_plant'
    m = Model(name, atlas(42))
    c, g = m.cube, m.group
    parts = [
        c('base', [-40, 0, -6], [40, 4, 38], 'stone'),
        c('windbox', [-34, 4, 4], [30, 8, 28], 'dark_iron'),
        c('suction_main', [-40, 4, 32], [40, 10, 38], R),
        c('rail_n', [-40, 6, -2], [40, 12, 2], R),
        c('rail_s', [-40, 6, 30], [40, 12, 34], R),
        c('feed_roll', [-37, 18, 0], [-27, 20, 32], 'dark_iron'),
        c('feed_bin', [-38, 20, 0], [-26, 30, 32], R),
        c('feed_ore', [-37, 30, 1], [-27, 30.5, 31], 'ore'),
        c('ign_hood', [-24, 21, -2], [-8, 30, 34], REF),
        c('ign_burner_n', [-22, 30, 4], [-10, 32, 8], 'dark_iron'),
        c('ign_burner_s', [-22, 30, 24], [-10, 32, 28], 'dark_iron'),
        c('ign_gas_main', [-17, 30, 8], [-15, 32, 24], 'dark_iron'),
        c('hood', [-6, 23, 0], [38, 30, 32], R),
        c('breaker', [32, 4, 4], [40, 12, 28], 'dark_iron'),
        c('bed_raw', [-38, 16, 0], [-24, 18, 32], 'ore'),
        c('bed_sinter_a', [-24, 16, 0], [6, 18, 32], 'sinter'),
        c('bed_sinter_b', [6, 16, 0], [38, 18, 32], 'sinter'),
        *jbox(m, 'energy', 'east', 40, 16, 11, conduit=0),
    ]
    for i, x in enumerate((-30, -14, 2, 18)):
        parts.append(c(f'windleg_{i}', [x, 4, 2], [x + 8, 8, 30], R))
    for i, x in enumerate((2, 14, 26)):
        parts.append(c(f'hood_rib_{i}', [x, 23, -0.5], [x + 2, 30, 32.5], 'dark_iron'))
    for i, (x, z) in enumerate(((-6, -2), (35, -2), (-6, 31), (35, 31))):
        parts.append(c(f'hood_leg_{i}', [x, 12, z], [x + 3, 23, z + 3], 'dark_iron'))
    body = g('body', [0, 0, 16], parts)
    strand = g('strand', [0, 12, 16], [
        c(f'pallet_{i}', [x + 0.2, 12, -1], [x + 7.8, 16, 33], {'side': 'dark_iron', 'north': 'grate', 'south': 'grate'})
        for i, x in enumerate(range(-40, 32, 8))])
    sprocket = g('sprocket', [36, 15, -3], [
        *octagon(m, 'sprocket', [32, 11, -4], [40, 19, -2], 'dark_iron', 'z'),
        c('sprocket_hub', [35, 14, -4.5], [37, 16, -4], 'iron')])
    ignition = g('ignition', [-16, 18, 16], [
        c('ign_glow_n', [-23, 18, -2.1], [-9, 21, -2], 'glow'),
        c('ign_glow_s', [-23, 18, 34], [-9, 21, 34.1], 'glow'),
    ])
    m.root(name, [body, strand, sprocket, ignition])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(ignition, m.hide())])
    m.animation(f'animation.{name}.working', 1.0, [
        (strand, [k('position', 0, 0, 0, 0), k('position', 1.0, -8, 0, 0)]),  # +8 px east; x is negated in keyframes
        (sprocket, [k('rotation', 0, 0, 0, 0), k('rotation', 1.0, 0, 0, -90)]),
        (ignition, [k('scale', 0, 1, 1, 1), k('scale', 0.2, 1, 1.3, 1), k('scale', 0.45, 1, 0.9, 1),
                    k('scale', 0.7, 1, 1.2, 1), k('scale', 1.0, 1, 1, 1)]),
    ])
    return m


def coking_oven():
    """3 x 4 x 3. A refractory oven chamber held by iron buckstays and tie rods, a riveted oven door in front whose
    seams glow, charging lids on the roof and the ascension pipe with its gooseneck into the collecting main."""
    name = 'coking_oven'
    m = Model(name, atlas(43))
    c, g = m.cube, m.group
    parts = [
        c('base', [-24, 0, -8], [24, 4, 40], 'stone'),
        c('oven', [-20, 4, -4], [20, 52, 36], REF),
        c('roof', [-21, 52, -5], [21, 54, 37], 'stone'),
        c('door', [-10.5, 9.5, -6], [10.5, 44.5, -4.2], R),
        c('door_frame_top', [-14, 45, -5], [14, 48, -4], 'dark_iron'),
        c('door_frame_bottom', [-14, 6, -5], [14, 9, -4], 'dark_iron'),
        c('door_frame_w', [-14, 9, -5], [-11, 45, -4], 'dark_iron'),
        c('door_frame_e', [11, 9, -5], [14, 45, -4], 'dark_iron'),
        c('latch_low', [-13, 16, -7], [13, 18, -6], 'iron'),
        c('latch_high', [-13, 36, -7], [13, 38, -6], 'iron'),
        c('lug', [-2, 44, -7], [2, 47, -6], 'dark_iron'),
        c('tie_w', [-17, 56, -7], [-15, 58, 39], IRON),
        c('tie_e', [15, 56, -7], [17, 58, 39], IRON),
        c('tie_x', [-23, 56, 15], [23, 58, 17], IRON),
        c('lid_1', [-13, 54, 6], [-7, 55, 12], 'dark_iron'),
        c('lid_2', [-3, 54, 6], [3, 55, 12], 'dark_iron'),
        c('lid_3', [7, 54, 6], [13, 55, 12], 'dark_iron'),
        c('main', [-24, 54, 30], [24, 60, 36], R),
        c('standpipe', [8, 54, 22], [14, 62, 28], R),
        c('gooseneck', [8, 60, 26], [14, 64, 33], 'dark_iron'),
        c('bleeder', [-18, 60, 31], [-14, 63, 35], 'dark_iron'),
        *jbox(m, 'energy', 'east', 20, 28, 12),
    ]
    for i, (x0, z0, x1, z1) in enumerate(((-18, -7, -14, -4), (14, -7, 18, -4), (-18, 36, -14, 39),
                                          (14, 36, 18, 39), (-23, 14, -20, 18), (20, 14, 23, 18))):
        parts.append(c(f'buckstay_{i}', [x0, 4, z0], [x1, 57, z1], R))
    body = g('body', [0, 0, 16], parts)
    seams = g('seams', [0, 27, -4], [c('door_glow_low', [-11, 9, -4.15], [11, 27, -4.1], 'glow'),
                                     c('door_glow_high', [-11, 27, -4.15], [11, 45, -4.1], 'glow')])
    peeps = []
    for i, (x0, x1, z) in enumerate(((-20.1, -20, 5), (-20.1, -20, 25), (20, 20.1, 5))):
        peeps.append(g(f'peep_{i}', [x0, 31, z + 1], [c(f'peep_{i}', [x0, 30, z], [x1, 32, z + 2], 'glow')]))
    m.root(name, [body, seams, *peeps])
    m.animation(f'animation.{name}.idle', 1.0, [(seams, m.hide())] + [(p, m.hide()) for p in peeps])
    m.animation(f'animation.{name}.working', 2.0,
                [pulse(m, seams, 2.0, 1.02)] + [glint(m, p, 2.0, i) for i, p in enumerate(peeps)])
    return m


def blast_furnace():
    """5 x 7 x 5, the landmark of stage 4. A refractory hearth, bosh and stack bound with iron bands on a stone
    foundation; four columns carry the mantle. The bustle pipe rings the bosh and feeds eight tuyeres whose eyes glow;
    the taphole in front runs iron into the runner. On top the receiving hopper, fed by a skip that runs up the tower
    on the east side, and the uptake, crossover and downcomer to the dust catcher at the back."""
    name = 'blast_furnace'
    m = Model(name, atlas(44))
    c, g = m.cube, m.group
    parts = [
        c('foundation_front', [-40, 0, -8], [40, 6, 32], 'stone'),
        c('foundation_back', [-40, 0, 32], [40, 6, 72], 'stone'),
        c('hearth', [-24, 6, 8], [24, 30, 56], REF),
        c('hearth_band_1', [-24.4, 11, 7.6], [24.4, 13, 56.4], IRON),
        c('hearth_band_2', [-24.4, 18, 7.6], [24.4, 20, 56.4], IRON),
        c('bosh', [-27, 30, 5], [27, 38, 59], REF),
        c('mantle', [-34, 38, -2], [34, 42, 66], R),
        c('stack_1', [-22, 42, 10], [22, 62, 54], REF),
        c('stack_2', [-20, 62, 12], [20, 82, 52], REF),
        c('stack_3', [-17, 82, 15], [17, 98, 49], REF),
        c('top_cone', [-14, 98, 18], [14, 104, 46], R),
        c('receiving_hopper', [-8, 104, 24], [8, 110, 40], R),
        c('hopper_ore', [-7, 110, 25], [7, 110.5, 39], 'ore'),
        c('uptake', [-3, 104, 40], [3, 110, 48], R),
        c('crossover', [-3, 108, 46], [3, 113, 71], R),
        c('downcomer', [-3, 40, 65], [3, 108, 71], R),
        c('dust_cone', [-6, 28, 64], [6, 40, 71], R),
        c('dust_catcher', [-8, 6, 63], [8, 28, 72], R),
        c('bustle_n', [-30, 31, 0], [30, 36, 4], R),
        c('bustle_s', [-30, 31, 60], [30, 36, 64], R),
        c('bustle_w', [-30, 31, 4], [-26, 36, 60], R),
        c('bustle_e', [26, 31, 4], [30, 36, 60], R),
        c('hot_blast_main', [-40, 30, 28], [-30, 36, 36], R),
        c('runner', [-4, 6, -8], [4, 9, 8], REF),
        c('taphole', [-4, 9, 7.9], [4, 16, 8], 'hole'),
        c('skip_rail_n_low', [33, 6, 26], [40, 58, 28], R),
        c('skip_rail_n_high', [33, 58, 26], [40, 112, 28], R),
        c('skip_rail_s_low', [33, 6, 36], [40, 58, 38], R),
        c('skip_rail_s_high', [33, 58, 36], [40, 112, 38], R),
        c('skip_bridge', [8, 106, 26], [40, 110, 38], R),
        *jbox(m, 'energy', 'west', -24, 32, 13, conduit=8),
    ]
    for i, (y, (x0, z0, x1, z1)) in enumerate(((48, (-22, 10, 22, 54)), (56, (-22, 10, 22, 54)),
                                               (68, (-20, 12, 20, 52)), (76, (-20, 12, 20, 52)),
                                               (88, (-17, 15, 17, 49)), (94, (-17, 15, 17, 49)))):
        parts.append(c(f'stack_band_{i}', [x0 - 0.4, y, z0 - 0.4], [x1 + 0.4, y + 2, z1 + 0.4], IRON))
    for i, (x0, z0) in enumerate(((-34, -2), (30, -2), (-34, 62), (30, 62))):
        parts.append(c(f'column_{i}', [x0, 6, z0], [x0 + 4, 38, z0 + 4], R))
    for i, y in enumerate((30, 54, 78, 102)):
        parts.append(c(f'skip_brace_{i}', [39, y, 28], [40, y + 2, 36], IRON))
    eyes = []
    tuyeres = [('n', x, None) for x in (-12, 12)] + [('s', x, None) for x in (-12, 12)] + \
              [('w', None, z) for z in (20, 44)] + [('e', None, z) for z in (20, 44)]
    for i, (side, x, z) in enumerate(tuyeres):
        if side == 'n':
            parts += [c(f'blowpipe_{i}', [x - 1.5, 22, 2], [x + 1.5, 25, 8], 'dark_iron'),
                      c(f'downleg_{i}', [x - 1.5, 25, 1], [x + 1.5, 31, 4], 'dark_iron')]
            eye = ([x - 1, 22.5, 1.9], [x + 1, 24.5, 2])
        elif side == 's':
            parts += [c(f'blowpipe_{i}', [x - 1.5, 22, 56], [x + 1.5, 25, 62], 'dark_iron'),
                      c(f'downleg_{i}', [x - 1.5, 25, 60], [x + 1.5, 31, 63], 'dark_iron')]
            eye = ([x - 1, 22.5, 62], [x + 1, 24.5, 62.1])
        elif side == 'w':
            parts += [c(f'blowpipe_{i}', [-30, 22, z - 1.5], [-24, 25, z + 1.5], 'dark_iron'),
                      c(f'downleg_{i}', [-29, 25, z - 1.5], [-26, 31, z + 1.5], 'dark_iron')]
            eye = ([-30.1, 22.5, z - 1], [-30, 24.5, z + 1])
        else:
            parts += [c(f'blowpipe_{i}', [24, 22, z - 1.5], [30, 25, z + 1.5], 'dark_iron'),
                      c(f'downleg_{i}', [26, 25, z - 1.5], [29, 31, z + 1.5], 'dark_iron')]
            eye = ([30, 22.5, z - 1], [30.1, 24.5, z + 1])
        ctr = [(eye[0][j] + eye[1][j]) / 2 for j in range(3)]
        eyes.append(g(f'tuyere_eye_{i}', ctr, [c(f'tuyere_eye_{i}', eye[0], eye[1], 'glow')]))
    body = g('body', [0, 0, 32], parts)
    tap = g('tap', [0, 9, 0], [
        c('tap_glow', [-3, 9, 7.8], [3, 14, 7.9], 'glow'),
        c('runner_iron', [-2, 9, -8], [2, 9.3, 8], 'molten'),
    ])
    skip = g('skip', [36.5, 44, 32], [
        c('skip_car', [33.5, 44, 28.5], [39.5, 52, 35.5], 'dark_iron'),
        c('skip_load', [34.5, 52, 29.5], [38.5, 53, 34.5], 'ore'),
    ])
    m.root(name, [body, tap, skip, *eyes])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(tap, m.hide())] + [(e, m.hide()) for e in eyes])
    m.animation(f'animation.{name}.working', 6.0, [
        pulse(m, tap, 2.0, 1.06),
        (skip, [k('position', 0, 0, 0, 0, 'catmullrom'), k('position', 2.5, 0, 50, 0, 'catmullrom'),
                k('position', 3.0, 0, 50, 0, 'catmullrom'), k('position', 5.5, 0, 0, 0, 'catmullrom'),
                k('position', 6.0, 0, 0, 0, 'catmullrom')]),
    ] + [glint(m, e, 1.5, i) for i, e in enumerate(eyes)])
    return m


def bessemer_converter():
    """3 x 4 x 3, the gate of stage 4. A pear-shaped Bessemer converter on trunnions between two riveted stands, with
    the tilting gear on the east trunnion, a hood and offtake above the mouth, and a ladle on a car in front."""
    name = 'bessemer_converter'
    m = Model(name, atlas(45))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], [
        c('base', [-24, 0, -8], [24, 4, 40], 'stone'),
        c('stand_w', [-24, 4, 8], [-18, 30, 24], R),
        c('stand_e', [18, 4, 8], [24, 30, 24], R),
        c('bearing_w', [-25, 30, 10], [-17, 38, 22], 'dark_iron'),
        c('bearing_e', [17, 30, 10], [25, 38, 22], 'dark_iron'),
        c('hood_top', [-14, 62, 2], [14, 64, 30], R),
        c('hood_n', [-14, 57, 2], [14, 62, 4], R),
        c('hood_s', [-14, 57, 28], [14, 62, 30], R),
        c('hood_w', [-14, 57, 4], [-12, 62, 28], R),
        c('hood_e', [12, 57, 4], [14, 62, 28], R),
        c('offtake', [-6, 57, 30], [6, 64, 40], R),
        c('hood_post_w', [-23, 4, 30], [-20, 60, 33], R),
        c('hood_post_e', [20, 4, 30], [23, 60, 33], R),
        c('hood_bracket', [-23, 57, 28], [23, 60, 31], 'dark_iron'),
        c('tilt_motor', [17, 4, 26], [24, 14, 38], 'dark_iron'),
        c('rail_front', [-24, 4, -7], [24, 5, -5], 'iron'),
        c('rail_back', [-24, 4, 1], [24, 5, 3], 'iron'),
        c('ladle_car', [-9, 5, -8], [9, 8, 4], 'dark_iron'),
        c('ladle', [-7, 8, -6], [7, 18, 2], R),
        *jbox(m, 'energy', 'east', 24, 33, 11, conduit=0),
    ])
    mouth = g('mouth', [0, 56, 16], [c('mouth_glow', [-4, 56, 12], [4, 56.1, 20], 'glow')])
    fire, flame_parts = flames(m, 'flame', 0, 56, 16, 6)
    vessel = g('vessel', [0, 34, 16], [
        c('v_bottom', [-8, 8, 8], [8, 12, 24], 'dark_iron'),
        c('v_low', [-12, 12, 4], [12, 22, 28], R),
        c('v_mid', [-14, 22, 2], [14, 44, 30], R),
        c('v_band_1', [-14.3, 25, 1.7], [14.3, 27, 30.3], IRON),
        c('v_band_2', [-14.3, 41, 1.7], [14.3, 43, 30.3], IRON),
        c('trunnion_ring', [-16, 30, 0], [16, 38, 32], R),
        c('trunnion_w', [-19, 32, 14], [-16, 36, 18], 'iron'),
        c('trunnion_e', [16, 32, 14], [19, 36, 18], 'iron'),
        c('v_upper', [-12, 44, 4], [12, 49, 28], R),
        c('v_neck', [-9, 49, 7], [9, 53, 25], R),
        c('v_nose', [-6, 53, 10], [6, 56, 22], 'dark_iron'),
        *octagon(m, 'tilt_gear', [25, 25, 7], [27, 43, 25], 'dark_iron', 'x'),
        mouth, fire,
    ])
    melt = g('ladle_melt', [-0, 18, -2], [c('ladle_melt', [-6, 18, -5], [6, 18.2, 1], 'molten')])
    m.root(name, [body, vessel, melt])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(fire, m.hide()), (mouth, m.hide()), (melt, m.hide())])
    m.animation(f'animation.{name}.working', 4.0, [
        (vessel, [k('rotation', 0, 0, 0, 0, 'catmullrom'), k('rotation', 1.0, 8, 0, 0, 'catmullrom'),
                  k('rotation', 2.0, 0, 0, 0, 'catmullrom'), k('rotation', 3.0, -8, 0, 0, 'catmullrom'),
                  k('rotation', 4.0, 0, 0, 0, 'catmullrom')]),
        pulse(m, mouth, 1.0, 1.2), pulse(m, melt, 4.0, 1.05),
    ] + flicker(m, fire, flame_parts, 1.0))
    return m


def steam_hammer():
    """3 x 4 x 2. A Nasmyth steam hammer: a riveted A-frame over the anvil in the controller block, the steam cylinder
    on the crown, the piston rod and the heavy tup sliding in guides, the steam pipe from the inlet port at the back,
    and an exhaust that puffs when the tup falls."""
    name = 'steam_hammer'
    m = Model(name, atlas(46))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 8], [
        c('foundation', [-24, 0, -8], [24, 4, 24], 'stone'),
        c('anvil_block', [-7, 4, -6], [7, 10, 6], 'dark_iron'),
        c('anvil', [-6, 10, -5], [6, 14, 5], 'dark_iron'),
        c('die', [-5, 14, -4], [5, 15, 4], IRON),
        c('leg_w_1', [-24, 4, -6], [-14, 18, 6], R),
        c('leg_w_2', [-22, 18, -5], [-13, 32, 5], R),
        c('leg_w_3', [-20, 32, -4], [-12, 46, 4], R),
        c('leg_e_1', [14, 4, -6], [24, 18, 6], R),
        c('leg_e_2', [13, 18, -5], [22, 32, 5], R),
        c('leg_e_3', [12, 32, -4], [20, 46, 4], R),
        c('web_w', [-24, 4, 6], [-16, 36, 22], R),
        c('web_e', [16, 4, 6], [24, 36, 22], R),
        c('back_girder', [-16, 30, 16], [16, 36, 22], R),
        c('guide_w', [-12, 14, -3], [-10, 46, 3], 'dark_iron'),
        c('guide_e', [10, 14, -3], [12, 46, 3], 'dark_iron'),
        c('crown', [-22, 46, -6], [22, 52, 8], R),
        c('gland', [-3, 44, -3], [3, 46, 3], 'dark_iron'),
        c('cyl_flange', [-8, 52, -7], [8, 54, 9], 'dark_iron'),
        c('cylinder', [-7, 54, -6], [7, 61, 8], R),
        c('cyl_cover', [-8, 61, -7], [8, 63, 9], 'dark_iron'),
        c('exhaust', [3, 62, 0], [6, 66, 3], 'dark_iron'),
        c('steam_pipe_h', [-1.5, 56, 8], [1.5, 59, 20], 'pipe'),
        c('steam_pipe_v', [-1.5, 18, 17], [1.5, 59, 20], 'pipe'),
        c('valve_wheel', [1.5, 40, 15.5], [2.5, 46, 21.5], 'dark_iron'),
        c('steam_inlet', [-7, 4, 18], [7, 18, 24], R),
        port_panel(m, 'steam_port', 'steam', 'south', 24, 0, 11, body='dark_iron'),
        *jbox(m, 'energy', 'east', 24, 14, 12),
    ])
    tup = g('tup', [0, 15, 0], [
        c('tup', [-9, 15, -5], [9, 28, 5], 'dark_iron'),
        c('tup_band', [-9.3, 24, -5.3], [9.3, 26, 5.3], IRON),
        c('rod', [-1.5, 28, -1.5], [1.5, 44, 1.5], 'rod'),
    ])
    puff = g('puff', [4.5, 66, 1.5], [c('puff', [2.5, 66, -0.5], [6.5, 68, 3.5], 'steam')])
    m.root(name, [body, tup, puff])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(puff, m.hide())])
    m.animation(f'animation.{name}.working', 1.6, [
        (tup, [k('position', 0, 0, 0, 0, 'catmullrom'), k('position', 1.15, 0, 16, 0, 'catmullrom'),
               k('position', 1.2, 0, 16, 0), k('position', 1.35, 0, 0, 0), k('position', 1.42, 0, 1, 0),
               k('position', 1.5, 0, 0, 0), k('position', 1.6, 0, 0, 0)]),
        (puff, [k('scale', 0, 0, 0, 0), k('scale', 1.34, 0, 0, 0), k('scale', 1.36, 1, 1, 1),
                k('scale', 1.5, 1.6, 1.8, 1.6), k('scale', 1.6, 0, 0, 0)]),
    ])
    return m


def blowing_engine():
    """3 x 4 x 2. A beam blowing engine: a walking beam rocks on an iron column in the middle; on the east it is
    worked by the steam cylinder, on the west it works the large blowing cylinder that pushes Compressed Air into the
    air main at the back. Steam port on the east, air port on the west."""
    name = 'blowing_engine'
    m = Model(name, atlas(48))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 8], [
        c('foundation', [-24, 0, -8], [24, 4, 24], 'stone'),
        *octagon(m, 'blowing_cylinder', [-23, 4, -4], [-5, 34, 14], R, 'y'),
        *octagon(m, 'blowing_band', [-23.5, 26, -4.5], [-4.5, 28, 14.5], IRON, 'y'),
        c('blowing_cover', [-22, 34, -3], [-6, 36, 13], 'dark_iron'),
        *octagon(m, 'steam_cylinder', [8, 4, 0], [20, 30, 12], R, 'y'),
        c('steam_cover', [9, 30, 1], [19, 32, 11], 'dark_iron'),
        c('column', [-3, 4, 2], [3, 50, 8], 'dark_iron'),
        c('column_cap', [-4, 50, 1], [4, 53, 9], R),
        c('air_main', [-20, 6, 16], [-8, 12, 22], 'pipe'),
        c('steam_pipe', [12, 30, 12], [15, 33, 20], 'pipe'),
        port_panel(m, 'air_port', 'fluid', 'west', -24, 16, 11, body='dark_iron'),
        port_panel(m, 'steam_port', 'steam', 'east', 24, 16, 11, body='dark_iron'),
    ])
    beam = g('beam', [0, 52, 5], [
        c('beam', [-20, 50, 3], [20, 55, 7], R),
        c('rod_w', [-15, 36, 4], [-13, 50, 6], 'rod'),
        c('rod_e', [13, 32, 4], [15, 50, 6], 'rod'),
    ])
    puff = g('puff', [14, 34, 6], [c('puff', [12, 33, 4], [16, 36, 8], 'steam')])
    m.root(name, [body, beam, puff])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(puff, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, [
        (beam, [k('rotation', 0, 0, 0, 0, 'catmullrom'), k('rotation', 0.5, 0, 0, 8, 'catmullrom'),
                k('rotation', 1.0, 0, 0, 0, 'catmullrom'), k('rotation', 1.5, 0, 0, -8, 'catmullrom'),
                k('rotation', 2.0, 0, 0, 0, 'catmullrom')]),
        pulse(m, puff, 1.0, 1.4),
    ])
    return m


def boiler():
    """3 x 4 x 3. A vertical fire-tube boiler: a refractory firebox with a glowing fire door, the riveted shell banded
    with iron, a steam dome with a safety valve that lifts and puffs, a pressure gauge, the chimney at the back, the
    water inlet on the west and the steam outlet on the east."""
    name = 'boiler'
    m = Model(name, atlas(47))
    c, g = m.cube, m.group
    parts = [
        c('base', [-24, 0, -8], [24, 4, 40], 'stone'),
        c('firebox', [-22, 4, -6], [22, 16, 38], REF),
        c('fire_door_frame', [-8, 5, -7], [8, 15, -6], 'dark_iron'),
        c('fire_door', [-6, 6, -8], [6, 13, -7], R),
        c('ash_pit', [-6, 4, -7], [6, 5, -6], 'hole'),
        *octagon(m, 'shell', [-16, 16, 0], [16, 56, 32], R, 'y'),
        *octagon(m, 'band_low', [-16.5, 22, -0.5], [16.5, 24, 32.5], IRON, 'y'),
        *octagon(m, 'band_mid', [-16.5, 36, -0.5], [16.5, 38, 32.5], IRON, 'y'),
        *octagon(m, 'band_high', [-16.5, 50, -0.5], [16.5, 52, 32.5], IRON, 'y'),
        *octagon(m, 'crown', [-14, 56, 2], [14, 58, 30], 'dark_iron', 'y'),
        c('dome', [-6, 58, 4], [6, 66, 16], R),
        c('dome_cap', [-7, 66, 3], [7, 67, 17], 'dark_iron'),
        c('valve_body', [-1.5, 67, 8.5], [1.5, 70, 11.5], 'dark_iron'),
        c('chimney', [-4, 56, 22], [4, 64, 30], 'dark_iron'),
        c('chimney_cap', [-5, 64, 21], [5, 66, 31], 'riveted'),
        c('gauge', [6, 30, -2], [12, 36, -1], 'glass'),
        c('water_glass', [-10, 26, -2], [-8, 42, -1], 'glass'),
        c('water_pipe', [-24, 6, 14], [-22, 10, 18], 'pipe'),
        port_panel(m, 'water_port', 'fluid', 'west', -24, 16, 11, body='dark_iron'),
        c('steam_pipe_h', [10, 60, 8], [24, 63, 11], 'pipe'),
        c('steam_pipe_v', [21, 12, 8], [24, 63, 11], 'pipe'),
        port_panel(m, 'steam_port', 'steam', 'east', 24, 16, 11, body='dark_iron'),
    ]
    body = g('body', [0, 0, 16], parts)
    fire = g('fire', [0, 9.5, -8], [c('fire', [-5, 7, -8.1], [5, 12, -8.05], 'fire')])
    valve = g('valve', [0, 70, 10], [c('valve', [-1, 70, 9], [1, 72, 11], 'rod')])
    puff = g('puff', [0, 73, 10], [c('puff', [-2, 72, 8], [2, 75, 12], 'steam')])
    smoke = g('smoke', [0, 67, 26], [c('smoke', [-3, 66, 23], [3, 69, 29], 'hole')])
    m.root(name, [body, fire, valve, puff, smoke])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(fire, m.hide()), (puff, m.hide()), (smoke, m.hide())])
    m.animation(f'animation.{name}.working', 3.0, [
        pulse(m, fire, 3.0, 1.1),
        (valve, [k('position', 0, 0, 0, 0), k('position', 2.2, 0, 0, 0), k('position', 2.3, 0, 1, 0),
                 k('position', 2.7, 0, 1, 0), k('position', 2.8, 0, 0, 0), k('position', 3.0, 0, 0, 0)]),
        (puff, [k('scale', 0, 0, 0, 0), k('scale', 2.25, 0, 0, 0), k('scale', 2.35, 1, 1, 1),
                k('scale', 2.75, 1.8, 2.2, 1.8), k('scale', 2.85, 0, 0, 0), k('scale', 3.0, 0, 0, 0)]),
        pulse(m, smoke, 3.0, 1.3),
    ])
    return m


# ================================================================ stage 5

def ball_mill():
    """5 x 3 x 3. A ball mill: the drum turns about the east-west axis in two bearings, with a girth gear driven by a
    pinion from the blue electric motor in front; feed hopper at the west, discharge hood at the east, and the
    control cabinet with the energy port at the back."""
    name = 'ball_mill'
    m = Model(name, atlas(51))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], [
        c('foundation', [-40, 0, -8], [40, 4, 40], 'concrete'),
        c('hazard_front_w', [-40, 4, -8], [0, 4.2, -6.5], 'hazard'),
        c('hazard_front_e', [0, 4, -8], [22, 4.2, -6.5], 'hazard'),
        c('pedestal_w', [-32, 4, 8], [-24, 18, 24], 'steel'),
        c('pedestal_e', [24, 4, 8], [32, 18, 24], 'steel'),
        c('bearing_w', [-33, 18, 10], [-23, 30, 22], 'dark_steel'),
        c('bearing_e', [23, 18, 10], [33, 30, 22], 'dark_steel'),
        c('feed_spout', [-40, 22, 13], [-33, 26, 19], 'steel'),
        c('feed_hopper', [-40, 26, 8], [-30, 40, 24], 'steel'),
        c('feed_ore', [-39, 40, 9], [-31, 40.2, 23], 'ore'),
        c('discharge_hood', [34, 4, 6], [40, 26, 26], 'steel'),
        c('discharge_grate', [40, 8, 9], [40.2, 22, 23], 'grate'),
        c('pinion_shaft', [15, 7, -5], [22, 9, -3], 'pipe'),
        c('motor', [22, 4, -8], [38, 16, 2], 'blue_paint'),
        c('motor_fan_cowl', [38, 5, -7], [40, 15, 1], 'grate'),
        c('motor_terminal', [27, 16, -6], [33, 20, 0], 'dark_steel'),
        c('cabinet', [24, 4, 30], [38, 20, 40], 'steel'),
        port_panel(m, 'energy_port', 'energy', 'south', 40, 31, 12),
    ])
    drum = g('drum', [0, 24, 16], [
        *octagon(m, 'shell', [-22, 12, 4], [22, 36, 28], 'steel', 'x', (22.5, 45, 67.5)),
        *octagon(m, 'head_w', [-24, 14, 6], [-22, 34, 26], 'dark_steel', 'x'),
        *octagon(m, 'head_e', [22, 14, 6], [24, 34, 26], 'dark_steel', 'x'),
        c('trunnion_w', [-34, 20, 12], [-24, 28, 20], 'dark_steel'),
        c('trunnion_e', [24, 20, 12], [34, 28, 20], 'dark_steel'),
        *octagon(m, 'girth_gear', [10, 10, 2], [14, 38, 30], 'dark_steel', 'x'),
        c('manhole', [-8, 36, 12], [0, 37, 20], 'dark_steel'),
        c('liner_band_w', [-14, 11.8, 3.8], [-12, 36.2, 28.2], 'dark_steel'),
        c('liner_band_e', [-2, 11.8, 3.8], [0, 36.2, 28.2], 'dark_steel'),
    ])
    pinion = g('pinion', [12, 8, -4], [*octagon(m, 'pinion', [9, 5, -7], [15, 11, -1], 'dark_steel', 'x')])
    status = g('status', [31, 17, 30], [c('status_lamp', [30, 16, 29.5], [32, 18, 30], 'lamp_green')])
    m.root(name, [body, drum, pinion, status])
    m.animation(f'animation.{name}.idle', 1.0, [(status, m.hide())])
    m.animation(f'animation.{name}.working', 4.0, [spin(m, drum, 'x', 4.0), spin(m, pinion, 'x', 4.0, -3),
                                                   lamp_blink(m, status, 4.0)])
    return m


def leaching_plant():
    """3 x 4 x 3. A tall agitated digester (octagonal steel tank) with the stirrer drive on top, a smaller settling
    tank in front with its rake bridge, the transfer and feed pipes, and the control cabinet with the energy port."""
    name = 'leaching_plant'
    m = Model(name, atlas(52))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], [
        c('foundation', [-24, 0, -8], [24, 3, 40], 'concrete'),
        *octagon(m, 'digester', [-19, 3, 7], [7, 46, 33], 'steel', 'y'),
        *octagon(m, 'digester_ring_1', [-19.2, 16, 6.8], [7.2, 17.5, 33.2], STEEL_BAND, 'y'),
        *octagon(m, 'digester_ring_2', [-19.2, 32, 6.8], [7.2, 33.5, 33.2], STEEL_BAND, 'y'),
        c('digester_top', [-16, 46, 10], [4, 49, 30], 'dark_steel'),
        c('gearbox', [-11, 52, 15], [-1, 56, 25], 'dark_steel'),
        c('motor', [-10, 56, 16], [-2, 64, 24], 'blue_paint'),
        c('motor_fan', [-9, 64, 17], [-3, 65, 23], 'grate'),
        c('settler', [10, 3, -6], [24, 24, 10], 'steel'),
        c('settler_liquor', [11, 24, -5], [23, 24.2, 9], 'slurry'),
        c('settler_rim_n', [9, 24, -7], [25, 26, -5], 'dark_steel'),
        c('settler_rim_s', [9, 24, 9], [25, 26, 11], 'dark_steel'),
        c('settler_rim_w', [9, 24, -5], [11, 26, 9], 'dark_steel'),
        c('settler_rim_e', [23, 24, -5], [25, 26, 9], 'dark_steel'),
        c('sight_glass', [13, 8, -6.5], [21, 20, -6], 'glass'),
        c('transfer_pipe', [7, 30, 6], [17, 33, 9], 'pipe'),
        c('transfer_drop', [14, 26, 6], [17, 30, 9], 'pipe'),
        c('feed_pipe_v', [-23, 3, 35], [-20, 50, 38], 'pipe'),
        c('feed_pipe_h', [-23, 47, 24], [-20, 50, 35], 'pipe'),
        c('feed_pipe_in', [-20, 46, 24], [-16, 50, 28], 'pipe'),
        c('cabinet', [10, 3, 22], [24, 22, 38], 'steel'),
        c('cabinet_hazard', [10, 3, 21.8], [24, 5, 22], 'hazard'),
        port_panel(m, 'energy_port', 'energy', 'east', 24, 30, 12),
        port_panel(m, 'fluid_port', 'fluid', 'east', 24, 2, 14),
    ])
    stirrer = g('stirrer', [-6, 50, 20], [
        c('coupling', [-10, 49, 16], [-2, 52, 24], 'dark_steel'),
        c('coupling_key', [-11, 50, 19.5], [-1, 51, 20.5], 'hazard'),
    ])
    rake = g('rake', [17, 28, 2], [
        c('rake_bridge', [16, 26, -7], [18, 28, 11], 'dark_steel'),
        c('rake_drive', [14, 28, 0], [20, 32, 4], 'blue_paint'),
    ])
    status = g('status', [17, 18, 22], [c('status_lamp', [16, 17, 21.5], [18, 19, 22], 'lamp_green')])
    m.root(name, [body, stirrer, rake, status])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(status, m.hide())])
    m.animation(f'animation.{name}.working', 4.0, [
        spin(m, stirrer, 'y', 4.0, 4), (rake, [k('rotation', 0, 0, 0, 0), k('rotation', 4.0, 0, -180, 0)]),
        lamp_blink(m, status, 2.0)])
    return m


def calciner():
    """3 x 5 x 3. A vertical calciner: a steel furnace shell on a column frame with an inspection window onto its
    glowing refractory lining, the burner at the west, a cyclone on the east side whose outlet joins the stack, the
    induced-draught fan at the back and the control cabinet with the energy port."""
    name = 'calciner'
    m = Model(name, atlas(53))
    c, g = m.cube, m.group
    parts = [
        c('foundation', [-24, 0, -8], [24, 3, 40], 'concrete'),
        c('ring_n', [-22, 26, -6], [22, 30, -2], 'steel'),
        c('ring_s', [-22, 26, 34], [22, 30, 38], 'steel'),
        c('ring_w', [-22, 26, -2], [-18, 30, 34], 'steel'),
        c('ring_e', [18, 26, -2], [22, 30, 34], 'steel'),
        c('shell_low', [-14, 3, 2], [14, 30, 30], 'steel'),
        c('shell_mid', [-12, 30, 4], [12, 62, 28], 'steel'),
        c('shell_band', [-12.3, 46, 3.7], [12.3, 48, 28.3], STEEL_BAND),
        c('cone', [-9, 62, 7], [9, 67, 25], 'steel'),
        c('stack', [-5, 67, 11], [5, 80, 21], 'steel'),
        c('stack_ring', [-6, 76, 10], [6, 78, 22], STEEL_BAND),
        c('window_top', [-8, 22, 0], [8, 24, 2], 'dark_steel'),
        c('window_bottom', [-8, 8, 0], [8, 10, 2], 'dark_steel'),
        c('window_w', [-8, 10, 0], [-6, 22, 2], 'dark_steel'),
        c('window_e', [6, 10, 0], [8, 22, 2], 'dark_steel'),
        c('lining', [-6, 10, 1.9], [6, 22, 2], REF),
        c('burner', [-22, 8, 12], [-14, 14, 20], 'dark_steel'),
        c('burner_nozzle', [-24, 9, 13], [-22, 13, 19], 'dark_steel'),
        c('burner_pipe', [-21, 3, 15], [-19, 8, 17], 'pipe'),
        *octagon(m, 'cyclone', [12, 40, 6], [24, 58, 18], 'steel', 'y'),
        c('cyclone_cone', [14, 32, 8], [22, 40, 16], 'steel'),
        c('cyclone_tip', [16, 24, 10], [20, 32, 14], 'steel'),
        c('dust_valve', [15, 20, 9], [21, 24, 15], 'dark_steel'),
        c('cyclone_inlet', [10, 52, 13], [16, 58, 19], 'steel'),
        c('vortex_finder', [15, 58, 9], [21, 62, 15], 'dark_steel'),
        c('cyclone_riser', [16, 62, 10], [20, 72, 14], 'pipe'),
        c('cyclone_crossover', [5, 68, 10], [20, 72, 14], 'pipe'),
        c('fan_housing', [-16, 3, 30], [0, 19, 40], 'steel'),
        c('fan_hole', [-14, 5, 40], [-2, 17, 40.1], 'hole'),
        c('fan_duct', [-12, 19, 30], [-4, 26, 34], 'steel'),
        c('cabinet', [4, 3, 30], [18, 20, 40], 'steel'),
        port_panel(m, 'energy_port', 'energy', 'south', 40, 11, 11.5),
    ]
    for i, (x0, z0) in enumerate(((-22, -6), (18, -6), (-22, 34), (18, 34))):
        parts.append(c(f'column_{i}', [x0, 3, z0], [x0 + 4, 26, z0 + 4], 'dark_steel'))
        if z0 < 0:
            parts.append(c(f'column_{i}_hazard', [x0 - 0.2, 3, z0 - 0.2], [x0 + 4.2, 7, z0 + 4.2], 'hazard'))
    body = g('body', [0, 0, 16], parts)
    glow = g('glow', [0, 11, 1.8], [c('lining_glow', [-5, 11, 1.8], [5, 15, 1.85], 'glow')])
    fan = g('fan', [-8, 11, 40.5], [
        c('blade_h', [-13.5, 10, 40.2], [-2.5, 12, 40.8], 'dark_steel'),
        c('blade_v', [-9, 5.5, 40.2], [-7, 16.5, 40.8], 'dark_steel'),
        c('fan_hub', [-9.5, 9.5, 40.1], [-6.5, 12.5, 41], 'hazard'),
    ])
    status = g('status', [10, 20.5, 37], [c('status_lamp', [9, 20, 36], [11, 21, 38], 'lamp_green')])
    m.root(name, [body, glow, fan, status])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(glow, m.hide()), (status, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, [
        (glow, [k('scale', 0, 1, 1, 1, 'catmullrom'), k('scale', 0.7, 1, 1.8, 1, 'catmullrom'),
                k('scale', 1.2, 1, 1.3, 1, 'catmullrom'), k('scale', 1.6, 1, 2.0, 1, 'catmullrom'),
                k('scale', 2.0, 1, 1, 1, 'catmullrom')]),
        spin(m, fan, 'z', 2.0, 4), lamp_blink(m, status, 2.0)])
    return m


def electrolytic_cell():
    """5 x 3 x 3, the gate of stage 5. A Hall-Heroult potline cell: a ribbed steel pot on insulators, its alumina crust
    with the molten bath glowing along the edges and between the anode rows, ten carbon anodes on copper stems hung
    from two copper busbars under the anode beam, the end frames, the point feeders and the energy port."""
    name = 'electrolytic_cell'
    m = Model(name, atlas(54))
    c, g = m.cube, m.group
    parts = [
        c('foundation', [-40, 0, -8], [40, 3, 40], 'concrete'),
        c('insulator_w', [-36, 3, -2], [-30, 5, 34], 'dark_steel'),
        c('insulator_e', [30, 3, -2], [36, 5, 34], 'dark_steel'),
        c('pot', [-38, 5, -4], [38, 18, 36], 'steel'),
        c('rim_n', [-38, 18, -4], [38, 21, -2], 'steel'),
        c('rim_s', [-38, 18, 34], [38, 21, 36], 'steel'),
        c('rim_w', [-38, 18, -2], [-36, 21, 34], 'dark_steel'),
        c('rim_e', [36, 18, -2], [38, 21, 34], 'dark_steel'),
        c('crust', [-36, 18, -2], [36, 19, 34], 'concrete'),
        c('cross_w', [-40, 42, -6], [-36, 46, 38], 'steel'),
        c('cross_e', [36, 42, -6], [40, 46, 38], 'steel'),
        c('anode_beam', [-36, 38, 12], [36, 44, 20], 'steel'),
        c('beam_hazard', [-20, 43.9, 12], [20, 44.1, 20], 'hazard'),
        c('busbar_n_w', [-36, 34, 5], [0, 37, 10], 'copper_sheet'),
        c('busbar_n_e', [0, 34, 5], [36, 37, 10], 'copper_sheet'),
        c('busbar_s_w', [-36, 34, 22], [0, 37, 27], 'copper_sheet'),
        c('busbar_s_e', [0, 34, 22], [36, 37, 27], 'copper_sheet'),
        c('hanger_w', [-34, 37, 5], [-32, 38, 27], band('copper', 'copper_sheet')),
        c('hanger_e', [32, 37, 5], [34, 38, 27], band('copper', 'copper_sheet')),
        c('feeder_w', [-15, 44, 13], [-9, 48, 19], 'steel'),
        c('feeder_e', [9, 44, 13], [15, 48, 19], 'steel'),
        c('riser', [32, 5, -8], [35, 36, -5], 'copper_sheet'),
        c('riser_top', [32, 34, -5], [35, 37, 7], 'copper_sheet'),
        port_panel(m, 'energy_port', 'energy', 'west', -38, 16, 12),
    ]
    for i, (x0, z0) in enumerate(((-40, -6), (36, -6), (-40, 34), (36, 34))):
        parts.append(c(f'column_{i}', [x0, 3, z0], [x0 + 4, 42, z0 + 4], 'steel'))
        parts.append(c(f'column_{i}_hazard', [x0 - 0.2, 3, z0 - 0.2], [x0 + 4.2, 7, z0 + 4.2], 'hazard'))
    for i, x in enumerate((-30, -18, -6, 6, 18, 30)):
        parts.append(c(f'rib_n_{i}', [x - 1, 5, -6], [x + 1, 18, -4], 'dark_steel'))
        parts.append(c(f'rib_s_{i}', [x - 1, 5, 36], [x + 1, 18, 38], 'dark_steel'))
    for i, x in enumerate((-24, -12, 0, 12, 24)):
        parts.append(c(f'collector_{i}', [x - 1.5, 7, -7], [x + 1.5, 10, -6], 'copper_sheet'))
    body = g('body', [0, 0, 16], parts)
    anode_parts = []
    for i, x in enumerate((-28, -14, 0, 14, 28)):
        for row, (z0, z1, sz) in enumerate(((2, 13, 6.5), (19, 30, 23.5))):
            anode_parts.append(c(f'anode_{row}_{i}', [x - 5.5, 17, z0], [x + 5.5, 25, z1], 'carbon'))
            anode_parts.append(c(f'stem_{row}_{i}', [x - 1, 25, sz], [x + 1, 34, sz + 2], 'copper_sheet'))
    anodes = g('anodes', [0, 25, 16], anode_parts)
    bath_parts = []
    for j, (z0, z1) in enumerate(((-2, 1.5), (14, 18), (30.5, 34))):
        for i, x0 in enumerate((-36, -12, 12)):
            bath_parts.append(c(f'bath_{j}_{i}', [x0, 19, z0], [x0 + 24, 19.1, z1], 'molten'))
    bath = g('bath', [0, 19, 16], bath_parts)
    status = g('status', [-38, 31, -6.2], [c('status_lamp', [-39, 30, -6.5], [-37, 32, -6], 'lamp_green')])
    m.root(name, [body, anodes, bath, status])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(bath, m.hide()), (status, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, [
        (anodes, [k('position', 0, 0, 0, 0, 'catmullrom'), k('position', 1.0, 0, 0.8, 0, 'catmullrom'),
                  k('position', 2.0, 0, 0, 0, 'catmullrom')]),
        (bath, [k('scale', 0, 1, 1, 1, 'catmullrom'), k('scale', 1.0, 1, 3, 1, 'catmullrom'),
                k('scale', 2.0, 1, 1, 1, 'catmullrom')]),
        lamp_blink(m, status, 2.0)])
    return m


def extrusion_press():
    """5 x 3 x 2. A horizontal hydraulic extrusion press: the main cylinder at the west end, four tie rods between the
    cylinder platen and the die platen, the ram with its crosshead pushing into the billet container, the die at the
    east end with the aluminium profile coming out over the run-out table, and the blue hydraulic power unit."""
    name = 'extrusion_press'
    m = Model(name, atlas(55))
    c, g = m.cube, m.group
    parts = [
        c('foundation', [-40, 0, -8], [40, 4, 24], 'concrete'),
        c('hazard_w', [-40, 4, -8], [0, 4.2, -6.5], 'hazard'),
        c('hazard_e', [0, 4, -8], [40, 4.2, -6.5], 'hazard'),
        *octagon(m, 'cylinder', [-40, 12, -4], [-26, 36, 20], 'steel', 'x'),
        c('cyl_band_1', [-36, 11.8, -4.2], [-34, 36.2, 20.2], 'dark_steel'),
        c('cyl_band_2', [-31, 11.8, -4.2], [-29, 36.2, 20.2], 'dark_steel'),
        c('cyl_cover', [-41, 14, -2], [-40, 34, 18], 'dark_steel'),
        c('cyl_platen', [-26, 4, -6], [-20, 44, 22], 'dark_steel'),
        c('die_platen', [18, 4, -6], [24, 44, 22], 'dark_steel'),
        c('tie_tf', [-27, 38, -4], [25, 41, -1], 'steel_band'),
        c('tie_tb', [-27, 38, 17], [25, 41, 20], 'steel_band'),
        c('tie_bf', [-27, 7, -4], [25, 10, -1], 'steel_band'),
        c('tie_bb', [-27, 7, 17], [25, 10, 20], 'steel_band'),
        c('container', [2, 10, -1], [18, 38, 17], 'steel'),
        c('container_band', [9, 9.8, -1.2], [11, 38.2, 17.2], 'dark_steel'),
        c('die_ring', [24, 15, 3], [26, 25, 13], 'dark_steel'),
        c('runout', [26, 4, 0], [40, 18, 16], 'steel'),
        c('hpu_tank', [26, 4, 17], [40, 14, 24], 'blue_paint'),
        c('hpu_motor', [28, 14, 18], [36, 20, 23], 'dark_steel'),
        c('hpu_pump', [36, 14, 19], [39, 18, 22], 'dark_steel'),
        c('oil_line', [-26, 4, 21], [26, 7, 24], 'steel_band'),
        port_panel(m, 'energy_port', 'energy', 'east', 40, 8, 11),
    ]
    for i, z in enumerate((-4, 17)):
        for j, y in enumerate((7, 38)):
            parts.append(c(f'nut_{i}_{j}', [25, y - 1, z - 1], [27, y + 4, z + 4], 'dark_steel'))
    for i, x in enumerate((27, 31, 35, 38)):
        parts.append(c(f'roller_{i}', [x, 18, 1], [x + 2, 19.5, 15], 'pipe'))
    body = g('body', [0, 0, 8], parts)
    ram = g('ram', [-20, 24, 8], [
        c('crosshead', [-20, 12, -2], [-14, 36, 18], 'dark_steel'),
        c('crosshead_hazard', [-20.2, 33, -2.2], [-13.8, 35, 18.2], band('hazard', 'dark_steel')),
        c('ram_rod', [-14, 19, 3], [2, 29, 13], 'pipe'),
    ])
    profile = g('profile', [26, 20.5, 8], [c('profile', [26, 19.5, 6], [40, 21.5, 10], 'aluminium')])
    status = g('status', [21, 41, -6.2], [c('status_lamp', [20, 40, -6.5], [22, 42, -6], 'lamp_green')])
    m.root(name, [body, ram, profile, status])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(profile, m.hide()), (status, m.hide())])
    m.animation(f'animation.{name}.working', 4.0, [
        (ram, [k('position', 0, 0, 0, 0), k('position', 2.8, -14, 0, 0, 'catmullrom'),  # +14 px east
               k('position', 3.6, 0, 0, 0, 'catmullrom'), k('position', 4.0, 0, 0, 0, 'catmullrom')]),
        (profile, [k('scale', 0, 0.01, 1, 1), k('scale', 2.8, 1, 1, 1), k('scale', 3.4, 1, 1, 1),
                   k('scale', 3.41, 0, 0, 0), k('scale', 4.0, 0, 0, 0)]),
        lamp_blink(m, status, 2.0)])
    return m


MACHINES = {f.__name__: f for f in (jaw_crusher, sinter_plant, coking_oven, blast_furnace, bessemer_converter, steam_hammer, blowing_engine, boiler,
                                    ball_mill, leaching_plant, calciner, electrolytic_cell, extrusion_press)}

if __name__ == '__main__':
    out = sys.argv[1]
    for n in sys.argv[2:] or MACHINES:
        model = MACHINES[n]()
        os.makedirs(os.path.join(out, n), exist_ok=True)
        print(n, model.save(os.path.join(out, n, f'{n}.bbmodel'), os.path.join(out, n, f'{n}.png')), 'cubes')
