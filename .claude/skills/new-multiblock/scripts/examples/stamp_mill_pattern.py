"""Sets the building blocks of the Stamp Mill's pattern in the playground instance (it was made in the MBD2 editor):
the frame posts take any stripped log (`#c:stripped_logs`), the top beam any planks (`#minecraft:planks`), the trough
stays Stone Bricks, and the Create input `K` also takes a plain Create shaft, which Fab Core swaps for the input block
when the mill forms (compat/create/ShaftInputs). The shaft at `K` is not proxied, so it is the only real shaft left in
the formed structure. Running it again changes nothing.

    python -I stamp_mill_pattern.py <instance>
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import nbtio  # noqa: E402
from nbtio import B, S, Tag, deep  # noqa: E402

PRED = 'ldlib2/assets/fabcore/mbd2/predicate'
# holder index in stamp_mill.mb -> what it becomes
FRAME, BEAM, INPUT = 2, 6, 7


def ref(file):
    return Tag(8, f'file(./{PRED}/{file})')


def tag_predicate(instance, template, tag, file):
    p = deep(nbtio.load(os.path.join(instance, PRED, template)))
    d = p['data']
    d.v.pop('states', None)
    d.v.pop('blocks', None)
    d['type'] = S('tags')
    d['tags'] = Tag(9, (8, [S(tag)]))
    nbtio.save(os.path.join(instance, PRED, file), p)
    return file


def main(instance):
    frame = tag_predicate(instance, 'states_minecraft_stripped_oak_log_528b3d.predicate.nbt', 'c:stripped_logs',
                          'tags_c_stripped_logs.predicate.nbt')
    beam = tag_predicate(instance, 'states_minecraft_stripped_oak_log_528b3c.predicate.nbt', 'minecraft:planks',
                         'tags_minecraft_planks.predicate.nbt')
    shaft = deep(nbtio.load(os.path.join(instance, PRED, 'new_res_4.predicate.nbt')))  # create:shaft, proxied
    shaft['data']['proxyWhileFormed']['enable'] = B(False)
    shaft['data']['proxyWhileFormed']['_enable'] = B(False)
    nbtio.save(os.path.join(instance, PRED, 'blocks_create_shaft_input.predicate.nbt'), shaft)

    path = os.path.join(instance, 'ldlib2', 'assets', 'mbd2', 'multiblock', 'stamp_mill.mb')
    mb = nbtio.load(path)
    holders = mb['data']['placeholders']['holders'].v[1]
    holders[FRAME]['predicates'] = Tag(9, (8, [ref(frame)]))
    holders[BEAM]['predicates'] = Tag(9, (8, [ref(beam)]))
    holders[INPUT]['predicates'] = Tag(9, (8, [ref('new_res_3.predicate.nbt'), ref('blocks_create_shaft_input.predicate.nbt')]))
    nbtio.save(path, mb)
    for i, h in enumerate(holders):
        print(i, [p.v for p in h['predicates'].v[1]])


if __name__ == '__main__':
    main(sys.argv[1])
