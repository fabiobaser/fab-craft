"""Generates Multiblocked2 files without the editor: multiblock definitions (.mb), recipe types (.rt), Create kinetic
inputs (.cm), block predicates and GeckoLib renderers. Every file is a copy of a template made in the MBD2 editor
(scripts/templates, taken from the Clay Kiln, Wooden Sluice and Stamp Mill) with the machine's own values put in, so
the editor can open and change it afterwards.

Usage: see examples/stage2_3_machines.py. A machine is a dict:

    name        'smelting_pit' -> ID fabcore:smelting_pit
    layers      list over y (bottom first) of lists over z (front first, z = 0 is the front facing north) of strings
                over x (index 0 = west). One character per block, looked up in `key`.
    key         char -> 'C' (controller), 'any' (any block, also air), 'rotation' (the machine's Create input),
                or a block ID ('fabcore:fire_bricks', 'minecraft:stone_bricks'), proxied while formed
    traits      list of trait dicts: {'type': 'item'|'fluid'|'chemical'|'energy', 'name', 'io': 'IN'|'OUT',
                'slots' (item) | 'tanks' and 'capacity' (fluid, chemical) | 'capacity' (energy, FE),
                'filter': [ids] (optional)}
    recipes     list of {'id', 'duration', 'in': [...], 'out': [...], 'priority' (optional)}; an entry is
                ('item', id, count[, chance]), ('fluid', id, amount[, chance]), ('chemical', id, amount[, chance])
                (a Mekanism chemical) or ('energy', FE per tick); 'rotation' adds Create rotation (RPM)
    fuel        True: the machine burns fabcore:charcoal_fuel (a trait 'fuel' is added and the UI gets a fuel bar)
    rotation    {'torque': su per RPM, 'max_rpm': 64, 'rotation_state': 'NON_Y_AXIS'} for machines with a Create input
    light       light level while working (0 = none)
    fx          {'location': 'fabcore:clay_kiln_smoke', 'offset': (x, y, z)} effect while working, or None
    sound       block sound of the machine: 'wood', 'metal' or None (stone, from the template); 'wood': True works too
    box         rendering box (min xyz, max xyz) in blocks from the controller block's corner, front north; set it
                for machines larger than 3 x 3 x 3, or parts of the model are culled when the controller is off screen

Coordinates of `fx.offset` are blocks from the centre of the controller block, +y up, +z towards the back.
"""
import os

import nbtio
from nbtio import B, I, S, Tag, deep

TPL = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'templates')
ANY = 'built-in(built-in:any)'


def F(v):
    return Tag(5, float(v))


def D(v):
    return Tag(6, float(v))


def L(elem_type, items):
    return Tag(9, (elem_type, list(items)))


def C(d):
    return Tag(10, dict(d))


def tpl(name):
    return nbtio.load(os.path.join(TPL, name))


def resource(kind, file):
    return f'file(./ldlib2/assets/fabcore/mbd2/{kind}/{file})'


# ---------------------------------------------------------------- controller look and UI title

def set_controller_model(definition, name):
    """The controller's own block model (`fabcore:block/multiblock/<name>_controller`, from
    examples/controller_models.py) for the root state: the placed block before it forms, and the item."""
    definition['stateMachine']['root']['renderer'] = C({'_enable': B(True), 'value': C({
        'data': C({'modelLocation': S(f'fabcore:block/multiblock/{name}_controller')}), 'type': S('json_model')})})


def set_ui_title(definition, name):
    """The machine UI's title label (the template's 'Machine UI') shows the machine's name."""
    for n in ui_nodes(definition['machineSettings']['uiTemplate']):
        if n['type'].v == 'label' and 'text' in n['data'].v and n['data']['text'].t == 10:
            t = n['data']['text']
            if 'translate' in t.v and t['translate'].v in ('Machine UI', f'block.fabcore.{name}'):
                t['translate'] = S(f'block.fabcore.{name}')


# ---------------------------------------------------------------- UI helpers

def ui_nodes(tag):
    """Every UI node (a compound with 'data' and 'type') below tag."""
    if tag.t == 10:
        if 'data' in tag.v and 'type' in tag.v and tag['data'].t == 10:
            yield tag
        for v in tag.v.values():
            yield from ui_nodes(v)
    elif tag.t == 9:
        for v in tag.v[1]:
            yield from ui_nodes(v)


def ui_find(tag, ui_id):
    for n in ui_nodes(tag):
        d = n['data']
        if 'id' in d.v and d['id'].v == ui_id:
            return n
    raise KeyError(ui_id)


def ui_contains(node, ui_id):
    try:
        ui_find(node, ui_id)
        return True
    except KeyError:
        return False


def set_children(node, children):
    for i, c in enumerate(children):
        c['index'] = I(i)
    node['data']['children'] = L(10, children)


def set_ids(node, old, new):
    for n in ui_nodes(node):
        d = n['data']
        if 'id' in d.v and d['id'].v == old:
            d['id'] = S(new)


# ---------------------------------------------------------------- traits

def io_sides(io):
    return C({k: S(io) for k in ('internal', 'leftIO', 'frontIO', 'backIO', 'rightIO', 'topIO', 'bottomIO')})


def item_trait(spec, templates):
    t = deep(templates['item_in'] if spec['io'] == 'IN' else templates['item_out'])
    t['name'] = S(spec['name'])
    t['slotSize'] = I(spec.get('slots', 1))
    t['recipeHandlerIO'] = S(spec['io'])
    t['guiIO'] = S('BOTH' if spec['io'] == 'IN' else 'OUT')
    t['capabilityIO'] = io_sides(spec['io'])
    if spec.get('filter'):
        t['itemFilterSettings'] = C({
            'matchComponent': B(False), 'isWhitelist': B(True),
            'filterItems': L(10, [C({'count': I(1), 'id': S(i)}) for i in spec['filter']]),
            '_enable': B(True), 'filterTags': L(0, [])})
    else:
        t['itemFilterSettings'] = C({'_enable': B(False)})
    return t


def energy_trait(spec):
    """An FE storage (MBD2 'forge_energy_storage'); Mekanism cables and other mods' FE fill it."""
    cap = spec.get('capacity', 100000)
    return C({
        'type': S('forge_energy_storage'), 'name': S(spec['name']), 'recipeHandlerIO': S(spec['io']),
        'guiIO': S('BOTH'), 'capabilityIO': io_sides(spec['io']), 'priority': I(0), 'isDistinct': B(False),
        'slotNames': L(0, []), 'capacity': I(cap), 'maxReceive': I(spec.get('max_receive', max(cap // 10, 1000))),
        'maxExtract': I(spec.get('max_extract', 0 if spec['io'] == 'IN' else cap)),
        'autoIO': C({'_enable': B(False)}), 'fancyRendererSettings': C({'_enable': B(False)})})


def chemical_trait(spec):
    """Mekanism chemical tanks (MBD2 'chemical_tank'), for gases such as steam, oxygen, chlorine or argon."""
    t = C({
        'type': S('chemical_tank'), 'name': S(spec['name']), 'recipeHandlerIO': S(spec['io']),
        'guiIO': S('BOTH' if spec['io'] == 'IN' else 'OUT'),
        'capabilityIO': io_sides('BOTH' if spec['io'] == 'IN' else 'OUT'), 'priority': I(0), 'isDistinct': B(False),
        'slotNames': L(0, []), 'tankSize': I(spec.get('tanks', 1)), 'capacity': Tag(4, spec.get('capacity', 16000)),
        'allowSameChemicals': B(spec.get('tanks', 1) == 1), 'autoIO': C({'_enable': B(False)}),
        'fancyRendererSettings': C({'_enable': B(False)})})
    if spec.get('filter'):
        t['filterSettings'] = C({'enable': B(True), '_enable': B(True), 'isWhitelist': B(True),
                                 'filterChemicals': L(8, [S(c) for c in spec['filter']]), 'filterTags': L(0, [])})
    else:
        t['filterSettings'] = C({'_enable': B(False)})
    return t


def fluid_trait(spec, templates):
    t = deep(templates['fluid'])
    t['name'] = S(spec['name'])
    t['tankSize'] = I(spec.get('tanks', 1))
    t['capacity'] = I(spec.get('capacity', 4000))
    t['recipeHandlerIO'] = S(spec['io'])
    t['guiIO'] = S('BOTH' if spec['io'] == 'IN' else 'OUT')
    t['capabilityIO'] = io_sides('BOTH' if spec['io'] == 'IN' else 'OUT')
    t['allowSameFluids'] = B(spec.get('tanks', 1) == 1)
    t['autoIO'] = C({'_enable': B(False)})
    if spec.get('filter'):
        t['fluidFilterSettings'] = C({
            'enable': B(True), '_enable': B(True), 'isWhitelist': B(True), 'matchComponent': B(False),
            'filterFluids': L(10, [C({'id': S(f), 'amount': I(1000)}) for f in spec['filter']]),
            'filterTags': L(0, [])})
    else:
        t['fluidFilterSettings'] = C({'_enable': B(False)})
    return t


# ---------------------------------------------------------------- generator

class Generator:
    def __init__(self, instance):
        self.instance = instance
        self.assets = os.path.join(instance, 'ldlib2', 'assets')
        kiln, sluice = tpl('clay_kiln.mb'), tpl('wooden_sluice.mb')
        traits = kiln['data']['definition']['machineSettings']['traitDefinitions'].v[1]
        self.templates = {
            'kiln': kiln, 'item_in': traits[0], 'item_out': traits[1], 'item_fuel': traits[2],
            'fluid': next(t for t in sluice['data']['definition']['machineSettings']['traitDefinitions'].v[1]
                          if t['type'].v == 'fluid_tank'),
            'ui_fluid_element': ui_find(sluice['data']['definition']['machineSettings']['uiTemplate'], 'fluid_tank'),
            'rt': tpl('clay_kiln.rt'), 'rt_fluid': tpl('wooden_sluice.rt'), 'rt_fuel': tpl('clay_kiln_fuel.rt'),
            'cm': tpl('stamp_mill_input.cm'), 'pred_states': tpl('blockstates.predicate.nbt'),
            'pred_blocks': tpl('blocks.predicate.nbt'), 'renderer': tpl('geckolib.renderer.nbt'),
        }
        self.written = []

    def save(self, tag, *path):
        p = os.path.join(self.assets, *path)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        nbtio.save(p, tag)
        self.written.append(p)
        return p

    # predicates -------------------------------------------------------
    def predicate(self, block, machine):
        """Path of the predicate for a block (written if missing). Blocks of the structure are proxied while formed and
        drawn empty, so the model shows instead; the Create input stays a real part (type 'blocks', io IN)."""
        if block == 'rotation':
            file = f'blocks_fabcore_{machine}_input.predicate.nbt'
            p = deep(self.templates['pred_blocks'])
            p['data']['blocks'] = L(8, [S(f'fabcore:{machine}_input')])
        else:
            ns, path = block.split(':')
            file = f'states_{ns}_{path}.predicate.nbt'
            p = deep(self.templates['pred_states'])
            p['data']['states'] = L(10, [C({'Name': S(block)})])
        self.save(p, 'fabcore', 'mbd2', 'predicate', file)
        return resource('predicate', file)

    # renderer ---------------------------------------------------------
    def renderer(self, name):
        r = deep(self.templates['renderer'])
        d = r['data']['data']
        d['modelPath'] = S(f'fabcore:geo/{name}.geo.json')
        d['animationPath'] = S(f'fabcore:animations/{name}.animation.json')
        d['texturePath'] = S(f'fabcore:textures/block/multiblock/{name}/{name}.png')
        for a in d['_additional'].v[1]:
            state = a['name'].v
            a['stages'].v[1][0]['animationName'] = S(f'animation.{name}.{"working" if state == "working" else "idle"}')
        self.save(r, 'fabcore', 'mbd2', 'renderer', f'{name}.renderer.nbt')
        return resource('renderer', f'{name}.renderer.nbt')

    # recipe types -----------------------------------------------------
    @staticmethod
    def content(entry):
        if entry[0] == 'energy':
            return C({'content': I(entry[1]), 'perTick': B(True)})
        kind, ident, amount = entry[:3]
        if kind == 'chemical':
            c = C({'content': C({'amount': Tag(4, amount), 'chemical': S(ident)})})
        elif kind == 'item':
            c = C({'content': C({'item': S(ident), 'count': I(amount)})})
        elif kind == 'fluid':
            c = C({'content': C({'amount': I(amount), 'fluid': S(ident)})})
        else:
            raise ValueError(kind)
        if len(entry) > 3:
            c['chance'] = F(entry[3])
        return c

    def recipe(self, type_id, r):
        def side(entries, rotation=False):
            groups = {}
            for e in entries:
                if e == 'rotation':
                    continue
                key = {'energy': 'forge_energy', 'chemical': 'mek_chemical'}.get(e[0], e[0])
                groups.setdefault(key, []).append(self.content(e))
            out = C({k: L(10, v) for k, v in groups.items()})
            if rotation:
                out['create_rotation'] = L(10, [C({'content': C({
                    'mode': S('RPM'), 'torque_override': C({'enable': B(False), 'value': F(0)}), 'value': F(1)})})])
            return out

        rid = f'{type_id}/{r["id"]}'
        tag = C({'duration': I(r['duration']), 'inputs': side(r['in'], 'rotation' in r['in'])})
        if r.get('out'):
            tag['outputs'] = side(r['out'])
        tag['id'] = S(rid)
        tag['priority'] = I(r.get('priority', 0))
        tag['type'] = S(type_id)
        return rid, tag

    def recipe_ui(self, rt, recipes):
        """Recipe page: as many item and fluid slots as the largest recipe needs."""
        def count(kind, side):
            return max([sum(1 for e in r.get(side, []) if e != 'rotation' and e[0] == kind) for r in recipes] + [0])

        item_slot = ui_find(self.templates['rt'], '@item_import_0')
        fluid_slot = ui_find(self.templates['rt_fluid'], '@fluid_import_0')
        for tree in (rt['data']['recipe_type']['uiTemplate'], rt['data']['ui']):
            for side, prefix, holder in (('in', 'import', 'recipe_input'), ('out', 'export', 'recipe_output')):
                kids = []
                for i in range(count('item', side)):
                    n = deep(item_slot)
                    n['data']['id'] = S(f'@item_{prefix}_{i}')
                    kids.append(n)
                for i in range(count('fluid', side)):
                    n = deep(fluid_slot)
                    n['data']['id'] = S(f'@fluid_{prefix}_{i}')
                    kids.append(n)
                set_children(ui_find(tree, holder), kids)

    def recipe_type(self, name, recipes, fuel):
        rt = deep(self.templates['rt'])
        t = rt['data']['recipe_type']
        type_id = f'fabcore:{name}'
        t['registryName'] = S(type_id)
        t['builtinRecipes'] = C(dict(self.recipe(type_id, r) for r in recipes))
        if fuel:
            t['fuelRecipeConfig'] = C({'fuelRecipeTypes': L(8, [S('fabcore:charcoal_fuel')]), 'enable': B(True),
                                       '_enable': B(True)})
        else:
            t['fuelRecipeConfig'] = C({'_enable': B(False)})
        self.recipe_ui(rt, recipes)
        return self.save(rt, 'mbd2', 'recipe_type', f'{name}.rt')

    def fuel_type(self, name, fuels):
        """A fuel recipe type: each fuel item burns for the given ticks."""
        rt = deep(self.templates['rt_fuel'])
        t = rt['data']['recipe_type']
        type_id = f'fabcore:{name}'
        t['registryName'] = S(type_id)
        t['builtinRecipes'] = C(dict(self.recipe(type_id, {'id': item.split(':')[1], 'duration': ticks,
                                                            'in': [('item', item, 1)]}) for item, ticks in fuels))
        return self.save(rt, 'mbd2', 'recipe_type', f'{name}.rt')

    # Create input -----------------------------------------------------
    def rotation_input(self, name, torque, max_rpm=64, rotation_state='NON_Y_AXIS'):
        cm = deep(self.templates['cm'])
        d = cm['data']['definition'] if 'definition' in cm['data'].v else cm['data']
        d['id'] = S(f'fabcore:{name}_input')
        d['kineticMachineSettings']['torque'] = F(torque)
        d['kineticMachineSettings']['maxRPM'] = I(max_rpm)
        d['blockProperties']['rotationState'] = S(rotation_state)
        return self.save(cm, 'mbd2', 'create_machine', f'{name}_input.cm')

    # multiblock -------------------------------------------------------
    def machine_ui(self, ui, traits, fuel):
        """The Clay Kiln's UI with the slots of this machine: the row holds [fuel group], trait_input, trait_center
        and trait_output; the fuel group (fuel bar and fuel slot) stays only for machines that burn fuel."""
        kiln_ui = self.templates['kiln']['data']['definition']['machineSettings']['uiTemplate']
        item_el = ui_find(kiln_ui, 'in')
        fluid_el = self.templates['ui_fluid_element']

        def element(t):
            e = deep(item_el if t['type'] == 'item' else fluid_el)
            if t['type'] == 'chemical':
                for n in ui_nodes(e):
                    if n['type'].v == 'fluid-slot':
                        n['type'] = S('chemical-slot')
            slot = e['data']['children'].v[1][0]
            slots = []
            for i in range(t.get('slots', 1) if t['type'] == 'item' else t.get('tanks', 1)):
                s = deep(slot)
                s['data']['id'] = S(f'ui:{t["name"]}_{i}')
                slots.append(s)
            set_children(e, slots)
            e['data']['id'] = S(t['name'])
            return e

        row = next(n for n in ui_nodes(ui) if 'children' in n['data'].v
                   and any('id' in c['data'].v and c['data']['id'].v == 'trait_input'
                           for c in n['data']['children'].v[1]))
        if not fuel:
            set_children(row, [c for c in row['data']['children'].v[1] if not ui_contains(c, 'ui:fuel_bar')])
        set_children(ui_find(ui, 'trait_input'), [element(t) for t in traits
                                                  if t['io'] == 'IN' and t['name'] != 'fuel' and t['type'] != 'energy'])
        set_children(ui_find(ui, 'trait_output'), [element(t) for t in traits
                                                   if t['io'] == 'OUT' and t['type'] != 'energy'])
        bars = []
        for t in traits:
            if t['type'] == 'energy':
                b = deep(ui_find(kiln_ui, 'ui:progress_bar'))
                b['data']['id'] = S(f'ui:{t["name"]}')
                bars.append(b)
        set_children(ui_find(ui, 'trait_bar'), bars)

    def multiblock(self, m):
        name = m['name']
        mb = deep(self.templates['kiln'])
        data = mb['data']
        layers = m['layers']
        ys, zs, xs = len(layers), len(layers[0]), len(layers[0][0])
        # placeholders: one holder per key character
        chars = []
        for layer in layers:
            for row in layer:
                assert len(row) == xs, (name, row)
                for ch in row:
                    if ch not in chars:
                        chars.append(ch)
        holders = []
        for ch in chars:
            block = m['key'][ch]
            pred = ANY if block in ('C', 'any') else self.predicate(block, name)
            holders.append(C({'predicates': L(8, [S(pred)]), 'facing': S('north'), 'isController': B(block == 'C')}))
        pattern = [0] * (xs * ys * zs)
        for y, layer in enumerate(layers):
            for z, row in enumerate(layer):
                for x, ch in enumerate(row):
                    pattern[x * ys * zs + y * zs + z] = chars.index(ch)
        assert sum(1 for ch in ''.join(''.join(l) for l in layers) if m['key'][ch] == 'C') == 1, name
        ph = data['placeholders']
        ph['holders'] = L(10, holders)
        ph['pattern'] = Tag(11, pattern)
        ph['x'], ph['y'], ph['z'] = I(xs), I(ys), I(zs)
        data['layer_axis'] = S('Y')
        data['aisle_repetitions'] = Tag(11, [1] * (2 * ys))

        d = data['definition']
        d['id'] = S(f'fabcore:{name}')
        d['recipeLogicSettings']['recipeType'] = S(f'fabcore:{name}')
        set_controller_model(d, name)
        # states: base -> formed (renderer) -> working (light, fx) -> waiting; formed -> suspend
        base = d['stateMachine']['root']
        formed = base['children'].v[1][0]
        working = formed['children'].v[1][0]
        formed['renderer']['value']['data']['resourcePath'] = S(self.renderer(name))
        if m.get('light'):
            working['lightLevel'] = C({'_enable': B(True), 'value': I(m['light'])})
        else:
            working['lightLevel'] = C({'_enable': B(False)})
        fx = m.get('fx')
        if fx:
            p = working['machineFXs']['fxs']['payload'].v[1][0]
            p['fxLocation'] = S(fx['location'])
            p['offset'] = L(5, [F(v) for v in fx['offset']])
        else:
            working['machineFXs'] = C({'_enable': B(False)})
        sound = m.get('sound', 'wood' if m.get('wood') else None)
        if sound:
            for k in ('place', 'step', 'break', 'hit', 'fall'):
                d['blockProperties']['blockSound'][f'{k}Sound'] = S(f'minecraft:block.{sound}.{k}')
        if m.get('box'):
            (x0, y0, z0), (x1, y1, z1) = m['box']
            formed['renderingBox'] = C({'_enable': B(True), 'value': C({
                'min': L(6, [D(x0), D(y0), D(z0)]), 'max': L(6, [D(x1), D(y1), D(z1)])})})
        # traits
        traits = list(m['traits'])
        specs = []
        for t in traits:
            if t['type'] == 'item':
                specs.append(item_trait(t, self.templates))
            elif t['type'] == 'fluid':
                specs.append(fluid_trait(t, self.templates))
            elif t['type'] == 'chemical':
                specs.append(chemical_trait(t))
            else:
                specs.append(energy_trait(t))
        if m.get('fuel'):
            specs.append(deep(self.templates['item_fuel']))
            traits.append({'type': 'item', 'name': 'fuel', 'io': 'IN'})
        ms = d['machineSettings']
        ms['traitDefinitions'] = L(10, specs)
        self.machine_ui(ms['uiTemplate'], traits, m.get('fuel'))
        set_ui_title(d, name)
        return self.save(mb, 'mbd2', 'multiblock', f'{name}.mb')

    def machine(self, m):
        """All files of one machine: multiblock, recipe type, Create input if any."""
        self.multiblock(m)
        self.recipe_type(m['name'], m['recipes'], m.get('fuel'))
        if 'rotation' in m:
            r = m['rotation']
            self.rotation_input(m['name'], r['torque'], r.get('max_rpm', 64), r.get('rotation_state', 'NON_Y_AXIS'))
