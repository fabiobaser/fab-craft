"""The platinum route (DESIGN.md: Ore routes of the unified metals): its materials in Fab Core and its four new
stage 6 machines in the playground instance, built like the other machines of stages 4 to 7 (blocks visible while
formed, ports derived from the recipes), but with patterns of their own instead of boxes, from the mockups in
mods/fab-core/docs/design/platinum-machines.

    python -I platinum_route.py materials <fab-mods repository>
    python -I platinum_route.py controllers <fab-mods repository>
    python -I platinum_route.py machines <instance> <fab-mods repository> [<machine>...]

`materials` writes the item icons, item models, fluid resources and names into Fab Core's resources (the items and
fluids themselves are registered in ModContent and ModFluids). `controllers` writes the four controller models into
mods/fab-core/src/main/mbd2/<name>/ (like controller_models.py). `machines` writes the MBD2 files into the instance and
the block and recipe type names into Fab Core's language file.

Only the recipes of the four new machines are here; the steps of the route in machines that exist (Jaw Crusher, Ball
Mill, Chlorinator, Leaching Plant, Calciner, Vacuum Remelter, Electrolytic Cell) are in stage4_7_machines.py.
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
import ore_chain  # noqa: E402
from component_icons import Icon, Mat, pile  # noqa: E402
from controller_models import Controller, hexc, industrial, panel  # noqa: E402
from mbd2gen import Generator  # noqa: E402
from stage2_3_textures import save as save_png  # noqa: E402
from stage4_7_machines import AIR, CASING, FTB, REFRACTORY, EXHAUST_PORT, f, fe, g, i, r, traits_for  # noqa: E402
from stage4_7_materials import write  # noqa: E402

F = 'fabcore:'

# ================================================================ materials

ITEMS = {
    'pgm_concentrate': 'PGM Concentrate',
    'furnace_matte': 'Furnace Matte',
    'converter_matte': 'Converter Matte',
    'pgm_residue': 'PGM Residue',
    'ammonium_chloride': 'Ammonium Chloride',
    'platinum_salt': 'Platinum Salt',
    'platinum_sponge': 'Platinum Sponge',
}
FLUIDS = {
    'frother': 'Frother',
    'copper_sulfate': 'Copper Sulfate',
    'chloroplatinic_acid': 'Chloroplatinic Acid',
}


def lump(colours, speck, spec=0.35, seed=0):
    """A rough lump of solidified melt: three overlapping spheres with a speckled surface."""
    import random
    rnd = random.Random(seed)
    icon = Icon()
    for cx, cy, rr in ((6.0, 10.0, 4.4), (10.5, 9.5, 4.0), (8.5, 5.5, 3.4)):
        icon.sphere(cx, cy, rr, Mat(rnd.choice(colours), spec, 8))
    for _ in range(14):
        x, y = rnd.randint(3, 13), rnd.randint(3, 13)
        if icon.px[y][x] is not None:
            icon.put(x, y, Mat(speck, 0.8, 12).colour((0, -0.4, 0.9)))
    return icon


def sponge():
    """Platinum sponge: a grey porous lump full of dark pores."""
    import random
    rnd = random.Random(7)
    icon = Icon()
    m = Mat('#b8bcc2', 0.5, 10)
    icon.sphere(8.0, 9.0, 5.6, m, squash=0.8)
    for _ in range(18):
        x, y = rnd.randint(4, 12), rnd.randint(5, 13)
        if icon.px[y][x] is not None:
            icon.darken(x, y, 0.55)
    return icon


def icons():
    return {
        'pgm_concentrate': pile(['#5a5650', '#4e4a45', '#66625b'], '#c9ccd2'),
        'furnace_matte': lump(['#4a3a2c', '#3e3026', '#56443a'], '#c8a050', seed=1),
        'converter_matte': lump(['#5c5a58', '#52504e', '#686562'], '#d8c070', spec=0.55, seed=2),
        'pgm_residue': pile(['#2e2c2a', '#363431', '#262422'], '#a8acb2'),
        'ammonium_chloride': pile(['#f2f2ee', '#e6e6e0', '#fafaf6'], '#ffffff'),
        'platinum_salt': pile(['#f2d23a', '#e6c42c', '#f8de52'], '#fff2a0'),
        'platinum_sponge': sponge(),
    }


def materials(repo):
    res = os.path.join(repo, 'mods', 'fab-core', 'src', 'main', 'resources')
    a = os.path.join(res, 'assets', 'fabcore')
    drawn = icons()
    for n in ITEMS:
        save_png(drawn[n].rgba(), os.path.join(a, 'textures', 'item', f'{n}.png'))
        write(os.path.join(a, 'models', 'item', f'{n}.json'),
              {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'fabcore:item/{n}'}})
    for n in FLUIDS:
        write(os.path.join(a, 'blockstates', f'{n}.json'), {'variants': {'': {'model': f'fabcore:block/{n}'}}})
        write(os.path.join(a, 'models', 'block', f'{n}.json'),
              {'textures': {'particle': 'minecraft:block/water_still'}})
        write(os.path.join(a, 'models', 'item', f'{n}_bucket.json'),
              {'loader': 'neoforge:fluid_container', 'parent': 'neoforge:item/bucket', 'fluid': f'fabcore:{n}'})
    names = {f'item.fabcore.{k}': v for k, v in ITEMS.items()}
    for k, v in FLUIDS.items():
        names.update({f'fluid_type.fabcore.{k}': v, f'block.fabcore.{k}': v, f'item.fabcore.{k}_bucket': f'{v} Bucket'})
    update_lang(repo, names)


def update_lang(repo, names):
    """Adds keys to Fab Core's language file, read right before writing (other work may change it too)."""
    path = os.path.join(repo, 'mods', 'fab-core', 'src', 'main', 'resources', 'assets', 'fabcore', 'lang',
                        'en_us.json')
    with open(path, encoding='utf-8') as fh:
        lang = json.load(fh)
    lang.update(names)
    with open(path, 'w', encoding='utf-8', newline='\n') as fh:
        json.dump(lang, fh, indent=2, ensure_ascii=False)
        fh.write('\n')


# ================================================================ machines

ALU, STEEL, TI = CASING[6], CASING[5], CASING[7]
SULFURIC_ACID, OXYGEN, STEAM = 'mekanism:sulfuric_acid', 'mekanism:oxygen', 'mekanism:steam'
KEY = {'A': ALU, 'S': STEEL, 'T': TI, 'R': REFRACTORY, 'E': EXHAUST_PORT, 'C': 'C', '.': 'any',
       'F': 'minecraft:snow_block',  # the froth on the cells
       'L': 'minecraft:waxed_cut_copper_slab',  # the froth launder
       'G': f'{FTB}:graphite_block',  # the electrodes
       'M': 'minecraft:magma_block'}  # the glowing mouth of the converter


def layers_from(text):
    """Layers from a block of text: layers bottom first, separated by blank lines; each layer's rows front (z = 0,
    north) first, each row west to east."""
    return [[row.strip() for row in block.strip().splitlines()] for block in text.strip().split('\n\n')]


def spec(name, title, layers, recipes, hatch_also=(), light=0):
    """A machine like stage4_7_machines.machine, with its own pattern. Aluminium Casing (stage 6) takes hatches, and
    the blocks in hatch_also too."""
    used = {KEY[ch] for layer in layers for row in layer for ch in row}
    return dict(name=name, title=title, stage=6, layers=layers, key=KEY, recipes=recipes, traits=traits_for(recipes),
                sound='metal', light=light, visible=True,
                connected=tuple(c for c in (ALU, STEEL, TI) if c in used),
                hatches={'stage': 'aluminium', 'casing': ALU, 'also': tuple(hatch_also)})


FLOTATION_CELL = layers_from('''
AAACAAA
AAAAAAA
AAAAAAA
AAAAAAA
AAAAAAA

LLLLLLL
AAAAAAA
A.A.A.A
A.A.A.A
AAAAAAA

.......
AFAFAFA
AFAFAFA
AFAFAFA
AAAAAAA

.......
.......
.S.S.S.
.......
.......
''')

MATTE_SMELTER = layers_from('''
RRRRCRRRR
RRRRRRRRR
RRRRRRRRR
RRRRRRRRR
RRRRRRRRR

RRRRRRRRR
R.......R
R.......R
R.......R
RRRRRRRRR

AAAAAAAAA
AAAAAAAAA
AAAAAAAAA
AAAAAAAAA
AAAAAAAAA
''' + '\n'.join('''
.........
.........
..G.G.G..
.........
.........
''' for _ in range(3)))

PEIRCE_SMITH_CONVERTER = layers_from('''
AAACAAA
AAAAAAA
AAAAAAA
AAAAAAA
AAAAAAA

.A...A.
SSSSSSS
SSSSSSS
SSSSSSS
.A...A.
''' + '\n'.join('''
SSSSSSS
S.....S
S.....S
S.....S
SSSSSSS
''' for _ in range(3)) + '''

.......
SSSSSSS
SSSMSSS
SSSSSSS
.......

.......
.......
.......
.......
.......

.......
..AAA..
..AEA..
..AAA..
.......
''')

PRESSURE_LEACH_VESSEL = layers_from('''
AAAACAAAA
AAAAAAAAA
AAAAAAAAA
AAAAAAAAA
AAAAAAAAA

.A..A..A.
.TTTTTTT.
.TTTTTTT.
.TTTTTTT.
.A..A..A.
''' + '\n'.join('''
.TTTTTTT.
T.......T
T.......T
T.......T
.TTTTTTT.
''' for _ in range(3)) + '''

.........
.TTTTTTT.
.TTTTTTT.
.TTTTTTT.
.........

.........
.........
..S.S.S..
.........
.........
''')

MACHINES = [
    # step 3: the froth carries the PGM Concentrate away; the sand stays behind as tailings
    spec('flotation_cell', 'Flotation Cell', FLOTATION_CELL, [
        r('platinum_dirty_dust', 200, [i(f'{FTB}:platinum_dirty_dust', 4), f('minecraft:water', 1000),
                                       f(F + 'frother', 50), AIR(200), fe(1024)],
          [i(F + 'pgm_concentrate'), i('minecraft:sand', 2)]),
        *ore_chain.flotation_cell(),
    ]),
    # step 4: an electric furnace; the Refractory Bricks take hatches too, the roof is the only casing
    spec('matte_smelter', 'Matte Smelter', MATTE_SMELTER, [
        r('pgm_concentrate', 300, [i(F + 'pgm_concentrate', 2), i(F + 'quicklime'), fe(6144)],
          [i(F + 'furnace_matte'), i(F + 'slag')]),
    ], hatch_also=(REFRACTORY,), light=15),
    # step 5: air blown through the matte burns iron and sulfur away
    spec('peirce_smith_converter', 'Peirce-Smith Converter', PEIRCE_SMITH_CONVERTER, [
        r('furnace_matte', 300, [i(F + 'furnace_matte'), AIR(1000), fe(2048)],
          [i(F + 'converter_matte'), g('mekanism:sulfur_dioxide', 500)]),
    ], light=12),
    # step 6: the base metals go into solution under heat and pressure; the platinum metals stay behind
    spec('pressure_leach_vessel', 'Pressure Leach Vessel', PRESSURE_LEACH_VESSEL, [
        r('converter_matte', 400, [i(F + 'converter_matte'), g(SULFURIC_ACID, 250), g(OXYGEN, 100), g(STEAM, 250),
                                   fe(2048)],
          [i(F + 'pgm_residue'), f(F + 'copper_sulfate', 250)]),
        *ore_chain.pressure_leach_vessel(),
    ], hatch_also=(TI,)),
]


def machines(instance, repo, only):
    gen = Generator(instance)
    with open(os.path.join(repo, 'mods', 'fab-core', 'src', 'main', 'resources', 'assets', 'fabcore',
                           'sounds.json'), encoding='utf-8') as fh:
        sounds = json.load(fh)
    names = {}
    for m in MACHINES:
        if only and m['name'] not in only:
            continue
        n = m['name']
        if f'machine.{n}' in sounds:
            m = dict(m, machine_sound=f'fabcore:machine.{n}')
        gen.machine(m)
        names[f'block.fabcore.{n}'] = m['title']
        names[f'recipe_type.fabcore.{n}'] = m['title']
    update_lang(repo, names)
    for p in gen.written:
        print(os.path.relpath(p, instance))


# ================================================================ controllers

def alu(c):
    panel(c, 'alu', '#eef1f4', '#c9cfd6', '#aab1ba', '#7f868f', w=16, h=16)


def flotation_cell():
    """A flotation cell in section: grey slurry below, white froth with bubbles rising above it and running over the
    lip into a copper launder; the agitator shaft comes down from a motor at the top."""
    c = Controller('flotation_cell', 150)
    industrial(c, 6)
    alu(c)
    c.noise('slurry', 10, 5, ['#5a5650', '#524e48', '#625e57'], 0.1, ['#8a8680'])

    def froth(x, y):
        if (x * 7 + y * 3) % 5 == 0:
            return hexc('#ffffff')
        return hexc('#e4dfcc') if (x + y) % 3 else hexc('#d4ceb8')
    c.paint('froth', 12, 4, froth)
    c.noise('copper', 16, 2, ['#c56b3f', '#b8603a', '#d07848'])
    c.noise('shaft', 4, 10, ['#8a9098', '#7e848c'])
    c.noise('motor', 6, 3, ['#3a3d42', '#34373b'])
    c.paint('band', 6, 2, lambda x, y: hexc('#d68a1e'))
    c.f('wall_left', 2, 2.5, 3, 11, 1.4, 'alu')
    c.f('wall_right', 13, 2.5, 14, 11, 1.4, 'alu')
    c.f('bottom', 2, 2, 14, 2.5, 1.4, 'alu')
    c.f('slurry', 3, 2.5, 13, 6.5, 0.8, 'slurry')
    c.f('froth', 3, 6.5, 13, 10, 1.0, 'froth')
    c.f('spill', 1, 7, 3, 10.5, 1.2, 'froth')
    c.f('launder', 0.5, 5.5, 3.5, 7, 1.6, 'copper')
    c.f('shaft', 7.4, 4, 8.6, 13, 1.2, 'shaft')
    c.f('impeller', 6, 3.5, 10, 4.5, 1.3, 'shaft')
    c.f('motor', 5, 12.5, 11, 15, 1.6, 'motor')
    c.f('motor_band', 5, 13.4, 11, 14.2, 1.8, 'band')
    return c


def matte_smelter():
    """Three graphite electrodes come down through the roof into the bath: dark slag over glowing matte, arcs at the
    tips."""
    c = Controller('matte_smelter', 151)
    industrial(c, 6)
    alu(c)
    c.grad('matte', 12, 3, ('#fff0b0', '#ffc040', '#ff8a1a'))
    c.noise('slag', 12, 2, ['#3a2a22', '#30241e', '#46342a'], 0.2, ['#ff8a1a'])
    c.paint('graphite', 2, 9, lambda x, y: hexc('#3a3c40') if x == 0 else hexc('#4a4c52'))
    c.paint('arc', 2, 2, lambda x, y: hexc('#e8f4ff'))
    c.noise('brick', 14, 10, ['#c9a77c', '#bf9b6f'])
    c.f('roof', 1.5, 12, 14.5, 13.2, 1.4, 'alu')
    c.f('wall_left', 1.5, 2, 2.5, 12, 1.2, 'brick')
    c.f('wall_right', 13.5, 2, 14.5, 12, 1.2, 'brick')
    c.f('hearth', 1.5, 1, 14.5, 2, 1.2, 'brick')
    c.f('matte', 2.5, 2, 13.5, 5, 0.8, 'matte', glow=15)
    c.f('slag', 2.5, 5, 13.5, 7, 0.9, 'slag', glow=6)
    for k, u in enumerate((4, 7, 10)):
        c.f(f'electrode_{k}', u, 7.5, u + 2, 16, 1.6, 'graphite')
        c.f(f'arc_{k}', u, 7, u + 2, 7.5, 1.7, 'arc', glow=15)
    return c


def peirce_smith_converter():
    """The lying drum, tilted to pour: its glowing mouth turned to the side, a stream of matte running into a ladle."""
    c = Controller('peirce_smith_converter', 152)
    industrial(c, 6)
    c.paint('drum', 12, 8, lambda x, y: hexc('#9aa0a8') if y in (0, 7) else hexc('#b3b9c1') if x % 4 else hexc('#8a9098'))
    c.grad('melt', 2, 6, ('#fff0b0', '#ffc040', '#ff8a1a'))
    c.noise('ladle', 6, 3, ['#3a3d42', '#34373b'])
    c.noise('stand', 2, 5, ['#7f868f', '#747b84'])
    c.f('drum', 2, 7, 14, 13, 1.6, 'drum', rot=-22.5, pivot=(8, 10))
    c.f('mouth', 11.5, 11, 13.5, 13, 1.8, 'melt', glow=15, rot=-22.5, pivot=(8, 10))
    c.f('stream', 11.6, 3.5, 12.4, 9, 1.2, 'melt', glow=15)
    c.f('ladle', 9, 1, 15, 3.5, 1.6, 'ladle')
    c.f('stand_left', 3, 1, 5, 6, 1.4, 'stand')
    c.f('stand_right', 6, 1, 8, 6, 1.4, 'stand')
    return c


def pressure_leach_vessel():
    """A lying titanium vessel with rounded ends, three agitator drives on top and a pressure gauge."""
    c = Controller('pressure_leach_vessel', 153)
    industrial(c, 6)
    alu(c)
    c.paint('ti', 14, 6, lambda x, y: hexc('#a3afbd') if y == 0 else hexc('#4b5563') if y == 5 else hexc('#7f8c9c'))
    c.noise('drive', 2, 3, ['#3a3d42', '#34373b'])
    c.paint('band', 2, 2, lambda x, y: hexc('#d68a1e'))
    c.paint('gauge', 3, 3, lambda x, y: hexc('#cf443f') if (x, y) == (1, 1) else hexc('#eceae2'))
    c.f('body', 2.5, 4, 13.5, 10, 1.4, 'ti')
    c.f('end_left', 1, 5, 2.5, 9, 1.4, 'ti')
    c.f('end_right', 13.5, 5, 15, 9, 1.4, 'ti')
    for k, u in enumerate((4, 7, 10)):
        c.f(f'drive_{k}', u, 10, u + 2, 13, 1.6, 'drive')
        c.f(f'drive_band_{k}', u, 11.5, u + 2, 12.2, 1.8, 'band')
    c.f('gauge', 6.5, 5.5, 9.5, 8.5, 1.8, 'gauge')
    c.f('saddle_left', 3.5, 2, 5.5, 4, 1.2, 'alu')
    c.f('saddle_right', 10.5, 2, 12.5, 4, 1.2, 'alu')
    return c


CONTROLLERS = {fn.__name__: fn for fn in (flotation_cell, matte_smelter, peirce_smith_converter, pressure_leach_vessel)}


def controllers(repo, only=()):
    out = os.path.join(repo, 'mods', 'fab-core', 'src', 'main', 'mbd2')
    for n in only or CONTROLLERS:
        print(n, CONTROLLERS[n]().save(os.path.join(out, n)), 'elements')


if __name__ == '__main__':
    cmd, args = sys.argv[1], sys.argv[2:]
    if cmd == 'materials':
        materials(args[0])
    elif cmd == 'controllers':
        controllers(args[0], args[1:])
    elif cmd == 'machines':
        machines(args[0], args[1], args[2:])
    else:
        sys.exit(__doc__)
