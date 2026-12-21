"""First drafts of the GeckoLib models of the Assembler (stage 5) and the first four machines of the chip production
(stage 7: Wafer Saw, Lapping Machine, Oxidation Furnace, Spin Coater), as Blockbench projects. Same grid, atlas and
building blocks as stage6_7_models.py: the controller block is x -8..8, y 0..16, z -8..8, the front faces north (-z),
+x is east. Position keyframes negate x (a keyframe x of -8 moves a bone 8 px east).

    python -I chip_models_a.py <out dir> [<name>...]

Each machine has the animations idle and working. Glowing parts are hidden while idle.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
from bbmodel import Model  # noqa: E402
from stage2_3_models import spin  # noqa: E402
from stage6_7_models import atlas, cyl, jitter, pipe, plinth, port, throb  # noqa: E402


# ================================================================ stage 5

def assembler():
    """5 x 3 x 4. A conveyor belt runs east-west through the middle of the machine under a steel gantry. Behind the
    belt two robot arms on pedestals, with yellow joints, turn from the part trays at the back to the belt and back,
    and a part rides the belt from west to east. A control cabinet with a screen stands at the back east."""
    name = 'assembler'
    m = Model(name, atlas(81))
    c, g = m.cube, m.group
    parts = plinth(m, 5, 4)
    # conveyor: bed, belt, end rollers, legs
    parts += [
        c('bed_w', [-38, 6, 4], [0, 12, 20], 'steel'),
        c('bed_e', [0, 6, 4], [38, 12, 20], 'steel'),
        c('rail_n', [-38, 12, 3], [38, 14, 4.5], 'pipe'),
        c('rail_s', [-38, 12, 19.5], [38, 14, 21], 'pipe'),
    ]
    for i, x0 in enumerate((-36, -18, 0, 18)):
        parts.append(c(f'belt_{i}', [x0, 12, 4.5], [x0 + 18, 13, 19.5], 'rubber'))
    for i, x in enumerate((-36, -12, 12, 36)):
        parts.append(c(f'leg_{i}', [x - 1.5, 4, 5], [x + 1.5, 6, 19], 'pipe_dark'))
    parts += cyl(m, 'roller_w', 'z', -37, 12, 4.5, 19.5, 2.5, 'chrome')
    parts += cyl(m, 'roller_e', 'z', 37, 12, 4.5, 19.5, 2.5, 'chrome')
    # gantry over the belt
    for i, (x, z) in enumerate(((-38, -2), (38, -2), (-38, 26), (38, 26))):
        parts.append(c(f'post_{i}', [x - 2, 4, z - 2], [x + 2, 44, z + 2], 'steel'))
    parts += [
        pipe(m, 'beam_n_w', [-40, 44, -4], [0, 48, 0]),
        pipe(m, 'beam_n_e', [0, 44, -4], [40, 48, 0]),
        pipe(m, 'beam_s_w', [-40, 44, 24], [0, 48, 28]),
        pipe(m, 'beam_s_e', [0, 44, 24], [40, 48, 28]),
        c('cross_w', [-40, 44.2, 0], [-36, 47.8, 24], 'pipe_dark'),
        c('cross_e', [36, 44.2, 0], [40, 47.8, 24], 'pipe_dark'),
        c('hazard_w', [-38.5, 30, -4.3], [-37.5, 40, -4], 'hazard'),
        c('lamp_bar', [-12, 42, 10], [12, 44, 14], 'pipe_dark'),
        c('lamp_hood', [-12, 41.5, 9.5], [12, 42, 14.5], 'chrome'),
    ]
    # part trays at the back
    for i, x0 in enumerate((-38, 24)):
        parts += [c(f'tray_{i}', [x0, 4, 40], [x0 + 14, 14, 54], {'side': 'steel', 'up': 'pipe_dark'}),
                  c(f'tray_{i}_lip', [x0 - 0.5, 14, 39.5], [x0 + 14.5, 15, 54.5], 'pipe')]
        for j, (dx, dz, tex) in enumerate(((3, 3, 'chrome'), (8, 4, 'copper_sheet'), (4, 9, 'copper_sheet'),
                                           (9, 9, 'chrome'))):
            parts.append(c(f'tray_{i}_part_{j}', [x0 + dx, 15, 40 + dz], [x0 + dx + 3, 17, 40 + dz + 3], tex))
    # control cabinet, cable duct, ports
    parts += [
        c('cabinet', [-8, 4, 44], [20, 40, 56], 'steel'),
        c('cabinet_top', [-8.5, 40, 43.5], [20.5, 41.5, 56.5], 'pipe_dark'),
        c('screen', [-4, 24, 43.5], [10, 34, 44], 'screen'),
        c('panel', [-4, 10, 43.5], [16, 20, 44], 'panel'),
        c('duct', [-8, 4, 30], [20, 7, 44], 'pipe_dark'),
        port(m, 'energy', 'east', 40, 44, 4),
        port(m, 'item', 'west', -40, 12, 4),
        port(m, 'item', 'south', 56, -30, 4),
    ]
    body = g('body', [0, 0, 16], parts)

    def arm(tag, x):
        """A robot arm on a pedestal at (x, 32): the turret turns about y, the forearm dips to grip."""
        ped = [c(f'{tag}_pedestal', [x - 5, 4, 27], [x + 5, 10, 37], 'steel')]
        ped += cyl(m, f'{tag}_base', 'y', x, 32, 10, 14, 4.5, 'pipe_dark')
        gripper = g(f'{tag}_gripper', [x, 30, 13], [
            c(f'{tag}_wrist', [x - 2, 28, 11], [x + 2, 31, 15], 'lamp_amber'),
            c(f'{tag}_finger_w', [x - 2, 23, 12], [x - 1, 28, 14], 'chrome'),
            c(f'{tag}_finger_e', [x + 1, 23, 12], [x + 2, 28, 14], 'chrome')])
        forearm = g(f'{tag}_forearm', [x, 34, 30], [
            c(f'{tag}_elbow', [x - 2.5, 31.5, 27.5], [x + 2.5, 36.5, 32.5], 'lamp_amber'),
            c(f'{tag}_lower_arm', [x - 1.5, 32, 13], [x + 1.5, 35, 28], 'steel'),
            pipe(m, f'{tag}_hose', [x + 1.5, 34, 15], [x + 2.5, 35, 27]),
            gripper])
        turret = g(f'{tag}_turret', [x, 14, 32], [
            c(f'{tag}_shoulder', [x - 3, 14, 29], [x + 3, 19, 35], 'lamp_amber'),
            c(f'{tag}_upper_arm', [x - 1.5, 19, 30], [x + 1.5, 32, 34], 'steel'),
            forearm])
        return ped, turret, forearm

    ped_w, turret_w, fore_w = arm('arm_w', -16)
    ped_e, turret_e, fore_e = arm('arm_e', 16)
    pedestals = g('pedestals', [0, 0, 32], ped_w + ped_e)
    part = g('part', [-31, 13, 12], [c('part', [-34, 13, 9], [-28, 17, 15], 'chrome'),
                                     c('part_top', [-33, 17, 10], [-29, 18, 14], 'copper_sheet')])
    light = g('light', [0, 42, 12], [c('light', [-11, 41, 10.5], [11, 41.5, 13.5], 'lamp_green')])
    status = g('status', [14, 42.5, 50], [c('status', [12.5, 41.5, 48.5], [15.5, 44, 51.5], 'lamp_green')])
    m.root(name, [body, pedestals, turret_w, turret_e, part, light, status])
    k = m.kf

    def dip(bone, start):
        frames = [(0.2, 0), (0.35, 18), (0.45, 0), (1.2, 0), (1.35, 18), (1.45, 0)]
        return (bone, [k('rotation', 0, 0, 0, 0)]
                + [k('rotation', round(t + start + o, 3), a, 0, 0) for o in (0, 2) for t, a in frames]
                + [k('rotation', 4.0, 0, 0, 0)])

    def turn(bone, angle):
        frames = [(0, 0), (0.5, angle), (1.0, angle), (1.5, 0), (2.0, 0), (2.5, angle), (3.0, angle), (3.5, 0),
                  (4.0, 0)]
        return (bone, [k('rotation', t, 0, a, 0) for t, a in frames])

    m.animation(f'animation.{name}.idle', 1.0, [(light, m.hide()), (status, m.hide())])
    m.animation(f'animation.{name}.working', 4.0, [
        turn(turret_w, 40), turn(turret_e, -40), dip(fore_w, 0), dip(fore_e, 0),
        # the part rides 62 px east, then vanishes; it starts again at the west end
        (part, [k('position', 0, 0, 0, 0), k('position', 3.6, -62, 0, 0), k('position', 4.0, -62, 0, 0),
                k('scale', 0, 1, 1, 1), k('scale', 3.6, 1, 1, 1), k('scale', 3.62, 0, 0, 0),
                k('scale', 3.98, 0, 0, 0), k('scale', 4.0, 1, 1, 1)]),
        throb(m, status, 4.0, 1.3)])
    return m


# ================================================================ stage 7: chip production

def wafer_saw():
    """5 x 3 x 3. A saw table: on the west half a silicon boule lies along x in a chuck on a carriage, which feeds it
    slowly east into the big circular blade turning about the x axis under its guard; coolant nozzles spray the cut.
    The blade motor sits east of the guard, the wafer cassette rack at the east end. Screen and keys on the front."""
    name = 'wafer_saw'
    m = Model(name, atlas(82))
    c, g = m.cube, m.group
    parts = plinth(m, 5, 3)
    parts += [
        c('base_w', [-38, 4, -4], [0, 20, 36], 'ti'),
        c('base_e', [0, 4, -4], [38, 20, 36], 'ti'),
        c('table_w', [-38.5, 20, -4.5], [0, 22, 36.5], 'steel'),
        c('table_e', [0, 20, -4.5], [38.5, 22, 36.5], 'steel'),
        c('screen', [-32, 11, -4.5], [-18, 17, -4], 'screen'),
        c('panel', [-14, 8, -4.5], [-2, 17, -4], 'panel'),
        c('hazard', [2, 18, -4.3], [36, 19.5, -4], 'hazard'),
        # carriage rails
        c('rail_n', [-36, 22, 10], [6, 23.5, 12], 'chrome'),
        c('rail_s', [-36, 22, 20], [6, 23.5, 22], 'chrome'),
        # blade guard, motor, coolant
        c('slot', [8, 21.9, 2], [12, 22.1, 30], 'black'),
        c('guard_w', [5, 38, 1], [7, 46, 31], 'ti'),
        c('guard_e', [13, 38, 1], [15, 46, 31], 'ti'),
        c('guard_top', [5, 46, 1], [15, 48, 31], 'ti'),
        c('guard_post', [13, 22, 28], [17, 46, 32], 'ti'),
        c('arbor_box', [15, 26, 10], [20, 38, 22], 'steel'),
        pipe(m, 'coolant_feed', [-1, 44, 14.5], [6, 47, 17.5]),
        pipe(m, 'coolant_riser', [-4, 22, 26.5], [-1, 47, 29.5]),
        pipe(m, 'coolant_run', [-4, 44, 17.5], [-1, 47, 26.5]),
        c('nozzle_n', [3, 40, 10], [5, 45, 12], 'pipe_dark'),
        c('nozzle_s', [3, 40, 20], [5, 45, 22], 'pipe_dark'),
        # cassette rack
        c('rack_base', [24, 22, 4], [38, 24, 28], 'steel'),
        c('rack_w', [24, 24, 4], [25, 40, 28], 'ti'),
        c('rack_e', [37, 24, 4], [38, 40, 28], 'ti'),
        c('rack_top', [24, 40, 4], [38, 41, 28], 'ti'),
        port(m, 'energy', 'west', -40, 28, 6),
        port(m, 'fluid', 'south', 40, 20, 6),
        port(m, 'item', 'east', 40, 28, 6),
    ]
    parts += cyl(m, 'motor', 'x', 32, 16, 20, 23.5, 5, 'blue')
    for i in range(6):
        y = 26 + i * 2.4
        parts.append(c(f'cassette_wafer_{i}', [25, y, 6], [37, y + 0.6, 26], 'chrome'))
    body = g('body', [0, 0, 16], parts)
    blade = g('blade', [10, 32, 16], cyl(m, 'blade', 'x', 32, 16, 9.5, 10.5, 12, 'chrome')
              + cyl(m, 'hub', 'x', 32, 16, 8, 12, 4, 'steel') + [
        c('tooth_0', [9.4, 43.5, 15], [10.6, 44.5, 17], 'pipe_dark'),
        c('tooth_1', [9.4, 19.5, 15], [10.6, 20.5, 17], 'pipe_dark')])
    carriage = g('carriage', [-14, 24, 16], [
        c('carriage', [-34, 23.5, 8], [-2, 25, 24], 'steel'),
        c('saddle_w', [-30, 25, 10], [-26, 28, 22], 'pipe_dark'),
        c('saddle_e', [-10, 25, 10], [-6, 28, 22], 'pipe_dark')]
        + cyl(m, 'chuck', 'x', 33, 16, -36, -31, 8, 'steel')
        + cyl(m, 'boule', 'x', 33, 16, -31, 5, 6, 'chrome'))
    spray = g('spray', [4, 38, 16], [c('spray_n', [3.5, 34, 10.5], [4.5, 40, 11.5], 'water'),
                                     c('spray_s', [3.5, 34, 20.5], [4.5, 40, 21.5], 'water')])
    light = g('light', [-24, 22.5, -4.3], [c('light', [-35, 18.5, -4.6], [-33, 20.5, -4], 'lamp_green')])
    m.root(name, [body, blade, carriage, spray, light])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(spray, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', 4.0, [
        spin(m, blade, 'x', 4.0, 16),
        # the boule creeps 3 px east, then the carriage snaps back for the next slice
        (carriage, [k('position', 0, 0, 0, 0), k('position', 3.7, -3, 0, 0), k('position', 4.0, 0, 0, 0)]),
        jitter(m, spray, 4.0, (0, -0.5, 0.3, -0.4, 0.4, 0)), throb(m, light, 4.0, 1.3)])
    return m


def lapping_machine():
    """5 x 3 x 4. A big round lapping platen turns slowly in a splash basin on a cabinet; three wafer carriers with
    heavy pressure heads, hung from a bridge between two columns, turn fast on it. A slurry tank at the back east
    feeds the dispense arm that drips abrasive slurry onto the platen."""
    name = 'lapping_machine'
    m = Model(name, atlas(83))
    c, g = m.cube, m.group
    parts = plinth(m, 5, 4)
    parts += [
        c('cabinet_w', [-30, 4, 0], [0, 18, 48], 'ti'),
        c('cabinet_e', [0, 4, 0], [30, 18, 48], 'ti'),
        c('screen', [-26, 8, -0.5], [-14, 14, 0], 'screen'),
        c('panel', [6, 6, -0.5], [24, 15, 0], 'panel'),
        c('basin_n', [-26, 18, -1], [26, 23, 1], 'steel'),
        c('basin_s', [-26, 18, 47], [26, 23, 49], 'steel'),
        c('basin_w', [-27, 18, -1], [-25, 23, 49], 'steel'),
        c('basin_e', [25, 18, -1], [27, 23, 49], 'steel'),
        c('drain', [-25, 18, 1], [25, 18.5, 47], 'rubber'),
        # bridge and columns
        c('column_w', [-36, 4, 18], [-28, 48, 30], 'ti'),
        c('column_e', [28, 4, 18], [36, 48, 30], 'ti'),
        c('bridge_n', [-36, 40, 9], [0, 45, 15], 'ti'),
        c('bridge_n_e', [0, 40, 9], [36, 45, 15], 'ti'),
        c('bridge_s', [-36, 40, 27], [0, 45, 33], 'ti'),
        c('bridge_s_e', [0, 40, 27], [36, 45, 33], 'ti'),
        c('bridge_cap_w', [-36.5, 45, 8.5], [-28, 47, 33.5], 'steel'),
        c('bridge_cap_e', [28, 45, 8.5], [36.5, 47, 33.5], 'steel'),
        c('hazard', [-28, 41, 8.7], [28, 43, 9], 'hazard'),
        # slurry tank and arm
        c('tank_stand', [26, 4, 44], [38, 8, 56], 'steel'),
        pipe(m, 'slurry_up', [30.5, 36, 46.5], [33.5, 42, 49.5]),
        pipe(m, 'slurry_arm', [12, 39, 46.5], [33.5, 42, 49.5]),
        pipe(m, 'slurry_drop', [12, 30, 46.5], [15, 39, 49.5]),
        c('slurry_tip', [12.5, 28, 41], [14.5, 30, 49], 'pipe_dark'),
        port(m, 'energy', 'west', -40, 44, 6),
        port(m, 'fluid', 'east', 40, 50, 6),
        port(m, 'item', 'south', 56, -20, 6),
    ]
    parts += cyl(m, 'tank', 'y', 32, 50, 8, 36, 5.5, 'alu')
    parts += cyl(m, 'tank_lid', 'y', 32, 50, 36, 38, 4, 'steel')
    parts += cyl(m, 'spindle', 'y', 0, 24, 14, 18, 6, 'steel')
    centres = ((0, 12), (-10.4, 30), (10.4, 30))
    for i, (x, z) in enumerate(centres):
        parts.append(c(f'rod_{i}', [x - 1, 34, z - 1], [x + 1, 40, z + 1], 'chrome'))
    body = g('body', [0, 0, 16], parts)
    platen = g('platen', [0, 20, 24], cyl(m, 'platen', 'y', 0, 24, 18.5, 22, 22, 'chrome') + [
        c('groove_x', [-20, 22, 23.5], [20, 22.1, 24.5], 'pipe_dark'),
        c('groove_z', [-0.5, 22, 4], [0.5, 22.1, 44], 'pipe_dark')])
    carriers = []
    for i, (x, z) in enumerate(centres):
        carriers.append(g(f'carrier_{i}', [x, 22, z],
                          cyl(m, f'carrier_{i}', 'y', x, z, 22, 24, 6.5, 'ti')
                          + cyl(m, f'head_{i}', 'y', x, z, 24, 34, 4, 'steel')
                          + [c(f'mark_{i}', [x - 0.5, 34, z - 4.2], [x + 0.5, 34.1, z - 1], 'lamp_amber')]))
    slurry = g('slurry', [13.5, 28, 41], [c('slurry', [13, 22, 40.5], [14, 28, 41.5], 'fibre_white')])
    light = g('light', [-31.5, 44, 17.7], [c('light', [-33, 42.5, 17.4], [-30, 45.5, 18], 'lamp_green')])
    m.root(name, [body, platen, *carriers, slurry, light])
    m.animation(f'animation.{name}.idle', 1.0, [(slurry, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', 4.0, [
        spin(m, platen, 'y', 4.0, 1), *[spin(m, cb, 'y', 4.0, -3) for cb in carriers],
        jitter(m, slurry, 4.0, (0, -0.6, 0.3, -0.4, 0.2, 0)), throb(m, light, 4.0, 1.3)])
    return m


def oxidation_furnace():
    """7 x 3 x 3. A long horizontal tube furnace: a quartz process tube runs through three heater zones on legs; each
    zone has a front window on the glowing tube. At the west end the gas cabinet feeds oxygen into the tube's end cap;
    at the east end a paddle pushes the quartz boat with its wafers into the tube."""
    name = 'oxidation_furnace'
    m = Model(name, atlas(84))
    c, g = m.cube, m.group
    parts = plinth(m, 7, 3)
    zones = ((-40, -18), (-18, 4), (4, 26))
    for i, (x0, x1) in enumerate(zones):
        parts += [
            c(f'zone_{i}', [x0, 14, 2], [x1, 40, 30], 'ti'),
            c(f'window_frame_{i}', [x0 + 3, 20, 1.5], [x1 - 3, 34, 2], 'steel'),
            c(f'zone_grate_{i}', [x0 + 4, 41, 6], [x1 - 4, 41.2, 26], 'grate'),
        ]
    for i, x in enumerate((-40, -18, 4, 26)):
        parts.append(c(f'flange_{i}', [x - 1, 13, 1], [x + 1, 41, 31], 'steel'))
    for i, x in enumerate((-36, -10, 10, 22)):
        for z in (4, 26):
            parts.append(c(f'leg_{i}_{z}', [x - 1.5, 4, z - 1.5], [x + 1.5, 14, z + 1.5], 'pipe_dark'))
    parts += [
        c('top_w', [-40, 40, 2], [-7, 41, 30], 'steel'),
        c('top_e', [-7, 40, 2], [26, 41, 30], 'steel'),
        pipe(m, 'exhaust', [-2, 41, 18], [2, 48, 22]),
        # gas cabinet at the west end
        c('cabinet', [-56, 4, 20], [-48, 46, 40], 'ti'),
        c('cabinet_front', [-56, 4, 12], [-48, 30, 20], 'ti'),
        c('cylinder_window', [-55.5, 10, 11.5], [-48.5, 28, 12], 'glass'),
        c('screen', [-55, 34, 19.5], [-49, 40, 20], 'screen'),
        pipe(m, 'o2_line', [-49, 26, 14.5], [-46, 29, 20]),
        c('end_cap', [-46, 20, 9], [-43, 34, 23], 'steel'),
        # boat loader at the east end
        c('loader', [44, 4, 8], [56, 22, 24], 'ti'),
        c('loader_rail', [32, 22, 13], [56, 23, 19], 'chrome'),
        c('door', [26, 18, 8], [29, 36, 24], 'steel'),
        port(m, 'gas', 'west', -56, 30, 6),
        port(m, 'energy', 'south', 30, -26, 5),
        port(m, 'item', 'east', 56, 16, 8),
    ]
    parts += cyl(m, 'tube_w', 'x', 27, 16, -43, -40, 6, 'glass')
    parts += cyl(m, 'tube_e', 'x', 27, 16, 26, 32, 6, 'glass')
    body = g('body', [0, 0, 16], parts)
    glows = []
    for i, (x0, x1) in enumerate(zones):
        glows.append(g(f'heat_{i}', [(x0 + x1) / 2, 27, 1.6],
                       [c(f'heat_{i}', [x0 + 4, 21, 1.4], [x1 - 4, 33, 1.6], 'glow'),
                        c(f'band_{i}', [x0 + 4, 26, 1.3], [x1 - 4, 28, 1.4], 'heat')]))
    boat = g('boat', [38, 24, 16], [
        c('paddle', [36, 24, 14], [52, 26, 18], 'glass'),
        c('pusher', [50, 22, 12], [53, 30, 20], 'steel')]
        + [c(f'boat_wafer_{i}', [37 + i * 2.5, 26, 12], [37.6 + i * 2.5, 33, 20], 'chrome') for i in range(5)])
    light = g('light', [-52, 44.5, 19.7], [c('light', [-53.5, 42.5, 19.4], [-50.5, 45.5, 20], 'lamp_amber')])
    m.root(name, [body, *glows, boat, light])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [*[(gl, m.hide()) for gl in glows], (light, m.hide())])
    m.animation(f'animation.{name}.working', 6.0, [
        throb(m, glows[0], 6.0, 1.06, peak=1.0), throb(m, glows[1], 6.0, 1.06, peak=3.0),
        throb(m, glows[2], 6.0, 1.06, peak=5.0),
        # the boat goes 8 px west into the tube, waits and comes out again
        (boat, [k('position', 0, 0, 0, 0), k('position', 1.0, 8, 0, 0), k('position', 5.0, 8, 0, 0),
                k('position', 6.0, 0, 0, 0)]),
        throb(m, light, 6.0, 1.3)])
    return m


def spin_coater():
    """3 x 4 x 3. A coater station: on the lower cabinet sits the bowl, in which the chuck spins a wafer; the
    dispense arm swings in from the east and drops photoresist on it. An open-front enclosure with a glass sash holds
    three resist bottles on the west; the exhaust duct leaves through the roof."""
    name = 'spin_coater'
    m = Model(name, atlas(85))
    c, g = m.cube, m.group
    parts = plinth(m, 3, 3)
    parts += [
        c('cabinet', [-22, 4, -4], [22, 26, 36], 'ti'),
        c('screen', [-18, 14, -4.5], [-6, 21, -4], 'screen'),
        c('panel', [2, 9, -4.5], [16, 21, -4], 'panel'),
        c('drawer_line', [-18, 8, -4.3], [-6, 9, -4], 'pipe_dark'),
        c('deck', [-22.5, 26, -4.5], [22.5, 27, 36.5], 'steel'),
        c('wall_back', [-22, 27, 30], [22, 56, 36], 'ti'),
        c('wall_w', [-22, 27, -4], [-20, 56, 30], 'ti'),
        c('wall_e', [20, 27, -4], [22, 56, 30], 'ti'),
        c('roof', [-22, 56, -4], [22, 58, 36], 'ti'),
        c('sash', [-20, 46, -4], [20, 56, -3], 'glass'),
        c('sash_frame', [-20, 45, -4.5], [20, 46, -3], 'steel'),
        c('duct', [-6, 58, 20], [6, 64, 32], 'steel'),
        c('duct_ring', [-7, 61, 19], [7, 62, 33], 'pipe_dark'),
        # bowl
        c('rim_n', [-14, 30, -1], [6, 33, 1], 'steel'),
        c('rim_s', [-14, 30, 19], [6, 33, 21], 'steel'),
        c('rim_w', [-14, 30, 1], [-12, 33, 19], 'steel'),
        c('rim_e', [4, 30, 1], [6, 33, 19], 'steel'),
        c('bowl_floor', [-12, 29.9, 1], [4, 30, 19], 'black'),
        # dispense arm post
        c('post', [11, 27, 9], [13, 39, 11], 'chrome'),
        c('post_base', [9.5, 27, 7.5], [14.5, 29, 12.5], 'steel'),
        port(m, 'fluid', 'west', -22, 16, 8),
        port(m, 'energy', 'east', 22, 16, 8),
    ]
    parts += cyl(m, 'bowl', 'y', -4, 10, 27, 30, 10, 'steel')
    for i, z in enumerate((6, 14, 22)):
        parts += cyl(m, f'bottle_{i}', 'y', -16, z, 27, 36, 2.5, 'glass')
        parts += cyl(m, f'resist_{i}', 'y', -16, z, 27.2, 33, 2, 'molten')
        parts += cyl(m, f'cap_{i}', 'y', -16, z, 36, 37.5, 1.5, 'black')
        parts.append(pipe(m, f'bottle_line_{i}', [-17, 37.5, z - 0.5], [-15, 40, z + 0.5]))
    parts.append(pipe(m, 'resist_header', [-17, 40, 5], [-15, 41.5, 29]))
    parts.append(pipe(m, 'resist_run', [-15, 40, 27], [11, 41.5, 29]))
    body = g('body', [0, 0, 16], parts)
    chuck = g('chuck', [-4, 29, 10], cyl(m, 'chuck', 'y', -4, 10, 27, 30, 1.5, 'chrome')
              + cyl(m, 'wafer', 'y', -4, 10, 30, 30.6, 7, 'chrome')
              + [c('flat', [-6, 30.6, 3], [-2, 30.7, 4], 'pipe_dark')])
    drop = g('drop', [-4, 33, 10], [c('drop', [-4.5, 31, 9.5], [-3.5, 35, 10.5], 'molten')])
    arm = g('arm', [12, 39, 10], [
        c('arm', [-5, 38, 9], [13, 40, 11], 'steel'),
        c('nozzle', [-5, 35, 9], [-3, 38, 11], 'pipe_dark'),
        c('arm_hub', [10.5, 37.5, 8.5], [13.5, 40.5, 11.5], 'lamp_amber')])
    light = g('light', [0, 45, -4.6], [c('light', [-1.5, 43.5, -4.8], [1.5, 44.8, -4.5], 'lamp_green')])
    m.root(name, [body, chuck, drop, arm, light])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(drop, m.hide()), (light, m.hide())])
    m.animation(f'animation.{name}.working', 2.0, [
        spin(m, chuck, 'y', 2.0, 8),
        (arm, [k('rotation', 0, 0, 60, 0), k('rotation', 0.4, 0, 0, 0), k('rotation', 1.4, 0, 0, 0),
               k('rotation', 1.8, 0, 60, 0), k('rotation', 2.0, 0, 60, 0)]),
        (drop, [k('scale', 0, 0, 0, 0), k('scale', 0.48, 0, 0, 0), k('scale', 0.5, 1, 1, 1), k('scale', 1.28, 1, 1, 1),
                k('scale', 1.3, 0, 0, 0), k('scale', 2.0, 0, 0, 0)]),
        throb(m, light, 2.0, 1.3)])
    return m


MACHINES = {f.__name__: f for f in (assembler, wafer_saw, lapping_machine, oxidation_furnace, spin_coater)}

if __name__ == '__main__':
    out = sys.argv[1]
    for n in sys.argv[2:] or MACHINES:
        model = MACHINES[n]()
        os.makedirs(os.path.join(out, n), exist_ok=True)
        print(n, model.save(os.path.join(out, n, f'{n}.bbmodel'), os.path.join(out, n, f'{n}.png')), 'cubes')
