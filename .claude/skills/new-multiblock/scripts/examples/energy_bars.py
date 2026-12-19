"""Empties the element 'trait_bar' of every Fab Core controller's UI, where older versions of mbd2gen put an arrow-shaped
progress bar for the energy storage. Fab Core's multiblock/TraitUIs puts MBD2's own energy bar there at runtime, but
only for a trait that has no element yet.

    python -I energy_bars.py <instance>
"""
import glob
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import nbtio  # noqa: E402
from mbd2gen import set_children, ui_find  # noqa: E402


def main(instance):
    for path in sorted(glob.glob(os.path.join(instance, 'ldlib2', 'assets', 'mbd2', 'multiblock', '*.mb'))):
        tag = nbtio.load(path)
        d = tag['data']['definition']
        if not d['id'].v.startswith('fabcore:'):
            continue
        try:
            bar = ui_find(d['machineSettings']['uiTemplate'], 'trait_bar')
        except KeyError:  # made in the editor, without one
            continue
        if 'children' not in bar['data'].v or not bar['data']['children'].v[1]:
            continue
        set_children(bar, [])
        nbtio.save(path, tag)
        print(os.path.basename(path))


if __name__ == '__main__':
    main(sys.argv[1])
