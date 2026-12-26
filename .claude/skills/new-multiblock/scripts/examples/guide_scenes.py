"""Writes the 3D scenes of the guide book from the machine definitions in the instance:
python -I guide_scenes.py <instance> <guide folder> [<machine>...].

For each machine two GuideME structures in <guide folder>/machines/scenes/:
- <name>_structure.snbt: the blocks to build, from the .mb pattern (the first block state each predicate allows;
  'any' and air stay empty), controller facing north;
- <name>_formed.snbt: the formed machine in the state 'working'. From stage 4 on there is no formed model (see
  DESIGN.md, "Multiblocks"): the scene is the whole structure, the casings in their state formed=true, so that they
  connect, and the controller with the data of a formed machine. The primitive machines (PRIMITIVE) show their
  formed model, so their scene is the controller alone.
Then it replaces the lines `<!-- structure scene -->` and `<!-- formed scene -->` in machines/<name>.md with the
GameScene tags. The formed scene gets two invisible marker entities in opposite corners of the structure: GuideME
frames a scene around its visible blocks and entities, and would otherwise frame only the controller block."""
import json
import os
import re
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbtio  # noqa: E402
from patch_controllers import MACHINES  # noqa: E402

# stages 1 to 3: machines with a formed model that replaces the structure
PRIMITIVE = {'clay_kiln', 'stamp_mill', 'wooden_sluice', 'crucible_furnace', 'foundry', 'jig_table', 'smelting_pit',
             'washing_trommel', 'bloomery', 'edge_runner_mill', 'hammer_mill', 'lime_kiln', 'roasting_kiln',
             'coagulation_vat', 'vending_machine'}
# blocks with the state formed=true while they belong to a formed machine (ConnectedCasingBlock)
CONNECTED_CASINGS = {'fabcore:aluminium_casing', 'fabcore:riveted_iron_casing', 'fabcore:steel_casing',
                     'fabcore:titanium_casing'}

# machines whose definition ships in Fab Core's jar instead of being in the instance
SHIPPED = ['orbital_anchor', 'vending_machine']
SOURCES = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', '..', '..', '..', 'mods', 'fab-core', 'src',
                       'main', 'mbd2')

# extra data of the formed controller, for machines whose renderer reads it
FORMED_DATA = {
    'stamp_mill': 'customData: {fabcore: {columns: 1, rpm: 32.0f}}, ',
}


def predicate_state(instance, ref, shipped=None):
    """The block state string of a predicate reference, or None for 'any'."""
    if ref.startswith('built-in('):
        return None
    m = re.match(r'file\(\./(.+)\)$', ref)
    path = os.path.join(SOURCES, shipped, os.path.basename(m.group(1))) if shipped else os.path.join(instance, m.group(1))
    tag = nbtio.load(path)['data']
    if tag['type'].v == 'blockstates':
        st = tag['states'].v[1][0]
        name = st['Name'].v
        props = st['Properties'].v if 'Properties' in st.v else {}
        if props:
            return name + '{' + ','.join(f'{k}:{v.v}' for k, v in props.items()) + '}'
        return name
    if tag['type'].v == 'blocks':
        return tag['blocks'].v[1][0].v
    raise ValueError(f'{ref}: predicate type {tag["type"].v}')


def write(path, size, blocks, nbts=None):
    nbts = nbts or {}
    palette = sorted({s for s in blocks.values()})
    lines = []
    for pos in sorted(blocks, key=lambda p: (p[0], p[1], p[2])):
        s = blocks[pos]
        extra = f', nbt: {nbts[pos]}' if pos in nbts else ''
        lines.append(f'    {{pos: [{pos[0]}, {pos[1]}, {pos[2]}], state: "{s}"{extra}}}')
    text = ('{\n  size: [%d, %d, %d],\n  data: [\n%s\n  ],\n  entities: [],\n  palette: [\n%s\n  ]\n}\n'
            % (size[0], size[1], size[2], ',\n'.join(lines), ',\n'.join(f'    "{p}"' for p in palette)))
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        f.write(text)


def main(instance, guide, only=()):
    out = os.path.join(guide, 'machines', 'scenes')
    os.makedirs(out, exist_ok=True)
    sizes = {}
    for name in [n for n in MACHINES + SHIPPED if not only or n in only]:
        shipped = name if name in SHIPPED else None
        folder = os.path.join(SOURCES, name) if shipped else os.path.join(instance, 'ldlib2', 'assets', 'mbd2', 'multiblock')
        data = nbtio.load(os.path.join(folder, f'{name}.mb'))['data']
        ph = data['placeholders']
        X, Y, Z = ph['x'].v, ph['y'].v, ph['z'].v
        pattern = ph['pattern'].v[1] if ph['pattern'].t == 9 else ph['pattern'].v
        pattern = [p.v if hasattr(p, 'v') else p for p in pattern]
        holders = ph['holders'].v[1]
        states, controller = [], None
        for i, h in enumerate(holders):
            if h['isController'].v:
                controller = i
                states.append(f'fabcore:{name}{{facing:{h["facing"].v}}}')
            else:
                state = predicate_state(instance, h['predicates'].v[1][0].v, shipped)
                states.append(None if state == 'minecraft:air' else state)
        blocks, ctrl_pos = {}, None
        for x in range(X):
            for y in range(Y):
                for z in range(Z):
                    hi = pattern[x * Y * Z + y * Z + z]
                    if hi == controller:
                        ctrl_pos = (x, y, z)
                    if states[hi]:
                        blocks[(x, y, z)] = states[hi]
        write(os.path.join(out, f'{name}_structure.snbt'), (X, Y, Z), blocks)
        formed_nbt = ('{id: "fabcore:%s", managed: {isFormed: 1b, machineState: "working", %s'
                      'recipeLogic: {status: "WORKING"}}}' % (name, FORMED_DATA.get(name, '')))
        if name in PRIMITIVE:
            formed = {ctrl_pos: states[controller]}
        else:
            formed = {pos: state + '{formed:true}' if state in CONNECTED_CASINGS else state
                      for pos, state in blocks.items()}
        write(os.path.join(out, f'{name}_formed.snbt'), (X, Y, Z), formed, {ctrl_pos: formed_nbt})
        if name == 'orbital_anchor':
            anchor_phases(out, blocks, ctrl_pos)
        sizes[name] = {'size': [X, Y, Z], 'controller': list(ctrl_pos)}
        fill_page(os.path.join(guide, 'machines', f'{name}.md'), name, (X, Y, Z))
    print(json.dumps(sizes))


def anchor_phases(out, base, controller):
    """The Orbital Anchor with the blocks of its later phases, one scene per phase."""
    import orbital_anchor
    blocks = dict(base)
    for phase, (_, cells) in enumerate(orbital_anchor.extensions(), 2):
        for pos, kinds in cells.items():
            blocks[tuple(controller[i] + pos[i] - orbital_anchor.CONTROLLER[i] for i in range(3))] = kinds[0]
        formed = {pos: state + '{formed:true}' if state in CONNECTED_CASINGS else state for pos, state in blocks.items()}
        size = tuple(max(p[i] for p in blocks) + 1 for i in range(3))
        write(os.path.join(out, f'orbital_anchor_phase_{phase}.snbt'), size, formed)


def zoom(size):
    """About 250 px for the largest side of the structure."""
    return round(min(4.0, 9.0 / max(size)), 1)


def scenes(name, size):
    X, Y, Z = size
    z = zoom(size)
    structure = (f'<GameScene zoom="{z}" interactive={{true}}>\n'
                 f'  <ImportStructure src="scenes/{name}_structure.snbt" />\n'
                 f'</GameScene>')
    formed = (f'<GameScene zoom="{z}" interactive={{true}}>\n'
              f'  <ImportStructure src="scenes/{name}_formed.snbt" />\n'
              f'  <Entity id="minecraft:marker" x="0" y="0" z="0" />\n'
              f'  <Entity id="minecraft:marker" x="{X}" y="{Y}" z="{Z}" />\n'
              f'</GameScene>')
    return structure, formed


def fill_page(path, name, size):
    """Puts the scenes where the page has the placeholder comments (once; later runs change nothing)."""
    if not os.path.exists(path):
        return
    with open(path, encoding='utf-8') as f:
        text = f.read()
    structure, formed = scenes(name, size)
    text = text.replace('<!-- structure scene -->', structure).replace('<!-- formed scene -->', formed)
    with open(path, 'w', encoding='utf-8', newline='\n') as f:
        f.write(text)


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2], sys.argv[3:])
