"""Draws textures/gui/machine.png, the sprites of the machine screens (used by assets/fabcore/lss/machine.lss).

Run it in mods/fab-core: python docs/design/machine-ui/make_textures.py (needs Pillow). It prints where each sprite is.
"""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).parents[3] / 'src/main/resources/assets/fabcore/textures/gui/machine.png'
OUTLINE, METAL_LIGHT, METAL, PANEL, HEADER, LINE = '141418', '5c5c64', '4c4850', '2c2c30', '202024', '3c3840'
INNER, EDGE, INNER_TOP, BEVEL = '141418', '080c0c', '202024', '4c4f5f'
ITEM, FLUID, CHEMICAL, FUEL, OTHER = '9b5de5', '36c3d3', 'e3c63a', 'db7a1d', '8d8f98'

image = Image.new('RGBA', (256, 128))


def rect(x, y, w, h, color, alpha=255):
    rgb = tuple(int(color[i:i + 2], 16) for i in (0, 2, 4))
    if w > 0 and h > 0:
        image.paste(rgb + (alpha,), (x, y, x + w, y + h))


def bolt(x, y):
    rect(x - 1, y - 1, 6, 6, OUTLINE)
    rect(x, y, 4, 4, METAL)
    rect(x, y, 3, 3, '77777d')
    rect(x + 2, y + 1, 1, 2, '5a5a60')
    rect(x + 1, y + 2, 1, 1, '5a5a60')


def frame(x, y, w, h):
    rect(x, y, w, h, OUTLINE)
    x, y, w, h = x + 1, y + 1, w - 2, h - 2
    rect(x, y, w, h, METAL)
    rect(x, y, w, 1, METAL_LIGHT)
    rect(x, y, 1, h, METAL_LIGHT)
    rect(x, y + h - 2, w, 1, METAL_LIGHT)
    rect(x + w - 2, y, 1, h, METAL_LIGHT)
    rect(x + 2, y + 2, w - 4, h - 4, OUTLINE)
    rect(x + 3, y + 3, w - 6, h - 6, PANEL)
    rect(x + 3, y + 3, w - 6, 1, LINE)
    for bx in (x, x + w - 4):
        for by in (y, y + h - 4):
            bolt(bx, by)


def light(x, y, colors):
    """A light strip: 80 wide with its outline, brighter towards the middle."""
    rect(x, y, 82, 4, OUTLINE)
    for inset, color in zip((0, 1, 25), colors):
        rect(x + 1 + inset, y + 1, 80 - 2 * inset, 2, color)
    rect(x + 26, y + 1, 30, 1, colors[3])


def well(x, y, w, h):
    rect(x, y, w, h, EDGE)
    rect(x + 1, y + 1, w - 1, h - 1, BEVEL)
    rect(x + 1, y + 1, w - 2, h - 2, INNER)
    rect(x + 1, y + 1, w - 2, 1, INNER_TOP)
    rect(x + 1, y + 1, 1, h - 2, INNER_TOP)


def slot(x, y, tick=None):
    rect(x, y, 18, 18, EDGE)
    rect(x + 17, y, 1, 18, LINE)
    rect(x, y + 17, 18, 1, tick or LINE)
    rect(x + 1, y + 1, 16, 16, INNER)
    rect(x + 1, y + 1, 16, 1, INNER_TOP)
    rect(x + 1, y + 1, 1, 16, INNER_TOP)


def tank(x, y, color):
    well(x, y, 18, 52)
    rect(x + 1, y + 1, 16, 2, color)


def button(x, y, fill, top, bottom):
    rect(x, y, 12, 12, OUTLINE)
    rect(x + 1, y + 1, 10, 10, fill)
    rect(x + 1, y + 1, 10, 1, top)
    rect(x + 1, y + 10, 10, 1, bottom)


def tab(x, y, on):
    """Open on the right, where it touches the screen."""
    rect(x, y, 12, 21, OUTLINE)
    rect(x + 1, y + 1, 11, 19, HEADER if on else '18181b')
    rect(x + 1, y + 1, 11, 1, METAL_LIGHT if on else LINE)
    rect(x + 1, y + 1, 2 if on else 1, 19, 'ee8526' if on else LINE)


def switch(x, y, on):
    rect(x, y, 34, 14, OUTLINE)
    rect(x + 1, y + 1, 32, 12, '3a3a40')
    rect(x + 1, y + 1, 32, 1, METAL_LIGHT)
    rect(x + 1, y + 12, 32, 1, '26262b')
    rect(x + (17 if on else 2), y + 2, 15, 10, 'ee8526' if on else METAL_LIGHT)
    rect(x + (17 if on else 2), y + 2, 15, 1, 'ffc27a' if on else OTHER)


def led(x, y, light_color, color):
    rect(x, y, 4, 4, color)
    rect(x, y, 2, 1, light_color)
    rect(x, y + 1, 1, 1, light_color)


def place(name, x, y, w, h, draw, *args):
    draw(x, y, *args)
    print(f'{name:16} {x}, {y}, {w}, {h}')


place('frame', 0, 0, 32, 32, frame, 32, 32)
place('header', 34, 0, 4, 18, lambda x, y: (rect(x, y, 4, 16, HEADER), rect(x, y + 16, 4, 1, OUTLINE), rect(x, y + 17, 4, 1, LINE)))
place('well', 40, 0, 12, 12, well, 12, 12)
place('slot', 56, 0, 18, 18, slot)
place('slot item', 76, 0, 18, 18, slot, ITEM)
place('slot fuel', 56, 20, 18, 18, slot, FUEL)
for i, (name, color) in enumerate((('fluid', FLUID), ('chemical', CHEMICAL), ('other', OTHER))):
    place('tank ' + name, 96 + 20 * i, 0, 18, 52, tank, color)
place('tank marks', 156, 0, 18, 52, lambda x, y: [rect(x + 13, y + 3 + i * 12, 4, 1, 'c9cad1', 170) for i in (1, 2, 3)])
place('bar', 176, 0, 11, 52, lambda x, y: (well(x, y, 11, 52), [rect(x + 2, y + 47 - i * 4, 7, 3, '1d1d22') for i in range(12)]))
# Over the filled part of a bar: the gaps between its 12 segments, and a light line at the top of each segment.
place('bar gaps', 190, 0, 11, 52, lambda x, y: (rect(x + 1, y + 1, 9, 50, INNER), [
    (rect(x + 2, y + 47 - i * 4, 7, 3, INNER, 0), rect(x + 2, y + 47 - i * 4, 7, 1, 'ffffff', 60)) for i in range(12)]))
for i, (name, colors) in enumerate((
        ('working', ('733005', 'a84c14', 'db7a1d', 'ff9d3c')),
        ('dark', ('26262b', '34343a', '42424a', '4e4e57')),
        ('waiting', ('4f3c08', '80620f', 'c99a1e', 'ffdc6a')),
        ('error', ('4a0d0d', '8c1c1c', 'c93030', 'ff5a4a')))):
    place('light ' + name, 0, 40 + 5 * i, 82, 4, light, colors)
for i, (name, colors) in enumerate((
        ('button', ('3a3a40', METAL_LIGHT, '26262b')),
        ('button hover', ('4a4a52', OTHER, '303036')),
        ('button pressed', ('26262b', '1c1c21', LINE)),
        ('button on', ('6b3410', 'f29c3a', '40200c')))):
    place(name, 14 * i, 64, 12, 12, button, *colors)
place('tab', 60, 64, 12, 21, tab, False)
place('tab on', 74, 64, 12, 21, tab, True)
place('switch', 90, 64, 34, 14, switch, False)
place('switch on', 126, 64, 34, 14, switch, True)
for i, (name, colors) in enumerate((
        ('green', ('93f3be', '32c849')), ('red', ('ffb0a8', 'e0402f')), ('yellow', ('ffe9a0', 'f0b030')),
        ('off', ('2c2c30', '1c1c21')), ('orange', ('ffc27a', 'ee8526')))):
    place('led ' + name, 164 + 6 * i, 64, 4, 4, led, *colors)
place('scroll bar', 196, 64, 5, 8, lambda x, y: (rect(x, y, 5, 8, METAL_LIGHT), rect(x, y, 5, 1, OTHER)))
# The hatch screens: light strips in the colours of the kinds, and a locked side of the Auto IO view.
for i, (name, colors) in enumerate((
        ('item', ('2e1a4a', '5b3491', '9b5de5', 'c9a2ff')),
        ('fluid', ('0d3a40', '1c7480', '36c3d3', '9af0fa')),
        ('chemical', ('4a3f0c', '8a7618', 'e3c63a', 'fff09a')),
        ('energy', ('0d3a18', '1c7a30', '32c849', '93f3be')),
        ('me', ('262044', '463b74', '7a6bb0', 'b9aeea')))):
    place('light ' + name, 0, 88 + 5 * i, 82, 4, light, colors)


def locked(x, y):
    well(x, y, 28, 28)
    for i in range(2, 26):
        for j in range(2, 26):
            if (i + j) % 6 < 2:
                rect(x + i, y + j, 1, 1, '26262b')


place('locked side', 90, 88, 28, 28, locked)
image.save(OUT)
