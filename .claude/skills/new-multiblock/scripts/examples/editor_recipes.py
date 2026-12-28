"""Sets the recipes of the machines made in the MBD2 editor (Clay Kiln, Wooden Sluice, Stamp Mill) in the playground
instance. Their .rt files are not generated, so this script changes only the recipes listed here and leaves the rest of
each file as it is. `replace` machines get exactly these recipes; the others keep their other recipes. Running it again
changes nothing.

    python -I editor_recipes.py <instance>
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import nbtio  # noqa: E402
sys.path.insert(0, HERE)
import ore_chain  # noqa: E402
from mbd2gen import Generator  # noqa: E402

FTB = 'ftbmaterials'


def item(ident, n=1):
    return ('item', ident, n)


RECIPES = {
    # Unfired mould -> mould, in the time of a Fire Brick (half the vanilla furnace's 400 ticks).
    'clay_kiln': (False, [
        {'id': f'{m}_mould', 'duration': 200, 'in': [item(f'fabcore:unfired_{m}_mould')], 'out': [item(f'fabcore:{m}_mould')]}
        for m in ('ingot', 'plate', 'rod', 'gear', 'blade')] + [
        # the kiln as a zinc retort; as long as the copper cluster
        {'id': 'zinc_cluster', 'duration': 160, 'in': [item(f'{FTB}:zinc_cluster')], 'out': [item(f'{FTB}:zinc_ingot')]}] + ore_chain.clay_kiln()),
    # Chunks -> clusters with water; driven by Create rotation (a Hand Crank early on, sluice_rotation.py).
    'wooden_sluice': (True, [
        {'id': f'{m}_chunk', 'duration': 100, 'in': [item(f'{FTB}:{m}_chunk'), ('fluid', 'minecraft:water', 100), 'rotation'],
         'out': [item(f'{FTB}:{m}_cluster')]}
        for m in ('iron', 'copper')]),
    # Raw ore -> chunk; the duration counts stamp strokes (repeated_columns JSON), 8 strokes = 8 s at 60 RPM.
    'stamp_mill': (True, [
        {'id': f'raw_{m}', 'duration': 8, 'in': [item(raw), 'rotation'], 'out': [item(f'{FTB}:{m}_chunk')]}
        for m, raw in (('iron', 'minecraft:raw_iron'), ('copper', 'minecraft:raw_copper'), ('tin', '#c:raw_materials/tin'),
                       ('zinc', '#c:raw_materials/zinc'), ('lead', '#c:raw_materials/lead'))]),
}


def main(instance):
    gen = Generator(instance)
    for name, (replace, recipes) in RECIPES.items():
        path = os.path.join(instance, 'ldlib2', 'assets', 'mbd2', 'recipe_type', f'{name}.rt')
        rt = nbtio.load(path)
        builtin = rt['data']['recipe_type']['builtinRecipes']
        if replace:
            builtin.v.clear()
        for r in recipes:
            rid, tag = gen.recipe(f'fabcore:{name}', r)
            builtin.v[rid] = tag
        nbtio.save(path, rt)
        print(name, sorted(builtin.v))


if __name__ == '__main__':
    main(sys.argv[1])
