"""The machines of the technical components (DESIGN.md: Technical components, Chip production), generated into the
playground instance like stage4_7_machines.py: the Assembler (stage 5) and the nine machines of the chip production
(stage 7). Their GeckoLib models are in chip_models.py, their controller models in controller_models.py.

    python -I chip_machines.py <instance> <fab-mods repository> [<machine>...]

The chain runs in batches of four wafers. From the Lithography Stepper on, a wafer carries its type (Logic, Memory,
Processor, Quantum) as the data component fabcore:wafer_type, so every step after it has one recipe per type, which
matches the type and keeps it. The Photomask is not used up (chance 0, like the Foundry's moulds).
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
import chip_models  # noqa: E402
import components  # noqa: E402
import stage2_3_machines  # noqa: E402
from mbd2gen import Generator  # noqa: E402
from stage4_7_machines import FTB, f, fe, g, i, machine, r  # noqa: E402

F = 'fabcore:'
TYPES = ('logic', 'memory', 'processor', 'quantum')
CHIPS = {'logic': 'logic_gates', 'memory': 'memory_chip', 'processor': 'processing_unit', 'quantum': 'quantum_chip'}


def w(item, n, wafer_type):
    """n of a wafer (or die) of one type."""
    return ('item', F + item, n, None, {'fabcore:wafer_type': wafer_type})


def ingredient_id(v):
    """A crafting ingredient of components.py as the ID or #tag mbd2gen takes."""
    return '#' + v['tag'] if 'tag' in v else v['item']


def counted(recipe):
    """The ingredients of a crafting recipe of components.py with their counts, in the order they first appear."""
    counts = {}
    if recipe['type'] == 'minecraft:crafting_shaped':
        for row in recipe['pattern']:
            for ch in row:
                if ch != ' ':
                    key = ingredient_id(recipe['key'][ch])
                    counts[key] = counts.get(key, 0) + 1
    else:
        for v in recipe['ingredients']:
            key = ingredient_id(v)
            counts[key] = counts.get(key, 0) + 1
    return counts


# components the Assembler makes at twice the yield of their hand recipe (DESIGN.md: Component recipes)
ASSEMBLED = ['conductor', 'resistor', 'capacitor', 'vacuum_tube', 'analog_circuit', 'copper_coil',
             'magnetic_steel_rod', 'motor', 'pump', 'conveyor_module',
             'transistor', 'electronic_circuit', 'sensor', 'turbine_blade', 'large_motor', 'large_pump',
             'advanced_motor', 'advanced_pump', 'robot_arm', 'medium_heat_exchanger',
             'lightweight_frame', 'rotor_blade', 'uv_emitter', 'large_heat_exchanger', 'large_advanced_motor',
             'large_advanced_pump', 'lead_frame']
# made at the hand yield, so that they cost about as much as in GregTech: New Horizons (DESIGN.md: Component recipes)
HAND_YIELD = {'analog_circuit', 'electronic_circuit', 'uv_emitter', 'pump', 'conveyor_module'}
# the circuits only the Assembler makes, at the yield of the table
ASSEMBLER_ONLY = {
    'digital_circuit': {F + 'epoxy_board': 1, F + 'logic_gates': 2, F + 'memory_chip': 1, F + 'transistor': 2,
                        F + 'capacitor': 2, F + 'electronic_circuit': 1},
    'advanced_digital_circuit': {F + 'epoxy_board': 1, F + 'digital_circuit': 2, F + 'processing_unit': 1,
                                 F + 'memory_chip': 4},
    'quantum_circuit': {F + 'epoxy_board': 1, F + 'quantum_chip': 2, F + 'processing_unit': 1, F + 'uv_emitter': 1,
                        F + 'advanced_digital_circuit': 2},
}
# stage of each assembled item, for the power it takes
STAGE7 = {'lightweight_frame', 'rotor_blade', 'uv_emitter', 'large_heat_exchanger', 'large_advanced_motor',
          'large_advanced_pump', 'lead_frame', *ASSEMBLER_ONLY}
STAGE6 = {'transistor', 'electronic_circuit', 'sensor', 'turbine_blade', 'large_motor', 'large_pump',
          'advanced_motor', 'advanced_pump', 'robot_arm', 'medium_heat_exchanger'}


def assembler_recipes():
    out = []
    for name in ASSEMBLED:
        recipe = components.RECIPES[name]
        ins = [i(k, n) for k, n in counted(recipe).items()]
        tier = 7 if name in STAGE7 else 6 if name in STAGE6 else 5
        out.append(r(name, {5: 100, 6: 160, 7: 240}[tier], ins + [fe({5: 64, 6: 1024, 7: 8192}[tier], tier > 5)],
                     [i(recipe['result']['id'], recipe['result']['count'] * (1 if name in HAND_YIELD else 2))]))
    for name, ins in ASSEMBLER_ONLY.items():
        out.append(r(name, 400, [i(k, n) for k, n in ins.items()] + [fe(16384, True)], [i(F + name)]))
    return out


def typed(step, make):
    """One recipe per wafer type: make(type) gives (inputs, outputs)."""
    return [r(f'{step}_{t}', *make(t)) for t in TYPES]


MACHINES = [
    # ------------------------------------------------------------ stage 5
    machine('assembler', 'Assembler', 5, (5, 3, 4), assembler_recipes()),
    # ------------------------------------------------------------ stage 7: chip production
    machine('wafer_saw', 'Wafer Saw', 7, (5, 3, 3), [
        r('silicon_boule', 200, [i(F + 'silicon_boule'), f('minecraft:water', 250), fe(8192)],
          [i(F + 'silicon_wafer', 8)]),
        *[r(f'dicing_{t}', 160, [w('metallized_wafer', 1, t), f('minecraft:water', 100), fe(8192)],
            [w('die', 8, t)]) for t in TYPES],
    ]),
    machine('lapping_machine', 'Lapping Machine', 7, (5, 3, 4), [
        r('silicon_wafer', 240, [i(F + 'silicon_wafer', 4), i(F + 'alumina'), f('minecraft:water', 200), fe(6144)],
          [i(F + 'polished_wafer', 4)]),
    ]),
    machine('oxidation_furnace', 'Oxidation Furnace', 7, (7, 3, 3), [
        r('polished_wafer', 300, [i(F + 'polished_wafer', 4), g('mekanism:oxygen', 100), fe(16384)],
          [i(F + 'oxidized_wafer', 4)]),
    ], light=12),
    machine('spin_coater', 'Spin Coater', 7, (3, 4, 3), [
        r('oxidized_wafer', 160, [i(F + 'oxidized_wafer', 4), f(F + 'photoresist', 50), fe(4096)],
          [i(F + 'coated_wafer', 4)]),
    ]),
    machine('lithography_stepper', 'Lithography Stepper', 7, (5, 5, 5), [
        r(f'coated_wafer_{t}', 400, [i(F + 'coated_wafer', 4), ('item', f'{F}{t}_photomask', 1, 0.0), fe(32768)],
          [w('exposed_wafer', 4, t)]) for t in TYPES
    ], light=6),
    machine('wet_bench', 'Wet Bench', 7, (7, 3, 3), [
        r(f'exposed_wafer_{t}', 200, [w('exposed_wafer', 4, t), g('mekanism:hydrofluoric_acid', 50), fe(4096)],
          [w('etched_wafer', 4, t)]) for t in TYPES
    ]),
    machine('ion_implanter', 'Ion Implanter', 7, (7, 4, 4), [
        r(f'etched_wafer_{t}', 400 if t != 'quantum' else 600,
          [w('etched_wafer', 4, t), i(F + 'phosphorus'), i(F + 'boron')]
          + ([i('#c:nuggets/platinum', 2)] if t == 'quantum' else []) + [fe(32768 if t != 'quantum' else 65536)],
          [w('doped_wafer', 4, t)]) for t in TYPES
    ], light=8),
    machine('sputter_chamber', 'Sputter Chamber', 7, (5, 4, 5), [
        r(f'doped_wafer_{t}', 300, [w('doped_wafer', 4, t), i('#c:nuggets/aluminum'), g(F + 'argon', 10), fe(24576)],
          [w('metallized_wafer', 4, t)]) for t in TYPES
    ], light=8),
    machine('packaging_line', 'Packaging Line', 7, (7, 3, 3), [
        r(f'die_{t}', 120, [w('die', 1, t), i(F + 'lead_frame'), f(F + 'epoxy_resin', 50), fe(4096)],
          [i(F + CHIPS[t])]) for t in TYPES
    ]),
]


def main(instance, repo, only):
    gen = Generator(instance)
    assert sorted(chip_models.MACHINES) == sorted(m['name'] for m in MACHINES), \
        set(chip_models.MACHINES) ^ {m['name'] for m in MACHINES}
    stage2_3_machines.build(gen, instance, repo, [m for m in MACHINES if not only or m['name'] in only],
                            chip_models.MACHINES)


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2], sys.argv[3:])
