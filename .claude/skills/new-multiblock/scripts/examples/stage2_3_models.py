"""First drafts of the GeckoLib models of the stage 2 and stage 3 multiblocks, as Blockbench projects.

    python -I stage2_3_models.py <out dir>            writes <out>/<name>/<name>.bbmodel for every machine
    python -I stage2_3_models.py <out dir> <name>...  only these machines

Coordinates are Blockbench pixels in the centred GeckoLib grid: the controller block is x -8..8, y 0..16, z -8..8, the
front faces north (-z), +x is east. A structure block at pattern index (x, y, z) with the controller at x index cx
covers x (x - cx) * 16 - 8 .. +16, y y * 16 .., z z * 16 - 8 .. (see stage2_3_machines.py for the patterns).

Each machine has the animations idle and working. Smoke is not modelled: MBD2 plays a Photon effect while working.
"""
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from bbmodel import Model, Texture, hexc  # noqa: E402


def atlas(seed):
    """One 128 x 128 atlas per machine, with every material the primitive machines use."""
    t = Texture(128, 128, seed=seed)
    fire_brick = [hexc(c) for c in ('#c9a77c', '#bf9b6f', '#d1b088', '#c4a175')]
    t.bricks('brick', 0, 0, 48, 48, fire_brick, hexc('#8a7255'))
    stone = [hexc(c) for c in ('#8c8781', '#827d77', '#79746e', '#918c85')]
    t.bricks('stone', 48, 0, 48, 48, stone, hexc('#4f4a45'), bh=8, bw=16)
    t.bricks('soot', 96, 0, 32, 32, fire_brick, hexc('#5a4a3a'), soot=0.7)
    t.noise('dark', 96, 32, 16, 16, [hexc('#1a1817'), hexc('#211e1c'), hexc('#161413')])
    t.gradient('fire', 112, 32, 16, 16, [hexc(c) for c in ('#fff3a0', '#ffd34d', '#ff9a1f', '#e8581a', '#b8300f')])
    t.planks('planks', 0, 48, 48, 48, [hexc('#a2824e'), hexc('#9c7c49'), hexc('#a88954')], hexc('#6e5530'))
    t.cobble('cobble', 48, 48, 48, 32, [hexc(c) for c in ('#7a756f', '#6e6963', '#857f78', '#65605a')], hexc('#585350'))
    t.planks('log', 48, 80, 32, 16, [hexc('#6b4f2e'), hexc('#5e4428'), hexc('#735532')], hexc('#3e2a17'))
    t.noise('gravel', 80, 80, 16, 16, [hexc('#857f78'), hexc('#6e6963'), hexc('#9a948c'), hexc('#5e5954')])
    t.metal_band('copper', 96, 48, 32, 4, base='#c56b3f', light='#e2895a', dark='#8c4426', rivet='#f0a070',
                 rust='#5e9c7c', rust_chance=0.04)
    t.metal_band('bronze', 96, 52, 32, 4, base='#b8823a', light='#d6a256', dark='#7c5422', rivet='#e8bc6a',
                 rust='#6e7a4a', rust_chance=0.03)
    t.metal_band('iron', 96, 56, 32, 4)
    t.noise('copper_sheet', 96, 60, 32, 16, [hexc('#c56b3f'), hexc('#bb6439'), hexc('#cf7446')], 0.05,
            [hexc('#5e9c7c')])
    t.noise('iron_sheet', 96, 76, 32, 16, [hexc('#4a4d52'), hexc('#45484d'), hexc('#505358')], 0.04,
            [hexc('#6b4a33')])
    t.gradient('molten', 96, 92, 16, 16, [hexc(c) for c in ('#fff0b0', '#ffc040', '#ff8a1a', '#e85a12')])
    t.noise('water', 112, 92, 16, 16, [hexc('#3f76e4'), hexc('#3a6fd8'), hexc('#4a80ea')], 0.06,
            [hexc('#a8c8ff')])
    t.cobble('millstone', 0, 96, 32, 32, [hexc('#a8a39a'), hexc('#9c978e'), hexc('#b2ada4')], hexc('#7a756e'))
    t.noise('embers', 32, 96, 16, 16, [hexc('#1c1a19'), hexc('#262321'), hexc('#121110')], 0.18,
            [hexc('#ff7a1a'), hexc('#ffb13b'), hexc('#c23d10')])
    t.noise('clay', 48, 96, 16, 16, [hexc('#9a6a4b'), hexc('#8e6044'), hexc('#a57455')], 0.1, [hexc('#6e4a33')])
    t.noise('lime', 64, 96, 16, 16, [hexc('#eceae2'), hexc('#e2dfd5'), hexc('#f4f2ea')], 0.05, [hexc('#c8c4b8')])
    t.noise('roast', 80, 96, 16, 16, [hexc('#6e3020'), hexc('#7a3826'), hexc('#5e2a1c')], 0.1, [hexc('#2a2020')])
    t.noise('bronze_sheet', 96, 108, 32, 16, [hexc('#b8823a'), hexc('#b07c36'), hexc('#c08a42')], 0.04,
            [hexc('#6e7a4a')])
    t.noise('smoke', 32, 112, 16, 16, [hexc('#5e5d5c'), hexc('#6a6968'), hexc('#575655')])
    t.noise('leather', 48, 112, 16, 16, [hexc('#7a4a2a'), hexc('#6e4226'), hexc('#82502e')], 0.05, [hexc('#5a341c')])
    t.noise('slag', 64, 112, 16, 16, [hexc('#2e3a34'), hexc('#26302b'), hexc('#36443c')], 0.08, [hexc('#5a7062')])
    t.gradient('glow', 80, 112, 16, 16, [hexc(c) for c in ('#ffd34d', '#ff9a1f', '#e8581a', '#b8300f', '#6a1a08')])
    return t


def flames(m, name, cx, y, z, w=8):
    """Three flames side by side in front of z (a fire mouth), each its own bone with its pivot at its foot."""
    bones = []
    for i, (dx, h) in enumerate(((-w / 3, 5), (0, 7), (w / 3, 4))):
        x = cx + dx
        cube = m.cube(f'{name}_flame_{i}', [x - 1.5, y, z - 1.5], [x + 1.5, y + h, z + 1.5], 'fire')
        bones.append(m.group(f'{name}_flame_{i}', [x, y, z], [cube]))
    return m.group(name, [cx, y, z], bones), bones


def flicker(m, fire, parts, length=2.0):
    """Keyframes for a fire bone and its flames: the whole fire breathes, each flame flickers on its own."""
    k = m.kf
    tracks = [(fire, [k('scale', 0, 1, 1, 1), k('scale', length * 0.4, 1.08, 1.25, 1.08),
                      k('scale', length * 0.7, 1, 1.05, 1), k('scale', length, 1, 1, 1)])]
    pattern = ((0.8, 1.15, 0.9, 1.1), (1.15, 0.85, 1.1, 0.95), (1.2, 0.85, 1.15, 0.9))
    for i, b in enumerate(parts):
        p = pattern[i % 3]
        n = len(p)
        frames = [k('scale', 0, 1, 1, 1)]
        frames += [k('scale', round(length * (j + 1) / (n + 1), 2), 1, p[j], 1) for j in range(n)]
        frames.append(k('scale', length, 1, 1, 1))
        tracks.append((b, frames))
    return tracks


def pulse(m, bone, length=2.0, amount=1.15):
    k = m.kf
    return (bone, [k('scale', 0, 1, 1, 1, 'catmullrom'), k('scale', length / 2, amount, 1, amount, 'catmullrom'),
                   k('scale', length, 1, 1, 1, 'catmullrom')])


def spin(m, bone, axis, length, turns=1.0):
    k = m.kf
    v = -360 * turns
    end = [v if axis == 'x' else 0, v if axis == 'y' else 0, v if axis == 'z' else 0]
    return (bone, [k('rotation', 0, 0, 0, 0), k('rotation', length, *end)])


BRICK = 'brick'
STONE = {'side': 'stone', 'up': 'stone', 'down': 'cobble'}


# ================================================================ stage 2

def washing_trommel():
    """3 x 2 x 2. A copper-clad drum on a timber bed turns about the east-west axis, driven by the Create input at its
    east end (x index 2, y 1, z 0). Gravel comes in through a hopper at the west end, water is sprayed from a pipe."""
    name = 'washing_trommel'
    m = Model(name, atlas(21))
    c, g = m.cube, m.group
    bed = g('bed', [0, 0, 8], [
        c('bed', [-24, 0, -8], [24, 10, 24], {'side': 'planks', 'up': 'planks', 'down': 'planks'}),
        c('bed_band_front', [-24.2, 7, -8.2], [24.2, 9, -7.8], 'copper'),
        c('trough_floor', [-22, 10, 10], [8, 12, 22], 'planks'),
        c('trough_front', [-22, 12, 10], [8, 17, 11], 'planks'),
        c('trough_back', [-22, 12, 21], [8, 17, 22], 'planks'),
        c('trough_west', [-22, 12, 11], [-21, 17, 21], 'planks'),
        c('trough_east', [7, 12, 11], [8, 17, 21], 'planks'),
        c('trough_water', [-21, 12, 11], [7, 16, 21], 'water'),
        c('cradle_west', [-24, 10, -3], [-20, 18, 3], 'log'),
        c('cradle_east', [4, 10, -3], [8, 18, 3], 'log'),
        c('chute', [-6, 10, -12], [6, 11.5, -6], 'planks', rotation=[22.5, 0, 0], origin=[0, 11, -9]),
        c('chute_side_w', [-6.5, 10, -12], [-6, 13, -6], 'planks'),
        c('chute_side_e', [6, 10, -12], [6.5, 13, -6], 'planks'),
        c('coupling', [6, 21, -2], [8, 27, 2], 'iron_sheet'),
    ])
    drum = g('drum', [-8, 24, 0], [
        c('drum_a', [-24, 17, -5], [8, 31, 5], 'copper_sheet'),
        c('drum_b', [-24, 19, -7], [8, 29, 7], 'copper_sheet'),
        c('ring_west', [-22, 16.5, -7.5], [-20, 31.5, 7.5], 'copper'),
        c('ring_mid', [-9, 16.5, -7.5], [-7, 31.5, 7.5], 'copper'),
        c('ring_east', [4, 16.5, -7.5], [6, 31.5, 7.5], 'copper'),
        c('drum_mouth', [-24.1, 20, -4], [-24, 28, 4], 'dark'),
        c('axle', [-26, 23, -1], [8, 25, 1], 'iron'),
    ])
    hopper = g('hopper', [-20, 30, 0], [
        c('hopper_floor', [-26, 30, -5], [-16, 31, 5], 'planks'),
        c('hopper_n', [-26, 31, -6], [-16, 37, -5], 'planks'),
        c('hopper_s', [-26, 31, 5], [-16, 37, 6], 'planks'),
        c('hopper_w', [-27, 31, -6], [-26, 37, 6], 'planks'),
        c('hopper_e', [-16, 31, -6], [-15, 37, 6], 'planks'),
        c('hopper_gravel', [-26, 31, -5], [-16, 35, 5], 'gravel'),
    ])
    pipe = g('spray_pipe', [-8, 33, 3], [
        c('pipe', [-24, 33, 2], [8, 35, 4], 'copper'),
        c('pipe_riser', [6, 17, 4], [8, 35, 6], 'copper'),
    ])
    spray = g('spray', [-8, 33, 3], [
        c('spray_1', [-20, 31, 2.5], [-18, 33, 3.5], 'water'),
        c('spray_2', [-12, 31, 2.5], [-10, 33, 3.5], 'water'),
        c('spray_3', [-4, 31, 2.5], [-2, 33, 3.5], 'water'),
    ])
    m.root(name, [bed, drum, hopper, pipe, spray])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(spray, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, [
        spin(m, drum, 'x', 2.0),
        (spray, [k('scale', 0, 1, 1, 1), k('scale', 0.25, 1, 1.4, 1), k('scale', 0.5, 1, 0.8, 1),
                 k('scale', 0.75, 1, 1.3, 1), k('scale', 1.0, 1, 1, 1), k('scale', 1.5, 1, 1.3, 1),
                 k('scale', 2.0, 1, 1, 1)]),
    ])
    return m


def jig_table():
    """2 x 2 x 1. A water box with a sieve that a rocker arm jerks up and down; the Create input (x 1, y 1) turns
    the eccentric that drives the arm."""
    name = 'jig_table'
    m = Model(name, atlas(22))
    c, g = m.cube, m.group
    box = g('box', [8, 0, 0], [
        c('floor', [-8, 0, -8], [24, 4, 8], 'planks'),
        c('wall_n', [-8, 4, -8], [24, 14, -6], 'planks'),
        c('wall_s', [-8, 4, 6], [24, 14, 8], 'planks'),
        c('wall_w', [-8, 4, -6], [-6, 14, 6], 'planks'),
        c('wall_e', [22, 4, -6], [24, 14, 6], 'planks'),
        c('band_n', [-8.2, 10, -8.2], [24.2, 12, -7.9], 'copper'),
        c('water', [-6, 4, -6], [22, 12, 6], 'water'),
        c('spigot', [-3, 6, -9.5], [1, 8, -8], 'copper'),
        c('post_w', [-8, 14, -2], [-4, 31, 2], 'log'),
        c('post_cap', [-9, 31, -3], [-3, 33, 3], 'planks'),
        c('bearing_e', [6, 14, -3], [8, 18, 3], 'iron_sheet'),
    ])
    jig = g('jig', [8, 12, 0], [
        c('sieve_frame_n', [-3, 9, -5], [19, 15, -4], 'copper_sheet'),
        c('sieve_frame_s', [-3, 9, 4], [19, 15, 5], 'copper_sheet'),
        c('sieve_frame_w', [-3, 9, -4], [-2, 15, 4], 'copper_sheet'),
        c('sieve_frame_e', [18, 9, -4], [19, 15, 4], 'copper_sheet'),
        c('sieve_bed', [-2, 12, -4], [18, 13.5, 4], 'gravel'),
        c('hanger', [7, 15, -1], [9, 27, 1], 'iron'),
    ])
    rocker = g('rocker', [-6, 30, 0], [
        c('rocker_beam', [-8, 29, -1.5], [12, 32, 1.5], 'log'),
        c('rocker_link', [10, 24, -1], [12, 30, 1], 'iron'),
    ])
    eccentric = g('eccentric', [8, 24, 0], [
        c('disc_a', [6, 20, -3], [8, 28, 3], 'iron_sheet'),
        c('disc_b', [6, 21, -4], [8, 27, 4], 'iron_sheet'),
        c('crank_pin', [5, 26, -1], [6, 28, 1], 'iron'),
    ])
    m.root(name, [box, jig, rocker, eccentric])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [])
    m.animation(f'animation.{name}.working', 0.5, [
        (jig, [k('position', 0, 0, 0, 0, 'catmullrom'), k('position', 0.25, 0, -2, 0, 'catmullrom'),
               k('position', 0.5, 0, 0, 0, 'catmullrom')]),
        (rocker, [k('rotation', 0, 0, 0, 0, 'catmullrom'), k('rotation', 0.25, 0, 0, -6, 'catmullrom'),
                  k('rotation', 0.5, 0, 0, 0, 'catmullrom')]),
        spin(m, eccentric, 'x', 0.5),
    ])
    return m


def smelting_pit():
    """3 x 2 x 3 of Fire Bricks. A sunken pit with a clay pot in a bed of embers; the fire mouth is in the front, the
    tap spout over it, and the tuyere for Compressed Air on the east side."""
    name = 'smelting_pit'
    m = Model(name, atlas(23))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], [
        c('base', [-24, 0, -8], [24, 16, 40], BRICK),
        c('wall_front', [-24, 16, -8], [24, 26, 0], BRICK),
        c('wall_back', [-24, 16, 32], [24, 26, 40], BRICK),
        c('wall_west', [-24, 16, 0], [-16, 26, 32], BRICK),
        c('wall_east', [16, 16, 0], [24, 26, 32], BRICK),
        c('coping', [-24.5, 26, -8.5], [24.5, 28, 0], 'soot'),
        c('coping_back', [-24.5, 26, 32], [24.5, 28, 40.5], 'soot'),
        c('ember_bed', [-16, 16, 0], [16, 18, 32], 'embers'),
        c('pot', [-8, 18, 8], [8, 26, 24], 'clay'),
        c('pot_rim_n', [-9, 26, 7], [9, 27, 9], 'clay'),
        c('pot_rim_s', [-9, 26, 23], [9, 27, 25], 'clay'),
        c('pot_rim_w', [-9, 26, 9], [-7, 27, 23], 'clay'),
        c('pot_rim_e', [7, 26, 9], [9, 27, 23], 'clay'),
        c('mouth', [-6, 2, -8.1], [6, 12, -8], 'dark'),
        c('mouth_lintel', [-8, 12, -9.5], [8, 14, -8], 'soot'),
        c('spout', [-2, 14, -13], [2, 16, -8], 'clay'),
        c('tuyere', [24, 5, 14], [31, 9, 18], 'clay'),
        c('tuyere_band', [27, 4.5, 13.5], [28, 9.5, 18.5], 'copper'),
    ])
    melt = g('melt', [0, 26, 16], [c('melt', [-7, 26, 9], [7, 26.4, 23], 'molten')])
    fire, parts = flames(m, 'fire', 0, 2, -9)
    m.root(name, [body, melt, fire])
    m.animation(f'animation.{name}.idle', 1.0, [(fire, m.hide()), (melt, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, flicker(m, fire, parts) + [pulse(m, melt, 2.0, 1.06)])
    return m


def crucible_furnace():
    """3 x 3 x 3 of Fire Bricks, like the Clay Kiln: a square furnace with a crucible sunk into its top, a firebox
    with its mouth in front, and the chimney at the back."""
    name = 'crucible_furnace'
    m = Model(name, atlas(24))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], [
        c('plinth', [-24, 0, -8], [24, 4, 40], 'cobble'),
        c('body', [-22, 4, -6], [22, 34, 38], BRICK),
        c('band_low', [-22.5, 12, -6.5], [22.5, 14, 38.5], 'copper'),
        c('band_high', [-22.5, 28, -6.5], [22.5, 30, 38.5], 'copper'),
        c('shoulder', [-18, 34, -2], [18, 38, 34], BRICK),
        c('mouth', [-6, 6, -6.1], [6, 16, -6], 'dark'),
        c('mouth_lintel', [-8, 16, -7.5], [8, 18, -6], 'soot'),
        c('crucible', [-8, 36, 8], [8, 43, 24], 'clay'),
        c('crucible_rim_n', [-9, 43, 7], [9, 44, 9], 'clay'),
        c('crucible_rim_s', [-9, 43, 23], [9, 44, 25], 'clay'),
        c('crucible_rim_w', [-9, 43, 9], [-7, 44, 23], 'clay'),
        c('crucible_rim_e', [7, 43, 9], [9, 44, 23], 'clay'),
        c('chimney', [-6, 38, 28], [6, 48, 38], 'soot'),
        c('chimney_throat', [-4, 47.9, 30], [4, 48, 36], 'dark'),
        c('tuyere', [22, 8, 14], [28, 12, 18], 'clay'),
    ])
    melt = g('melt', [0, 43, 16], [c('melt', [-7, 43, 9], [7, 43.4, 23], 'molten')])
    fire, parts = flames(m, 'fire', 0, 6, -7)
    m.root(name, [body, melt, fire])
    m.animation(f'animation.{name}.idle', 1.0, [(fire, m.hide()), (melt, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, flicker(m, fire, parts) + [pulse(m, melt, 2.0, 1.05)])
    return m


def foundry():
    """3 x 2 x 2, the gate of stage 2. A fire-brick hearth in the west, a casting table of copper-bound planks with a
    clay mould in the middle and east, and a ladle on a crane that tilts over the mould to pour."""
    name = 'foundry'
    m = Model(name, atlas(25))
    c, g = m.cube, m.group
    hearth = g('hearth', [-16, 0, 8], [
        c('hearth', [-24, 0, -8], [-8, 26, 24], BRICK),
        c('hearth_cap', [-25, 26, -9], [-7, 28, 25], 'soot'),
        c('hearth_mouth', [-21, 4, -8.1], [-11, 14, -8], 'dark'),
        c('hearth_glow', [-20, 4, -8.2], [-12, 7, -8.1], 'embers'),
    ])
    table = g('table', [8, 0, 8], [
        c('table', [-8, 0, -8], [24, 12, 24], 'planks'),
        c('table_band', [-8.2, 9, -8.2], [24.2, 11, 24.2], 'copper'),
        c('mould', [-2, 12, -4], [10, 15, 6], 'clay'),
        c('mould_recess', [0, 14.9, -2], [8, 15, 4], 'dark'),
        c('crane_post', [20, 12, 14], [24, 34, 18], 'log'),
        c('crane_boom', [-2, 32, 14], [24, 35, 18], 'log'),
        c('crane_brace', [14, 24, 15], [16, 33, 17], 'log', rotation=[0, 0, 45], origin=[15, 28, 16]),
    ])
    cast = g('cast', [4, 15, 1], [c('cast', [0, 14.95, -2], [8, 15.1, 4], 'molten')])
    ladle = g('ladle', [4, 30, 16], [
        c('chain', [3.5, 22, 15.5], [4.5, 32, 16.5], 'iron'),
        c('bail', [-1, 21, 0], [9, 22, 16.5], 'iron'),
        c('ladle', [0, 14, -3], [8, 21, 5], 'iron_sheet'),
        c('ladle_melt', [1, 20.9, -2], [7, 21.1, 4], 'molten'),
        c('lip', [3, 19, -4], [5, 21, -3], 'iron_sheet'),
    ])
    pour = g('pour', [4, 19, -3], [c('pour', [3.5, 15, -3.5], [4.5, 19, -2.5], 'molten')])
    m.root(name, [hearth, table, cast, ladle, pour])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(pour, m.hide()), (cast, m.hide())])
    m.animation(f'animation.{name}.working', 3.0, [
        (ladle, [k('rotation', 0, 0, 0, 0, 'catmullrom'), k('rotation', 0.8, -25, 0, 0, 'catmullrom'),
                 k('rotation', 2.0, -25, 0, 0, 'catmullrom'), k('rotation', 2.8, 0, 0, 0, 'catmullrom'),
                 k('rotation', 3.0, 0, 0, 0, 'catmullrom')]),
        (pour, [k('scale', 0, 0, 0, 0), k('scale', 0.79, 0, 0, 0), k('scale', 0.8, 1, 1, 1), k('scale', 1.99, 1, 1, 1),
                k('scale', 2.0, 0, 0, 0), k('scale', 3.0, 0, 0, 0)]),
        (cast, [k('scale', 0, 0, 0, 0), k('scale', 0.8, 0, 1, 0), k('scale', 2.0, 1, 1, 1), k('scale', 2.9, 1, 1, 1),
                k('scale', 3.0, 0, 0, 0)]),
    ])
    return m


# ================================================================ stage 3

def edge_runner_mill():
    """3 x 2 x 3. A round stone pan; two millstones on an arm roll round it, driven by a vertical shaft from the
    Create input in the middle of the top layer (x 1, y 1, z 1)."""
    name = 'edge_runner_mill'
    m = Model(name, atlas(31))
    c, g = m.cube, m.group
    pan = g('pan', [0, 0, 16], [
        c('base', [-24, 0, -8], [24, 8, 40], STONE),
        c('rim_n', [-22, 8, -6], [22, 12, -2], 'stone'),
        c('rim_s', [-22, 8, 34], [22, 12, 38], 'stone'),
        c('rim_w', [-22, 8, -2], [-18, 12, 34], 'stone'),
        c('rim_e', [18, 8, -2], [22, 12, 34], 'stone'),
        c('bed', [-18, 8, -2], [18, 8.6, 34], 'roast'),
        c('band', [-22.3, 9, -6.3], [22.3, 10.5, 38.3], 'bronze'),
        c('hub', [-3, 8, 13], [3, 16, 19], 'iron_sheet'),
        c('spout', [-3, 4, -11], [3, 6, -8], 'stone'),
    ])
    wheel_w = g('wheel_west', [-12, 14, 16], [
        c('stone_w_a', [-15, 8, 11], [-9, 20, 21], 'millstone'),
        c('stone_w_b', [-15, 9, 10], [-9, 19, 22], 'millstone'),
        c('axle_w', [-9, 13, 15], [-3, 15, 17], 'iron'),
    ])
    wheel_e = g('wheel_east', [12, 14, 16], [
        c('stone_e_a', [9, 8, 11], [15, 20, 21], 'millstone'),
        c('stone_e_b', [9, 9, 10], [15, 19, 22], 'millstone'),
        c('axle_e', [3, 13, 15], [9, 15, 17], 'iron'),
    ])
    arm = g('arm', [0, 14, 16], [wheel_w, wheel_e, c('scraper', [-1, 8.6, 20], [1, 12, 32], 'planks')])
    m.root(name, [pan, arm])
    m.animation(f'animation.{name}.idle', 1.0, [])
    m.animation(f'animation.{name}.working', 4.0, [spin(m, arm, 'y', 4.0), spin(m, wheel_w, 'x', 4.0, 2),
                                                   spin(m, wheel_e, 'x', 4.0, -2)])
    return m


def roasting_kiln():
    """3 x 2 x 3 of stone bricks. An open clamp: low walls with two fire arches in front around a smouldering heap of
    ore on a bed of embers."""
    name = 'roasting_kiln'
    m = Model(name, atlas(32))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], [
        c('base', [-24, 0, -8], [24, 4, 40], 'cobble'),
        c('wall_front_w', [-24, 4, -8], [-12, 22, -2], STONE),
        c('wall_front_m', [-4, 4, -8], [4, 22, -2], STONE),
        c('wall_front_e', [12, 4, -8], [24, 22, -2], STONE),
        c('arch_w_top', [-12, 14, -8], [-4, 22, -2], STONE),
        c('arch_e_top', [4, 14, -8], [12, 22, -2], STONE),
        c('arch_w', [-12, 4, -2.1], [-4, 14, -2], 'dark'),
        c('arch_e', [4, 4, -2.1], [12, 14, -2], 'dark'),
        c('wall_back', [-24, 4, 34], [24, 22, 40], STONE),
        c('wall_west', [-24, 4, -2], [-18, 22, 34], STONE),
        c('wall_east', [18, 4, -2], [24, 22, 34], STONE),
        c('embers', [-18, 4, -2], [18, 8, 34], 'embers'),
        c('heap', [-16, 8, 0], [16, 18, 32], 'roast'),
        c('heap_top', [-11, 18, 5], [11, 24, 27], 'roast'),
        c('heap_crown', [-6, 24, 10], [6, 27, 22], 'roast'),
    ])
    glow = g('glow', [0, 18, 16], [c('glow', [-11.1, 17.9, 4.9], [11.1, 18.4, 27.1], 'glow')])
    fire_w, parts_w = flames(m, 'fire_west', -8, 4, -3, 6)
    fire_e, parts_e = flames(m, 'fire_east', 8, 4, -3, 6)
    m.root(name, [body, glow, fire_w, fire_e])
    m.animation(f'animation.{name}.idle', 1.0, [(fire_w, m.hide()), (fire_e, m.hide()), (glow, m.hide())])
    m.animation(f'animation.{name}.working', 2.0,
                flicker(m, fire_w, parts_w) + flicker(m, fire_e, parts_e) + [pulse(m, glow, 2.0, 1.04)])
    return m


def lime_kiln():
    """3 x 3 x 3 of stone bricks. A tapering shaft kiln: limestone is charged at the top, burnt lime is drawn at the
    arch in front, where the fire is."""
    name = 'lime_kiln'
    m = Model(name, atlas(33))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], [
        c('base', [-24, 0, -8], [24, 20, 40], STONE),
        c('arch_top', [-8, 14, -9], [8, 18, -8], 'stone'),
        c('draw_arch', [-6, 2, -8.1], [6, 14, -8], 'dark'),
        c('lime_pile', [-5, 0, -13], [5, 2, -8], 'lime'),
        c('buttress_w', [-26, 0, -8], [-22, 24, -2], 'cobble'),
        c('buttress_e', [22, 0, -8], [26, 24, -2], 'cobble'),
        c('shaft_low', [-20, 20, -4], [20, 34, 36], STONE),
        c('band', [-20.5, 30, -4.5], [20.5, 32, 36.5], 'iron'),
        c('shaft_high', [-14, 34, 2], [14, 46, 30], STONE),
        c('rim', [-15, 46, 1], [15, 48, 31], 'cobble'),
        c('charge', [-11, 47, 5], [11, 47.9, 27], 'lime'),
    ])
    glow = g('glow', [0, 48, 16], [c('glow', [-9, 47.9, 7], [9, 48.1, 25], 'glow')])
    fire, parts = flames(m, 'fire', 0, 2, -9)
    m.root(name, [body, glow, fire])
    m.animation(f'animation.{name}.idle', 1.0, [(fire, m.hide()), (glow, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, flicker(m, fire, parts) + [pulse(m, glow, 2.0, 1.03)])
    return m


def bloomery():
    """3 x 3 x 3. A clay shaft furnace on a stone base, bound with bronze, with a tap arch in front and the tuyere for
    Compressed Air on the east side. The glowing bloom sits in the arch while working."""
    name = 'bloomery'
    m = Model(name, atlas(34))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], [
        c('base', [-24, 0, -8], [24, 6, 40], 'cobble'),
        c('shaft_low', [-18, 6, -2], [18, 22, 34], 'clay'),
        c('shaft_mid', [-14, 22, 2], [14, 36, 30], 'clay'),
        c('shaft_top', [-10, 36, 6], [10, 46, 26], 'clay'),
        c('band_low', [-18.4, 18, -2.4], [18.4, 20, 34.4], 'bronze'),
        c('band_mid', [-14.4, 32, 1.6], [14.4, 34, 30.4], 'bronze'),
        c('throat', [-6, 45.9, 10], [6, 46, 22], 'dark'),
        c('arch', [-5, 6, -2.1], [5, 15, -2], 'dark'),
        c('arch_lintel', [-7, 15, -3.5], [7, 17, -2], 'stone'),
        c('tuyere', [18, 9, 14], [27, 13, 18], 'clay'),
        c('tuyere_band', [24, 8.5, 13.5], [25, 13.5, 18.5], 'bronze'),
        c('slag_heap', [-20, 6, -7], [-12, 9, -1], 'slag'),
    ])
    bloom = g('bloom', [0, 6, -3], [c('bloom', [-3, 6, -6], [3, 11, 0], 'glow')])
    glow = g('glow', [0, 46, 16], [c('glow', [-5, 45.95, 11], [5, 46.05, 21], 'glow')])
    fire, parts = flames(m, 'fire', 0, 6, -3, 6)
    m.root(name, [body, bloom, glow, fire])
    m.animation(f'animation.{name}.idle', 1.0, [(fire, m.hide()), (glow, m.hide()), (bloom, m.hide())])
    m.animation(f'animation.{name}.working', 2.0,
                flicker(m, fire, parts) + [pulse(m, glow, 2.0, 1.05), pulse(m, bloom, 2.0, 1.08)])
    return m


def hammer_mill():
    """3 x 3 x 2 of bronze-bound planks, the gate of stage 3. A tilt hammer: the Create input at the back of the west
    side (x 0, y 1, z 1) turns a cam shaft; its cam presses the tail of the helve down, so the head rises behind the
    gudgeon and falls on the anvil in the controller block."""
    name = 'hammer_mill'
    m = Model(name, atlas(35))
    c, g = m.cube, m.group
    frame = g('frame', [0, 0, 8], [
        c('sill', [-24, 0, -8], [24, 6, 24], {'side': 'planks', 'up': 'planks', 'down': 'planks'}),
        c('sill_band', [-24.2, 3, -8.2], [24.2, 5, 24.2], 'bronze'),
        c('anvil_block', [-6, 6, -6], [6, 14, 6], 'stone'),
        c('anvil', [-7, 14, -5], [7, 17, 5], 'iron_sheet'),
        c('post_w', [-24, 6, -4], [-20, 46, 0], 'log'),
        c('post_e', [20, 6, -4], [24, 46, 0], 'log'),
        c('beam', [-24, 46, -6], [24, 48, 2], 'planks'),
        c('gudgeon_w', [-6, 6, 8], [-3, 30, 12], 'log'),
        c('gudgeon_e', [3, 6, 8], [6, 30, 12], 'log'),
        c('post_back_e', [20, 6, 20], [24, 46, 24], 'log'),
        c('bearing', [-8, 20, 13], [-6, 28, 19], 'iron_sheet'),
        c('bearing_e', [10, 20, 13], [12, 28, 19], 'iron_sheet'),
    ])
    hammer = g('hammer', [0, 28, 10], [
        c('helve', [-2, 26.5, -4], [2, 29.5, 22], 'log'),
        c('head', [-5, 17, -5], [5, 27, 3], 'iron_sheet'),
        c('head_band', [-5.3, 23, -5.3], [5.3, 25, 3.3], 'bronze'),
        c('tail_plate', [-2.5, 29.5, 15], [2.5, 30, 21], 'iron'),
    ])
    camshaft = g('camshaft', [0, 24, 16], [
        c('shaft', [-8, 22, 14], [12, 26, 18], 'log'),
        c('cam', [-2, 26, 14.5], [2, 30, 17.5], 'iron_sheet'),
    ])
    m.root(name, [frame, hammer, camshaft])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [])
    m.animation(f'animation.{name}.working', 1.0, [
        (hammer, [k('rotation', 0, 0, 0, 0, 'catmullrom'), k('rotation', 0.6, 14, 0, 0, 'catmullrom'),
                  k('rotation', 0.68, 14, 0, 0), k('rotation', 0.8, 0, 0, 0), k('rotation', 0.86, 1.5, 0, 0),
                  k('rotation', 0.92, 0, 0, 0), k('rotation', 1.0, 0, 0, 0)]),
        spin(m, camshaft, 'x', 1.0),
    ])
    return m


def coagulation_vat():
    """3 x 1 x 2 of Copper-Bound Planks. A long wooden trough of milky latex, bound with copper, with a drying rail
    along the back on which the coagulated sheets of raw rubber hang. While working the latex surface firms up
    (slowly turning from milk to the yellow of raw rubber) and a fresh sheet appears on the rail."""
    name = 'coagulation_vat'
    m = Model(name, atlas(30))
    c, g = m.cube, m.group
    trough = g('trough', [0, 0, 8], [
        c('floor', [-24, 0, -8], [24, 3, 24], 'planks'),
        c('wall_n', [-24, 3, -8], [24, 14, -5], 'planks'),
        c('wall_s', [-24, 3, 21], [24, 14, 24], 'planks'),
        c('wall_w', [-24, 3, -5], [-21, 14, 21], 'planks'),
        c('wall_e', [21, 3, -5], [24, 14, 21], 'planks'),
        c('divider', [-1.5, 3, -5], [1.5, 12, 21], 'planks'),
        c('band_n', [-24.2, 10, -8.2], [24.2, 12, -7.9], 'copper'),
        c('band_s', [-24.2, 10, 23.9], [24.2, 12, 24.2], 'copper'),
        c('latex_w', [-21, 3, -5], [-1.5, 11, 21], 'lime'),
        c('latex_e', [1.5, 3, -5], [21, 10.5, 21], 'lime'),
        c('post_w', [-24, 14, 20], [-20, 30, 24], 'log'),
        c('post_e', [20, 14, 20], [24, 30, 24], 'log'),
        c('rail', [-24, 30, 20.5], [24, 33, 23.5], 'log'),
        c('sheet_a', [-18, 18, 21.5], [-8, 30, 22.5], 'leather'),
        c('sheet_b', [-4, 19, 21.5], [6, 30, 22.5], 'leather'),
    ])
    firm = g('firm', [11, 10.6, 8], [c('firm', [2, 10.5, -4], [20, 10.7, 20], 'leather')])
    fresh = g('fresh', [15, 30, 22], [c('sheet_c', [10, 18, 21.5], [20, 30, 22.5], 'leather')])
    m.root(name, [trough, firm, fresh])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(firm, m.hide()), (fresh, m.hide())])
    m.animation(f'animation.{name}.working', 6.0, [
        (firm, [k('scale', 0, 0, 0, 0), k('scale', 0.1, 0.2, 1, 0.2), k('scale', 4.5, 1, 1, 1), k('scale', 6.0, 1, 1, 1)]),
        (fresh, [k('scale', 0, 0, 0, 0), k('scale', 4.5, 0, 0, 0), k('scale', 4.6, 1, 0.2, 1), k('scale', 5.5, 1, 1, 1),
                 k('scale', 6.0, 1, 1, 1)]),
    ])
    return m


MACHINES = {f.__name__: f for f in (washing_trommel, jig_table, smelting_pit, crucible_furnace, foundry,
                                    edge_runner_mill, roasting_kiln, lime_kiln, bloomery, hammer_mill, coagulation_vat)}

if __name__ == '__main__':
    out = sys.argv[1]
    for n in sys.argv[2:] or MACHINES:
        model = MACHINES[n]()
        os.makedirs(os.path.join(out, n), exist_ok=True)
        print(n, model.save(os.path.join(out, n, f'{n}.bbmodel'), os.path.join(out, n, f'{n}.png')), 'cubes')
