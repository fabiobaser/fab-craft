"""The fertilizers of the Chemical Reactor (docs/decisions/chemistry.md): their icons and item models in Fab Core's
resources. The items are registered in ModContent, their names are in en_us.json.

    python -I chemistry_items.py <fab-mods repository>
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
from component_icons import pile  # noqa: E402
from stage2_3_textures import save  # noqa: E402
from stage4_7_materials import write  # noqa: E402


def main(repo):
    assets = os.path.join(repo, 'mods', 'fab-core', 'src', 'main', 'resources', 'assets', 'fabcore')
    icons = {
        'ammonium_sulfate': pile(['#e8dfc8', '#dbd0b4', '#f2ebda'], '#ffffff'),
        # granules of its three nutrients: nitrogen, phosphorus, potassium
        'npk_fertilizer': pile(['#8fb7dc', '#d98a6a', '#e9e4d6', '#8fb7dc', '#c9785a'], '#ffffff'),
    }
    for name, icon in icons.items():
        save(icon.rgba(), os.path.join(assets, 'textures', 'item', f'{name}.png'))
        write(os.path.join(assets, 'models', 'item', f'{name}.json'),
              {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'fabcore:item/{name}'}})


if __name__ == '__main__':
    main(sys.argv[1])
