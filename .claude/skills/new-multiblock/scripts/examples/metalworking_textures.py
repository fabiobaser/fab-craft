"""Placeholder textures of the Metalworking Bench in Fab Core: the copper tools (Hammer, File, Draw Plate), the bench
block and its screen. Drawn in code so they can be redrawn by hand later.

    python -I metalworking_textures.py <fab-core resources>/assets/fabcore/textures
"""
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
from bbmodel import hexc, png_bytes  # noqa: E402

T = (0, 0, 0, 0)
COPPER = hexc('e77c56')
COPPER_LIGHT = hexc('fca27c')
COPPER_DARK = hexc('a8492b')
COPPER_EDGE = hexc('6e2f1c')
WOOD = hexc('9c7a48')
WOOD_LIGHT = hexc('b8945f')
WOOD_DARK = hexc('5e4529')
IRON = hexc('c8c8c8')
IRON_DARK = hexc('6b6b6b')


def canvas(w=16, h=16, fill=T):
    return [[fill] * w for _ in range(h)]


def put(px, x, y, c):
    if 0 <= y < len(px) and 0 <= x < len(px[0]):
        px[y][x] = (*c, 255) if len(c) == 3 else c


def rect(px, x0, y0, x1, y1, c):
    for y in range(y0, y1):
        for x in range(x0, x1):
            put(px, x, y, c)


def save(px, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(png_bytes(px, len(px[0]), len(px)))


def handle(px, x0, y0, length):
    """A wooden handle going down-left from (x0, y0)."""
    for i in range(length):
        put(px, x0 - i, y0 + i, WOOD_LIGHT)
        put(px, x0 - i + 1, y0 + i, WOOD)
        put(px, x0 - i, y0 + i + 1, WOOD_DARK)


def hammer():
    px = canvas()
    handle(px, 9, 6, 8)
    # the head across the top of the handle, at a right angle to it
    for i in range(7):
        x, y = 6 + i, 2 + i
        put(px, x - 1, y, COPPER_EDGE)
        put(px, x, y - 1, COPPER_EDGE)
        put(px, x, y, COPPER_LIGHT)
        put(px, x + 1, y, COPPER)
        put(px, x + 1, y + 1, COPPER_DARK if i not in (0, 6) else COPPER)
        put(px, x + 2, y + 1, COPPER_EDGE)
        put(px, x + 1, y + 2, COPPER_EDGE)
    return px


def file_tool():
    px = canvas()
    handle(px, 5, 10, 5)
    for i in range(9):
        x, y = 6 + i, 9 - i
        put(px, x, y - 1, COPPER_EDGE)
        put(px, x, y, COPPER_LIGHT if i % 2 else COPPER)
        put(px, x + 1, y, COPPER_DARK if i % 2 else COPPER)
        put(px, x + 1, y + 1, COPPER_EDGE)
    return px


def draw_plate():
    px = canvas()
    rect(px, 2, 3, 14, 13, COPPER)
    rect(px, 2, 3, 14, 4, COPPER_LIGHT)
    rect(px, 2, 12, 14, 13, COPPER_DARK)
    for y in range(3, 13):
        put(px, 1, y, COPPER_EDGE)
        put(px, 14, y, COPPER_EDGE)
    rect(px, 2, 2, 14, 3, COPPER_EDGE)
    rect(px, 2, 13, 14, 14, COPPER_EDGE)
    # holes from large to small
    for x, size in ((3, 3), (7, 2), (10, 2), (12, 1)):
        rect(px, x, 7 - size // 2, x + size, 7 - size // 2 + size, COPPER_EDGE)
    return px


def planks(px, y0, y1):
    for y in range(y0, y1):
        for x in range(16):
            c = WOOD_DARK if y % 4 == 3 else (WOOD_LIGHT if (x * 7 + y * 3) % 11 == 0 else WOOD)
            put(px, x, y, c)


def bench_top():
    px = canvas()
    planks(px, 0, 16)
    rect(px, 1, 1, 15, 15, COPPER)
    rect(px, 1, 1, 15, 2, COPPER_LIGHT)
    rect(px, 1, 14, 15, 15, COPPER_DARK)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        put(px, x, y, COPPER_EDGE)
    # a rod and a plate lying on it
    rect(px, 4, 5, 12, 6, IRON)
    rect(px, 4, 6, 12, 7, IRON_DARK)
    rect(px, 6, 9, 11, 12, IRON)
    rect(px, 6, 11, 11, 12, IRON_DARK)
    return px


def bench_side(front=False):
    px = canvas()
    planks(px, 0, 16)
    rect(px, 0, 0, 16, 3, COPPER)
    rect(px, 0, 0, 16, 1, COPPER_LIGHT)
    rect(px, 0, 3, 16, 4, COPPER_EDGE)
    rect(px, 0, 15, 16, 16, WOOD_DARK)
    if front:
        # a vise
        rect(px, 5, 4, 11, 8, IRON)
        rect(px, 5, 7, 11, 8, IRON_DARK)
        rect(px, 7, 8, 9, 12, IRON_DARK)
        rect(px, 4, 11, 12, 12, IRON)
    else:
        rect(px, 2, 8, 14, 9, WOOD_DARK)
    return px


GUI_BG = hexc('c6c6c6')
GUI_LIGHT = hexc('ffffff')
GUI_DARK = hexc('555555')
SLOT = hexc('8b8b8b')
SLOT_DARK = hexc('373737')


def bevel(px, x, y, w, h, outer=True):
    """A raised (outer) or sunken panel like the vanilla screens."""
    top, bottom = (GUI_LIGHT, GUI_DARK) if outer else (SLOT_DARK, GUI_LIGHT)
    rect(px, x, y, x + w, y + h, GUI_BG if outer else SLOT)
    rect(px, x, y, x + w - 1, y + 1, top)
    rect(px, x, y, x + 1, y + h - 1, top)
    rect(px, x + 1, y + h - 1, x + w, y + h, bottom)
    rect(px, x + w - 1, y + 1, x + w, y + h, bottom)


def slot(px, x, y, size=18):
    bevel(px, x, y, size, size, outer=False)


def gui():
    w, h = 176, 176
    px = canvas(256, 256)
    rect(px, 1, 1, w - 1, h - 1, GUI_BG)
    rect(px, 2, 0, w - 2, 1, (0, 0, 0))
    rect(px, 2, h - 1, w - 2, h, (0, 0, 0))
    rect(px, 0, 2, 1, h - 2, (0, 0, 0))
    rect(px, w - 1, 2, w, h - 2, (0, 0, 0))
    for (x, y) in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
        put(px, x, y, (0, 0, 0))
    rect(px, 2, 1, w - 3, 3, GUI_LIGHT)
    rect(px, 1, 2, 3, h - 3, GUI_LIGHT)
    rect(px, 3, h - 3, w - 2, h - 1, GUI_DARK)
    rect(px, w - 3, 3, w - 1, h - 2, GUI_DARK)
    slot(px, 19, 22)  # material
    slot(px, 19, 48)  # tool
    bevel(px, 51, 14, 66, 56, outer=False)  # form list
    bevel(px, 118, 14, 14, 56, outer=False)  # scroll bar
    slot(px, 138, 28, 26)  # result
    for row in range(3):
        for column in range(9):
            slot(px, 7 + column * 18, 93 + row * 18)
    for column in range(9):
        slot(px, 7 + column * 18, 151)
    return px


def empty_tool_slot():
    """The faint hammer shown in the empty tool slot."""
    px = canvas()
    ghost = (*hexc('6f6f6f'), 255)
    for i in range(8):
        put(px, 9 - i, 6 + i, ghost)
    for i in range(7):
        put(px, 6 + i, 7 - i, ghost)
        put(px, 7 + i, 7 - i, ghost)
    return px


def main(textures):
    save(hammer(), os.path.join(textures, 'item', 'hammer.png'))
    save(file_tool(), os.path.join(textures, 'item', 'file.png'))
    save(draw_plate(), os.path.join(textures, 'item', 'draw_plate.png'))
    save(empty_tool_slot(), os.path.join(textures, 'item', 'empty_slot_metalworking_tool.png'))
    save(bench_top(), os.path.join(textures, 'block', 'metalworking_bench_top.png'))
    save(bench_side(), os.path.join(textures, 'block', 'metalworking_bench_side.png'))
    save(bench_side(front=True), os.path.join(textures, 'block', 'metalworking_bench_front.png'))
    save(gui(), os.path.join(textures, 'gui', 'container', 'metalworking_bench.png'))


if __name__ == '__main__':
    main(sys.argv[1])
