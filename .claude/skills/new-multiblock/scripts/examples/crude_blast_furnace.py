"""Example: the first draft of the Crude Blast Furnace (3x3x3, GeckoLib, animations idle and working).

    python -I crude_blast_furnace.py <out.bbmodel> [<texture.png>]

The user has edited the real model in Blockbench since; this script is only a template for generating a new one.
"""
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from bbmodel import Model, Texture, hexc  # noqa: E402

NAME = 'crude_blast_furnace'

# ---------------------------------------------------------------- texture (128 x 128, named regions)
t = Texture(128, 128, seed=7)
stone = [hexc(c) for c in ('#8c8781', '#827d77', '#79746e', '#918c85')]
t.bricks('stone', 0, 0, 48, 48, stone, hexc('#4f4a45'))
t.cobble('cobble', 48, 0, 48, 48, [hexc(c) for c in ('#7a756f', '#6e6963', '#857f78', '#65605a')], hexc('#585350'))
t.bricks('soot', 96, 0, 32, 32, stone, hexc('#3a3633'), bh=5, bw=10, soot=0.6)
t.planks('wood', 96, 32, 32, 16, [hexc('#7a5634'), hexc('#6b4a2b'), hexc('#74512f')], hexc('#3e2a17'))
t.metal_band('iron', 0, 48, 48, 4)
t.noise('leather', 48, 48, 32, 16, [hexc('#7a4a2a'), hexc('#6e4226'), hexc('#82502e')], 0.05, [hexc('#5a341c')])
for y in range(0, 16, 4):  # leather folds
    for x in range(32):
        t.put(48 + x, 48 + y, hexc('#5a341c'))
t.gradient('fire', 80, 48, 16, 16, [hexc(c) for c in ('#fff3a0', '#ffd34d', '#ff9a1f', '#e8581a', '#b8300f')])
t.noise('embers', 96, 48, 16, 16, [hexc('#1c1a19'), hexc('#262321'), hexc('#121110')], 0.18,
        [hexc('#ff7a1a'), hexc('#ffb13b'), hexc('#c23d10')])
t.noise('dark', 112, 48, 16, 16, [hexc('#1a1817'), hexc('#211e1c'), hexc('#161413')])
t.noise('smoke', 0, 56, 16, 16, [hexc('#5e5d5c'), hexc('#6a6968'), hexc('#575655'), hexc('#727170')])
t.noise('clay', 16, 56, 16, 16, [hexc('#9a6a4b'), hexc('#8e6044'), hexc('#a57455')], 0.1, [hexc('#6e4a33')])
t.metal_band('iron_small', 32, 56, 16, 8)

# ---------------------------------------------------------------- model
m = Model(NAME, t, fmt='geckolib')
c, g = m.cube, m.group
STONE = {'side': 'stone', 'up': 'stone', 'down': 'cobble'}

# Footprint 3x3x3 = x -24..24, y 0..48, z -8..40. Controller: front middle bottom block (x -8..8, z -8..8).
base = g('base', [0, 0, 16], [c('plinth', [-24, 0, -8], [24, 4, 40], 'cobble')])
body = g('body', [0, 0, 16], [
    c('wall_front_left', [-16, 4, -4], [-6, 26, 2], STONE),
    c('wall_front_right', [6, 4, -4], [16, 26, 2], STONE),
    c('lintel_stones', [-6, 16, -4], [6, 26, 2], STONE),
    c('core', [-16, 4, 2], [16, 26, 34], STONE),
    # the fire mouth: thin dark faces inside the opening
    c('mouth_back', [-6, 4, 1.9], [6, 16, 2], 'dark'),
    c('mouth_side_left', [-6.0, 4, -4], [-5.9, 16, 2], 'dark'),
    c('mouth_side_right', [5.9, 4, -4], [6.0, 16, 2], 'dark'),
    c('mouth_ceiling', [-6, 15.9, -4], [6, 16, 2], 'dark'),
    c('ember_bed', [-6, 4, -3], [6, 5.5, 2], 'embers'),
    c('lintel_beam', [-8, 16, -5.5], [8, 18.5, -3.5], 'wood'),
    c('buttress_front_left', [-19, 4, -7], [-13, 20, -1], 'cobble'),
    c('buttress_front_right', [13, 4, -7], [19, 20, -1], 'cobble'),
    c('buttress_back_left', [-19, 4, 31], [-13, 20, 37], 'cobble'),
    c('buttress_back_right', [13, 4, 31], [19, 20, 37], 'cobble'),
    c('band_lower', [-16.5, 22, -4.5], [16.5, 24, 34.5], 'iron'),
    c('stack', [-13, 26, 1], [13, 38, 31], STONE),
    c('band_upper', [-13.5, 32, 0.5], [13.5, 34, 31.5], 'iron'),
    c('stack_ledge', [-14, 26, 0], [14, 27.5, 32], 'cobble'),
])
chimney = g('chimney', [0, 38, 16], [
    c('chimney_north', [-9, 38, 7], [9, 48, 10], 'soot'),
    c('chimney_south', [-9, 38, 22], [9, 48, 25], 'soot'),
    c('chimney_west', [-9, 38, 10], [-6, 48, 22], 'soot'),
    c('chimney_east', [6, 38, 10], [9, 48, 22], 'soot'),
    c('chimney_throat', [-6, 38, 10], [6, 43, 22], {'side': 'dark', 'up': 'embers', 'down': 'dark'}),
])
spout = g('tap_spout', [10, 6, -6], [
    c('spout_channel', [8, 5, -8], [12, 7.5, -4], 'clay'),
    c('spout_plug', [9, 7.5, -4.5], [11, 10, -3.5], 'clay'),
])
# each flame its own bone, pivot at its foot, so it grows upwards when scaled
flame_l = g('flame_left', [-2.5, 5.5, -0.5], [c('flame_left', [-4.5, 5.5, -2], [-1, 10.5, 1], 'fire')])
flame_m = g('flame_middle', [0.5, 5.5, 0.5], [c('flame_middle', [-1.5, 5.5, -1], [2.5, 12.5, 2], 'fire')])
flame_r = g('flame_right', [3.5, 5.5, -0.5], [c('flame_right', [2, 5.5, -2], [5, 9.5, 1], 'fire')])
fire = g('fire', [0, 5.5, 0], [flame_l, flame_m, flame_r])
bellows_top = g('bellows_top', [-20.5, 14, 15], [
    c('top_board', [-24, 14, 5], [-17, 15, 24], 'wood'),
    c('handle', [-21.5, 14, 0], [-19.5, 15, 5], 'wood'),
    c('weight_stone', [-22.5, 15, 8], [-18.5, 17, 12], 'cobble'),
])
bellows_bag = g('bellows_bag', [-20.5, 9, 15], [c('leather', [-23.5, 9, 6], [-17.5, 14, 24], 'leather')])
bellows = g('bellows', [-20.5, 4, 15], [
    c('stand_front', [-23.5, 4, 7], [-17.5, 8, 9], 'wood'),
    c('stand_back', [-23.5, 4, 21], [-17.5, 8, 23], 'wood'),
    c('bottom_board', [-24, 8, 5], [-17, 9, 24], 'wood'),
    bellows_bag,
    bellows_top,
    c('nozzle', [-21.5, 9.5, 24], [-19.5, 11.5, 28], 'iron_small'),
    c('tuyere', [-19.5, 9.5, 26], [-16, 11.5, 28], 'iron_small'),
])
smoke1 = g('smoke_1', [0, 43, 16], [c('puff_1', [-2, 41, 14], [2, 45, 18], 'smoke')])
smoke2 = g('smoke_2', [1, 43, 15], [c('puff_2', [-1, 41, 13], [3, 45, 17], 'smoke')])
smoke = g('smoke', [0, 43, 16], [smoke1, smoke2])
m.root('furnace', [base, body, chimney, spout, fire, bellows, smoke])

# ---------------------------------------------------------------- animations
k = m.kf
m.animation(f'animation.{NAME}.idle', 1.0, [(fire, m.hide()), (smoke, m.hide())])
m.animation(f'animation.{NAME}.working', 2.0, [
    # bellows: board goes down 4 px while the leather bag shrinks from 5 px to 1 px
    (bellows_top, [k('position', 0, 0, 0, 0, 'catmullrom'), k('position', 0.8, 0, -4, 0, 'catmullrom'),
                   k('position', 2.0, 0, 0, 0, 'catmullrom')]),
    (bellows_bag, [k('scale', 0, 1, 1, 1, 'catmullrom'), k('scale', 0.8, 1, 0.2, 1, 'catmullrom'),
                   k('scale', 2.0, 1, 1, 1, 'catmullrom')]),
    # the fire flares up with every push of the bellows; each flame flickers on its own
    (fire, [k('scale', 0, 1, 1, 1), k('scale', 0.8, 1.1, 1.35, 1.1), k('scale', 1.2, 1, 1.1, 1), k('scale', 2.0, 1, 1, 1)]),
    (flame_l, [k('scale', 0, 1, 1, 1), k('scale', 0.3, 1, 0.8, 1), k('scale', 0.7, 1, 1.15, 1), k('scale', 1.1, 1, 0.9, 1),
               k('scale', 1.6, 1, 1.1, 1), k('scale', 2.0, 1, 1, 1)]),
    (flame_m, [k('scale', 0, 1, 1, 1), k('scale', 0.4, 1, 1.15, 1), k('scale', 0.9, 1, 0.85, 1), k('scale', 1.4, 1, 1.1, 1),
               k('scale', 2.0, 1, 1, 1)]),
    (flame_r, [k('scale', 0, 1, 1, 1), k('scale', 0.25, 1, 1.2, 1), k('scale', 0.75, 1, 0.85, 1), k('scale', 1.3, 1, 1.15, 1),
               k('scale', 2.0, 1, 1, 1)]),
    # two smoke puffs rise out of the chimney, half a cycle apart. The second one starts half way up and jumps back
    # to the start at 1.0 s with 'step' keyframes, so the loop has no gap.
    (smoke1, [k('position', 0, 0, 0, 0), k('position', 2.0, 1, 18, -1),
              k('scale', 0, 0.5, 0.5, 0.5), k('scale', 1.2, 1.3, 1.3, 1.3), k('scale', 2.0, 0, 0, 0)]),
    (smoke2, [k('position', 0, -0.5, 9, 0.5), k('position', 0.99, -1, 18, 1), k('position', 1.0, 0, 0, 0, 'step'),
              k('position', 2.0, -0.5, 9, 0.5),
              k('scale', 0, 1.1, 1.1, 1.1), k('scale', 0.2, 1.3, 1.3, 1.3), k('scale', 0.99, 0, 0, 0),
              k('scale', 1.0, 0.5, 0.5, 0.5, 'step'), k('scale', 2.0, 1.1, 1.1, 1.1)]),
])

print(m.save(sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else None), 'cubes')
