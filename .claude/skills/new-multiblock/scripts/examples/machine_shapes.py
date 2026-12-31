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
    'H': 'ftbmaterials:graphite_block',  # electrodes
    'A': 'air',  # must stay empty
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
    # a brick firebox with iron doors, the shell strapped by girders at its corners; its fourth layer is built 1 to 4 times
    ('boiler', 4, '''
FFCFF
FFFFF
FFFFF
FFFFF
FFFFF

FXFXF
FAAAF
FAAAF
FAAAF
FFFFF

PXXXP
XAAAX
XAAAX
XAAAX
PXXXP

PXXXP
XAAAX
XAAAX
XAAAX
PXXXP

.XXX.
XXXXX
XXEXX
XXXXX
.XXX.'''),
    # a beam engine: the air cylinder, the beam on its post and the steam cylinder
    ('blowing_engine', 4, '''
XXXCXXX
XXXXXXX
XXXXXXX

.X.....
XXXP.I.
.X.....

.X.....
XXXP.I.
.X.....

.......
.P.P.P.
.......

.......
.XXXXX.
.......'''),
    # copper field magnets under an iron yoke, the shaft and the steam engine
    ('jumbo_dynamo', 4, '''
XXXCXXX
XXXXXXX
XXXXXXX

KKK..XX
IIIIIXX
KKK..XX

KKK..XX
.....XX
KKK..XX

XXX....
XXX..X.
XXX....'''),
    # a row of brick ovens with iron doors, the chimney on top
    ('coking_oven', 4, '''
FFCFF
FFFFF
FFFFF

FXFXF
F...F
FFFFF

FFFFF
FFFFF
FFFFF

.....
.FEF.
.....'''),
    # an open mouth between two flywheels
    ('jaw_crusher', 4, '''
XXCXX
XXXXX
XXXXX

.XXX.
IX.XI
.XXX.

IXXXI
IX.XI
IXXXI

.XXX.
IX.XI
.XXX.'''),
    # the bed of the strand between two drums, under the ignition hood
    ('sinter_plant', 4, '''
XXCXX
XXXXX
XXXXX

X...X
IFFFI
X...X

.XXX.
.XEX.
.XXX.'''),
    # a frame with the anvil and the hammer in it
    ('steam_hammer', 4, '''
XXCXX
XXXXX
XXXXX

X...X
X.I.X
X...X

.....
X...X
.....

.....
X.I.X
.....

.....
XXXXX
.....

.....
..X..
.....'''),
    # two rolls side by side in a frame
    ('rubber_mixing_mill', 4, '''
XXCXX
XXXXX
XXXXX

XIIIX
X...X
XIIIX

.....
X...X
.....'''),
    # a lying vessel with bands
    ('vulcanizer', 4, '''
.XCX.
XXXXX
.XXX.

XIXIX
X...X
XIXIX

.....
XIXIX
.....'''),
    # two stirred tanks with sight glasses, a bridge between their motors
    ('leaching_plant', 5, '''
XXXCXXX
XXXXXXX
XXXXXXX

.G...G.
X.X.X.X
.X...X.

.G...G.
X.X.X.X
.X...X.

.X...X.
XIXXXIX
.X...X.'''),
    # a rotary kiln, tilted, with riding rings; the burner glows at its low end
    ('calciner', 5, '''
XXXCXXX
XXXXXXX
XXXXXXX

.......
XFFI.X.
.......

XFFI...
M...FIF
XFFI...

....FIF
XFFI..X
....FIF

.......
....FIF
.......'''),
    # a vessel on posts, with windows and the motor of the stirrer
    ('chemical_reactor', 5, '''
XCX
XXX
XXX

P.P
.X.
P.P

XXX
X.X
XXX

XGX
G.G
XXX

XXX
XXX
XXX

...
.I.
...'''),
    # graphite anodes hang from a busbar into the glowing bath
    ('electrolytic_cell', 5, '''
XXXCXXX
XXXXXXX
XXXXXXX

XXXXXXX
XMMMMMX
XXXXXXX

.......
XH.H.HX
.......

.......
XLLLLLX
.......'''),
    # the ram, the frame of the die and the run-out
    ('extrusion_press', 5, '''
XXXCXXX
XXXXXXX
XXXXXXX

XX..X..
XXIIXII
XX..X..

XX..X..
XXBBX..
XX..X..'''),
    # bare wire on one reel, the coating head, the finished cable on the other
    ('cable_coater', 5, '''
XXXCXXX
XXXXXXX
XXXXXXX

P.....P
K.XXX.I
P.....P

P.....P
K..X..I
P.....P'''),
    # a glass cabin with a robot arm
    ('assembler', 5, '''
XXCXX
XXXXX
XXXXX
XXXXX

XGGGX
G...G
G.I.G
XXXXX

XGGGX
G.I.G
G.I.G
XXXXX

XXXXX
XGGGX
XGGGX
XXXXX'''),
    # a belt that runs from the hopper through a copper magnet
    ('magnet_separator', 6, '''
XXCXX
XXXXX
XXXXX

..K.X
IIIIX
..K.X

..K.X
..K.X
..K.X

....X
....X
....X'''),
    # a long brick furnace with three electrodes in a row
    ('slag_furnace', 6, '''
FFCFF
FFFFF
FFFFF

FFFFF
F...F
FFFFF

XXXXX
XXXXX
XXXXX

.....
H.H.H
.....

.....
LLLLL
.....'''),
    # a hot column with a sight glass, and the condenser beside it
    ('chlorinator', 6, '''
XXCXX
XXXXX
XXXXX

.F...
F.F.B
.F...

.G...
X.X.B
.X...

.X...
X.X.B
.X...

.X...
XXXXB
.X...

.....
.X...
.....'''),
    # a retort in a round brick furnace, its lid on top
    ('kroll_reactor', 6, '''
.XCX.
XXXXX
XXXXX
XXXXX
.XXX.

.FMF.
F...F
M...M
F...F
.FFF.

.FFF.
F...F
F...F
F...F
.FFF.

.XXX.
XXXXX
XXXXX
XXXXX
.XXX.

.....
..B..
.BBB.
..B..
.....'''),
    # a copper crucible below the vacuum chamber, the electrode drive on top
    ('vacuum_remelter', 6, '''
XCX
XXX
XXX

XKX
K.K
XKX

XKX
K.K
XKX

XXX
XXX
XXX

.G.
X.X
.X.

.X.
XXX
.X.

...
.I.
...'''),
    # three roll stands in a row
    ('rolling_mill', 6, '''
XXXCXXX
XXXXXXX
XXXXXXX

.X.X.X.
.I.I.I.
.X.X.X.

.X.X.X.
.I.I.I.
.X.X.X.

.X.X.X.
.X.X.X.
.X.X.X.'''),
    # a loop reactor: tall pipes joined at the top
    ('polymerization_reactor', 6, '''
XXCXX
XXXXX
XXXXX

.....
B.X.B
.....

.....
X.X.X
.....

.....
X.X.X
.....

.....
X.X.X
.....

.....
BBBBB
.....'''),
    # a round furnace with three electrodes around the exhaust port
    ('arc_furnace', 6, '''
.FCF.
FFFFF
FFFFF
FFFFF
.FFF.

.FMF.
F...F
F...F
F...F
.FFF.

.XXX.
XXXXX
XXXXX
XXXXX
.XXX.

.....
.H.H.
..E..
..H..
.....

.....
.H.H.
.....
..H..
.....'''),
    # a slim pressure tower of forged rings between flanges
    ('haber_bosch_converter', 6, '''
XCX
XXX
XXX

.B.
B.B
.B.

.B.
B.B
.B.

XXX
XXX
XXX

.B.
B.B
.B.

.B.
B.B
.B.

XXX
XXX
XXX

...
.X.
...'''),
    # a brick firebox with glowing burners, the convection part and the stack on top
    ('steam_cracker', 6, '''
FFCFF
FFFFF
FFFFF

FMFMF
F...F
FFFFF

XXXXX
XX.XX
XXXXX

.XXX.
.X.X.
.XXX.

.XXX.
.X.X.
.XXX.

.....
.XEX.
.....'''),
    # a kettle with a glass band, and its dosing tank
    ('resin_reactor', 7, '''
XXCXX
XXXXX
XXXXX

XXX..
X.X.B
XXX..

GGG..
G.G.B
XXX..

XXX..
XXXXB
XXX..

.....
.I...
.....'''),
    # a tunnel with glowing windows, a spool of fibre at each end
    ('carbon_oven', 7, '''
XXXCXXX
XXXXXXX
XXXXXXX

.XXXXX.
I.....I
.XXXXX.

.XMXMX.
IXXXXXI
.XXXXX.

.......
.XXXXX.
.......'''),
    # a wide vessel with a round door of steel at the front
    ('autoclave', 7, '''
.XCX.
.XXX.
.XXX.
.XXX.

XBBBX
X...X
X...X
XBBBX

XBGBX
X...X
X...X
XBBBX

XBBBX
X...X
X...X
XBBBX

.XXX.
.XXX.
.XXX.
.XXX.'''),
    # a glass bell with the silicon rod, the power feed on top
    ('siemens_reactor', 7, '''
XCX
XXX
XXX

XXX
XXX
XXX

.G.
GQG
.G.

.G.
GQG
.G.

.G.
GQG
.G.

XXX
XXX
XXX

...
.K.
...'''),
    # a window on the silicon boule and the saw
    ('wafer_saw', 7, '''
XXCXX
XXXXX
XXXXX

XGGGX
XQQIX
XXXXX

XGGGX
XGGGX
XXXXX'''),
    # a round lapping plate with the arm above it
    ('lapping_machine', 7, '''
.XCX.
XXXXX
XXXXX
XXXXX
.XXX.

.....
.III.
.III.
.III.
..X..

.....
.....
..X..
..X..
..X..'''),
    # a glowing tube behind glass, gas valves on top
    ('oxidation_furnace', 7, '''
XXXCXXX
XXXXXXX
XXXXXXX

XGGGGGX
XMMMMMX
XXXXXXX

XXXXXXX
XXXXXXX
XXXXXXX

.......
..I.I..
.......'''),
    # a chuck under yellow glass, the resist tank on top
    ('spin_coater', 7, '''
XCX
XXX
XXX

XXX
XIX
XXX

YYY
Y.Y
YYY

.X.
XXX
.X.

...
.B.
...'''),
    # open baths under a hood
    ('wet_bench', 7, '''
XXXCXXX
XXXXXXX
XXXXXXX

XXXXXXX
XGXGXGX
XXXXXXX

.......
P.....P
XXXXXXX

.......
XXXXXXX
XXXXXXX'''),
    # the beam line: source, copper magnet, beam tube and the chamber for the wafers
    ('ion_implanter', 7, '''
XXXCXXX
XXXXXXX
XXXXXXX
XXXXXXX

XXX....
XXXBBKK
XXX..KK
.....XX

XGX....
X.XBBKK
XXX..KK
.....XX

XXX....
XXX....
XXX....
.....XX'''),
    # a round vacuum chamber with windows, the magnetron on top
    ('sputter_chamber', 7, '''
.XCX.
XXXXX
XXXXX
XXXXX
.XXX.

.XXX.
X...X
X...X
X...X
.XXX.

.GGG.
X...X
G...G
X...X
.XXX.

.XXX.
XXXXX
XXXXX
XXXXX
.XXX.

.....
..K..
.KKK.
..K..
.....'''),
    # a belt through three stations, under glass
    ('packaging_line', 7, '''
XXXCXXX
XXXXXXX
XXXXXXX

X..X..X
IIIIIII
X..X..X

X..X..X
XGGXGGX
X..X..X'''),
)}

# what a machine needs besides its shape, as mbd2gen takes it
REPEAT = {'boiler': (3, 1, 4)}
HATCHES_ALSO = {'coking_oven': (PALETTE['F'],)}  # hardly any casing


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
                                     hatches={'stage': None, 'casing': CASING[stage],
                                              'also': HATCHES_ALSO.get(name, ())},
                                     repeat=REPEAT.get(name)))
        nbtio.save(path, mb)
        print(name, 'x'.join(map(str, (len(layers[0][0]), len(layers), len(layers[0])))))


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2:])
