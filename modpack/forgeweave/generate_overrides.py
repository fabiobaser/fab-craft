"""Writes the datapack overrides that keep Forgeweave's smeltery out of metal processing.

Forgeweave keeps its smeltery recipes in its own data folders (data/forgeweave/forgeweave/<kind>/), which KubeJS
recipe events cannot reach. This script reads the Forgeweave jar of the playground instance and writes files of the
same names to overrides/kubejs/data/, which KubeJS loads as a datapack on top of the mods:

- melting recipes whose input is an ore, raw ore, raw block, dust or other pre-ingot form of a pack metal (anything
  but Forgeweave's own metals) are switched off: the smeltery only melts ingots, nuggets, blocks and finished items;
- the alloys of pack metals (ALLOYS_OFF) are switched off: they are made in Fab Core machines;
- casting recipes whose result is an item that FTB Materials replaces cast the FTB Materials item instead.

Run it again after updating Forgeweave or rebuilding the unifier DB:
    python modpack/forgeweave/generate_overrides.py
See modpack/README.md, "Forgeweave".
"""

import json
import re
import shutil
import sys
import zipfile
from pathlib import Path

MODPACK = Path(__file__).resolve().parent.parent
ROOT = MODPACK.parent
OUT = MODPACK / 'overrides' / 'kubejs' / 'data' / 'forgeweave' / 'forgeweave'
UNIFIER_DB = MODPACK / 'overrides' / 'config' / 'ftbmaterials' / 'unifier-db.json'

# Forgeweave's own metals that are also pack metals: processed in machines like the others.
PACK_METALS_OF_FORGEWEAVE = {'steel'}
ALLOYS_OFF = {'brass', 'bronze', 'constantan', 'electrum', 'invar', 'steel'}
PRE_INGOT_TAGS = ('c:ores/', 'c:raw_materials/', 'c:storage_blocks/raw_', 'c:dusts/', 'c:tiny_dusts/',
                  'c:small_dusts/', 'c:clumps/', 'c:crystals/', 'c:dirty_dusts/', 'c:shards/')
PRE_INGOT_ITEM = re.compile(r'^[a-z0-9_]+:(raw_[a-z0-9_]+|[a-z0-9_]+_ore|crushed_raw_[a-z0-9_]+|[a-z0-9_]+_dust)$')
OFF = {'neoforge:conditions': [{'type': 'neoforge:false'}]}


def forgeweave_jar():
    props = (ROOT / 'local.properties').read_text(encoding='utf-8')
    mods = Path(re.search(r'^playground_mods_dir=(.+)$', props, re.M).group(1).strip())
    jars = sorted(mods.glob('forgeweave-*.jar'))
    if len(jars) != 1:
        sys.exit(f'Expected one forgeweave jar in {mods}, found {jars}')
    return jars[0]


def entries(jar, kind):
    prefix = f'data/forgeweave/forgeweave/{kind}/'
    for name in jar.namelist():
        if name.startswith(prefix) and name.endswith('.json'):
            yield name[len(prefix):], json.loads(jar.read(name))


def own_metals(jar):
    metals = set()
    for name in jar.namelist():
        m = re.fullmatch(r'data/c/tags/item/(?:ingots|gems)/([a-z0-9_]+)\.json', name)
        if m and any(str(v).startswith('forgeweave:') for v in json.loads(jar.read(name)).get('values', [])):
            metals.add(m.group(1))
    return metals - PACK_METALS_OF_FORGEWEAVE


def inputs(recipe):
    value = recipe.get('input')
    for i in value if isinstance(value, list) else [value]:
        if isinstance(i, dict):
            yield i.get('tag') or i.get('item') or ''


def is_pre_ingot(ingredient):
    return ingredient.startswith(PRE_INGOT_TAGS) or bool(PRE_INGOT_ITEM.match(ingredient))


def write(kind, name, data):
    path = OUT / kind / name
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8')


def main():
    jar_path = forgeweave_jar()
    unified = json.loads(UNIFIER_DB.read_text(encoding='utf-8'))['items']
    for kind in ('melting_recipe', 'alloy_recipe', 'casting_recipe'):
        shutil.rmtree(OUT / kind, ignore_errors=True)
    with zipfile.ZipFile(jar_path) as jar:
        own = own_metals(jar)
        counts = {'melting': 0, 'alloy': 0, 'casting': 0}

        for name, recipe in entries(jar, 'melting_recipe'):
            metal = recipe.get('fluid', '').removeprefix('forgeweave:molten_')
            ingredients = list(inputs(recipe))
            if metal not in own and any(is_pre_ingot(i) for i in ingredients):
                if not all(is_pre_ingot(i) for i in ingredients):
                    print(f'warning: {name} mixes ingot and pre-ingot inputs, switched off as a whole: {ingredients}')
                write('melting_recipe', name, OFF)
                counts['melting'] += 1

        for name, recipe in entries(jar, 'alloy_recipe'):
            if recipe['result']['fluid'].removeprefix('forgeweave:molten_') in ALLOYS_OFF:
                write('alloy_recipe', name, OFF)
                counts['alloy'] += 1

        for name, recipe in entries(jar, 'casting_recipe'):
            result = recipe.get('result', {})
            target = unified.get(result.get('id'))
            if target:
                recipe['result'] = {**result, 'id': target}
                write('casting_recipe', name, recipe)
                counts['casting'] += 1

    print(f'{jar_path.name}: own metals {sorted(own)}')
    print(f'Wrote overrides to {OUT.relative_to(ROOT)}: {counts}')


if __name__ == '__main__':
    main()
