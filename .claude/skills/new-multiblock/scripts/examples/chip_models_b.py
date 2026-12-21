"""First drafts of the GeckoLib models of five machines of the chip production (stage 7, DESIGN.md: Chip
production), as Blockbench projects: Lithography Stepper, Wet Bench, Ion Implanter, Sputter Chamber and Packaging
Line. The other machines of the chain are in chip_models_a.py.

    python -I chip_models_b.py <out dir>            writes <out>/<name>/<name>.bbmodel for every machine
    python -I chip_models_b.py <out dir> <name>...  only these machines

Same grid and look as stage6_7_models.py: the controller block is x -8..8, y 0..16, z -8..8, the front faces north
(-z); a W x H x D structure spans x -8 - 16 * (W // 2) .. 8 + 16 * (W // 2), y 0 .. 16 * H, z -8 .. -8 + 16 * D.
Stage 7 machines wear the blue-grey Titanium Casing panels ('ti'). Like real fab equipment they are large.

Each machine has the animations idle and working. Glowing parts are hidden while idle.
"""
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
from bbmodel import Model, hexc  # noqa: E402
from stage2_3_models import pulse, spin  # noqa: E402
from stage6_7_models import atlas, cyl, flicker_glow, jitter, pipe, plinth, port, throb  # noqa: E402


def chip_atlas(seed):
    """The stage 6 and 7 atlas with the materials of the chip machines added in its free corners: wafer (a bluish
    silicon sheen), acid (yellow-green etching bath) and granite (the stepper's dark stone base)."""
    t = atlas(seed)
    t.noise('wafer', 60, 160, 20, 16, [hexc('#5a6ea8'), hexc('#6a5aa8'), hexc('#4e8aa8'), hexc('#7a8ec0')], 0.05,
            [hexc('#c8d8ff')])
    t.noise('acid', 232, 224, 24, 32, [hexc('#b8d43a'), hexc('#c4dc48'), hexc('#aac830')], 0.06, [hexc('#e8f490')])
    t.noise('granite', 128, 224, 32, 16, [hexc('#3a3c40'), hexc('#34363a'), hexc('#404246')], 0.12,
            [hexc('#6a6e74'), hexc('#22242a')])
    return t


def step_keys(m, channel, steps, hold, move, interp='linear'):
    """Keyframes for a part that moves to each of the steps (x, y, z) in turn: `move` seconds to get there, then
    `hold` seconds still. Ends where it starts, so the loop is seamless."""
    k = m.kf
    frames, t = [], 0.0
    for idx, (x, y, z) in enumerate(steps + [steps[0]]):
        if idx:
            t += move
        frames.append(k(channel, round(t, 3), x, y, z, interp))
        if idx < len(steps):
            t += hold
            frames.append(k(channel, round(t, 3), x, y, z, interp))
    return frames, round(t, 3)


# ================================================================ stage 7: chip production

def lithography_stepper():
    """5 x 5 x 5. A step-and-repeat lithography tool, the biggest machine of the chain: an open frame of four corner
    pillars with side and back walls, so the inside shows from the front. At the bottom the wafer stage sits on a
    dark granite block; the lens column comes down the middle from the reticle stage, where the reticle loader at the
    east puts in the photomask. On top the UV light source housing with a purple window. The wafer handler robot
    stands at the west. While it works the stage steps the wafer under the lens in a grid, and each step flashes."""
    name = 'lithography_stepper'
    m = Model(name, chip_atlas(91))
    c, g = m.cube, m.group
    parts = plinth(m, 5, 5)
    for sx, x0 in (('w', -40), ('e', 34)):
        for sz, z0 in (('n', -8), ('s', 66)):
            parts.append(c(f'pillar_{sx}_{sz}', [x0, 4, z0], [x0 + 6, 64, z0 + 6], 'ti'))
    parts += [
        c('wall_w', [-39.5, 4, -2], [-36.5, 64, 66], {'side': 'ti', 'east': 'steel'}),
        c('wall_e', [36.5, 4, -2], [39.5, 64, 66], {'side': 'ti', 'west': 'steel'}),
        c('wall_back', [-36.5, 4, 63], [36.5, 64, 66], {'side': 'ti', 'north': 'steel'}),
        # the UV light source housing on top
        c('housing', [-40, 64, -8], [40, 80, 72], {'side': 'ti', 'up': 'ti', 'down': 'steel'}),
        c('window_frame', [-14, 66, -8.5], [14, 78, -8], 'steel'),
        c('screen', [-36, 68, -8.5], [-20, 76, -8], 'screen'),
        c('panel', [20, 66, -8.5], [36, 78, -8], 'panel'),
        c('lamp_housing', [-10, 80, 20], [10, 80.2, 44], 'grate'),
        # the granite block and the stage rails
        c('base', [-30, 4, 2], [30, 14, 60], {'side': 'steel', 'up': 'granite'}),
        c('rail_w', [-26, 14, 8], [-22, 16, 56], 'chrome'),
        c('rail_e', [22, 14, 8], [26, 16, 56], 'chrome'),
        # the lens column from the reticle stage down to just over the wafer
        c('reticle_stage', [-20, 52, 14], [20, 56, 50], {'side': 'steel', 'up': 'ti', 'down': 'steel'}),
        c('reticle', [-8, 56, 24], [8, 56.6, 40], 'chrome'),
        c('loader', [24, 44, 18], [36.4, 62, 46], 'ti'),
        c('loader_arm', [18, 55, 29], [24, 57, 35], 'chrome'),
        c('mask_stack', [26, 40, 22], [34, 44, 42], {'side': 'blue', 'up': 'chrome'}),
        c('loader_post', [28, 16, 26], [32, 40, 38], 'ti'),
        c('column_mount', [-14, 46, 18], [14, 52, 46], 'ti'),
    ]
    parts += cyl(m, 'lens', 'y', 0, 32, 28, 46, 9, 'ti')
    parts += cyl(m, 'lens_band_low', 'y', 0, 32, 30, 32, 9.4, 'steel')
    parts += cyl(m, 'lens_band_high', 'y', 0, 32, 40, 42, 9.4, 'steel')
    parts += cyl(m, 'lens_tip', 'y', 0, 32, 24, 28, 5, 'chrome')
    parts += cyl(m, 'lamp_pipe', 'y', 0, 32, 56.6, 64, 4, 'ti')
    # the wafer handler robot at the west
    parts += cyl(m, 'handler_base', 'y', -30, 50, 4, 22, 4, 'ti')
    parts += [port(m, 'energy', 'east', 39.5, 56, 6), port(m, 'item', 'west', -39.5, 30, 6)]
    body = g('body', [0, 0, 32], parts)
    handler = g('handler', [-30, 22, 50], [
        c('handler_shoulder', [-33, 22, 47], [-27, 26, 53], 'chrome'),
        c('handler_arm', [-32, 23, 34], [-28, 25, 50], 'ti'),
        c('handler_fork', [-31.5, 23, 28], [-28.5, 23.6, 34], 'chrome')])
    stage = g('stage', [0, 16, 32], [
        c('stage_x', [-24, 16, 12], [24, 19, 52], 'steel'),
        c('stage_table', [-14, 19, 18], [14, 21, 46], 'chrome')]
        + cyl(m, 'chuck', 'y', 0, 32, 21, 22, 10, 'steel')
        + cyl(m, 'wafer', 'y', 0, 32, 22, 22.6, 8.5, 'wafer'))
    flash = g('flash', [0, 22.6, 32], cyl(m, 'beam', 'y', 0, 32, 22.7, 23.9, 3.2, 'plasma'))
    window = g('window', [0, 72, -8.3], [c('uv_window', [-12, 67, -8.6], [12, 77, -8.1], 'arc')])
    light = g('light', [30, 81, 4], [c('light', [28, 80, 2], [32, 82.5, 6], 'lamp_green')])
    m.root(name, [body, stage, flash, handler, window, light])
    k = m.kf
    grid = [(-6, 0, -6), (0, 0, -6), (6, 0, -6), (6, 0, 0), (0, 0, 0), (-6, 0, 0), (-6, 0, 6), (0, 0, 6), (6, 0, 6)]
    stage_frames, length = step_keys(m, 'position', grid, 0.45, 0.15)
    # the flash lights while the stage holds still, and is off while it moves
    flash_frames, t = [k('scale', 0, 0, 0, 0)], 0.0
    for _ in grid:
        flash_frames += [k('scale', round(t + 0.05, 3), 1, 1, 1), k('scale', round(t + 0.4, 3), 1, 1, 1),
                         k('scale', round(t + 0.45, 3), 0, 0, 0)]
        t += 0.6
    flash_frames.append(k('scale', length, 0, 0, 0))
    m.animation(f'animation.{name}.idle', 1.0, [(flash, m.hide()), (window, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', length, [
        (stage, stage_frames), (flash, flash_frames),
        (handler, [k('rotation', 0, 0, 0, 0), k('rotation', length / 2, 0, 30, 0), k('rotation', length, 0, 0, 0)]),
        flicker_glow(m, window, length, 0.6, (1.0, 1.04, 0.97, 1.03, 0.98, 1.05)), throb(m, light, length, 1.3)])
    return m


def wet_bench():
    """7 x 3 x 3. A long wet bench: a cabinet with a row of four recessed baths (water, water, the yellow-green
    hydrofluoric acid etch, water), a splash shield at the back with an exhaust plenum on top, and a gantry robot on
    a rail along the shield that carries a cassette of wafers from bath to bath and dips it into each."""
    name = 'wet_bench'
    m = Model(name, chip_atlas(92))
    c, g = m.cube, m.group
    parts = plinth(m, 7, 3)
    parts += [
        c('cabinet_w', [-56, 4, -4], [0, 22, 36], 'ti'),
        c('cabinet_e', [0, 4, -4], [56, 22, 36], 'ti'),
        c('doors_w', [-52, 7, -4.4], [-4, 19, -4], 'grate'),
        c('doors_e', [4, 7, -4.4], [44, 19, -4], 'grate'),
        c('panel', [46, 7, -4.5], [54, 19, -4], 'panel'),
        c('deck_front_w', [-56, 22, -4], [0, 26, 4], 'ti'),
        c('deck_front_e', [0, 22, -4], [56, 26, 4], 'ti'),
        c('deck_back_w', [-56, 22, 28], [0, 26, 36], 'ti'),
        c('deck_back_e', [0, 22, 28], [56, 26, 36], 'ti'),
        # splash shield and exhaust plenum
        c('shield_w', [-56, 26, 34], [0, 44, 38], {'side': 'ti', 'north': 'steel'}),
        c('shield_e', [0, 26, 34], [56, 44, 38], {'side': 'ti', 'north': 'steel'}),
        c('plenum_w', [-56, 44, 30], [0, 48, 40], {'side': 'ti', 'up': 'grate'}),
        c('plenum_e', [0, 44, 30], [56, 48, 40], {'side': 'ti', 'up': 'grate'}),
        c('side_w', [-56, 26, 4], [-54, 34, 34], 'ti'),
        c('side_e', [54, 26, 4], [56, 34, 34], 'ti'),
        c('rail_w', [-54, 40, 28], [0, 43, 32], 'chrome'),
        c('rail_e', [0, 40, 28], [54, 43, 32], 'chrome'),
        port(m, 'energy', 'west', -56, 16, 6),
        port(m, 'gas', 'east', 56, 16, 6),
    ]
    baths = [(-46, -26, 'water'), (-22, -2, 'water'), (2, 22, 'acid'), (26, 46, 'water')]
    dividers = [(-56, -46), (-26, -22), (-2, 2), (22, 26), (46, 56)]
    for n, (x0, x1) in enumerate(dividers):
        parts.append(c(f'divider_{n}', [x0, 22, 4], [x1, 26, 28], 'ti'))
    for n, (x0, x1, liquid) in enumerate(baths):
        parts.append(c(f'bath_{n}', [x0, 19, 4], [x1, 23, 28], {'side': 'steel', 'up': liquid}))
        parts.append(c(f'bath_rim_{n}', [x0, 25.6, 3.6], [x1, 26.2, 4.4], 'chrome'))
    parts += [pipe(m, 'acid_line', [12, 26, 32], [15, 34, 35]), c('acid_valve', [11, 30, 30], [16, 34, 33], 'red')]
    body = g('body', [0, 0, 16], parts)
    # the cassette hangs from a boom; the hoist lowers it into the bath
    hoist = g('hoist', [-36, 36, 16], [
        c('hanger', [-37, 30, 15], [-35, 37, 17], 'chrome'),
        c('cassette', [-42, 26, 11], [-30, 32, 21], {'side': 'fibre_white', 'up': 'chrome'}),
        c('wafers', [-41, 26.5, 12.5], [-31, 31.5, 19.5], 'wafer')])
    robot = g('robot', [-36, 40, 30], [
        c('carriage', [-41, 38, 26], [-31, 46, 34], 'ti'),
        c('boom', [-38, 37, 14], [-34, 40, 30], 'ti'),
        c('motor', [-40, 46, 28], [-32, 49, 32], 'blue')] + [hoist])
    light = g('light', [50, 23.5, -4.3], [c('light', [48.5, 22, -4.6], [51.5, 25, -4], 'lamp_amber')])
    fumes = g('fumes', [12, 26.5, 16], [c('fumes', [3, 26.1, 5], [21, 26.3, 27], 'acid')])
    m.root(name, [body, robot, light, fumes])
    k = m.kf
    # bath by bath: dip (0.3 s down, 0.8 s in the bath, 0.3 s up), then move on; from the last bath back to the first
    rob, hoi, t = [], [], 0.0
    for n in range(4):
        x = 24 * n
        rob += [k('position', round(t, 3), -x, 0, 0), k('position', round(t + 1.6, 3), -x, 0, 0)]
        hoi += [k('position', round(t, 3), 0, 0, 0), k('position', round(t + 0.2, 3), 0, 0, 0),
                k('position', round(t + 0.5, 3), 0, -8, 0), k('position', round(t + 1.3, 3), 0, -8, 0),
                k('position', round(t + 1.6, 3), 0, 0, 0)]
        t += 2.0
    t += 0.8
    rob.append(k('position', round(t, 3), 0, 0, 0))
    hoi.append(k('position', round(t, 3), 0, 0, 0))
    m.animation(f'animation.{name}.idle', 1.0, [(light, m.hide()), (fumes, m.hide())])
    m.animation(f'animation.{name}.working', round(t, 3), [(robot, rob), (hoist, hoi), throb(m, light, round(t, 3), 1.3),
                                                          pulse(m, fumes, round(t, 3), 1.02)])
    return m


def ion_implanter():
    """7 x 4 x 4. An ion implanter: at the west the ion source box stands on four ribbed white high-voltage
    insulators; its beam runs east through the analyzer magnet (blue yoke between two copper coils) and the ribbed
    acceleration column into the end station, a tall chamber with cryo pumps on top and a round view port in front,
    where the wafer wheel spins. A console stands in front of the magnet."""
    name = 'ion_implanter'
    m = Model(name, chip_atlas(93))
    c, g = m.cube, m.group
    parts = plinth(m, 7, 4)
    for n, (x, z) in enumerate(((-50, 8), (-34, 8), (-50, 40), (-34, 40))):
        parts += cyl(m, f'insulator_{n}', 'y', x, z, 4, 24, 3, 'fibre_white')
    parts += [
        c('source', [-55, 24, 2], [-29, 46, 46], {'side': 'ti', 'up': 'grate'}),
        c('source_hazard', [-55, 24, 1.6], [-29, 27, 2], 'hazard'),
        c('source_window', [-48, 32, 1.5], [-36, 40, 2], 'steel'),
        c('magnet_yoke', [-18, 22, 10], [6, 46, 38], 'blue'),
        c('coil_low', [-16, 16, 8], [4, 24, 40], {'side': 'coil', 'up': 'copper_sheet', 'down': 'copper_sheet'}),
        c('coil_high', [-16, 44, 8], [4, 52, 40], {'side': 'coil', 'up': 'copper_sheet', 'down': 'copper_sheet'}),
        c('magnet_stand', [-14, 4, 12], [2, 16, 36], 'ti'),
        c('column_stand', [10, 4, 18], [24, 26, 30], 'ti'),
        c('chamber', [28, 4, 4], [55, 52, 50], {'side': 'ti', 'up': 'steel'}),
        c('chamber_hazard', [28, 4, 3.6], [55, 7, 4], 'hazard'),
        c('frame_n', [27, 40, 0], [55, 43, 4], 'steel'),
        c('frame_s', [27, 13, 0], [55, 16, 4], 'steel'),
        c('frame_w', [27, 16, 0], [30, 40, 4], 'steel'),
        c('frame_e', [52, 16, 0], [55, 40, 4], 'steel'),
        c('view', [30, 16, 3.5], [52, 40, 4], 'black'),
        c('console', [-26, 4, -6], [-8, 18, 6], 'ti'),
        c('console_screen', [-24, 9, -6.5], [-10, 17, -6], 'screen'),
        c('rack', [8, 4, 44], [26, 50, 56], 'ti'),
        c('rack_grate', [10, 8, 43.6], [24, 46, 44], 'grate'),
        port(m, 'energy', 'south', 56, 17, 8),
        port(m, 'item', 'east', 55, 26, 8),
        port(m, 'gas', 'west', -55, 14, 30),
    ]
    parts += cyl(m, 'beam_source', 'x', 34, 24, -29, -18, 3, 'steel')
    for n in range(10):
        parts += cyl(m, f'column_{n}', 'x', 34, 24, 6 + 2 * n, 8 + 2 * n, 8 if n % 2 else 7,
                     'fibre_white' if n % 2 else 'steel')
    parts += cyl(m, 'beam_end', 'x', 34, 24, 26, 28, 4, 'steel')
    for n, x in enumerate((35, 48)):
        parts += cyl(m, f'cryo_{n}', 'y', x, 27, 52, 60, 5, 'chrome')
        parts += cyl(m, f'cryo_cap_{n}', 'y', x, 27, 60, 62, 3, 'steel')
    body = g('body', [0, 0, 24], parts)
    wafers = []
    for n in range(6):
        a = math.radians(60 * n)
        x, y = 41 + 6.5 * math.cos(a), 28 + 6.5 * math.sin(a)
        wafers.append(c(f'wafer_{n}', [x - 2.2, y - 2.2, 0.8], [x + 2.2, y + 2.2, 1.2], 'wafer'))
    wheel = g('wheel', [41, 28, 2], cyl(m, 'wheel', 'z', 41, 28, 1.2, 3.4, 10, 'steel')
              + cyl(m, 'hub', 'z', 41, 28, 0.6, 1.2, 2, 'chrome') + wafers)
    beam = g('beam', [-42, 36, 1.4], [
        c('source_glow', [-47, 33, 1.3], [-37, 39, 1.5], 'plasma'),
        c('beam_glow_w', [-28, 37.1, 23], [-19, 37.3, 25], 'arc'),
        c('beam_glow_e', [6, 42.1, 23], [26, 42.3, 25], 'arc')])
    light = g('light', [-42, 47, 24], [c('light', [-44, 46, 22], [-40, 48.5, 26], 'lamp_red')])
    m.root(name, [body, wheel, beam, light])
    m.animation(f'animation.{name}.idle', 1.0, [(beam, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, [
        spin(m, wheel, 'z', 2.0, 2), pulse(m, beam, 2.0, 1.04), throb(m, light, 2.0, 1.3)])
    return m


def sputter_chamber():
    """5 x 4 x 5. A sputtering cluster tool: on a base cabinet the round central transfer chamber, with three round
    process chambers around it (west, east, back), each with a blue magnetron on its lid and view ports in which the
    purple argon plasma glows; the load lock in front of the transfer chamber, two cryo pumps at the front corners,
    and the argon gas box at the back west with lines to the chambers. The transfer arm on the lid turns from
    chamber to chamber."""
    name = 'sputter_chamber'
    m = Model(name, chip_atlas(94))
    c, g = m.cube, m.group
    parts = plinth(m, 5, 5)
    parts += [
        c('base', [-34, 4, 2], [34, 20, 64], 'ti'),
        c('base_screen', [-32, 8, 1.5], [-20, 16, 2], 'screen'),
        c('base_panel', [12, 6, 1.5], [30, 18, 2], 'panel'),
        c('load_lock', [-8, 20, 4], [8, 34, 20], 'ti'),
        c('lock_door', [-6, 22, 3.5], [6, 32, 4], 'steel'),
        c('lock_tunnel', [-4, 24, 18], [4, 30, 20], 'steel'),
        c('gas_box', [-38, 20, 54], [-24, 42, 68], {'side': 'ti', 'north': 'grate'}),
        pipe(m, 'gas_back', [-24, 38, 58], [-6, 41, 61]),
        pipe(m, 'gas_west', [-34, 42, 40], [-31, 45, 58]),
        pipe(m, 'gas_riser', [-34, 41, 55], [-31, 45, 58]),
        port(m, 'energy', 'east', 34, 46, 6),
        port(m, 'gas', 'west', -38, 61, 24),
        port(m, 'item', 'north', 2, -11, 6),
    ]
    parts += cyl(m, 'transfer', 'y', 0, 32, 20, 34, 13, 'ti')
    parts += cyl(m, 'transfer_lid', 'y', 0, 32, 34, 36, 14, 'steel')
    for n, (x, z, side) in enumerate(((-24, 32, 'west'), (24, 32, 'east'), (0, 54, 'south'))):
        parts += cyl(m, f'chamber_{n}', 'y', x, z, 20, 40, 9, 'ti')
        parts += cyl(m, f'chamber_flange_{n}', 'y', x, z, 30, 32, 9.4, 'steel')
        parts += cyl(m, f'chamber_lid_{n}', 'y', x, z, 40, 43, 7, 'steel')
        parts += cyl(m, f'magnetron_{n}', 'y', x, z, 43, 50, 4, 'blue')
        if x:
            parts.append(c(f'tunnel_{n}', [min(x * 13 / 24, x * 15 / 24), 24, 29], [max(x * 13 / 24, x * 15 / 24), 30, 35],
                           'steel'))
        else:
            parts.append(c(f'tunnel_{n}', [-3, 24, 44], [3, 30, 46], 'steel'))
    for n, x in enumerate((-28, 28)):
        parts += cyl(m, f'cryo_{n}', 'y', x, 10, 20, 36, 5, 'chrome')
        parts += cyl(m, f'cryo_cap_{n}', 'y', x, 10, 36, 38, 3, 'steel')
    body = g('body', [0, 0, 32], parts)
    plasma = g('plasma', [0, 30, 32], [
        c('port_w', [-33.6, 25, 29], [-33.05, 31, 35], 'plasma'),
        c('port_w_front', [-27, 25, 22.4], [-21, 31, 23.05], 'plasma'),
        c('port_e', [33.05, 25, 29], [33.6, 31, 35], 'plasma'),
        c('port_e_front', [21, 25, 22.4], [27, 31, 23.05], 'plasma'),
        c('port_s', [-3, 25, 63.05], [3, 31, 63.6], 'plasma')])
    arm = g('arm', [0, 36, 32], cyl(m, 'arm_hub', 'y', 0, 32, 36, 40, 4, 'chrome')
            + [c('arm', [-1.5, 37, 18], [1.5, 39, 32], 'chrome'), c('arm_paddle', [-3, 37.2, 16], [3, 38.8, 20], 'ti')])
    light = g('light', [-31, 43, 61], [c('light', [-33, 42, 59], [-29, 44.5, 63], 'lamp_blue')])
    m.root(name, [body, plasma, arm, light])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(plasma, m.hide()), (light, m.hide())])
    # front (load lock) -> west -> back -> east -> front: a quarter turn each, with a pause at every chamber
    turn = []
    for n, angle in enumerate((0, 90, 180, 270)):
        turn += [k('rotation', round(1.5 * n, 3), 0, angle, 0), k('rotation', round(1.5 * n + 1.0, 3), 0, angle, 0)]
    turn.append(k('rotation', 6.0, 0, 360, 0))
    m.animation(f'animation.{name}.working', 6.0, [
        (arm, turn), flicker_glow(m, plasma, 6.0, 0.5, (1.0, 1.06, 0.96, 1.04, 0.98, 1.08)),
        throb(m, light, 6.0, 1.3)])
    return m


def packaging_line():
    """7 x 3 x 3. An inline packaging line along a conveyor from west to east: the lead frame magazine and the die
    bonder with its pick head, the wire bonder with its fine capillary and wire spool, the molding press (two posts,
    a crown and a ram), the trim and marking station under a hood with a laser window, and the output tray. A resin
    tank and a service cabinet stand behind the press. Chips move on step by step; the press closes on each."""
    name = 'packaging_line'
    m = Model(name, chip_atlas(95))
    c, g = m.cube, m.group
    parts = plinth(m, 7, 3)
    parts += [
        c('bed_w', [-56, 4, 8], [0, 16, 24], 'ti'),
        c('bed_e', [0, 4, 8], [56, 16, 24], 'ti'),
        c('bed_hazard_w', [-56, 6, 7.6], [0, 8.5, 8], 'hazard'),
        c('bed_hazard_e', [0, 6, 7.6], [56, 8.5, 8], 'hazard'),
        c('belt_w', [-54, 16, 10], [0, 17, 22], 'rubber'),
        c('belt_e', [0, 16, 10], [54, 17, 22], 'rubber'),
        c('magazine', [-56, 16, 10], [-52, 28, 22], {'side': 'copper_sheet', 'up': 'steel'}),
        # die bonder
        c('bonder_column', [-50, 16, 24], [-38, 44, 36], 'ti'),
        c('bonder_arm', [-46, 36, 10], [-42, 40, 24], 'ti'),
        c('bonder_screen', [-48, 28, 23.5], [-40, 36, 24], 'screen'),
        # wire bonder
        c('wire_column', [-26, 16, 26], [-14, 40, 36], 'ti'),
        c('wire_arm', [-22, 34, 12], [-18, 38, 26], 'ti'),
        # molding press
        c('press_post_w', [0, 16, 4], [4, 44, 28], 'ti'),
        c('press_post_e', [16, 16, 4], [20, 44, 28], 'ti'),
        c('press_crown', [-1, 40, 3], [21, 48, 29], {'side': 'ti', 'up': 'steel'}),
        c('press_cylinder', [6, 48, 12], [14, 48.2, 20], 'pipe_end'),
        c('press_die', [3, 16, 9], [17, 18, 23], 'steel'),
        # trim and marking station
        c('hood', [26, 16, 6], [42, 32, 26], 'ti'),
        c('hood_window', [29, 20, 5.5], [39, 28, 6], 'black'),
        # output tray and end cabinet
        c('end_cabinet', [44, 4, 26], [56, 16, 40], 'ti'),
        c('tray', [44, 16, 26], [56, 19, 38], {'side': 'steel', 'up': 'graphite'}),
        c('tray_chip_0', [46, 19, 28], [50, 20.5, 32], 'black'),
        c('tray_chip_1', [51, 19, 28], [55, 20.5, 32], 'black'),
        c('tray_chip_2', [46, 19, 33], [50, 20.5, 37], 'black'),
        # service cabinet behind the press
        c('service', [-10, 4, 30], [30, 30, 40], 'ti'),
        c('service_panel', [-6, 10, 29.5], [6, 24, 30], 'panel'),
        port(m, 'energy', 'west', -56, 32, 6),
        port(m, 'fluid', 'south', 40, 20, 8),
        port(m, 'item', 'east', 56, 33, 4),
    ]
    parts += cyl(m, 'resin_tank', 'y', 10, 34, 30, 44, 5, 'ti')
    parts += cyl(m, 'spool', 'x', 30, 31, -14, -11, 4, 'copper_sheet')
    body = g('body', [0, 0, 16], parts)
    pick = g('pick', [-44, 30, 16], [c('pick_head', [-45.5, 26, 14], [-42.5, 36, 18], 'chrome')])
    capillary = g('capillary', [-20, 28, 16], [c('capillary', [-21, 21, 15], [-19, 34, 17], 'chrome'),
                                              c('wire_head', [-22, 30, 13], [-18, 33, 19], 'steel')])
    ram = g('ram', [10, 30, 16], [c('ram', [3, 28, 8], [17, 40, 24], {'side': 'steel', 'down': 'heat'})])
    chips = g('chips', [0, 17, 16], [c(f'chip_{n}', [x - 2, 17, 14], [x + 2, 18.5, 18], 'black')
                                     for n, x in enumerate((-44, -20, 10, 34))])
    laser = g('laser', [34, 24, 5.6], [c('laser', [30, 21, 5.4], [38, 27, 5.6], 'lamp_red')])
    light = g('light', [-44, 45, 30], [c('light', [-46, 44, 28], [-42, 46.5, 32], 'lamp_green')])
    m.root(name, [body, pick, capillary, ram, chips, laser, light])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(laser, m.hide()), (light, m.hide())])
    # the chips move one station on (the stations are 24 to 30 px apart, the chips move 24 px), then everything works
    m.animation(f'animation.{name}.working', 3.0, [
        (chips, [k('position', 0, 0, 0, 0), k('position', 0.6, -24, 0, 0), k('position', 2.99, -24, 0, 0),
                 k('position', 3.0, 0, 0, 0)]),
        (ram, [k('position', 0, 0, 0, 0), k('position', 0.8, 0, 0, 0), k('position', 1.2, 0, -10, 0),
               k('position', 1.9, 0, -10, 0), k('position', 2.3, 0, 0, 0), k('position', 3.0, 0, 0, 0)]),
        (pick, [k('position', 0, 0, 0, 0), k('position', 0.8, 0, 0, 0), k('position', 1.1, 0, -8, 0),
                k('position', 1.5, 0, -8, 0), k('position', 1.9, 0, 0, 0), k('position', 3.0, 0, 0, 0)]),
        jitter(m, capillary, 3.0, (0, 0, -3, 0, -3, 0, -3, 0, -3, 0, 0)),
        (laser, [k('scale', 0, 0, 0, 0), k('scale', 0.8, 0, 0, 0), k('scale', 0.81, 1, 1, 1),
                 k('scale', 2.2, 1, 1, 1), k('scale', 2.21, 0, 0, 0), k('scale', 3.0, 0, 0, 0)]),
        throb(m, light, 3.0, 1.3)])
    return m


MACHINES = {f.__name__: f for f in (lithography_stepper, wet_bench, ion_implanter, sputter_chamber, packaging_line)}

if __name__ == '__main__':
    out = sys.argv[1]
    for n in sys.argv[2:] or MACHINES:
        model = MACHINES[n]()
        os.makedirs(os.path.join(out, n), exist_ok=True)
        print(n, model.save(os.path.join(out, n, f'{n}.bbmodel'), os.path.join(out, n, f'{n}.png')), 'cubes')
