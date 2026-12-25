"""The Orbital Anchor, the large multiblock between the stages (docs/decisions/orbital-anchor.md in Fab Core):

    python -I orbital_anchor.py [<out folder>]

Writes the definition and its predicates into <out folder> (default: mods/fab-core/src/main/mbd2/orbital_anchor), from
where the build ships them. It has no recipes: Fab Core's anchor package does its work, so its recipe type is MBD2's
dummy. Unlike the other generated machines it is not in the instance. Run `controller_models.py orbital_anchor` for the
controller and guide_scenes.py for the scenes of the guide page.

The later phases only add blocks to this structure, nothing of it is torn down (decided).
"""
import glob
import os
import shutil
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
import nbtio  # noqa: E402
from mbd2gen import B, Generator, I, L, S, deep  # noqa: E402

NAME = 'orbital_anchor'
REPO = os.path.abspath(os.path.join(HERE, '..', '..', '..', '..', '..'))
STEEL = 'fabcore:steel_casing'
# Create's girder, or iron bars where Create is missing
LATTICE = ('create:metal_girder', 'minecraft:iron_bars')
R = 10  # the plate reaches this far from the middle
CONTROLLER = (0, 1, -2)
KEY = {'.': 'any', 'C': 'C', 'X': STEEL, 'S': 'minecraft:stone_bricks', 'P': 'minecraft:light_gray_concrete',
       'L': LATTICE[0], 'R': 'minecraft:redstone_lamp'}


def block(x, y, z):
    """The key character at x (west to east), y (0 = the plate) and z (front to back), from the middle of the plate."""
    a, b = abs(x), abs(z)
    far, near = max(a, b), min(a, b)
    if y == 0:  # the plate: paving with a border, a cross and a frame of stone, its corners cut
        if a + b >= 19:
            return '.'
        return 'S' if far > 8 or near < 2 or near > 6 or far < 4 else 'P'
    if (x, y, z) == CONTROLLER:
        return 'C'
    if y <= 2 and far <= 2:  # the core, hollow below
        return 'X' if y == 2 or far == 2 else '.'
    if y == 1 and 7 <= a <= 9 and 7 <= b <= 9:  # the footings of the pylons
        return 'X' if a == b == 8 else 'S'
    if 3 <= y <= 10 and far <= 1:  # the mast: four legs, braced at half height and at the top
        if near == 1 or (y in (6, 10) and far == 1):
            return 'L'
    if 10 <= y <= 17 and far == 0:
        return 'L'
    return 'R' if y == 18 and far == 0 else '.'


def layers():
    span = range(-R, R + 1)
    return [[''.join(block(x, y, z) for x in span) for z in span] for y in range(19)]


class AnchorGenerator(Generator):
    """Blocks with states of their own (the lamp's light, the directions of the lattice) are taken in every state."""

    def predicate(self, block, machine, visible=False, connected=()):
        if block not in (LATTICE[0], KEY['R']):
            return super().predicate(block, machine, visible, connected)
        blocks = LATTICE if block == LATTICE[0] else (block,)
        p = deep(self.templates['pred_blocks'])
        p['data']['blocks'] = L(8, [S(b) for b in blocks])
        p['data']['io'] = S('BOTH')
        p['data']['maxCount'] = I(-1)
        p['data']['proxyWhileFormed']['_enable'] = B(False)
        file = f'blocks_{block.replace(":", "_")}.predicate.nbt'
        self.save(p, 'fabcore', 'mbd2', 'predicate', file)
        return f'file(./ldlib2/assets/fabcore/mbd2/predicate/{file})'


def main(out):
    with tempfile.TemporaryDirectory() as tmp:
        path = AnchorGenerator(tmp).multiblock(dict(
            name=NAME, layers=layers(), key=KEY, traits=[], recipes=[], sound='metal', light=0, visible=True,
            connected=(STEEL,), hatches={'stage': 'steel', 'casing': STEEL}))
        tag = nbtio.load(path)
        tag['data']['definition']['recipeLogicSettings']['recipeType'] = S('mbd2:dummy')
        nbtio.save(path, tag)
        os.makedirs(out, exist_ok=True)
        for file in [path] + glob.glob(os.path.join(tmp, 'ldlib2', 'assets', 'fabcore', '**', '*.nbt'), recursive=True):
            shutil.copy(file, out)
            print(os.path.basename(file))
    count = {}
    for ch in ''.join(''.join(layer) for layer in layers()):
        count[KEY[ch]] = count.get(KEY[ch], 0) + 1
    print(count)


if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else os.path.join(REPO, 'mods', 'fab-core', 'src', 'main', 'mbd2', NAME))
