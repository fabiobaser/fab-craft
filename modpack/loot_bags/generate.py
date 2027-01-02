"""Writes the loot bags of the pack: the six stage bags of Mob Lootbags with our own contents, and the themed bags and
gem bags, which are the same items with a theme, a name and a texture of their own.

The contents are in bags.py. The files go to overrides/kubejs/:

- data/mob_loot_bags/loot_table/bags/: what is in each bag;
- data/fabcraft/recipe/loot_bags/: four bags into one of the next tier;
- data/fabcraft/loot_modifiers/, data/neoforge/loot_modifiers/: bosses drop a Relic Collector Bag, common
  hostile creatures a Trash Bag;
- assets/: names, item models and textures (drawn on the bag of the mod, read from its jar in the playground instance);
- data/fabcraft/loot_bags/previews.json: what the tooltips show with Shift, read by server_scripts/loot_bags.js;
- startup_scripts/loot_bags.js: shows the themed bags in the creative tab, and with it in EMI.

    python modpack/loot_bags/generate.py                    write all files
    python modpack/loot_bags/generate.py --item magic_adept print a bag as JSON, for the shop and the quests

See modpack/README.md, "Loot bags".
"""

import json
import os
import re
import shutil
import struct
import sys
import zipfile
import zlib
from pathlib import Path

from bags import (BOSS_CHANCE, BOSS_ENERGY, BOSSES, GATE_ITEMS, GEM_EXTRAS, GEM_MODEL, GEM_TITLES, GEMS, PURITIES, PURITY_WEIGHTS,
                  STAGE, THEMED, TIERS, TRASH_CHANCE, TRASH_MOBS, UPGRADE)

KUBEJS = Path(__file__).resolve().parent.parent / 'overrides' / 'kubejs'
TABLES = KUBEJS / 'data' / 'mob_loot_bags' / 'loot_table' / 'bags'
RECIPES = KUBEJS / 'data' / 'fabcraft' / 'recipe' / 'loot_bags'
MODIFIERS = KUBEJS / 'data' / 'fabcraft' / 'loot_modifiers'
GLOBAL_MODIFIERS = KUBEJS / 'data' / 'neoforge' / 'loot_modifiers' / 'global_loot_modifiers.json'
LANG = KUBEJS / 'assets' / 'fabcraft' / 'lang' / 'en_us.json'
MOD_LANG = KUBEJS / 'assets' / 'mob_loot_bags' / 'lang' / 'en_us.json'
MOD_MODELS = KUBEJS / 'assets' / 'mob_loot_bags' / 'models' / 'item'
MODELS = KUBEJS / 'assets' / 'fabcraft' / 'models' / 'item' / 'loot_bag'
TEXTURES = KUBEJS / 'assets' / 'fabcraft' / 'textures' / 'item' / 'loot_bag'
PREVIEWS = KUBEJS / 'data' / 'fabcraft' / 'loot_bags' / 'previews.json'
SCRIPT = KUBEJS / 'startup_scripts' / 'loot_bags.js'
INSTANCE = Path(os.environ.get('FABCRAFT_INSTANCE',
                               Path.home() / 'Documents/curseforge/minecraft/Instances/FabCraft'))

THEME_NAMES = {'magic': 'Magic', 'relics': 'Relics', 'monster_hunter': 'Monster Hunter', 'farmer': 'Farmer',
               'rancher': 'Rancher', 'gourmet': 'Gourmet', 'network': 'Network', 'gems': 'Gems',
               'trash': 'Trash', 'prospector': 'Prospector', 'mechanic': 'Mechanic', 'builder': 'Builder',
               'explorer': 'Explorer'}
# The colours the mod gives its tiers; the band of a themed bag shows them.
TIER_COLOURS = {'common': '#b9a98c', 'uncommon': '#55c04a', 'rare': '#4a8cff', 'epic': '#b45cff', 'legendary': '#ffb627',
                'mythic': '#ff4f8b'}

for i, tier in enumerate(TIERS):
    purity = PURITIES[i]
    THEMED[f'gems_{purity}'] = dict(tier=tier, theme='gems', title=f'{GEM_TITLES[i]} Gem Bag', model=GEM_MODEL + i,
                                    body='#3a8f8a', emblem='gem', upgrade=f'gems_{PURITIES[i - 1]}' if i else None)


# ------------------------------------------------------------------------------------------------------------ items

def bag_item(name, count=1):
    """A bag as an item stack: a tier for a stage bag, else a name of THEMED."""
    if name in TIERS:
        return {'id': f'mob_loot_bags:{name}lootbag', 'count': count}
    bag = THEMED[name]
    return {'id': f"mob_loot_bags:{bag['tier']}lootbag", 'count': count, 'components': {
        'minecraft:custom_data': {'mob_loot_bags': {'theme': bag['theme']}},
        'minecraft:custom_model_data': bag['model'],
        'minecraft:item_name': json.dumps({'color': TIER_COLOURS[bag['tier']],
                                           'translate': f'item.fabcraft.loot_bag.{name}'}, separators=(',', ':')),
    }}


# ------------------------------------------------------------------------------------------------------ loot tables

def number(text):
    low, _, high = str(text).partition('-')
    return {'type': 'minecraft:uniform', 'min': int(low), 'max': int(high)} if high else int(low)


def item_entry(item, count, weight, *functions):
    entry = {'type': 'minecraft:item', 'name': item, 'weight': weight}
    functions = list(functions)
    if count != '1':
        functions.append({'function': 'minecraft:set_count', 'count': number(count)})
    if functions:
        entry['functions'] = functions
    return entry


def components(values):
    return {'function': 'minecraft:set_components', 'components': values}


def entries(text, share=1):
    out = []
    for line in text.split('\n'):
        if not line.strip():
            continue
        spec, count, weight = line.split()
        weight = max(1, round(int(weight) * share))
        kind, _, rest = spec.partition(':')
        if '@' in spec:
            part, materials = spec.split('@')
            out += [item_entry(f'forgeweave:{part}', count, weight, components({'forgeweave:material': f'forgeweave:{m}'}))
                    for m in materials.split(',')]
        elif kind == 'potion':
            out.append(item_entry('minecraft:potion', count, weight,
                                  {'function': 'minecraft:set_potion', 'id': f'minecraft:{rest}'}))
        elif kind == 'enchanted_book':
            out.append(item_entry('minecraft:book', count, weight, {
                'function': 'minecraft:enchant_with_levels', 'levels': number(rest),
                'options': '#minecraft:on_random_loot'}))
        elif kind == 'crop':
            crop = rest if ':' in rest else f'fabcrops:{rest}'
            out.append(item_entry('fabcrops:seed', count, weight, components({'fabcrops:crop': crop})))
        elif kind == 'comb':
            out.append(item_entry('productivebees:configurable_honeycomb', count, weight,
                                  components({'productivebees:bee_type': f'productivebees:{rest}'})))
        else:
            assert not re.search(GATE_ITEMS, spec), f'{spec} is asked for by a gate'
            out.append(item_entry(spec, count, weight))
    return out


def pool(rolls, chance, found):
    out = {'rolls': number(rolls)}
    if chance < 1:
        out['conditions'] = [{'condition': 'minecraft:random_chance', 'chance': chance}]
    out['entries'] = found
    return out


def stage_pools(tier):
    bag, rank = STAGE[tier], TIERS.index(tier)
    supplies = entries(bag['supplies'])
    if rank:
        # What a tier below gives still turns up, but seldom.
        known = {e['name'] for e in supplies}
        supplies += [e for e in entries(STAGE[TIERS[rank - 1]]['supplies'], 0.3) if e['name'] not in known]
    chance, highlights = bag['highlight']
    return [pool('2-3', 1, supplies), pool(1, 1, entries(bag['finds'])), pool(1, chance, entries(highlights))]


def gem_pools(rank):
    gems = []
    for step, weight in zip((0, -1, 1), PURITY_WEIGHTS):
        if 0 <= rank + step < len(PURITIES):
            purity = PURITIES[rank + step]
            gems += [item_entry('apotheosis:gem', '1', weight,
                                components({'apotheosis:gem': f'apotheosis:{gem}', 'apotheosis:purity': purity}))
                     for gem, lowest in GEMS.items() if PURITIES.index(lowest) <= rank + step]
    chance, extras = GEM_EXTRAS[TIERS[rank]]
    return [pool(1, 1, gems), pool(1, chance, entries(extras))]


# -------------------------------------------------------------------------------------------------------- previews

def preview(pools):
    """The chance that a bag holds an item at least once, and how many: [item, components, chance, least, most]."""
    found = {}
    for p in pools:
        rolls, total = p['rolls'], sum(e['weight'] for e in p['entries'])
        rolls = range(rolls['min'], rolls['max'] + 1) if isinstance(rolls, dict) else [rolls]
        chance = p.get('conditions', [{'chance': 1}])[0]['chance']
        for e in p['entries']:
            item, values, count = e['name'], {}, 1
            for f in e.get('functions', []):
                kind = f['function'].split(':')[1]
                if kind == 'set_components':
                    values = f['components']
                elif kind == 'set_potion':
                    values = {'minecraft:potion_contents': {'potion': f['id']}}
                elif kind == 'enchant_with_levels':
                    item = 'minecraft:enchanted_book'
                elif kind == 'set_count':
                    count = f['count']
            low, high = (count['min'], count['max']) if isinstance(count, dict) else (count, count)
            share = e['weight'] / total
            hit = chance * sum(1 - (1 - share) ** r for r in rolls) / len(rolls)
            most = high * max(rolls)
            old = found.get((item, json.dumps(values)))
            if old:
                hit, low, most = 1 - (1 - old[2]) * (1 - hit), min(low, old[3]), old[4] + most
            found[item, json.dumps(values)] = [item, values, hit, low, most]
    out = sorted(found.values(), key=lambda e: -e[2])
    # The client reads at most 64 items of a bag; more would break the message and throw the player out of the game.
    return [[item, values, round(hit, 4), low, most] for item, values, hit, low, most in out[:64]]


# -------------------------------------------------------------------------------------------------------- textures

def read_png(data):
    """An 8-bit RGBA image as rows of (r, g, b, a)."""
    at, packed = 8, b''
    while at < len(data):
        size = struct.unpack('>I', data[at:at + 4])[0]
        kind, chunk = data[at + 4:at + 8], data[at + 8:at + 8 + size]
        at += 12 + size
        if kind == b'IHDR':
            width, height, depth, colour, _, _, interlace = struct.unpack('>IIBBBBB', chunk)
            assert (depth, colour, interlace) == (8, 6, 0), 'not an 8-bit RGBA image'
        elif kind == b'IDAT':
            packed += chunk
    raw, stride, rows, above, at = zlib.decompress(packed), width * 4, [], bytearray(width * 4), 0
    for _ in range(height):
        method, row = raw[at], bytearray(raw[at + 1:at + 1 + stride])
        at += 1 + stride
        for x in range(stride):
            a, b = row[x - 4] if x > 3 else 0, above[x]
            c = above[x - 4] if x > 3 else 0
            p = a + b - c
            paeth = min((abs(p - a), 0, a), (abs(p - b), 1, b), (abs(p - c), 2, c))[2]
            row[x] = (row[x] + (0, a, b, (a + b) // 2, paeth)[method]) & 255
        rows.append([tuple(row[x:x + 4]) for x in range(0, stride, 4)])
        above = row
    return rows


def png(rows):
    def chunk(kind, data):
        return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data))
    raw = b''.join(b'\0' + b''.join(bytes(p) for p in row) for row in rows)
    return (b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', len(rows[0]), len(rows), 8, 6, 0, 0, 0))
            + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


# 5 x 5 pixels: # light, + the colour, . dark, space: the bag shows
EMBLEMS = {
    'star': ('#fff3b0', ['  #  ', ' +#+ ', '#####', ' +#+ ', '  #  ']),
    'eye': ('#fff0d0', [' ### ', '##.##', '#...#', '##.##', ' ### ']),
    'sword': ('#e8eef5', ['   ##', '  ###', '.### ', ' .#  ', '+ .  ']),
    'wheat': ('#ffe680', ['# # #', ' ### ', '# # #', ' ### ', '  #  ']),
    'bee': ('#fff6d8', [' # # ', '#####', '.#.#.', '.#.#.', ' ### ']),
    'bowl': ('#fff0dc', [' # # ', '  #  ', '#####', '#+++#', ' ### ']),
    'chip': ('#d8fbff', ['# # #', ' ... ', '#.#.#', ' ... ', '# # #']),
    'fish_bone': ('#e6e3d2', ['#  # ', '# #  ', '#####', '# # #', '#  # ']),
    'pickaxe': ('#e4e9ee', [' ### ', '#  +#', '  + #', ' +  #', '+    ']),
    'cog': ('#e6eef2', ['# # #', ' ### ', '## ##', ' ### ', '# # #']),
    'compass': ('#eaf4fb', [' ### ', '#  +#', '# + #', '#+  #', ' ### ']),
    'house': ('#ffe9d2', ['  #  ', ' ### ', '#####', '##.##', '##.##']),
    'gem': ('#c8fff4', [' ### ', '##+##', '#+++#', ' #+# ', '  #  ']),
}


def rgb(text):
    return tuple(int(text[i:i + 2], 16) for i in (1, 3, 5))


def shade(colour, light):
    """light 0 is black, 1 the colour, 2 white."""
    return tuple(round(c * light if light <= 1 else c + (255 - c) * (light - 1)) for c in colour)


def draw(template, bag):
    body, band = rgb(bag['body']), rgb(TIER_COLOURS[bag['tier']])
    out = []
    for y, row in enumerate(template):
        line = []
        for x, (r, g, b, a) in enumerate(row):
            if not a:
                line.append((0, 0, 0, 0))
                continue
            plaque = 4 <= x <= 9 and 8 <= y <= 13
            light = (0.3 * r + 0.59 * g + 0.11 * b) / 255
            if plaque:
                line.append((*shade(body, 0.8), 255))
            elif max(r, g, b) < 45:
                line.append((*shade(body, 0.18), a))
            else:
                line.append((*shade(body if g >= r else band, 0.35 + light * 1.45), a))
        out.append(line)
    light, emblem = EMBLEMS[bag['emblem']]
    colours = {'#': rgb(light), '+': shade(rgb(light), 0.72), '.': shade(body, 0.3)}
    for dy, row in enumerate(emblem):
        for dx, mark in enumerate(row):
            if mark != ' ':
                out[8 + dy][5 + dx] = (*colours[mark], 255)
    return out


# ----------------------------------------------------------------------------------------------------------- output

def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    text = json.dumps(value, indent=2, ensure_ascii=False)
    # One line for each loot entry, else a table has thousands of lines.
    def flat(match):
        return match[1] + json.dumps(json.loads(match[2]), ensure_ascii=False)
    text = re.sub(r'^( {8})(\{\n(?: {9,}.*\n)+? {8}\})', flat, text, flags=re.M)
    path.write_bytes((text + '\n').encode())


def fresh(folder):
    shutil.rmtree(folder, ignore_errors=True)
    folder.mkdir(parents=True)


def ingredient(name):
    bag = bag_item(name)
    # strict: a themed bag is the same item, but it does not count as a stage bag.
    return {'type': 'neoforge:components', 'items': bag['id'], 'components': bag.get('components', {}), 'strict': True}


def upgrade(target, source):
    tier = target if target in TIERS else THEMED[target]['tier']
    write(RECIPES / f'{target}.json', {
        'type': 'minecraft:crafting_shapeless', 'category': 'misc',
        'ingredients': [ingredient(source)] * 4 + [{'item': UPGRADE[tier]}], 'result': bag_item(target)})


def main():
    fresh(TABLES)
    fresh(RECIPES)
    fresh(MODELS)
    fresh(TEXTURES)
    previews = {}

    def table(bag, pools):
        previews[bag] = preview(pools)
        write(TABLES / f'{bag}.json', {'type': 'minecraft:chest', 'pools': pools})

    for rank, tier in enumerate(TIERS):
        table(tier, stage_pools(tier))
        table(f'{tier}/gems', gem_pools(rank))
        if rank:
            upgrade(tier, TIERS[rank - 1])

    jar = next((INSTANCE / 'mods').glob('mob_loot_bags-*.jar'))
    with zipfile.ZipFile(jar) as archive:
        template = read_png(archive.read('assets/mob_loot_bags/textures/item/uncommon_loot_bag.png'))
    models = {tier: [] for tier in TIERS}
    names = {}
    for name, bag in THEMED.items():
        if 'pools' in bag:
            table(f"{bag['tier']}/{bag['theme']}",
                  [pool(rolls, chance, entries(text)) for rolls, chance, text in bag['pools']])
        if bag.get('upgrade'):
            upgrade(name, bag['upgrade'])
        write(MODELS / f'{name}.json', {'parent': 'minecraft:item/generated',
                                        'textures': {'layer0': f'fabcraft:item/loot_bag/{name}'}})
        (TEXTURES / f'{name}.png').write_bytes(png(draw(template, bag)))
        models[bag['tier']].append((bag['model'], name))
        names[f'item.fabcraft.loot_bag.{name}'] = bag['title']
    for tier, themed in models.items():
        write(MOD_MODELS / f'{tier}lootbag.json', {
            'parent': 'minecraft:item/generated', 'textures': {'layer0': f'mob_loot_bags:item/{tier}_loot_bag'},
            'overrides': [{'predicate': {'custom_model_data': model}, 'model': f'fabcraft:item/loot_bag/{name}'}
                          for model, name in sorted(themed)]})

    lang = {k: v for k, v in json.loads(LANG.read_text(encoding='utf-8')).items()
            if not k.startswith('item.fabcraft.loot_bag.')}
    write(LANG, lang | names)
    write(MOD_LANG, {f'theme.mob_loot_bags.{k}': v for k, v in THEME_NAMES.items()})

    # The creatures roll these tables besides their own.
    def drop(name, chance, entry, victims, *conditions):
        write(KUBEJS / 'data' / 'fabcraft' / 'loot_table' / 'loot_bags' / f'{name}.json', {
            'type': 'minecraft:entity', 'pools': [pool(1, chance, [entry])]})
        write(MODIFIERS / f'{name}_loot_bags.json', {
            'type': 'neoforge:add_table', 'table': f'fabcraft:loot_bags/{name}',
            'conditions': [*conditions, {'condition': 'minecraft:any_of', 'terms': [
                {'condition': 'neoforge:loot_table_id', 'loot_table_id': victim} for victim in victims]}]})

    def one(bag):
        item = bag_item(bag)
        return item_entry(item['id'], '1', 1, components(item['components']))

    drop('boss', BOSS_CHANCE, one('relic_collector'), BOSSES)
    drop('boss_energy', 1, item_entry('fargostalismans:abominable_energy', BOSS_ENERGY, 1), BOSSES)
    drop('trash', TRASH_CHANCE, one('trash'), TRASH_MOBS, {'condition': 'minecraft:killed_by_player'})
    write(GLOBAL_MODIFIERS, {'replace': False, 'entries': ['fabcraft:boss_loot_bags', 'fabcraft:boss_energy_loot_bags', 'fabcraft:trash_loot_bags']})

    rows = ',\n'.join('  ' + json.dumps(bag) + ': [\n    ' + ',\n    '.join(json.dumps(e) for e in found) + '\n  ]'
                      for bag, found in previews.items())
    PREVIEWS.parent.mkdir(parents=True, exist_ok=True)
    PREVIEWS.write_bytes(('{\n' + rows + '\n}\n').encode())

    def script_item(name):
        # KubeJS takes a text as an object; as a string it would show the JSON.
        item = bag_item(name)
        item['components']['minecraft:item_name'] = json.loads(item['components']['minecraft:item_name'])
        return json.dumps(item)

    lines = ',\n  '.join(script_item(name) for name in THEMED)
    SCRIPT.write_bytes(f'''// Written by modpack/loot_bags/generate.py: the themed loot bags in the creative tab of Mob Lootbags, where JEI finds them.

const LOOT_BAGS = [
  {lines}
]

StartupEvents.modifyCreativeTab('mob_loot_bags:loot_bags_creative_tab', event => {{
  event.add(LOOT_BAGS.map(bag => Item.of(bag.id, bag.count, bag.components)))
}})
'''.encode())
    print(f'{len(TIERS)} stage bags, {len(THEMED)} themed bags')


if __name__ == '__main__':
    if len(sys.argv) == 3 and sys.argv[1] == '--item':
        print(json.dumps(bag_item(sys.argv[2])))
    else:
        main()
