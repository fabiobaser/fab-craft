"""Helpers to generate a Blockbench project (.bbmodel) from Python: a pixel texture painted in code, cubes, bones and
GeckoLib animations. Needs only the Python standard library (no PIL).

Usage: see examples/crude_blast_furnace.py. In short:

    from bbmodel import Texture, Model, hexc
    tex = Texture(128, 128, seed=7)
    tex.bricks('stone', 0, 0, 48, 48, [hexc('#8c8781'), ...], hexc('#4f4a45'))
    m = Model('my_machine', tex, fmt='geckolib')
    body = m.group('body', [0, 0, 0], [m.cube('wall', [-8, 0, -8], [8, 16, 8], 'stone')])
    m.root('my_machine', [body])
    m.animation('animation.my_machine.working', 2.0, [(body, [m.kf('scale', 0, 1, 1, 1), ...])])
    m.save('my_machine.bbmodel', texture_png='my_machine.png')

Coordinates are Blockbench pixels (16 per block). In the GeckoLib format the grid is centred: the controller block is
x -8..8, y 0..16, z -8..8, and north (the front) is -z.
"""
import base64
import json
import random
import struct
import uuid
import zlib


def hexc(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)


def png_bytes(rows, w, h):
    raw = b''.join(b'\x00' + bytes(v for p in r for v in p) for r in rows)

    def chunk(t, d):
        return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)

    return (b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0))
            + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


class Texture:
    """An RGBA texture made of named regions. Each painter fills a region; cubes then refer to regions by name, and
    every face takes a piece of its region of the face's size (16 texels per block, like vanilla). Make a region at
    least as large as the largest face that uses it, or that face gets stretched."""

    def __init__(self, w, h, seed=1):
        self.w, self.h = w, h
        self.rnd = random.Random(seed)
        self.px = [[(0, 0, 0, 0)] * w for _ in range(h)]
        self.regions = {}

    def put(self, x, y, c, a=255):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.px[y][x] = (*c, a)

    def pick(self, cols):
        return cols[self.rnd.randrange(len(cols))]

    def region(self, name, x, y, w, h):
        self.regions[name] = (x, y, w, h)

    def bricks(self, name, x0, y0, w, h, cols, mortar, bh=6, bw=12, soot=0.0):
        """Running-bond bricks with lit top-left and shaded bottom-right edges; soot darkens towards the top."""
        self.region(name, x0, y0, w, h)
        for y in range(h):
            row = y // bh
            off = (bw // 2) * (row % 2)
            for x in range(w):
                ly, lx = y % bh, (x + off) % bw
                base = random.Random(f'{name}/{row}/{(x + off) // bw}').choice(cols)  # one colour per brick
                if ly == bh - 1 or lx == bw - 1:
                    c = mortar
                else:
                    c = base
                    if ly == 0 or lx == 0:
                        c = shade(c, 1.12)
                    elif ly == bh - 2 or lx == bw - 2:
                        c = shade(c, 0.88)
                    c = shade(c, 0.94 + self.rnd.random() * 0.1)
                if soot:
                    c = shade(c, 1 - soot * (1 - y / h))
                self.put(x0 + x, y0 + y, c)

    def cobble(self, name, x0, y0, w, h, cols, gap):
        """Irregular stones on a gap colour."""
        self.region(name, x0, y0, w, h)
        for y in range(h):
            for x in range(w):
                self.put(x0 + x, y0 + y, gap)
        for _ in range(w * h // 14):
            cx, cy = self.rnd.randrange(w), self.rnd.randrange(h)
            rw, rh = self.rnd.randint(3, 6), self.rnd.randint(2, 4)
            c = self.pick(cols)
            for y in range(cy, cy + rh):
                for x in range(cx, cx + rw):
                    if (x - cx in (0, rw - 1)) and (y - cy in (0, rh - 1)):
                        continue  # round the corners
                    cc = shade(c, 1.12) if y == cy else shade(c, 0.85) if y == cy + rh - 1 else c
                    self.put(x0 + x % w, y0 + y % h, cc)

    def planks(self, name, x0, y0, w, h, cols, line):
        self.region(name, x0, y0, w, h)
        for y in range(h):
            for x in range(w):
                if y % 4 == 3 or (x + 5 * (y // 4)) % 16 == 0:
                    c = line
                else:
                    c = cols[(y // 4) % len(cols)]
                    if self.rnd.random() < 0.15:
                        c = shade(c, 0.88)
                self.put(x0 + x, y0 + y, c)

    def noise(self, name, x0, y0, w, h, cols, dots=0.0, dotcols=None):
        """Random mix of colours, with optional sparse dots (embers, rust, specks)."""
        self.region(name, x0, y0, w, h)
        for y in range(h):
            for x in range(w):
                c = self.pick(cols)
                if dots and self.rnd.random() < dots:
                    c = self.pick(dotcols)
                self.put(x0 + x, y0 + y, c)

    def metal_band(self, name, x0, y0, w, h, base='#4a4d52', light='#6a6e74', dark='#33363a', rivet='#8a8e94',
                   rust='#6b4a33', rust_chance=0.08):
        self.region(name, x0, y0, w, h)
        for y in range(h):
            for x in range(w):
                c = hexc(light) if y == 0 else hexc(dark) if y == h - 1 else hexc(base)
                if x % 8 == 3 and 0 < y < h - 1:
                    c = hexc(rivet)
                if self.rnd.random() < rust_chance:
                    c = hexc(rust)
                self.put(x0 + x, y0 + y, c)

    def gradient(self, name, x0, y0, w, h, cols, jitter=1.2):
        """Rows from cols[0] at the top to cols[-1] at the bottom, with some jitter (fire, glow)."""
        self.region(name, x0, y0, w, h)
        n = len(cols) - 1
        for y in range(h):
            for x in range(w):
                i = min(n, int(y / max(1, h - 1) * n + self.rnd.random() * jitter))
                self.put(x0 + x, y0 + y, cols[i])

    def png(self):
        return png_bytes(self.px, self.w, self.h)


class Model:
    """A Blockbench project. fmt 'geckolib' (needs the GeckoLib plugin, model type Block) or 'java_block'."""

    def __init__(self, name, texture, fmt='geckolib', modid='fabcore', texture_folder=None):
        self.name, self.tex, self.fmt, self.modid = name, texture, fmt, modid
        self.texture_folder = texture_folder or f'block/multiblock/{name}'
        self.elements, self.outliner, self.animations = [], [], []
        self.rnd = random.Random(f'uv/{name}')

    @staticmethod
    def uid():
        return str(uuid.uuid4())

    def faces(self, frm, to, tex):
        """UV per face from the texture region. tex is a region name, or a dict face -> region name with 'side' as
        the default for the four sides (and for up/down if they are not given)."""
        sx, sy, sz = (to[i] - frm[i] for i in range(3))
        size = {'north': (sx, sy), 'south': (sx, sy), 'east': (sz, sy), 'west': (sz, sy), 'up': (sx, sz), 'down': (sx, sz)}
        out = {}
        for f, (fw, fh) in size.items():
            name = tex.get(f, tex.get('side')) if isinstance(tex, dict) else tex
            if name is None:
                continue
            rx, ry, rw, rh = self.tex.regions[name]
            fw, fh = min(fw, rw), min(fh, rh)
            # a random piece of the region, so neighbouring faces do not look copied
            ox = self.rnd.randint(0, int(rw - fw)) if rw > fw else 0
            oy = self.rnd.randint(0, int(rh - fh)) if rh > fh else 0
            out[f] = {'uv': [rx + ox, ry + oy, rx + ox + fw, ry + oy + fh], 'texture': 0}
        return out

    def cube(self, name, frm, to, tex, origin=None, rotation=None, skip=()):
        """Adds a cube and returns its uuid (for a group's children). skip: faces to leave out, e.g. hidden ones."""
        f = self.faces(frm, to, tex)
        for s in skip:
            f.pop(s, None)
        e = {'name': name, 'box_uv': False, 'rescale': False, 'locked': False, 'light_emission': 0,
             'render_order': 'default', 'allow_mirror_modeling': True, 'from': frm, 'to': to, 'autouv': 0,
             'color': self.rnd.randrange(8), 'origin': origin or [(frm[i] + to[i]) / 2 for i in range(3)], 'faces': f,
             'type': 'cube', 'uuid': self.uid()}
        if rotation:
            e['rotation'] = rotation
        self.elements.append(e)
        return e['uuid']

    def group(self, name, origin, children, rotation=None):
        """A bone (GeckoLib) or group. origin is the pivot: where the part turns, or grows from when scaled."""
        g = {'name': name, 'origin': origin, 'color': 0, 'uuid': self.uid(), 'export': True, 'mirror_uv': False,
             'isOpen': True, 'locked': False, 'visibility': True, 'autouv': 0, 'children': children}
        if rotation:
            g['rotation'] = rotation
        return g

    def root(self, name, children, origin=(0, 0, 0)):
        g = self.group(name, list(origin), children)
        self.outliner.append(g)
        return g

    def kf(self, channel, t, x, y, z, interp='linear'):
        """Keyframe. channel: rotation, position (pixels) or scale. interp: linear, catmullrom, step, bezier."""
        return {'channel': channel, 'data_points': [{'x': str(x), 'y': str(y), 'z': str(z)}],
                'uuid': self.uid(), 'time': t, 'color': -1, 'interpolation': interp}

    def hide(self):
        """Keyframes that hide a bone for a whole animation (scale 0)."""
        return [self.kf('scale', 0, 0, 0, 0, 'step')]

    def animation(self, name, length, tracks, loop='loop'):
        """tracks: list of (group, keyframes). loop: loop, once or hold."""
        animators = {g['uuid']: {'name': g['name'], 'type': 'bone', 'keyframes': frames} for g, frames in tracks}
        self.animations.append({'uuid': self.uid(), 'name': name, 'loop': loop, 'override': False, 'length': length,
                                'snapping': 20, 'selected': False, 'anim_time_update': '', 'blend_weight': '',
                                'start_delay': '', 'loop_delay': '', 'animators': animators})

    def to_json(self):
        png = self.tex.png()
        w, h = self.tex.w, self.tex.h
        model_format = 'geckolib_model' if self.fmt == 'geckolib' else 'java_block'
        d = {
            'meta': {'format_version': '4.10', 'model_format': model_format, 'box_uv': False},
            'name': self.name,
            'model_identifier': self.name,
            'visible_box': [1, 1, 0],
            'variable_placeholders': '',
            'variable_placeholder_buttons': [],
            'timeline_setups': [],
            'unhandled_marked_sections': {},
            'resolution': {'width': w, 'height': h},
            'elements': self.elements,
            'outliner': self.outliner,
            'textures': [{
                'path': '', 'name': f'{self.name}.png', 'folder': self.texture_folder, 'namespace': self.modid,
                'id': '0', 'width': w, 'height': h, 'uv_width': w, 'uv_height': h, 'particle': True,
                'use_as_default': False, 'layers_enabled': False, 'sync_to_project': '', 'render_mode': 'default',
                'render_sides': 'auto', 'frame_time': 1, 'frame_order_type': 'loop', 'frame_order': '',
                'frame_interpolation': False, 'visible': True, 'internal': True, 'saved': False, 'uuid': self.uid(),
                'source': 'data:image/png;base64,' + base64.b64encode(png).decode()}],
        }
        if self.fmt == 'geckolib':
            d['geckolib_model_type'] = 'Block'
            d['geckolib_modid'] = self.modid
            d['animations'] = self.animations
        return d

    def save(self, path, texture_png=None):
        with open(path, 'w', encoding='utf-8') as f:
            json.dump(self.to_json(), f, indent=1)
        if texture_png:
            with open(texture_png, 'wb') as f:
                f.write(self.tex.png())
        return len(self.elements)
