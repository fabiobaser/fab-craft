"""Turns auto IO and MBD2's auto IO tab off (mbd2gen.no_auto_io) at the controller of every Fab Core multiblock, also
those made in the editor (Clay Kiln, Wooden Sluice, Stamp Mill, ...): controllers take and give through their hatches.
Also at every Fab Core hatch (`machine/*_hatch.sm`): Fab Core's multiblock/HatchAutoIO moves for them and has its own
tab. Generated machines and hatches get this from mbd2gen already.

    python -I auto_io.py <instance>
"""
import glob
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import nbtio  # noqa: E402
from mbd2gen import no_auto_io  # noqa: E402


def main(instance):
    base = os.path.join(instance, 'ldlib2', 'assets', 'mbd2')
    paths = glob.glob(os.path.join(base, 'multiblock', '*.mb')) + glob.glob(os.path.join(base, 'machine', '*_hatch.sm'))
    for path in sorted(paths):
        tag = nbtio.load(path)
        d = tag['data']['definition']
        if not d['id'].v.startswith('fabcore:'):
            continue
        no_auto_io(d)
        nbtio.save(path, tag)
        print(os.path.basename(path))


if __name__ == '__main__':
    main(sys.argv[1])
