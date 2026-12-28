"""The hatches of stages 4 to 7 (see "Hatch rework" in mods/fab-core/docs/DESIGN.md).

    python -I hatches.py <fab-core src/main/resources> <instance or run dir>...

Writes into the mod's resources: the textures (drawn by hatch_textures.py), the block models, the names, the
`hatches` JSON that Fab Core's multiblock/Hatches reads, the block tags that let the casings connect to the hatches of
their material, and the crafting recipe of each hatch. Writes into each instance (the playground, or the development
run dir `mods/fab-core/run`): one MBD2 part definition (.sm) per hatch (mbd2gen.Generator.hatch) and the predicates
that let the patterns take the hatches.

Each hatch exists once, in the material its recipe needs, and fits every casing position of every stage 4 to 7
machine. The per-stage hatches of before (`<stage>_hatch`, `<stage>_<type>_<direction>_hatch`) are removed: their
definitions, predicates, resources and recipes are deleted, and the patterns of the instance's multiblocks are
changed to the new predicates.
"""
import glob
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
import nbtio  # noqa: E402
from mbd2gen import (Generator, HATCHES, HATCH_MATERIALS, HATCH_MODS, ME_HATCHES, hatch_material,  # noqa: E402
                     hatch_name, hatch_variants, resource)
from nbtio import S  # noqa: E402
import hatch_textures as tex  # noqa: E402
from stage4_7_materials import write  # noqa: E402

TYPE_TITLES = {'item': 'Item', 'fluid': 'Fluid', 'chemical': 'Chemical', 'energy': 'Energy', 'heat': 'Heat',
               'crude_fluid': 'Crude Fluid', 'crude_chemical': 'Crude Chemical',
               'advanced_item': 'Advanced Item', 'high_current_energy': 'High-Current Energy',
               'me_interface': 'ME Interface', 'me_pattern_provider': 'ME Pattern Provider', 'me_output': 'ME Output',
               'me_stocking_input': 'ME Stocking Input', 'overclocking': 'Overclocking'}
AE2_TEXTURES = {'me_interface': 'ae2:block/interface', 'me_pattern_provider': 'ae2:block/pattern_provider',
                'me_output': 'ae2:block/drive/drive_front', 'me_stocking_input': 'ae2:part/import_bus'}
# The recipe part of each hatch (decided): Mekanism's basic transport blocks (a better one
# for the two advanced hatches), a bucket and glass for the crude
# hatches, AE2's own block for the AE2 hatches. Recipe: the material's casing and the part, shapeless.
RECIPE_PARTS = {
    'item': 'mekanism:basic_logistical_transporter', 'fluid': 'mekanism:basic_mechanical_pipe',
    'chemical': 'mekanism:basic_pressurized_tube', 'heat': 'mekanism:basic_thermodynamic_conductor',
    'energy': 'mekanism:basic_universal_cable', 'crude_fluid': 'minecraft:bucket', 'crude_chemical': 'minecraft:glass',
    'advanced_item': 'mekanism:advanced_logistical_transporter', 'high_current_energy': 'mekanism:elite_universal_cable',
    'me_interface': 'ae2:interface', 'me_pattern_provider': 'ae2:pattern_provider',
    'me_output': ['ae2:export_bus', 'ae2:chest'], 'me_stocking_input': ['ae2:import_bus', 'ae2:chest'],
    'overclocking': ['fabcore:analog_circuit', 'fabcore:analog_circuit'],
}
# The plain hatches have no recipe without Mekanism (decided), though their blocks work without it. AE2 is required.
RECIPE_MODS = {**HATCH_MODS, 'item': 'mekanism', 'fluid': 'mekanism', 'energy': 'mekanism',
               'advanced_item': 'mekanism', 'high_current_energy': 'mekanism'}
# UI texts of the direction buttons Fab Core adds to a hatch's screen, and the type names its Hatches tab shows
UI_LANG = {
    'fabcore.hatch.direction': 'Direction',
    'fabcore.hatch.input': 'Input',
    'fabcore.hatch.output': 'Output',
    **{f'fabcore.hatch.type.{k}': v for k, v in TYPE_TITLES.items()},
}
OLD_LANG = ('fabcore.hatch.type', 'fabcore.hatch.not_empty')


def ae2_model(material, kind):
    """The material's casing (without details) with AE2's own texture set into the middle of every face: three thin
    boxes, each covering two opposite faces with pixels 3 to 13 of AE2's texture, so Fab Core holds no copy of it."""
    e = 0.01

    def faces(axes):
        return {f: {'uv': [3, 3, 13, 13], 'texture': '#ae2'} for f in axes}
    return {
        'parent': 'minecraft:block/cube_all',
        'textures': {'all': f'fabcore:block/hatch/{material}_me_hatch',
                     'particle': f'fabcore:block/hatch/{material}_me_hatch', 'ae2': AE2_TEXTURES[kind]},
        'elements': [
            {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#all', 'cullface': f}
                                                              for f in ('north', 'south', 'east', 'west', 'up', 'down')}},
            {'from': [3, 3, -e], 'to': [13, 13, 16 + e], 'faces': faces(('north', 'south'))},
            {'from': [-e, 3, 3], 'to': [16 + e, 13, 13], 'faces': faces(('east', 'west'))},
            {'from': [3, -e, 3], 'to': [13, 16 + e, 13], 'faces': faces(('up', 'down'))},
        ],
    }


def old_names():
    """The block names of the per-stage hatches of before."""
    types = ('item', 'fluid', 'chemical', 'energy', 'heat')
    out = []
    for stage in HATCH_MATERIALS:
        out.append(f'{stage}_hatch')
        out += [f'{stage}_{k}_{d}_hatch' for k in types for d in ('input', 'output')]
        out += [f'{stage}_{k}_hatch' for k in ME_HATCHES]
    return out


def remove(path):
    if os.path.exists(path):
        os.remove(path)
        return 1
    return 0


def recipe(name, kind):
    conditions = [{'type': 'neoforge:item_exists', 'item': f'fabcore:{name}'}]
    if kind in RECIPE_MODS:
        conditions.insert(0, {'type': 'neoforge:mod_loaded', 'modid': RECIPE_MODS[kind]})
    return {'neoforge:conditions': conditions, 'type': 'minecraft:crafting_shapeless', 'category': 'building',
            'ingredients': [{'item': f'fabcore:{hatch_material(kind)}_casing'}]
            + [{'item': i} for i in ([RECIPE_PARTS[kind]] if isinstance(RECIPE_PARTS[kind], str) else RECIPE_PARTS[kind])],
            'result': {'id': f'fabcore:{name}', 'count': 1}}


def resources(res):
    a = os.path.join(res, 'assets', 'fabcore')
    d = os.path.join(res, 'data', 'fabcore')
    lang_path = os.path.join(a, 'lang', 'en_us.json')
    with open(lang_path, encoding='utf-8') as f:
        lang = json.load(f)
    removed = 0
    for name in old_names():
        lang.pop(f'block.fabcore.{name}', None)
        removed += remove(os.path.join(a, 'textures', 'block', 'hatch', name + '.png'))
        removed += remove(os.path.join(a, 'models', 'block', 'hatch', name + '.json'))
        removed += remove(os.path.join(d, 'recipe', name + '.json'))
    for stage in HATCH_MATERIALS:
        removed += remove(os.path.join(d, 'hatches', stage + '.json'))
        if stage not in ME_HATCHES.values():
            removed += remove(os.path.join(a, 'textures', 'block', 'hatch', f'{stage}_me_hatch.png'))
    for key in OLD_LANG:
        lang.pop(key, None)
    lang.update(UI_LANG)

    for material in set(ME_HATCHES.values()):
        tex.write_png(os.path.join(a, 'textures', 'block', 'hatch', f'{material}_me_hatch.png'),
                      tex.casing_pixels(material, 'ae2'), 16, 16)
    for name, kind, direction in hatch_variants():
        material = hatch_material(kind)
        if kind in ME_HATCHES:
            model = ae2_model(material, kind)
        else:
            tex.write_png(os.path.join(a, 'textures', 'block', 'hatch', name + '.png'),
                          tex.overclocking_hatch(material) if kind == 'overclocking'
                          else tex.hatch(material, kind, direction == 'input'), 16, 16)
            model = {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'fabcore:block/hatch/{name}'}}
        write(os.path.join(a, 'models', 'block', 'hatch', name + '.json'), model)
        lang[f'block.fabcore.{name}'] = ' '.join(p for p in (TYPE_TITLES[kind], (direction or '').title(), 'Hatch') if p)
        if direction != 'output':  # the recipe makes the input hatch; the wrench or the button turns it
            write(os.path.join(d, 'recipe', name + '.json'), recipe(name, kind))
    write(os.path.join(d, 'hatches', 'hatches.json'), {
        'variants': [{'block': f'fabcore:{n}', 'type': k, **({'direction': dr} if dr else {}),
                      **({'mod': HATCH_MODS[k]} if k in HATCH_MODS else {})}
                     for n, k, dr in hatch_variants()]})
    # a casing's frame does not go round a hatch of its own material (ConnectedCasingBlock)
    for material in HATCH_MATERIALS:
        write(os.path.join(d, 'tags', 'block', 'casing_connects', f'{material}_casing.json'), {
            'values': [{'id': f'fabcore:{n}', 'required': False} for n, k, _ in hatch_variants()
                       if hatch_material(k) == material]})
    write(lang_path, lang)
    print(removed, 'old files removed from the resources')


def instance(path):
    gen = Generator(path)
    assets = os.path.join(path, 'ldlib2', 'assets')
    removed = 0
    for name in old_names():
        removed += remove(os.path.join(assets, 'mbd2', 'machine', name + '.sm'))
    old_preds = {}
    for stage in HATCH_MATERIALS:
        for prefix in ('hatches', 'me_hatches'):
            file = f'{prefix}_{stage}.predicate.nbt'
            old_preds[resource('predicate', file)] = resource('predicate', f'{prefix}.predicate.nbt')
            removed += remove(os.path.join(assets, 'fabcore', 'mbd2', 'predicate', file))
    gen.hatch_predicates()
    for _, kind, direction in hatch_variants():
        gen.hatch(kind, direction)
    changed = 0
    for mb in glob.glob(os.path.join(assets, 'mbd2', 'multiblock', '*.mb')):
        if retarget(mb, old_preds):
            changed += 1
    print(len(gen.written), 'files written,', removed, 'old files removed,', changed, 'patterns changed in', path)


def retarget(mb_path, old_preds):
    """Points the pattern's holders from the per-stage hatch predicates to the shared ones; True if it changed."""
    tag = nbtio.load(mb_path)
    holders = tag['data']['placeholders']['holders'].v[1]
    changed = False
    for h in holders:
        preds = h['predicates'].v[1]
        refs = [p.v for p in preds]
        new = []
        for r in refs:
            r = old_preds.get(r, r)
            if r not in new:
                new.append(r)
        if new != refs:
            h['predicates'] = nbtio.Tag(9, (8, [S(r) for r in new]))
            changed = True
    if changed:
        nbtio.save(mb_path, tag)
    return changed


if __name__ == '__main__':
    resources(sys.argv[1])
    for p in sys.argv[2:]:
        instance(p)
