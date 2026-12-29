"""Writes the ore veins of the pack and thins out the scattered ores.

Two outputs, both in overrides/kubejs/data/, which KubeJS loads as a datapack on top of the mods:

- fabcraft/fabores/vein/: one file per vein (VEINS below) for Fab Ores, plus their names in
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
VEIN_DIR = DATA / 'fabcraft' / 'fabores' / 'vein'
LANG = MODPACK / 'overrides' / 'kubejs' / 'assets' / 'fabcraft' / 'lang' / 'en_us.json'

# Diameter and height in blocks.
SIZES = {
    'small': ((22, 28), 11),
    'medium': ((31, 39), 15),
    'large': ((45, 55), 19),
}

# The layers of Fab Ores (mods/fab-ores/src/main/resources/data/fabores/fabores/layer).
LAYERS = {'stone': 'stone', 'deepslate': 'deepslate', 'netherrack': 'netherrack', 'endstone': 'end_stone'}

VANILLA = {'coal', 'copper', 'iron', 'gold', 'redstone', 'lapis', 'diamond', 'emerald'}
FORGEWEAVE = {'cobalt', 'ardite', 'brimspar'}

# name: layer, size, (lowest, highest center), weight, density, (main, second, between, rare), extra weight in biomes.
# Each cell of a layer's grid gets one of its veins, picked by weight.
VEINS = {
    'copper': ('stone', 'medium', (25, 70), 40, 0.45, ('copper', 'iron', 'zinc', 'gold'), {}),
    'tin': ('stone', 'medium', (20, 60), 35, 0.45, ('tin', 'copper', 'zinc', 'tungsten'), {}),
    'coal': ('stone', 'large', (25, 80), 30, 0.5, ('coal', 'coal', 'iron', 'sulfur'), {}),
    'iron': ('stone', 'large', (15, 60), 40, 0.5, ('iron', 'iron', 'coal', 'nickel'), {}),
    'lead_and_zinc': ('stone', 'medium', (15, 50), 25, 0.5, ('lead', 'zinc', 'fluorite', 'silver'), {}),
    'gold': ('stone', 'small', (15, 60), 12, 0.4, ('gold', 'copper', 'silver', 'antimony'),
             {'#minecraft:is_badlands': 40, '#minecraft:is_mountain': 25}),
    'bauxite': ('stone', 'large', (35, 75), 20, 0.48, ('bauxite', 'bauxite', 'iron', 'iron'),
                {'#minecraft:is_jungle': 40, '#minecraft:is_savanna': 40}),
    # Weight 0: only in these biomes, so the veins of all other places stay as they were in worlds from before it.
    'niter': ('stone', 'medium', (35, 70), 0, 0.45, ('niter', 'niter', 'sulfur', 'sulfur'),
              {'minecraft:desert': 40, '#minecraft:is_badlands': 40}),
    'redstone': ('deepslate', 'medium', (-48, -15), 35, 0.5, ('redstone', 'lapis', 'cinnabar', 'gold'), {}),
    'osmium': ('deepslate', 'medium', (-40, -12), 40, 0.55, ('osmium', 'nickel', 'copper', 'platinum'), {}),
    'diamond': ('deepslate', 'small', (-54, -42), 15, 0.27, ('coal', 'diamond', 'coal', 'emerald'), {}),
    'uranium': ('deepslate', 'small', (-54, -36), 20, 0.45, ('uranium', 'lead', 'fluorite', 'fluorite'), {}),
    'quartz': ('netherrack', 'medium', (35, 105), 40, 0.6, ('quartz', 'sulfur', 'quartz', 'gold'), {}),
    'titanium': ('netherrack', 'large', (40, 100), 25, 0.6, ('titanium', 'iron', 'iron', 'tungsten'), {}),
    'cobalt_and_ardite': ('netherrack', 'small', (15, 60), 30, 0.55, ('cobalt', 'ardite', 'cobalt', 'brimspar'), {}),
    'platinum': ('endstone', 'small', (25, 55), 10, 0.35, ('platinum', 'nickel', 'copper', 'iridium'), {}),
}
NAMES = {'lead_and_zinc': 'Lead and Zinc', 'cobalt_and_ardite': 'Cobalt and Ardite'}

# The veins on the world map and in the charts of EMI.
COLORS = {
    'copper': '#E07A4F', 'tin': '#A9C4D6', 'coal': '#3A3A3A', 'iron': '#D8AF93', 'lead_and_zinc': '#6F7FB0', 'gold': '#FCDB4B',
    'bauxite': '#C0603A', 'niter': '#E8E4C9', 'redstone': '#E02020', 'osmium': '#8FB4DC', 'diamond': '#4AEDD9', 'uranium': '#6BD13B',
    'quartz': '#F0E6DC', 'titanium': '#B48CD8', 'cobalt_and_ardite': '#2F6FE0', 'platinum': '#BFEFF2',
}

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
    diameter, thickness = SIZES[size]
    result = {'layer': f'fabores:{LAYERS[layer]}', 'weight': weight}
    if extra_weight:
        result['biome_weights'] = [{'biomes': b, 'add': w} for b, w in extra_weight.items()]
    return {
        **result,
        'middle_y': {'min': height[0], 'max': height[1]},
        'diameter': {'min': diameter[0], 'max': diameter[1]},
        'thickness': thickness,
        'density': density,
        'ores': {part: ore_block(ore, layer) for part, ore in zip(('main', 'second', 'between', 'rare'), ores)},
    }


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
        write(VEIN_DIR / f'{name}.json', {**vein(*values), 'color': COLORS[name]})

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
