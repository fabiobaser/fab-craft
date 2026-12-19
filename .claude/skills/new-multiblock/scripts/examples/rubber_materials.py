"""Resources of the rubber chain of Fab Core (DESIGN.md: Rubber): placeholder textures (16 x 16, drawn in code so they
can be redrawn by hand later), item models, the tag c:rubbers, the Create belt recipe and the English names. The Java
registrations are in ModContent. The Rubber Dandelion that gives the latex is a crop of Fab Crops.

    python -I rubber_materials.py <fab-core>/src/main/resources
"""
import json
import os
import random
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
from bbmodel import hexc, shade  # noqa: E402
from stage2_3_textures import blank, blob, outline, pile, put, save  # noqa: E402
from stage4_7_materials import write  # noqa: E402

ITEMS = {
    'latex': 'Latex', 'raw_rubber': 'Raw Rubber', 'rubber_compound': 'Rubber Compound',
    'vulcanized_rubber': 'Vulcanized Rubber', 'carbon_black': 'Carbon Black',
    'insulated_copper_wire': 'Insulated Copper Wire',
}


def droplet(name, out):
    """A drop of milky latex."""
    rnd = random.Random(name)
    px = blank()
    cols = [hexc('#f2efe4'), hexc('#ebe7da'), hexc('#f7f5ee')]
    for y in range(2, 15):
        half = 0.5 + (y - 2) * 0.55 if y < 9 else 4.2 - max(0, y - 12) * 1.2
        for x in range(16):
            if abs(x - 7.5) <= half:
                c = rnd.choice(cols)
                if x < 7 and 6 <= y <= 10:
                    c = hexc('#ffffff')
                elif x > 9 or y >= 13:
                    c = hexc('#cfc9b8')
                put(px, x, y, c)
    outline(px, hexc('#8a8472'))
    save(px, out)


def sheet(name, cols, light, darkc, out, ribbed=False):
    """A rolled-up sheet of rubber, seen from the side: a thick roll with a spiral end."""
    rnd = random.Random(name)
    px = blank()
    blob(px, rnd, 7.5, 8.5, 6, 4.5, cols, light, darkc)
    for x, y in ((6, 8), (7, 8), (8, 8), (9, 9), (8, 10), (6, 10), (5, 9), (5, 7), (7, 6), (10, 7)):
        put(px, x, y, shade(darkc, 0.8))
    if ribbed:
        for x in range(3, 13, 3):
            for y in range(5, 13):
                if px[y][x][3]:
                    put(px, x, y, shade(px[y][x][:3], 0.85))
    outline(px, shade(darkc, 0.55))
    save(px, out)


def coil(name, out):
    """A coil of copper wire in black insulation, with the bare copper showing at the ends."""
    px = blank()
    ins, ins_light, ins_dark = hexc('#2a2a2c'), hexc('#4a4a4e'), hexc('#161618')
    for y in range(3, 13):
        for x in range(2, 14):
            band = (x - 2) % 3
            c = ins_light if band == 0 else ins if band == 1 else ins_dark
            if y in (3, 12):
                c = shade(c, 0.85)
            put(px, x, y, c)
    for x, y in ((1, 5), (0, 5), (14, 10), (15, 10)):
        put(px, x, y, hexc('#d08850'))
    outline(px, hexc('#0a0a0b'))
    save(px, out)


def textures(res):
    item = os.path.join(res, 'assets', 'fabcore', 'textures', 'item')
    i = lambda n: os.path.join(item, f'{n}.png')  # noqa: E731
    droplet('latex', i('latex'))
    sheet('raw_rubber', [hexc('#c9a86a'), hexc('#c09d5e'), hexc('#d1b276')], hexc('#e2c88e'), hexc('#8e7040'),
          i('raw_rubber'))
    sheet('rubber_compound', [hexc('#3a3836'), hexc('#42403d'), hexc('#34322f')], hexc('#5e5b56'), hexc('#1e1d1b'),
          i('rubber_compound'))
    sheet('vulcanized_rubber', [hexc('#1e1e20'), hexc('#242426'), hexc('#1a1a1c')], hexc('#3e3e42'), hexc('#0c0c0d'),
          i('vulcanized_rubber'), ribbed=True)
    pile('carbon_black', [hexc('#1a1a1a'), hexc('#202020'), hexc('#141414')], [hexc('#2e2e2e')], i('carbon_black'))
    coil('insulated_copper_wire', i('insulated_copper_wire'))


def resources(res):
    a = os.path.join(res, 'assets', 'fabcore')
    d = os.path.join(res, 'data')
    for n in ITEMS:
        write(os.path.join(a, 'models', 'item', f'{n}.json'),
              {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'fabcore:item/{n}'}})
    # Only Raw Rubber is rubber in the common sense: the tag unlocks the Rubber crop of Mystical Agriculture, which so
    # replaces only the first step of the chain (DESIGN.md: Rubber).
    write(os.path.join(d, 'c', 'tags', 'item', 'rubbers.json'), {'values': ['fabcore:raw_rubber']})
    write(os.path.join(d, 'c', 'tags', 'item', 'dusts', 'carbon_black.json'), {'values': ['fabcore:carbon_black']})
    # Raw Rubber makes Create belts: twice as many as dried kelp
    write(os.path.join(d, 'fabcore', 'recipe', 'create_belt_from_raw_rubber.json'), {
        'neoforge:conditions': [{'type': 'neoforge:mod_loaded', 'modid': 'create'}],
        'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': ['RRR', 'RRR'],
        'key': {'R': {'item': 'fabcore:raw_rubber'}}, 'result': {'id': 'create:belt_connector', 'count': 2}})
    lang_path = os.path.join(a, 'lang', 'en_us.json')
    with open(lang_path, encoding='utf-8') as f:
        lang = json.load(f)
    lang.update({f'item.fabcore.{k}': v for k, v in ITEMS.items()})
    with open(lang_path, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(lang, f, indent=2, ensure_ascii=False)
        f.write('\n')


if __name__ == '__main__':
    textures(sys.argv[1])
    resources(sys.argv[1])
