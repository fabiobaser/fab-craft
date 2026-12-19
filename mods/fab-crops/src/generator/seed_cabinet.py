"""Makes the textures and the block model of the Seed Cabinet.

The cabinet is 3 blocks wide, 2 high and 1 deep, with the front facing north and the controller (middle bottom) as
origin: x -16..32, y 0..32, z 0..16. The front is an old wooden seed cabinet: three rows of small drawers and one row of
large ones, each with a seed packet label and a handle.

Run it with:  python -I mods/fab-crops/src/generator/seed_cabinet.py
It writes into mods/fab-crops/src/main/resources/assets/fabcrops and needs nothing but Python.
"""
import json
import pathlib
import random
import struct
import zlib

ASSETS = pathlib.Path(__file__).resolve().parents[1] / "main" / "resources" / "assets" / "fabcrops"


def png(path, pixels):
    """Writes rows of (r, g, b, a) tuples as an RGBA PNG."""
    height = len(pixels)
    width = len(pixels[0])
    raw = b"".join(b"\x00" + bytes(c for px in row for c in px) for row in pixels)

    def chunk(kind, data):
        body = kind + data
        return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xFFFFFFFF)

    data = b"\x89PNG\r\n\x1a\n"
    data += chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
    data += chunk(b"IDAT", zlib.compress(raw, 9))
    data += chunk(b"IEND", b"")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)


def rgb(hex_color):
    return tuple(int(hex_color[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


class Canvas:
    def __init__(self, width, height, color):
        self.width = width
        self.height = height
        self.pixels = [[rgb(color)] * width for _ in range(height)]

    def rect(self, x, y, w, h, color):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                self.pixels[yy][xx] = rgb(color)

    def dot(self, x, y, color):
        self.pixels[y][x] = rgb(color)

    def grain(self, rng, x, y, w, h, colors, chance=0.18):
        """Short horizontal streaks of wood grain."""
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                if rng.random() < chance:
                    self.pixels[yy][xx] = rgb(rng.choice(colors))

    def save(self, name):
        png(ASSETS / "textures" / "block" / f"{name}.png", self.pixels)


OAK = "#8A5A2B"
OAK_DARK = "#5E3B1C"
GAP = "#3A220F"
FACE = "#B07A44"
FACE_LIGHT = "#C9925A"
FACE_SHADOW = "#7D5128"
GRAIN = ["#9C6A38", "#A57240", "#80542A"]
LABEL = "#EFE6CC"
LABEL_EDGE = "#CDBF9C"
HANDLE = "#5C5C5C"
PICTURES = [
    ("#C8322D", "#4E9A3A"),  # red flower
    ("#E86A9A", "#4E9A3A"),  # pink flower
    ("#E8892A", "#4E9A3A"),  # carrot
    ("#E8C93A", "#4E9A3A"),  # yellow flower
    ("#6A3F9A", "#4E9A3A"),  # aster
    ("#3F5FBF", "#4E9A3A"),  # blue flower
    ("#4E9A3A", "#2F6B1F"),  # lettuce
    ("#7A1F3A", "#4E9A3A"),  # beet
    ("#E0B24A", "#8A6A2A"),  # wheat
]

CROWN = 2  # rows of the crown moulding at the top
PLINTH = 2  # rows of the base at the bottom
SMALL_ROWS = 3
SMALL = (6, 6)  # face of a small drawer
LARGE = (9, 6)  # face of a large drawer


def drawers():
    """(x, y, w, h) of every drawer face in the front texture, left to right and top to bottom."""
    faces = []
    halves = [1, 25]  # left edge of each half; the stile between them is x 23..25
    y = CROWN
    for row in range(SMALL_ROWS + 1):
        w, h = SMALL if row < SMALL_ROWS else LARGE
        count = 3 if row < SMALL_ROWS else 2
        for half in halves:
            for i in range(count):
                faces.append((half + 1 + i * (w + 1), y + 1, w, h))
        y += h + 1
    return faces


def front(rng):
    c = Canvas(48, 32, OAK)
    c.grain(rng, 0, 0, 48, 32, ["#7E5226", "#94622F"], 0.12)
    # crown moulding and base
    c.rect(0, 0, 48, 1, "#A06C38")
    c.rect(0, 1, 48, 1, OAK_DARK)
    c.rect(0, 30, 48, 1, OAK_DARK)
    c.rect(0, 31, 48, 1, "#6E4522")
    # frame edges and the stile in the middle
    c.rect(0, 2, 1, 28, OAK_DARK)
    c.rect(47, 2, 1, 28, OAK_DARK)
    c.rect(23, 2, 2, 28, "#7A4E24")
    c.rect(23, 2, 1, 28, "#966230")
    for i, (x, y, w, h) in enumerate(drawers()):
        # the gap around the drawer, then the face with light and shadow
        c.rect(x - 1, y - 1, w + 2, h + 2, GAP)
        c.rect(x, y, w, h, FACE)
        c.grain(rng, x, y, w, h, GRAIN, 0.2)
        c.rect(x, y, w, 1, FACE_LIGHT)
        c.rect(x, y, 1, h, FACE_LIGHT)
        c.rect(x, y + h - 1, w, 1, FACE_SHADOW)
        c.rect(x + w - 1, y, 1, h, FACE_SHADOW)
        # the seed packet label, with a small picture of the crop
        lx = x + (w - 4) // 2
        ly = y + 1
        c.rect(lx, ly, 4, 3, LABEL)
        c.rect(lx, ly + 2, 4, 1, LABEL_EDGE)
        top, bottom = PICTURES[rng.randrange(len(PICTURES))]
        c.dot(lx + 1, ly, top)
        c.dot(lx + 2, ly, top)
        c.dot(lx + 1, ly + 1, bottom)
        c.dot(lx + 2, ly + 1, top if rng.random() < 0.5 else bottom)
        # where the handle sits (the handle itself is a model element)
        c.rect(x + w // 2 - 1, y + h - 2, 2, 1, HANDLE)
    c.save("seed_cabinet_front")


def side(rng):
    c = Canvas(16, 32, OAK)
    c.grain(rng, 0, 0, 16, 32, ["#7E5226", "#94622F", "#A06C38"], 0.15)
    c.rect(0, 0, 16, 1, "#A06C38")
    c.rect(0, 1, 16, 1, OAK_DARK)
    c.rect(0, 30, 16, 1, OAK_DARK)
    c.rect(0, 31, 16, 1, "#6E4522")
    # a sunk panel
    c.rect(2, 4, 12, 24, "#7A4E24")
    c.rect(3, 5, 10, 22, "#83562A")
    c.grain(rng, 3, 5, 10, 22, ["#7A4E24", "#8E5D2D"], 0.2)
    c.rect(2, 27, 12, 1, "#A06C38")
    c.rect(13, 4, 1, 24, "#A06C38")
    c.save("seed_cabinet_side")


def planks(rng, name, width, height):
    c = Canvas(width, height, OAK)
    c.grain(rng, 0, 0, width, height, ["#7E5226", "#94622F", "#A06C38"], 0.18)
    for y in range(3, height, 4):
        c.rect(0, y, width, 1, OAK_DARK)
    c.save(name)


def handle():
    c = Canvas(16, 16, "#6A6A6A")
    c.rect(0, 0, 16, 4, "#A8A8A8")
    c.rect(0, 12, 16, 4, "#3C3C3C")
    c.save("seed_cabinet_handle")


def face(uv, texture, rotation=0):
    result = {"uv": uv, "texture": texture}
    if rotation:
        result["rotation"] = rotation
    return result


def box(name, frm, to, faces):
    return {"name": name, "from": frm, "to": to, "faces": faces}


def model():
    elements = [
        box("body", [-16, 0, 0], [32, 32, 16], {
            "north": face([0, 0, 16, 16], "#front"),
            "south": face([0, 0, 16, 16], "#back"),
            "east": face([0, 0, 16, 16], "#side"),
            "west": face([0, 0, 16, 16], "#side"),
            "up": face([0, 0, 16, 16], "#top"),
            "down": face([0, 0, 16, 16], "#top"),
        }),
        # the crown moulding stands out at the front and the sides
        box("crown", [-16, 30, -1], [32, 32, 0], {
            "north": face([0, 0, 16, 1], "#front"),
            "up": face([0, 0, 16, 1], "#top"),
            "down": face([0, 15, 16, 16], "#top"),
            "east": face([15, 0, 16, 1], "#side"),
            "west": face([0, 0, 1, 1], "#side"),
        }),
        box("plinth", [-16, 0, -0.5], [32, 2, 0], {
            "north": face([0, 15, 16, 16], "#front"),
            "up": face([0, 0, 16, 0.5], "#top"),
            "east": face([15, 15, 16, 16], "#side"),
            "west": face([0, 15, 1, 16], "#side"),
        }),
    ]
    # One handle per drawer. Texture x maps to model x -16..32, texture y 0..32 to model y 32..0.
    for i, (x, y, w, h) in enumerate(drawers()):
        hx = -16 + x + w // 2 - 1
        hy = 32 - (y + h - 1)
        elements.append(box(f"handle_{i}", [hx, hy, -0.5], [hx + 2, hy + 1, 0], {
            "north": face([0, 4, 16, 12], "#handle"),
            "up": face([0, 0, 16, 4], "#handle"),
            "down": face([0, 12, 16, 16], "#handle"),
            "east": face([0, 4, 4, 12], "#handle"),
            "west": face([12, 4, 16, 12], "#handle"),
        }))
    data = {
        "parent": "block/block",
        "textures": {
            "particle": "fabcrops:block/seed_cabinet_side",
            "front": "fabcrops:block/seed_cabinet_front",
            "side": "fabcrops:block/seed_cabinet_side",
            "top": "fabcrops:block/seed_cabinet_top",
            "back": "fabcrops:block/seed_cabinet_back",
            "handle": "fabcrops:block/seed_cabinet_handle",
        },
        "display": {
            "gui": {"rotation": [30, 225, 0], "translation": [0, -2, 0], "scale": [0.3, 0.3, 0.3]},
            "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.15, 0.15, 0.15]},
            "fixed": {"rotation": [0, 0, 0], "translation": [0, -2, 0], "scale": [0.3, 0.3, 0.3]},
            "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.2, 0.2, 0.2]},
            "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.12, 0.12, 0.12]},
            "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 0, 0], "scale": [0.12, 0.12, 0.12]},
        },
        "elements": elements,
    }
    path = ASSETS / "models" / "block" / "seed_cabinet.json"
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    rng = random.Random(7)
    front(rng)
    side(rng)
    planks(rng, "seed_cabinet_top", 48, 16)
    planks(rng, "seed_cabinet_back", 48, 32)
    handle()
    model()
