"""Adds the missing chemical tanks to the recipe pages of the Fab Core recipe types in the instance. The generator made
recipe pages with item slots and fluid tanks only, so EMI showed no Mekanism chemical (steam, argon, ...) of a recipe.
Each recipe page gets as many chemical tanks per side as its largest recipe has chemicals, after the slots it has.
Running it again changes nothing.

    python -I recipe_chemical_slots.py <instance>
"""
import glob
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import nbtio  # noqa: E402
from mbd2gen import RECIPE_CAPABILITIES, Generator, I, L, ui_contains, ui_find  # noqa: E402

CAP = RECIPE_CAPABILITIES['chemical']


def count(rt, side):
    """The most chemicals one recipe of the type has on side 'inputs' or 'outputs'."""
    n = 0
    for recipe in rt['data']['recipe_type']['builtinRecipes'].v.values():
        if side in recipe.v and CAP in recipe[side].v:
            n = max(n, len(recipe[side][CAP].v[1]))
    return n


def main(instance):
    gen = Generator(instance)
    for path in sorted(glob.glob(os.path.join(instance, 'ldlib2', 'assets', 'mbd2', 'recipe_type', '*.rt'))):
        rt = nbtio.load(path)
        if not rt['data']['recipe_type']['registryName'].v.startswith('fabcore:'):
            continue
        added = 0
        for tree in (rt['data']['recipe_type']['uiTemplate'], rt['data']['ui']):
            for side, prefix, holder in (('inputs', 'import', 'recipe_input'), ('outputs', 'export', 'recipe_output')):
                if not count(rt, side):
                    continue
                node = ui_find(tree, holder)
                kids = list(node['data']['children'].v[1]) if 'children' in node['data'].v else []
                for i in range(count(rt, side)):
                    if not ui_contains(node, f'@{CAP}_{prefix}_{i}'):
                        kids.append(gen.recipe_slot('chemical', prefix, i))
                        added += 1
                for index, kid in enumerate(kids):
                    kid['index'] = I(index)
                node['data']['children'] = L(10, kids)
        if added:
            nbtio.save(path, rt)
            print(os.path.basename(path), added)


if __name__ == '__main__':
    main(sys.argv[1])
