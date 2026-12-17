"""First drafts of the GeckoLib models of the stage 6 (Titanium alloys) and stage 7 (Composites & Chips) multiblocks,
as Blockbench projects.

    python -I stage6_7_models.py <out dir>            writes <out>/<name>/<name>.bbmodel for every machine
    python -I stage6_7_models.py <out dir> <name>...  only these machines

Coordinates are Blockbench pixels in the centred GeckoLib grid: the controller block is x -8..8, y 0..16, z -8..8, the
front faces north (-z), +x is east. A W x H x D structure with the controller at the bottom of the front row in the
middle column spans x -8 - 16 * (W // 2) .. 8 + 16 * (W // 2), y 0 .. 16 * H, z -8 .. -8 + 16 * D.

Industrial look (references/style.md): stage 6 machines wear the light Aluminium Casing panels, stage 7 machines the
darker blue-grey Titanium Casing panels. Every machine runs on electricity and shows one energy port panel low on a
side or back face; gas, fluid, item and water inputs show their own coloured port panels.

Each machine has the animations idle and working. Glowing parts are hidden while idle.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
from bbmodel import Model, Texture, hexc, shade  # noqa: E402
from stage2_3_models import pulse, spin  # noqa: E402


# ================================================================ texture

def panels(t, name, x0, y0, w, h, hi, base, lo, seam, bolt=None, cell=16):
    """Casing panels, one per block face: a lit top-left and a shaded bottom-right edge, a dark seam, four bolts."""
    t.region(name, x0, y0, w, h)
    hi, base, lo, seam = (hexc(c) for c in (hi, base, lo, seam))
    bolt = hexc(bolt) if bolt else None
    for y in range(h):
        for x in range(w):
            lx, ly = x % cell, y % cell
            if lx == cell - 1 or ly == cell - 1:
                c = seam
            elif lx == 0 or ly == 0:
                c = hi
            elif lx == cell - 2 or ly == cell - 2:
                c = lo
            else:
                c = base
            if bolt and lx in (2, cell - 3) and ly in (2, cell - 3):
                c = bolt
            t.put(x0 + x, y0 + y, c)


def lines(t, name, x0, y0, w, h, cols, vertical=False, width=1):
    """Stripes of the colours in turn: rows (windings, slots) or, with vertical, columns."""
    t.region(name, x0, y0, w, h)
    cols = [hexc(c) for c in cols]
    for y in range(h):
        for x in range(w):
            t.put(x0 + x, y0 + y, cols[((x if vertical else y) // width) % len(cols)])


def hazard(t, name, x0, y0, w, h, a='#ffc440', b='#2e3034', width=4):
    t.region(name, x0, y0, w, h)
    for y in range(h):
        for x in range(w):
            t.put(x0 + x, y0 + y, hexc(a) if ((x + y) // width) % 2 == 0 else hexc(b))


def port_tex(t, name, x0, y0, main, dark, s=12):
    """A port marking: dark rim, casing bevel, then the coloured field with a lighter centre."""
    t.region(name, x0, y0, s, s)
    main, dark = hexc(main), hexc(dark)
    for y in range(s):
        for x in range(s):
            e = min(x, y, s - 1 - x, s - 1 - y)
            if e == 0:
                c = hexc('#2a2c30')
            elif e == 1:
                c = hexc('#a9b0b9') if x == 1 or y == 1 else hexc('#6a7078')
            elif e == 2:
                c = dark
            elif e >= 4:
                c = shade(main, 1.18)
            else:
                c = main
            t.put(x0 + x, y0 + y, c)


def lamp(t, name, x0, y0, bright, main, dark, s=8):
    t.region(name, x0, y0, s, s)
    for y in range(s):
        for x in range(s):
            e = min(x, y, s - 1 - x, s - 1 - y)
            t.put(x0 + x, y0 + y, hexc(dark if e == 0 else main if e == 1 else bright))


def screen(t, name, x0, y0, w, h):
    """A dark screen in a light frame with a few green bars."""
    t.region(name, x0, y0, w, h)
    for y in range(h):
        for x in range(w):
            if x == 0 or y == 0 or x == w - 1 or y == h - 1:
                c = hexc('#a7a7a7')
            else:
                c = hexc('#343438')
                if y % 3 == 1 and 2 <= x < 2 + (7 * y + 11) % (w - 4):
                    c = hexc('#18dd87') if y < h // 2 else hexc('#78c4ff')
            t.put(x0 + x, y0 + y, c)


def gauge(t, name, x0, y0, s=16):
    t.region(name, x0, y0, s, s)
    r = s / 2 - 0.5
    for y in range(s):
        for x in range(s):
            d = ((x - r) ** 2 + (y - r) ** 2) ** 0.5
            if d > r:
                c = hexc('#3a3d42')
            elif d > r - 1.5:
                c = hexc('#a7a7a7')
            else:
                c = hexc('#eceae2')
                if x == y and x <= r:  # the needle
                    c = hexc('#cf443f')
            t.put(x0 + x, y0 + y, c)


def control_panel(t, name, x0, y0, w, h):
    """The light control panel face with a frame, rows of buttons and a small screen."""
    t.region(name, x0, y0, w, h)
    buttons = [hexc(c) for c in ('#18dd87', '#ffc440', '#cf443f', '#78c4ff')]
    for y in range(h):
        for x in range(w):
            if x in (0, w - 1) or y in (0, h - 1):
                c = hexc('#a7a7a7')
            elif 3 <= y <= 8 and 3 <= x <= w - 4:
                c = hexc('#343438') if not (y == 5 and x % 3 == 0) else hexc('#18dd87')
            elif y % 6 == 0 and x % 5 in (1, 2) and y > 9:
                c = buttons[(x // 5 + y // 6) % 4]
            else:
                c = hexc('#ccc9c9') if (x + y) % 7 else hexc('#cfcccc')
            t.put(x0 + x, y0 + y, c)


def chrome(t, name, x0, y0, w, h):
    t.region(name, x0, y0, w, h)
    cols = [hexc(c) for c in ('#e4e9ee', '#d2d8de', '#c3cad2', '#b4bbc4', '#c3cad2', '#d2d8de')]
    for y in range(h):
        for x in range(w):
            c = cols[(y // 2) % len(cols)]
            t.put(x0 + x, y0 + y, shade(c, 0.97 + t.rnd.random() * 0.05))


def atlas(seed):
    """One 256 x 256 atlas per machine with every material of the stage 6 and 7 machines."""
    t = Texture(256, 256, seed=seed)
    panels(t, 'alu', 0, 0, 96, 96, '#e6eaef', '#c9cfd6', '#aab1ba', '#7f868f', '#eef1f4')
    panels(t, 'ti', 96, 0, 96, 96, '#7f8c9c', '#606c7b', '#4b5563', '#313842', '#a3afbd')
    panels(t, 'steel', 192, 0, 64, 96, '#4a4e54', '#3a3d42', '#303338', '#25272b')
    t.bricks('refractory', 0, 96, 64, 64, [hexc(c) for c in ('#c4b8a8', '#bcae9c', '#cabfb0', '#b5a794')],
             hexc('#8a7c6c'), bh=8, bw=16)
    lines(t, 'coil', 64, 96, 32, 32, ['#e2895a', '#c56b3f', '#8c4426'])
    lines(t, 'coil_v', 96, 96, 32, 32, ['#e2895a', '#c56b3f', '#8c4426'], vertical=True)
    t.noise('copper_sheet', 64, 128, 32, 32, [hexc('#c56b3f'), hexc('#bb6439'), hexc('#cf7446')])
    lines(t, 'glass', 96, 128, 32, 32, ['#4f8fa8', '#5a9ab3', '#4f8fa8', '#8fd0e4', '#4f8fa8', '#447f96'],
          vertical=True, width=2)
    hazard(t, 'hazard', 128, 96, 64, 16)
    t.metal_band('pipe', 128, 112, 64, 8, base='#8f969e', light='#b3b9c1', dark='#6a7078', rivet='#a0a7af',
                 rust_chance=0)
    t.metal_band('pipe_dark', 128, 120, 64, 8, base='#4c555d', light='#626b74', dark='#353b41', rivet='#555c64',
                 rust_chance=0)
    chrome(t, 'chrome', 192, 96, 64, 32)
    t.noise('graphite', 128, 128, 32, 64, [hexc('#2b2b2d'), hexc('#333336'), hexc('#28282a')], 0.05,
            [hexc('#4a4a4e')])
    panels(t, 'blue', 160, 128, 48, 48, '#3e6eb4', '#335b95', '#2b4e80', '#244069')
    t.noise('rubber', 208, 128, 32, 32, [hexc('#1e1f21'), hexc('#222325'), hexc('#1b1c1e')])
    t.noise('black', 240, 128, 16, 16, [hexc('#0e0f10'), hexc('#121314')])
    lamp(t, 'lamp_green', 240, 144, '#9affd0', '#27ffa1', '#0e7a4a')
    lamp(t, 'lamp_red', 248, 144, '#ffb0a0', '#e8644d', '#7a2220')
    lamp(t, 'lamp_amber', 240, 152, '#fff0b0', '#ffc440', '#c46812')
    lamp(t, 'lamp_blue', 248, 152, '#d0ecff', '#78c4ff', '#1e5cc8')
    lines(t, 'fibre', 208, 160, 32, 32, ['#1c1c1e', '#2a2a2d', '#232326', '#34343a'])
    t.gradient('silicon', 240, 160, 16, 64, [hexc(c) for c in ('#fffbe8', '#fff0b0', '#ffd060', '#ffa030')])
    for i, (kind, main, dark) in enumerate((('energy', '#18dd87', '#0e8a52'), ('fluid', '#6eebeb', '#148c96'),
                                            ('item', '#c88cff', '#6e32aa'), ('gas', '#ffe65a', '#be9614'),
                                            ('water', '#78c4ff', '#1e5cc8'))):
        port_tex(t, f'port_{kind}', 12 * i, 160, main, dark)
    screen(t, 'screen', 80, 160, 32, 16)
    gauge(t, 'gauge', 112, 160)
    t.gradient('glow', 0, 176, 32, 32, [hexc(c) for c in ('#ffe9a0', '#ffc040', '#ff8a1a', '#e8581a')])
    t.gradient('plasma', 32, 176, 32, 32, [hexc(c) for c in ('#ffffff', '#e0f4ff', '#a8dcff', '#6ab4ff', '#b48cff')])
    t.gradient('molten', 64, 176, 32, 32, [hexc(c) for c in ('#fffbe0', '#fff0b0', '#ffd060', '#ffb030')])
    lines(t, 'heat', 96, 176, 32, 32, ['#e8581a', '#ff8a1a', '#ffb040', '#ff8a1a'])
    # bands round large vessels (up to 40 px across)
    lines(t, 'heat_band', 64, 240, 40, 16, ['#e8581a', '#ff8a1a', '#ffb040', '#ff8a1a'])
    t.gradient('glow_band', 104, 240, 44, 16, [hexc(c) for c in ('#ffe9a0', '#ffc040', '#ff8a1a', '#e8581a')])
    t.noise('dark_band', 148, 240, 44, 16, [hexc('#0e0f10'), hexc('#121314'), hexc('#18191b')])
    control_panel(t, 'panel', 160, 176, 48, 32)
    t.noise('ore', 128, 192, 32, 32, [hexc('#4a4440'), hexc('#55504a'), hexc('#3f3a36')], 0.12,
            [hexc('#8a8f96'), hexc('#b0b6bd')])
    panels(t, 'red', 0, 208, 32, 32, '#e8644d', '#cf443f', '#a8352f', '#7a2622')
    lines(t, 'fibre_white', 32, 208, 32, 32, ['#f0f0ea', '#e0e0d8', '#ebebe4', '#d4d4cc'])
    t.noise('sponge', 64, 208, 32, 32, [hexc('#8a8d90'), hexc('#7a7d80'), hexc('#9a9da0')], 0.15, [hexc('#5a5d60')])
    t.gradient('arc', 96, 208, 32, 32, [hexc(c) for c in ('#ffffff', '#f0e8ff', '#c8b0ff', '#9a7aff')])
    t.noise('slag', 160, 208, 32, 32, [hexc('#2e3a34'), hexc('#26302b'), hexc('#36443c')], 0.08, [hexc('#5a7062')])
    lines(t, 'vpipe', 192, 208, 16, 48, ['#b3b9c1', '#9aa1a9', '#8f969e', '#6a7078'], vertical=True)
    t.noise('water', 208, 192, 32, 32, [hexc('#3f76e4'), hexc('#3a6fd8'), hexc('#4a80ea')], 0.06, [hexc('#a8c8ff')])
    lamp(t, 'pipe_end', 224, 224, '#25272b', '#6a7078', '#8f969e')
    lines(t, 'grate', 0, 240, 64, 16, ['#2a2c30', '#2a2c30', '#6a7078', '#4c555d'])
    return t


# ================================================================ building blocks

PROFILES = {3: ((1.0, 0.42), (0.42, 1.0), (0.78, 0.78)), 2: ((1.0, 0.55), (0.55, 1.0))}


def cyl(m, name, axis, a, b, lo, hi, r, tex, n=None):
    """A round-ish cylinder from crossed cubes. axis y: a, b are x, z; axis x: y, z; axis z: x, y. lo..hi along the
    axis. The cubes' ends are staggered by 0.02 px so their caps do not flicker."""
    n = n or (3 if r >= 5 else 2)
    out = []
    for i, (p, q) in enumerate(PROFILES[n]):
        e = 0.02 * i
        if axis == 'y':
            frm, to = [a - p * r, lo + e, b - q * r], [a + p * r, hi - e, b + q * r]
        elif axis == 'x':
            frm, to = [lo + e, a - p * r, b - q * r], [hi - e, a + p * r, b + q * r]
        else:
            frm, to = [a - p * r, b - q * r, lo + e], [a + p * r, b + q * r, hi - e]
        out.append(m.cube(f'{name}_{i}', frm, to, tex))
    return out


def pipe(m, name, frm, to):
    """A straight pipe; its texture runs along its longest side."""
    s = [to[i] - frm[i] for i in range(3)]
    ax = s.index(max(s))
    if ax == 1:
        tex = {'side': 'vpipe', 'up': 'pipe_end', 'down': 'pipe_end'}
    elif ax == 0:
        tex = {'side': 'pipe', 'east': 'pipe_end', 'west': 'pipe_end'}
    else:
        tex = {'north': 'pipe_end', 'south': 'pipe_end', 'east': 'pipe', 'west': 'pipe', 'up': 'vpipe',
               'down': 'vpipe'}
    return m.cube(name, frm, to, tex)


def port(m, kind, side, plane, a, y, s=12):
    """A port panel of kind energy, fluid, item, gas or water on the face side (north, south, east, west) that lies
    at plane (z for north/south, x for east/west); a is its centre along that face, y its lower edge."""
    h = s / 2
    if side == 'west':
        frm, to = [plane - 0.5, y, a - h], [plane, y + s, a + h]
    elif side == 'east':
        frm, to = [plane, y, a - h], [plane + 0.5, y + s, a + h]
    elif side == 'north':
        frm, to = [a - h, y, plane - 0.5], [a + h, y + s, plane]
    else:
        frm, to = [a - h, y, plane], [a + h, y + s, plane + 0.5]
    return m.cube(f'port_{kind}_{side}', frm, to, f'port_{kind}')


def plinth(m, w, d, tex='steel'):
    """The base plate over the whole footprint (split in two for 5-wide machines, to keep 16 texels per block) and
    a hazard strip along its front."""
    x = 8 + 16 * (w // 2)
    z1 = -8 + 16 * d
    if w <= 3:
        return [m.cube('plinth', [-x, 0, -8], [x, 4, z1], tex), m.cube('hazard', [-x, 1, -8.3], [x, 3.5, -8], 'hazard')]
    return [m.cube('plinth_w', [-x, 0, -8], [0, 4, z1], tex), m.cube('plinth_e', [0, 0, -8], [x, 4, z1], tex),
            m.cube('hazard_w', [-x, 1, -8.3], [0, 3.5, -8], 'hazard'),
            m.cube('hazard_e', [0, 1, -8.3], [x, 3.5, -8], 'hazard')]


def throb(m, bone, length, amount=1.25, peak=None, axes='xyz'):
    """Scale up to amount at time peak (default: the middle) and back, on the given axes."""
    k = m.kf
    p = length / 2 if peak is None else peak
    v = [amount if a in axes else 1 for a in 'xyz']
    return (bone, [k('scale', 0, 1, 1, 1), k('scale', round(p, 3), *v), k('scale', length, 1, 1, 1)])


def flicker_glow(m, bone, length, period=0.5, seq=(1.0, 1.2, 0.85, 1.15, 0.9, 1.25)):
    """A glow that flickers irregularly for the whole animation; ends where it starts, so the loop is seamless."""
    k = m.kf
    n = max(1, round(length / period)) * len(seq)
    step = length / n
    frames = [k('scale', round(i * step, 3), seq[i % len(seq)], seq[i % len(seq)], seq[i % len(seq)])
              for i in range(n)]
    return (bone, frames + [k('scale', length, seq[0], seq[0], seq[0])])


def jitter(m, bone, length, amounts=(0, -0.4, 0.2, -0.3, 0.3, 0)):
    k = m.kf
    n = len(amounts) - 1
    return (bone, [k('position', round(length * i / n, 3), 0, a, 0) for i, a in enumerate(amounts)])


# ================================================================ stage 6: Titanium alloys

def magnet_separator():
    """3 x 3 x 3. Ore runs from the hopper at the back down an inclined chute onto a magnetic drum turning about the
    x axis between two casing cheeks; magnetic grains fall into the front bin, the rest into the back bin."""
    name = 'magnet_separator'
    m = Model(name, atlas(61))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], plinth(m, 3, 3) + [
        c('cheek_w', [-22, 6, 4], [-16, 36, 30], 'alu'),
        c('cheek_e', [16, 6, 4], [22, 36, 30], 'alu'),
        c('drive_cover', [22, 14, 8], [24, 34, 24], 'blue'),
        c('cheek_cap_w', [-22.5, 36, 3.5], [-15.5, 37.5, 30.5], 'steel'),
        c('cheek_cap_e', [15.5, 36, 3.5], [22.5, 37.5, 30.5], 'steel'),
        c('bin_front', [-15, 4, -6], [15, 18, 10], {'side': 'steel', 'up': 'ore'}),
        c('bin_front_lip', [-15.5, 17, -6.5], [15.5, 19, -5.5], 'pipe_dark'),
        c('divider', [-15, 4, 10], [15, 16, 22], 'alu'),
        c('splitter', [-15, 16, 15], [15, 17.8, 16.5], 'pipe_dark'),
        c('bin_back', [-15, 4, 22], [15, 18, 38], {'side': 'steel', 'up': 'ore'}),
        c('bin_back_lip', [-15.5, 17, 37.5], [15.5, 19, 38.5], 'pipe_dark'),
        c('chute', [-10, 36, 18], [10, 37, 30], {'side': 'steel', 'up': 'ore'}, origin=[0, 36.5, 24],
          rotation=[-22.5, 0, 0]),
        c('chute_rail_w', [-11, 36, 18], [-10, 39, 30], 'alu', origin=[0, 36.5, 24], rotation=[-22.5, 0, 0]),
        c('chute_rail_e', [10, 36, 18], [11, 39, 30], 'alu', origin=[0, 36.5, 24], rotation=[-22.5, 0, 0]),
        c('cross_beam', [-16, 36, 30], [16, 39, 33], 'alu'),
        c('hopper_neck', [-8, 39, 27], [8, 44, 35], 'alu'),
        c('hopper', [-12, 44, 23], [12, 48, 39], {'side': 'alu', 'up': 'ore', 'down': 'alu'}),
        c('hopper_post_w', [-14, 18, 36], [-11, 44, 39], 'alu'),
        c('hopper_post_e', [11, 18, 36], [14, 44, 39], 'alu'),
        c('grate_w', [-22.1, 22, 12], [-22, 34, 26], 'grate'),
        port(m, 'energy', 'west', -22, 17, 8),
        port(m, 'item', 'south', 38, 0, 5),
    ])
    drum = g('drum', [0, 26, 16], cyl(m, 'drum', 'x', 26, 16, -15, 15, 8, 'chrome')
             + cyl(m, 'coil_w', 'x', 26, 16, -15.5, -11, 8.4, 'coil_v')
             + cyl(m, 'coil_e', 'x', 26, 16, 11, 15.5, 8.4, 'coil_v') + [
        c('bar_top', [-11, 33.9, 14.5], [11, 34.5, 17.5], 'red'),
        c('bar_bottom', [-11, 17.5, 14.5], [11, 18.1, 17.5], 'red'),
        c('bar_front', [-11, 24.5, 7.5], [11, 27.5, 8.1], 'red'),
        c('bar_back', [-11, 24.5, 23.9], [11, 27.5, 24.5], 'red'),
        pipe(m, 'axle', [-20, 25, 15], [20, 27, 17]),
    ])
    light = g('light', [-19, 31.5, 4], [c('light', [-20.5, 30, 3.4], [-17.5, 33, 4], 'lamp_green')])
    m.root(name, [body, drum, light])
    m.animation(f'animation.{name}.idle', 1.0, [(light, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, [spin(m, drum, 'x', 2.0), throb(m, light, 2.0, 1.3)])
    return m


def slag_furnace():
    """3 x 4 x 3. An electric smelting furnace: a round steel vessel lined with refractory, three graphite electrodes
    through the roof held by arms from a mast at the back, a door with a sight window and the slag tap in front."""
    name = 'slag_furnace'
    m = Model(name, atlas(62))
    c, g = m.cube, m.group
    parts = plinth(m, 3, 3)
    parts += cyl(m, 'vessel', 'y', 0, 16, 4, 28, 20, 'steel')
    parts += cyl(m, 'band', 'y', 0, 16, 10, 13, 20.4, 'steel')
    parts += cyl(m, 'rim', 'y', 0, 16, 28, 30, 20.6, 'steel')
    parts += cyl(m, 'roof', 'y', 0, 16, 30, 34, 18, 'refractory')
    parts += cyl(m, 'dome', 'y', 0, 16, 34, 37, 12, 'refractory')
    parts += [
        c('mast', [-8, 4, 34], [8, 60, 40], 'alu'),
        c('mast_cap', [-8.5, 60, 33.5], [8.5, 62, 40.5], 'steel'),
        c('door', [-6, 16, -4.6], [6, 26, -4], 'steel'),
        c('door_hinge', [6, 17, -4.8], [7, 25, -4], 'pipe_dark'),
        c('tap_spout', [-2, 12, -8], [2, 15, -4], {'side': 'steel', 'up': 'slag'}),
        c('slag_pot', [-4, 4, -8], [4, 8, -4.2], {'side': 'steel', 'up': 'slag'}),
        c('cabinet', [-24, 4, 26], [-14, 32, 40], 'alu'),
        c('cabinet_grate', [-23, 8, 25.7], [-15, 24, 26], 'grate'),
        pipe(m, 'cable_up', [-13, 32, 35], [-11, 47, 37]),
        pipe(m, 'cable_over', [-13, 44.5, 35], [-8, 46.5, 37]),
        c('water_box', [18.5, 4, 4], [24, 16, 16], 'alu'),
        pipe(m, 'water_riser', [19, 16, 8.5], [22, 31, 11.5]),
        port(m, 'energy', 'west', -24, 33, 6),
        port(m, 'water', 'east', 24, 10, 4),
    ]
    electrodes = []
    for i, (ex, ez) in enumerate(((0, 9), (-6, 20), (6, 20))):
        parts += [c(f'collar_{i}', [ex - 3, 37, ez - 3], [ex + 3, 38.5, ez + 3], 'copper_sheet'),
                  c(f'arm_{i}', [ex - 1.5, 49, ez + 3], [ex + 1.5, 52, 34], 'alu'),
                  c(f'bus_{i}', [ex - 1, 52, ez + 3], [ex + 1, 53, 34], 'copper_sheet')]
        electrodes += [c(f'electrode_{i}', [ex - 2, 38.5, ez - 2], [ex + 2, 58, ez + 2], 'graphite'),
                       c(f'clamp_{i}', [ex - 3, 48, ez - 3], [ex + 3, 51, ez + 3], 'copper_sheet')]
    body = g('body', [0, 0, 16], parts)
    elec = g('electrodes', [0, 38, 16], electrodes)
    arcs = g('arcs', [0, 39, 16], [c(f'arc_{i}', [ex - 2.5, 38.5, ez - 2.5], [ex + 2.5, 40.5, ez + 2.5], 'arc')
                                   for i, (ex, ez) in enumerate(((0, 9), (-6, 20), (6, 20)))])
    window = g('window', [0, 21, -4.7], [c('window', [-4, 18, -4.8], [4, 24, -4.6], 'molten')])
    pour = g('pour', [0, 12, -6], [c('pour', [-1, 8, -7], [1, 12, -5], 'molten')])
    light = g('light', [-19.5, 28.5, 26], [c('light', [-21, 27, 25.4], [-18, 30, 26], 'lamp_amber')])
    m.root(name, [body, elec, arcs, window, pour, light])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(arcs, m.hide()), (window, m.hide()), (pour, m.hide()),
                                                 (light, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, [
        flicker_glow(m, arcs, 2.0, 0.4), pulse(m, window, 2.0, 1.1), jitter(m, elec, 2.0, (0, -0.3, 0.2, -0.2, 0)),
        (pour, [k('scale', 0, 1, 1, 1), k('scale', 0.5, 1, 1.1, 1), k('scale', 1.0, 0.8, 1, 0.8),
                k('scale', 1.5, 1.1, 1.05, 1.1), k('scale', 2.0, 1, 1, 1)]),
        throb(m, light, 2.0, 1.3)])
    return m


def chlorinator():
    """3 x 4 x 3. A tall fluidised-bed reactor column; chlorine comes in at the bottom through the gas manifold on the
    east side, the offgas pipe climbs to the condenser across the top, which drains TiCl4 into the receiver."""
    name = 'chlorinator'
    m = Model(name, atlas(63))
    c, g = m.cube, m.group
    parts = plinth(m, 3, 3)
    parts += cyl(m, 'skirt', 'y', 0, 16, 4, 10, 11, 'steel')
    parts += cyl(m, 'column', 'y', 0, 16, 10, 52, 10, 'alu')
    parts += cyl(m, 'flange_low', 'y', 0, 16, 22, 24, 11, 'steel')
    parts += cyl(m, 'flange_high', 'y', 0, 16, 38, 40, 11, 'steel')
    parts += cyl(m, 'dome', 'y', 0, 16, 52, 55, 7, 'alu')
    parts += cyl(m, 'condenser', 'x', 58, 32, -16, 16, 5, 'alu')
    parts += cyl(m, 'cap_w', 'x', 58, 32, -18, -16, 5.5, 'steel')
    parts += cyl(m, 'cap_e', 'x', 58, 32, 16, 18, 5.5, 'steel')
    parts += [
        c('sight_frame', [-3.5, 14, 5.4], [3.5, 22, 6], 'steel'),
        c('gauge', [-2, 28, 5.5], [2, 32, 6], 'gauge'),
        c('gas_box', [18.5, 4, 8], [24, 16, 24], 'alu'),
        pipe(m, 'gas_pipe', [10, 6, 14.5], [18.5, 9, 17.5]),
        c('cabinet_e', [14, 4, 28], [24, 24, 40], 'alu'),
        c('screen', [15, 13, 27.5], [23, 20, 28], 'screen'),
        c('receiver', [-24, 4, 28], [-14, 22, 40], 'alu'),
        c('receiver_grate', [-23, 6, 27.7], [-15, 18, 28], 'grate'),
        c('leg_w', [-17, 22, 33], [-14, 53, 36], 'alu'),
        c('leg_e', [14, 24, 33], [17, 53, 36], 'alu'),
        pipe(m, 'offgas_riser', [-1.5, 55, 14.5], [1.5, 59.5, 17.5]),
        pipe(m, 'offgas_run', [-1.5, 56.5, 17.5], [1.5, 59.5, 28]),
        pipe(m, 'drain', [-20, 22, 30.5], [-17, 58, 33.5]),
        pipe(m, 'water_return', [18, 24, 29], [21, 58, 32]),
        c('platform', [-12, 38.5, -1], [12, 39.5, 8], 'grate'),
        c('rail', [-12, 39.5, -1.5], [12, 44, -1], 'hazard'),
        port(m, 'gas', 'east', 24, 16, 4),
        port(m, 'energy', 'east', 24, 34, 6),
        port(m, 'fluid', 'west', -24, 34, 6),
    ]
    body = g('body', [0, 0, 16], parts)
    sight = g('sight', [0, 18, 5.35], [c('sight', [-2.5, 15, 5.3], [2.5, 21, 5.4], 'glow')])
    light = g('light', [18.5, 22.25, 27.7], [c('light', [17, 21, 27.4], [20, 23.5, 28], 'lamp_amber')])
    m.root(name, [body, sight, light])
    m.animation(f'animation.{name}.idle', 1.0, [(sight, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, [flicker_glow(m, sight, 2.0, 0.5, (1.0, 1.1, 0.9, 1.05)),
                                                   throb(m, light, 2.0, 1.4)])
    return m


def kroll_reactor():
    """3 x 4 x 3. A sealed steel retort stands in a furnace shell with heater bands; argon (gas, west) and TiCl4
    (fluid, east) come in through flanged pipes in the lid; molten MgCl2 is drawn at the back."""
    name = 'kroll_reactor'
    m = Model(name, atlas(64))
    c, g = m.cube, m.group
    parts = plinth(m, 3, 3)
    parts += cyl(m, 'shell', 'y', 0, 16, 4, 44, 18, 'alu')
    for i, y0 in enumerate((12, 22, 32)):
        parts += cyl(m, f'band_{i}', 'y', 0, 16, y0, y0 + 3, 18.3, 'steel')
    parts += cyl(m, 'top_ring', 'y', 0, 16, 44, 46, 19, 'steel')
    parts += cyl(m, 'retort', 'y', 0, 16, 46, 53, 12, 'steel')
    parts += cyl(m, 'lid_flange', 'y', 0, 16, 53, 55, 14, 'steel')
    parts += cyl(m, 'lid', 'y', 0, 16, 55, 57, 12, 'steel')
    for side, s, kind in (('w', -1, 'gas'), ('e', 1, 'fluid')):
        parts += [
            pipe(m, f'riser_{side}', [s * 6 - 1.5, 57, 6.5], [s * 6 + 1.5, 62, 9.5]),
            c(f'flange_{side}', [s * 6 - 2.5, 58, 5.5], [s * 6 + 2.5, 59, 10.5], 'pipe_dark'),
            pipe(m, f'run_{side}', [min(s * 4.5, s * 22.5), 59, 6.5], [max(s * 4.5, s * 22.5), 62, 9.5]),
            pipe(m, f'down_{side}', [min(s * 19.5, s * 22.5), 16, 6.5], [max(s * 19.5, s * 22.5), 59, 9.5]),
            c(f'box_{side}', [min(s * 18.5, s * 24), 4, 0], [max(s * 18.5, s * 24), 16, 12], 'alu'),
            port(m, kind, 'west' if s < 0 else 'east', s * 24, 6, 4),
        ]
    parts += [
        c('lug', [-1, 57, 15], [1, 60, 17], 'steel'),
        c('gauge', [2, 57, 20], [6, 61, 21], 'gauge'),
        c('hatch', [-5, 14, -2.5], [5, 30, -2], 'steel'),
        c('hatch_handle', [-1, 21, -3.5], [1, 23, -2.5], 'pipe'),
        c('cabinet', [-24, 4, 28], [-12, 30, 40], 'alu'),
        c('screen', [-22, 18, 27.5], [-14, 24, 28], 'screen'),
        c('drain_box', [-6, 4, 34.5], [6, 16, 40], 'alu'),
        pipe(m, 'drain', [-1.5, 16, 33], [1.5, 19, 38]),
        port(m, 'energy', 'west', -24, 34, 6),
        port(m, 'fluid', 'south', 40, 0, 4),
    ]
    body = g('body', [0, 0, 16], parts)
    band = {'side': 'heat_band', 'up': 'steel', 'down': 'steel'}
    heaters = [g(f'heater_{i}', [0, y0 + 1.5, 16], cyl(m, f'heater_{i}', 'y', 0, 16, y0 + 0.5, y0 + 2.5, 18.6, band))
               for i, y0 in enumerate((12, 22, 32))]
    light = g('light', [-20.5, 26.5, 27.7], [c('light', [-22, 25, 27.4], [-19, 28, 28], 'lamp_amber')])
    m.root(name, heaters + [body, light])
    m.animation(f'animation.{name}.idle', 1.0, [(h, m.hide()) for h in heaters] + [(light, m.hide())])
    m.animation(f'animation.{name}.working', 3.0,
                [throb(m, h, 3.0, 0.55, peak=0.5 + i, axes='y') for i, h in enumerate(heaters)]
                + [throb(m, light, 3.0, 1.3)])
    return m


def vacuum_remelter():
    """3 x 5 x 3, the gate of stage 6. A vacuum arc remelting furnace: a water-cooled copper crucible at the bottom
    with a sight window on the arc, a tall vacuum chamber, the electrode ram between two guide posts on top, the
    vacuum pump on the west side and the power cabinet at the back."""
    name = 'vacuum_remelter'
    m = Model(name, atlas(65))
    c, g = m.cube, m.group
    parts = plinth(m, 3, 3)
    parts += cyl(m, 'jacket', 'y', 0, 16, 4, 18, 12, 'blue')
    parts += cyl(m, 'crucible_rim', 'y', 0, 16, 18, 20, 12.5, 'copper_sheet')
    parts += cyl(m, 'window_ring', 'y', 0, 16, 20, 27, 11, 'steel')
    parts += cyl(m, 'chamber', 'y', 0, 16, 27, 58, 9, 'alu')
    for i, y0 in enumerate((27, 42, 56)):
        parts += cyl(m, f'flange_{i}', 'y', 0, 16, y0, y0 + 2, 10.5, 'steel')
    parts += cyl(m, 'head', 'y', 0, 16, 58, 62, 10, 'steel')
    parts += cyl(m, 'pump_motor', 'x', 22, 14, -24, -15, 4, 'steel')
    parts += [
        c('window_frame', [-4.5, 21, 4.5], [4.5, 26, 5.02], 'steel'),
        c('post_w', [-10, 62, 14], [-7, 76, 18], 'alu'),
        c('post_e', [7, 62, 14], [10, 76, 18], 'alu'),
        c('crosshead', [-11, 76, 13], [11, 80, 19], 'alu'),
        c('ram_motor', [11, 72, 13], [16, 80, 19], 'blue'),
        c('pump', [-24, 4, 6], [-14, 18, 22], 'blue'),
        c('pump_grate', [-24.1, 6, 8], [-24, 16, 20], 'grate'),
        pipe(m, 'vacuum_up', [-21, 18, 18.5], [-17, 36, 22.5]),
        pipe(m, 'vacuum_run', [-21, 32, 18.5], [-8, 36, 22.5]),
        c('cabinet', [14, 4, 28], [24, 28, 40], 'alu'),
        c('screen', [15, 18, 27.5], [23, 24, 28], 'screen'),
        c('water_box', [18.5, 4, 0], [24, 16, 12], 'alu'),
        pipe(m, 'water_in', [8, 7, 6], [18.5, 10, 9]),
        pipe(m, 'water_out', [8, 12, 3], [18.5, 15, 6]),
        port(m, 'energy', 'east', 24, 34, 6),
        port(m, 'water', 'east', 24, 6, 4),
    ]
    body = g('body', [0, 0, 16], parts)
    ram = g('ram', [0, 62, 16], [c('rod', [-1.5, 58, 14.5], [1.5, 74, 17.5], 'chrome'),
                                 c('clamp', [-7, 70, 13], [7, 73, 19], 'steel'),
                                 c('clamp_cable', [-1, 73, 15], [1, 76, 17], 'rubber')])
    arc = g('arc', [0, 23.5, 4.45], [c('arc', [-3.5, 21.5, 4.4], [3.5, 25.5, 4.5], 'plasma')])
    light = g('light', [19.5, 26, 27.7], [c('light', [18, 25, 27.4], [21, 27, 28], 'lamp_green')])
    m.root(name, [body, ram, arc, light])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(arc, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', 8.0, [
        (ram, [k('position', 0, 0, 0, 0), k('position', 7.5, 0, -8, 0), k('position', 8.0, 0, 0, 0)]),
        flicker_glow(m, arc, 8.0, 0.5), throb(m, light, 8.0, 1.3)])
    return m


def rolling_mill():
    """5 x 3 x 2. A 4-high stand in the middle: two blue housings with chocks, work rolls and backup rolls whose axes
    run along z, so the strip runs west to east over the entry and exit roller tables. The pinion stand behind the
    rolls is driven by the motor at the back, next to the power cabinet."""
    name = 'rolling_mill'
    m = Model(name, atlas(66))
    c, g = m.cube, m.group
    parts = plinth(m, 5, 2)
    rolls = ((12, 6, -1), (21, 3, 1), (28, 3, -1), (37, 6, 1))  # centre y, radius, direction
    for zf, zb, tag in ((-4, 0, 'front'), (12, 16, 'back')):
        parts += [c(f'post_w_{tag}', [-11, 4, zf], [-6, 43, zb], 'blue'),
                  c(f'post_e_{tag}', [6, 4, zf], [11, 43, zb], 'blue'),
                  c(f'beam_{tag}', [-11, 43, zf], [11, 48, zb], 'blue'),
                  c(f'sill_{tag}', [-6, 4, zf], [6, 6, zb], 'blue')]
        for i, (yc, r, _) in enumerate(rolls):
            h = 5 if r == 6 else 3
            parts.append(c(f'chock_{tag}_{i}', [-6, yc - h, zf + 0.2], [6, yc + h, zb - 0.2], 'steel'))
    parts += [
        c('pinion_stand', [-12, 4, 18], [12, 44, 24], 'alu'),
        c('pinion_cap', [-12.5, 44, 17.5], [12.5, 46, 24], 'steel'),
        pipe(m, 'coupling', [12, 11, 18], [14, 13, 20]),
        c('terminal_box', [18, 16, 16], [23, 20, 21], 'alu'),
        c('cabinet', [28, 4, 14], [40, 20, 24], 'alu'),
        c('table_in', [-40, 4, -2], [-12, 20, 12], 'steel'),
        c('rail_in_n', [-40, 20, -2], [-12, 23, -1], 'alu'),
        c('rail_in_s', [-40, 20, 11], [-12, 23, 12], 'alu'),
        c('table_out', [12, 4, -2], [40, 20, 12], 'steel'),
        c('rail_out_n', [12, 20, -2], [40, 23, -1], 'alu'),
        c('rail_out_s', [12, 20, 11], [40, 23, 12], 'alu'),
        port(m, 'item', 'west', -40, 5, 6),
        port(m, 'item', 'east', 40, 5, 6),
        port(m, 'energy', 'south', 24, 34, 5),
    ]
    parts += cyl(m, 'motor', 'x', 12, 19, 14, 27, 5, 'blue')
    parts += cyl(m, 'motor_bell', 'x', 12, 19, 27, 28, 4, 'steel')
    body = g('body', [0, 0, 8], parts)
    roll_bones = []
    for i, (yc, r, _) in enumerate(rolls):
        cubes = cyl(m, f'roll_{i}', 'z', 0, yc, 0.2, 11.8, r, 'chrome')
        if r == 3:
            cubes.append(c(f'spindle_{i}', [-1, yc - 1, 12], [1, yc + 1, 18], 'steel'))
        roll_bones.append(g(f'roll_{i}', [0, yc, 6], cubes))
    rollers = [g(f'roller_{j}', [x, 22, 5], cyl(m, f'roller_{j}', 'z', x, 22, -1, 11, 2, 'chrome'))
               for j, x in enumerate((-36, -30, -24, -18, 18, 24, 30, 36))]
    strip = g('strip', [0, 24, 5], [c('strip_w', [-38, 24, 1], [0, 24.8, 9], 'pipe'),
                                    c('strip_e', [0, 24.02, 1], [38, 24.78, 9], 'pipe')])
    light = g('light', [36.5, 16.5, 13.7], [c('light', [35, 15, 13.4], [38, 18, 14], 'lamp_green')])
    m.root(name, [body, strip, light] + roll_bones + rollers)
    m.animation(f'animation.{name}.idle', 1.0, [(strip, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', 2.0,
                [spin(m, b, 'z', 2.0, d * (2 if r == 3 else 1)) for b, (_, r, d) in zip(roll_bones, rolls)]
                + [spin(m, b, 'z', 2.0, 3) for b in rollers] + [throb(m, light, 2.0, 1.3)])
    return m


# ================================================================ stage 7: Composites & Chips

def arc_furnace():
    """3 x 4 x 3. A submerged-arc furnace: a refractory shell, a roof with three big graphite electrodes in copper
    contact shoes and holders, a fume hood on four posts above it, the transformer at the back west."""
    name = 'arc_furnace'
    m = Model(name, atlas(71))
    c, g = m.cube, m.group
    parts = plinth(m, 3, 3)
    parts += cyl(m, 'shell', 'y', 0, 16, 4, 28, 19, 'refractory')
    parts += cyl(m, 'band_low', 'y', 0, 16, 8, 10, 19.4, 'steel')
    parts += cyl(m, 'band_high', 'y', 0, 16, 22, 24, 19.4, 'steel')
    parts += cyl(m, 'slit', 'y', 0, 16, 28, 30, 16.5, {'side': 'dark_band', 'up': 'steel', 'down': 'steel'})
    parts += cyl(m, 'roof', 'y', 0, 16, 30, 34, 17, 'ti')
    parts += cyl(m, 'roof_cap', 'y', 0, 16, 34, 36, 11, 'ti')
    for sx, wx in ((-1, 'w'), (1, 'e')):
        for sz, (z0, z1) in (('n', (-8, -4)), ('s', (36, 40))):
            parts.append(c(f'post_{wx}_{sz}', [min(sx * 20, sx * 24), 4, z0], [max(sx * 20, sx * 24), 52, z1], 'ti'))
    parts += [
        c('skirt_n', [-24, 52, -8], [24, 58, -4], 'ti'),
        c('skirt_s', [-24, 52, 36], [24, 58, 40], 'ti'),
        c('skirt_w', [-24, 52, -4], [-20, 58, 36], 'ti'),
        c('skirt_e', [20, 52, -4], [24, 58, 36], 'ti'),
        c('hood', [-20, 56, -4], [20, 58, 36], {'side': 'ti', 'up': 'ti', 'down': 'steel'}),
        c('duct', [-5, 58, 24], [5, 64, 40], 'ti'),
        c('duct_grate', [-4, 64, 26], [4, 64.1, 38], 'grate'),
        pipe(m, 'charge_w', [-14, 34, 26], [-11, 56, 29]),
        pipe(m, 'charge_e', [11, 34, 26], [14, 56, 29]),
        c('transformer', [-20, 4, 24], [-8, 30, 38], 'ti'),
        c('transformer_grate', [-19, 8, 23.7], [-9, 24, 24], 'grate'),
        c('taphole', [-3, 8, -3.6], [3, 13, -3], 'steel'),
        c('launder', [-2, 4, -8], [2, 8, -3], {'side': 'refractory', 'up': 'slag'}),
        port(m, 'energy', 'west', -20, 31, 6),
    ]
    body = g('body', [0, 0, 16], parts)
    electrodes = []
    for i, (ex, ez) in enumerate(((0, 9), (-6, 20), (6, 20))):
        electrodes.append(g(f'electrode_{i}', [ex, 34, ez], [
            c(f'electrode_{i}', [ex - 3, 34, ez - 3], [ex + 3, 62, ez + 3], 'graphite'),
            c(f'shoe_{i}', [ex - 4, 36, ez - 4], [ex + 4, 40, ez + 4], 'copper_sheet'),
            c(f'holder_{i}', [ex - 4, 44, ez - 4], [ex + 4, 47, ez + 4], 'ti')]))
    arc = g('arc', [0, 29, 16], cyl(m, 'arc', 'y', 0, 16, 28.05, 29.95, 17.5,
                                    {'side': 'glow_band', 'up': 'steel', 'down': 'steel'}))
    tap = g('tap', [0, 10.5, -3.7], [c('tap', [-2, 9, -3.8], [2, 12, -3.6], 'molten')])
    light = g('light', [-12.5, 27.5, 23.8], [c('light', [-14, 26, 23.6], [-11, 29, 24], 'lamp_red')])
    m.root(name, [body, arc, tap, light] + electrodes)
    m.animation(f'animation.{name}.idle', 1.0, [(arc, m.hide()), (tap, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, [
        flicker_glow(m, arc, 2.0, 0.5, (1.0, 1.03, 0.98, 1.02, 0.99, 1.04)),
        jitter(m, electrodes[0], 2.0, (0, -0.4, 0.2, -0.3, 0.3, 0)),
        jitter(m, electrodes[1], 2.0, (0, 0.3, -0.3, 0.2, -0.4, 0)),
        jitter(m, electrodes[2], 2.0, (0, -0.2, 0.4, -0.4, 0.1, 0)),
        pulse(m, tap, 2.0, 1.1), throb(m, light, 2.0, 1.3)])
    return m


def carbon_oven():
    """5 x 3 x 3. A long tube furnace along x with three heating zones whose windows glow brighter towards the east;
    the white precursor fibre unwinds from the west spool and the black carbon fibre winds onto the east spool."""
    name = 'carbon_oven'
    m = Model(name, atlas(72))
    c, g = m.cube, m.group
    parts = plinth(m, 5, 3)
    parts += cyl(m, 'tube', 'x', 24, 16, -24, 24, 12, 'ti')
    parts += cyl(m, 'flange_w', 'x', 24, 16, -26, -24, 13, 'steel')
    parts += cyl(m, 'flange_e', 'x', 24, 16, 24, 26, 13, 'steel')
    for i, x in enumerate((-17, 0, 17)):
        parts.append(c(f'saddle_{i}', [x - 3, 4, 8], [x + 3, 14, 24], 'ti'))
    zones = []
    for i, (x0, tex) in enumerate(((-21, 'heat'), (-6, 'glow'), (9, 'molten'))):
        parts.append(c(f'frame_{i}', [x0, 19.5, 3.5], [x0 + 12, 28.5, 4.02], 'steel'))
        zones.append(g(f'zone_{i}', [x0 + 6, 24, 3.4], [c(f'zone_{i}', [x0 + 1, 20.5, 3.3], [x0 + 11, 27.5, 3.5], tex)]))
    for side, s in (('w', -1), ('e', 1)):
        x = s * 33.5
        parts += [c(f'stand_{side}_n', [x - 1.5, 4, 3], [x + 1.5, 19, 5], 'ti'),
                  c(f'stand_{side}_s', [x - 1.5, 4, 27], [x + 1.5, 19, 29], 'ti')]
    parts += [
        pipe(m, 'stack_w', [-13, 36, 14.5], [-10, 46, 17.5]),
        pipe(m, 'stack_e', [10, 36, 14.5], [13, 46, 17.5]),
        c('cabinet', [-12, 4, 30], [12, 30, 40], 'ti'),
        c('cabinet_screen', [-10, 30, 32], [10, 30.1, 38], 'screen'),
        pipe(m, 'nitrogen', [-1.5, 30, 25], [1.5, 33, 32]),
        c('console', [-8, 4, -7], [8, 11, 2], 'ti'),
        c('console_panel', [-7, 11, -6], [7, 11.5, 1], 'panel'),
        c('tow_w', [-33.5, 23.5, 15], [-24, 24.5, 17], 'fibre_white'),
        c('tow_e', [24, 23.5, 15], [33.5, 24.5, 17], 'fibre'),
        port(m, 'energy', 'south', 40, -6, 5),
        port(m, 'gas', 'south', 40, 6, 5),
    ]
    body = g('body', [0, 0, 16], parts)
    spools = []
    for side, s, tex in (('w', -1, 'fibre_white'), ('e', 1, 'fibre')):
        x = s * 33.5
        spools.append(g(f'spool_{side}', [x, 18, 16], cyl(m, f'spool_{side}', 'z', x, 18, 8, 24, 6, tex)
                        + cyl(m, f'spool_{side}_n', 'z', x, 18, 6, 8, 7, 'steel')
                        + cyl(m, f'spool_{side}_s', 'z', x, 18, 24, 26, 7, 'steel')
                        + [c(f'axle_{side}', [x - 1, 17, 4], [x + 1, 19, 28], 'chrome')]))
    light = g('light', [0, 12, -4], [c('light', [-1, 11.5, -5], [1, 13, -3], 'lamp_green')])
    m.root(name, [body, light] + zones + spools)
    m.animation(f'animation.{name}.idle', 1.0, [(z, m.hide()) for z in zones] + [(light, m.hide())])
    m.animation(f'animation.{name}.working', 4.0,
                [spin(m, b, 'z', 4.0) for b in spools]
                + [throb(m, z, 4.0, 1.12, peak=1.0 + i, axes='xy') for i, z in enumerate(zones)]
                + [throb(m, light, 4.0, 1.3)])
    return m


def resin_reactor():
    """3 x 4 x 3. A jacketed stainless reactor vessel on four legs, the agitator motor with its coupling on top, feed
    pipes from the fluid (west) and item (east) inputs, a gauge panel in front, the drive cabinet at the back."""
    name = 'resin_reactor'
    m = Model(name, atlas(73))
    c, g = m.cube, m.group
    parts = plinth(m, 3, 3)
    for i, (x, z) in enumerate(((-10, 6), (10, 6), (-10, 26), (10, 26))):
        parts.append(c(f'leg_{i}', [x - 1.5, 4, z - 1.5], [x + 1.5, 14, z + 1.5], 'ti'))
    parts += cyl(m, 'dish', 'y', 0, 16, 10, 13, 9, 'chrome')
    parts += cyl(m, 'vessel', 'y', 0, 16, 13, 45, 13, 'chrome')
    parts += cyl(m, 'jacket', 'y', 0, 16, 16, 38, 14, 'ti')
    parts += cyl(m, 'jacket_flange', 'y', 0, 16, 38, 39.5, 14.5, 'steel')
    parts += cyl(m, 'dome', 'y', 0, 16, 45, 48, 10, 'chrome')
    parts += cyl(m, 'motor', 'y', 0, 16, 55, 62, 4, 'blue')
    parts += [
        c('gearbox', [-4, 48, 12], [4, 52, 20], 'ti'),
        c('motor_flange', [-4.5, 54.5, 11.5], [4.5, 55.5, 20.5], 'steel'),
        c('lantern_w', [-4, 52, 15], [-3, 54.5, 17], 'steel'),
        c('lantern_e', [3, 52, 15], [4, 54.5, 17], 'steel'),
        pipe(m, 'feed_w_riser', [-8, 46, 14.5], [-5, 54, 17.5]),
        pipe(m, 'feed_w_run', [-22, 51, 14.5], [-8, 54, 17.5]),
        pipe(m, 'feed_w_down', [-22, 18, 14.5], [-19, 51, 17.5]),
        pipe(m, 'feed_e_riser', [5, 46, 14.5], [8, 54, 17.5]),
        pipe(m, 'feed_e_run', [8, 51, 14.5], [22, 54, 17.5]),
        pipe(m, 'feed_e_down', [19, 18, 14.5], [22, 51, 17.5]),
        c('box_w', [-24, 4, 8], [-18, 18, 24], 'ti'),
        c('box_e', [18, 4, 8], [24, 18, 24], 'ti'),
        c('cabinet', [12, 4, 28], [24, 28, 40], 'ti'),
        c('cabinet_grate', [13, 8, 27.7], [23, 20, 28], 'grate'),
        c('conduit_up', [16, 28, 32], [18, 58, 34], 'rubber'),
        c('conduit_back', [16, 56, 17.5], [18, 58, 32], 'rubber'),
        c('conduit_over', [4, 56, 15.5], [16, 58, 17.5], 'rubber'),
        c('gauge_panel', [-5.5, 22, 1.5], [5.5, 32, 2.02], 'panel'),
        c('gauge', [-4.5, 25, 1.3], [-0.5, 29, 1.5], 'gauge'),
        pipe(m, 'drain', [-1.5, 4, 14.5], [1.5, 10, 17.5]),
        c('drain_wheel', [-3, 6.5, 13.5], [3, 7.5, 14.5], 'red'),
        port(m, 'fluid', 'west', -24, 16, 5),
        port(m, 'item', 'east', 24, 16, 5),
        port(m, 'energy', 'east', 24, 34, 6),
    ]
    body = g('body', [0, 0, 16], parts)
    coupling = g('coupling', [0, 52, 16], [c('shaft', [-1, 52, 15], [1, 55, 17], 'chrome'),
                                           c('hub_a', [-2.5, 53, 15.4], [2.5, 54, 16.6], 'hazard'),
                                           c('hub_b', [-0.6, 53, 13.5], [0.6, 54, 18.5], 'steel')])
    fan = g('fan', [0, 62, 16], [c('blade_a', [-3.5, 62, 15.4], [3.5, 62.8, 16.6], 'steel'),
                                 c('blade_b', [-0.6, 62, 12.5], [0.6, 62.8, 19.5], 'steel'),
                                 c('fan_hub', [-1, 62, 15], [1, 63.5, 17], 'red')])
    light = g('light', [2.5, 27.5, 1.4], [c('light', [1, 26, 1.3], [4, 29, 1.5], 'lamp_green')])
    m.root(name, [body, coupling, fan, light])
    m.animation(f'animation.{name}.idle', 1.0, [(light, m.hide())])
    m.animation(f'animation.{name}.working', 1.0, [spin(m, coupling, 'y', 1.0), spin(m, fan, 'y', 1.0, 2),
                                                   throb(m, light, 1.0, 1.3)])
    return m


def siemens_reactor():
    """3 x 5 x 3. A tall domed steel bell on a base plate; trichlorosilane and hydrogen come in through the gas port
    on the west, the offgas leaves through the gas port on the east; a viewing port shows the glowing silicon rods.
    Cooling water and the power cabinet are at the back."""
    name = 'siemens_reactor'
    m = Model(name, atlas(74))
    c, g = m.cube, m.group
    parts = plinth(m, 3, 3)
    parts += cyl(m, 'base_plate', 'y', 0, 16, 4, 10, 18, 'ti')
    parts += cyl(m, 'flange', 'y', 0, 16, 10, 13, 18.5, 'steel')
    parts += cyl(m, 'bell', 'y', 0, 16, 13, 60, 16, 'ti')
    parts += cyl(m, 'ring_low', 'y', 0, 16, 24, 25.5, 16.4, 'steel')
    parts += cyl(m, 'ring_high', 'y', 0, 16, 46, 47.5, 16.4, 'steel')
    parts += cyl(m, 'dome_1', 'y', 0, 16, 60, 65, 13, 'ti')
    parts += cyl(m, 'dome_2', 'y', 0, 16, 65, 69, 8, 'ti')
    parts += cyl(m, 'dome_3', 'y', 0, 16, 69, 71, 4, 'steel')
    parts += [
        c('lug', [-1, 71, 14], [1, 76, 18], 'steel'),
        c('view_frame', [-5.5, 26, -0.6], [5.5, 44, 0.02], 'steel'),
        c('view_glass', [-4, 28, -0.8], [4, 42, -0.6], 'glass'),
        c('gas_box_w', [-24, 4, 0], [-18.5, 18, 14], 'ti'),
        c('gas_box_e', [18.5, 4, 0], [24, 18, 14], 'ti'),
        pipe(m, 'gas_w', [-18.5, 6, 5.5], [-13, 9, 8.5]),
        pipe(m, 'gas_e', [13, 6, 5.5], [18.5, 9, 8.5]),
        c('water_box', [-24, 4, 32.5], [-10, 22, 40], 'ti'),
        pipe(m, 'water_up', [-14, 22, 31.5], [-11, 58, 34.5]),
        pipe(m, 'water_in', [-11, 55, 31.5], [-6, 58, 34.5]),
        c('cabinet', [10, 4, 32.5], [24, 36, 40], 'ti'),
        c('screen', [11, 20, 32], [22, 27, 32.5], 'screen'),
        c('bus', [6, 5, 27], [11, 9, 34], 'copper_sheet'),
        port(m, 'gas', 'west', -24, 7, 5),
        port(m, 'gas', 'east', 24, 7, 5),
        port(m, 'water', 'south', 40, -17, 5),
        port(m, 'energy', 'south', 40, 17, 6),
    ]
    body = g('body', [0, 0, 16], parts)
    rods = g('rods', [0, 35, -0.85], [
        c('rod_a', [-3, 29, -0.9], [-2, 41, -0.8], 'silicon'),
        c('rod_b', [2, 29, -0.9], [3, 41, -0.8], 'silicon'),
        c('rod_c', [-0.5, 29, -0.9], [0.5, 39, -0.8], 'silicon'),
        c('bridge', [-3, 40, -0.9], [3, 41, -0.8], 'silicon')])
    light = g('light', [19.5, 31.5, 32.2], [c('light', [18, 30, 31.9], [21, 33, 32.5], 'lamp_green')])
    m.root(name, [body, rods, light])
    m.animation(f'animation.{name}.idle', 1.0, [(rods, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', 3.0, [throb(m, rods, 3.0, 1.12, axes='xy'), throb(m, light, 3.0, 1.3)])
    return m


def crystal_puller():
    """3 x 5 x 3. A Czochralski puller: the control cabinet carries the cylindrical crucible chamber with a viewport
    on the melt; above the isolation valve the narrow pull chamber has a window slot in front, in which the boule
    rises while it turns. The pull head sits on top, held by a mast at the back."""
    name = 'crystal_puller'
    m = Model(name, atlas(75))
    c, g = m.cube, m.group
    parts = plinth(m, 3, 3)
    parts += cyl(m, 'chamber', 'y', 0, 16, 18, 36, 15, 'ti')
    parts += cyl(m, 'flange_low', 'y', 0, 16, 18, 20, 16, 'steel')
    parts += cyl(m, 'flange_high', 'y', 0, 16, 34, 36, 16, 'steel')
    parts += cyl(m, 'lid', 'y', 0, 16, 36, 40, 12, 'ti')
    parts += cyl(m, 'lid_top', 'y', 0, 16, 40, 42, 8, 'ti')
    parts += cyl(m, 'head_motor', 'x', 76, 16, 7, 12, 3, 'blue')
    parts += [
        c('cabinet', [-22, 4, -6], [22, 18, 38], 'ti'),
        c('screen', [-16, 8, -6.5], [-4, 14, -6], 'screen'),
        c('panel', [2, 7, -6.5], [14, 15, -6], 'panel'),
        c('view_frame', [-4.5, 23, 0.4], [4.5, 31, 1.02], 'steel'),
        c('valve', [-6, 42, 10], [6, 46, 22], 'steel'),
        c('wall_w', [-5, 46, 11], [-2.5, 72, 21], {'side': 'ti', 'east': 'steel'}),
        c('wall_e', [2.5, 46, 11], [5, 72, 21], {'side': 'ti', 'west': 'steel'}),
        c('wall_back', [-2.5, 46, 18.5], [2.5, 72, 21], {'side': 'ti', 'north': 'steel'}),
        c('sill', [-2.5, 46, 11], [2.5, 48, 13], 'ti'),
        c('lintel', [-2.5, 70, 11], [2.5, 72, 13], 'ti'),
        c('head', [-7, 72, 10], [7, 80, 22], 'ti'),
        c('mast', [-3, 18, 32], [3, 80, 38], 'ti'),
        c('bracket', [-3, 74, 22], [3, 78, 32], 'ti'),
        pipe(m, 'argon_up', [-14, 18, 30], [-11, 66, 33]),
        pipe(m, 'argon_run', [-11, 63, 30], [-5, 66, 33]),
        pipe(m, 'argon_in', [-8, 63, 19], [-5, 66, 30]),
        c('wire', [-0.15, 63, 15.85], [0.15, 70, 16.15], 'steel'),
        port(m, 'gas', 'west', -22, 26, 5),
        port(m, 'energy', 'east', 22, 26, 5),
    ]
    body = g('body', [0, 0, 16], parts)
    boule = g('boule', [0, 48, 16], cyl(m, 'boule', 'y', 0, 16, 48, 54, 2.2, 'chrome') + [
        c('shoulder', [-1.2, 54, 14.8], [1.2, 56, 17.2], 'chrome'),
        c('seed_rod', [-0.4, 56, 15.6], [0.4, 63, 16.4], 'steel')])
    melt = g('melt', [0, 27, 0.3], [c('melt', [-3.5, 24, 0.2], [3.5, 30, 0.4], 'glow')])
    light = g('light', [17.5, 11.5, -6.3], [c('light', [16, 10, -6.6], [19, 13, -6], 'lamp_green')])
    m.root(name, [body, boule, melt, light])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(melt, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', 10.0, [
        (boule, [k('position', 0, 0, 0, 0), k('position', 9.5, 0, 8, 0), k('position', 10.0, 0, 0, 0),
                 k('rotation', 0, 0, 0, 0), k('rotation', 10.0, 0, -1800, 0)]),
        throb(m, melt, 10.0, 1.08), throb(m, light, 10.0, 1.3)])
    return m


def autoclave():
    """5 x 3 x 3. A horizontal pressure vessel along x on three saddles, with a dished head at the west end and the
    big round door at the east end; its locking ring with eight lugs turns an eighth when the cycle starts. The
    control cabinet is at the back west, the gas inlet in front."""
    name = 'autoclave'
    m = Model(name, atlas(76))
    c, g = m.cube, m.group
    parts = plinth(m, 5, 3)
    parts += cyl(m, 'vessel', 'x', 22, 16, -34, 26, 15, 'ti')
    parts += cyl(m, 'head', 'x', 22, 16, -38, -34, 11, 'ti')
    parts += cyl(m, 'head_cap', 'x', 22, 16, -40, -38, 6, 'steel')
    for i, x0 in enumerate((-20, -2, 14)):
        parts += cyl(m, f'ring_{i}', 'x', 22, 16, x0, x0 + 2, 15.5, 'steel')
    parts += cyl(m, 'door_flange', 'x', 22, 16, 26, 29, 16.5, 'steel')
    for i, x in enumerate((-25, -5, 15)):
        parts.append(c(f'saddle_{i}', [x - 3, 4, 5], [x + 3, 12, 27], 'steel'))
    parts += [
        pipe(m, 'header', [-30, 40, 14.5], [20, 43, 17.5]),
        pipe(m, 'header_riser_w', [-27, 36, 14.5], [-24, 40, 17.5]),
        pipe(m, 'header_riser_e', [17, 36, 14.5], [20, 40, 17.5]),
        c('relief_valve', [-8, 37, 9], [-4, 42, 13], 'red'),
        c('gauge', [4, 36, 8], [8, 40, 9], 'gauge'),
        c('view_frame', [-8, 17, 0.4], [2, 27, 1.02], 'steel'),
        c('cabinet', [-40, 4, 28], [-26, 36, 40], 'ti'),
        c('screen', [-40.5, 22, 30], [-40, 30, 38], 'screen'),
        c('gas_box', [16, 4, -8], [26, 16, 0], 'ti'),
        pipe(m, 'gas_pipe', [19.5, 13, 0], [22.5, 16, 6]),
        c('rail_n', [26, 4, 6], [40, 5, 8], 'chrome'),
        c('rail_s', [26, 4, 24], [40, 5, 26], 'chrome'),
        port(m, 'energy', 'west', -40, 34, 6),
        port(m, 'gas', 'north', -8, 21, 4),
    ]
    body = g('body', [0, 0, 16], parts)
    door = g('door', [30, 22, 16], cyl(m, 'door', 'x', 22, 16, 29, 33, 15, 'ti')
             + cyl(m, 'door_dome', 'x', 22, 16, 33, 35, 10, 'ti')
             + cyl(m, 'lock_ring', 'x', 22, 16, 29.5, 31, 17, 'steel')
             + [c('hub', [35, 19, 13], [37, 25, 19], 'chrome')])
    lock = g('lock', [30.25, 22, 16], [c(f'lug_{i}', [29, 39, 14.5], [31.5, 40.5, 17.5], 'chrome',
                                         origin=[30.25, 22, 16], rotation=[45 * i, 0, 0]) for i in range(8)])
    glow = g('glow', [-3, 22, 0.3], [c('glow', [-7, 18, 0.2], [1, 26, 0.4], 'glow')])
    light = g('light', [-33, 37, 34], [c('light', [-35, 36, 32], [-31, 38.5, 36], 'lamp_red')])
    m.root(name, [body, door, lock, glow, light])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(glow, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', 6.0, [
        # an eighth of a turn: the eight lugs look the same again, so the jump back when the loop restarts is unseen
        (lock, [k('rotation', 0, 0, 0, 0), k('rotation', 0.8, -45, 0, 0), k('rotation', 6.0, -45, 0, 0)]),
        throb(m, light, 6.0, 1.3), pulse(m, glow, 6.0, 1.06)])
    return m


MACHINES = {f.__name__: f for f in (magnet_separator, slag_furnace, chlorinator, kroll_reactor, vacuum_remelter,
                                    rolling_mill, arc_furnace, carbon_oven, resin_reactor, siemens_reactor,
                                    crystal_puller, autoclave)}

if __name__ == '__main__':
    out = sys.argv[1]
    for n in sys.argv[2:] or MACHINES:
        model = MACHINES[n]()
        os.makedirs(os.path.join(out, n), exist_ok=True)
        print(n, model.save(os.path.join(out, n, f'{n}.bbmodel'), os.path.join(out, n, f'{n}.png')), 'cubes')
