"""The shapes of the machines from stage 4 on that are not plain boxes, in Fab Core's block palette
(mods/fab-core/docs/decisions/multiblocks.md: Block palette). stage4_7_machines.machine takes its pattern from here.

    python -I machine_shapes.py <instance or modpack/overrides> [<machine>...]

puts the shapes into existing .mb files and changes nothing else in them (traits, UI, sounds and recipes stay).

Layers bottom first, separated by blank lines; rows front (north) first, each row west to east. 'X' the casing of the
stage, 'C' the controller, 'E' the Exhaust Port, '.' any block, also air: open cells and the hidden inside."""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))

CASING = {4: 'fabcore:riveted_iron_casing', 5: 'fabcore:steel_casing', 6: 'fabcore:aluminium_casing',
          7: 'fabcore:titanium_casing'}
STEEL = CASING[5]
# the palette: each block has one meaning. A list takes any state of any of the blocks; the first is the one shown.
# Create is optional for Fab Core, so its blocks have a vanilla block beside them.
PALETTE = {
    'F': 'fabcore:refractory_bricks',  # heat
    'M': 'minecraft:magma_block',  # visible glow, only from stage 5 on
    'K': tuple(f'minecraft:{wax}{age}' for wax in ('', 'waxed_')  # electricity
               for age in ('copper_block', 'exposed_copper', 'weathered_copper', 'oxidized_copper')),
    'L': 'minecraft:waxed_cut_copper_slab',  # busbars
    'I': ['create:industrial_iron_block', 'minecraft:iron_block'],  # motors, gears, compressors
    'B': 'ftbmaterials:steel_block',  # drums, pressure vessels
    'N': 'minecraft:blue_ice',  # cold
    'G': 'minecraft:glass',  # windows
    'Y': 'minecraft:yellow_stained_glass',  # windows of the lithography only
    'Q': 'minecraft:smooth_quartz',  # the silicon crystal
    'P': ['create:metal_girder', 'minecraft:iron_bars'],  # posts
    'S': STEEL,  # a second column or vessel in a machine of a later stage
    'E': 'fabcore:exhaust_port',
}


def layers_from(text):
    return [[row.strip() for row in block.strip().splitlines()] for block in text.strip().split('\n\n')]


SHAPES = {name: (stage, layers_from(text)) for name, stage, text in (
    # a pear of bricks that hangs between two bearing blocks, its open mouth below the exhaust hood
    ('bessemer_converter', 4, '''
XXCXX
XXXXX
XXXXX

.....
X.F.X
.....

..F..
XF.FX
..F..

.FFF.
IF.FI
.FFF.

.XXX.
.X.X.
.XXX.

.....
.F.F.
.....

.....
.XEX.
.....'''),
    # a wide hearth, the ring of the blast main, a slim shaft and the charging platform on posts
    ('blast_furnace', 4, '''
FFCFF
FFFFF
FFFFF
FFFFF
FFFFF

.FFF.
F...F
F...F
F...F
.FFF.

.XXX.
XFFFX
XF.FX
XFFFX
.XXX.

P...P
.FFF.
.F.F.
.FFF.
P...P

P...P
.FFF.
.F.F.
.FFF.
P...P

XXXXX
XFFFX
XF.FX
XFFFX
XXXXX

.....
..F..
.F.F.
..F..
.....

.....
..X..
.XEX.
..X..
.....'''),
    # a drum with a gear ring at each end, between two bearing blocks
    ('ball_mill', 5, '''
XXXCXXX
XXXXXXX
XXXXXXX

X.....X
XIBBBIX
X.....X

.IBBBI.
X.....X
.IBBBI.

.......
XIBBBIX
.......'''),
    # cells of glass between copper electrodes, a busbar on top
    ('electrolyzer', 5, '''
XXXCXXX
XXXXXXX
XXXXXXX

XGKGKGX
XGKGKGX
XGKGKGX

XGKGKGX
XGKGKGX
XGKGKGX

X.....X
XLLLLLX
X.....X'''),
    # a tall column with two cold bands, a second one of steel beside it and the compressor at its foot
    ('air_separator', 6, '''
XXCXX
XXXXX
XXXXX

II.X.
IIX.X
II.X.

...N.
.SN.N
...N.

...X.
.SX.X
...X.

...X.
.SX.X
...X.

...N.
.SN.N
...N.

...X.
.SX.X
...X.

.....
.SSX.
.....'''),
    # the hot chamber with windows, and the tower in which the crystal hangs behind glass
    ('crystal_puller', 7, '''
XCX
XXX
XXX

XGX
GMG
XXX

XXX
XXX
XXX

.G.
XQX
.X.

.G.
XQX
.X.

.G.
XQX
.X.

XXX
XXX
XXX

...
.X.
...'''),
    # the yellow-lit exposure room with the lens column, the light source on top of the tower at its side
    ('lithography_stepper', 7, '''
XXXCXXX
XXXXXXX
XXXXXXX
XXXXXXX
XXXXXXX

XYYYYXX
Y.....X
Y.II..X
Y.....X
XXXXXXX

XYYYYXX
Y.....X
Y.II..X
Y.....X
XXXXXXX

XXXXXXX
XXXXXXX
XXXXXXX
XXXXXXX
XXXXXXX

.....II
.XXX.II
.XXXXII
.XXX.II
.....II'''),
)}


def key(name):
    """The pattern key of a shape, as mbd2gen takes it."""
    return {'X': CASING[SHAPES[name][0]], 'C': 'C', '.': 'any', **PALETTE}


def connected(name):
    """The casings with connected textures in it."""
    used = {key(name)[ch] for layer in SHAPES[name][1] for row in layer for ch in row if isinstance(key(name)[ch], str)}
    return tuple(c for c in CASING.values() if c in used)


def main(target, only):
    import nbtio
    from mbd2gen import Generator
    gen = Generator(target)
    for name, (stage, layers) in SHAPES.items():
        if only and name not in only:
            continue
        path = os.path.join(target, 'ldlib2', 'assets', 'mbd2', 'multiblock', f'{name}.mb')
        mb = nbtio.load(path)
        gen.pattern(mb['data'], dict(name=name, layers=layers, key=key(name), visible=True, connected=connected(name),
                                     hatches={'stage': None, 'casing': CASING[stage]}))
        nbtio.save(path, mb)
        print(name, 'x'.join(map(str, (len(layers[0][0]), len(layers), len(layers[0])))))


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2:])
