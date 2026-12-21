"""The textures of the Exhaust Port (fabcore:exhaust_port), the block in the top layer of a burning machine where its
fumes leave: riveted iron casing with a round flue opening on top and soot along the top edge of the sides.

    python -I exhaust_port.py <fab-mods repository> [<preview png>]

Writes exhaust_port_top.png and exhaust_port_side.png into Fab Core's block textures; with a preview path also a sheet
(top, side, 8 x) to look at.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
from bbmodel import hexc, shade  # noqa: E402
import stage4_7_materials as materials  # noqa: E402
from hatch_textures import put, scaled_sheet, write_png  # noqa: E402

CASING = materials.CASINGS['riveted_iron_casing']
SOOT = hexc('#1a1b1c')


def inside(x, y, r):
    """Whether pixel (x, y) is within a circle of radius r around the middle of the 16 x 16 texture."""
    return (x - 7.5) ** 2 + (y - 7.5) ** 2 <= r * r


def top():
    base = CASING[0]
    px = [list(r) for r in materials.casing('riveted_iron_casing', *CASING, details='corners')]
    for y in range(16):
        for x in range(16):
            if inside(x, y, 1.6):  # the depth of the flue
                put(px, x, y, shade(SOOT, 0.6))
            elif inside(x, y, 3.2):  # the flue, sooty
                put(px, x, y, SOOT)
            elif inside(x, y, 4.4):  # the flange, lit from the top left
                lit = (x - 7.5) + (y - 7.5) < 0
                put(px, x, y, shade(base, 1.3 if lit else 0.8))
            elif inside(x, y, 5.4):  # its seat, a little darker than the casing
                put(px, x, y, shade(base, 0.72))
    for x, y in ((7, 2), (2, 7), (13, 8), (8, 13)):  # four bolts of the flange
        put(px, x, y, CASING[1])
    return px


def side():
    px = [list(r) for r in materials.casing('riveted_iron_casing', *CASING)]
    for y, f in ((1, 0.55), (2, 0.75), (3, 0.9)):  # soot along the top edge
        for x in range(1, 15):
            r, g, b, a = px[y][x]
            put(px, x, y, shade((r, g, b), f))
    return px


def main(repo, preview=None):
    out = os.path.join(repo, 'mods', 'fab-core', 'src', 'main', 'resources', 'assets', 'fabcore', 'textures', 'block')
    t, s = top(), side()
    write_png(os.path.join(out, 'exhaust_port_top.png'), t, 16, 16)
    write_png(os.path.join(out, 'exhaust_port_side.png'), s, 16, 16)
    if preview:
        write_png(preview, *scaled_sheet([[t, s]], 2, 8, 8))


if __name__ == '__main__':
    main(*sys.argv[1:])
