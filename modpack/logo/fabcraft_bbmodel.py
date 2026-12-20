"""Generates fabcraft.bbmodel: the 3D scene of the FabCraft icon (grass block, crop, gear) as a Blockbench project in
the format of the Minecraft Title Generator plugin, so the title text can be added there (File > New > Minecraft Title
uses the same format; in this project: Tools > Add Minecraft Title Text).

Run: python -I fabcraft_bbmodel.py   (uses bbmodel.py of the new-multiblock skill; standard library only)

The scene is built as if the camera looked at it from the front (-z) and 35 degrees above. The plugin's camera looks
from the front and 28 degrees below, so the group "scene" is tilted by -63 degrees around x to show the top of the
block. Shading is painted into the texture, because the format renders without shading.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..', '..', '.claude', 'skills', 'new-multiblock', 'scripts'))
from bbmodel import Texture, Model, hexc, shade  # noqa: E402

GRASS = [hexc(c) for c in ('#5a9e32', '#6bb33d', '#4d8a2b', '#7cc443', '#64aa38')]
DIRT = [hexc(c) for c in ('#866043', '#6f4e35', '#9a7050', '#5d402b', '#7a573c')]
LIGHT = {'up': 1.0, 'ns': 0.82, 'ew': 0.64}  # painted shading per face direction

tex = Texture(64, 64, seed=7)
rnd = tex.rnd


def paint(name, x0, y0, fn, f):
    tex.region(name, x0, y0, 16, 16)
    for v in range(16):
        for u in range(16):
            tex.put(x0 + u, y0 + v, shade(fn(u, v), f))


top = [[tex.pick(GRASS) for _ in range(16)] for _ in range(16)]
edge = [3 + rnd.randrange(3) for _ in range(16)]
side = [[tex.pick(GRASS) if v < edge[u] else tex.pick(DIRT) for u in range(16)] for v in range(16)]
paint('grass_top', 0, 0, lambda u, v: top[v][u], LIGHT['up'])
paint('side_ns', 16, 0, lambda u, v: side[v][u], LIGHT['ns'])
paint('side_ew', 32, 0, lambda u, v: side[v][u], LIGHT['ew'])

# Solid colours for the voxel parts: one 2x2 region per colour and light
PALETTE = {
    'g': '#2f6b1f', 'G': '#4fa82f', 'L': '#8fdc4a',  # stem and leaves
    'y': '#e8b923', 'Y': '#ffe066', 'o': '#b07d12', 'w': '#fff6c2',  # grain
    'i': '#8d969e', 'I': '#b4bcc3', 'd': '#5f676e',  # gear: iron, light edge, dark hub
}
slot = 0
for key, col in PALETTE.items():
    for light, f in LIGHT.items():
        x, y = (slot % 32) * 2, 16 + (slot // 32) * 2
        tex.region(f'{key}_{light}', x, y, 2, 2)
        for dy in range(2):
            for dx in range(2):
                tex.put(x + dx, y + dy, shade(hexc(col), f * (1.1 if light == 'up' else 1.0)))
        slot += 1


def voxel_faces(key):
    return {'north': f'{key}_ns', 'south': f'{key}_ns', 'east': f'{key}_ew', 'west': f'{key}_ew',
            'up': f'{key}_up', 'down': f'{key}_ew'}


m = Model('fabcraft', tex, modid='fabcraft', texture_folder='')


def voxels(name, rows, px, x_center, y_bottom, z0, z1):
    """Cubes for a pixel picture standing in the xy plane; runs of the same colour in a row become one cube."""
    out, h = [], len(rows)
    left = x_center - len(rows[0]) * px / 2
    for r, row in enumerate(rows):
        y = y_bottom + (h - 1 - r) * px
        k = 0
        while k < len(row):
            ch = row[k]
            if ch == '.':
                k += 1
                continue
            end = k
            while end + 1 < len(row) and row[end + 1] == ch:
                end += 1
            out.append(m.cube(f'{name}_{r}_{k}', [left + k * px, y, z0], [left + (end + 1) * px, y + px, z1],
                              voxel_faces(ch)))
            k = end + 1
    return out


# Grass block, turned 45 degrees to show a corner
block = m.group('grass_block', [0, 0, 0], [m.cube('block', [-16, 0, -16], [16, 32, 16], {
    'up': 'grass_top', 'north': 'side_ns', 'south': 'side_ns', 'east': 'side_ew', 'west': 'side_ew'},
    skip=('down',))], rotation=[0, 45, 0])

# Crop on top of the block (same pixel picture as fabcraft.png)
PLANT = [
    '.....w......',
    '....YyY..w..',
    '..w.yYy.YyY.',
    '..YyoyYyYy..',
    '...yYyyyo...',
    '....oyYy....',
    '.....gG.....',
    '..LL.gG.....',
    '.LGGLgG..LL.',
    '..gGGgG.LGGL',
    '....ggGGGg..',
    '.....gG.....',
    '...L.gG.....',
    '..LGGgG.....',
    '...gggG.....',
    '.....gG.....',
]
crop = m.group('crop', [0, 32, 0], voxels('crop', PLANT, 3, 0, 32, -1.5, 1.5))

# Gear behind the block
R_OUT, R_IN, R_HOLE, TEETH, N = 17.5, 14, 5.5, 8, 37
import math  # noqa: E402

gear_rows = []
for gy in range(N):
    row = ''
    for gx in range(N):
        dx, dy = gx - N // 2, gy - N // 2
        r, a = math.hypot(dx, dy), math.atan2(dy, dx)
        tooth = (a / (2 * math.pi) * TEETH * 2 + 0.5) % 2 < 0.9
        if r < R_HOLE:
            row += '.'
        elif r < R_HOLE + 1.6:
            row += 'd'
        elif r < R_IN or (tooth and r < R_OUT):
            row += 'I' if (r > R_IN - 1.2 and not tooth) or r > R_OUT - 1.2 else 'i'
        else:
            row += '.'
    gear_rows.append(row)
gear = m.group('gear', [0, 34, 34], voxels("gear", gear_rows, 3, 0, 34 - N * 1.5, 32, 36))

scene = m.root('scene', [block, crop, gear], origin=(0, 0, 0))
scene['rotation'] = [-63, 0, 0]
scene['origin'] = [0, 0, 0]

d = m.to_json()
d['meta']['model_format'] = 'minecraft_title'
d['textures'][0]['namespace'] = ''
out = os.path.join(HERE, 'fabcraft.bbmodel')
import json  # noqa: E402

with open(out, 'w', encoding='utf-8') as f:
    json.dump(d, f, indent=1)
print(out, len(m.elements), 'cubes')
