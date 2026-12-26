"""The Orbital Anchor, the large multiblock between the stages (docs/decisions/orbital-anchor.md in Fab Core):

    python -I orbital_anchor.py [<out folder>]

Writes the definition and its predicates into <out folder> (default: mods/fab-core/src/main/mbd2/orbital_anchor), from
where the build ships them. It has no recipes: Fab Core's anchor package does its work, so its recipe type is MBD2's
dummy. Unlike the other generated machines it is not in the instance. Run `controller_models.py orbital_anchor` for the
controller and guide_scenes.py for the scenes of the guide page.

The later phases only add blocks to this structure, nothing of it is torn down (decided). MBD2 checks only the first
phase; the blocks the others add go into assets/fabcore/orbital_anchor/extensions.json, which Fab Core checks itself
(anchor/AnchorExtensions), so an Anchor without them stays formed.
"""
import glob
import json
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


# ---------------------------------------------------------------- the later phases

ALUMINIUM, TITANIUM, EMITTER = 'fabcore:aluminium_casing', 'fabcore:titanium_casing', 'fabcore:field_emitter'
# copper in every state of its patina
COPPER = tuple(f'minecraft:{w}{a}copper{b}' for w in ('', 'waxed_')
               for a, b in (('', '_block'), ('exposed_', ''), ('weathered_', ''), ('oxidized_', '')))
PAD = (17, 0, 0)  # the middle of the landing pad, beside the plate


def extensions():
    """[(name, {(x, y, z): blocks})] from the middle of the plate: what phases 2 to 4 add. The first of the blocks is
    the one the guide and the projector show, the others count too."""
    span, signs = range(-9, 10), (-1, 1)
    ring = [(x, z) for x in span for z in span if round((x * x + z * z) ** 0.5) in (7, 8)]
    # Anchor Field: a raised ring on eight copper coils
    field = {(x, 4, z): (ALUMINIUM,) for x, z in ring}
    for i in signs:
        for k in signs:
            for a in (6, 7):
                for b in (3, 4):
                    for x, z in ((i * a, k * b), (i * b, k * a)):
                        field.update({(x, y, z): COPPER for y in range(1, 4)})
                        field[x, 5, z] = (ALUMINIUM,)
    # Orbit Correction: four pylons on the footings, leaning in, and the landing pad
    orbit = {}
    for i in signs:
        for k in signs:
            for y in range(2, 9):
                for a in (7, 8, 9):
                    for b in (7, 8, 9):
                        if (a, b) != (8, 8):
                            orbit[i * a, y, k * b] = (TITANIUM,) if a != 8 and b != 8 else ('minecraft:gray_concrete',)
            for y in range(9, 23):
                c = 7 if y < 13 else 6 if y < 18 else 5
                for a in (c, c + 1):
                    for b in (c, c + 1):
                        orbit[i * a, y, k * b] = (TITANIUM,) if a == b else LATTICE
    for dx in range(-4, 5):
        for dz in range(-4, 5):
            corner = abs(dx) == abs(dz) == 4
            orbit[PAD[0] + dx, 0, dz] = ('minecraft:glowstone',) if corner else ('minecraft:gray_concrete',)
    # Landing: a crown with four groups of emitters
    crown = {(x, 23, z): (TITANIUM,) for x, z in ring}
    for i in signs:
        for turn in (False, True):
            def put(a, y, b, blocks):
                crown[(b, y, a) if turn else (a, y, b)] = blocks
            for y in (22, 24):
                for a in (-1, 0, 1):
                    for b in (7, 8):
                        put(a, y, i * b, (EMITTER,))
            for b in range(3, 7):
                put(0, 23, i * b, LATTICE)
            put(0, 23, i * 2, (EMITTER,))
    return [('anchor_field', field), ('orbit_correction', orbit), ('landing', crown)]


def write_extensions(path):
    """Positions from the controller, for a controller that faces north; grouped by block."""
    taken = {(x, y, z) for x in range(-R, R + 1) for y in range(19) for z in range(-R, R + 1) if block(x, y, z) != '.'}
    rel = lambda p: [p[i] - CONTROLLER[i] for i in range(3)]  # noqa: E731
    out = []
    for name, cells in extensions():
        assert not taken & cells.keys(), (name, sorted(taken & cells.keys()))
        taken |= cells.keys()
        groups = {}
        for pos, blocks in sorted(cells.items(), key=lambda c: (c[0][1], c[0][2], c[0][0])):
            groups.setdefault(blocks, []).append(rel(pos))
        out.append({'name': name, 'groups': [{'blocks': list(b), 'cells': c} for b, c in groups.items()]})
        print(name, {b[0]: len(c) for b, c in groups.items()})
    os.makedirs(os.path.dirname(path), exist_ok=True)
    text = json.dumps({'pad': rel(PAD), 'extensions': out}, separators=(',', ':'))
    with open(path, 'w') as f:
        f.write(text.replace('{"name"', '\n{"name"').replace('{"blocks"', '\n  {"blocks"') + '\n')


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
        # a name of its own: a file of the same name in <game dir>/ldlib2/assets, left by the MBD2 editor, wins over the jar's
        file = f'{NAME}_{"lattice" if block == LATTICE[0] else "lamp"}.predicate.nbt'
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
    write_extensions(os.path.join(REPO, 'mods', 'fab-core', 'src', 'main', 'resources', 'assets', 'fabcore', NAME, 'extensions.json'))


if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else os.path.join(REPO, 'mods', 'fab-core', 'src', 'main', 'mbd2', NAME))
