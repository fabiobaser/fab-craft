"""Writes the ore veins of the pack and thins out the scattered ores.

Two outputs, both in overrides/kubejs/data/, which KubeJS loads as a datapack on top of the mods:

- fabcraft/gtmogs/ore_vein/: one file per vein (VEINS below) for GTMOGS, plus their names in
  overrides/kubejs/assets/fabcraft/lang/en_us.json;
- <mod>/worldgen/placed_feature/: copies of the ore features of Minecraft, Create and Mekanism Diesel Generators
  with a tenth of their clumps (SCATTERED), read from the jars of the playground instance.

Ores that a config can thin are not here: Mekanism's (config/Mekanism/world.toml), cobalt and ardite
(config/forgeweave/worldgen-server.toml) and our own bauxite (kubejs/data/fabcraft/worldgen).

Run it again after changing the tables or updating one of those mods:
    python modpack/ore_veins/generate.py
World generation is read when a world is loaded and only applies to new chunks. See modpack/README.md, "Ore veins".
"""

import json
import re
import shutil
import sys
import zipfile
from pathlib import Path

MODPACK = Path(__file__).resolve().parent.parent
ROOT = MODPACK.parent
DATA = MODPACK / 'overrides' / 'kubejs' / 'data'
VEIN_DIR = DATA / 'fabcraft' / 'gtmogs' / 'ore_vein'
LANG = MODPACK / 'overrides' / 'kubejs' / 'assets' / 'fabcraft' / 'lang' / 'en_us.json'

# Diameter in blocks, half the height, then the layers of the second ore (bottom) and of the ore in between.
SIZES = {
    'small': ((22, 28), 5, 4, 3),
    'medium': ((31, 39), 7, 5, 4),
    'large': ((45, 55), 9, 7, 5),
}

LAYERS = {
    'stone': ('minecraft:overworld', '#minecraft:is_overworld', 'minecraft:stone_ore_replaceables'),
    'deepslate': ('minecraft:overworld', '#minecraft:is_overworld', 'minecraft:deepslate_ore_replaceables'),
    'netherrack': ('minecraft:the_nether', '#minecraft:is_nether', 'minecraft:nether_carver_replaceables'),
    'endstone': ('minecraft:the_end', '#minecraft:is_end', 'c:end_stones'),
}

VANILLA = {'coal', 'copper', 'iron', 'gold', 'redstone', 'lapis', 'diamond', 'emerald'}
FORGEWEAVE = {'cobalt', 'ardite', 'brimspar'}

# name: layer, size, (lowest, highest center), weight, density, (main, second, between, rare), extra weight in biomes.
# A vein is picked by weight among those of its layer, once per layer on each point of the grid in config/gtmogs.yaml.
VEINS = {
    'copper': ('stone', 'medium', (25, 70), 40, 0.35, ('copper', 'iron', 'zinc', 'gold'), {}),
    'tin': ('stone', 'medium', (20, 60), 35, 0.35, ('tin', 'copper', 'zinc', 'tungsten'), {}),
    'coal': ('stone', 'large', (25, 80), 30, 0.3, ('coal', 'coal', 'iron', 'sulfur'), {}),
    'iron': ('stone', 'large', (15, 60), 40, 0.3, ('iron', 'iron', 'coal', 'nickel'), {}),
    'lead_and_zinc': ('stone', 'medium', (15, 50), 25, 0.35, ('lead', 'zinc', 'fluorite', 'silver'), {}),
    'gold': ('stone', 'small', (15, 60), 12, 0.3, ('gold', 'copper', 'silver', 'antimony'),
             {'#minecraft:is_badlands': 40, '#minecraft:is_mountain': 25}),
    'bauxite': ('stone', 'large', (35, 75), 20, 0.3, ('bauxite', 'bauxite', 'iron', 'iron'),
                {'#minecraft:is_jungle': 40, '#minecraft:is_savanna': 40}),
    'redstone': ('deepslate', 'medium', (-48, -15), 35, 0.35, ('redstone', 'lapis', 'cinnabar', 'gold'), {}),
    'osmium': ('deepslate', 'medium', (-40, -12), 40, 0.35, ('osmium', 'nickel', 'copper', 'platinum'), {}),
    'diamond': ('deepslate', 'small', (-54, -42), 15, 0.15, ('coal', 'diamond', 'coal', 'emerald'), {}),
    'uranium': ('deepslate', 'small', (-54, -36), 20, 0.3, ('uranium', 'lead', 'fluorite', 'fluorite'), {}),
    'quartz': ('netherrack', 'medium', (35, 105), 40, 0.35, ('quartz', 'sulfur', 'quartz', 'gold'), {}),
    'titanium': ('netherrack', 'large', (40, 100), 25, 0.3, ('titanium', 'iron', 'iron', 'tungsten'), {}),
    'cobalt_and_ardite': ('netherrack', 'small', (15, 60), 30, 0.3, ('cobalt', 'ardite', 'cobalt', 'brimspar'), {}),
    'platinum': ('endstone', 'small', (25, 55), 10, 0.25, ('platinum', 'nickel', 'copper', 'iridium'), {}),
}
NAMES = {'lead_and_zinc': 'Lead and Zinc', 'cobalt_and_ardite': 'Cobalt and Ardite'}

KEEP = 0.1
# Jar (None: Minecraft) and the ore features that get KEEP of their clumps. Ancient debris stays: it has no vein.
SCATTERED = [
    (None, 'minecraft', re.compile(r'ore_(coal|copper|iron|gold|redstone|lapis|diamond|emerald|quartz)(_\w+)?')),
    ('create-1.21.1-*.jar', 'create', re.compile(r'zinc_ore')),
    ('mekanismdieselgenerators-*.jar', 'mekanismdieselgenerators', re.compile(r'ore_platinum')),
]


def ore_block(ore, layer):
    if ore in FORGEWEAVE:
        return f'forgeweave:{ore}_ore'
    if ore == 'quartz' and layer == 'netherrack':
        return 'minecraft:nether_quartz_ore'
    if ore in VANILLA and layer == 'stone':
        return f'minecraft:{ore}_ore'
    if ore in VANILLA and layer == 'deepslate':
        return f'minecraft:deepslate_{ore}_ore'
    kind = {'stone': 'stone', 'deepslate': 'deepslate', 'netherrack': 'nether', 'endstone': 'end'}[layer]
    return f'ftbmaterials:{ore}_{kind}_ore'


def vein(layer, size, height, weight, density, ores, extra_weight):
    dimension, biomes, replaceable = LAYERS[layer]
    (low, high), y_radius, second_layers, between_layers = SIZES[size]

    def part(ore, layers):
        return {'targets': [{'target': {'predicate_type': 'minecraft:tag_match', 'tag': replaceable},
                             'state': {'Name': ore_block(ore, layer)}}], 'layers': layers}

    main, second, between, rare = ores
    result = {
        'cluster_size': {'type': 'minecraft:uniform', 'min_inclusive': low, 'max_inclusive': high},
        'density': density,
        'weight': weight,
        'layer': layer,
        'dimension_filter': [dimension],
        'height_range': {'height': {'type': 'minecraft:uniform', 'min_inclusive': {'absolute': height[0]},
                                    'max_inclusive': {'absolute': height[1]}}},
        'discard_chance_on_air_exposure': 0.0,
        'biomes': biomes,
        'generator': {
            'type': 'gtmogs:classic',
            'primary': part(main, 2 * y_radius + 1 - second_layers),
            'secondary': part(second, second_layers),
            'between': part(between, between_layers),
            'sporadic': part(rare, 1),
            'y_radius': y_radius,
        },
    }
    if extra_weight:
        result['weight_modifier'] = [{'biomes': b, 'added_weight': w} for b, w in extra_weight.items()]
    return result


def thinned(feature):
    """The same placement with KEEP of the attempts: a lower count, or a rarity filter where less than one is left."""
    placement = []
    for modifier in feature['placement']:
        kind = modifier['type'].removeprefix('minecraft:')
        if kind == 'count':
            count = modifier['count']
            if isinstance(count, dict):
                count = (count['min_inclusive'] + count['max_inclusive']) / 2
            left = count * KEEP
            modifier = ({'type': 'minecraft:count', 'count': round(left)} if left >= 1
                        else {'type': 'minecraft:rarity_filter', 'chance': round(1 / left)})
        elif kind == 'rarity_filter':
            modifier = {'type': 'minecraft:rarity_filter', 'chance': round(modifier['chance'] / KEEP)}
        placement.append(modifier)
    if placement == feature['placement']:
        sys.exit(f'No count in {feature}')
    return {**feature, 'placement': placement}


def mods_dir():
    props = (ROOT / 'local.properties').read_text(encoding='utf-8')
    return Path(re.search(r'^playground_mods_dir=(.+)$', props, re.M).group(1).strip())


def jar_path(pattern):
    if pattern is None:
        jars = [mods_dir().parents[2] / 'Install' / 'versions' / '1.21.1' / '1.21.1.jar']
    else:
        jars = sorted(mods_dir().glob(pattern))
    if len(jars) != 1 or not jars[0].exists():
        sys.exit(f'Expected one jar for {pattern or "Minecraft"}, found {jars}')
    return jars[0]


def write(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes((json.dumps(content, indent=2) + '\n').encode('utf-8'))


def main():
    shutil.rmtree(VEIN_DIR, ignore_errors=True)
    for name, values in VEINS.items():
        write(VEIN_DIR / f'{name}.json', vein(*values))

    lang = json.loads(LANG.read_text(encoding='utf-8')) if LANG.exists() else {}
    lang = {k: v for k, v in lang.items() if not k.startswith('ore_vein.fabcraft.')}
    for name in VEINS:
        lang[f'ore_vein.fabcraft.{name}'] = NAMES.get(name, name.capitalize()) + ' Vein'
    write(LANG, lang)

    thin = 0
    for pattern, namespace, names in SCATTERED:
        prefix = f'data/{namespace}/worldgen/placed_feature/'
        out = DATA / namespace / 'worldgen' / 'placed_feature'
        with zipfile.ZipFile(jar_path(pattern)) as jar:
            for entry in sorted(jar.namelist()):
                name = entry.removeprefix(prefix).removesuffix('.json')
                if entry.startswith(prefix) and names.fullmatch(name):
                    write(out / f'{name}.json', thinned(json.loads(jar.read(entry))))
                    thin += 1
    print(f'{len(VEINS)} veins, {thin} thinned ore features')


if __name__ == '__main__':
    main()
