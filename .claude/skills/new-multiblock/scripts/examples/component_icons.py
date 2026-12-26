"""Shaded item icons (16 x 16) for the technical components of Fab Core, drawn in code: every shape has a surface
normal, so it is lit from the top left like vanilla items, with a few tones per material, hue-shifted shadows and
highlights, glints on metal and glass, and a coloured outline. Used by components.py.

    draw_all() -> {item id: 16 x 16 rows of RGBA}
"""
import math

T = (0, 0, 0, 0)
LIGHT = None
HALF = None


def _norm(v):
    m = math.sqrt(sum(c * c for c in v)) or 1
    return tuple(c / m for c in v)


LIGHT = _norm((-0.6, -0.8, 0.75))
HALF = _norm((LIGHT[0], LIGHT[1], LIGHT[2] + 1))
LEVELS = (0.40, 0.55, 0.70, 0.84, 0.97, 1.10)


def hexc(h):
    h = h.lstrip('#')
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a, b))


class Mat:
    """A material: base colour, how much it shines, whether it glows, how opaque it is."""

    def __init__(self, base, spec=0.0, shine=12, glow=False, alpha=1.0, flat=False):
        self.base = hexc(base) if isinstance(base, str) else base
        self.spec, self.shine, self.glow, self.alpha, self.flat = spec, shine, glow, alpha, flat

    def colour(self, n):
        if self.glow:
            return mix(self.base, (255, 255, 255), 0.15)
        lam = max(0.0, sum(a * b for a, b in zip(n, LIGHT)))
        i = 0.38 + 0.8 * lam
        if self.flat:
            i = 0.38 + 0.8 * (0.45 + lam * 0.55)
        i = min(LEVELS, key=lambda v: abs(v - i))
        if i < 1:
            c = mix(tuple(min(255, v * i) for v in self.base), (34, 28, 70), (1 - i) * 0.32)
        else:
            c = mix(self.base, (255, 250, 232), (i - 1) * 1.4)
        if self.spec:
            s = max(0.0, sum(a * b for a, b in zip(n, HALF))) ** self.shine * self.spec
            if s > 0.55:
                c = mix(c, (255, 255, 250), 0.85)
            elif s > 0.3:
                c = mix(c, (255, 255, 250), 0.4)
        return tuple(int(v) for v in c)

    def tint(self, base):
        return Mat(base, self.spec, self.shine, self.glow, self.alpha, self.flat)


# materials
STEEL = Mat('#9aa1a9', 0.9, 14)
DARK_STEEL = Mat('#6a7078', 0.7, 14)
CHROME = Mat('#c9d0d8', 1.0, 10)
IRON = Mat('#a4a4a4', 0.6, 12)
TITANIUM = Mat('#8e9db3', 0.8, 14)
COPPER = Mat('#cc7a44', 0.9, 12)
BRASS = Mat('#c9a24a', 0.9, 12)
BRONZE = Mat('#b5833c', 0.8, 12)
GOLD = Mat('#e0b040', 1.0, 10)
TIN = Mat('#c8ccd2', 0.8, 12)
RUBBER = Mat('#2c2c30', 0.25, 6)
BAKELITE = Mat('#3a2a20', 0.3, 8)
BLACK = Mat('#26262a', 0.45, 10)
CARBON = Mat('#33363c', 0.55, 12)
RED_PAINT = Mat('#c0392b', 0.4, 10)
YELLOW_PAINT = Mat('#e0a830', 0.4, 10)
GLASS = Mat('#cfe8f2', 1.0, 8, alpha=0.45)
CREAM = Mat('#f0ead8', 0.1, 6, flat=True)
SILICON = Mat('#6d7a8c', 0.9, 10)

TIERS = {0: '#cc7a44', 1: '#cc7a44', 2: '#3fa34d', 3: '#9a4fd6'}
TYPE_COLOURS = {'logic': '#3fa34d', 'memory': '#3f7fd0', 'processor': '#e08a2a', 'quantum': '#a25ae0'}


class Icon:
    def __init__(self):
        self.px = [[None] * 16 for _ in range(16)]

    # ---- low level
    def put(self, x, y, c, alpha=1.0):
        x, y = int(x), int(y)
        if 0 <= x < 16 and 0 <= y < 16:
            if alpha < 1 and self.px[y][x] is not None:
                c = mix(self.px[y][x], c, alpha)
            self.px[y][x] = tuple(int(v) for v in c)

    def paint(self, inside, normal, mat):
        """Fill every pixel whose centre is inside, lit by its normal; mat may be a function of (x, y)."""
        for y in range(16):
            for x in range(16):
                fx, fy = x + 0.5, y + 0.5
                if inside(fx, fy):
                    m = mat(x, y) if callable(mat) else mat
                    if m is None:
                        continue
                    self.put(x, y, m.colour(_norm(normal(fx, fy))), m.alpha)

    def darken(self, x, y, f=0.7):
        x, y = int(x), int(y)
        if 0 <= x < 16 and 0 <= y < 16 and self.px[y][x] is not None:
            self.px[y][x] = mix(self.px[y][x], (30, 24, 60), 1 - f)

    def glowing(self, x, y, c, a=0.5):
        x, y = int(x), int(y)
        if 0 <= x < 16 and 0 <= y < 16:
            if self.px[y][x] is None:
                self.px[y][x] = mix((0, 0, 0), hexc(c), 1)
                self.px[y][x] = mix(self.px[y][x], (20, 10, 40), 1 - a)
            else:
                self.put(x, y, hexc(c), a)

    # ---- shapes
    def sphere(self, cx, cy, r, mat, squash=1.0):
        def inside(x, y):
            return (x - cx) ** 2 + ((y - cy) / squash) ** 2 <= r * r

        def normal(x, y):
            dx, dy = (x - cx) / r, (y - cy) / (r * squash)
            return dx, dy, math.sqrt(max(0.0, 1 - dx * dx - dy * dy)) + 0.05
        self.paint(inside, normal, mat)

    def capsule(self, x0, y0, x1, y1, r, mat):
        """A rod from (x0, y0) to (x1, y1) with round ends, lit across its width."""
        vx, vy = x1 - x0, y1 - y0
        ln2 = vx * vx + vy * vy or 1

        def closest(x, y):
            t = max(0.0, min(1.0, ((x - x0) * vx + (y - y0) * vy) / ln2))
            return x - (x0 + t * vx), y - (y0 + t * vy)

        def inside(x, y):
            dx, dy = closest(x, y)
            return dx * dx + dy * dy <= r * r

        def normal(x, y):
            dx, dy = closest(x, y)
            return dx / r, dy / r, math.sqrt(max(0.0, 1 - (dx * dx + dy * dy) / (r * r))) + 0.05
        self.paint(inside, normal, mat)

    def cyl_v(self, cx, y0, y1, r, mat, cap=None, tilt=0.42):
        """An upright cylinder seen from slightly above: body from y0 to y1, top ellipse at y0."""
        ry = r * tilt

        def body(x, y):
            dx = (x - cx) / r
            return abs(dx) <= 1 and (y0 <= y <= y1 or (y > y1 and dx * dx + ((y - y1) / ry) ** 2 <= 1))
        self.paint(body, lambda x, y: ((x - cx) / r, 0.1, math.sqrt(max(0.0, 1 - ((x - cx) / r) ** 2)) + 0.05), mat)
        top = cap or mat
        self.paint(lambda x, y: ((x - cx) / r) ** 2 + ((y - y0) / ry) ** 2 <= 1,
                   lambda x, y: ((x - cx) / r * 0.25, -1, 0.55), top)

    def cyl_h(self, cy, x0, x1, r, mat, cap=None, tilt=0.42):
        """A lying cylinder seen from the right front: body from x0 to x1, end ellipse at x1."""
        rx = r * tilt

        def body(x, y):
            dy = (y - cy) / r
            return abs(dy) <= 1 and (x0 <= x <= x1 or (x < x0 and ((x - x0) / rx) ** 2 + dy * dy <= 1))
        self.paint(body, lambda x, y: (0.15, (y - cy) / r, math.sqrt(max(0.0, 1 - ((y - cy) / r) ** 2)) + 0.05), mat)
        end = cap or mat
        self.paint(lambda x, y: ((x - x1) / rx) ** 2 + ((y - cy) / r) ** 2 <= 1,
                   lambda x, y: (1, (y - cy) / r * 0.25, 0.5), end)

    def box(self, x0, y0, x1, y1, d, mat, front=None, top=None, side=None):
        """A block seen from the front right and above: the front face is x0..x1-d, y0+d..y1."""
        fx1, fy0 = x1 - d, y0 + d
        self.paint(lambda x, y: x0 <= x <= fx1 + 1 and fy0 <= y <= y1 + 1, lambda x, y: (0, 0, 1), front or mat)
        self.paint(lambda x, y: y0 <= y < fy0 and x0 + (fy0 - y) <= x <= fx1 + 1 + (fy0 - y),
                   lambda x, y: (0, -1, 0.45), top or mat)
        self.paint(lambda x, y: fx1 + 1 < x <= x1 + 1 and y0 + (x1 + 1 - x) <= y <= y1 + 1 - (x - fx1 - 1),
                   lambda x, y: (1, 0, 0.35), side or mat)

    def torus(self, cx, cy, big, small, mat, squash=1.0, half=None):
        """A ring (gasket, wheel, bezel); squash < 1 lays it down. half='front'/'back' draws only that half."""
        def polar(x, y):
            dx, dy = x - cx, (y - cy) / squash
            return dx, dy, math.hypot(dx, dy) or 1e-6

        def inside(x, y):
            dx, dy, d = polar(x, y)
            if half == 'back' and dy > 0 or half == 'front' and dy <= 0:
                return False
            return abs(d - big) <= small

        def normal(x, y):
            dx, dy, d = polar(x, y)
            t = (d - big) / small
            return dx / d * t, dy / d * t * squash + (0 if squash == 1 else -0.3), math.sqrt(max(0.0, 1 - t * t)) + 0.05
        self.paint(inside, normal, mat)

    def ellipse(self, cx, cy, rx, ry, mat, normal=(0, -0.6, 0.8)):
        self.paint(lambda x, y: ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1, lambda x, y: normal, mat)

    def rect(self, x0, y0, x1, y1, mat, normal=(0, 0, 1)):
        self.paint(lambda x, y: x0 <= x <= x1 + 1 and y0 <= y <= y1 + 1, lambda x, y: normal, mat)

    def poly(self, points, mat, normal=(0, 0, 1)):
        def inside(x, y):
            c = False
            j = len(points) - 1
            for i, (xi, yi) in enumerate(points):
                xj, yj = points[j]
                if (yi > y) != (yj > y) and x < (xj - xi) * (y - yi) / (yj - yi) + xi:
                    c = not c
                j = i
            return c
        self.paint(inside, normal if callable(normal) else (lambda x, y: normal), mat)

    # ---- finishing
    def rgba(self):
        """The icon with a coloured outline: each edge pixel takes a dark, cool version of its neighbour."""
        out = [[T] * 16 for _ in range(16)]
        for y in range(16):
            for x in range(16):
                if self.px[y][x] is not None:
                    out[y][x] = (*self.px[y][x], 255)
        for y in range(16):
            for x in range(16):
                if self.px[y][x] is None:
                    near = [self.px[y + dy][x + dx] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
                            if 0 <= x + dx < 16 and 0 <= y + dy < 16 and self.px[y + dy][x + dx] is not None]
                    if near:
                        avg = tuple(sum(c[i] for c in near) // len(near) for i in range(3))
                        out[y][x] = (*mix(tuple(v * 0.3 for v in avg), (18, 12, 36), 0.45), 255)
        return out


# ---------------------------------------------------------------- stage 3 and 4

def iron_bolts():
    i = Icon()
    for cx, top in ((5.0, 1.5), (11.0, 5.5)):
        i.capsule(cx, top + 3, cx, top + 9, 1.25, IRON)
        for y in range(int(top) + 4, int(top) + 10, 2):
            i.darken(int(cx), y, 0.65)
            i.darken(int(cx) - 1, y, 0.75)
        i.cyl_v(cx, top + 1.2, top + 2.4, 2.7, IRON)
    return i


def spring():
    i = Icon()
    for k in range(5):
        i.torus(8, 3.2 + k * 2.4, 4.2, 0.85, DARK_STEEL, squash=0.38, half='back')
    for k in range(5):
        i.torus(8, 3.2 + k * 2.4, 4.2, 0.85, STEEL, squash=0.38, half='front')
    return i


def gearbox():
    i = Icon()
    i.box(1, 2, 14, 14, 3, STEEL, side=DARK_STEEL)
    teeth = lambda x, y: (math.hypot(x - 6.5, y - 9.5) <= 3.9 and int(math.degrees(math.atan2(y - 9.5, x - 6.5)) // 30) % 2 == 0)  # noqa: E731
    i.paint(lambda x, y: teeth(x, y) or math.hypot(x - 6.5, y - 9.5) <= 3.0, lambda x, y: (0, 0, 1), BRASS)
    i.torus(6.5, 9.5, 2.0, 0.9, BRASS)
    i.sphere(6.5, 9.5, 0.9, DARK_STEEL)
    for x, y in ((2.2, 6.2), (10, 6.2), (2.2, 13.8), (10, 13.8)):
        i.sphere(x, y, 0.75, CHROME)
    i.cyl_h(10.5, 12.5, 15, 1.4, CHROME)
    return i


def gasket():
    i = Icon()
    i.torus(8, 8.5, 4.7, 2.2, RUBBER, squash=0.7)
    return i


def pressure_valve():
    i = Icon()
    i.cyl_h(11.5, 0.5, 14, 2.3, STEEL)
    for x in (2.5, 12.0):
        i.cyl_h(11.5, x, x + 0.8, 3.0, DARK_STEEL)
    i.sphere(7.5, 10.5, 3.6, BRASS)
    i.cyl_v(7.5, 4.0, 7.5, 0.9, CHROME)
    i.torus(7.5, 3.5, 3.2, 0.85, RED_PAINT, squash=0.45)
    i.sphere(7.5, 3.4, 0.8, RED_PAINT)
    return i


def pressure_gauge():
    i = Icon()
    i.cyl_v(7.5, 12.5, 15.0, 1.3, BRASS)
    i.torus(7.5, 7.0, 5.6, 1.3, BRASS)
    i.ellipse(7.5, 7.0, 4.5, 4.5, CREAM, normal=(0, 0, 1))
    for a in range(-210, 31, 40):
        r = math.radians(a)
        i.put(round(7 + 3.6 * math.cos(r)), round(6.6 + 3.6 * math.sin(r)), (60, 56, 64))
    for t in range(4):
        i.put(round(7.5 + t * 0.9), round(7.2 - t * 0.85), hexc('#c0392b'))
    i.sphere(7.5, 7.3, 0.8, DARK_STEEL)
    for x, y in ((4, 4), (5, 3), (4, 5)):
        i.put(x, y, (255, 255, 255), 0.6)
    return i


def small_piston():
    i = Icon()
    i.cyl_v(7.5, 8.0, 13.0, 4.4, STEEL, cap=DARK_STEEL)
    for x in range(3, 13):
        i.darken(x, 10, 0.75)
    i.cyl_v(7.5, 3.5, 8.0, 1.3, CHROME)
    i.cyl_v(7.5, 1.6, 3.0, 3.4, STEEL)
    i.torus(7.5, 8.0, 3.0, 0.7, RUBBER, squash=0.42, half='front')
    return i


def heat_exchanger(size):
    mat, pipe = [(COPPER, COPPER), (TITANIUM, CHROME), (CARBON, TITANIUM)][size]
    x0, y0, x1, y1, d = [(3, 4, 12, 13, 2), (1, 3, 14, 14, 3), (0, 1, 15, 15, 3)][size]
    i = Icon()
    for k, cx in enumerate((x0 + 2.5, x1 - d - 1.5)):
        i.cyl_v(cx, y0 - 1.0, y0 + 1.5, 1.2, pipe, cap=Mat('#b03a2e' if k == 0 else '#2e6fc0', 0.5))
    fins = lambda x, y: mat if (x - x0) % 2 == 0 else Mat(mat.base, mat.spec, mat.shine).tint(tuple(int(v * 0.8) for v in mat.base))  # noqa: E731
    i.box(x0, y0 + 1, x1, y1, d, mat)
    i.paint(lambda x, y: x0 + 1 <= x <= x1 - d and y0 + d + 2 <= y <= y1 - 0.5,
            lambda x, y: (-0.55 if int(x) % 2 else 0.55, 0, 0.8), fins)
    return i


def redstone_control_module():
    i = Icon()
    i.box(1, 3, 14, 14, 3, IRON)
    i.rect(2, 7, 10, 13, DARK_STEEL)
    i.glowing(4, 7, '#ff3a1a', 0.35)
    i.sphere(4.5, 10.0, 1.9, Mat('#ff3a1a', glow=True))
    i.put(4, 9, (255, 200, 170))
    i.capsule(8.5, 11.5, 9.5, 8.2, 0.6, Mat('#8a6a40', 0.3, 8))
    i.sphere(9.6, 8.0, 1.0, Mat('#d83a2a', 0.6, 10))
    i.rect(7, 11, 10, 12, Mat('#8a8a8a', 0.5, 10))
    return i


# ---------------------------------------------------------------- stage 5

def conductor():
    i = Icon()
    pts = [(2, 13.5), (5.5, 10), (10, 10), (13.5, 3)]
    for (ax, ay), (bx, by) in zip(pts, pts[1:]):
        i.capsule(ax, ay, bx, by, 1.15, TIN)
    i.capsule(1.5, 14, 2.6, 12.9, 1.15, COPPER)
    i.capsule(13, 4, 14, 2, 1.15, COPPER)
    return i

def resistor():
    i = Icon()
    i.capsule(0.8, 8.5, 15.2, 8.5, 0.55, TIN)
    bands = {6: '#7a3a1a', 8: '#1a1a1a', 10: '#c0392b'}
    body = Mat('#d9c08e', 0.3, 8)
    mat = lambda x, y: body.tint(bands[x]) if x in bands else body  # noqa: E731
    i.capsule(4.5, 8.5, 11.5, 8.5, 2.2, mat)
    i.sphere(4.4, 8.5, 2.6, body)
    i.sphere(11.6, 8.5, 2.6, body)
    i.paint(lambda x, y: int(x) in bands and abs(y - 8.5) <= 2.2, lambda x, y: (0, (y - 8.5) / 2.2, 0.8), mat)
    return i


def capacitor():
    i = Icon()
    i.capsule(6, 12, 5.5, 15.5, 0.5, TIN)
    i.capsule(9.5, 12, 10, 15, 0.5, TIN)
    blue = Mat('#2f5fb8', 0.5, 10)
    stripe = Mat('#c8d0e0', 0.4, 10)
    i.cyl_v(7.5, 3.0, 11.5, 4.0, lambda x, y: stripe if x in (10, 11) else blue, cap=CHROME)
    i.put(7, 3, (90, 96, 110))
    i.put(8, 3, (90, 96, 110))
    return i


def vacuum_tube():
    i = Icon()
    i.cyl_v(7.5, 11.0, 13.0, 3.8, BAKELITE)
    for x in (5, 7, 10):
        i.put(x, 15, hexc('#c8ccd2'))
    i.rect(5, 5, 9, 10, DARK_STEEL)
    i.rect(6, 6, 8, 9, Mat('#ff9a2a', glow=True))
    i.sphere(7.5, 5.0, 4.0, GLASS)
    i.cyl_v(7.5, 5.0, 11.0, 4.0, GLASS, tilt=0.01)
    i.put(7, 0, (220, 236, 244))
    for y in (3, 4, 5, 6):
        i.put(5, y, (255, 255, 255), 0.7)
    return i


BOARD_TOP = [(3.5, 3.0), (15.6, 3.0), (12.6, 11.0), (0.4, 11.0)]


def on_board(x, y):
    """Where (x, y) of the board's own grid (0..12 across, 0..8 deep) is on the icon."""
    return 0.4 + x + (8 - y) * 0.375, 3.0 + y


def board(base, trace, parts=()):
    i = Icon()
    surface = Mat(base, 0.15, 8)
    i.poly([(0.4, 11), (12.6, 11), (12.6, 13), (0.4, 13)], surface, (0, 0.3, 1))
    i.poly([(12.6, 11), (15.6, 3), (15.6, 5), (12.6, 13)], surface, (1, 0, 0.4))
    i.poly(BOARD_TOP, surface, (0, -0.55, 0.85))
    gold = Mat(trace, 0.9, 10)
    for gy in (2, 4, 6):
        for gx in range(1, 12):
            x, y = on_board(gx, gy)
            i.put(x, y, gold.colour((0, -0.3, 1)))
    for gx in (3, 8):
        for gy in range(2, 7):
            x, y = on_board(gx, gy)
            i.put(x, y, gold.colour((0, -0.3, 1)))
    for gx, gy in ((1, 1), (11, 1), (1, 7), (11, 7)):
        x, y = on_board(gx, gy)
        i.put(x, y, (40, 30, 30))
    for kind, gx, gy, colour in parts:
        x, y = on_board(gx, gy)
        if kind == 'chip':
            i.box(x, y - 2, x + 3, y + 1, 1, Mat('#26262a', 0.5, 10))
            i.put(x + 1, y, hexc(colour))
        elif kind == 'bigchip':
            i.box(x, y - 3, x + 5, y + 1, 1, Mat('#26262a', 0.5, 10))
            i.rect(x + 1, y - 1, x + 3, y, CHROME)
            i.put(x + 2, y - 1, hexc(colour))
            if colour == TYPE_COLOURS['quantum']:
                for gx2, gy2 in ((x - 1, y - 3), (x + 6, y - 3), (x + 2, y - 5)):
                    i.glowing(gx2, gy2, colour, 0.7)
        elif kind == 'cap':
            i.cyl_v(x, y - 2.5, y, 1.3, Mat(colour, 0.5, 10), cap=CHROME)
        elif kind == 'tube':
            i.cyl_v(x, y - 4.5, y, 1.6, GLASS, cap=GLASS)
            i.put(x, y - 2, hexc('#ff9a2a'))
        elif kind == 'res':
            i.capsule(x, y, x + 2.5, y, 0.9, Mat('#d9c08e', 0.3, 8))
            i.put(x + 1, y, hexc('#c0392b'))
    return i


def copper_coil():
    i = Icon()
    i.cyl_h(8.5, 0.5, 14.5, 1.4, IRON)
    dark = COPPER.tint('#a8582a')
    i.cyl_h(8.5, 3.0, 11.5, 4.6, lambda x, y: COPPER if x % 2 == 0 else dark, cap=COPPER)
    i.torus(11.5, 8.5, 2.2, 0.9, dark, squash=1)
    i.sphere(11.6, 8.5, 1.2, IRON)
    return i


def magnetic_steel_rod():
    i = Icon()
    red, blue = Mat('#c63a2c', 0.8, 12), Mat('#2f63b8', 0.8, 12)
    i.capsule(2.5, 13.5, 13.5, 2.5, 2.0, lambda x, y: red if x + (15 - y) < 15 else blue)
    i.put(4, 12, (255, 255, 255), 0.6)
    i.put(11, 4, (255, 255, 255), 0.6)
    return i


def motor(tier, large):
    shell = {0: STEEL, 1: TITANIUM, 2: TITANIUM, 3: CARBON}[tier]
    band = Mat(TIERS[tier], 0.6, 10)
    r = 5.4 if large else 4.4
    cy = 9.0
    i = Icon()
    i.box(3, cy - r - 3.5, 8, cy - r + 0.8, 1, shell)
    rib = shell.tint(tuple(int(v * 0.78) for v in shell.base))
    def mat(x, y):
        if x in (3, 4) or (large and x in (8, 9)):
            return band
        return rib if y % 2 == 0 else shell
    i.cyl_h(cy, 1.5, 11.0, r, mat, cap=shell)
    i.torus(11.0 + 0.1, cy, r * 0.55, 0.8, DARK_STEEL, squash=1)
    i.cyl_h(cy, 12.0, 15.0, 1.1, CHROME)
    return i


def pump(tier, large):
    shell = {0: Mat('#b9c0c8', 0.8, 12), 1: TITANIUM, 2: TITANIUM, 3: CARBON}[tier]
    band = Mat({0: '#2e7fc0', 1: '#2e7fc0', 2: '#3fa34d', 3: '#9a4fd6'}[tier], 0.6, 10)
    r = 6.0 if large else 5.0
    i = Icon()
    i.cyl_v(11.5, 0.8, 5.0, 1.8, shell)
    i.torus(11.5, 1.2, 1.9, 0.8, DARK_STEEL, squash=0.42)
    i.sphere(7.0, 9.0, r, shell)
    i.torus(7.0, 9.0, 2.6, 1.0, band)
    i.sphere(7.0, 9.0, 1.6, Mat('#1e2024', 0.2, 6))
    if large:
        for x, y in ((2.5, 5.0), (11.5, 13.0), (2.5, 13.0)):
            i.sphere(x, y, 0.7, CHROME)
    return i


def conveyor_module():
    i = Icon()
    belt = Mat('#2c2c30', 0.2, 6)
    tread = belt.tint('#4a4a52')
    i.rect(1, 8, 12, 11, belt)
    i.poly([(4, 4), (15.6, 4), (12.6, 8), (1, 8)], lambda x, y: tread if (x + (y - 4) * 0.75) % 3 < 1 else belt,
           (0, -1, 0.5))
    i.poly([(12.6, 8), (15.6, 4), (15.6, 7.5), (12.6, 11.5)], belt, (1, 0, 0.4))
    for cx in (2.2, 11.8):
        i.ellipse(cx, 9.8, 1.5, 1.9, STEEL, normal=(0, 0, 1))
        i.put(cx, 9.8, DARK_STEEL.colour((0, 0, 1)))
    i.cyl_h(13.0, 4.0, 10.5, 2.2, Mat('#e0a830', 0.5, 10), cap=STEEL)
    return i


# ---------------------------------------------------------------- stage 6

def doped_plate(dot):
    i = Icon()
    i.box(1, 3, 14, 13, 2, SILICON)
    for y in range(6, 13, 2):
        for x in range(2 + (y // 2) % 2, 12, 2):
            i.put(x, y, hexc(dot), 0.75)
    for x, y in ((2, 6), (3, 6), (2, 7)):
        i.put(x, y, (240, 246, 255), 0.7)
    return i

def transistor():
    i = Icon()
    for x0, x1 in ((5.5, 4.5), (7.5, 7.5), (9.5, 10.5)):
        i.capsule(x0, 10, x1, 15, 0.55, TIN)
    i.cyl_v(7.5, 3.0, 9.5, 4.0, BLACK)
    i.rect(4, 4, 10, 10, Mat('#303036', 0.3, 8), normal=(0, 0, 1))
    for x in (5, 6, 8):
        i.put(x, 6, (120, 120, 128))
    return i


def sensor():
    i = Icon()
    i.box(1, 8, 14, 14, 2, TITANIUM)
    i.torus(7.0, 8.5, 3.4, 1.0, DARK_STEEL, squash=0.5)
    i.sphere(7.0, 7.0, 3.0, Mat('#2a3a5a', 0.3, 8))
    i.sphere(7.0, 7.0, 3.2, GLASS)
    i.put(7, 7, hexc('#ff3a2a'))
    i.put(12, 10, hexc('#3fe04d'))
    return i


def turbine_blade():
    i = Icon()
    for k in range(7):
        a = math.radians(k * 360 / 7 - 20)
        n = (math.cos(a + 1.2) * 0.7, math.sin(a + 1.2) * 0.7, 0.7)
        tip = (8 + 6.8 * math.cos(a), 8 + 6.8 * math.sin(a))
        side = (8 + 5.0 * math.cos(a + 0.45), 8 + 5.0 * math.sin(a + 0.45))
        i.poly([(8, 8), side, tip, (8 + 2.0 * math.cos(a - 0.3), 8 + 2.0 * math.sin(a - 0.3))], TITANIUM, n)
    i.sphere(8, 8, 2.3, CHROME)
    return i


def robot_arm():
    i = Icon()
    i.cyl_v(4.5, 12.0, 13.5, 3.6, DARK_STEEL)
    i.capsule(4.5, 11, 5.5, 4.5, 1.4, TITANIUM)
    i.capsule(5.5, 4.5, 11.5, 6.0, 1.2, TITANIUM)
    i.sphere(4.5, 11, 1.9, YELLOW_PAINT)
    i.sphere(5.5, 4.5, 1.7, YELLOW_PAINT)
    i.capsule(11.5, 6.0, 14.5, 3.5, 0.6, CHROME)
    i.capsule(11.5, 6.0, 14.5, 8.5, 0.6, CHROME)
    i.sphere(11.5, 6.0, 1.1, DARK_STEEL)
    return i


# ---------------------------------------------------------------- stage 7

def lightweight_frame():
    i = Icon()
    front = [(1.5, 5.5), (10.5, 5.5), (10.5, 14.5), (1.5, 14.5)]
    back = [(x + 4, y - 4) for x, y in front]
    back_mat = CARBON.tint('#2a2c31')
    for a, b in zip(back, back[1:] + back[:1]):
        i.capsule(*a, *b, 0.7, back_mat)
    for a, b in zip(front, back):
        i.capsule(*a, *b, 0.7, CARBON)
    for a, b in zip(front, front[1:] + front[:1]):
        i.capsule(*a, *b, 0.8, CARBON)
    i.capsule(1.5, 14.5, 10.5, 5.5, 0.6, CARBON)
    for x, y in front:
        i.sphere(x, y, 1.0, TITANIUM)
    return i


def rotor_blade():
    i = Icon()
    i.poly([(3, 10), (14.8, 0.6), (15.6, 2.2), (6, 13.5)], CARBON, (-0.4, -0.6, 0.7))
    i.poly([(5.5, 13.5), (15.6, 2.2), (15.6, 3.8), (7, 14.5)], CARBON.tint('#26282d'), (0.4, 0.5, 0.75))
    for t in range(5, 14):
        i.put(t, 13 - t, (130, 136, 150), 0.55)
    i.sphere(4, 12, 2.8, TITANIUM)
    i.sphere(4, 12, 1.1, DARK_STEEL)
    return i


def uv_emitter():
    i = Icon()
    for x, y in ((1, 3), (14, 3), (7, 0), (1, 9), (14, 9), (3, 1), (12, 1)):
        i.glowing(x, y, '#b48cff', 0.8)
    i.cyl_v(7.5, 10.5, 13.5, 4.2, STEEL)
    i.sphere(7.5, 7.0, 2.0, Mat('#e8d8ff', glow=True))
    i.sphere(7.5, 7.0, 4.0, Mat('#9a5af0', 1.0, 8, alpha=0.55))
    i.cyl_v(7.5, 7.0, 10.5, 4.0, Mat('#9a5af0', 1.0, 8, alpha=0.55), tilt=0.01)
    return i


def lead_frame():
    i = Icon()
    gold = Mat('#d8a84a', 0.9, 10)
    i.poly([(0.4, 11), (12.6, 11), (12.6, 12.5), (0.4, 12.5)], gold, (0, 0.3, 1))
    i.poly(BOARD_TOP, gold, (0, -0.55, 0.85))
    inner = [(4.6, 5.0), (13.4, 5.0), (11.4, 9.5), (2.6, 9.5)]
    i.poly(inner, Mat('#000000'), (0, 0, 1))
    for y in range(16):
        for x in range(16):
            if i.px[y][x] == (0, 0, 0) or (i.px[y][x] is not None and max(i.px[y][x]) < 12):
                i.px[y][x] = None
    for gx in range(2, 11, 2):
        x0, y0 = on_board(gx, 2)
        x1, y1 = on_board(6 + (gx - 6) * 0.3, 3.6)
        i.capsule(x0, y0, x1, y1, 0.45, gold)
        x0, y0 = on_board(gx, 6.5)
        x1, y1 = on_board(6 + (gx - 6) * 0.3, 5.0)
        i.capsule(x0, y0, x1, y1, 0.45, gold)
    x, y = on_board(5, 4)
    i.rect(x, y, x + 2, y + 1, gold, normal=(0, -0.5, 0.85))
    return i


def photomask(colour):
    i = Icon()
    i.box(0, 2, 15, 14, 2, Mat('#8a96a4', 0.7, 12))
    i.rect(1, 5, 12, 13, Mat('#d8eef6', 1.0, 6, alpha=0.9))
    c = Mat(colour, 0.6, 10)
    for y in (6, 8, 10, 12):
        i.rect(2, y, 11, y, c)
    for x in (4, 8):
        i.rect(x, 6, x, 12, c)
    for x, y in ((2, 5), (3, 5), (4, 5)):
        i.put(x, y, (255, 255, 255), 0.6)
    return i


WAFER_BASES = {1: '#6d7a8c', 2: '#a8b8cc', 3: '#6a5cb0', 4: '#c0507e', 5: '#c0507e', 6: '#5e66b8', 7: '#5f7a64',
               8: '#c4a85a'}


def wafer(step):
    i = Icon()
    base = hexc(WAFER_BASES[step])
    rim = Mat(tuple(int(v * 0.7) for v in base), 0.3, 8)
    i.ellipse(7.5, 9.0, 7.3, 4.8, rim, normal=(0, 1, 0.5))
    sheen = (255, 255, 255) if step <= 2 else (255, 225, 245)

    def surface(x, y):
        band = abs((x - y) - 1) <= 1.5
        return Mat(mix(base, sheen, 0.22) if band else base, 0.35, 6, flat=True)
    i.paint(lambda x, y: ((x - 7.5) / 7.3) ** 2 + ((y - 7.6) / 4.8) ** 2 <= 1, lambda x, y: (0, -0.5, 0.85), surface)
    for x in range(6, 10):
        i.px[13][x] = None
        if i.px[12][x] is not None:
            i.px[12][x] = rim.colour((0, 1, 0.5))
    if step >= 5:
        line = (60, 30, 90) if step == 5 else (70, 40, 40) if step == 6 else (235, 225, 170)
        for y in range(4, 12, 2):
            for x in range(2, 14):
                if ((x + 0.5 - 7.5) / 6.4) ** 2 + ((y + 0.5 - 7.6) / 3.9) ** 2 <= 1:
                    i.put(x, y, line, 0.5)
        for x in range(3, 13, 3):
            for y in range(4, 12):
                if ((x + 0.5 - 7.5) / 6.4) ** 2 + ((y + 0.5 - 7.6) / 3.9) ** 2 <= 1:
                    i.put(x, y, line, 0.5)
    i.put(4, 5, (255, 255, 255), 0.7)
    i.put(5, 4, (255, 255, 255), 0.5)
    return i


def die():
    i = Icon()
    i.box(2, 4, 13, 13, 2, SILICON)
    gold = GOLD
    for k in range(3, 11, 2):
        i.put(k, 7, gold.colour((0, -0.3, 1)))
        i.put(k, 13, gold.colour((0, -0.3, 1)))
        i.put(2, k + 2, gold.colour((0, -0.3, 1)))
        i.put(10, k + 2, gold.colour((0, -0.3, 1)))
    i.rect(5, 9, 7, 11, Mat('#9aa8c8', 0.9, 8))
    return i


def chip(colour, large):
    i = Icon()
    x0, y0, x1, y1 = (2, 3, 13, 13) if large else (3, 4, 12, 12)
    for k in range(x0 + 1, x1 - 1, 2):
        i.capsule(k, y1 - 1, k - 0.4, y1 + 1.8, 0.5, TIN)
    for k in range(y0 + 3, y1, 2):
        i.capsule(x1 - 1, k, x1 + 1.5, k - 0.5, 0.5, TIN)
    i.box(x0, y0, x1, y1, 2, BLACK)
    if large:
        i.box(x0 + 3, y0 + 3, x1 - 4, y1 - 3, 1, CHROME)
    i.sphere(x0 + 2, y0 + 4.5, 0.6, Mat('#5a5a60'))
    i.rect(x1 - 5, y1 - 3, x1 - 4, y1 - 2, Mat(colour, glow=colour == TYPE_COLOURS['quantum'], spec=0.4))
    return i


def pile(colours, speck):
    i = Icon()
    import random
    rnd = random.Random(colours[0])

    def inside(x, y):
        return y > 6 and abs(x - 8) <= (y - 6) * 0.95 + 1.2 and y < 15

    def normal(x, y):
        return (x - 8) / 7, -0.75, 0.65
    i.paint(inside, normal, lambda x, y: Mat(rnd.choice(colours), 0.15, 6) if rnd.random() > 0.12 else Mat(speck, 0.6, 8))
    return i


def boron():
    i = Icon()
    m = Mat('#4a4a52', 0.9, 14)
    for cx, cy, r in ((5.0, 10.5, 3.6), (10.5, 11.0, 3.8), (8.0, 6.0, 3.2)):
        i.sphere(cx, cy, r, m)
    return i


def circuits():
    return {
        'phenolic_board': board('#8a5428', '#d89a50'),
        'analog_circuit': board('#8a5428', '#d89a50', [('tube', 2.5, 4.5, None), ('cap', 6.5, 3.5, '#2f5fb8'),
                                                       ('cap', 9.0, 3.0, '#2f5fb8'), ('res', 5.0, 6.5, None),
                                                       ('tube', 10.0, 6.5, None)]),
        'ceramic_board': board('#e6e2d6', '#c8a040'),
        'electronic_circuit': board('#e6e2d6', '#c8a040', [('chip', 2, 4, '#5a5a60'), ('cap', 8.5, 3.5, '#2f5fb8'),
                                                           ('res', 4.5, 6.5, None), ('chip', 8, 7, '#5a5a60')]),
        'epoxy_board': board('#2f7a40', '#e0c050'),
        'digital_circuit': board('#2f7a40', '#e0c050', [('chip', 2, 4, TYPE_COLOURS['logic']),
                                                        ('chip', 7, 4, TYPE_COLOURS['memory']),
                                                        ('chip', 4, 7, TYPE_COLOURS['logic'])]),
        'advanced_digital_circuit': board('#244a7a', '#e0c050', [('bigchip', 2, 5, TYPE_COLOURS['processor']),
                                                                 ('chip', 8, 3, TYPE_COLOURS['memory']),
                                                                 ('chip', 8, 7, TYPE_COLOURS['memory'])]),
        'quantum_circuit': board('#33204f', '#c9a6ff', [('bigchip', 4, 6, TYPE_COLOURS['quantum']),
                                                        ('chip', 1, 4, TYPE_COLOURS['processor'])]),
    }


def power_regulator():
    """What the ship sends in the first capsule: too clean for anything made on the ground. A white housing with
    cooling fins, two copper terminals and a cyan core."""
    i = Icon()
    white = Mat('#dfe3e8')
    i.capsule(3.5, 3, 3.5, 5, 1.2, Mat('#c8743a'))
    i.capsule(10.5, 3, 10.5, 5, 1.2, Mat('#c8743a'))
    i.box(1, 3, 14, 14, 3, white)
    for x in (2, 4, 8, 10):
        i.rect(x, 7, x, 13, Mat('#8f98a4'))
    i.rect(5, 7, 7, 13, DARK_STEEL)
    i.rect(5, 8, 7, 12, Mat('#38d8e8', glow=True))
    i.put(6, 9, (235, 255, 255))
    i.put(6, 10, (200, 250, 255))
    return i


def heat_regulator():
    """From the second capsule: the same white housing, with a copper coil around a glowing core."""
    i = Icon()
    white = Mat('#dfe3e8')
    i.box(1, 1, 14, 4, 2, white)
    i.box(1, 11, 14, 14, 2, white)
    i.rect(3, 5, 12, 10, DARK_STEEL)
    i.rect(6, 5, 9, 10, Mat('#ff9a30', glow=True))
    i.rect(7, 6, 8, 9, Mat('#ffe9a0', glow=True))
    for y in (5, 7, 9):
        i.rect(3, y, 5, y, Mat('#c8743a'))
        i.rect(10, y, 12, y, Mat('#c8743a'))
    i.put(3, 13, (56, 216, 232))
    return i


def process_computer():
    """From the third capsule: a white housing with a cyan screen that shows a curve, and a row of keys."""
    i = Icon()
    white = Mat('#dfe3e8')
    i.box(1, 1, 14, 14, 3, white)
    i.rect(3, 3, 12, 9, Mat('#173038'))
    for x, y in ((3, 8), (4, 8), (5, 7), (6, 5), (7, 4), (8, 5), (9, 7), (10, 7), (11, 6), (12, 6)):
        i.put(x, y, (80, 232, 245))
    for x in (3, 5, 7):
        i.rect(x, 11, x, 12, Mat('#8f98a4'))
    i.rect(11, 11, 12, 12, Mat('#ff9a30', glow=True))
    return i


def draw_all():
    icons = {
        'iron_bolts': iron_bolts(), 'spring': spring(), 'gearbox': gearbox(), 'gasket': gasket(),
        'pressure_valve': pressure_valve(), 'pressure_gauge': pressure_gauge(), 'small_piston': small_piston(),
        'small_heat_exchanger': heat_exchanger(0), 'medium_heat_exchanger': heat_exchanger(1),
        'large_heat_exchanger': heat_exchanger(2), 'redstone_control_module': redstone_control_module(),
        'conductor': conductor(), 'resistor': resistor(), 'capacitor': capacitor(), 'vacuum_tube': vacuum_tube(),
        'copper_coil': copper_coil(), 'magnetic_steel_rod': magnetic_steel_rod(),
        'motor': motor(0, False), 'large_motor': motor(1, True), 'advanced_motor': motor(2, False),
        'large_advanced_motor': motor(3, True),
        'pump': pump(0, False), 'large_pump': pump(1, True), 'advanced_pump': pump(2, False),
        'large_advanced_pump': pump(3, True), 'conveyor_module': conveyor_module(),
        'n_doped_plate': doped_plate('#e0503a'), 'p_doped_plate': doped_plate('#3a80e0'),
        'transistor': transistor(), 'sensor': sensor(), 'turbine_blade': turbine_blade(), 'robot_arm': robot_arm(),
        'lightweight_frame': lightweight_frame(), 'rotor_blade': rotor_blade(), 'uv_emitter': uv_emitter(),
        'lead_frame': lead_frame(), 'die': die(),
        'logic_gates': chip(TYPE_COLOURS['logic'], False), 'memory_chip': chip(TYPE_COLOURS['memory'], False),
        'processing_unit': chip(TYPE_COLOURS['processor'], True), 'quantum_chip': chip(TYPE_COLOURS['quantum'], True),
        'phosphorus': pile(['#c63a2c', '#b8301f', '#d64a38'], '#ff8a70'),
        'boric_acid': pile(['#eeeee6', '#e2e2da', '#f8f8f2'], '#ffffff'),
        'boron': boron(), 'power_regulator': power_regulator(),
        'heat_regulator': heat_regulator(), 'process_computer': process_computer(),
    }
    icons.update(circuits())
    for t, c in TYPE_COLOURS.items():
        icons[f'{t}_photomask'] = photomask(c)
    for step, n in enumerate(('silicon_wafer', 'polished_wafer', 'oxidized_wafer', 'coated_wafer', 'exposed_wafer',
                              'etched_wafer', 'doped_wafer', 'metallized_wafer'), start=1):
        icons[n] = wafer(step)
    return {n: icon.rgba() for n, icon in icons.items()}
