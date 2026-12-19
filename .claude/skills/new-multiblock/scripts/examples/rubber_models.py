"""First drafts of the GeckoLib models of the rubber machines of stages 4 to 6 (DESIGN.md: Rubber), as Blockbench
projects. Like all machines from stage 4 on they are drafts: in the game the structure blocks stay visible (way A).
The Coagulation Vat of stage 2 is in stage2_3_models.py, because its formed model is used in the game.

Coordinates as in stage4_5_models.py: the centred GeckoLib grid, the controller at x -8..8, y 0..16, z -8..8, front
north.
"""
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bbmodel import Model  # noqa: E402
from stage2_3_models import pulse, spin  # noqa: E402
from stage4_5_models import IRON, R, STEEL_BAND, atlas, jbox, octagon, port_panel  # noqa: E402


def rubber_mixing_mill():
    """3 x 2 x 2. A two-roll mill: two rubber-black rolls in riveted cheek frames, turning towards each other, with
    the band of compound on the front roll; the steam engine's cylinder at the east end drives them through gears."""
    name = 'rubber_mixing_mill'
    m = Model(name, atlas(61))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 8], [
        c('base', [-24, 0, -8], [24, 4, 24], 'stone'),
        c('cheek_w', [-22, 4, -4], [-16, 28, 20], R),
        c('cheek_e', [12, 4, -4], [18, 28, 20], R),
        c('cap_w', [-23, 28, -5], [-15, 31, 21], IRON),
        c('cap_e', [11, 28, -5], [19, 31, 21], IRON),
        c('tray', [-16, 4, -6], [12, 8, 18], 'dark_iron'),
        c('cylinder', [18, 6, 0], [24, 20, 14], 'dark_iron'),
        port_panel(m, 'steam_port', 'steam', 'east', 24, 7, 13, body='dark_iron'),
    ])
    front = g('front_roll', [-2, 18, 2], [*octagon(m, 'front_roll', [-16, 12, -4], [12, 24, 8], 'rubber', 'x'),
                                          c('band', [-14, 11.5, -4.5], [10, 24.5, 0], 'coke')])
    back = g('back_roll', [-2, 18, 14], [*octagon(m, 'back_roll', [-16, 12, 8], [12, 24, 20], 'rubber', 'x')])
    m.root(name, [body, front, back])
    m.animation(f'animation.{name}.idle', 1.0, [])
    m.animation(f'animation.{name}.working', 1.0, [spin(m, front, 'x', 1.0), spin(m, back, 'x', 1.0, turns=-1.0)])
    return m


def vulcanizer():
    """3 x 3 x 3. A horizontal steam autoclave: a riveted cylinder on saddles, its round door with clamp lugs at the
    front, a pressure gauge and a safety valve on top, the steam inlet on the east."""
    name = 'vulcanizer'
    m = Model(name, atlas(62))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], [
        c('base', [-24, 0, -8], [24, 4, 40], 'stone'),
        c('saddle_n', [-18, 4, 2], [18, 12, 8], 'dark_iron'),
        c('saddle_s', [-18, 4, 26], [18, 12, 32], 'dark_iron'),
        *octagon(m, 'shell', [-18, 6, -4], [18, 42, 38], R, 'z'),
        *octagon(m, 'band_a', [-18.5, 5.5, 10], [18.5, 42.5, 12], IRON, 'z'),
        *octagon(m, 'band_b', [-18.5, 5.5, 24], [18.5, 42.5, 26], IRON, 'z'),
        *octagon(m, 'door', [-16, 8, -7], [16, 40, -4], 'dark_iron', 'z'),
        c('door_hub', [-3, 21, -9], [3, 27, -7], 'iron'),
        c('gauge', [-4, 42, 4], [4, 47, 6], 'glass'),
        c('valve_body', [-1.5, 42, 28], [1.5, 46, 31], 'dark_iron'),
        c('steam_pipe', [18, 30, 16], [24, 33, 19], 'pipe'),
        port_panel(m, 'steam_port', 'steam', 'east', 24, 16, 12, body='dark_iron'),
    ])
    puff = g('puff', [0, 48, 29.5], [c('puff', [-2, 46, 27.5], [2, 50, 31.5], 'steam')])
    m.root(name, [body, puff])
    k = m.kf
    m.animation(f'animation.{name}.idle', 1.0, [(puff, m.hide())])
    m.animation(f'animation.{name}.working', 4.0, [
        (puff, [k('scale', 0, 0, 0, 0), k('scale', 3.2, 0, 0, 0), k('scale', 3.3, 1, 1, 1), k('scale', 3.8, 1.8, 2.2, 1.8),
                k('scale', 3.9, 0, 0, 0), k('scale', 4.0, 0, 0, 0)]),
    ])
    return m


def cable_coater():
    """5 x 2 x 2. A wire coating line: a pay-off reel of bare copper wire at the east, the extruder with its hopper and
    blue crosshead in the middle, a water trough to cool the coating and the take-up reel of black cable at the
    west."""
    name = 'cable_coater'
    m = Model(name, atlas(63))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 8], [
        c('foundation', [-40, 0, -8], [40, 4, 24], 'concrete'),
        c('extruder', [-6, 4, 0], [14, 18, 16], 'steel'),
        c('barrel', [14, 10, 5], [26, 16, 11], 'steel'),
        c('hopper', [16, 16, 3], [24, 26, 13], 'steel'),
        c('crosshead', [-12, 6, 2], [-6, 20, 14], 'blue_paint'),
        c('trough', [-30, 4, 4], [-12, 10, 12], 'steel'),
        c('water', [-29, 9, 5], [-13, 9.5, 11], 'glass'),
        c('wire_in', [26, 12.5, 7.5], [36, 13.5, 8.5], 'copper_sheet'),
        c('wire_out', [-36, 12.3, 7.3], [-12, 13.7, 8.7], 'rubber'),
        c('stand_e', [33, 4, 6], [35, 14, 10], 'dark_steel'),
        c('stand_w', [-37, 4, 6], [-35, 14, 10], 'dark_steel'),
        *jbox(m, 'energy', 'south', 24, 0, 10, conduit=0),
    ])
    payoff = g('payoff', [34, 13, 8], [*octagon(m, 'payoff', [32, 7, 2], [36, 19, 14], 'copper_sheet', 'x')])
    takeup = g('takeup', [-36, 13, 8], [*octagon(m, 'takeup', [-38, 7, 2], [-34, 19, 14], 'rubber', 'x')])
    m.root(name, [body, payoff, takeup])
    m.animation(f'animation.{name}.idle', 1.0, [])
    m.animation(f'animation.{name}.working', 2.0, [spin(m, payoff, 'x', 2.0), spin(m, takeup, 'x', 2.0)])
    return m


def polymerization_reactor():
    """3 x 4 x 3. A stirred-tank reactor in aluminium: the tall vessel with a cooling jacket and a sight glass, the
    stirrer motor on top turning the shaft, the ethene inlet on the west and the energy port on the east."""
    name = 'polymerization_reactor'
    m = Model(name, atlas(64))
    c, g = m.cube, m.group
    body = g('body', [0, 0, 16], [
        c('foundation', [-24, 0, -8], [24, 4, 40], 'concrete'),
        *octagon(m, 'vessel', [-18, 4, -2], [18, 54, 34], 'aluminium', 'y'),
        *octagon(m, 'jacket', [-18.5, 10, -2.5], [18.5, 30, 34.5], STEEL_BAND, 'y'),
        c('sight_glass', [-4, 34, -3.5], [4, 46, -2], 'glass'),
        c('lid', [-14, 54, 2], [14, 57, 30], 'steel'),
        c('motor', [-6, 57, 10], [6, 68, 22], 'blue_paint'),
        port_panel(m, 'gas_port', 'gas', 'west', -24, 16, 12),
        c('gas_pipe', [-24, 10, 14], [-18, 14, 18], 'pipe'),
        *jbox(m, 'energy', 'east', 24, 16, 12, conduit=0),
    ])
    crumb = g('crumb', [0, 36, -3], [c('crumb', [-3.5, 35, -3.7], [3.5, 38, -3.5], 'sinter')])
    fan = g('fan', [0, 62, 16], [c('fan', [-7, 68, 15], [7, 69, 17], 'dark_steel')])
    m.root(name, [body, crumb, fan])
    m.animation(f'animation.{name}.idle', 1.0, [(crumb, m.hide())])
    m.animation(f'animation.{name}.working', 1.0, [spin(m, fan, 'y', 1.0), pulse(m, crumb, 1.0, 1.2)])
    return m


MACHINES = {f.__name__: f for f in (rubber_mixing_mill, vulcanizer, cable_coater, polymerization_reactor)}
