"""Compares geoexport.py with a model Blockbench exported: bones, pivots, rotations, cubes and UVs.

    python -I geoexport_check.py <model.bbmodel> <blockbench.geo.json>

Prints every difference; no output but 'OK' means the export matches. visible_bounds are not compared (Blockbench
works them out from what is visible in its viewport).
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from geoexport import geo  # noqa: E402


def close(a, b):
    if isinstance(a, list):
        return isinstance(b, list) and len(a) == len(b) and all(close(x, y) for x, y in zip(a, b))
    if isinstance(a, dict):
        return isinstance(b, dict) and a.keys() == b.keys() and all(close(a[k], b[k]) for k in a)
    if isinstance(a, (int, float)) and isinstance(b, (int, float)):
        return abs(a - b) < 1e-3
    return a == b


def main(bb, ref):
    with open(bb, encoding='utf-8') as f:
        mine = geo(json.load(f))['minecraft:geometry'][0]['bones']
    with open(ref, encoding='utf-8') as f:
        theirs = json.load(f)['minecraft:geometry'][0]['bones']
    diffs = 0
    t = {b['name']: b for b in theirs}
    for b in mine:
        o = t.pop(b['name'], None)
        if o is None:
            print('only in mine:', b['name']); diffs += 1; continue
        for k in ('parent', 'pivot', 'rotation'):
            if not close(b.get(k), o.get(k)):
                print(b['name'], k, b.get(k), '!=', o.get(k)); diffs += 1
        mc, oc = b.get('cubes', []), o.get('cubes', [])
        if len(mc) != len(oc):
            print(b['name'], 'cube count', len(mc), '!=', len(oc)); diffs += 1
        for i, (x, y) in enumerate(zip(mc, oc)):
            y = {k: v for k, v in y.items() if k not in ('mirror',)}
            if not close(x, y):
                print(b['name'], 'cube', i, '\n  mine  ', x, '\n  theirs', y); diffs += 1
    for n in t:
        print('only in theirs:', n); diffs += 1
    print('OK' if not diffs else f'{diffs} differences')


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2])
