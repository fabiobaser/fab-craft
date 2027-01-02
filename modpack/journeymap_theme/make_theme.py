"""Draws the JourneyMap theme "Fabrica": the look of the machine screens of Fab Core for the map.

python modpack/journeymap_theme/make_theme.py modpack/overrides/journeymap/icon/theme   (needs Pillow)
Colours and frame are those of mods/fab-core/docs/design/machine-ui/make_textures.py. All icons are our own.
"""
import json, math, sys
from pathlib import Path
from PIL import Image, ImageDraw

NAME, DIR = 'Fabrica', 'fabrica'
ROOT = Path(sys.argv[1]); OUT = ROOT / DIR
OUTLINE, LIGHT, METAL, PANEL, HEADER, LINE = '141418', '5c5c64', '4c4850', '2c2c30', '202024', '3c3840'
GLOW = ('733005', 'a84c14', 'db7a1d', 'ff9d3c')


def rgba(c, a=255):
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def new(w, h):
    return Image.new('RGBA', (w, h))


def rect(im, x, y, w, h, c, a=255):
    if w > 0 and h > 0:
        im.paste(rgba(c, a), (x, y, x + w, y + h))


def save(im, path, scale=1):
    p = OUT / path
    p.parent.mkdir(parents=True, exist_ok=True)
    im.resize((im.width * scale, im.height * scale), Image.NEAREST).save(p)


def bolt(im, x, y):
    rect(im, x, y, 6, 6, OUTLINE)
    rect(im, x + 1, y + 1, 4, 4, METAL)
    rect(im, x + 1, y + 1, 3, 3, '77777d')
    rect(im, x + 3, y + 2, 1, 2, '5a5a60')
    rect(im, x + 2, y + 3, 1, 1, '5a5a60')


# --- buttons: 20 x 20 in a field of 24, so the metal of the toolbar stays visible around them
def button(fill, top, bottom):
    im = new(24, 24)
    rect(im, 2, 2, 20, 20, OUTLINE)
    rect(im, 3, 3, 18, 18, fill)
    rect(im, 3, 3, 18, 1, top)
    rect(im, 3, 20, 18, 1, bottom)
    return im


def chosen():
    im = button(HEADER, '18181b', LINE)
    rect(im, 3, 3, 2, 18, 'ee8526')
    rect(im, 3, 3, 2, 1, 'ffc27a')
    return im


for kind in ('button', 'toggle'):
    save(button('3a3a40', LIGHT, '26262b'), f'control/fab_{kind}_off.png', 4)
    save(button('4a4a52', '8d8f98', '303036'), f'control/fab_{kind}_hover.png', 4)
    save(button('232327', '2c2c31', '1c1c20'), f'control/fab_{kind}_disabled.png', 4)
save(button('4a4a52', '8d8f98', '303036'), 'control/fab_button_on.png', 4)
save(chosen(), 'control/fab_toggle_on.png', 4)

# --- toolbars. JourneyMap draws begin and end first and the stretched middle over them, 28 thick.
T = 28
inner = new(1, T)
for y, c in enumerate([OUTLINE, LIGHT] + [PANEL] * (T - 4) + [LIGHT, OUTLINE]):
    rect(inner, 0, y, 1, 1, c)


def cap(w, left):
    im = new(w, T)
    im.paste(inner.resize((w, T)), (0, 0))
    rect(im, 0 if left else w - 1, 0, 1, T, OUTLINE)
    rect(im, 1 if left else w - 2, 0, 1, T, LIGHT)
    rect(im, 0 if left else w - 1, 0, 1, T, OUTLINE)
    for y in (0, T - 6):
        bolt(im, 0 if left else w - 6, y)
    return im


strip = new(100, T)
strip.paste(inner.resize((100, T)), (0, 0))
for y in (0, T - 2):
    rect(strip, 34, y, 32, 2, OUTLINE)
    for inset, c in zip((0, 1, 10), GLOW):
        rect(strip, 34 + inset, y, 32 - 2 * inset, 2, c)
CAP_A, CAP_B = 7, 9
a, b = cap(CAP_A, True), cap(CAP_B, False)
save(a, 'container/htoolbar_begin.png', 4)
save(b, 'container/htoolbar_end.png', 4)
save(strip, 'container/htoolbar_inner.png', 4)
turn = Image.Transpose.TRANSPOSE
save(a.transpose(turn), 'container/vtoolbar_begin.png', 4)
save(b.transpose(turn), 'container/vtoolbar_end.png', 4)
save(inner.resize((1, T)).transpose(turn), 'container/vtoolbar_inner.png', 4)

# --- square minimap: the frame lies on the edge of the map. Sizes are screen pixels; P of them are one pixel of the look.
P, CORNER = 3, 24
EDGE = [OUTLINE, LIGHT, METAL, OUTLINE]


def edge(horizontal, flip, length=1, glow=False):
    im = new(length, 4)
    for y, c in enumerate(EDGE if not flip else [OUTLINE, METAL, LIGHT, OUTLINE]):
        rect(im, 0, y, length, 1, c)
    if glow:
        m = length // 2; h = length * 15 // 100
        rect(im, m - h - 2, 0, 2 * h + 4, 4, OUTLINE)
        for part, c in zip((h, h - h // 25, h * 3 // 8), GLOW):
            rect(im, m - part, 1, 2 * part, 2, c)
        rect(im, m - h * 3 // 8, 1, h * 3 // 4, 1, GLOW[3])
    im = im.resize((length, 4 * P), Image.NEAREST)
    return im if horizontal else im.transpose(turn)


for name, im in (('top', edge(True, False, 600, True)), ('bottom', edge(True, True, 600, True)),
                 ('left', edge(False, False)), ('right', edge(False, True))):
    save(im, f'minimap/square/fab_{name}.png')
for name, (fx, fy) in {'topleft': (0, 0), 'topright': (1, 0), 'bottomleft': (0, 1), 'bottomright': (1, 1)}.items():
    # 8 x 8 pixels of the look around the corner of the map; the edges arrive in the middle, the bolt covers the joint
    im = new(8, 8)
    for i in range(4):
        h = (EDGE if not fy else [OUTLINE, METAL, LIGHT, OUTLINE])[i]
        v = (EDGE if not fx else [OUTLINE, METAL, LIGHT, OUTLINE])[i]
        rect(im, 4 if not fx else 0, 2 + i, 4, 1, h)
        rect(im, 2 + i, 4 if not fy else 0, 1, 4, v)
    bolt(im, 1, 1)
    save(im, f'minimap/square/fab_{name}.png', P)


# --- round minimap, drawn four times as large and reduced, so the ring is smooth
def ring(size, thick):
    k = 4; n = size * k; c = n / 2
    im = new(n, n); d = ImageDraw.Draw(im)

    def disc(r, col):
        d.ellipse((c - r, c - r, c + r, c + r), fill=col)
    u = thick / 12 * k                     # one unit = a twelfth of the thickness
    R = c - 3 * u
    for off, col in ((0, OUTLINE), (2.5, LIGHT), (5, METAL), (9.5, OUTLINE)):
        disc(R - off * u, rgba(col))
    for mid in (90, 270):                  # light strips at the top and the bottom
        for half, col in ((27, OUTLINE), (26, GLOW[0]), (24.5, GLOW[1]), (16, GLOW[2]), (11, GLOW[3])):
            r = R - (1.5 if col == OUTLINE else 2.5) * u
            d.arc((c - r, c - r, c + r, c + r), mid - half, mid + half, fill=rgba(col), width=round((9 if col == OUTLINE else 7) * u))
    disc(R - 12 * u, (0, 0, 0, 0))
    for deg in (45, 135, 225, 315):        # bolts
        x, y = c + (R - 6 * u) * math.cos(math.radians(deg)), c + (R - 6 * u) * math.sin(math.radians(deg))
        for h, col in ((9, OUTLINE), (6.3, METAL)):
            d.rectangle((x - h * u, y - h * u, x + h * u, y + h * u), fill=rgba(col))
        d.rectangle((x - 6.3 * u, y - 6.3 * u, x + 3 * u, y + 3 * u), fill=rgba('77777d'))
    return im.resize((size, size), Image.LANCZOS), (R - 6 * u) / k


for size, thick in ((256, 11), (512, 14)):
    im, r = ring(size, thick)
    save(im, f'minimap/circle/fab_rim_{size}.png')
    k = 4; m = Image.new('L', (size * k, size * k)); c = size * k / 2
    ImageDraw.Draw(m).ellipse((c - r * k, c - r * k, c + r * k, c + r * k), fill=255)
    m = m.resize((size, size), Image.LANCZOS)
    w = Image.new('RGBA', (size, size), (255, 255, 255, 255)); w.putalpha(m)
    save(Image.composite(w, new(size, size), m.point(lambda v: 255 if v else 0)), f'minimap/circle/fab_mask_{size}.png')

# plates for N, E, S, W
plate = new(8, 8)
rect(plate, 0, 0, 8, 8, OUTLINE); rect(plate, 1, 1, 6, 6, LIGHT); rect(plate, 2, 2, 4, 4, HEADER)
for shape in ('circle', 'square'):
    save(plate, f'minimap/{shape}/fab_compass_point.png', P)

# --- icons, 12 x 12
ICONS = {}
name = None
for line in (Path(__file__).parent / 'icons.txt').read_text().splitlines():
    if line.startswith('='):
        name = line[1:].strip(); ICONS[name] = []
    elif line:
        ICONS[name].append(line)
for name, rows in ICONS.items():
    assert len(rows) == 12 and all(len(r) == 12 for r in rows), (name, len(rows), [len(r) for r in rows])
    im = new(24, 24)
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                rect(im, 6 + x, 6 + y, 1, 1, 'ffffff', 255 if ch == '#' else 140)
    save(im, f'icon/{name}.png', 4)


# --- the theme file
def col(c, a=1.0):
    return {'color': '#' + c, 'alpha': a}


def img(w, h):
    return {'width': w, 'height': h, **col('ffffff')}


def label(bg, alpha, fg, hi='ffad4d', margin=2, shadow=False):
    return {'margin': margin, 'background': col(bg, alpha), 'foreground': col(fg), 'highlight': col(hi), 'shadow': shadow}


white = col('ffffff')
control = {'useThemeImages': True, 'width': 24, 'height': 24, 'prefix': 'fab_',
           'tooltipOnStyle': '§6', 'tooltipOffStyle': '§f', 'tooltipDisabledStyle': '§8',
           'iconOn': col('ffad4d'), 'iconOff': col('c9cad1'), 'iconHoverOn': col('ffd9a8'), 'iconHoverOff': white,
           'iconDisabled': col('5c5c64'), 'buttonOn': white, 'buttonOff': white, 'buttonHoverOn': white,
           'buttonHoverOff': white, 'buttonDisabled': white}
minimap = {'margin': 16, 'labelTop': label(OUTLINE, .85, 'ebebef'), 'labelTopInside': False,
           'labelBottom': label(OUTLINE, .85, 'ebebef'), 'labelBottomInside': False,
           'compassLabel': label(OUTLINE, 0, 'ffad4d', margin=0), 'compassPoint': img(8 * P, 8 * P),
           'compassPointLabelPad': 8, 'compassPointOffset': 0.0, 'compassShowNorth': True, 'compassShowSouth': True,
           'compassShowEast': True, 'compassShowWest': True, 'waypointOffset': 0.0,
           'reticle': col(OUTLINE, .35), 'reticleHeading': col('ee8526', .6), 'reticleThickness': 2.0,
           'reticleHeadingThickness': 2.0, 'reticleOffsetOuter': 20, 'reticleOffsetInner': 20, 'frame': white,
           'prefix': 'fab_'}
e = 4 * P
theme = {
    'schema': 2, 'author': 'Fabrica', 'name': NAME, 'directory': DIR,
    'container': {'toolbar': {
        'horizontal': {'useThemeImages': True, 'prefix': 'h', 'margin': 10, 'padding': 0,
                       'begin': img(CAP_A, T), 'inner': img(24, T), 'end': img(CAP_B, T)},
        'vertical': {'useThemeImages': True, 'prefix': 'v', 'margin': 6, 'padding': 0,
                     'begin': img(T, CAP_A), 'inner': img(T, 24), 'end': img(T, CAP_B)}}},
    'control': {'button': control, 'toggle': control},
    'fullscreen': {'background': col(HEADER), 'statusLabel': label(OUTLINE, .85, 'ebebef')},
    'icon': img(24, 24),
    'minimap': {
        'circle': {**minimap, 'rim256': img(256, 256), 'mask256': img(256, 256), 'rim512': img(512, 512),
                   'mask512': img(512, 512), 'rotates': False, 'compassPointOffset': -9.0},
        'square': {**minimap, 'topLeft': img(CORNER, CORNER), 'topRight': img(CORNER, CORNER),
                   'bottomLeft': img(CORNER, CORNER), 'bottomRight': img(CORNER, CORNER),
                   'top': img(1, e), 'bottom': img(1, e), 'left': img(e, 1), 'right': img(e, 1)}}}
(OUT / f'{NAME}.theme2.json').write_text(json.dumps(theme, indent=2, ensure_ascii=False) + '\n', encoding='utf8', newline='\n')
(ROOT / 'default.theme.config').write_text(
    json.dumps({'directory': DIR, 'filename': NAME, 'name': NAME}, indent=2) + '\n', encoding='utf8', newline='\n')
