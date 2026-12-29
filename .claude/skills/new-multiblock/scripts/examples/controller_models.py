"""The controller block models of the multiblocks: one static Java block model per machine, shown in the hand, in the
inventory and as the placed controller before the structure forms. Not the multiblock in small: each front carries an
emblem in relief that names the machine at a glance (two crusher jaws, a horseshoe magnet, a ladle pouring, ...).

    python -I controller_models.py [<mbd2 dir>] [<name>...]

writes for every machine (or only the named ones) into <mbd2 dir>/<name>/ (default: mods/fab-core/src/main/mbd2):
<name>_controller.bbmodel (Blockbench project, Java Block/Item), <name>_controller.json (the exported model,
javaexport.py) and <name>_controller.png (its texture). The build puts the model at
fabcore:block/multiblock/<name>_controller and the texture at fabcore:block/multiblock/<name>/<name>_controller.

Coordinates: the Java block grid 0..16, front facing north (-z). The relief helpers take viewer coordinates: a player
in front of the block looks south, so u runs from their left (x = 16, east) to their right (x = 0), v from the
bottom; d is how far a part stands out of the front (at most 2 px). Rotations only about z (the axis towards the
viewer), in steps of 22.5 degrees: a positive angle turns a part clockwise as the viewer sees it.

Materials follow the stage of the machine (references/style.md): stages 1-3 hand-made from planks, logs, fire
bricks, stone bricks, copper and bronze bands, no electronics; stage 4 riveted dark iron; stage 5 Mekanism steel;
stage 6 aluminium; stage 7 titanium. Industrial fronts are a dark field in a casing bezel, so the emblem stands out.
Glowing parts (molten metal, embers, arcs) get light 15 in the game (javaexport: neoforge_data).

One 64 x 64 texture per controller; regions are allocated as they are painted, each at least as large as the faces
that use it, so no pixel is stretched (16 texels per block).
"""
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
from bbmodel import Model, Texture, hexc, shade  # noqa: E402
import javaexport  # noqa: E402

REPO = os.path.abspath(os.path.join(HERE, '..', '..', '..', '..', '..'))
MBD2 = os.path.join(REPO, 'mods', 'fab-core', 'src', 'main', 'mbd2')

PROFILES = {3: ((1.0, 0.42), (0.42, 1.0), (0.78, 0.78)),
            4: ((1.0, 0.36), (0.36, 1.0), (0.84, 0.62), (0.62, 0.84))}


# ================================================================ the controller: texture, model, helpers

class Controller:
    def __init__(self, machine, seed):
        self.machine = machine
        self.t = Texture(64, 64, seed=seed)
        self.m = Model(f'{machine}_controller', self.t, fmt='java_block', texture_folder=f'block/multiblock/{machine}')
        self.used = [[False] * 64 for _ in range(64)]
        self.parts = []

    # ------------------------------------------------------------ texture regions

    def alloc(self, w, h):
        for y in range(0, 65 - h):
            for x in range(0, 65 - w):
                if not any(self.used[yy][xx] for yy in range(y, y + h) for xx in range(x, x + w)):
                    for yy in range(y, y + h):
                        for xx in range(x, x + w):
                            self.used[yy][xx] = True
                    return x, y
        raise ValueError(f'{self.machine}: no room for a {w} x {h} region')

    def paint(self, name, w, h, fn):
        """Allocates a region and paints it with fn(x, y) -> colour (or (colour, alpha)), x and y local."""
        x0, y0 = self.alloc(w, h)
        self.t.region(name, x0, y0, w, h)
        for y in range(h):
            for x in range(w):
                c = fn(x, y)
                if c is not None:
                    self.t.put(x0 + x, y0 + y, c)
        return name

    def use(self, name, w, h, painter, *args, **kw):
        """Allocates a region and paints it with a Texture method (name, x0, y0, w, h, ...)."""
        x0, y0 = self.alloc(w, h)
        painter(name, x0, y0, w, h, *args, **kw)
        return name

    def noise(self, name, w, h, cols, dots=0.0, dotcols=None):
        return self.use(name, w, h, self.t.noise, [hexc(c) for c in cols], dots, [hexc(c) for c in dotcols or []])

    def flat(self, name, w, h, col):
        return self.paint(name, w, h, lambda x, y: hexc(col))

    def grad(self, name, w, h, cols, jitter=1.2):
        return self.use(name, w, h, self.t.gradient, [hexc(c) for c in cols], jitter)

    def stripes(self, name, w, h, cols, vertical=False, width=1):
        cols = [hexc(c) for c in cols]
        return self.paint(name, w, h, lambda x, y: cols[((x if vertical else y) // width) % len(cols)])

    def overlay(self, name, rows, pal):
        """Pixel art over a painted region: rows from the top, one character per texel, as the viewer sees a north
        face (left = column 0). Characters missing from pal are left as they are."""
        x0, y0, w, h = self.t.regions[name]
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch in pal and x < w and y < h:
                    self.t.put(x0 + x, y0 + y, hexc(pal[ch]))

    def put_local(self, name, x, y, col):
        x0, y0, w, h = self.t.regions[name]
        if 0 <= x < w and 0 <= y < h:
            self.t.put(x0 + x, y0 + y, hexc(col) if isinstance(col, str) else col)

    # ------------------------------------------------------------ cubes

    def cube(self, name, frm, to, tex, glow=0, rot=None, origin=None, skip=()):
        rotation = [0, 0, rot] if rot else None
        u = self.m.cube(name, frm, to, tex, origin=origin, rotation=rotation, skip=skip)
        if glow:
            self.m.elements[-1]['light_emission'] = glow
        self.parts.append(u)
        return u

    def body(self, front, side, top, bottom=None, back=None):
        tex = {'north': front, 'side': side, 'up': top, 'down': bottom or top}
        if back:
            tex['south'] = back
        return self.cube('body', [0, 0, 0], [16, 16, 16], tex)

    def f(self, name, u0, v0, u1, v1, d, tex, z=0.0, glow=0, rot=None, pivot=None):
        """A part on the front: u0..u1 from the viewer's left, v0..v1 from the bottom, standing d px out of the
        plane z (0 = the body's front). rot: degrees about z (clockwise as seen), around pivot (u, v)."""
        frm, to = [16 - u1, v0, z - d], [16 - u0, v1, z]
        origin = None
        if rot:
            pu, pv = pivot if pivot else ((u0 + u1) / 2, (v0 + v1) / 2)
            origin = [16 - pu, pv, z - d / 2]
        return self.cube(name, frm, to, tex, glow=glow, rot=rot, origin=origin, skip=('south',))

    def disc(self, name, cu, cv, r, d, tex, z=0.0, glow=0, n=None, image=None):
        """A round part facing the viewer, from crossed unrotated boxes; their fronts are 0.02 px apart. image: a
        region painted with round_image; the fronts then show the matching parts of it, centred on (cu, cv)."""
        n = n or (4 if r >= 4.5 else 3)
        out = []
        for i, (p, q) in enumerate(PROFILES[n]):
            u0, v0, u1, v1 = cu - p * r, cv - q * r, cu + p * r, cv + q * r
            out.append(self.f(f'{name}_{i}', u0, v0, u1, v1, d - 0.02 * i, tex, z=z, glow=glow))
            if image:
                rx, ry, rw, rh = self.t.regions[image]
                mx, my = rx + rw / 2, ry + rh / 2
                self.m.elements[-1]['faces']['north']['uv'] = [mx + u0 - cu, my - (v1 - cv), mx + u1 - cu,
                                                               my - (v0 - cv)]
        return out

    def round_image(self, name, size, fn):
        """A square region for a disc: fn(dx, dy, dist) gives the colour at dx, dy texels from the centre (dy up)."""
        h = size / 2
        return self.paint(name, size, size, lambda x, y: fn(x + 0.5 - h, h - y - 0.5,
                                                            ((x + 0.5 - h) ** 2 + (h - y - 0.5) ** 2) ** 0.5))

    def bezel(self, tex, d=0.5, w=1.0):
        """A casing frame round the front, d px proud."""
        self.f('bezel_top', 0, 16 - w, 16, 16, d, tex)
        self.f('bezel_bottom', 0, 0, 16, w, d, tex)
        self.f('bezel_left', 0, w, w, 16 - w, d, tex)
        self.f('bezel_right', 16 - w, w, 16, 16 - w, d, tex)

    def save(self, out_dir):
        self.m.root(self.m.name, list(self.parts))
        self.check_stretch()
        os.makedirs(out_dir, exist_ok=True)
        path = os.path.join(out_dir, f'{self.m.name}.bbmodel')
        self.m.save(path)
        model = javaexport.export(path, out_dir)
        problems = javaexport.check(model)
        if problems:
            raise ValueError(f'{self.machine}: ' + '; '.join(problems))
        return len(model['elements'])

    def check_stretch(self):
        errors = []
        for e in self.m.elements:
            f, t = e['from'], e['to']
            size = {'north': (t[0] - f[0], t[1] - f[1]), 'south': (t[0] - f[0], t[1] - f[1]),
                    'east': (t[2] - f[2], t[1] - f[1]), 'west': (t[2] - f[2], t[1] - f[1]),
                    'up': (t[0] - f[0], t[2] - f[2]), 'down': (t[0] - f[0], t[2] - f[2])}
            for fn, fc in e['faces'].items():
                u0, v0, u1, v1 = fc['uv']
                fw, fh = size[fn]
                if u1 - u0 < fw - 1e-6 or v1 - v0 < fh - 1e-6:
                    errors.append(f"{e['name']}.{fn} is stretched ({fw} x {fh} on {u1 - u0} x {v1 - v0})")
        if errors:
            raise ValueError(f'{self.machine}: ' + '; '.join(errors))


# ================================================================ materials

FIRE_BRICK = ('#c9a77c', '#bf9b6f', '#d1b088', '#c4a175')
CLAY_BRICK = ('#c08a5c', '#b5804f', '#c99566', '#ba8556')
STONE = ('#8c8781', '#827d77', '#79746e', '#918c85')
PLANKS = ('#a2824e', '#9c7c49', '#a88954')


def bricks(c, name, cols, mortar, bh=4, bw=8, soot=0.0, w=16, h=16):
    return c.use(name, w, h, c.t.bricks, [hexc(x) for x in cols], hexc(mortar), bh=bh, bw=bw, soot=soot)


def planks(c, name, cols=PLANKS, line='#6e5530', w=16, h=16):
    return c.use(name, w, h, c.t.planks, [hexc(x) for x in cols], hexc(line))


def bound_planks(c, name, band_base, band_light, band_dark, rivet, cols=PLANKS, line='#6e5530'):
    """Planks with two metal bands across (the copper- and bronze-bound planks of stages 2 and 3)."""
    planks(c, name, cols, line)
    for y0 in (2, 11):
        for x in range(16):
            for y in range(y0, y0 + 3):
                col = band_light if y == y0 else band_dark if y == y0 + 2 else band_base
                if x % 6 == 2 and y == y0 + 1:
                    col = rivet
                c.put_local(name, x, y, col)
    return name


def copper_planks(c, name):
    return bound_planks(c, name, '#c56b3f', '#e2895a', '#8c4426', '#f0a070')


def bronze_planks(c, name):
    return bound_planks(c, name, '#b8823a', '#d6a256', '#7c5422', '#e8bc6a')


def band(c, name, base, light, dark, rivet, w=16, h=4):
    return c.use(name, w, h, c.t.metal_band, base=base, light=light, dark=dark, rivet=rivet, rust_chance=0.0)


def riveted(c, name, cols=('#4f4c49', '#54514d'), rivet='#7d7873', w=16, h=16):
    """Riveted iron plate (stage 4): seams, lit and shaded edges, a row of rivets along each edge."""
    cols = [hexc(x) for x in cols]

    def px(x, y):
        col = cols[(x // 16 + y // 16) % len(cols)]
        lx, ly = x % 16, y % 16
        if lx == 15 or ly == 15:
            return shade(col, 0.62)
        if lx == 0 or ly == 0:
            return shade(col, 1.16)
        if lx == 14 or ly == 14:
            return shade(col, 0.82)
        if (ly in (2, 13) and lx % 3 == 1 and 1 < lx < 14) or (lx in (2, 13) and ly % 3 == 1 and 1 < ly < 14):
            return hexc(rivet)
        return shade(col, 0.96 + c.t.rnd.random() * 0.06)
    return c.paint(name, w, h, px)


def panel(c, name, hi, base, lo, seam, bolt=None, w=16, h=16):
    """A casing panel per block face: lit top-left, shaded bottom-right, a dark seam, four bolts."""
    hi, base, lo, seam = (hexc(x) for x in (hi, base, lo, seam))
    bolt = hexc(bolt) if bolt else None

    def px(x, y):
        lx, ly = x % 16, y % 16
        if lx == 15 or ly == 15:
            return seam
        if lx == 0 or ly == 0:
            return hi
        if lx == 14 or ly == 14:
            return lo
        if bolt and lx in (2, 13) and ly in (2, 13):
            return bolt
        return base
    return c.paint(name, w, h, px)


STAGE = {
    # casing panel of the body and the bezel: hi, base, lo, seam, bolt
    5: ('#ced5df', '#b3b9c1', '#797d83', '#62666b', '#8d9299'),
    6: ('#eef1f4', '#d4d9df', '#aab1ba', '#7f868f', '#eef1f4'),
    7: ('#a3afbd', '#7f8c9c', '#4b5563', '#313842', '#a3afbd'),
}


def field(c, name, base='#2e3035', hi='#3a3d42', lo='#222428'):
    """The dark front field of an industrial controller, with a soft inner shadow under the bezel."""
    b, h_, l_ = hexc(base), hexc(hi), hexc(lo)
    return c.paint(name, 16, 16, lambda x, y: l_ if y == 1 or x == 1 else h_ if y == 14 or x == 14 else b)


def industrial(c, stage):
    """Body, sides, top and bezel of a stage 4-7 controller. Returns the bezel material name."""
    if stage == 4:
        riveted(c, 'casing')
        field(c, 'front', base='#2a2826', hi='#36332f', lo='#1e1c1b')
    else:
        panel(c, 'casing', *STAGE[stage])
        field(c, 'front')
    c.body('front', 'casing', 'casing')
    c.bezel('casing')
    return 'casing'


def lamp(c, name, col, s=4):
    """A small status lamp texture: bright centre, darker rim."""
    main = hexc(col)
    return c.paint(name, s, s, lambda x, y: shade(main, 0.65) if x in (0, s - 1) or y in (0, s - 1) else main)


def dial(c, name, rows):
    """A small gauge drawn texel by texel, as large as the face that shows it: W dial, R needle, A rim."""
    pal = {'W': '#eceae2', 'R': '#cf443f', 'A': '#8a8f96', 'D': '#3a3d42'}
    return c.paint(name, len(rows[0]), len(rows), lambda x, y: hexc(pal[rows[y][x]]))


def chrome(c, name, w=16, h=16):
    cols = [hexc(x) for x in ('#e4e9ee', '#d2d8de', '#c3cad2', '#b4bbc4', '#c3cad2', '#d2d8de')]
    return c.paint(name, w, h, lambda x, y: cols[(y // 2) % len(cols)])


MOLTEN = ('#fffbe0', '#fff0b0', '#ffd060', '#ffb030', '#ff8a1a')
GLOW = ('#ffe9a0', '#ffc040', '#ff8a1a', '#e8581a')
FIRE = ('#fff3a0', '#ffd34d', '#ff9a1f', '#e8581a', '#b8300f')


# ================================================================ stage 1-3: hand-made

def wooden_sluice():
    """An inclined wooden chute carrying a stream of water across the front, fed by a spout, over riffles into a
    catch box with the washed-out grains."""
    c = Controller('wooden_sluice', 101)
    planks(c, 'wood')
    planks(c, 'dark_wood', cols=('#7a5f38', '#735834', '#80643c'), line='#4a3820')
    c.noise('water', 16, 8, ['#3f76e4', '#3a6fd8', '#4a80ea'], 0.12, ['#a8c8ff'])
    c.noise('gravel', 16, 4, ['#857f78', '#6e6963', '#9a948c'], 0.15, ['#e8c040', '#d0a030'])
    c.body('wood', 'wood', 'wood')
    piv = (8, 8.5)
    # the chute, from the upper left down to the lower right
    c.f('chute_floor', 1.5, 6.5, 14.5, 7.5, 2, 'dark_wood', rot=22.5, pivot=piv)
    c.f('water', 1.5, 7.5, 14.5, 9, 1.7, 'water', rot=22.5, pivot=piv)
    c.f('chute_lip', 1.5, 6.5, 14.5, 8.2, 0.3, 'dark_wood', z=-1.7, rot=22.5, pivot=piv)
    for i, u in enumerate((5, 8.5, 12)):
        c.f(f'riffle_{i}', u, 7.5, u + 0.8, 9.6, 1.7, 'dark_wood', rot=22.5, pivot=piv)
    # the spout over the upper end and its stream, the catch box under the lower end
    c.f('spout', 0, 13.5, 5, 15, 2, 'dark_wood')
    c.f('spout_stream', 2, 10.5, 3.5, 13.5, 1.4, 'water')
    c.f('box', 10, 0, 16, 3.5, 2, 'dark_wood')
    c.f('box_grains', 10.6, 3.5, 15.4, 4, 1.4, 'gravel')
    return c


def stamp_mill():
    """Two wooden stamps with iron heads hang from the cam shaft in a timber frame and pound ore in a stone trough;
    one is lifted, one has fallen."""
    c = Controller('stamp_mill', 102)
    planks(c, 'timber', cols=('#7a5634', '#6f4d2d', '#80593a'), line='#3e2a17')
    c.noise('post', 16, 16, ['#7a5634', '#6f4d2d', '#74512f'], 0.05, ['#3e2a17'])
    c.noise('iron', 16, 4, ['#4a4d52', '#45484c', '#505357'], 0.06, ['#6b4a33'])
    bricks(c, 'stone', STONE, '#4f4a45', bh=4, bw=8)
    c.noise('ore', 16, 2, ['#6e6a66', '#7d7873', '#5f5b57'], 0.25, ['#a8735a', '#c9a061'])
    # the timber frame body with a dark interior on the front
    planks(c, 'front', cols=('#7a5634', '#6f4d2d', '#80593a'), line='#3e2a17')
    c.overlay('front', ['  ' + 'D' * 12 + '  '] * 14, {'D': '#1d1a18'})
    c.body('front', 'timber', 'timber')
    c.f('post_left', 0, 0, 2.5, 16, 1, 'post')
    c.f('post_right', 13.5, 0, 16, 16, 1, 'post')
    c.f('cam_shaft', 2.5, 12.5, 13.5, 14.5, 1.4, 'post')
    c.f('cam_left', 4, 11.5, 6, 12.5, 1.2, 'iron')
    c.f('cam_right', 10, 14.5, 12, 15.5, 1.2, 'iron')
    # left stamp fallen, right stamp lifted
    c.f('stem_left', 4.25, 5, 5.75, 11.5, 1.6, 'post')
    c.f('head_left', 3.5, 2.5, 6.5, 5, 2, 'iron')
    c.f('stem_right', 10.25, 7.5, 11.75, 12.5, 1.6, 'post')
    c.f('head_right', 9.5, 5, 12.5, 7.5, 2, 'iron')
    c.f('trough', 2.5, 0, 13.5, 2.5, 1.2, 'stone')
    c.f('ore', 3, 2.5, 13, 3, 0.9, 'ore')
    return c


def clay_kiln():
    """The silhouette of a bottle kiln in relief, bound with iron hoops, its fire mouth glowing at the foot."""
    c = Controller('clay_kiln', 103)
    bricks(c, 'brick', CLAY_BRICK, '#8a6245')
    bricks(c, 'kiln', ('#8a5434', '#7e4c2e', '#94603c'), '#4a3020', bh=3, bw=6, soot=0.35)
    c.noise('iron', 16, 2, ['#4a4d52', '#45484c', '#505357'], 0.06, ['#6b4a33'])
    c.noise('embers', 6, 2, ['#1c1a19', '#262321'], 0.35, ['#ff7a1a', '#ffb13b', '#c23d10'])
    c.grad('fire', 6, 4, FIRE)
    c.noise('dark', 8, 8, ['#1a1817', '#211e1c'])
    c.body('brick', 'brick', 'brick')
    c.f('base_left', 1.5, 0, 5.5, 8, 1.4, 'kiln')
    c.f('base_right', 10.5, 0, 14.5, 8, 1.4, 'kiln')
    c.f('over_mouth', 5.5, 4.5, 10.5, 8, 1.4, 'kiln')
    c.f('mouth_back', 5.5, 0, 10.5, 4.5, 0.1, 'dark')
    c.f('embers', 5.5, 0, 10.5, 1.2, 0.6, 'embers', glow=15)
    c.f('flame', 6.5, 1.2, 9.5, 3.5, 0.4, 'fire', glow=15)
    c.f('shoulder', 2.5, 8, 13.5, 10, 1.4, 'kiln')
    c.f('shoulder_top', 4, 10, 12, 11, 1.4, 'kiln')
    c.f('neck', 5.5, 11, 10.5, 14.5, 1.4, 'kiln')
    c.f('rim', 4.8, 14.5, 11.2, 15.5, 1.8, 'kiln')
    c.f('hoop_low', 1.3, 6, 14.7, 6.8, 1.7, 'iron')
    c.f('hoop_high', 5.3, 12.2, 10.7, 13, 1.7, 'iron')
    return c


def washing_trommel():
    """A perforated drum on its side, bound with copper hoops, under a spray pipe, over a trough of washed sand."""
    c = Controller('washing_trommel', 104)
    copper_planks(c, 'cbp')
    planks(c, 'wood')
    c.paint('drum', 16, 16, lambda x, y: hexc('#1c1d20') if x % 3 == 1 and y % 3 == 1 else
            hexc('#7d8288') if (x + y) % 5 else hexc('#8a8f96'))
    c.noise('copper', 16, 16, ['#c56b3f', '#bb6439', '#cf7446'], 0.06, ['#e2895a'])
    c.noise('water', 4, 4, ['#3f76e4', '#4a80ea'], 0.2, ['#a8c8ff'])
    c.noise('sand', 16, 2, ['#dbcf9b', '#d2c690', '#e3d8a6'], 0.1, ['#a08a5a'])
    c.body('cbp', 'cbp', 'wood')
    # the drum lies along x; its front bulges out of the block
    for i, (p, q) in enumerate(PROFILES[3]):
        e = 0.02 * i
        c.cube(f'drum_{i}', [2 + e, 8 - p * 4.3, 2.4 - q * 4.3], [14 - e, 8 + p * 4.3, 2.4 + q * 4.3],
               {'side': 'drum', 'east': 'copper', 'west': 'copper'})
    for k, u in enumerate((3, 12)):
        for i, (p, q) in enumerate(PROFILES[3]):
            r = 4.5
            c.cube(f'hoop_{k}_{i}', [16 - u - 1 + 0.02 * i, 8 - p * r, 2.5 - q * r],
                   [16 - u - 0.02 * i, 8 + p * r, 2.5 + q * r], 'copper')
    c.f('spray_pipe', 1, 14, 15, 15.2, 1.6, 'copper')
    for i, u in enumerate((4, 8, 12)):
        c.f(f'spray_{i}', u - 0.4, 13.1 - (i % 2) * 0.4, u + 0.4, 13.7 - (i % 2) * 0.4, 1.4, 'water')
    c.f('trough', 1, 0, 15, 2, 2, 'wood')
    c.f('sand', 1.5, 2, 14.5, 2.6, 1.6, 'sand')
    return c


def jig_table():
    """A jig: a water box with a screen tray over it, the ore bed on the tray, and the crank and plunger rod that
    pulse the water through it."""
    c = Controller('jig_table', 105)
    copper_planks(c, 'cbp')
    planks(c, 'wood')
    c.paint('water', 16, 8, lambda x, y: hexc('#a8c8ff') if (y == 1 and (x // 2) % 2 == 0) or
            (y == 2 and (x // 2) % 2 == 1) else hexc('#3f76e4') if (x + y) % 4 else hexc('#3a6fd8'))
    c.paint('screen', 16, 2, lambda x, y: hexc('#8c4426') if x % 2 == 0 else hexc('#c56b3f'))
    c.noise('ore', 16, 2, ['#6e6a66', '#5f5b57', '#7d7873'], 0.3, ['#d8d8d0', '#b8b8b0'])
    c.noise('iron', 16, 4, ['#4a4d52', '#45484c', '#505357'], 0.06, ['#6b4a33'])
    c.body('cbp', 'cbp', 'wood')
    c.f('box_left', 1, 1, 2.5, 8, 1.6, 'wood')
    c.f('box_right', 13.5, 1, 15, 8, 1.6, 'wood')
    c.f('box_bottom', 1, 0, 15, 1, 1.6, 'wood')
    c.f('water', 2.5, 1, 13.5, 7, 1.0, 'water')
    c.f('screen', 1, 8, 15, 9, 2, 'screen')
    c.f('ore_bed', 2, 9, 14, 10, 1.6, 'ore')
    c.f('rod', 7.4, 10, 8.6, 13.5, 1.4, 'iron')
    c.disc('crank', 8, 14, 1.6, 1.8, 'iron')
    c.f('crank_pin', 9, 14.6, 10, 15.6, 2, 'wood')
    return c


def smelting_pit():
    """A low fire mouth in fire bricks: a clay pot full of molten metal sits in a bed of embers."""
    c = Controller('smelting_pit', 106)
    bricks(c, 'brick', FIRE_BRICK, '#8a7255')
    bricks(c, 'soot', FIRE_BRICK, '#5a4a3a', soot=0.7)
    c.noise('dark', 16, 10, ['#1a1817', '#211e1c', '#161413'])
    c.noise('embers', 12, 2, ['#1c1a19', '#262321', '#121110'], 0.4, ['#ff7a1a', '#ffb13b', '#c23d10'])
    c.noise('clay', 8, 8, ['#9a6a4b', '#8e6044', '#a57455'], 0.1, ['#6e4a33'])
    c.grad('molten', 8, 4, MOLTEN)
    c.grad('fire', 4, 4, FIRE)
    c.noise('copper', 16, 2, ['#c56b3f', '#bb6439', '#cf7446'])
    c.body('brick', 'brick', 'brick')
    c.f('jamb_left', 0.5, 0, 2.5, 9, 1.5, 'soot')
    c.f('jamb_right', 13.5, 0, 15.5, 9, 1.5, 'soot')
    c.f('lintel', 0.5, 9, 15.5, 11, 1.8, 'soot')
    c.f('mouth_back', 2.5, 0, 13.5, 9, 0.1, 'dark')
    c.f('embers', 2.5, 0, 13.5, 1.5, 1.2, 'embers', glow=15)
    c.f('flame_left', 3, 1.5, 4.8, 4.5, 0.8, 'fire', glow=15)
    c.f('flame_right', 11.2, 1.5, 13, 5, 0.8, 'fire', glow=15)
    c.f('pot', 5.5, 1.5, 10.5, 6.5, 1.4, 'clay')
    c.f('pot_rim', 5, 6.5, 11, 7.5, 1.6, 'clay')
    c.f('pot_melt', 5.6, 7.5, 10.4, 7.8, 1.3, 'molten', glow=15)
    c.f('tuyere', 12, 6, 16, 7, 1.4, 'copper')
    return c


def crucible_furnace():
    """Two streams, copper and tin, pour from spouts into a glowing crucible set into the furnace; the fire burns
    in the firebox below."""
    c = Controller('crucible_furnace', 107)
    bricks(c, 'brick', FIRE_BRICK, '#8a7255')
    c.noise('clay', 16, 8, ['#9a6a4b', '#8e6044', '#a57455'], 0.1, ['#6e4a33'])
    c.grad('molten', 8, 4, ('#fff0b0', '#ffd060', '#e8a040', '#d08a30'))
    c.grad('copper_melt', 2, 4, ('#ffd0a0', '#ff9a50', '#e8642a'), jitter=0.6)
    c.grad('tin_melt', 2, 4, ('#ffffff', '#f0f0f8', '#d8dce8'), jitter=0.6)
    c.noise('copper', 8, 4, ['#c56b3f', '#bb6439', '#cf7446'], 0.05, ['#e2895a'])
    c.noise('tin', 8, 4, ['#c8ccd4', '#bcc0c8', '#d4d8e0'])
    c.noise('dark', 8, 8, ['#1a1817', '#211e1c'])
    c.grad('fire', 6, 4, FIRE)
    c.body('brick', 'brick', 'brick')
    c.f('spout_copper', 0, 14.5, 6, 16, 2, 'copper')
    c.f('stream_copper', 4.5, 11.5, 5.5, 14.5, 1.3, 'copper_melt', glow=15)
    c.f('spout_tin', 10, 14.5, 16, 16, 2, 'tin')
    c.f('stream_tin', 10.5, 11.5, 11.5, 14.5, 1.3, 'tin_melt', glow=15)
    c.f('crucible', 4.5, 6.5, 11.5, 11, 1.6, 'clay')
    c.f('crucible_foot', 5.5, 5.5, 10.5, 6.5, 1.4, 'clay')
    c.f('crucible_lip_left', 3.8, 10.2, 4.8, 12.4, 2, 'clay')
    c.f('crucible_lip_right', 11.2, 10.2, 12.2, 12.4, 2, 'clay')
    c.f('melt', 4.8, 11, 11.2, 12.2, 1.4, 'molten', glow=15)
    c.f('mouth_back', 5, 0.5, 11, 4.5, 0.1, 'dark')
    c.f('mouth_fire', 5.5, 0.5, 10.5, 3, 0.3, 'fire', glow=15)
    c.f('mouth_lintel', 4.5, 4.5, 11.5, 5.5, 1.2, 'clay')
    return c


def foundry():
    """A ladle on a crane hook tilts and pours molten bronze into an ingot mould on the casting table."""
    c = Controller('foundry', 108)
    bricks(c, 'brick', FIRE_BRICK, '#8a7255')
    copper_planks(c, 'cbp')
    c.noise('iron', 16, 8, ['#4a4d52', '#45484c', '#505357'], 0.06, ['#6b4a33'])
    c.noise('clay', 16, 4, ['#9a6a4b', '#8e6044', '#a57455'], 0.1, ['#6e4a33'])
    c.grad('molten', 8, 8, MOLTEN)
    c.noise('wood', 16, 2, ['#6b4f2e', '#5e4428'])
    c.body('brick', 'brick', 'cbp')
    c.f('table', 0.5, 0, 15.5, 4, 1.4, 'cbp')
    c.f('mould', 3, 4, 11, 5.8, 2, 'clay')
    c.f('mould_metal', 3.8, 5.8, 10.2, 6.1, 1.6, 'molten', glow=15)
    c.f('stream', 5.2, 6.1, 6.3, 10, 1.2, 'molten', glow=15)
    piv = (9.5, 11.5)
    c.f('ladle', 6, 9, 13, 13.5, 1.8, 'iron', rot=-22.5, pivot=piv)
    c.f('ladle_lip', 5, 12.5, 6.5, 13.8, 1.8, 'iron', rot=-22.5, pivot=piv)
    c.f('ladle_melt', 6.2, 13.5, 12.8, 13.8, 1.5, 'molten', glow=15, rot=-22.5, pivot=piv)
    c.f('ladle_handle', 13, 11.2, 16, 12.2, 1.2, 'wood', rot=-22.5, pivot=piv)
    c.f('hook', 9, 14, 10, 16, 1.2, 'iron')
    return c


def edge_runner_mill():
    """A millstone standing on its edge in a stone pan, its axle on the hub and the drive shaft above."""
    c = Controller('edge_runner_mill', 109)
    bricks(c, 'stone', ('#77726c', '#6e6963', '#7d7872', '#68635d'), '#45403b', bh=8, bw=8)
    c.noise('millstone', 16, 12, ['#d6d1c6', '#ccc7bc', '#dcd8ce'], 0.08, ['#a29d94'])

    def wheel(dx, dy, dist):
        a = math.degrees(math.atan2(dy, dx)) % 45
        if dist > 5.0:
            return hexc('#8f8a82')
        if dist > 1.6 and (a < 6 or a > 39):
            return hexc('#a29d94')
        return hexc('#d6d1c6') if (int(dx * 3) + int(dy * 5)) % 4 else hexc('#ccc7bc')
    c.round_image('wheel', 12, wheel)
    c.noise('iron', 8, 8, ['#4a4d52', '#45484c', '#505357'], 0.06, ['#6b4a33'])
    c.noise('log', 4, 4, ['#6b4f2e', '#5e4428', '#735532'])
    c.noise('ore', 16, 2, ['#7a4a38', '#6b4030', '#8a5640'], 0.12, ['#5e5954'])
    c.body('stone', 'stone', 'stone')
    c.f('pan', 0.5, 0, 15.5, 2.5, 2, 'stone')
    c.f('pan_ore', 1, 2.5, 15, 3, 1.6, 'ore')
    c.disc('wheel', 8, 8.5, 5.8, 1.6, 'millstone', image='wheel')
    c.disc('hub', 8, 8.5, 1.6, 2, 'iron')
    c.f('shaft', 7, 14, 9, 16, 1.2, 'log')
    c.f('arm', 7.5, 10, 8.5, 14, 1.8, 'iron')
    return c


def roasting_kiln():
    """Under a stone arch, red ore roasts on an iron grate with the fire burning below it."""
    c = Controller('roasting_kiln', 110)
    bricks(c, 'stone', STONE, '#4f4a45', bh=8, bw=8)
    bricks(c, 'arch', ('#7a756f', '#6e6963', '#857f78'), '#4f4a45', bh=3, bw=4)
    c.noise('dark', 16, 16, ['#1a1817', '#211e1c', '#161413'])
    c.noise('roast', 16, 4, ['#a8402a', '#943822', '#b84a30'], 0.15, ['#ff8a2a', '#5e2a1c'])
    c.paint('grate', 16, 2, lambda x, y: hexc('#2a2826') if x % 2 else hexc('#5c5955'))
    c.grad('fire', 12, 4, FIRE)
    c.body('stone', 'stone', 'stone')
    c.f('jamb_left', 1, 0, 3, 11, 1.6, 'arch')
    c.f('jamb_right', 13, 0, 15, 11, 1.6, 'arch')
    c.f('arch', 1, 11, 15, 13, 1.8, 'arch')
    c.f('keystone', 7, 12.5, 9, 14, 2, 'arch')
    c.f('mouth_back', 3, 0, 13, 11, 0.1, 'dark')
    c.f('fire', 3.5, 0, 12.5, 3.5, 0.6, 'fire', glow=15)
    c.f('grate', 3, 3.5, 13, 4.5, 1.4, 'grate')
    c.f('ore_low', 3.5, 4.5, 12.5, 6.5, 1.2, 'roast', glow=8)
    c.f('ore_mid', 4.5, 6.5, 11.5, 8, 1.0, 'roast', glow=8)
    c.f('ore_top', 6, 8, 10, 9, 0.8, 'roast', glow=8)
    return c


def lime_kiln():
    """A tall stone shaft kiln: white quicklime spills out of the draw arch at its foot; the charge glows in the
    shaft above."""
    c = Controller('lime_kiln', 111)
    bricks(c, 'stone', STONE, '#4f4a45', bh=8, bw=8)
    bricks(c, 'pillar', ('#9a958e', '#8c8781', '#a39e97'), '#5a554f', bh=4, bw=8)
    c.noise('dark', 8, 8, ['#1a1817', '#211e1c'])
    c.noise('lime', 16, 4, ['#f4f2ea', '#eceae2', '#ffffff'], 0.08, ['#c8c4b8'])
    c.grad('glow', 8, 4, GLOW)
    c.noise('iron', 16, 2, ['#4a4d52', '#45484c'])
    c.body('stone', 'stone', 'stone')
    # the kiln shaft narrows towards the top, with a glowing peep hole
    c.f('shaft_low', 2, 5, 14, 9, 1, 'pillar')
    c.f('shaft_mid', 3, 9, 13, 12.5, 1, 'pillar')
    c.f('shaft_top', 4.5, 12.5, 11.5, 16, 1, 'pillar')
    c.f('band', 1.8, 8.6, 14.2, 9.4, 1.3, 'iron')
    c.f('peep', 6.5, 10, 9.5, 11.5, 1.1, 'glow', glow=15)
    c.f('draw_left', 2, 0, 5, 5, 1, 'pillar')
    c.f('draw_right', 11, 0, 14, 5, 1, 'pillar')
    c.f('draw_back', 5, 0, 11, 5, 0.1, 'dark')
    c.f('lime_low', 3.5, 0, 12.5, 1.5, 2, 'lime')
    c.f('lime_mid', 5, 1.5, 11, 3, 1.7, 'lime')
    c.f('lime_top', 6.5, 3, 9.5, 4, 1.3, 'lime')
    return c


def bloomery():
    """A clay shaft furnace bound with bronze on a stone base; the glowing iron bloom sits in its tap arch, the air
    tuyere enters from the side."""
    c = Controller('bloomery', 112)
    bricks(c, 'brick', FIRE_BRICK, '#8a7255')
    c.noise('clay', 16, 16, ['#8a5a3c', '#7e5236', '#946244'], 0.08, ['#5e3a24'])
    c.use('cobble', 16, 4, c.t.cobble, [hexc(x) for x in ('#7a756f', '#6e6963', '#857f78')], hexc('#585350'))
    c.noise('bronze', 16, 2, ['#b8823a', '#c08a42'], 0.1, ['#d6a256'])
    c.noise('dark', 4, 4, ['#1a1817', '#211e1c'])
    c.noise('bloom', 4, 4, ['#ffc040', '#ff8a1a', '#ffe9a0'], 0.25, ['#c23d10', '#7a2a10'])
    c.noise('copper', 4, 2, ['#c56b3f', '#cf7446'])
    c.body('brick', 'brick', 'brick')
    c.f('base', 0, 0, 16, 3, 1.2, 'cobble')
    c.f('shaft_left', 4, 3, 6.5, 12.5, 1.5, 'clay')
    c.f('shaft_right', 9.5, 3, 12, 12.5, 1.5, 'clay')
    c.f('shaft_over_arch', 6.5, 6.5, 9.5, 12.5, 1.5, 'clay')
    c.f('arch_back', 6.5, 3, 9.5, 6.5, 0.1, 'dark')
    c.f('bloom', 6.8, 3, 9.2, 5.6, 2, 'bloom', glow=15)
    c.f('shaft_top', 5, 12.5, 11, 15, 1.5, 'clay')
    c.f('throat', 6.5, 15, 9.5, 16, 1.2, 'dark')
    c.f('band_low', 3.8, 7.5, 12.2, 8.3, 1.8, 'bronze')
    c.f('band_high', 4.8, 11.5, 11.2, 12.3, 1.8, 'bronze')
    c.f('tuyere', 12, 5, 16, 6, 1.2, 'copper')
    return c


def hammer_mill():
    """A tilt hammer: the iron head on the wooden helve has fallen on the anvil; the helve pivots on its post."""
    c = Controller('hammer_mill', 113)
    bronze_planks(c, 'bbp')
    planks(c, 'wood')
    planks(c, 'front', cols=('#8a6c40', '#84673c', '#907044'), line='#5a4426')
    c.noise('helve', 16, 2, ['#a8814e', '#9c7444', '#b08a56'], 0.04, ['#5a3e22'])
    c.noise('post', 4, 16, ['#6b4f2e', '#5e4428', '#735532'])
    c.noise('iron', 8, 8, ['#5a5d63', '#53565c', '#62656b'], 0.04, ['#7a7e84'])
    c.noise('anvil', 8, 4, ['#3a3c40', '#34363a', '#404246'])
    c.noise('bronze', 4, 4, ['#b8823a', '#c08a42', '#d6a256'])
    c.grad('hot', 4, 2, ('#ffe9a0', '#ffc040', '#ff8a1a'))
    c.body('front', 'bbp', 'wood')
    c.f('anvil_foot', 3, 0, 7, 1.5, 1.6, 'anvil')
    c.f('anvil_waist', 4, 1.5, 6, 3, 1.4, 'anvil')
    c.f('anvil_face', 1.5, 3, 8.5, 4.8, 2, 'anvil')
    c.f('anvil_horn', 0.8, 3.4, 1.5, 4.4, 1.6, 'anvil')
    c.f('workpiece', 3.5, 4.8, 6.5, 5.4, 1.6, 'hot', glow=12)
    c.f('post', 10.5, 0, 12.5, 9.5, 1.2, 'post')
    piv = (11.5, 10)
    c.f('helve', 1.5, 9.2, 15.5, 10.8, 1.7, 'helve', rot=-22.5, pivot=piv)
    c.f('head', 2.5, 7.6, 5.5, 12.6, 1.9, 'iron', rot=-22.5, pivot=piv)
    c.f('gudgeon', 10.6, 9.1, 12.4, 10.9, 2, 'bronze')
    return c


# ================================================================ stage 4: riveted iron, steam era

def jaw_crusher():
    """Two toothed jaws form a V under the eccentric shaft; ore lumps sit between them and fines trickle out at the
    bottom."""
    c = Controller('jaw_crusher', 114)
    industrial(c, 4)
    c.noise('plate', 4, 16, ['#6a6e74', '#646870', '#70747a'])
    c.paint('teeth', 2, 16, lambda x, y: hexc('#b8bcc2') if y % 2 == 0 else hexc('#4a4d52'))
    c.noise('ore', 8, 8, ['#7a4a38', '#6b4030', '#8a5640'], 0.12, ['#5e5954', '#a06a50'])
    c.noise('fines', 8, 4, ['#7a4a38', '#8a5640', '#5e5954'])
    c.noise('shaft', 16, 2, ['#8d939b', '#9aa0a8'])
    c.f('jaw_left', 4, 2.5, 6, 12.5, 1.6, 'plate', rot=-22.5, pivot=(6, 2.5))
    c.f('teeth_left', 6, 2.5, 7, 12.5, 1.8, 'teeth', rot=-22.5, pivot=(6, 2.5))
    c.f('jaw_right', 10, 2.5, 12, 12.5, 1.6, 'plate', rot=22.5, pivot=(10, 2.5))
    c.f('teeth_right', 9, 2.5, 10, 12.5, 1.8, 'teeth', rot=22.5, pivot=(10, 2.5))
    c.f('shaft', 1, 13.3, 15, 14.6, 2, 'shaft')
    c.f('lump_top', 5.5, 9.5, 10.5, 12, 1.5, 'ore')
    c.f('lump_mid', 6.5, 6, 9.5, 8.5, 1.4, 'ore')
    c.f('fines_fall', 7.4, 2, 8.6, 4.5, 0.8, 'fines')
    c.f('fines', 5, 1, 11, 2, 1.2, 'fines')
    return c


def sinter_plant():
    """The sinter strand: grate pallets carry the glowing sinter cake past the ignition hood, whose flames burn
    down onto it, over the windboxes."""
    c = Controller('sinter_plant', 115)
    industrial(c, 4)
    bricks(c, 'refractory', ('#cfc8a8', '#c6bf9e', '#d6cfb0'), '#8f8870', bh=4, bw=8, soot=0.3)
    c.paint('pallet', 16, 4, lambda x, y: hexc('#2a2826') if x % 4 == 3 else hexc('#5c5955') if y == 0 else
            hexc('#45423f'))
    c.noise('sinter', 16, 4, ['#5a3a2e', '#4e3228', '#634034'], 0.3, ['#ff8a2a', '#ffb13b', '#ffd060'])
    c.grad('flame', 16, 2, ('#ffe9a0', '#ffc040', '#ff8a1a'))
    c.noise('windbox', 4, 4, ['#3c3a38', '#42403d'])
    c.f('hood', 3, 11, 13, 14.5, 1.8, 'refractory')
    c.f('hood_flame', 3.5, 9.8, 12.5, 11, 1.3, 'flame', glow=15)
    c.f('cake', 1, 8, 15, 9.8, 1.6, 'sinter', glow=10)
    c.f('pallets', 1, 5.5, 15, 8, 2, 'pallet')
    for i, u in enumerate((2, 6.5, 11)):
        c.f(f'windbox_{i}', u, 2.5, u + 3, 5.5, 1.2, 'windbox')
        c.f(f'windbox_neck_{i}', u + 1, 1, u + 2, 2.5, 1.2, 'windbox')
    return c


def coking_oven():
    """A riveted oven door between iron buckstays, its seams glowing from the coke inside, a tie rod across."""
    c = Controller('coking_oven', 116)
    riveted(c, 'casing')
    bricks(c, 'refractory', ('#cfc8a8', '#c6bf9e', '#d6cfb0', '#bfb896'), '#8f8870', bh=4, bw=8, soot=0.25)
    c.body('refractory', 'refractory', 'casing')
    riveted(c, 'door', cols=('#4a4745', '#4f4c49'), rivet='#8a857f')
    c.paint('beam', 4, 16, lambda x, y: hexc('#2e2c2a') if x in (0, 3) else hexc('#4a4745'))
    c.noise('glow', 16, 12, ['#ffc040', '#ff8a1a', '#ffd060'])
    c.noise('iron', 16, 2, ['#5c5955', '#6a6560'])
    c.noise('coke', 4, 4, ['#2b2b2e', '#333338'], 0.1, ['#55555c'])
    c.f('beam_left', 0.5, 0, 3, 16, 2, 'beam')
    c.f('beam_right', 13, 0, 15.5, 16, 2, 'beam')
    c.f('seam_glow', 3.6, 1.6, 12.4, 13.4, 0.6, 'glow', glow=15)
    c.f('door', 4.2, 2.2, 11.8, 12.8, 1.2, 'door')
    c.f('latch_low', 3, 4.5, 13, 5.5, 1.7, 'iron')
    c.f('latch_high', 3, 9.5, 13, 10.5, 1.7, 'iron')
    c.f('tie_rod', 0, 14.2, 16, 15.2, 1.6, 'iron')
    c.f('handle', 7, 6.5, 9, 8.5, 1.6, 'coke')
    return c


def blast_furnace():
    """The outline of a blast furnace: hearth, bosh and stack bound with iron bands; glowing tuyere eyes, and molten
    iron running from the taphole into the runner."""
    c = Controller('blast_furnace', 117)
    industrial(c, 4)
    bricks(c, 'refractory', ('#cfc8a8', '#c6bf9e', '#d6cfb0', '#bfb896'), '#8f8870', bh=3, bw=6, soot=0.2)
    c.noise('iron', 16, 2, ['#5c5955', '#4a4745'], 0.05, ['#7d7873'])
    c.grad('molten', 16, 2, ('#fff0b0', '#ffc040', '#ff8a1a'))
    c.noise('dark', 4, 4, ['#141312', '#1a1817'])
    c.f('hearth', 4, 2, 12, 6, 1.2, 'refractory')
    c.f('bosh', 3, 6, 13, 8.5, 1.2, 'refractory')
    c.f('stack_low', 3.5, 8.5, 12.5, 11, 1.2, 'refractory')
    c.f('stack_mid', 4.5, 11, 11.5, 13.5, 1.2, 'refractory')
    c.f('stack_top', 5.5, 13.5, 10.5, 15, 1.2, 'refractory')
    c.f('throat', 6.5, 15, 9.5, 15.5, 1.0, 'dark')
    for i, v in enumerate((5.6, 8.3, 10.8, 13.3)):
        w = (0, 0.5, 1.0, 2)[i]
        c.f(f'band_{i}', 2.8 + w, v, 13.2 - w, v + 0.7, 1.5, 'iron')
    c.f('tuyere_left', 2, 6.5, 3, 7.5, 1.5, 'molten', glow=15)
    c.f('tuyere_right', 13, 6.5, 14, 7.5, 1.5, 'molten', glow=15)
    c.f('taphole', 7.2, 2.4, 8.8, 3.8, 1.5, 'molten', glow=15)
    c.f('tap_stream', 7.5, 1.2, 8.5, 2.4, 1.6, 'molten', glow=15)
    c.f('runner', 1.5, 1, 14.5, 1.6, 2, 'molten', glow=15)
    c.f('runner_trough', 1.2, 0, 14.8, 1, 2, 'iron')
    return c


def bessemer_converter():
    """A pear-shaped Bessemer converter, tilted on its trunnions between two stands, blowing a flame out of its
    mouth."""
    c = Controller('bessemer_converter', 118)
    industrial(c, 4)
    riveted(c, 'vessel', cols=('#7a7570', '#75706a'), rivet='#a49e98')
    c.noise('iron', 16, 2, ['#8a857f', '#7d7873'], 0.05, ['#a49e98'])
    c.noise('stand', 4, 8, ['#5a5652', '#625e5a'])
    c.grad('flame', 4, 8, ('#ffffff', '#fff3a0', '#ffd34d', '#ff9a1f', '#e8581a'))
    c.grad('mouth', 4, 2, ('#fff0b0', '#ffc040'))
    c.f('stand_left', 1, 1, 3, 8, 1.2, 'stand')
    c.f('stand_right', 13, 1, 15, 8, 1.2, 'stand')
    c.f('trunnion_left', 1.5, 6, 4.5, 8, 1.6, 'iron')
    c.f('trunnion_right', 11.5, 6, 14.5, 8, 1.6, 'iron')
    piv, rot = (8, 7), 22.5
    c.f('belly', 4.5, 2.5, 11.5, 9.5, 1.8, 'vessel', rot=rot, pivot=piv)
    c.f('bottom', 5.5, 1.5, 10.5, 2.5, 1.6, 'vessel', rot=rot, pivot=piv)
    c.f('cone', 5.5, 9.5, 10.5, 11.5, 1.8, 'vessel', rot=rot, pivot=piv)
    c.f('neck', 6.5, 11.5, 9.5, 12.8, 1.8, 'vessel', rot=rot, pivot=piv)
    c.f('ring', 4.2, 6.2, 11.8, 7.6, 2, 'iron', rot=rot, pivot=piv)
    c.f('mouth', 6.8, 12.8, 9.2, 13.3, 1.6, 'mouth', glow=15, rot=rot, pivot=piv)
    c.f('flame_core', 6.6, 13.3, 9.4, 15.6, 1.3, 'flame', glow=15, rot=rot, pivot=piv)
    c.f('flame_tip', 7.3, 15.6, 8.7, 16.6, 0.9, 'flame', glow=15, rot=rot, pivot=piv)
    return c


def steam_hammer():
    """A Nasmyth steam hammer: the steam cylinder on the crown of the frame drives the tup down onto a glowing
    workpiece on the anvil; a puff of steam escapes."""
    c = Controller('steam_hammer', 119)
    industrial(c, 4)
    riveted(c, 'frame', cols=('#77726c', '#726d67'), rivet='#a49e98')
    c.noise('tup', 8, 8, ['#8d939b', '#868c94', '#949aa2'])
    cols = [hexc(x) for x in ('#e6ebf1', '#cfd5dc', '#b3b9c1', '#959ba3')]
    c.paint('rod', 2, 8, lambda x, y: cols[x % 4])
    c.noise('anvil', 8, 4, ['#4a4c52', '#44464c'])
    c.grad('hot', 4, 2, ('#fff0b0', '#ffc040', '#ff8a1a'))
    c.noise('steam', 4, 4, ['#e8eaec', '#dfe2e5', '#f2f3f4'])
    c.noise('cylinder', 8, 4, ['#8a857f', '#7d7873', '#948f89'])
    c.f('column_left', 1.5, 1, 3.5, 13, 1.6, 'frame')
    c.f('column_right', 12.5, 1, 14.5, 13, 1.6, 'frame')
    c.f('crown', 1, 11.5, 15, 13.5, 1.6, 'frame')
    c.f('cylinder', 5, 13, 11, 15.5, 2, 'cylinder')
    c.f('rod', 7.4, 8, 8.6, 11.5, 1.4, 'rod')
    c.f('tup', 5, 4.5, 11, 8, 2, 'tup')
    c.f('workpiece', 6, 3.5, 10, 4.5, 1.8, 'hot', glow=15)
    c.f('anvil', 4, 1, 12, 3.5, 2, 'anvil')
    c.f('steam_a', 11.3, 13.4, 13.3, 15.2, 1.5, 'steam')
    c.f('steam_b', 12.8, 14.6, 14.4, 15.8, 1.1, 'steam')
    return c


def blowing_engine():
    """A walking beam rocking over two cylinders: the large blowing cylinder on one side, the steam cylinder on the
    other, and a gust of air leaving the air main."""
    c = Controller('blowing_engine', 121)
    industrial(c, 4)
    riveted(c, 'cyl', cols=('#77726c', '#726d67'), rivet='#a49e98', w=6, h=8)
    c.noise('iron', 16, 2, ['#5c5955', '#4a4745'], 0.05, ['#7d7873'])
    c.noise('dark', 4, 12, ['#2e2c2a', '#34312e'])
    c.noise('air', 4, 4, ['#cfe8f2', '#dff0f6', '#bfe0ec'])
    c.noise('rod', 2, 6, ['#5c5955', '#4a4745'])
    c.f('blowing_cyl', 9.5, 1, 14.5, 9, 1.4, 'cyl')
    c.f('steam_cyl', 2, 1, 5.5, 7, 1.4, 'cyl')
    c.f('column', 7.4, 1, 8.6, 12, 1.6, 'dark')
    c.f('beam', 2, 12, 14, 13.2, 2, 'iron')
    c.f('rod_a', 11.6, 9, 12.4, 12, 1.8, 'rod')
    c.f('rod_b', 3.4, 7, 4.2, 12, 1.8, 'rod')
    c.f('gust', 12.5, 13.8, 14.5, 15.4, 1.2, 'air')
    return c


def boiler():
    """A vertical boiler: the riveted shell with iron bands on a brick firebox whose door glows, a steam dome with a
    gauge, the chimney beside it, and steam escaping from the safety valve."""
    c = Controller('boiler', 120)
    industrial(c, 4)
    riveted(c, 'shell', cols=('#77726c', '#726d67'), rivet='#a49e98')
    bricks(c, 'refractory', ('#cfc8a8', '#c6bf9e', '#d6cfb0', '#bfb896'), '#8f8870', bh=2, bw=4, soot=0.2)
    c.noise('iron', 16, 2, ['#5c5955', '#4a4745'], 0.05, ['#7d7873'])
    c.noise('dark', 4, 8, ['#2e2c2a', '#34312e'])
    c.grad('fire', 4, 2, FIRE)
    c.noise('steam', 4, 4, ['#e8eaec', '#dfe2e5', '#f2f3f4'])
    c.f('firebox', 3, 1, 13, 4, 1.2, 'refractory')
    c.f('fire_door', 6.5, 1.6, 9.5, 3.2, 1.5, 'fire', glow=15)
    c.f('shell', 4, 4, 12, 11.5, 1.6, 'shell')
    c.f('band_low', 3.7, 5.5, 12.3, 6.2, 1.9, 'iron')
    c.f('band_high', 3.7, 9.3, 12.3, 10, 1.9, 'iron')
    c.f('crown', 4.5, 11.5, 11.5, 12.3, 1.6, 'iron')
    c.f('dome', 6.5, 12.3, 9.5, 13.8, 1.6, 'shell')
    c.f('chimney', 11.8, 11.5, 13.2, 15.5, 1.4, 'dark')
    c.f('gauge', 5.2, 7, 7.2, 9, 2, 'iron')
    c.f('valve', 7.6, 13.8, 8.4, 14.5, 1.4, 'iron')
    c.f('steam_a', 6.8, 14.3, 8.8, 15.8, 1.2, 'steam')
    c.f('steam_b', 5.3, 14.8, 6.9, 15.6, 0.9, 'steam')
    return c


def jumbo_dynamo():
    """Edison's Jumbo: the flywheel of the steam engine on the left, on the right the long field magnets, two copper
    coils above one another in an iron yoke with the armature between them, and a glowing bulb on top."""
    c = Controller('jumbo_dynamo', 122)
    industrial(c, 4)

    def coil(x, y):
        col = hexc(('#e2895a', '#c56b3f', '#8c4426')[x % 3])
        return shade(col, 0.8) if y == 3 else shade(col, 1.1) if y == 0 else col
    c.paint('coil', 8, 4, coil)
    c.noise('iron', 16, 9, ['#6a6560', '#625d58'], 0.05, ['#8a857f'])
    c.noise('dark', 16, 2, ['#3a3734', '#34312e'])

    def wheel(dx, dy, dist):
        if dist > 3.2:
            return hexc('#8a857f')
        if dist < 1.2:
            return hexc('#c3cad2')
        return hexc('#77726c') if abs(dx) < 0.9 or abs(dy) < 0.9 else hexc('#1e1c1b')
    c.round_image('wheel', 10, wheel)
    c.noise('rim', 16, 9, ['#77726c', '#6e6963'])

    def armature(dx, dy, dist):
        return hexc('#e6ebf1') if dist < 0.8 else hexc('#b3b9c1') if int(dx + dy + 8) % 2 else hexc('#8a4a2c')
    c.round_image('armature', 6, armature)
    c.noise('bulb', 4, 4, ['#fff3a0', '#ffe680', '#fffbe0'])
    c.flat('socket', 4, 2, '#b8823a')
    c.f('bed', 1.5, 1, 14.5, 2.5, 1.8, 'iron')
    c.disc('wheel', 4.6, 6.6, 4, 1.6, 'rim', image='wheel')
    c.f('coil_low', 8.8, 3, 13.4, 5.4, 1.8, 'coil')
    c.f('coil_high', 8.8, 8, 13.4, 10.4, 1.8, 'coil')
    c.f('yoke', 13.4, 2.5, 14.8, 11, 2, 'iron')
    c.disc('armature', 10.6, 6.7, 1.7, 1.4, 'rim', image='armature')
    c.f('shaft', 5, 6.3, 9.2, 7.1, 1, 'dark')
    c.f('socket', 9.7, 10.4, 11.5, 11.4, 1.2, 'socket')
    c.f('bulb', 9.3, 11.4, 11.9, 14, 1.6, 'bulb', glow=15)
    return c


# ================================================================ stage 5: steel

def ball_mill():
    """The end of the mill drum: a girth gear round it, the charge of steel balls inside, and the blue pinion that
    drives it."""
    c = Controller('ball_mill', 120)
    industrial(c, 5)

    def charge(dx, dy, dist):
        if dist > 4.6:
            return hexc('#4a4e54')
        x, y = int(dx + 6), int(dy + 6)
        lx, ly = x % 3, (y + (x // 3) % 2) % 3
        if lx == 2 or ly == 2:
            return hexc('#1c1d20')
        return hexc('#e4e9ee') if lx == 0 and ly == 1 else hexc('#9aa0a8')
    c.round_image('charge', 12, charge)
    c.noise('gear', 8, 4, ['#6a7078', '#626870', '#737a82'])
    c.noise('rim', 16, 16, ['#4a4e54', '#45494f'])
    panel(c, 'blue', '#3e6eb4', '#335b95', '#244069', '#1c3354', w=8, h=8)
    c.disc('rim', 8, 8.5, 6.2, 1.2, 'rim')
    c.disc('charge', 8, 8.5, 5.2, 1.6, 'rim', image='charge')
    for i, (du, dv) in enumerate(((0, 1), (0.72, 0.72), (1, 0), (0.72, -0.72), (0, -1), (-0.72, -0.72), (-1, 0),
                                  (-0.72, 0.72))):
        u, v = 8 + du * 6.6, 8.5 + dv * 6.6
        c.f(f'tooth_{i}', u - 0.8, v - 0.8, u + 0.8, v + 0.8, 1.4, 'gear')
    c.disc('pinion', 13, 2.8, 1.8, 2, 'blue')
    return c


def leaching_plant():
    """A tank window onto red-brown slurry stirred by an impeller, its drive motor on top."""
    c = Controller('leaching_plant', 121)
    industrial(c, 5)
    panel(c, 'steel', '#ced5df', '#b3b9c1', '#797d83', '#62666b', w=16, h=16)

    def slurry(x, y):
        if y <= 1:
            return hexc('#1c1d20')
        if y == 2:
            return hexc('#c06a48')
        return hexc('#8a3b22') if (x * 3 + y * 5) % 7 else hexc('#a24a2c')
    c.paint('slurry', 12, 12, slurry)
    cols = [hexc(x) for x in ('#e6ebf1', '#cfd5dc', '#b3b9c1', '#959ba3')]
    c.paint('rod', 2, 12, lambda x, y: cols[x % 4])
    c.noise('blade', 8, 2, ['#3a3d42', '#36393e'])
    panel(c, 'blue', '#3e6eb4', '#335b95', '#244069', '#1c3354', w=8, h=8)
    c.f('tank_left', 2, 1.5, 3.5, 12.5, 1.4, 'steel')
    c.f('tank_right', 12.5, 1.5, 14, 12.5, 1.4, 'steel')
    c.f('tank_bottom', 2, 1, 14, 2, 1.4, 'steel')
    c.f('tank_top', 2, 11.5, 14, 12.5, 1.4, 'steel')
    c.f('slurry', 3.5, 2, 12.5, 11.5, 0.6, 'slurry')
    c.f('shaft', 7.4, 4, 8.6, 13, 1.3, 'rod')
    c.f('blades', 4.5, 4, 11.5, 5.5, 1.3, 'blade')
    c.f('motor', 5.5, 12.5, 10.5, 15, 2, 'blue')
    return c


def calciner():
    """A cyclone cone takes the hot gas from the furnace, whose window glows on the left; white alumina pours out
    of the cone into a heap."""
    c = Controller('calciner', 122)
    industrial(c, 5)
    panel(c, 'steel', '#ced5df', '#b3b9c1', '#797d83', '#62666b', w=16, h=16)
    c.noise('pipe', 16, 4, ['#9aa0a8', '#a3a9b1', '#959ba3'])
    c.grad('glow', 4, 8, ('#ffe9a0', '#ffc040', '#ff8a1a', '#e8581a'))
    c.noise('alumina', 16, 4, ['#f4f6f8', '#eceff2', '#ffffff'], 0.05, ['#c8ccd0'])
    c.f('window_frame', 1.5, 3, 5, 12, 1.0, 'steel')
    c.f('window', 2.2, 3.7, 4.3, 11.3, 1.2, 'glow', glow=15)
    c.f('duct', 4, 11.5, 7, 13, 1.4, 'pipe')
    c.f('cone_top', 6.5, 10, 14, 13, 1.8, 'steel')
    c.f('cone_1', 7.5, 8, 13, 10, 1.6, 'steel')
    c.f('cone_2', 8.5, 6, 12, 8, 1.4, 'steel')
    c.f('cone_3', 9.5, 4.5, 11, 6, 1.2, 'steel')
    c.f('outlet', 9.5, 13, 11, 15.5, 1.2, 'pipe')
    c.f('powder', 9.8, 2, 10.7, 4.5, 1.0, 'alumina')
    c.f('heap', 7.5, 1, 13, 2, 1.6, 'alumina')
    return c


def electrolytic_cell():
    """Carbon anodes on copper stems hang from the busbar into the glowing molten bath of the steel pot."""
    c = Controller('electrolytic_cell', 123)
    industrial(c, 5)
    c.noise('copper', 16, 6, ['#c56b3f', '#bb6439', '#cf7446'], 0.06, ['#e2895a'])
    c.noise('carbon', 16, 6, ['#2a2a2c', '#303033', '#262628'], 0.05, ['#45454a'])
    c.grad('bath', 16, 2, ('#fff0b0', '#ffc040', '#ff8a1a'))
    c.paint('pot', 16, 4, lambda x, y: hexc('#797d83') if x % 3 == 2 else hexc('#b3b9c1') if y == 0 else
            hexc('#9aa0a8'))
    c.noise('crust', 16, 2, ['#d8d4cc', '#c8c4bc'])
    c.f('busbar', 1, 12.5, 15, 14.5, 2, 'copper')
    for i, u in enumerate((2.5, 6.5, 10.5)):
        c.f(f'stem_{i}', u + 1, 8, u + 2, 12.5, 1.6, 'copper')
        c.f(f'anode_{i}', u, 4, u + 3, 8.5, 1.8, 'carbon')
    c.f('bath', 1.5, 3.4, 14.5, 4.6, 1.2, 'bath', glow=15)
    c.f('crust', 1.5, 4.6, 14.5, 5, 1.0, 'crust')
    c.f('pot', 1, 0.5, 15, 3.4, 2, 'pot')
    return c


def extrusion_press():
    """The die plate of the press with its four tie-rod nuts; a bright aluminium I-profile comes out of the die."""
    c = Controller('extrusion_press', 124)
    industrial(c, 5)
    c.noise('die', 16, 16, ['#3a3d42', '#36393e', '#404349'])
    chrome(c, 'alu', 8, 8)
    c.noise('nut', 4, 4, ['#8d939b', '#9aa0a8', '#ced5df'])
    c.noise('shadow', 10, 10, ['#141516', '#18191b'])
    c.f('die', 2.5, 2.5, 13.5, 13.5, 0.8, 'die')
    c.f('opening', 3.8, 3.8, 12.2, 12.2, 0.1, 'shadow', z=-0.8)
    c.f('flange_top', 4.3, 10, 11.7, 11.7, 2, 'alu')
    c.f('web', 7.1, 6, 8.9, 10, 2, 'alu')
    c.f('flange_bottom', 4.3, 4.3, 11.7, 6, 2, 'alu')
    for i, (u, v) in enumerate(((1.2, 1.2), (12.8, 1.2), (1.2, 12.8), (12.8, 12.8))):
        c.f(f'nut_{i}', u, v, u + 2, v + 2, 1.6, 'nut')
    return c


# ================================================================ stage 6: aluminium

def magnet_separator():
    """A red horseshoe magnet with bright poles; dark ilmenite grains cling to the poles above a bin of sand."""
    c = Controller('magnet_separator', 125)
    industrial(c, 6)
    panel(c, 'red', '#e8644d', '#cf443f', '#a8352f', '#7a2622', w=16, h=16)
    chrome(c, 'pole', 8, 4)
    c.noise('grains', 4, 4, ['#1a1a1c', '#2a2a2e', '#121214'])
    c.noise('sand', 16, 2, ['#dbcf9b', '#d2c690', '#e3d8a6'], 0.2, ['#2a2a2e'])
    c.f('bow', 3, 12, 13, 14.5, 2, 'red')
    c.f('bow_top', 4.5, 14.5, 11.5, 15.3, 2, 'red')
    c.f('arm_left', 3, 6.5, 6, 12, 2, 'red')
    c.f('arm_right', 10, 6.5, 13, 12, 2, 'red')
    c.f('pole_left', 3, 4.5, 6, 6.5, 2, 'pole')
    c.f('pole_right', 10, 4.5, 13, 6.5, 2, 'pole')
    for i, (u, v) in enumerate(((3.5, 3.6), (5, 3.2), (4.2, 2.6), (10.5, 3.4), (11.8, 3.6), (11, 2.7))):
        c.f(f'grain_{i}', u, v, u + 0.8, v + 0.8, 1.4, 'grains')
    c.f('bin', 1.5, 0.5, 14.5, 1.6, 1.6, 'sand')
    return c


def slag_furnace():
    """A window into the furnace shows the two layers of the melt, dark slag over glowing iron; slag runs from the
    tap into a slag pot."""
    c = Controller('slag_furnace', 126)
    industrial(c, 6)
    panel(c, 'alu', '#eef1f4', '#c9cfd6', '#aab1ba', '#7f868f', w=16, h=16)
    c.grad('iron_melt', 16, 4, ('#fff0b0', '#ffc040', '#ff8a1a'))
    c.noise('slag', 16, 4, ['#2e3a34', '#26302b', '#36443c'], 0.2, ['#ff8a1a', '#5a7062'])
    c.noise('dark', 16, 4, ['#141516', '#18191b'])
    c.noise('pot', 8, 4, ['#3a3d42', '#36393e'])
    c.f('frame_left', 1.5, 5, 3, 14, 1.4, 'alu')
    c.f('frame_right', 13, 5, 14.5, 14, 1.4, 'alu')
    c.f('frame_top', 1.5, 13, 14.5, 14.5, 1.4, 'alu')
    c.f('frame_bottom', 1.5, 4, 14.5, 5, 1.4, 'alu')
    c.f('space', 3, 10.5, 13, 13, 0.1, 'dark')
    c.f('slag', 3, 8, 13, 10.5, 0.8, 'slag', glow=6)
    c.f('iron', 3, 5, 13, 8, 0.8, 'iron_melt', glow=15)
    c.f('spout', 9, 3, 13, 4, 2, 'pot')
    c.f('slag_stream', 9.5, 1.8, 10.5, 3, 1.4, 'slag', glow=6)
    c.f('slag_pot', 8, 0.5, 13, 1.8, 1.6, 'pot')
    return c


def chlorinator():
    """A tall sight-glass column full of yellow-green chlorine bubbling up through the bed; the gas comes in by a
    pipe with the yellow gas marking at the bottom; hazard stripes."""
    c = Controller('chlorinator', 127)
    industrial(c, 6)
    panel(c, 'alu', '#eef1f4', '#c9cfd6', '#aab1ba', '#7f868f', w=16, h=16)

    def gas(x, y):
        if (x, y) in ((1, 2), (3, 5), (2, 8), (1, 11), (3, 13), (2, 4), (1, 9)):
            return hexc('#f4ffd0')
        return hexc('#b8d84a') if (x + y) % 3 else hexc('#a8c83a')
    c.paint('gas', 5, 14, gas)
    c.noise('pipe', 8, 2, ['#9aa0a8', '#a3a9b1'])
    c.paint('port', 2, 2, lambda x, y: hexc('#ffe65a'))
    c.paint('hazard', 16, 2, lambda x, y: hexc('#ffc440') if ((x + y) // 2) % 2 == 0 else hexc('#2a2c30'))
    c.f('column_left', 4.5, 1.5, 5.5, 14.5, 1.4, 'alu')
    c.f('column_right', 10.5, 1.5, 11.5, 14.5, 1.4, 'alu')
    c.f('flange_bottom', 4, 1.2, 12, 2.4, 1.8, 'alu')
    c.f('flange_top', 4, 13.6, 12, 14.8, 1.8, 'alu')
    c.f('gas', 5.5, 2.4, 10.5, 13.6, 0.9, 'gas')
    c.f('inlet', 11.5, 3, 15, 4.2, 1.4, 'pipe')
    c.f('inlet_mark', 13, 2.8, 14.6, 4.4, 1.6, 'port')
    c.f('offgas', 7.4, 14.8, 8.6, 15.5, 1.2, 'pipe')
    c.f('hazard', 1, 0.2, 15, 1.2, 0.6, 'hazard')
    return c


def air_separator():
    """A tall white cold box full of sieve trays, frosted at the foot; the oxygen leaves by a blue pipe at the bottom,
    the argon by a yellow one at the side."""
    c = Controller('air_separator', 154)
    industrial(c, 6)
    panel(c, 'alu', '#eef1f4', '#c9cfd6', '#aab1ba', '#7f868f', w=16, h=16)
    c.grad('cold', 6, 12, ('#cfe6f7', '#8fc4ec', '#5a9fdc'))
    c.paint('tray', 6, 2, lambda x, y: hexc('#5c6570') if x % 2 else hexc('#aab1ba'))
    c.noise('frost', 12, 3, ['#ffffff', '#eaf5fc', '#d8ecf8'])
    c.noise('oxygen', 5, 2, ['#78c4ff', '#66b4f0'])
    c.noise('argon', 5, 2, ['#ffe65a', '#f0d84a'])
    c.f('column', 4, 1, 12, 15, 1.2, 'alu')
    c.f('window', 5, 2.5, 11, 14, 1.4, 'cold', glow=6)
    for k, v in enumerate((4.5, 7, 9.5, 12)):
        c.f(f'tray_{k}', 5, v, 11, v + 0.8, 1.6, 'tray')
    c.f('cap', 5, 15, 11, 16, 1.2, 'alu')
    c.f('frost', 3, 1, 13, 2.6, 1.8, 'frost')
    c.f('oxygen', 11, 3.6, 15, 5, 1.5, 'oxygen')
    c.f('argon', 11, 8.2, 15, 9.6, 1.5, 'argon')
    return c


def electrolyzer():
    """Two gas tubes over a glass cell of water: bubbles rise at the grey and the red electrode, blue and white gas
    collects above them, and a yellow bolt between them says what does the work."""
    c = Controller('electrolyzer', 155)
    industrial(c, 5)
    c.noise('steel', 14, 3, ['#b3b9c1', '#a7adb6', '#bfc5cd'])
    c.paint('water', 12, 9, lambda x, y: hexc('#bfe6f7') if (x * 5 + y * 3) % 11 == 0 else
            hexc('#3f8fc4') if (x + y) % 4 else hexc('#4a9bd0'))
    c.grad('hydrogen', 4, 4, ('#ffffff', '#dfeaf2', '#c4d6e2'))
    c.grad('oxygen', 4, 4, ('#a8dcff', '#78c4ff', '#5aaae6'))
    c.noise('cathode', 2, 8, ['#4a4c52', '#55585f'])
    c.noise('anode', 2, 8, ['#c0523a', '#ad4832'])
    c.flat('bolt', 3, 4, '#ffd23c')
    c.f('base', 1, 1, 15, 3, 1.6, 'steel')
    c.f('water', 2, 3, 14, 10, 1.0, 'water', glow=4)
    c.f('tube_left', 3, 10, 7, 13.5, 1.2, 'hydrogen')
    c.f('tube_right', 9, 10, 13, 13.5, 1.2, 'oxygen')
    c.f('lid', 1.5, 13.5, 14.5, 15, 1.6, 'steel')
    c.f('cathode', 4, 3, 6, 9.5, 1.4, 'cathode')
    c.f('anode', 10, 3, 12, 9.5, 1.4, 'anode')
    c.f('bolt_top', 7.6, 6.5, 9, 9, 1.6, 'bolt', glow=12, rot=22.5)
    c.f('bolt_bottom', 7, 4, 8.4, 6.8, 1.6, 'bolt', glow=12, rot=22.5)
    return c


def chemical_reactor():
    """A round-bottomed reactor vessel: green liquid behind a round sight glass, a stirrer motor on top, and two
    pipes, one yellow for sulfur and one red for acid, running into it."""
    c = Controller('chemical_reactor', 156)
    industrial(c, 5)
    c.noise('vessel', 12, 12, ['#c4c8ce', '#d2d6dc', '#b8bdc4'], 0.03, ['#7e8288'])
    c.round_image('glass', 8, lambda dx, dy, r: hexc('#5c6068') if r > 3.2 else hexc('#eafbe0') if (dx, dy) in (
        (-1.5, -0.5), (1.5, -1.5), (0.5, 0.5)) else hexc('#7ed04a') if dy < 1 else hexc('#c8e4ea'))
    c.noise('sulfur', 5, 2, ['#e8cf3a', '#d9bf2c'])
    c.noise('acid', 5, 2, ['#c8463a', '#b53c31'])
    c.noise('motor', 6, 3, ['#335b95', '#3e6eb4'])
    c.noise('shaft', 2, 2, ['#8a9098', '#7e848c'])
    c.disc('vessel', 8, 6.6, 5.6, 1.4, 'vessel')
    c.disc('glass', 8, 6.6, 3.4, 1.8, 'glass', glow=8, image='glass')
    c.f('shaft', 7.2, 11.8, 8.8, 13, 1.2, 'shaft')
    c.f('motor', 5, 13, 11, 15.4, 1.6, 'motor')
    c.f('sulfur', 1, 9.4, 4, 10.8, 1.6, 'sulfur')
    c.f('acid', 12, 9.4, 15, 10.8, 1.6, 'acid')
    return c


def haber_bosch_converter():
    """The tall, thick-walled converter with bolted flanges, a glowing seam of catalyst down its middle, the blue
    nitrogen and white hydrogen coming in on the left and the green ammonia leaving on the right."""
    c = Controller('haber_bosch_converter', 157)
    industrial(c, 6)
    c.paint('wall', 6, 14, lambda x, y: hexc('#d8dde3') if x == 1 else hexc('#7f868f') if x == 5 else hexc('#b3bac3'))
    c.paint('flange', 8, 2, lambda x, y: hexc('#50555c') if x % 2 else hexc('#9aa1aa'))
    c.grad('catalyst', 2, 8, ('#ffb060', '#ff8a30', '#d85a18'))
    c.noise('nitrogen', 5, 2, ['#6f9ae0', '#628cd2'])
    c.noise('hydrogen', 5, 2, ['#f2f6fa', '#dfe6ee'])
    c.noise('ammonia', 5, 2, ['#7ccfa4', '#6cc096'])
    c.f('column', 5, 1, 11, 15, 1.4, 'wall')
    for k, v in enumerate((1, 7.3, 13.6)):
        c.f(f'flange_{k}', 4, v, 12, v + 1.4, 1.9, 'flange')
    c.f('catalyst_low', 7.2, 3, 8.8, 6.8, 1.7, 'catalyst', glow=12)
    c.f('catalyst_high', 7.2, 9.2, 8.8, 13, 1.7, 'catalyst', glow=12)
    c.f('nitrogen', 1, 10.4, 5, 11.8, 1.2, 'nitrogen')
    c.f('hydrogen', 1, 4.4, 5, 5.8, 1.2, 'hydrogen')
    c.f('ammonia', 11, 4.4, 15, 5.8, 1.2, 'ammonia')
    return c


def steam_cracker():
    """The firebox of a cracking furnace: a coil of glowing tubes over a row of blue burner flames, framed in
    refractory brick, with the flue on top."""
    c = Controller('steam_cracker', 158)
    industrial(c, 6)
    bricks(c, 'brick', FIRE_BRICK, '#8a7050')
    c.flat('dark', 12, 11, '#2a1a14')
    c.grad('tube', 10, 2, ('#ffc070', '#f08030'))
    c.grad('flame', 2, 3, ('#7fb8ff', '#4a86f0', '#e8f4ff'))
    c.noise('flue', 4, 3, ['#7f868f', '#747b84'])
    c.f('hearth', 1.5, 1, 14.5, 2.5, 1.6, 'brick')
    c.f('wall_left', 1.5, 2.5, 3, 12.5, 1.6, 'brick')
    c.f('wall_right', 13, 2.5, 14.5, 12.5, 1.6, 'brick')
    c.f('roof', 1.5, 12.5, 14.5, 13.8, 1.6, 'brick')
    c.f('firebox', 3, 2.5, 13, 12.5, 0.4, 'dark')
    c.f('flue', 6, 13.8, 10, 16, 1.4, 'flue')
    for k, v in enumerate((6, 8, 10)):
        c.f(f'tube_{k}', 3.5, v, 12.5, v + 1, 1.2, 'tube', glow=13)
    c.f('bend_right', 11.5, 7, 12.5, 8, 1.2, 'tube', glow=13)
    c.f('bend_left', 3.5, 9, 4.5, 10, 1.2, 'tube', glow=13)
    for k, u in enumerate((3.8, 6, 8.2, 10.4)):
        c.f(f'flame_{k}', u, 2.5, u + 1.6, 5, 1.0, 'flame', glow=15)
    return c


def kroll_reactor():
    """A sealed retort with glowing heater bands round it and a bolted lid with two feed pipes, gas and fluid."""
    c = Controller('kroll_reactor', 128)
    industrial(c, 6)
    c.paint('retort', 16, 16, lambda x, y: hexc('#8f969e') if x % 4 else hexc('#a0a7af'))
    c.grad('heat', 16, 2, ('#ffb040', '#ff8a1a', '#e8581a'))
    c.paint('lid', 16, 2, lambda x, y: hexc('#eef1f4') if x % 3 == 1 and y == 0 else hexc('#aab1ba'))
    c.noise('gas', 2, 4, ['#ffe65a', '#f0d84a'])
    c.noise('fluid', 2, 4, ['#6eebeb', '#5ad8d8'])
    c.f('retort', 4, 1, 12, 13, 1.5, 'retort')
    for i, v in enumerate((3, 6, 9)):
        c.f(f'heater_{i}', 3.5, v, 12.5, v + 1.2, 1.9, 'heat', glow=15)
    c.f('lid', 3, 13, 13, 14.6, 2, 'lid')
    c.f('pipe_gas', 5, 14.6, 6.4, 16, 1.4, 'gas')
    c.f('pipe_fluid', 9.6, 14.6, 11, 16, 1.4, 'fluid')
    return c


def vacuum_remelter():
    """A titanium electrode is melted by the arc into a water-cooled copper crucible; the dial of the vacuum gauge
    reads near zero."""
    c = Controller('vacuum_remelter', 129)
    industrial(c, 6)
    c.noise('copper', 16, 8, ['#c56b3f', '#bb6439', '#cf7446'], 0.05, ['#e2895a'])
    c.noise('cooling', 16, 2, ['#78c4ff', '#5aa8e8'])
    c.paint('electrode', 4, 8, lambda x, y: hexc(('#b8c0cc', '#a3afbd', '#8f9aa8', '#7f8c9c')[x % 4]))
    c.grad('arc', 4, 2, ('#ffffff', '#d0ecff', '#a8dcff'))
    c.grad('ingot', 16, 2, ('#fff0b0', '#ffc040'))
    dial(c, 'gauge', ['AWWA', 'RRWW', 'WWWW', 'AWWA'])
    c.noise('post', 2, 16, ['#aab1ba', '#c9cfd6'])
    c.f('post_left', 1.5, 5, 2.5, 15, 1.0, 'post')
    c.f('crucible', 3, 0.5, 13, 5, 1.6, 'copper')
    c.f('coil_low', 2.8, 1.5, 13.2, 2.1, 2, 'cooling')
    c.f('coil_high', 2.8, 3.2, 13.2, 3.8, 2, 'cooling')
    c.f('ingot', 3.6, 5, 12.4, 5.5, 1.4, 'ingot', glow=15)
    c.f('arc', 6.5, 5.5, 9.5, 6.5, 1.2, 'arc', glow=15)
    c.f('electrode', 6.5, 6.5, 9.5, 14, 1.5, 'electrode')
    c.f('ram', 7.4, 14, 8.6, 15.5, 1.2, 'post')
    c.f('gauge', 10.5, 10, 14.5, 14, 1.0, 'gauge')
    return c


def rolling_mill():
    """Two big rolls between the blue mill housings squeeze a bright strip of metal that runs through between
    them."""
    c = Controller('rolling_mill', 130)
    industrial(c, 6)
    panel(c, 'blue', '#3e6eb4', '#335b95', '#244069', '#1c3354', w=16, h=16)
    chrome(c, 'roll', 16, 8)

    def roll(dx, dy, dist):
        if dist > 2.9:
            return hexc('#6a7078')
        if dist < 1.2:
            return hexc('#2a2c30')
        return hexc('#e4e9ee') if dx < -0.5 and dy > 0.5 else hexc('#c3cad2') if dist < 2.2 else hexc('#a2a9b2')
    c.round_image('roll_end', 8, roll)
    c.paint('strip', 16, 2, lambda x, y: hexc('#f4f6f8') if y == 0 else hexc('#c9cfd6'))
    c.f('housing_left', 1, 1, 3, 15, 1.4, 'blue')
    c.f('housing_right', 13, 1, 15, 15, 1.4, 'blue')
    c.disc('roll_top', 8, 11.6, 3.4, 1.6, 'roll', image='roll_end')
    c.disc('roll_bottom', 8, 4.4, 3.4, 1.6, 'roll', image='roll_end')
    c.f('strip', 0.5, 7.6, 15.5, 8.4, 2, 'strip')
    return c


# ================================================================ stage 7: titanium

def arc_furnace():
    """Three graphite electrodes in copper clamps reach down into the furnace; blue-white arcs burn between their
    tips and the glowing melt."""
    c = Controller('arc_furnace', 131)
    industrial(c, 6)  # a stage 6 machine since silicon starts there
    c.stripes('graphite', 4, 16, ['#7a7a80', '#606066', '#525258', '#45454a'], vertical=True)
    c.noise('copper', 4, 2, ['#c56b3f', '#cf7446', '#e2895a'])
    c.grad('arc', 4, 4, ('#ffffff', '#f0e8ff', '#c8b0ff', '#9a7aff'))
    c.grad('melt', 16, 4, ('#fff0b0', '#ffd060', '#ff8a1a'))
    bricks(c, 'refractory', ('#c4b8a8', '#bcae9c', '#cabfb0'), '#8a7c6c', bh=2, bw=4, w=16, h=4)
    for i, u in enumerate((2.8, 7, 11.2)):
        c.f(f'electrode_{i}', u, 6.5, u + 2, 15, 1.6, 'graphite')
        c.f(f'clamp_{i}', u - 0.3, 11.5, u + 2.3, 13, 1.9, 'copper')
        c.f(f'arc_{i}', u + 0.2, 4.2, u + 1.8, 6.5, 1.2, 'arc', glow=15)
    c.f('melt', 1.8, 2, 14.2, 4.2, 1.0, 'melt', glow=15)
    c.f('shell', 1, 1, 15, 2, 1.6, 'refractory')
    c.f('shell_left', 1, 2, 1.8, 4.6, 1.6, 'refractory')
    c.f('shell_right', 14.2, 2, 15, 4.6, 1.6, 'refractory')
    return c


def carbon_oven():
    """A tube furnace with three heating zones that glow hotter along the tube; white precursor fibre unwinds from
    one spool, black carbon fibre winds onto the other."""
    c = Controller('carbon_oven', 132)
    industrial(c, 7)
    panel(c, 'ti', '#a3afbd', '#7f8c9c', '#4b5563', '#313842', w=16, h=8)
    c.flat('zone_1', 4, 4, '#c8401a')
    c.flat('zone_2', 4, 4, '#ff8a1a')
    c.flat('zone_3', 4, 4, '#ffe9a0')
    c.stripes('white', 4, 4, ['#f0f0ea', '#d4d4cc'])
    c.stripes('black', 4, 4, ['#1c1c1e', '#3a3a40'])
    c.noise('flange', 6, 4, ['#c9cfd6', '#b8c0cc'])
    c.flat('fibre_w', 2, 2, '#f0f0ea')
    c.flat('fibre_b', 2, 4, '#101012')
    c.f('tube', 0.5, 5.5, 15.5, 9.5, 1.4, 'ti')
    for i, u in enumerate((1.8, 6.2, 10.6)):
        c.f(f'zone_{i}', u, 6.3, u + 3.6, 8.7, 1.7, f'zone_{i + 1}', glow=15)
    for side, u, mat, fibre in (('left', 1, 'white', 'fibre_w'), ('right', 10.6, 'black', 'fibre_b')):
        c.f(f'spool_{side}', u + 0.6, 11, u + 3.8, 14.4, 1.6, mat)
        c.f(f'spool_{side}_a', u, 10.4, u + 4.4, 11, 2, 'flange')
        c.f(f'spool_{side}_b', u, 14.4, u + 4.4, 15, 2, 'flange')
        c.f(f'fibre_{side}', u + 2, 9.5, u + 2.5, 10.4, 1.0, fibre)
    c.f('leg_left', 2.5, 1, 4, 5.5, 1.0, 'ti')
    c.f('leg_right', 12, 1, 13.5, 5.5, 1.0, 'ti')
    return c


def resin_reactor():
    """A jacketed stainless vessel on legs with the agitator motor on top; an amber sight glass shows the resin, and
    a drop of it hangs from the bottom valve."""
    c = Controller('resin_reactor', 133)
    industrial(c, 7)
    chrome(c, 'vessel', 16, 16)
    c.grad('amber', 2, 8, ('#ffd070', '#e8a030', '#c47a18', '#a05a10'), jitter=0.4)
    c.flat('drop', 2, 2, '#e8a030')
    panel(c, 'blue', '#3e6eb4', '#335b95', '#244069', '#1c3354', w=8, h=4)
    c.noise('leg', 2, 4, ['#4b5563', '#606c7b'])
    c.noise('valve', 4, 2, ['#cf443f', '#a8352f'])
    c.f('vessel', 3.5, 4, 12.5, 12.5, 1.5, 'vessel')
    c.f('dish', 5, 3, 11, 4, 1.3, 'vessel')
    c.f('jacket', 3.3, 6, 12.7, 7, 1.7, 'vessel')
    c.f('glass', 7.2, 7.5, 8.8, 11.5, 1.8, 'amber', glow=6)
    c.f('motor', 5.5, 12.5, 10.5, 15.2, 2, 'blue')
    c.f('leg_left', 4, 1, 5, 4, 1.2, 'leg')
    c.f('leg_right', 11, 1, 12, 4, 1.2, 'leg')
    c.f('valve', 7, 2.2, 9, 3, 1.4, 'valve')
    c.f('drop', 7.6, 0.8, 8.4, 1.8, 1.2, 'drop')
    return c


def siemens_reactor():
    """A domed steel bell; through its viewport two silicon hairpin rods glow white-hot."""
    c = Controller('siemens_reactor', 134)
    industrial(c, 7)
    chrome(c, 'bell', 16, 16)
    c.noise('dark', 8, 8, ['#141516', '#18191b'])
    c.flat('rod', 4, 8, '#fff6c8')
    c.noise('base', 16, 2, ['#4b5563', '#606c7b'])
    c.f('base', 1, 0.5, 15, 1.5, 2, 'base')
    c.f('bell_left', 3, 1.5, 5, 10, 1.4, 'bell')
    c.f('bell_right', 11, 1.5, 13, 10, 1.4, 'bell')
    c.f('bell_low', 5, 1.5, 11, 2.5, 1.4, 'bell')
    c.f('bell_mid', 5, 9, 11, 10, 1.4, 'bell')
    c.f('dome_1', 3.5, 10, 12.5, 12, 1.4, 'bell')
    c.f('dome_2', 4.5, 12, 11.5, 13.5, 1.4, 'bell')
    c.f('dome_3', 6, 13.5, 10, 14.5, 1.4, 'bell')
    c.f('viewport', 5, 2.5, 11, 9, 0.6, 'dark')
    for i, u in enumerate((5.6, 8.4)):
        c.f(f'rod_{i}_a', u, 3, u + 0.6, 8, 1.0, 'rod', glow=15)
        c.f(f'rod_{i}_b', u + 1.4, 3, u + 2, 8, 1.0, 'rod', glow=15)
        c.f(f'rod_{i}_bridge', u, 8, u + 2, 8.6, 1.0, 'rod', glow=15)
    return c


def crystal_puller():
    """In the window slot of the puller, a silicon boule hangs from the pull wire over the glowing melt in the
    crucible."""
    c = Controller('crystal_puller', 135)
    industrial(c, 7)
    c.noise('dark', 16, 16, ['#141516', '#18191b', '#101112'])
    c.paint('boule', 4, 8, lambda x, y: hexc(('#e8ecf2', '#b8c0cc', '#8f9aa8', '#6a7686')[x]))
    c.grad('melt', 8, 2, ('#fffbe0', '#ffd060', '#ffb030'))
    c.noise('quartz', 8, 4, ['#e8e8e4', '#d8d8d4'])
    c.flat('wire', 2, 4, '#c8ccd4')
    c.f('slot_left', 3, 1, 4.5, 15, 1.2, 'casing')
    c.f('slot_right', 11.5, 1, 13, 15, 1.2, 'casing')
    c.f('slot_back', 4.5, 1, 11.5, 15, 0.1, 'dark')
    c.f('head', 4, 14.5, 12, 16, 2, 'casing')
    c.f('wire', 7.85, 11.5, 8.15, 14.5, 1.4, 'wire')
    c.f('neck', 7.6, 10.5, 8.4, 11.5, 1.6, 'boule')
    c.f('boule', 6.4, 6, 9.6, 10.5, 1.8, 'boule')
    c.f('boule_tip', 7.1, 5.2, 8.9, 6, 1.6, 'boule')
    c.f('melt', 5, 3.5, 11, 4.2, 1.4, 'melt', glow=15)
    c.f('crucible', 4.5, 1.5, 11.5, 3.5, 1.8, 'quartz')
    return c


def autoclave():
    """The round pressure door of the autoclave with its locking ring of eight lugs, a handwheel in the middle and a
    pressure gauge above."""
    c = Controller('autoclave', 136)
    industrial(c, 7)

    def door(dx, dy, dist):
        if dist > 5.4:
            return hexc('#4b5563')
        if 3.6 < dist < 4.3:
            return hexc('#606c7b')
        return hexc('#a3afbd') if dx < 0 and dy > 0 and dist > 4.3 else hexc('#8592a2')
    c.round_image('door', 12, door)
    panel(c, 'ti', '#a3afbd', '#8592a2', '#4b5563', '#313842', w=16, h=16)
    c.noise('lug', 4, 4, ['#4b5563', '#566070'])
    chrome(c, 'wheel', 8, 8)
    dial(c, 'gauge', ['AWA', 'WRW', 'AWA'])
    c.noise('hinge', 2, 8, ['#313842', '#3a4250'])
    c.disc('door', 8, 8, 6, 1.2, 'ti', image='door')
    for i, (du, dv) in enumerate(((0, 1), (0.72, 0.72), (1, 0), (0.72, -0.72), (0, -1), (-0.72, -0.72), (-1, 0),
                                  (-0.72, 0.72))):
        u, v = 8 + du * 6.2, 8 + dv * 6.2
        c.f(f'lug_{i}', u - 0.9, v - 0.9, u + 0.9, v + 0.9, 1.6, 'lug')
    c.f('wheel_h', 4.5, 7.5, 11.5, 8.5, 2, 'wheel')
    c.f('wheel_v', 7.5, 4.5, 8.5, 11.5, 2, 'wheel')
    c.disc('wheel_hub', 8, 8, 1.3, 2, 'lug')
    c.f('hinge', 14.2, 5, 15.2, 11, 1.4, 'hinge')
    c.f('gauge', 11.6, 12.2, 14.6, 15.2, 1.0, 'gauge')
    return c


# ================================================================ rubber (DESIGN.md: Rubber)

def coagulation_vat():
    """A wooden vat full of milky latex, with a sheet of raw rubber hung over its rim to drip."""
    c = Controller('coagulation_vat', 130)
    copper_planks(c, 'cbp')
    planks(c, 'wood')
    c.noise('latex', 16, 7, ['#f2efe4', '#ebe7da', '#f7f5ee'], 0.05, ['#cfc9b8'])
    c.noise('sheet', 6, 8, ['#c9a86a', '#c09d5e', '#d1b276'], 0.08, ['#8e7040'])
    c.noise('iron', 16, 2, ['#4a4d52', '#45484c', '#505357'])
    c.body('cbp', 'cbp', 'wood')
    c.f('vat_left', 1.5, 1, 3, 9, 1.6, 'wood')
    c.f('vat_right', 13, 1, 14.5, 9, 1.6, 'wood')
    c.f('vat_bottom', 1.5, 0.5, 14.5, 1.5, 1.6, 'wood')
    c.f('latex', 3, 1.5, 13, 8, 1.0, 'latex')
    c.f('hoop', 1.2, 6.5, 14.8, 7.3, 2, 'iron')
    c.f('rail', 2, 12.5, 14, 13.3, 1.6, 'wood')
    c.f('sheet', 5, 9, 9.5, 13, 1.8, 'sheet')
    c.f('drip', 7, 8, 7.6, 9, 1.8, 'latex')
    return c


def rubber_mixing_mill():
    """Two rubber-wrapped rolls side by side, the dark compound banded on them, and the steam port below."""
    c = Controller('rubber_mixing_mill', 131)
    industrial(c, 4)
    c.noise('roll', 4, 12, ['#2a2a2c', '#323234', '#242426'], 0.06, ['#4a4a4e'])
    c.noise('iron', 16, 2, ['#5c5955', '#4a4745'], 0.05, ['#7d7873'])
    c.noise('steam', 4, 4, ['#e8eaec', '#dfe2e5', '#f2f3f4'])
    c.f('frame', 2.5, 2, 13.5, 3, 1.6, 'iron')
    c.f('roll_a', 3.5, 3, 7.5, 13, 1.8, 'roll')
    c.f('roll_b', 8.5, 3, 12.5, 13, 1.8, 'roll')
    c.f('nip', 7.5, 6, 8.5, 10, 2, 'roll')
    c.f('top_bar', 2.5, 13, 13.5, 14, 1.6, 'iron')
    c.f('steam', 7, 0.6, 9, 1.8, 1.4, 'steam')
    return c


def vulcanizer():
    """The round door of a horizontal steam autoclave: a riveted ring of clamp lugs and a pressure gauge."""
    c = Controller('vulcanizer', 132)
    industrial(c, 4)
    riveted(c, 'door', cols=('#77726c', '#726d67'), rivet='#a49e98', w=12, h=12)
    c.noise('lug', 4, 4, ['#3c3a38', '#42403d'])
    dial(c, 'gauge', ['AWA', 'WRW', 'AWA'])
    c.noise('steam', 4, 4, ['#e8eaec', '#dfe2e5', '#f2f3f4'])
    c.disc('door', 8, 7.5, 5.5, 1.4, 'door')
    for i, (du, dv) in enumerate(((0, 1), (0.72, 0.72), (1, 0), (0.72, -0.72), (0, -1), (-0.72, -0.72), (-1, 0),
                                  (-0.72, 0.72))):
        u, v = 8 + du * 5.8, 7.5 + dv * 5.8
        c.f(f'lug_{i}', u - 0.8, v - 0.8, u + 0.8, v + 0.8, 1.8, 'lug')
    c.f('hub', 7, 6.5, 9, 8.5, 2, 'lug')
    c.f('gauge', 11.8, 12.4, 14.8, 15.4, 1.0, 'gauge')
    c.f('steam', 2, 13, 4, 15, 1.2, 'steam')
    return c


def cable_coater():
    """A wire running into the crosshead of an extruder and coming out black: bare copper on one side, insulated
    on the other."""
    c = Controller('cable_coater', 133)
    industrial(c, 5)
    c.noise('copper', 8, 2, ['#c56b3f', '#e2895a'])
    c.noise('black', 8, 2, ['#1e1e20', '#2a2a2c'])
    c.noise('head', 6, 8, ['#335b95', '#3e6eb4'], 0.04, ['#244069'])
    c.noise('hopper', 6, 4, ['#8d939b', '#ced5df'])
    c.f('wire_in', 10.5, 7.5, 15, 8.5, 1.4, 'copper')
    c.f('wire_out', 1, 7.4, 5.5, 8.6, 1.6, 'black')
    c.f('crosshead', 5.5, 4, 10.5, 12, 2, 'head')
    c.f('hopper', 6, 12, 10, 15, 1.6, 'hopper')
    return c


def orbital_anchor():
    """A dish aimed at the sky, seen from the side, with its feed glowing amber, and the arcs of its call above it."""
    c = Controller('orbital_anchor', 171)
    industrial(c, 5)
    c.noise('dish', 10, 3, ['#d9dde2', '#c8cdd4'])
    c.noise('mount', 6, 6, ['#6a7078', '#747a83'])
    c.flat('feed', 2, 2, '#ffb84d')
    c.flat('arc', 8, 1, '#ffd98a')
    c.f('foot', 5, 2, 11, 3.4, 1.4, 'mount')
    c.f('post', 7.2, 3, 8.8, 6.4, 1.2, 'mount')
    c.f('dish_bottom', 6, 5.6, 10, 6.8, 1.8, 'dish')
    c.f('dish_left', 3.4, 6.4, 6.4, 7.6, 1.8, 'dish', rot=22.5)
    c.f('dish_right', 9.6, 6.4, 12.6, 7.6, 1.8, 'dish', rot=-22.5)
    c.f('feed_arm', 7.7, 6.8, 8.3, 9, 1.2, 'mount')
    c.f('feed', 7.2, 8.8, 8.8, 10.2, 1.6, 'feed', glow=12)
    for k, (v, w) in enumerate(((11.2, 2), (12.6, 3), (14, 4))):
        c.f(f'arc_{k}', 8 - w, v, 8 + w, v + 0.6, 0.8, 'arc', glow=12)
    return c


def polymerization_reactor():
    """A tall stirred reactor: the vessel with a sight glass showing the pale rubber crumb, the stirrer motor on top."""
    c = Controller('polymerization_reactor', 134)
    industrial(c, 6)
    c.noise('vessel', 10, 12, ['#c4c8ce', '#d2d6dc'], 0.04, ['#7e8288'])
    c.noise('glass', 4, 6, ['#9fd0e0', '#b4dcea'])
    c.noise('crumb', 4, 3, ['#e2c88e', '#c9a86a'])
    c.noise('motor', 6, 3, ['#335b95', '#3e6eb4'])
    c.f('vessel', 3, 1, 13, 12, 1.4, 'vessel')
    c.f('glass', 6, 4, 10, 10, 1.6, 'glass')
    c.f('crumb', 6, 4, 10, 6, 1.8, 'crumb')
    c.f('motor', 5, 12.5, 11, 15, 1.6, 'motor')
    return c


# ================================================================ technical components (DESIGN.md: Technical components)

def assembler():
    """A small robot arm bent over a conveyor belt, setting a part down on it."""
    c = Controller('assembler', 140)
    industrial(c, 5)
    c.stripes('belt', 14, 2, ['#55595f', '#6a6e75'], vertical=True, width=2)
    chrome(c, 'roller', 2, 2)
    c.noise('arm', 8, 8, ['#e0a830', '#d49a24'], 0.05, ['#a8741a'])
    c.noise('joint', 4, 4, ['#3a3d42', '#4a4e54'])
    c.noise('part', 3, 2, ['#3fa34d', '#2f8a3c'])
    c.f('belt', 1, 2, 15, 4, 1.2, 'belt')
    c.disc('roller_l', 2, 3, 1, 1.6, 'roller', n=3)
    c.disc('roller_r', 14, 3, 1, 1.6, 'roller', n=3)
    c.f('base', 10, 4, 14, 6, 1.4, 'joint')
    c.f('upper_arm', 11, 6, 12.5, 12, 1.6, 'arm')
    c.disc('shoulder', 11.75, 12, 1.3, 1.8, 'joint', n=3)
    c.f('forearm', 6, 11.25, 11.5, 12.75, 1.6, 'arm')
    c.f('wrist', 5.5, 8.5, 7, 12, 1.6, 'arm')
    c.f('gripper_l', 4.5, 7, 5.3, 8.5, 1.6, 'joint')
    c.f('gripper_r', 7.2, 7, 8, 8.5, 1.6, 'joint')
    c.f('part', 5, 4, 7.5, 5.5, 1.6, 'part')
    return c


def wafer_saw():
    """A round diamond saw blade cutting a silicon boule into thin wafers, with a coolant nozzle above."""
    c = Controller('wafer_saw', 141)
    industrial(c, 7)

    def blade(dx, dy, dist):
        if dist > 5.2:
            return hexc('#e8ecf2') if int((math.degrees(math.atan2(dy, dx)) + 360) // 20) % 2 else hexc('#9aa3ad')
        if dist < 1.3:
            return hexc('#313842')
        return hexc('#d2d8de') if dx < 0 and dy > 0 else hexc('#b4bbc4')
    c.round_image('blade', 12, blade)
    c.paint('boule', 6, 8, lambda x, y: hexc(('#e8ecf2', '#b8c0cc', '#8f9aa8', '#6a7686', '#8f9aa8', '#b8c0cc')[y % 6]))
    c.noise('wafer', 2, 6, ['#6d7a8c', '#a8b8cc'])
    c.flat('water', 2, 3, '#78c4ff')
    c.noise('nozzle', 4, 2, ['#4b5563', '#606c7b'])
    c.disc('blade', 10, 9, 5.8, 1.0, 'casing', image='blade')
    c.f('boule', 1.5, 2, 5.5, 8, 1.6, 'boule')
    c.f('wafer_1', 5.6, 2, 6.2, 8, 1.4, 'wafer')
    c.f('wafer_2', 6.6, 2, 7.2, 8, 1.4, 'wafer')
    c.f('nozzle', 3, 13.5, 7, 15, 1.6, 'nozzle')
    c.f('water', 4.5, 11, 5.5, 13.5, 1.2, 'water', glow=6)
    return c


def lapping_machine():
    """A round lapping platen seen from slightly above, with three wafer carriers on it."""
    c = Controller('lapping_machine', 142)
    industrial(c, 7)

    def platen(dx, dy, dist):
        if dist > 6.4:
            return hexc('#4b5563')
        if int(dist) % 2:
            return hexc('#8592a2')
        return hexc('#a3afbd') if dx < 0 and dy > 0 else hexc('#7f8c9c')
    c.round_image('platen', 14, platen)

    def carrier(dx, dy, dist):
        return hexc('#a8b8cc') if dist < 1.2 else hexc('#c4a85a') if dist < 1.9 else hexc('#7a6a3a')
    c.round_image('carrier', 6, carrier)
    c.noise('arm', 6, 2, ['#3a3d42', '#4a4e54'])
    c.noise('slurry', 2, 2, ['#e8e4d8', '#d8d4c8'])
    c.disc('platen', 8, 7, 6.6, 0.8, 'casing', image='platen')
    for i, (u, v) in enumerate(((5.2, 9.2), (11, 8.6), (7.6, 3.8))):
        c.disc(f'carrier_{i}', u, v, 2.2, 1.6, 'casing', n=3, image='carrier')
    c.f('arm', 9, 13.5, 15, 15, 1.8, 'arm')
    c.f('drip', 9, 12, 10, 13.5, 1.6, 'slurry')
    return c


def oxidation_furnace():
    """The open end of a quartz furnace tube, glowing orange inside, with a boat of upright wafers in it."""
    c = Controller('oxidation_furnace', 143)
    industrial(c, 7)

    def tube(dx, dy, dist):
        if dist > 5.3:
            return hexc('#e8e8e4')
        if dist > 4.5:
            return hexc('#d0d0cc')
        t = dist / 4.5
        cols = ('#fffbe0', '#fff0b0', '#ffd060', '#ffb030', '#ff8a1a')
        return hexc(cols[min(4, int(t * 5))])
    c.round_image('tube', 12, tube)
    c.noise('wafer', 2, 6, ['#6a5cb0', '#7e70c4'])
    c.noise('boat', 10, 2, ['#e8e8e4', '#d8d8d4'])
    panel(c, 'heater', '#a3afbd', '#7f8c9c', '#4b5563', '#313842', w=16, h=4)
    c.f('heater', 1, 13.5, 15, 15, 1.4, 'heater')
    c.disc('tube', 8, 7, 5.8, 1.0, 'casing', image='tube', glow=12)
    for i, u in enumerate((5, 7, 9, 11)):
        c.f(f'wafer_{i}', u - 0.4, 4.5, u + 0.4, 9.5, 1.4, 'wafer')
    c.f('boat', 3.5, 3.5, 12.5, 4.5, 1.6, 'boat')
    return c


def spin_coater():
    """A coating bowl seen from the front, a wafer spinning on its chuck and the resist nozzle dispensing above."""
    c = Controller('spin_coater', 144)
    industrial(c, 7)
    c.noise('bowl', 14, 6, ['#d2d8de', '#c3cad2'], 0.04, ['#8f9aa8'])
    c.noise('inside', 10, 2, ['#141516', '#18191b'])
    c.paint('wafer', 10, 2, lambda x, y: hexc(('#c0507e', '#d8709a')[x % 2]))
    c.noise('chuck', 2, 3, ['#4b5563', '#606c7b'])
    c.noise('arm', 8, 2, ['#3a3d42', '#4a4e54'])
    c.flat('resist', 2, 4, '#e080b0')
    c.f('bowl', 1.5, 1.5, 14.5, 7, 1.4, 'bowl')
    c.f('bowl_inside', 3, 6, 13, 7.5, 0.6, 'inside')
    c.f('chuck', 7, 7, 9, 9, 1.0, 'chuck')
    c.f('wafer', 3, 9, 13, 9.8, 1.2, 'wafer')
    c.f('arm', 4, 13.5, 11, 15, 1.6, 'arm')
    c.f('nozzle', 7.5, 12, 8.5, 13.5, 1.6, 'chuck')
    c.f('resist', 7.75, 10, 8.25, 12, 1.4, 'resist', glow=4)
    return c


def lithography_stepper():
    """A lens column shining purple light down onto a wafer laid out in a grid of chips."""
    c = Controller('lithography_stepper', 145)
    industrial(c, 7)
    c.noise('column', 6, 8, ['#4b5563', '#566070'])
    c.grad('lens', 8, 2, ('#e0f4ff', '#a8dcff', '#6ab4ff'))
    c.grad('beam', 6, 4, ('#e8d8ff', '#b48cff', '#9a5af0'))

    def wafer(x, y):
        if x % 3 == 2 or y % 3 == 2:
            return hexc('#b48cff')
        return hexc('#c0507e') if (x // 3 + y // 3) % 2 else hexc('#a8407a')
    c.paint('wafer', 12, 3, wafer)
    c.noise('stage', 14, 2, ['#313842', '#3a4250'])
    c.f('column', 5, 10, 11, 15, 1.6, 'column')
    c.f('lens', 4, 9, 12, 10, 1.8, 'lens')
    c.f('beam', 5, 5, 11, 9, 0.6, 'beam', glow=12)
    c.f('wafer', 2, 3, 14, 5, 1.4, 'wafer')
    c.f('stage', 1, 1.5, 15, 3, 1.6, 'stage')
    return c


def wet_bench():
    """Three baths side by side, the middle one with yellow-green acid, and a wafer cassette dipping into it."""
    c = Controller('wet_bench', 146)
    industrial(c, 7)
    c.noise('tank', 16, 4, ['#d2d8de', '#c3cad2'], 0.03, ['#8f9aa8'])
    c.noise('water', 4, 2, ['#78c4ff', '#8fd0e4'])
    c.noise('acid', 4, 2, ['#c8e86a', '#b0d850'])
    c.noise('cassette', 4, 5, ['#e8e4d8', '#d8d4c8'])
    c.noise('wafers', 4, 3, ['#5e66b8', '#6a72c4'])
    chrome(c, 'hoist', 2, 8)
    c.f('tanks', 1, 1.5, 15, 5.5, 1.4, 'tank')
    for i, (u, tex) in enumerate(((1.5, 'water'), (6, 'acid'), (10.5, 'water'))):
        c.f(f'bath_{i}', u, 4, u + 4, 5.5, 1.6, tex, glow=4 if tex == 'acid' else 0)
    c.f('cassette', 6, 5.5, 10, 10, 1.6, 'cassette')
    c.f('wafers', 6.5, 6.5, 9.5, 9, 1.8, 'wafers')
    c.f('hoist', 7.5, 10, 8.5, 15, 1.4, 'hoist')
    c.f('rail', 1, 14, 15, 15, 1.2, 'casing')
    return c


def ion_implanter():
    """The ion source on the left, its beam bent through a red analyzer magnet into the end station."""
    c = Controller('ion_implanter', 147)
    industrial(c, 7)
    c.noise('source', 4, 6, ['#d2d8de', '#c3cad2'])
    c.paint('insulator', 4, 2, lambda x, y: hexc('#f0ead8' if x % 2 == 0 else '#c8bfa8'))
    chrome(c, 'pipe', 12, 2)
    c.noise('magnet', 6, 6, ['#cf443f', '#e8644d'], 0.05, ['#a8352f'])
    c.grad('beam', 6, 2, ('#e0f4ff', '#a8dcff', '#78c4ff'))
    c.noise('station', 4, 6, ['#4b5563', '#566070'])
    c.f('source', 1, 3, 4.5, 9, 1.6, 'source')
    c.f('insulator', 1, 9, 4.5, 10.5, 1.4, 'insulator')
    c.f('pipe_in', 4.5, 5.25, 7, 6.75, 1.2, 'pipe')
    c.f('beam_in', 4.5, 5.75, 7, 6.25, 1.4, 'beam', glow=10)
    c.f('magnet', 6.5, 4, 11.5, 9, 1.8, 'magnet')
    c.f('pipe_out', 11.5, 7.25, 12.5, 8.75, 1.2, 'pipe')
    c.f('station', 12, 5, 15, 11, 1.6, 'station')
    return c


def sputter_chamber():
    """A round view port in a heavy flange, the purple glow of the argon plasma over the target inside."""
    c = Controller('sputter_chamber', 148)
    industrial(c, 7)

    def port(dx, dy, dist):
        if dist > 5.3:
            return hexc('#606c7b')
        if dist > 4.6:
            return hexc('#a3afbd') if dx < 0 and dy > 0 else hexc('#4b5563')
        if dy < -2.5:
            return hexc('#c8ccd2')
        t = (dist / 4.6 + (dy + 4.6) / 9.2) / 2
        cols = ('#ffffff', '#e8d8ff', '#c8b0ff', '#b48cff', '#9a5af0', '#6a3ac0')
        return hexc(cols[min(5, int(t * 6))])
    c.round_image('port', 12, port)
    c.noise('bolt', 2, 2, ['#c3cad2', '#d2d8de'])
    c.disc('port', 8, 8, 5.8, 1.2, 'casing', image='port', glow=12)
    for i in range(8):
        a = math.radians(45 * i + 22.5)
        u, v = 8 + 6.4 * math.cos(a), 8 + 6.4 * math.sin(a)
        c.f(f'bolt_{i}', u - 0.6, v - 0.6, u + 0.6, v + 0.6, 1.5, 'bolt')
    return c


def packaging_line():
    """A black chip with gold legs on the line, the moulding press coming down on it from above."""
    c = Controller('packaging_line', 149)
    industrial(c, 7)
    c.noise('chip', 8, 4, ['#4a4a52', '#52525a'], 0.04, ['#6a6a72'])
    c.paint('legs', 10, 2, lambda x, y: hexc('#e0b040' if x % 2 == 0 else '#2e3035'))
    c.noise('press', 10, 4, ['#7f8c9c', '#8592a2'])
    chrome(c, 'ram', 4, 6)
    c.stripes('belt', 14, 2, ['#55595f', '#6a6e75'], vertical=True, width=2)
    c.flat('dot', 2, 2, '#e8e8e4')
    c.f('belt', 1, 1.5, 15, 3, 1.2, 'belt')
    c.f('legs', 3, 3, 13, 3.8, 1.4, 'legs')
    c.f('chip', 4, 3.8, 12, 7, 1.6, 'chip')
    c.f('dot', 5, 5.6, 6, 6.6, 1.8, 'dot')
    c.f('ram', 6, 11, 10, 15, 1.4, 'ram')
    c.f('press', 3, 8.5, 13, 11, 1.8, 'press')
    return c


MACHINES = {f.__name__: f for f in (
    wooden_sluice, stamp_mill, clay_kiln, washing_trommel, jig_table, smelting_pit, crucible_furnace, foundry,
    edge_runner_mill, roasting_kiln, lime_kiln, bloomery, hammer_mill,
    jaw_crusher, sinter_plant, coking_oven, blast_furnace, bessemer_converter, steam_hammer, blowing_engine, boiler, jumbo_dynamo,
    ball_mill, leaching_plant, calciner, electrolytic_cell, extrusion_press,
    magnet_separator, slag_furnace, chlorinator, air_separator, electrolyzer, chemical_reactor,
    haber_bosch_converter, steam_cracker, kroll_reactor, vacuum_remelter, rolling_mill,
    arc_furnace, carbon_oven, resin_reactor, siemens_reactor, crystal_puller, autoclave,
    coagulation_vat, rubber_mixing_mill, vulcanizer, cable_coater, polymerization_reactor,
    assembler, wafer_saw, lapping_machine, oxidation_furnace, spin_coater, lithography_stepper, wet_bench,
    ion_implanter, sputter_chamber, packaging_line, orbital_anchor)}

if __name__ == '__main__':
    args = sys.argv[1:]
    out = MBD2
    if args and os.path.isdir(args[0]):
        out, args = args[0], args[1:]
    failed = []
    for n in args or MACHINES:
        try:
            print(n, MACHINES[n]().save(os.path.join(out, n)), 'elements')
        except ValueError as e:
            print(e)
            failed.append(n)
    if failed:
        sys.exit(f'failed: {failed}')
