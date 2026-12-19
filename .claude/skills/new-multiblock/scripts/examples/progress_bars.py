"""Makes the progress bars of machine screens show their picture cut off instead of squeezed. A progress bar of LDLib2 is
an element with `overflow: hidden` whose width grows with the progress; the picture (MBD2's arrow, the fuel flame) is a
child of fixed size, but flex layout shrinks it with its parent unless it has `flex-shrink: 0`. Patches the Fab Core
machines in the instance and the generator's templates. Running it again changes nothing.

    python -I progress_bars.py <instance>
"""
import glob
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import nbtio  # noqa: E402
from mbd2gen import F  # noqa: E402


def fix(tag):
    """Sets flex-shrink 0 on the children of every element that hides its overflow; returns how many it set."""
    n = 0
    if tag.t == 10:
        inline = tag.v.get('inline')
        if inline is not None and inline.t == 10 and 'overflow' in inline.v and inline['overflow'].v == 'HIDDEN' \
                and 'children' in tag.v:
            for child in tag['children'].v[1]:
                ci = child['data']['inline'] if 'data' in child.v and 'inline' in child['data'].v else None
                if ci is not None and ('flex-shrink' not in ci.v or ci['flex-shrink'].v != 0.0):
                    ci['flex-shrink'] = F(0.0)
                    n += 1
        for v in tag.v.values():
            n += fix(v)
    elif tag.t == 9:
        for v in tag.v[1]:
            n += fix(v)
    return n


def main(instance):
    paths = sorted(glob.glob(os.path.join(instance, 'ldlib2', 'assets', 'mbd2', 'multiblock', '*.mb')))
    paths += [os.path.join(HERE, '..', 'templates', t) for t in ('clay_kiln.mb', 'wooden_sluice.mb')]
    for path in paths:
        tag = nbtio.load(path)
        if not tag['data']['definition']['id'].v.startswith('fabcore:'):
            continue
        n = fix(tag)
        if n:
            nbtio.save(path, tag)
            print(os.path.basename(path), n)


if __name__ == '__main__':
    main(sys.argv[1])
