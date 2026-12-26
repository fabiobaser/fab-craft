"""Writes the power the machines of stages 5 to 7 take into an instance: their recipe types (.rt) anew, and in their
multiblocks (.mb) only the size of the FE storage and that they keep their progress without power (mbd2gen.keep_progress).
Everything else of a .mb stays, so changes made in the editor are not lost. The numbers are in stage4_7_machines.py,
platinum_route.py and chip_machines.py. Close Minecraft first; running it again changes nothing.

    python -I power_use.py <instance or run dir>...
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
import chip_machines  # noqa: E402
import nbtio  # noqa: E402
import platinum_route  # noqa: E402
import stage4_7_machines  # noqa: E402
from mbd2gen import Generator, energy_trait, keep_progress  # noqa: E402

MACHINES = [m for m in stage4_7_machines.MACHINES + platinum_route.MACHINES + chip_machines.MACHINES
            if any(t['type'] == 'energy' and t['io'] == 'IN' for t in m['traits'])]


def main(instance):
    gen = Generator(instance)
    for m in MACHINES:
        gen.recipe_type(m['name'], m['recipes'], m.get('fuel'))
        path = os.path.join(instance, 'ldlib2', 'assets', 'mbd2', 'multiblock', f'{m["name"]}.mb')
        tag = nbtio.load(path)
        definition = tag['data']['definition']
        keep_progress(definition, m['traits'])
        new = energy_trait(next(t for t in m['traits'] if t['type'] == 'energy'))
        old = [t for t in definition['machineSettings']['traitDefinitions'].v[1] if t['type'].v == 'forge_energy_storage']
        assert len(old) == 1, (m['name'], len(old))
        for key in ('capacity', 'maxReceive'):
            old[0][key] = new[key]
        nbtio.save(path, tag)
    print(len(MACHINES), 'machines in', instance)


if __name__ == '__main__':
    for path in sys.argv[1:]:
        main(path)
