"""Resources of the stage 4 to 7 materials of Fab Core: placeholder textures (16 x 16, drawn in code so they can be
redrawn by hand later), item and block models, blockstates, loot tables, the pickaxe tag, crafting recipes and the
English names. The Java registrations are in ModContent, ModFluids and compat/mekanism/ModChemicals.

    python -I stage4_7_materials.py <fab-core>/src/main/resources
"""
import json
import os
import random
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
from bbmodel import hexc, shade  # noqa: E402
from stage2_3_textures import blank, lumps, outline, pile, put, save  # noqa: E402

ITEMS = {  # id: English name
    'iron_ore_fines': 'Iron Ore Fines', 'iron_sinter': 'Iron Sinter', 'pig_iron': 'Pig Iron',
    'steel_beam': 'Steel Beam', 'red_mud': 'Red Mud', 'alumina_hydrate': 'Alumina Hydrate', 'alumina': 'Alumina',
    'magnesium_chloride': 'Magnesium Chloride', 'magnesium_ingot': 'Magnesium Ingot',
    'aluminium_profile': 'Aluminium Profile', 'ilmenite_sand': 'Ilmenite Sand', 'titanium_slag': 'Titanium Slag',
    'titanium_sponge': 'Titanium Sponge', 'metallurgical_silicon': 'Metallurgical Silicon',
    'polysilicon': 'Polysilicon', 'silicon_boule': 'Silicon Boule', 'precursor_fibre': 'Precursor Fibre',
    'carbon_fibre': 'Carbon Fibre', 'carbon_composite': 'Carbon Composite',
}
BLOCKS = {
    'refractory_bricks': 'Refractory Bricks', 'riveted_iron_casing': 'Riveted Iron Casing',
    'steel_casing': 'Steel Casing', 'aluminium_casing': 'Aluminium Casing', 'titanium_casing': 'Titanium Casing',
}
FLUIDS = {'bauxite_slurry': 'Bauxite Slurry', 'titanium_tetrachloride': 'Titanium Tetrachloride',
          'epoxy_resin': 'Epoxy Resin'}
CHEMICALS = {'argon': 'Argon'}


# ---------------------------------------------------------------- textures

def ingot(name, cols, light, darkc, out):
    rnd = random.Random(name)
    px = blank()
    for y in range(5, 12):
        inset = max(0, 7 - y) if y < 7 else 0
        for x in range(2 + inset + (y - 5) // 3, 14 - inset):
            c = rnd.choice(cols)
            if y <= 6:
                c = light
            elif y >= 10:
                c = darkc
            put(px, x, y, c)
    outline(px, shade(darkc, 0.6))
    save(px, out)


def bar(name, cols, light, darkc, out, profile=False):
    """A diagonal beam (I-profile) or an aluminium profile with a slot."""
    rnd = random.Random(name)
    px = blank()
    for i in range(2, 14):
        for w in range(-2, 3):
            x, y = i + w, 15 - i + w
            c = rnd.choice(cols)
            if w == -2:
                c = light
            elif w == 2:
                c = darkc
            if profile and w == 0 and i % 2 == 0:
                c = shade(darkc, 0.7)
            if not profile and abs(w) == 1:
                c = shade(c, 0.85)
            put(px, x, y, c)
    outline(px, shade(darkc, 0.55))
    save(px, out)


def boule(name, out):
    px = blank()
    body = [hexc('#5a6470'), hexc('#626c78'), hexc('#525c68')]
    rnd = random.Random(name)
    for y in range(1, 15):
        half = 4 if 3 <= y <= 12 else 3 if y in (2, 13) else 2
        for x in range(8 - half, 8 + half):
            c = rnd.choice(body)
            if x == 8 - half:
                c = hexc('#9aa6b4')
            elif x == 7 + half:
                c = hexc('#3a424c')
            put(px, x, y, c)
    outline(px, hexc('#22282e'))
    save(px, out)


def spool(name, thread, out):
    rnd = random.Random(name)
    px = blank()
    for y in range(3, 13):
        for x in range(2, 14):
            if x in (2, 3, 12, 13):
                c = hexc('#8a7a5a') if y in (3, 12) or x in (2, 13) else hexc('#a8966e')
            else:
                c = thread[(x + y) % len(thread)] if rnd.random() > 0.08 else shade(thread[0], 1.2)
            put(px, x, y, c)
    outline(px, shade(thread[0], 0.5))
    save(px, out)


def weave(name, out):
    px = blank()
    a, b = hexc('#2a2c30'), hexc('#3c3f45')
    for y in range(2, 14):
        for x in range(2, 14):
            c = a if ((x // 2) + (y // 2)) % 2 else b
            if y == 2 or x == 2:
                c = shade(c, 1.4)
            put(px, x, y, c)
    outline(px, hexc('#111214'))
    save(px, out)


def crystal(name, cols, out):
    rnd = random.Random(name)
    px = blank()
    for cx, cy, h in ((5, 12, 8), (9, 13, 10), (12, 12, 6)):
        for y in range(cy - h, cy):
            for x in range(cx - 1, cx + 2):
                c = rnd.choice(cols)
                if x == cx - 1:
                    c = shade(c, 1.3)
                elif x == cx + 1:
                    c = shade(c, 0.7)
                put(px, x, y, c)
    outline(px, shade(cols[0], 0.4))
    save(px, out)


def bricks(name, cols, mortar, out):
    rnd = random.Random(name)
    px = blank()
    for y in range(16):
        for x in range(16):
            row = y // 4
            if y % 4 == 3 or (x + (4 if row % 2 else 0)) % 8 == 7:
                c = mortar
            else:
                c = rnd.choice(cols)
                if y % 4 == 0:
                    c = shade(c, 1.08)
            put(px, x, y, c)
    save(px, out)


CASINGS = {  # casing block: base, light, dark colour and surface; grey, told apart by their surface, not by colour
    'riveted_iron_casing': (hexc('#4e5054'), hexc('#7a7c80'), hexc('#2a2c30'), 'rivets'),
    'steel_casing': (hexc('#8a8e94'), hexc('#b2b6bc'), hexc('#4e5258'), 'brushed'),
    'aluminium_casing': (hexc('#c4c8ce'), hexc('#e8ecf0'), hexc('#7e8288'), 'plate'),
    'titanium_casing': (hexc('#5a6672'), hexc('#8a98a6'), hexc('#2e3640'), 'hexbolts'),
}


def casing(name, base, light, darkc, surface, out=None, details='all', frame=True):
    """A casing block: a bevelled frame around a surface. rivets: plain riveted iron plate; brushed: brushed steel
    with a recessed panel; plate: a plain mottled aluminium plate with a screw near each corner; hexbolts: plain titanium with a seam and hex bolts.
    details: 'all' for the casing block; 'corners' for a hatch, which keeps only what fits in the corners outside its
    port and arrows (rivets, bolts, screws); 'none' under a large inset (the AE2 hatches), which keeps only the corner bolts of a panel.
    frame: False for the inside of a formed (connected) casing: no bevelled frame."""
    rnd = random.Random(name)
    px = blank()
    for y in range(16):
        row = shade(base, rnd.choice((0.96, 1.0, 1.0, 1.04))) if surface == 'brushed' else base
        for x in range(16):
            if surface == 'plate':  # mottled
                c = shade(row, rnd.choice((0.95, 0.97, 1.0, 1.0, 1.0, 1.02)))
            else:
                c = row if rnd.random() > 0.1 else shade(row, 0.95)
            if not frame:
                pass
            elif x in (0, 15) or y in (0, 15):
                c = darkc
            elif x == 1 or y == 1:
                c = light
            elif x == 14 or y == 14:
                c = shade(base, 0.85)
            put(px, x, y, c)
    if surface == 'rivets' and details != 'none':
        spots = ((3, 3), (12, 3), (3, 12), (12, 12))
        if details == 'all':
            spots += ((7, 3), (7, 12), (3, 7), (12, 7))
        for x, y in spots:
            put(px, x, y, light)
            put(px, x + 1, y + 1, darkc)
    elif surface == 'brushed':  # a recessed panel with bolts in the corners
        for y in range(4, 12) if details == 'all' else ():
            for x in range(4, 12):
                c = shade(px[y][x][:3], 0.92)
                if y == 4 or x == 4:
                    c = darkc
                elif y == 11 or x == 11:
                    c = light
                put(px, x, y, c)
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
            put(px, x, y, darkc)
    elif surface == 'plate' and details != 'none':  # a screw near each corner, lit from the top left
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            put(px, x, y, shade(darkc, 1.1))
            put(px, x + 1, y + 1, light)
    elif surface == 'hexbolts' and details == 'all':  # a seam across the middle and a hex bolt in each corner
        for x in range(2, 14) if frame else range(16):  # without a frame it runs on into the next block
            put(px, x, 7, darkc)
            put(px, x, 8, shade(base, 1.12))
        for x, y in ((3, 3), (11, 3), (3, 11), (11, 11)):
            for dx, dy in ((1, 0), (0, 1), (1, 1), (2, 1), (1, 2)):
                put(px, x + dx, y + dy, light)
            put(px, x + 1, y + 1, shade(base, 0.9))
            for dx, dy in ((2, 2), (3, 1), (1, 3)):
                put(px, x + dx, y + dy, darkc)
    if out:
        save(px, out)
    return px


CTM_VARIANTS = ('0', 'h', 'v', 'i', 'c')


def casing_variant(name, base, light, darkc, surface, variant, out=None):
    """A texture of the connected casing of a formed machine (ConnectedCasingModel in Fab Core). The model draws each
    quarter of a face from one of these, chosen by the face's neighbours: 0 the frame on all sides (the block itself,
    an outer corner), h the frame at the top and bottom only (connected to the left and right), v at the left
    and right only, i no frame but the corner pixels of the frames that meet there (an inner corner), c no frame. All
    share the same surface and details (rivets, panel, bolts), so that the quarters fit together and each block keeps
    its motif while the frames between the blocks go."""
    if variant == '0':
        return casing(name, base, light, darkc, surface, out=out)
    px = casing(name, base, light, darkc, surface, frame=False)
    edge = shade(base, 0.85)
    for k in range(16):
        if variant == 'h':
            for y, c in ((0, darkc), (1, light), (14, edge), (15, darkc)):
                put(px, k, y, c)
        elif variant == 'v':
            for x, c in ((0, darkc), (1, light), (14, edge), (15, darkc)):
                put(px, x, k, c)
    if variant == 'i':
        for x, y, c in ((0, 0, darkc), (1, 1, light), (15, 0, darkc), (14, 1, edge), (0, 15, darkc), (1, 14, edge),
                        (15, 15, darkc), (14, 14, edge), (1, 0, darkc), (0, 1, darkc), (14, 0, darkc), (15, 1, darkc),
                        (0, 14, darkc), (1, 15, darkc), (15, 14, darkc), (14, 15, darkc)):
            put(px, x, y, c)
    if out:
        save(px, out)
    return px


def casings(block):
    """Only the casing textures, into the block texture folder: the block and its connected variants."""
    for n, args in CASINGS.items():
        casing(n, *args, out=os.path.join(block, f'{n}.png'))
        for v in CTM_VARIANTS[1:]:  # 0 is the block's own texture
            casing_variant(n, *args, v, out=os.path.join(block, f'{n}_ctm_{v}.png'))


def textures(res):
    item = os.path.join(res, 'assets', 'fabcore', 'textures', 'item')
    block = os.path.join(res, 'assets', 'fabcore', 'textures', 'block')
    i = lambda n: os.path.join(item, f'{n}.png')  # noqa: E731
    pile('iron_ore_fines', [hexc('#7a5a4c'), hexc('#6e5246'), hexc('#86655a')], [hexc('#a8603c')], i('iron_ore_fines'))
    lumps('iron_sinter', [hexc('#4a3a36'), hexc('#54423c'), hexc('#3e302c')], hexc('#7a5a4c'), hexc('#241a18'),
          i('iron_sinter'), specks=[hexc('#8a4a2a'), hexc('#1a1414')])
    ingot('pig_iron', [hexc('#5e5a58'), hexc('#666260'), hexc('#56524f')], hexc('#8a8582'), hexc('#3a3634'),
          i('pig_iron'))
    bar('steel_beam', [hexc('#7a7e84'), hexc('#82868c'), hexc('#72767c')], hexc('#a8acb2'), hexc('#4a4e54'),
        i('steel_beam'))
    pile('red_mud', [hexc('#8a2e1e'), hexc('#7e2818'), hexc('#963424')], [hexc('#5a1c12')], i('red_mud'))
    pile('alumina_hydrate', [hexc('#e6e2da'), hexc('#dcd8cf'), hexc('#efebe3')], [hexc('#c8c2b6')],
         i('alumina_hydrate'))
    pile('alumina', [hexc('#f6f6f6'), hexc('#ececee'), hexc('#ffffff')], [hexc('#d8dce4')], i('alumina'))
    crystal('magnesium_chloride', [hexc('#e8eef0'), hexc('#d8e2e6'), hexc('#f2f6f8')], i('magnesium_chloride'))
    ingot('magnesium_ingot', [hexc('#c8ccd0'), hexc('#d0d4d8'), hexc('#c0c4c8')], hexc('#eef0f2'), hexc('#8a8e92'),
          i('magnesium_ingot'))
    bar('aluminium_profile', [hexc('#c8ccd2'), hexc('#d2d6dc'), hexc('#bec2c8')], hexc('#eef0f4'), hexc('#868a90'),
        i('aluminium_profile'), profile=True)
    pile('ilmenite_sand', [hexc('#2c2a2a'), hexc('#363434'), hexc('#242222')], [hexc('#8a8478'), hexc('#5a3a2a')],
         i('ilmenite_sand'))
    lumps('titanium_slag', [hexc('#3a3e44'), hexc('#43474e'), hexc('#32363c')], hexc('#6a707a'), hexc('#1c1e22'),
          i('titanium_slag'), n=2, specks=[hexc('#8a6a4a')])
    lumps('titanium_sponge', [hexc('#8a8e94'), hexc('#7e8288'), hexc('#969aa0')], hexc('#b8bcc2'), hexc('#4a4e54'),
          i('titanium_sponge'), specks=[hexc('#5a5e64'), hexc('#3a3e44')])
    lumps('metallurgical_silicon', [hexc('#5e6670'), hexc('#68707a'), hexc('#545c66')], hexc('#9aa4b0'),
          hexc('#30363e'), i('metallurgical_silicon'), specks=[hexc('#b8c4d0')])
    crystal('polysilicon', [hexc('#7a8494'), hexc('#8a94a4'), hexc('#6a7484')], i('polysilicon'))
    boule('silicon_boule', i('silicon_boule'))
    spool('precursor_fibre', [hexc('#f0ead8'), hexc('#e4dcc6'), hexc('#f8f4e8')], i('precursor_fibre'))
    spool('carbon_fibre', [hexc('#2a2c30'), hexc('#34363b'), hexc('#202226')], i('carbon_fibre'))
    weave('carbon_composite', i('carbon_composite'))
    bricks('refractory_bricks', [hexc('#d8d0b8'), hexc('#cfc6ac'), hexc('#e0d8c2')], hexc('#9a9280'),
           os.path.join(block, 'refractory_bricks.png'))
    casings(block)


# ---------------------------------------------------------------- JSON

def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write('\n')


def shaped(pattern, key, result, count):
    return {'type': 'minecraft:crafting_shaped', 'category': 'building', 'pattern': pattern,
            'key': {k: ({'tag': v[1:]} if v.startswith('#') else {'item': v}) for k, v in key.items()},
            'result': {'id': result, 'count': count}}


def resources(res):
    a = os.path.join(res, 'assets', 'fabcore')
    d = os.path.join(res, 'data')
    for n in ITEMS:
        write(os.path.join(a, 'models', 'item', f'{n}.json'),
              {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'fabcore:item/{n}'}})
    for n in BLOCKS:
        if n in CASINGS:  # connected textures while formed (ConnectedCasingModel in Fab Core)
            write(os.path.join(a, 'blockstates', f'{n}.json'), {'variants': {
                'formed=false': {'model': f'fabcore:block/{n}'},
                'formed=true': {'model': f'fabcore:block/{n}_formed'}}})
            write(os.path.join(a, 'models', 'block', f'{n}_formed.json'), {
                'loader': 'fabcore:connected_casing',
                'textures': {'particle': f'fabcore:block/{n}',
                             '0': f'fabcore:block/{n}', **{v: f'fabcore:block/{n}_ctm_{v}' for v in CTM_VARIANTS[1:]}}})
        else:
            write(os.path.join(a, 'blockstates', f'{n}.json'), {'variants': {'': {'model': f'fabcore:block/{n}'}}})
        write(os.path.join(a, 'models', 'block', f'{n}.json'),
              {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'fabcore:block/{n}'}})
        write(os.path.join(a, 'models', 'item', f'{n}.json'), {'parent': f'fabcore:block/{n}'})
        write(os.path.join(d, 'fabcore', 'loot_table', 'blocks', f'{n}.json'), {
            'type': 'minecraft:block', 'pools': [{
                'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'fabcore:{n}'}],
                'conditions': [{'condition': 'minecraft:survives_explosion'}]}],
            'random_sequence': f'fabcore:blocks/{n}'})
    for n in FLUIDS:
        write(os.path.join(a, 'blockstates', f'{n}.json'), {'variants': {'': {'model': f'fabcore:block/{n}'}}})
        write(os.path.join(a, 'models', 'block', f'{n}.json'),
              {'textures': {'particle': 'minecraft:block/water_still'}})
        write(os.path.join(a, 'models', 'item', f'{n}_bucket.json'),
              {'loader': 'neoforge:fluid_container', 'parent': 'neoforge:item/bucket', 'fluid': f'fabcore:{n}'})
    # pickaxe tag
    tag_path = os.path.join(d, 'minecraft', 'tags', 'block', 'mineable', 'pickaxe.json')
    with open(tag_path, encoding='utf-8') as f:
        tag = json.load(f)
    for n in BLOCKS:
        if f'fabcore:{n}' not in tag['values']:
            tag['values'].append(f'fabcore:{n}')
    write(tag_path, tag)
    # crafting: casings from plates and rods of their metal, refractory bricks from fire bricks and quicklime
    rec = os.path.join(d, 'fabcore', 'recipe')
    for n, metal in (('riveted_iron_casing', 'iron'), ('steel_casing', 'steel'), ('aluminium_casing', 'aluminum'),
                     ('titanium_casing', 'titanium')):
        write(os.path.join(rec, f'{n}.json'),
              shaped(['PRP', 'R R', 'PRP'], {'P': f'#c:plates/{metal}', 'R': f'#c:rods/{metal}'}, f'fabcore:{n}',
                     4 if metal == 'iron' else 1))
    write(os.path.join(rec, 'refractory_bricks.json'),
          shaped(['BQB', 'QBQ', 'BQB'], {'B': 'fabcore:fire_brick', 'Q': 'fabcore:quicklime'},
                 'fabcore:refractory_bricks', 4))
    # names
    lang_path = os.path.join(a, 'lang', 'en_us.json')
    with open(lang_path, encoding='utf-8') as f:
        lang = json.load(f)
    lang.update({f'item.fabcore.{k}': v for k, v in ITEMS.items()})
    lang.update({f'block.fabcore.{k}': v for k, v in BLOCKS.items()})
    for k, v in FLUIDS.items():
        lang[f'fluid_type.fabcore.{k}'] = v
        lang[f'block.fabcore.{k}'] = v
        lang[f'item.fabcore.{k}_bucket'] = f'{v} Bucket'
    lang.update({f'chemical.fabcore.{k}': v for k, v in CHEMICALS.items()})
    write(lang_path, lang)


if __name__ == '__main__':
    textures(sys.argv[1])
    resources(sys.argv[1])
