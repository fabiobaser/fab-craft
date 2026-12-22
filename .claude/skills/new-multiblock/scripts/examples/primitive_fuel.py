"""Lets the furnaces of stages 1 to 3 in the instance burn every fuel of stage2_3_machines.PRIMITIVE_FUEL (charcoal, coal
and coal coke), without regenerating them (so changes made in the MBD2 editor stay): python -I primitive_fuel.py
<instance>. Close Minecraft first, the editor would save over the change. Running it again changes nothing."""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
import nbtio  # noqa: E402
from mbd2gen import C, Generator, I, L, S  # noqa: E402
from stage2_3_machines import PRIMITIVE_FUEL  # noqa: E402

FUEL_TYPES = ['charcoal_fuel', 'clay_kiln_fuel']
MACHINES = ['clay_kiln', 'smelting_pit', 'crucible_furnace', 'roasting_kiln', 'lime_kiln', 'bloomery']


def main(instance):
    gen = Generator(instance)
    assets = os.path.join(instance, 'ldlib2', 'assets', 'mbd2')
    for name in FUEL_TYPES:
        p = os.path.join(assets, 'recipe_type', f'{name}.rt')
        tag = nbtio.load(p)
        type_id = f'fabcore:{name}'
        tag['data']['recipe_type']['builtinRecipes'] = C(dict(
            gen.recipe(type_id, {'id': item.split(':')[1], 'duration': ticks, 'in': [('item', item, 1)]})
            for item, ticks in PRIMITIVE_FUEL))
        nbtio.save(p, tag)
        print(p)
    for name in MACHINES:
        p = os.path.join(assets, 'multiblock', f'{name}.mb')
        tag = nbtio.load(p)
        fuel = next(t for t in tag['data']['definition']['machineSettings']['traitDefinitions'].v[1] if t['name'].v == 'fuel')
        fuel['itemFilterSettings']['filterItems'] = L(10, [C({'count': I(1), 'id': S(item)}) for item, _ in PRIMITIVE_FUEL])
        nbtio.save(p, tag)
        print(p)


if __name__ == '__main__':
    main(sys.argv[1])
