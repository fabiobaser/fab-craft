"""Sets the size of the fluid input tanks of the machines in stage4_7_machines.py in an instance to what traits_for says
(8 of each recipe). Everything else of a .mb stays, so changes made in the editor are not lost. Close Minecraft first;
running it again changes nothing.

    python -I tank_sizes.py <instance or run dir>...
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
import nbtio  # noqa: E402
from nbtio import I  # noqa: E402
import stage4_7_machines  # noqa: E402


def main(instance):
    for m in stage4_7_machines.MACHINES:
        sizes = {t['name']: t['capacity'] for t in m['traits'] if t['type'] == 'fluid' and t['io'] == 'IN'}
        path = os.path.join(instance, 'ldlib2', 'assets', 'mbd2', 'multiblock', f'{m["name"]}.mb')
        tag = nbtio.load(path)
        changed = False
        for t in tag['data']['definition']['machineSettings']['traitDefinitions'].v[1]:
            size = sizes.get(t['name'].v)
            if size and t['capacity'].v != size:
                print(m['name'], t['name'].v, t['capacity'].v, '->', size)
                t['capacity'] = I(size)
                changed = True
        if changed:
            nbtio.save(path, tag)


if __name__ == '__main__':
    for path in sys.argv[1:]:
        main(path)
