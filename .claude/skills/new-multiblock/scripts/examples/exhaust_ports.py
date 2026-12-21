"""Puts an Exhaust Port (fabcore:exhaust_port) into the middle of the top layer of the burning machines in the instance,
without regenerating them (so changes made in the MBD2 editor stay), and turns off their smoke effect: Fab Core makes
the smoke of these machines itself, at the exhaust stacks or around the machine (DESIGN.md: Exhaust).

    python -I exhaust_ports.py <instance> [<machine>...]

Close Minecraft first, the editor would save over the change. stage4_7_machines.py builds the same (`exhaust=True`).
"""
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
import nbtio  # noqa: E402
from mbd2gen import B, C, Generator, L, S  # noqa: E402

# the machines of stage 4 on that burn something (DESIGN.md: Exhaust)
MACHINES = ['boiler', 'sinter_plant', 'coking_oven', 'blast_furnace', 'bessemer_converter', 'arc_furnace']
PORT = 'fabcore:exhaust_port'


def patch(gen, instance, name):
    p = os.path.join(instance, 'ldlib2', 'assets', 'mbd2', 'multiblock', f'{name}.mb')
    tag = nbtio.load(p)
    data = tag['data']
    ph = data['placeholders']
    xs, ys, zs = ph['x'].v, ph['y'].v, ph['z'].v
    holders = ph['holders'].v[1]
    pred = gen.predicate(PORT, name, visible=True)
    index = next((i for i, h in enumerate(holders) if [x.v for x in h['predicates'].v[1]] == [pred]), None)
    if index is None:
        holders.append(C({'predicates': L(8, [S(pred)]), 'facing': S('north'), 'isController': B(False)}))
        index = len(holders) - 1
    x, y, z = xs // 2, ys - 1, zs // 2  # the middle of the top layer
    ph['pattern'].v[x * ys * zs + y * zs + z] = index
    working = data['definition']['stateMachine']['root']['children'].v[1][0]['children'].v[1][0]
    working['machineFXs'] = C({'_enable': B(False)})
    nbtio.save(p, tag)
    print(p)


def main(instance, only):
    gen = Generator(instance)
    for name in only or MACHINES:
        patch(gen, instance, name)
    for p in gen.written:
        print(os.path.relpath(p, instance))


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2:])
