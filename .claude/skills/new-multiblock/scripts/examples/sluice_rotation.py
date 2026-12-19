"""Gives the Wooden Sluice (made in the MBD2 editor) in the playground instance a Create rotation input instead of
being worked by right-click (DESIGN.md: Wooden Sluice), and turns its auto world output off:

- the pattern grows from 1 x 1 x 2 to 1 x 1 x 3: behind the slab (south) comes the input `fabcore:wooden_sluice_input`.
  Like the Stamp Mill's, that position also takes a plain Create shaft, which Fab Core swaps for the input when the
  sluice forms (compat/create/ShaftInputs, data/fabcore/shaft_inputs/wooden_sluice.json). A Hand Crank on the shaft
  works the sluice early on;
- the input `fabcore:wooden_sluice_input` (.cm, from the Stamp Mill's), 4 su per RPM, at most 64 RPM;
- the output slot no longer drops its items into the world (autoWorldOutput off).

The recipes get their rotation input from editor_recipes.py. Running this again changes nothing.

    python -I sluice_rotation.py <instance>
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import nbtio  # noqa: E402
from nbtio import B, I, S, Tag, deep  # noqa: E402
from mbd2gen import Generator  # noqa: E402

PRED = 'ldlib2/assets/fabcore/mbd2/predicate'
SHAFT = 'blocks_create_shaft_input.predicate.nbt'  # create:shaft, not proxied (stamp_mill_pattern.py)


def main(instance):
    gen = Generator(instance)
    gen.rotation_input('wooden_sluice', torque=4)
    input_pred = gen.predicate('rotation', 'wooden_sluice')
    path = os.path.join(instance, 'ldlib2', 'assets', 'mbd2', 'multiblock', 'wooden_sluice.mb')
    mb = nbtio.load(path)
    ph = mb['data']['placeholders']
    holders = ph['holders'].v[1]
    if len(holders) == 2:
        h = deep(holders[1])
        h['isController'] = Tag(1, 0)
        holders.append(h)
    holders[2]['predicates'] = Tag(9, (8, [S(input_pred), S(f'file(./{PRED}/{SHAFT})')]))
    ph['pattern'] = Tag(ph['pattern'].t, [0, 1, 2]) if ph['pattern'].t in (11, 12) else ph['pattern']
    ph['z'] = I(3)
    for t in mb['data']['definition']['machineSettings']['traitDefinitions'].v[1]:
        if 'autoWorldOutput' in t.v:
            t['autoWorldOutput']['_enable'] = B(False)
    nbtio.save(path, mb)
    print('pattern', ph['pattern'].v, 'z', ph['z'].v)
    for i, h in enumerate(holders):
        print(i, [p.v for p in h['predicates'].v[1]])
    for p in gen.written:
        print(os.path.relpath(p, instance))


if __name__ == '__main__':
    main(sys.argv[1])
