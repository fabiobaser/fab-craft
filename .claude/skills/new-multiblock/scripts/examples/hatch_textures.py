"""Mockup of the Fab Core hatches (stage 4 on): one texture per stage, type and direction, drawn on the stage's
casing (16 x 16, like every block of the machines), plus preview sheets. A ring coloured by type around a dark port, and four arrows that point to the
middle for an input and outwards for an output. Drawn by us in the manner of the ports of Mekanism Diesel Generators.

    python -I hatch_textures.py <out dir> [<AE2 jar>]

Writes <out>/textures/<stage>_<type>_<input|output>_hatch.png, <out>/sheet.png (all textures, 8 x) and
<out>/walls.png (a wall of casing with hatches per stage, 4 x) and large previews per stage in <out>/large.

The AE2 hatches (ME Interface, ME Pattern Provider) have no direction. They show the middle of AE2's own block
texture (without its three pixel frame, which both share) on the stage's casing. In the mod their model refers to
AE2's texture, so Fab Core holds no copy of it. With the AE2 jar given, their mockups (and sheets with all types) go to
<out>/ae2, which is left out of version control because they contain AE2's pixels.
"""
import zipfile
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
from bbmodel import hexc, png_bytes, shade  # noqa: E402
import stage4_7_materials as materials  # noqa: E402

STAGES = {stage: materials.CASINGS[stage + '_casing'] for stage in ('riveted_iron', 'steel', 'aluminium', 'titanium')}
TYPES = {  # ring colour per type, after the MBD2 traits of the same kind
    'item': hexc('#c88cff'),  # Item Slot
    'fluid': hexc('#6eebeb'),  # Fluid Tank
    'chemical': hexc('#ffe65a'),  # Mekanism chemical tank
    'energy': hexc('#5adc6e'),  # Forge Energy Storage
    'heat': hexc('#ff8a2a'),  # Mekanism Heat Container
}
TYPES['crude_fluid'] = TYPES['fluid']  # the crude hatches differ by their material (riveted iron), not by colour
TYPES['crude_chemical'] = TYPES['chemical']
TYPES['advanced_item'] = TYPES['item']  # likewise aluminium and titanium
TYPES['high_current_energy'] = TYPES['energy']
AE2 = {  # AE2 type: AE2's block texture whose middle it shows
    'me_interface': 'interface',  # AE2 ME Interface
    'me_pattern_provider': 'pattern_provider',  # AE2 ME Pattern Provider
}
AE2_FRAME = 3  # the frame AE2's interface and pattern provider textures share
PORT = hexc('#26282a')


def casing_pixels(stage, hatch=False):
    """The stage's casing texture, drawn like the casing block itself. For a hatch, the surface keeps only the
    details that fit in the corners, so that the port and the arrows cut none of them; under an AE2 middle
    (hatch='ae2') none."""
    details = {False: 'all', True: 'corners', 'ae2': 'none'}[hatch]
    return [list(r) for r in materials.casing(stage + '_casing', *STAGES[stage], details=details)]


def put(px, x, y, c):
    px[y][x] = (*c, 255)


def arrow(px, side, inward, c):
    """One arrow between the casing's bevel and the port, on one side, three pixels deep with a two pixel tip."""
    widths = (range(5, 11), range(6, 10), range(7, 9))  # base to tip
    if not inward:
        widths = widths[::-1]
    for d, xs in zip((2, 3, 4), widths):
        for a in xs:
            x, y = {'top': (a, d), 'bottom': (a, 15 - d), 'left': (d, a), 'right': (15 - d, a)}[side]
            put(px, x, y, c)


def hatch(stage, kind, inward):
    """A 6 x 6 port in the middle: a seat of the casing's colour, a little darker, a ring of the type's colour and a 2 x 2 opening.
    kind None: the neutral hatch, whose type is not chosen yet: a ring of the casing's own colour and no arrows."""
    ring = TYPES[kind] if kind else shade(STAGES[stage][0], 0.9)
    base = STAGES[stage][0]
    px = casing_pixels(stage, hatch=True)
    for y in range(5, 11):  # the seat: the casing's colour, a little darker
        for x in range(5, 11):
            put(px, x, y, shade(base, 0.72) if x in (5, 10) or y in (5, 10) else PORT)
    for i in range(6, 10):  # the ring, lit from the top left
        put(px, i, 6, ring)
        put(px, 6, i, ring)
        put(px, i, 9, shade(ring, 0.7))
        put(px, 9, i, shade(ring, 0.7))
    put(px, 9, 6, shade(ring, 0.85))
    put(px, 6, 9, shade(ring, 0.85))
    for y in range(7, 9):  # the opening in the middle
        for x in range(7, 9):
            put(px, x, y, shade(PORT, 0.6))
    if kind == 'heat':  # a glow in the opening
        for x, y, f in ((7, 7, 1.0), (8, 7, 0.8), (7, 8, 0.8), (8, 8, 0.6)):
            put(px, x, y, shade(ring, f))
    if kind:
        for side in ('top', 'bottom', 'left', 'right'):
            arrow(px, side, inward, ring)
    return px


def overclocking_hatch(stage):
    """The Overclocking Hatch: no port, but a dark 8 x 8 plate with two chevrons that point up."""
    c = hexc('#ff5f5f')
    px = casing_pixels(stage, hatch=True)
    for y in range(4, 12):
        for x in range(4, 12):
            put(px, x, y, shade(STAGES[stage][0], 0.72) if x in (4, 11) or y in (4, 11) else PORT)
    for top, f in ((5, 1.0), (8, 0.7)):
        for d in range(3):
            put(px, 7 - d, top + d, shade(c, f))
            put(px, 8 + d, top + d, shade(c, f))
    return px


def ae2_middles(jar):
    """The middle of each AE2 texture, without the frame: 10 x 10 pixel rows."""
    sys.path.insert(0, os.path.join(HERE, '..'))
    import pngread  # noqa: E402
    out = {}
    with zipfile.ZipFile(jar) as z:
        for kind, tex in AE2.items():
            w, h, px = pngread.read_bytes(z.read(f'assets/ae2/textures/block/{tex}.png'))
            out[kind] = [row[AE2_FRAME:w - AE2_FRAME] for row in px[AE2_FRAME:h - AE2_FRAME]]
    return out


def ae2_hatch(casing, middle):
    """The stage's casing with AE2's middle set into it, scaled to the casing's size."""
    n = len(casing)
    k = n // 16  # pixels per texel of the AE2 texture
    px = [list(r) for r in casing]
    lo, size = AE2_FRAME * k, len(middle) * k
    for y in range(size):
        for x in range(size):
            px[lo + y][lo + x] = middle[y // k][x // k]
    return px


def scaled_sheet(tiles, cols, scale, gap, bg=(32, 33, 35)):
    """tiles: list of rows of square pixel lists, all of one size (None for an empty cell)."""
    n = len(next(t for row in tiles for t in row if t is not None))
    rows = len(tiles)
    w = cols * n * scale + (cols + 1) * gap
    h = rows * n * scale + (rows + 1) * gap
    img = [[(*bg, 255)] * w for _ in range(h)]
    for r, row in enumerate(tiles):
        for c, t in enumerate(row):
            if t is None:
                continue
            ox, oy = gap + c * (n * scale + gap), gap + r * (n * scale + gap)
            for y in range(n * scale):
                line = img[oy + y]
                src = t[y // scale]
                for x in range(n * scale):
                    line[ox + x] = src[x // scale]
    return img, w, h


def write_png(path, img, w, h):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(png_bytes(img, w, h))


def main(out):
    grid = []
    walls = []
    for stage in STAGES:
        row = []
        for t, ring in TYPES.items():
            for inward in (True, False):
                px = hatch(stage, t, inward)
                name = f"{stage}_{t}_{'input' if inward else 'output'}_hatch"
                write_png(os.path.join(out, 'textures', name + '.png'), px, 16, 16)
                row.append(px)
        grid.append(row)
        c = casing_pixels(stage)
        # a 7 x 3 wall: hatches between casing blocks, as a player might build them
        walls.append([c, row[0], c, row[3], c, row[8], c])
        walls.append([row[4], c, row[6], c, row[1], c, row[9]])
        walls.append([c] * 7)
        walls.append([None] * 7)
    write_png(os.path.join(out, 'sheet.png'), *scaled_sheet(grid, 2 * len(TYPES), 8, 8))
    write_png(os.path.join(out, 'walls.png'), *scaled_sheet(walls[:-1], 7, 4, 0))
    for stage, row in zip(STAGES, grid):  # large: one sheet per stage, inputs on top, outputs below
        write_png(os.path.join(out, 'large', f'{stage}.png'), *scaled_sheet([row[0::2], row[1::2]], len(TYPES), 24, 24))
    for i, stage in enumerate(STAGES):
        write_png(os.path.join(out, 'large', f'{stage}_wall.png'), *scaled_sheet(walls[i * 4:i * 4 + 3], 7, 12, 0))


def main_ae2(out, jar):
    """The AE2 hatches, and sheets of all types per stage, in <out>/ae2."""
    middles = ae2_middles(jar)
    out = os.path.join(out, 'ae2')
    for stage in STAGES:
        c = casing_pixels(stage)
        me = [ae2_hatch(casing_pixels(stage, hatch='ae2'), middles[kind]) for kind in AE2]
        for kind, px in zip(AE2, me):
            write_png(os.path.join(out, 'textures', f'{stage}_{kind}_hatch.png'), px, 16, 16)
        row = [hatch(stage, t, inward) for t in TYPES for inward in (True, False)]
        sheet = [row[0::2] + me[:1], row[1::2] + me[1:]]
        write_png(os.path.join(out, f'{stage}.png'), *scaled_sheet(sheet, len(TYPES) + 1, 24, 24))
        wall = [[c, row[0], c, me[0], c, row[6], c], [row[3], c, me[1], c, row[8], c, row[5]], [c] * 7]
        write_png(os.path.join(out, f'{stage}_wall.png'), *scaled_sheet(wall, 7, 12, 0))


if __name__ == '__main__':
    main(sys.argv[1])
    if len(sys.argv) > 2:
        main_ae2(sys.argv[1], sys.argv[2])
