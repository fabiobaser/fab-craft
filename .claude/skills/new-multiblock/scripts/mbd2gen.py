"""Generates Multiblocked2 files without the editor: multiblock definitions (.mb), recipe types (.rt), Create kinetic
inputs (.cm), block predicates and GeckoLib renderers. Every file is a copy of a template made in the MBD2 editor
(scripts/templates, taken from the Clay Kiln, Wooden Sluice and Stamp Mill) with the machine's own values put in, so
the editor can open and change it afterwards.

Usage: see examples/stage2_3_machines.py. A machine is a dict:

    name        'smelting_pit' -> ID fabcore:smelting_pit
    layers      list over y (bottom first) of lists over z (front first, z = 0 is the front facing north) of strings
                over x (index 0 = west). One character per block, looked up in `key`.
    key         char -> 'C' (controller), 'any' (any block, also air), 'air' (must stay empty), 'rotation' (the machine's
                Create input), or a block ID ('fabcore:fire_bricks', 'minecraft:stone_bricks'), proxied while formed; a
                tuple of block IDs takes any of them (the first one is shown), only for machines with `visible`;
                a list of block IDs takes them in every block state
    repeat      (y, min, max) (optional): the layer y may be built min to max times. MBD2 matches it greedily, so the
                layer above must not match it as well: keep its inside 'air' if the next layer is solid
    traits      list of trait dicts: {'type': 'item'|'fluid'|'chemical'|'energy', 'name', 'io': 'IN'|'OUT',
                'slots' (item) | 'tanks' and 'capacity' (fluid, chemical) | 'capacity' (energy, FE),
                'filter': [ids] (optional)}
    recipes     list of {'id', 'duration', 'in': [...], 'out': [...], 'priority' (optional)}; an entry is
                ('item', id or '#tag', count[, chance]), ('fluid', id, amount[, chance]), ('chemical', id, amount[, chance])
                (a Mekanism chemical) or ('energy', FE per tick); 'rotation' adds Create rotation (RPM)
    fuel        True: the machine burns fabcore:charcoal_fuel (a trait 'fuel' is added and the UI gets a fuel bar);
                or {'type': 'boiler_fuel', 'items': [ids]}: it burns that fuel recipe type (made with fuel_type), and
                the fuel slot takes only these items
    rotation    {'torque': su per RPM, 'max_rpm': 64, 'rotation_state': 'NON_Y_AXIS'} for machines with a Create input
    light       light level while working (0 = none)
    fx          {'location': 'fabcore:clay_kiln_smoke', 'offset': (x, y, z)} effect while working, or None
    sound       block sound of the machine: 'wood', 'metal' or None (stone, from the template); 'wood': True works too
    machine_sound  the working state's loop, a sound event ID (stage2_3_machines.build sets fabcore:machine.<name> when
                sounds.json has it)
    box         rendering box (min xyz, max xyz) in blocks from the controller block's corner, front north; set it
                for machines larger than 3 x 3 x 3, or parts of the model are culled when the controller is off screen

Coordinates of `fx.offset` are blocks from the centre of the controller block, +y up, +z towards the back.
"""
import os

import nbtio
from nbtio import B, I, S, Tag, deep

TPL = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'templates')
ANY = 'built-in(built-in:any)'
AIR = 'built-in(built-in:air)'
# Recipe entry kind -> name of MBD2's recipe capability (key in a recipe's inputs/outputs, part of the slot IDs)
RECIPE_CAPABILITIES = {'item': 'item', 'fluid': 'fluid', 'chemical': 'mek_chemical', 'energy': 'forge_energy'}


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


AUTO_IO_PANEL = 'built-in(mbd2:auto_io_panel)'
FACES = ('front', 'back', 'left', 'right', 'top', 'bottom')


def set_auto_io(definition, enabled=True):
    """Auto IO on for every trait that has it, each face in the trait's own direction (the player changes it in the
    panel), and MBD2's built-in blueprint `auto_io_panel` bound once per such trait: its variable `trait` names the
    trait, and without it the blueprint adds no tab. Each binding adds one tab to the side of the machine's UI.
    Running it again changes nothing."""
    ms = definition['machineSettings']
    names = []
    for t in ms['traitDefinitions'].v[1]:
        if 'autoIO' not in t.v:
            continue
        io = t['recipeHandlerIO'].v if 'recipeHandlerIO' in t.v else 'BOTH'
        a = C({'_enable': B(True), 'enable': B(enabled), 'interval': I(20)})
        for f in FACES:
            a[f'{f}IO'] = S(io)
        t['autoIO'] = a
        names.append(t['name'].v)
    bp = ms['blueprints'] if 'blueprints' in ms.v else C({'uid': I(0), 'payload': L(10, [])})
    payload = [b for b in bp['payload'].v[1] if b['blueprintPath'].v != AUTO_IO_PANEL]
    for n in names:
        payload.append(C({'blueprintPath': S(AUTO_IO_PANEL), 'enabled': B(True), 'inlineGraph': C({}), 'inlined': B(False),
                          'variableOverrides': C({'trait': C({'defaultValue': S(''), 'type': S('java.lang.String'),
                                                              'value': S(n)})})}))
    bp['payload'] = L(10, payload)
    bp['uid'] = I(len(payload))
    ms['blueprints'] = bp


def no_auto_io(definition):
    """Auto IO off for every trait, and no auto IO tab: for controllers, which take and give through their hatches.
    Running it again changes nothing."""
    ms = definition['machineSettings']
    for t in ms['traitDefinitions'].v[1]:
        if 'autoIO' in t.v:
            t['autoIO']['_enable'] = B(False)
            t['autoIO']['enable'] = B(False)
    if 'blueprints' in ms.v:
        bp = ms['blueprints']
        payload = [b for b in bp['payload'].v[1] if b['blueprintPath'].v != AUTO_IO_PANEL]
        bp['payload'] = L(10, payload)
        bp['uid'] = I(len(payload))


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
    templates = templates or Generator.TEMPLATES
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
    templates = templates or Generator.TEMPLATES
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


def keep_progress(definition, traits):
    """MBD2 takes 2 ticks of progress back for every tick a running recipe lacks power, so a machine with too little of it
    would use energy and never finish. Machines that take FE keep their progress and only get slower."""
    if any(t['type'] == 'energy' and t['io'] == 'IN' for t in traits):
        definition['recipeLogicSettings']['recipeDampingValue'] = I(0)


def heat_trait(spec):
    """A Mekanism heat container (MBD2 'mek_heat_container')."""
    return C({
        'type': S('mek_heat_container'), 'name': S(spec['name']), 'recipeHandlerIO': S(spec['io']), 'guiIO': S('BOTH'),
        'capabilityIO': io_sides('BOTH'), 'priority': I(0), 'isDistinct': B(False), 'slotNames': L(0, []),
        'heatCapacity': D(spec.get('capacity', 1000.0)), 'inverseConductionCoefficient': D(spec.get('inverse_conduction', 1.0)),
        'autoIO': C({'_enable': B(False)})})


def me_trait(spec):
    """An AE2 ME Interface (MBD2 'ae2_me_interface') or ME Pattern Provider ('ae2_me_pattern_provider'). Both serve
    inputs and outputs at once, so they have no direction."""
    t = C({'type': S('ae2_' + spec['type']), 'name': S(spec['name']), 'priority': I(0), 'capabilityIO': io_sides('BOTH'),
           'guiIO': S('BOTH'), 'slotSize': I(spec.get('slots', 9)), 'itemCapacity': I(spec.get('item_capacity', 64)),
           'fluidCapacity': I(spec.get('fluid_capacity', 4000))})
    if spec['type'] == 'me_pattern_provider':
        t['patternSize'] = I(spec.get('patterns', 9))
        # MBD2 offers its ingredient cache to pipes and neighbours, so whatever they put in waits there as an
        # ingredient. Only AE2 fills it and only the machine empties it: no side is open (internal stays BOTH).
        sides = io_sides('NONE')
        sides['internal'] = S('BOTH')
        t['capabilityIO'] = sides
    return t


def me_output_trait(spec):
    """Fab Core's ME Output Hatch trait ('fabcore_me_output', dev.fabmods.core.ae2.MeOutputTraitDefinition): a cell
    slot that takes the machine's products, which the hatch moves into the ME network."""
    return C({'type': S('fabcore_me_output'), 'name': S(spec['name']), 'priority': I(0), 'recipeHandlerIO': S('OUT'),
              'isDistinct': B(False), 'slotNames': L(0, [])})


def me_stocking_trait(spec):
    """Fab Core's ME Stocking Input Hatch trait ('fabcore_me_stocking', dev.fabmods.core.ae2.MeStockingTraitDefinition):
    config slots whose ingredients the hatch keeps in stock from the ME network."""
    return C({'type': S('fabcore_me_stocking'), 'name': S(spec['name']), 'priority': I(0), 'recipeHandlerIO': S('IN'),
              'isDistinct': B(False), 'slotNames': L(0, [])})


# ---------------------------------------------------------------- hatches

# The hatches (DESIGN.md "Hatch rework", decided): one hatch per type, in the material its recipe needs; every hatch
# fits every casing position of every stage 4 to 7 machine. The Advanced Item Hatch and the High-Current Energy Hatch are
# the two exceptions (decided). Type -> material.
HATCHES = {'item': 'steel', 'fluid': 'steel', 'chemical': 'steel', 'heat': 'steel', 'energy': 'steel',
           'crude_fluid': 'riveted_iron', 'crude_chemical': 'riveted_iron',
           'advanced_item': 'aluminium', 'high_current_energy': 'titanium'}
ME_HATCHES = {'me_interface': 'aluminium', 'me_pattern_provider': 'aluminium', 'me_output': 'aluminium',
              'me_stocking_input': 'aluminium'}
# Fab Core's own hatches without a direction: circuits that make the machine faster (multiblock/Overclocking)
OTHER_HATCHES = {'overclocking': 'aluminium'}
HATCH_MATERIALS = ('riveted_iron', 'steel', 'aluminium', 'titanium')  # the casings of stages 4 to 7
# The kind of trait of a hatch type whose trait is another type's
TRAIT_KIND = {'crude_fluid': 'fluid', 'crude_chemical': 'chemical', 'advanced_item': 'item',
              'high_current_energy': 'energy'}
# Capacities (decided)
HATCH_TRAITS = {
    'item': {'slots': 1}, 'fluid': {'capacity': 4000}, 'chemical': {'capacity': 4000},
    'energy': {'capacity': 100000}, 'heat': {}, 'crude_fluid': {'capacity': 1000}, 'crude_chemical': {'capacity': 1000},
    'advanced_item': {'slots': 9},
    # like the plain one it holds ten ticks of what it takes at once, enough for the Orbital Anchor's steps of five
    'high_current_energy': {'capacity': 50000000, 'max_receive': 5000000},
    'me_interface': {}, 'me_pattern_provider': {}, 'me_output': {}, 'me_stocking_input': {},
}
# Hatches that need an optional mod for their trait (AE2 is a required dependency of Fab Core)
HATCH_MODS = {'chemical': 'mekanism', 'heat': 'mekanism', 'crude_chemical': 'mekanism'}


def hatch_name(kind, direction=None):
    """fabcore:<type>_<input|output>_hatch, or <me type>_hatch."""
    return '_'.join(p for p in (kind, direction, 'hatch') if p)


def hatch_variants():
    """(name, type, direction) of every hatch; direction None for the AE2 and the other hatches without one."""
    out = [(hatch_name(k, d), k, d) for k in HATCHES for d in ('input', 'output')]
    return out + [(hatch_name(k), k, None) for k in (*ME_HATCHES, *OTHER_HATCHES)]


def hatch_material(kind):
    return {**HATCHES, **ME_HATCHES, **OTHER_HATCHES}[kind]


def overclocking_trait():
    """One slot for circuits, which takes no part in recipes."""
    t = item_trait({'name': 'hatch', 'io': 'IN', 'slots': 1}, None)
    t['recipeHandlerIO'] = S('NONE')
    t['capabilityIO'] = io_sides('BOTH')
    t['itemFilterSettings'] = C({'enable': B(True), '_enable': B(True), 'matchComponent': B(False), 'isWhitelist': B(True),
                                 'filterItems': L(0, []), 'filterTags': L(8, [S('fabcore:overclocking_circuits')])})
    return t


def hatch_trait(kind, direction):
    if kind == 'overclocking':
        return overclocking_trait(), None
    trait = TRAIT_KIND.get(kind, kind)
    spec = dict(HATCH_TRAITS[kind], name='hatch', type=trait, io='IN' if direction != 'output' else 'OUT')
    if trait == 'energy' and direction == 'output':
        spec['max_receive'] = spec['capacity']
    return {'item': lambda s: item_trait(s, None), 'fluid': lambda s: fluid_trait(s, None), 'chemical': chemical_trait,
            'energy': energy_trait, 'heat': heat_trait, 'me_output': me_output_trait,
            'me_stocking_input': me_stocking_trait}.get(trait, me_trait)(spec), spec


# ---------------------------------------------------------------- generator

class Generator:
    TEMPLATES = None  # the templates of the last generator made, for trait functions called without them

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
            'part': tpl('part.sm'),
        }
        Generator.TEMPLATES = self.templates
        self.written = []

    def save(self, tag, *path):
        p = os.path.join(self.assets, *path)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        nbtio.save(p, tag)
        self.written.append(p)
        return p

    # predicates -------------------------------------------------------
    def predicate(self, block, machine, visible=False, connected=()):
        """Path of the predicate for a block (written if missing). Blocks of the structure are proxied while formed and
        drawn empty, so the model shows instead; the Create input stays a real part (type 'blocks', io IN).
        visible: the block stays in the world and is drawn while formed (from stage 4 on, no formed model). A block in
        `connected` is a casing with connected textures: Fab Core sets its block state formed=true while it is part of
        a formed structure, so the predicate takes both states."""
        if visible and isinstance(block, list):  # any state of any of the blocks
            ns, path = block[0].split(':')
            file = f'visible_{ns}_{path}_any.predicate.nbt'
            p = deep(self.templates['pred_blocks'])
            p['data']['blocks'] = L(8, [S(b) for b in block])
            p['data']['io'] = S('BOTH')
            p['data']['maxCount'] = I(-1)
            p['data']['proxyWhileFormed'] = C({'_enable': B(False)})
        elif visible and block != 'rotation':
            blocks = block if isinstance(block, tuple) else (block,)
            ns, path = blocks[0].split(':')
            file = f'visible_{ns}_{path}{"_variants" if len(blocks) > 1 else ""}.predicate.nbt'
            p = deep(self.templates['pred_states'])
            states = [C({'Name': S(b)}) for b in blocks]
            if block in connected:
                states.append(C({'Name': S(block), 'Properties': C({'formed': S('true')})}))
            p['data']['states'] = L(10, states)
            p['data']['proxyWhileFormed']['enable'] = B(False)
            p['data']['proxyWhileFormed']['_enable'] = B(False)
        elif block == 'rotation':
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

    def hatch_predicates(self, stage=None):
        """The predicates that let a casing position take a hatch: any hatch with a direction, and any hatch without one
        (in the file me_hatches: the AE2 hatches and the Overclocking Hatch), as many of each as the casings allow (decided). The same for every stage (stage is ignored). Hatches stay real blocks while formed (no proxy): they are
        parts with contents and a UI."""
        refs = []
        for file, names, max_count in (
                ('hatches.predicate.nbt', [n for n, k, d in hatch_variants() if d], -1),
                ('me_hatches.predicate.nbt', [n for n, k, d in hatch_variants() if not d], -1)):
            p = deep(self.templates['pred_blocks'])
            p['data']['blocks'] = L(8, [S(f'fabcore:{n}') for n in names])
            p['data']['io'] = S('BOTH')
            p['data']['maxCount'] = I(max_count)
            p['data']['proxyWhileFormed'] = C({'_enable': B(False)})
            p['data']['allowOpenUI'] = B(False)  # a click opens the hatch's own screen, not the machine's
            self.save(p, 'fabcore', 'mbd2', 'predicate', file)
            refs.append(resource('predicate', file))
        return refs

    def hatch(self, kind, direction=None):
        """The MBD2 part definition (.sm) of one hatch. Every trait is named 'hatch', so the contents stay when only the
        direction changes. The UI is the Clay Kiln's title and inventory; Fab Core adds the trait's UI and the direction
        buttons (multiblock/Hatches)."""
        name = hatch_name(kind, direction)
        sm = deep(self.templates['part'])
        d = sm['data']['definition']
        d['id'] = S(f'fabcore:{name}')
        root = d['stateMachine']['root']
        root['renderer'] = C({'_enable': B(True), 'value': C({
            'data': C({'modelLocation': S(f'fabcore:block/hatch/{name}')}), 'type': S('json_model')})})
        root['shape'] = C({'_enable': B(False)})
        ps = d['partSettings']
        ps['recipeModifiers'] = C({'recipeModifiers': C({'uid': I(0), 'payload': L(10, [])})}) \
            if 'recipeModifiers' in ps['recipeModifiers'].v else C({'uid': I(0), 'payload': L(10, [])})
        ps['canShare'] = B(kind != 'overclocking')  # its circuits serve one machine
        bp = d['blockProperties']
        bp['rotationState'] = S('NONE')
        bp['destroyTime'] = F(5.0)
        for k in ('place', 'step', 'break', 'hit', 'fall'):
            bp['blockSound'][f'{k}Sound'] = S(f'minecraft:block.metal.{k}')
        ms = d['machineSettings']
        ui = deep(self.templates['kiln']['data']['definition']['machineSettings']['uiTemplate'])
        ms['traitDefinitions'] = L(10, [hatch_trait(kind, direction)[0]])
        # Only the title and the player's inventory: Fab Core adds the trait's own UI (MBD2's createTraitUITemplate, so
        # energy, heat and AE2 get theirs too) and the direction buttons at runtime (multiblock/Hatches).
        root = ui['template']
        kept = [c for c in root['children'].v[1] if c['type'].v in ('label', 'inventory-slots')]
        for i, c in enumerate(kept):
            c['index'] = I(i)
        root['children'] = L(10, kept)
        for n in ui_nodes(ui):  # the title: the hatch's name
            if n['type'].v == 'label' and 'text' in n['data'].v and n['data']['text'].t == 10 \
                    and 'translate' in n['data']['text'].v:
                n['data']['text']['translate'] = S(f'block.fabcore.{name}')
        ms['uiTemplate'] = ui
        ms['hasUI'] = B(True)
        ms['dropMachineItem'] = B(True)
        # No MBD2 auto IO and no auto_io_panel: Fab Core's multiblock/HatchAutoIO moves and has its own tab.
        no_auto_io(d)
        return self.save(sm, 'mbd2', 'machine', f'{name}.sm')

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
        elif kind == 'item' and len(entry) > 4 and entry[4]:
            # a wafer of one type: Fab Core's ingredient fabcore:wafer, which matches only that type as an input and
            # gives it as an output (MBD2 makes outputs from getItems()). Not neoforge:components: MBD2 decodes the
            # recipes of a .rt without registry access, which that ingredient's item list needs, and drops it unseen.
            if set(entry[4]) != {'fabcore:wafer_type'}:
                raise ValueError(f'only fabcore:wafer_type is supported as a component: {entry}')
            c = C({'content': C({'type': S('fabcore:wafer'), 'item': S(ident),
                                 'wafer_type': S(entry[4]['fabcore:wafer_type']), 'count': I(amount)})})
        elif kind == 'item':  # '#c:dusts/sulfur' is an item tag (NeoForge SizedIngredient, flat form; not yet seen in game)
            c = C({'content': C({'tag' if ident.startswith('#') else 'item': S(ident.lstrip('#')), 'count': I(amount)})})
        elif kind == 'fluid':
            c = C({'content': C({'amount': I(amount), 'tag' if ident.startswith('#') else 'fluid': S(ident.lstrip('#'))})})
        else:
            raise ValueError(kind)
        if len(entry) > 3 and entry[3] is not None:
            c['chance'] = F(entry[3])
        return c

    def recipe(self, type_id, r):
        def side(entries, rotation=False):
            groups = {}
            for e in entries:
                if e == 'rotation':
                    continue
                key = RECIPE_CAPABILITIES.get(e[0], e[0])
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

    def recipe_slot(self, kind, prefix, i):
        """A slot of the recipe page that MBD2 fills with entry i of the recipe: its ID is @<capability>_<io>_<i>.
        A chemical tank is the fluid tank with LDLib2's chemical slot element; without it EMI shows no chemical."""
        if kind == 'item':
            n = deep(ui_find(self.templates['rt'], '@item_import_0'))
        else:
            n = deep(ui_find(self.templates['rt_fluid'], '@fluid_import_0'))
            if kind == 'chemical':
                n['type'] = S('chemical-slot')
        n['data']['id'] = S(f'@{RECIPE_CAPABILITIES[kind]}_{prefix}_{i}')
        return n

    def recipe_ui(self, rt, recipes):
        """Recipe page: as many item slots, fluid and chemical tanks as the largest recipe needs."""
        def count(kind, side):
            return max([sum(1 for e in r.get(side, []) if e != 'rotation' and e[0] == kind) for r in recipes] + [0])

        for tree in (rt['data']['recipe_type']['uiTemplate'], rt['data']['ui']):
            for side, prefix, holder in (('in', 'import', 'recipe_input'), ('out', 'export', 'recipe_output')):
                kids = [self.recipe_slot(kind, prefix, i) for kind in ('item', 'fluid', 'chemical')
                        for i in range(count(kind, side))]
                set_children(ui_find(tree, holder), kids)

    def recipe_type(self, name, recipes, fuel):
        rt = deep(self.templates['rt'])
        t = rt['data']['recipe_type']
        type_id = f'fabcore:{name}'
        t['registryName'] = S(type_id)
        t['builtinRecipes'] = C(dict(self.recipe(type_id, r) for r in recipes))
        if fuel:
            fuel_id = f"fabcore:{fuel['type']}" if isinstance(fuel, dict) else 'fabcore:charcoal_fuel'
            t['fuelRecipeConfig'] = C({'fuelRecipeTypes': L(8, [S(fuel_id)]), 'enable': B(True),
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
        # Empty: Fab Core's multiblock/TraitUIs puts MBD2's own energy bar (and the UI of any other trait without an
        # element) in here at runtime.
        set_children(ui_find(ui, 'trait_bar'), [])

    def pattern(self, data, m):
        """Puts the structure of a machine into the data of its .mb: pattern, blocks and repeated layers."""
        name = m['name']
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
        # {'stage': ..., 'casing': block, 'also': (block, ...)}: that casing, and the blocks in 'also', may be replaced
        # by a hatch of the stage
        hatches = m.get('hatches')
        for ch in chars:
            block = m['key'][ch]
            if block == 'air':
                # Not MBD2's built-in air: that reads the world instead of the snapshot of the structure check, which
                # runs on another thread, and the machine never forms by itself (MBD2 21.1.3, seen in a game test).
                block = 'minecraft:air'
            pred = ANY if block in ('C', 'any') else self.predicate(block, name, m.get('visible', False),
                                                                    m.get('connected', ()))
            preds = [pred]
            if block == 'any' and m.get('repeat'):
                preds.append(AIR)  # MBD2 21.1.3 does not track cells that are only 'any' (SKILL.md: Repeated aisles)
            if hatches and (block == hatches['casing'] or block in hatches.get('also', ())):
                preds += self.hatch_predicates(hatches['stage'])
            holders.append(C({'predicates': L(8, [S(p) for p in preds]), 'facing': S('north'),
                              'isController': B(block == 'C')}))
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
        repetitions = [1] * (2 * ys)
        if m.get('repeat'):
            y, least, most = m['repeat']
            repetitions[2 * y:2 * y + 2] = [least, most]
        data['aisle_repetitions'] = Tag(11, repetitions)

    def multiblock(self, m):
        name = m['name']
        mb = deep(self.templates['kiln'])
        data = mb['data']
        self.pattern(data, m)

        d = data['definition']
        d['id'] = S(f'fabcore:{name}')
        d['recipeLogicSettings']['recipeType'] = S(f'fabcore:{name}')
        keep_progress(d, m['traits'])
        set_controller_model(d, name)
        # states: base -> formed (renderer) -> working (light, fx) -> waiting; formed -> suspend
        base = d['stateMachine']['root']
        formed = base['children'].v[1][0]
        working = formed['children'].v[1][0]
        if m.get('visible'):  # the blocks stay visible: no formed model
            formed['renderer'] = C({'_enable': B(False)})
        else:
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
        if m.get('machine_sound'):  # the working sound, a sound event such as fabcore:machine.<name>
            working['machineSound'] = C({'volume': F(1.0), 'delay': I(0), 'loop': B(True),
                                         'sound': S(m['machine_sound']), '_enable': B(True),
                                         'soundSource': S('BLOCKS'), 'loopWithShuffle': B(False), 'pitch': F(1.0)})
        sound = m.get('sound', 'wood' if m.get('wood') else None)
        if sound:
            for k in ('place', 'step', 'break', 'hit', 'fall'):
                d['blockProperties']['blockSound'][f'{k}Sound'] = S(f'minecraft:block.{sound}.{k}')
        if m.get('box') and not m.get('visible'):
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
            fuel_trait = deep(self.templates['item_fuel'])
            if isinstance(m['fuel'], dict):
                fuel_trait['itemFilterSettings']['filterItems'] = L(10, [C({'count': I(1), 'id': S(i)})
                                                                        for i in m['fuel']['items']])
            specs.append(fuel_trait)
            traits.append({'type': 'item', 'name': 'fuel', 'io': 'IN'})
        ms = d['machineSettings']
        ms['traitDefinitions'] = L(10, specs)
        self.machine_ui(ms['uiTemplate'], traits, m.get('fuel'))
        set_ui_title(d, name)
        no_auto_io(d)  # a controller trades only through its hatches
        return self.save(mb, 'mbd2', 'multiblock', f'{name}.mb')

    def machine(self, m):
        """All files of one machine: multiblock, recipe type, Create input if any."""
        self.multiblock(m)
        self.recipe_type(m['name'], m['recipes'], m.get('fuel'))
        if 'rotation' in m:
            r = m['rotation']
            self.rotation_input(m['name'], r['torque'], r.get('max_rpm', 64), r.get('rotation_state', 'NON_Y_AXIS'))
