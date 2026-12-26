"""The stage 2 and stage 3 multiblocks of Fab Core, generated into the playground instance: definitions, recipe types,
Create inputs, predicates and renderers (with mbd2gen.py), the Blockbench projects (stage2_3_models.py) and their
GeckoLib exports (geoexport.py), and the block names.

    python -I stage2_3_machines.py <instance> <fab-mods repository> [<machine>...]

Everything here is a first proposal (DESIGN.md: Open): recipes, durations, sizes and ports. Patterns: layers bottom
first, rows front (north) first, characters west to east.
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
import geoexport  # noqa: E402
import ore_chain  # noqa: E402
import stage2_3_models  # noqa: E402
from mbd2gen import Generator  # noqa: E402

FTB = 'ftbmaterials'
AIR = 'fabcore:compressed_air'
WATER = 'minecraft:water'
SMOKE = 'fabcore:clay_kiln_smoke'
MOULDS = ['fabcore:ingot_mould', 'fabcore:plate_mould', 'fabcore:rod_mould', 'fabcore:gear_mould']


def item(name, slots=1, io='IN', filter=None):
    return {'type': 'item', 'name': name, 'io': io, 'slots': slots, 'filter': filter}


def fluid(name, io='IN', tanks=1, capacity=4000, filter=None):
    return {'type': 'fluid', 'name': name, 'io': io, 'tanks': tanks, 'capacity': capacity, 'filter': filter}


def with_air(recipe, air, duration):
    """The same recipe faster with Compressed Air. MBD2 tries recipes in ascending priority, so the boosted one (0)
    comes first and the plain one (1) runs when there is no air."""
    plain = dict(recipe, priority=1)
    boosted = dict(recipe, id=recipe['id'] + '_air', duration=duration, priority=0,
                   **{'in': recipe['in'] + [('fluid', AIR, air)]})
    return [boosted, plain]


METALS = {  # molten fluid -> FTB Materials (or vanilla) products
    'copper': ('fabcore:molten_copper', 'minecraft:copper_ingot'),
    'tin': ('fabcore:molten_tin', f'{FTB}:tin_ingot'),
    'bronze': ('fabcore:molten_bronze', f'{FTB}:bronze_ingot'),
}


def foundry_recipes():
    out = []
    for metal, (molten, ingot) in METALS.items():
        for shape, mb, product, ticks in (('ingot', 144, ingot, 60), ('plate', 144, f'{FTB}:{metal}_plate', 80),
                                          ('rod', 72, f'{FTB}:{metal}_rod', 40), ('gear', 576, f'{FTB}:{metal}_gear', 160)):
            out.append({'id': f'{metal}_{shape}', 'duration': ticks,
                        'in': [('fluid', molten, mb), ('item', f'fabcore:{shape}_mould', 1, 0.0)],
                        'out': [('item', product, 1)]})
    return out


# what the furnaces of stages 1 to 3 burn, in ticks: coke burns twice as long
PRIMITIVE_FUEL = [('minecraft:charcoal', 800), ('minecraft:coal', 800), ('ftbmaterials:coal_coke_gem', 1600)]

MACHINES = [
    # ------------------------------------------------------------ stage 2
    dict(name='washing_trommel', title='Washing Trommel', wood=True,
         layers=[['PCP', 'PPP'], ['..R', '..P']],
         key={'P': 'fabcore:copper_bound_planks', 'C': 'C', '.': 'any', 'R': 'rotation'},
         traits=[item('in'), fluid('water', filter=[WATER]), item('out', 3, 'OUT')],
         rotation={'torque': 8},
         recipes=[{'id': 'gravel', 'duration': 100,
                   'in': [('item', 'minecraft:gravel', 1), ('fluid', WATER, 100), 'rotation'],
                   'out': [('item', 'minecraft:sand', 1), ('item', f'{FTB}:tin_chunk', 1, 0.25),
                           ('item', 'minecraft:flint', 1, 0.15)]}] + ore_chain.washing_trommel()),
    dict(name='jig_table', title='Jig Table', wood=True,
         layers=[['CP'], ['PR']],
         key={'P': 'fabcore:copper_bound_planks', 'C': 'C', 'R': 'rotation'},
         traits=[item('in'), fluid('water', filter=[WATER]), item('out', 2, 'OUT')],
         rotation={'torque': 4},
         recipes=[{'id': f'{m}_chunk', 'duration': 80,
                   'in': [('item', f'{FTB}:{m}_chunk', 1), ('fluid', WATER, 100), 'rotation'],
                   'out': [('item', f'{FTB}:{m}_cluster', 1), ('item', 'minecraft:gravel', 1, 0.2)]}
                  for m in ('tin', 'zinc', 'lead')]),
    dict(name='smelting_pit', title='Smelting Pit', fuel=True, light=15,
         fx={'location': SMOKE, 'offset': (0, 1.7, 1.0)},
         layers=[['FCF', 'FFF', 'FFF'], ['FFF', 'F.F', 'FFF']],
         key={'F': 'fabcore:fire_bricks', 'C': 'C', '.': 'any'},
         traits=[item('in'), fluid('air', filter=[AIR], capacity=2000), fluid('out', 'OUT')],
         recipes=with_air({'id': 'copper_cluster', 'duration': 200, 'in': [('item', f'{FTB}:copper_cluster', 1)],
                           'out': [('fluid', 'fabcore:molten_copper', 144)]}, 50, 120)
         + with_air({'id': 'tin_cluster', 'duration': 200, 'in': [('item', f'{FTB}:tin_cluster', 1)],
                     'out': [('fluid', 'fabcore:molten_tin', 144)]}, 50, 120)
         + [r for washed in ore_chain.smelting_pit() for r in with_air(washed, 50, 120)]
         + [{'id': 'copper_ingot', 'duration': 100, 'in': [('item', 'minecraft:copper_ingot', 1)],
             'out': [('fluid', 'fabcore:molten_copper', 144)], 'priority': 1},
            {'id': 'tin_ingot', 'duration': 100, 'in': [('item', f'{FTB}:tin_ingot', 1)],
             'out': [('fluid', 'fabcore:molten_tin', 144)], 'priority': 1}]),
    dict(name='crucible_furnace', title='Crucible Furnace', fuel=True, light=15,
         fx={'location': SMOKE, 'offset': (0, 2.9, 2.0)},
         layers=[['FCF', 'FFF', 'FFF'], ['FFF', 'F.F', 'FFF'], ['FFF', 'F.F', 'FFF']],
         key={'F': 'fabcore:fire_bricks', 'C': 'C', '.': 'any'},
         traits=[fluid('in', tanks=2), fluid('air', filter=[AIR], capacity=2000),
                 fluid('out', 'OUT', filter=['fabcore:molten_bronze'])],
         recipes=with_air({'id': 'bronze', 'duration': 100,
                           'in': [('fluid', 'fabcore:molten_copper', 108), ('fluid', 'fabcore:molten_tin', 36)],
                           'out': [('fluid', 'fabcore:molten_bronze', 144)]}, 25, 60)),
    dict(name='foundry', title='Foundry', light=10,
         layers=[['FCP', 'FFP'], ['F..', 'FF.']],
         key={'F': 'fabcore:fire_bricks', 'P': 'fabcore:copper_bound_planks', 'C': 'C', '.': 'any'},
         traits=[fluid('in', capacity=8000), item('mould', filter=MOULDS), item('out', 1, 'OUT')],
         recipes=foundry_recipes()),
    # latex coagulates on its own, given time: no fuel, no acid (DESIGN.md: Rubber)
    dict(name='coagulation_vat', title='Coagulation Vat', wood=True,
         layers=[['PCP', 'PPP']],
         key={'P': 'fabcore:copper_bound_planks', 'C': 'C'},
         traits=[item('in'), item('out', 1, 'OUT')],
         recipes=[{'id': 'latex', 'duration': 600, 'in': [('item', 'fabcore:latex', 4)],
                   'out': [('item', 'fabcore:raw_rubber', 1)]}]),
    # ------------------------------------------------------------ stage 3
    dict(name='edge_runner_mill', title='Edge Runner Mill',
         layers=[['SCS', 'SSS', 'SSS'], ['...', '.R.', '...']],
         key={'S': 'minecraft:stone_bricks', 'C': 'C', '.': 'any', 'R': 'rotation'},
         traits=[item('in'), item('out', 2, 'OUT')],
         rotation={'torque': 8, 'rotation_state': 'ALL'},
         recipes=[{'id': 'iron_cluster', 'duration': 100, 'in': [('item', f'{FTB}:iron_cluster', 1), 'rotation'],
                   'out': [('item', 'fabcore:ground_iron_ore', 1), ('item', 'fabcore:ground_iron_ore', 1, 0.25)]}]),
    dict(name='roasting_kiln', title='Roasting Kiln', fuel=True, light=15,
         fx={'location': SMOKE, 'offset': (0, 1.8, 1.0)},
         layers=[['SCS', 'SSS', 'SSS'], ['SSS', 'S.S', 'SSS']],
         key={'S': 'minecraft:stone_bricks', 'C': 'C', '.': 'any'},
         traits=[item('in'), item('out', 1, 'OUT')],
         recipes=[{'id': 'ground_iron_ore', 'duration': 160, 'in': [('item', 'fabcore:ground_iron_ore', 1)],
                   'out': [('item', 'fabcore:roasted_iron_ore', 1)]},
                  # roast and reaction: the roasted part of the lead ore reduces the rest
                  {'id': 'lead_cluster', 'duration': 160, 'in': [('item', f'{FTB}:lead_cluster', 1)],
                   'out': [('item', f'{FTB}:lead_ingot', 1)]}] + ore_chain.roasting_kiln()),
    dict(name='lime_kiln', title='Lime Kiln', fuel=True, light=15,
         fx={'location': SMOKE, 'offset': (0, 3.0, 1.0)},
         layers=[['SCS', 'SSS', 'SSS'], ['SSS', 'S.S', 'SSS'], ['SSS', 'S.S', 'SSS']],
         key={'S': 'minecraft:stone_bricks', 'C': 'C', '.': 'any'},
         traits=[item('in'), item('out', 1, 'OUT')],
         recipes=[{'id': 'calcite', 'duration': 200, 'in': [('item', 'minecraft:calcite', 1)],
                   'out': [('item', 'fabcore:quicklime', 2)]}]),
    dict(name='bloomery', title='Bloomery', fuel=True, light=15,
         fx={'location': SMOKE, 'offset': (0, 2.9, 1.0)},
         layers=[['FCF', 'FFF', 'FFF'], ['FFF', 'F.F', 'FFF'], ['.F.', 'F.F', '.F.']],
         key={'F': 'fabcore:fire_bricks', 'C': 'C', '.': 'any'},
         traits=[item('in', 2), fluid('air', filter=[AIR], capacity=2000), item('out', 2, 'OUT')],
         recipes=with_air({'id': 'iron_bloom', 'duration': 400,
                           'in': [('item', 'fabcore:roasted_iron_ore', 2), ('item', 'fabcore:quicklime', 1)],
                           'out': [('item', 'fabcore:iron_bloom', 1), ('item', 'fabcore:slag', 1)]}, 100, 240)),
    dict(name='hammer_mill', title='Hammer Mill', wood=True,
         layers=[['QCQ', 'QQQ'], ['Q.Q', 'R.Q'], ['Q.Q', 'QQQ']],
         key={'Q': 'fabcore:bronze_bound_planks', 'C': 'C', '.': 'any', 'R': 'rotation'},
         traits=[item('in'), item('out', 1, 'OUT')],
         rotation={'torque': 16},
         recipes=[{'id': 'iron_bloom', 'duration': 160, 'in': [('item', 'fabcore:iron_bloom', 1), 'rotation'],
                   'out': [('item', 'minecraft:iron_ingot', 2)]},
                  {'id': 'iron_plate', 'duration': 120, 'in': [('item', 'minecraft:iron_ingot', 1), 'rotation'],
                   'out': [('item', f'{FTB}:iron_plate', 1)]},
                  {'id': 'bronze_plate', 'duration': 100, 'in': [('item', f'{FTB}:bronze_ingot', 1), 'rotation'],
                   'out': [('item', f'{FTB}:bronze_plate', 1)]},
                  {'id': 'copper_plate', 'duration': 80, 'in': [('item', 'minecraft:copper_ingot', 1), 'rotation'],
                   'out': [('item', f'{FTB}:copper_plate', 1)]}]),
]


def build(gen, instance, repo, machines, models):
    """Writes every machine's MBD2 files, its Blockbench project in the repository (mods/fab-core/src/main/mbd2/<name>),
    the GeckoLib export of it in the instance's KubeJS assets, and its block and recipe type names in Fab Core's
    language file (shipped with Fab Core, so the guide book and EMI show them too)."""
    kubejs = os.path.join(instance, 'kubejs', 'assets', 'fabcore')
    lang_path = os.path.join(repo, 'mods', 'fab-core', 'src', 'main', 'resources', 'assets', 'fabcore', 'lang',
                             'en_us.json')
    with open(lang_path, encoding='utf-8') as f:
        lang = json.load(f)
    with open(os.path.join(os.path.dirname(lang_path), '..', 'sounds.json'), encoding='utf-8') as f:
        sounds = json.load(f)
    tmp = os.path.join(instance, 'ldlib2', 'export_tmp')
    for m in machines:
        name = m['name']
        if m.get('fuel') is True:
            m = dict(m, fuel={'type': 'charcoal_fuel', 'items': [item for item, _ in PRIMITIVE_FUEL]})
        if f'machine.{name}' in sounds and 'machine_sound' not in m:  # its ElevenLabs sound (sound-prompts.md)
            m = dict(m, machine_sound=f'fabcore:machine.{name}')
        gen.machine(m)
        lang[f'block.fabcore.{name}'] = m['title']
        lang[f'recipe_type.fabcore.{name}'] = m['title']
        if 'rotation' in m:
            lang[f'block.fabcore.{name}_input'] = f'{m["title"]} Rotation Input'
        if name not in models:  # its blocks stay visible: no formed model
            continue
        folder = os.path.join(repo, 'mods', 'fab-core', 'src', 'main', 'mbd2', name)
        os.makedirs(folder, exist_ok=True)
        bb = os.path.join(folder, f'{name}.bbmodel')
        models[name]().save(bb, os.path.join(folder, f'{name}.png'))
        export = os.path.join(tmp, name)
        geoexport.export(bb, export)
        for src, dst in ((f'{name}.geo.json', ('geo',)), (f'{name}.animation.json', ('animations',)),
                         (f'{name}.png', ('textures', 'block', 'multiblock', name))):
            d = os.path.join(kubejs, *dst)
            os.makedirs(d, exist_ok=True)
            os.replace(os.path.join(export, src), os.path.join(d, src))
        os.rmdir(export)
    if os.path.isdir(tmp):
        os.rmdir(tmp)
    with open(lang_path, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(lang, f, indent=2, ensure_ascii=False)
        f.write('\n')
    for p in gen.written:
        print(os.path.relpath(p, instance))


def main(instance, repo, only):
    gen = Generator(instance)
    gen.fuel_type('charcoal_fuel', PRIMITIVE_FUEL)
    build(gen, instance, repo, [m for m in MACHINES if not only or m['name'] in only], stage2_3_models.MACHINES)


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2], sys.argv[3:])
