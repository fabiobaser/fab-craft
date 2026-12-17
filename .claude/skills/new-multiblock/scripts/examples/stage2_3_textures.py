"""Placeholder textures (16 x 16) for the materials of stages 2 and 3 in Fab Core: moulds, the bloomery chain and the
metal-bound planks. Drawn in code so they can be redrawn by hand later.

    python -I stage2_3_textures.py <fab-core resources>/assets/fabcore/textures
"""
import os
import random
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from bbmodel import hexc, png_bytes, shade  # noqa: E402

T = (0, 0, 0, 0)


def blank():
    return [[T] * 16 for _ in range(16)]


def put(px, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        px[y][x] = (*c, 255) if len(c) == 3 else c


def save(px, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(png_bytes(px, 16, 16))


def outline(px, dark):
    """Dark outline around every opaque pixel, like vanilla items."""
    edge = []
    for y in range(16):
        for x in range(16):
            if px[y][x][3] == 0 and any(0 <= x + dx < 16 and 0 <= y + dy < 16 and px[y + dy][x + dx][3]
                                        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                edge.append((x, y))
    for x, y in edge:
        put(px, x, y, dark)


def blob(px, rnd, cx, cy, rx, ry, cols, light, darkc):
    for y in range(16):
        for x in range(16):
            d = ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2
            if d <= 1 + rnd.random() * 0.25:
                c = rnd.choice(cols)
                if y < cy - ry * 0.4 and x < cx:
                    c = light
                elif y > cy + ry * 0.4 or x > cx + rx * 0.5:
                    c = darkc
                put(px, x, y, c)


def pile(name, cols, specks, out):
    """A mound of powder."""
    rnd = random.Random(name)
    px = blank()
    for y in range(7, 15):
        half = (y - 6) * 0.95 + 1
        for x in range(16):
            if abs(x - 7.5) <= half:
                c = rnd.choice(cols)
                if rnd.random() < 0.15:
                    c = rnd.choice(specks)
                if y == 14:
                    c = shade(c, 0.8)
                put(px, x, y, c)
    outline(px, shade(cols[0], 0.45))
    save(px, out)


def lumps(name, cols, light, darkc, out, n=3, specks=None):
    rnd = random.Random(name)
    px = blank()
    spots = [(5, 9, 4, 3), (10, 10, 4, 3.5), (8, 5, 3.5, 3)][:n]
    for cx, cy, rx, ry in spots:
        blob(px, rnd, cx, cy, rx, ry, cols, light, darkc)
    if specks:
        for _ in range(10):
            x, y = rnd.randrange(16), rnd.randrange(16)
            if px[y][x][3]:
                put(px, x, y, rnd.choice(specks))
    outline(px, shade(darkc, 0.6))
    save(px, out)


def mould(name, shape, fired, out):
    clay = [hexc('#c79a6b'), hexc('#bf9163'), hexc('#cda273')] if fired else \
        [hexc('#b8a690'), hexc('#b0a089'), hexc('#bdac96')]
    hole = hexc('#5a3e2a') if fired else hexc('#7a6c5c')
    rnd = random.Random(name)
    px = blank()
    for y in range(3, 14):
        for x in range(1, 15):
            c = rnd.choice(clay)
            if y == 3 or x == 1:
                c = shade(c, 1.12)
            if y == 13 or x == 14:
                c = shade(c, 0.78)
            put(px, x, y, c)
    cells = []
    if shape == 'ingot':
        for y in range(6, 11):
            w = 4 + (y - 6) // 2
            cells += [(x, y) for x in range(8 - w, 8 + w)]
    elif shape == 'plate':
        cells = [(x, y) for y in range(5, 12) for x in range(4, 12)]
    elif shape == 'rod':
        cells = [(x, y) for y in (7, 8) for x in range(3, 13)]
    elif shape == 'gear':
        for y in range(4, 13):
            for x in range(3, 13):
                d = ((x - 7.5) ** 2 + (y - 8) ** 2) ** 0.5
                tooth = (x in (7, 8) or y in (7, 8, 9)) and d < 5.2
                if (2.0 < d < 3.8) or (3.8 <= d < 5.2 and tooth):
                    cells.append((x, y))
    for x, y in cells:
        put(px, x, y, hole)
    for x, y in cells:  # shaded upper edge of the recess
        if (x, y - 1) not in cells:
            put(px, x, y, shade(hole, 0.7))
    outline(px, shade(clay[0], 0.45))
    save(px, out)


def bound_planks(name, band, band_light, band_dark, out):
    rnd = random.Random(name)
    wood = [hexc('#a2824e'), hexc('#9c7c49'), hexc('#a88954')]
    line = hexc('#6e5530')
    px = blank()
    for y in range(16):
        for x in range(16):
            if y % 4 == 3 or (x + 5 * (y // 4)) % 16 == 0:
                c = line
            else:
                c = wood[(y // 4) % 3]
                if rnd.random() < 0.12:
                    c = shade(c, 0.9)
            put(px, x, y, c)
    for y0 in (0, 13):  # metal bands at top and bottom with rivets
        for y in range(y0, y0 + 3):
            for x in range(16):
                c = band_light if y == y0 else band_dark if y == y0 + 2 else band
                if y == y0 + 1 and x % 5 == 2:
                    c = shade(band_light, 1.15)
                put(px, x, y, c)
    for x0 in (0, 15):  # corner straps
        for y in range(16):
            put(px, x0, y, band_dark)
    save(px, out)


def main(tex):
    item = os.path.join(tex, 'item')
    block = os.path.join(tex, 'block')
    for shape in ('ingot', 'plate', 'rod', 'gear'):
        mould(f'{shape}_mould', shape, True, os.path.join(item, f'{shape}_mould.png'))
        mould(f'unfired_{shape}_mould', shape, False, os.path.join(item, f'unfired_{shape}_mould.png'))
    pile('ground_iron_ore', [hexc('#8a6a5a'), hexc('#7e6052'), hexc('#947364')], [hexc('#b06a48'), hexc('#5c4a42')],
         os.path.join(item, 'ground_iron_ore.png'))
    lumps('roasted_iron_ore', [hexc('#6e3020'), hexc('#7a3826'), hexc('#5e2a1c')], hexc('#9a4a30'), hexc('#3a1a12'),
          os.path.join(item, 'roasted_iron_ore.png'), specks=[hexc('#2a2020')])
    lumps('quicklime', [hexc('#eceae2'), hexc('#e2dfd5'), hexc('#f4f2ea')], hexc('#ffffff'), hexc('#bdb9ac'),
          os.path.join(item, 'quicklime.png'))
    lumps('iron_bloom', [hexc('#5a5654'), hexc('#4e4a48'), hexc('#66625e')], hexc('#807a74'), hexc('#34302e'),
          os.path.join(item, 'iron_bloom.png'), n=2, specks=[hexc('#8a4a2a'), hexc('#2a2624'), hexc('#a65a30')])
    lumps('slag', [hexc('#2e3a34'), hexc('#26302b'), hexc('#36443c')], hexc('#5a7062'), hexc('#161c19'),
          os.path.join(item, 'slag.png'), n=2, specks=[hexc('#7a8a6a')])
    bound_planks('copper_bound_planks', hexc('#c56b3f'), hexc('#e2895a'), hexc('#8c4426'),
                 os.path.join(block, 'copper_bound_planks.png'))
    bound_planks('bronze_bound_planks', hexc('#b8823a'), hexc('#d6a256'), hexc('#7c5422'),
                 os.path.join(block, 'bronze_bound_planks.png'))


if __name__ == '__main__':
    main(sys.argv[1])
