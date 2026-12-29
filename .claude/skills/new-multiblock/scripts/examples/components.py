"""Resources of the technical components of Fab Core (DESIGN.md: Technical components): placeholder textures (16 x 16,
drawn in code by component_icons.py, shaded with a light from the top left), item models, the crafting and metalworking recipes and the English
names. The Java registrations are in ModContent (the wafers in component/WaferItem).

    python -I components.py <fab-core>/src/main/resources
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
from component_icons import draw_all  # noqa: E402
from stage2_3_textures import save  # noqa: E402
from stage4_7_materials import write  # noqa: E402

# id: English name, in the order of ModContent (stage by stage)
ITEMS = {
    # stage 3
    'iron_bolts': 'Iron Bolts', 'spring': 'Spring',
    # stage 4
    'gearbox': 'Gearbox', 'gasket': 'Gasket', 'pressure_valve': 'Pressure Valve', 'pressure_gauge': 'Pressure Gauge',
    'small_piston': 'Small Piston', 'small_heat_exchanger': 'Small Heat Exchanger',
    'redstone_control_module': 'Redstone Control Module',
    # from the Orbital Anchor's capsules (no recipe)
    'power_regulator': 'Power Regulator', 'heat_regulator': 'Heat Regulator', 'process_computer': 'Process Computer',
    # stage 5
    'conductor': 'Conductor', 'resistor': 'Resistor', 'capacitor': 'Capacitor', 'vacuum_tube': 'Vacuum Tube',
    'phenolic_board': 'Phenolic Board', 'analog_circuit': 'Analog Circuit', 'copper_coil': 'Copper Coil',
    'magnetic_steel_rod': 'Magnetic Steel Rod', 'motor': 'Motor', 'pump': 'Pump', 'conveyor_module': 'Conveyor Module',
    'boric_acid': 'Boric Acid',
    # stage 6
    'phosphorus': 'Phosphorus', 'boron': 'Boron', 'n_doped_plate': 'N-Doped Plate', 'p_doped_plate': 'P-Doped Plate',
    'transistor': 'Transistor', 'ceramic_board': 'Ceramic Board', 'electronic_circuit': 'Electronic Circuit',
    'sensor': 'Sensor', 'turbine_blade': 'Turbine Blade', 'large_motor': 'Large Motor', 'large_pump': 'Large Pump',
    'advanced_motor': 'Advanced Motor', 'advanced_pump': 'Advanced Pump', 'robot_arm': 'Robot Arm',
    'medium_heat_exchanger': 'Medium Heat Exchanger',
    # stage 7
    'lightweight_frame': 'Lightweight Frame', 'rotor_blade': 'Rotor Blade', 'uv_emitter': 'UV Emitter',
    'large_heat_exchanger': 'Large Heat Exchanger', 'large_advanced_motor': 'Large Advanced Motor',
    'large_advanced_pump': 'Large Advanced Pump', 'epoxy_board': 'Epoxy Board', 'lead_frame': 'Lead Frame',
    'logic_photomask': 'Logic Photomask', 'memory_photomask': 'Memory Photomask',
    'processor_photomask': 'Processor Photomask', 'quantum_photomask': 'Quantum Photomask',
    'silicon_wafer': 'Silicon Wafer', 'polished_wafer': 'Polished Wafer', 'oxidized_wafer': 'Oxidized Wafer',
    'coated_wafer': 'Coated Wafer', 'exposed_wafer': 'Exposed Wafer', 'etched_wafer': 'Etched Wafer',
    'doped_wafer': 'Doped Wafer', 'metallized_wafer': 'Metallized Wafer', 'die': 'Die',
    'logic_gates': 'Logic Gates', 'memory_chip': 'Memory Chip', 'processing_unit': 'Processing Unit',
    'quantum_chip': 'Quantum Chip', 'digital_circuit': 'Digital Circuit',
    'advanced_digital_circuit': 'Advanced Digital Circuit', 'quantum_circuit': 'Quantum Circuit',
}
WAFER_TYPES = {'logic': 'Logic', 'memory': 'Memory', 'processor': 'Processor', 'quantum': 'Quantum'}

# ---------------------------------------------------------------- textures

def textures(res):
    """Draws every icon with the shaded shapes of component_icons."""
    item = os.path.join(res, 'assets', 'fabcore', 'textures', 'item')
    icons = draw_all()
    missing = set(ITEMS) - set(icons)
    assert not missing, missing
    for n in ITEMS:
        save(icons[n], os.path.join(item, f'{n}.png'))


# ---------------------------------------------------------------- recipes

def ing(v):
    return {'tag': v[1:]} if v.startswith('#') else {'item': v}


def shaped(pattern, key, result, count=1):
    return {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': pattern,
            'key': {k: ing(v) for k, v in key.items()}, 'result': {'id': f'fabcore:{result}', 'count': count}}


def shapeless(ingredients, result, count=1):
    return {'type': 'minecraft:crafting_shapeless', 'category': 'misc',
            'ingredients': [ing(v) for v in ingredients], 'result': {'id': f'fabcore:{result}', 'count': count}}


def metalworking(ingredient, count, tool, result, result_count):
    return {'neoforge:conditions': [{'type': 'neoforge:not', 'value': {'type': 'neoforge:tag_empty', 'tag': ingredient[1:]}}],
            'type': 'fabcore:metalworking', 'ingredient': ing(ingredient), 'count': count, 'tool': {'tag': tool},
            'result': {'id': f'fabcore:{result}', 'count': result_count}}


F = 'fabcore:'
RECIPES = {
    # stage 3, on the Metalworking Bench
    'metalworking/iron_bolts': metalworking('#c:rods/iron', 1, 'fabcore:tools/file', 'iron_bolts', 4),
    'metalworking/spring': metalworking('#c:wires/iron', 2, 'fabcore:tools/draw_plate', 'spring', 1),
    # stage 4
    'gearbox': shaped(['BGB', 'R R'], {'B': F + 'iron_bolts', 'G': '#c:gears/steel', 'R': '#c:rods/steel'}, 'gearbox'),
    'gasket': shapeless([F + 'vulcanized_rubber'], 'gasket', 4),
    'pressure_valve': shaped([' R ', 'PGP'], {'R': '#c:rods/steel', 'P': '#c:plates/bronze', 'G': F + 'gasket'},
                             'pressure_valve', 2),
    'pressure_gauge': shaped([' G ', 'PSP'], {'G': '#c:glass_panes', 'S': F + 'spring', 'P': '#c:plates/copper'},
                             'pressure_gauge'),
    'small_piston': shaped(['BPB', 'SRG'], {'B': F + 'iron_bolts', 'P': '#c:plates/steel', 'S': F + 'spring',
                                            'R': '#c:rods/steel', 'G': F + 'gasket'}, 'small_piston', 2),
    'small_heat_exchanger': shaped(['CVC', 'GCG', 'CCC'], {'C': '#c:plates/copper', 'V': F + 'pressure_valve',
                                                           'G': F + 'gasket'}, 'small_heat_exchanger'),
    'redstone_control_module': shaped([' K ', 'rGr', 'PPP'], {'K': 'minecraft:comparator', 'r': '#c:dusts/redstone',
                                                              'G': F + 'pressure_gauge', 'P': '#c:plates/iron'},
                                      'redstone_control_module'),
    # stage 5
    'conductor': shapeless(['#c:wires/copper'] * 4 + ['#c:nuggets/tin'], 'conductor', 2),
    'resistor': shapeless([F + 'carbon_black', F + 'fire_clay', F + 'conductor', F + 'conductor'], 'resistor'),
    'capacitor': shapeless(['#c:plates/aluminum', 'minecraft:paper'] + [F + 'conductor'] * 3, 'capacitor'),
    'vacuum_tube': shaped(['CGC', 'SRS', 'CCC'], {'G': '#c:glass_panes', 'C': F + 'conductor', 'S': '#c:rods/steel',
                                                  'R': '#c:dusts/redstone'}, 'vacuum_tube'),
    'analog_circuit': shaped(['RVR', 'CBC', 'RVR'], {'R': F + 'resistor', 'V': F + 'vacuum_tube', 'C': F + 'capacitor',
                                                     'B': F + 'phenolic_board'}, 'analog_circuit'),
    'copper_coil': shaped(['WWW', 'WRW', 'WWW'], {'W': '#c:wires/copper', 'R': '#c:rods/iron'}, 'copper_coil'),
    'magnetic_steel_rod': shapeless(['#c:rods/steel'] + ['#c:dusts/redstone'] * 4, 'magnetic_steel_rod'),
    'motor': shaped(['PWP', 'CMC', 'PGP'], {'P': '#c:plates/steel', 'W': F + 'insulated_copper_wire',
                                            'C': F + 'copper_coil', 'M': F + 'magnetic_steel_rod', 'G': F + 'gearbox'},
                    'motor'),
    'pump': shaped(['PVP', 'GbG', 'PMP'], {'P': '#c:plates/aluminum', 'V': F + 'pressure_valve', 'G': F + 'gasket',
                                          'b': '#c:blades/aluminum', 'M': F + 'motor'}, 'pump'),
    'conveyor_module': shaped(['VVV', 'MWM', 'VVV'], {'V': F + 'vulcanized_rubber', 'M': F + 'motor',
                                                      'W': F + 'insulated_copper_wire'}, 'conveyor_module'),
    # stage 6
    'transistor': shaped(['CCC', 'NPN'], {'C': F + 'conductor', 'N': F + 'n_doped_plate', 'P': F + 'p_doped_plate'},
                         'transistor', 2),
    'electronic_circuit': shaped(['TAT', 'CBC', 'TAT'], {'T': F + 'transistor', 'A': F + 'analog_circuit',
                                                         'C': F + 'capacitor', 'B': F + 'ceramic_board'},
                                 'electronic_circuit'),
    'sensor': shaped(['tqt', 'TAW', 't t'], {'q': '#c:gems/quartz', 't': '#c:plates/titanium', 'T': F + 'transistor',
                                             'A': F + 'analog_circuit', 'W': F + 'insulated_copper_wire'}, 'sensor'),
    'turbine_blade': shaped([' b ', 'bRb', ' b '], {'b': '#c:blades/titanium', 'R': '#c:rods/titanium'},
                            'turbine_blade'),
    'large_motor': shaped(['PMP', 'WGW', 'PMP'], {'P': '#c:plates/titanium', 'M': F + 'motor',
                                                  'W': F + 'insulated_copper_wire', 'G': F + 'gearbox'}, 'large_motor'),
    'large_pump': shaped(['PVP', 'BLB', 'PVP'], {'P': '#c:plates/titanium', 'V': F + 'pressure_valve',
                                                 'B': F + 'turbine_blade', 'L': F + 'large_motor'}, 'large_pump'),
    'advanced_motor': shaped(['PEP', 'CMC', 'P P'], {'P': '#c:plates/titanium', 'E': F + 'electronic_circuit',
                                                     'C': F + 'copper_coil', 'M': F + 'motor'}, 'advanced_motor'),
    'advanced_pump': shaped(['PEP', 'GXG', 'PSP'], {'P': '#c:plates/titanium', 'E': F + 'electronic_circuit',
                                                    'G': F + 'gasket', 'X': F + 'pump', 'S': F + 'sensor'},
                            'advanced_pump'),
    'robot_arm': shaped(['GSG', 'MEM', 'PKP'], {'G': '#c:gears/titanium', 'S': F + 'sensor', 'M': F + 'motor',
                                                'E': F + 'electronic_circuit', 'P': F + 'small_piston',
                                                'K': F + 'conveyor_module'}, 'robot_arm'),
    'medium_heat_exchanger': shaped(['PHP', 'PBP', 'PHP'], {'P': '#c:plates/titanium', 'H': F + 'small_heat_exchanger',
                                                            'B': F + 'turbine_blade'}, 'medium_heat_exchanger'),
    # stage 7
    'lightweight_frame': shaped(['CRC', 'R R', 'CRC'], {'C': F + 'carbon_composite', 'R': '#c:rods/titanium'},
                                'lightweight_frame', 2),
    'rotor_blade': shaped([' C ', 'CRC'], {'C': F + 'carbon_composite', 'R': '#c:rods/titanium'}, 'rotor_blade'),
    'uv_emitter': shaped([' G ', 'dEd', 'C C'], {'G': '#c:glass_panes', 'd': '#c:dusts/glowstone',
                                                 'E': F + 'electronic_circuit', 'C': F + 'conductor'}, 'uv_emitter'),
    'large_heat_exchanger': shaped(['PHP', 'PFP', 'PHP'], {'P': '#c:plates/titanium', 'H': F + 'medium_heat_exchanger',
                                                           'F': F + 'lightweight_frame'}, 'large_heat_exchanger'),
    'large_advanced_motor': shaped(['PDP', 'AFA', 'WPW'], {'P': '#c:plates/titanium', 'D': F + 'digital_circuit',
                                                           'A': F + 'advanced_motor', 'F': F + 'lightweight_frame',
                                                           'W': F + 'insulated_copper_wire'}, 'large_advanced_motor'),
    'large_advanced_pump': shaped(['PDP', 'AFA', 'RPR'], {'P': '#c:plates/titanium', 'D': F + 'digital_circuit',
                                                          'A': F + 'advanced_pump', 'F': F + 'lightweight_frame',
                                                          'R': F + 'rotor_blade'}, 'large_advanced_pump'),
    # the chip production: Lead Frames for the Packaging Line, one per chip; photomasks for the Lithography Stepper,
    # not used up, each from the chip of the step before it (DESIGN.md: Chip production, Open)
    'lead_frame': shapeless(['#c:plates/copper', '#c:plates/copper', '#c:nuggets/tin'], 'lead_frame', 4),
    'logic_photomask': shaped(['GqG', 'qXq', 'GqG'], {'G': '#c:glass_panes', 'q': '#c:gems/quartz',
                                                      'X': F + 'electronic_circuit'}, 'logic_photomask'),
    'memory_photomask': shaped(['GqG', 'qXq', 'GqG'], {'G': '#c:glass_panes', 'q': '#c:gems/quartz',
                                                       'X': F + 'logic_gates'}, 'memory_photomask'),
    'processor_photomask': shaped(['GqG', 'XYX', 'GqG'], {'G': '#c:glass_panes', 'q': '#c:gems/quartz',
                                                          'X': F + 'logic_gates', 'Y': F + 'memory_chip'},
                                  'processor_photomask'),
    'quantum_photomask': shaped(['GUG', 'qXq', 'GqG'], {'G': '#c:glass_panes', 'q': '#c:gems/quartz',
                                                        'U': F + 'uv_emitter', 'X': F + 'processing_unit'},
                                'quantum_photomask'),
}


def resources(res):
    a = os.path.join(res, 'assets', 'fabcore')
    d = os.path.join(res, 'data', 'fabcore', 'recipe')
    for n in ITEMS:
        write(os.path.join(a, 'models', 'item', f'{n}.json'),
              {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'fabcore:item/{n}'}})
    for path, recipe in RECIPES.items():
        folder = '' if '/' in path else 'component/'
        write(os.path.join(d, f'{folder}{path}.json'), recipe)
    lang_path = os.path.join(a, 'lang', 'en_us.json')
    with open(lang_path, encoding='utf-8') as f:
        lang = json.load(f)
    lang.update({f'item.fabcore.{k}': v for k, v in ITEMS.items()})
    lang.update({f'wafer_type.fabcore.{k}': v for k, v in WAFER_TYPES.items()})
    lang['item.fabcore.wafer.step'] = 'Step %s of %s'
    lang['item.fabcore.wafer.typed_step'] = '%s · Step %s of %s'
    with open(lang_path, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(lang, f, indent=2, ensure_ascii=False)
        f.write('\n')


if __name__ == '__main__':
    textures(sys.argv[1])
    resources(sys.argv[1])
