"""The stage 4 to 7 multiblocks of Fab Core, generated into the playground instance: definitions, recipe types,
predicates and renderers (mbd2gen.py), the Blockbench projects (stage4_5_models.py, stage6_7_models.py) and their
GeckoLib exports (geoexport.py), and the block names.

    python -I stage4_7_machines.py <instance> <fab-mods repository> [<machine>...]

Stage 4 is the steam stage (DESIGN.md): its machines run on steam from the Boiler (which burns solid fuel) or Compressed Air from the Blowing Engine, or need no energy at all. From stage 5 on every machine runs on electricity (an FE port). The traits (ports) are derived from the recipes: as many
item slots, fluid tanks and chemical tanks as the largest recipe needs. Everything here is a first proposal (DESIGN.md:
Open): recipes, durations, power, sizes. The power of a recipe follows its stage (docs/decisions/stages.md).
The structures are the shapes of machine_shapes.py; machines without one there are still solid boxes of the
stage's casing (hot furnaces partly of Refractory Bricks) with the controller in the middle of the front bottom row and any block inside. The blocks stay
visible when the machine is formed (DESIGN.md: way A), and the casings connect their textures.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
import machine_shapes  # noqa: E402
import ore_chain  # noqa: E402
import stage2_3_machines  # noqa: E402  (reuses its export of models and names)
import stage4_5_models  # noqa: E402
import stage6_7_models  # noqa: E402
import rubber_models  # noqa: E402
from mbd2gen import Generator  # noqa: E402

FTB = 'ftbmaterials'
COKE = f'{FTB}:coal_coke_gem'
SMOKE = 'fabcore:clay_kiln_smoke'
CASING = {4: 'fabcore:riveted_iron_casing', 5: 'fabcore:steel_casing', 6: 'fabcore:aluminium_casing',
          7: 'fabcore:titanium_casing'}
REFRACTORY = 'fabcore:refractory_bricks'
EXHAUST_PORT = 'fabcore:exhaust_port'


def box(w, h, d, refractory_below=0):
    """Pattern layers of a w x h x d box: 'X' casing, 'F' refractory bricks (the lowest `refractory_below` layers),
    '.' any block inside, 'C' the controller in the middle of the front bottom row."""
    layers = []
    for y in range(h):
        rows = []
        for z in range(d):
            row = ''
            for x in range(w):
                inside = 0 < x < w - 1 and 0 < y < h - 1 and 0 < z < d - 1
                if (x, y, z) == (w // 2, 0, 0):
                    row += 'C'
                elif inside:
                    row += '.'
                else:
                    row += 'F' if y < refractory_below else 'X'
            rows.append(row)
        layers.append(rows)
    return layers


def i(ident, n=1, chance=None):
    return ('item', ident, n) if chance is None else ('item', ident, n, chance)


def f(ident, mb):
    return ('fluid', ident, mb)


def g(ident, amount):
    return ('chemical', ident, amount)


def fe(per_tick, later=False):
    """`later`: a recipe of a later stage than its machine, see traits_for."""
    return ('energy', per_tick, later)


def traits_for(recipes):
    """Ports from the recipes: item slots, fluid and chemical tanks as the largest recipe needs, and an FE storage
    for 200 ticks of the hungriest recipe of the machine's own stage (at least 50 000 FE), but only 20 ticks of a recipe
    of a later stage: a machine of stage 5 must not swallow millions of FE while Jumbo Dynamos are all there is. The
    machines run up to 8 recipes at once (data/fabcore/repeated_columns), so an input tank holds 8 of each recipe."""
    def most(kind, side):
        return max([sum(1 for e in r.get(side, []) if e[0] == kind) for r in recipes] + [0])

    out = []
    if most('item', 'in'):
        out.append({'type': 'item', 'name': 'in', 'io': 'IN', 'slots': most('item', 'in')})
    if most('fluid', 'in'):
        capacity = max(8000, *[e[2] * 8 for r in recipes for e in r['in'] if e[0] == 'fluid'])
        out.append({'type': 'fluid', 'name': 'fluid_in', 'io': 'IN', 'tanks': most('fluid', 'in'), 'capacity': capacity})
    if most('chemical', 'in'):
        out.append({'type': 'chemical', 'name': 'gas_in', 'io': 'IN', 'tanks': most('chemical', 'in'),
                    'capacity': 16000})
    if most('item', 'out'):
        out.append({'type': 'item', 'name': 'out', 'io': 'OUT', 'slots': most('item', 'out')})
    if most('fluid', 'out'):
        out.append({'type': 'fluid', 'name': 'fluid_out', 'io': 'OUT', 'tanks': most('fluid', 'out'),
                    'capacity': 8000})
    if most('chemical', 'out'):
        out.append({'type': 'chemical', 'name': 'gas_out', 'io': 'OUT', 'tanks': most('chemical', 'out'),
                    'capacity': 16000})
    stores = [e[1] * (20 if e[2] else 200) for r in recipes for e in r['in'] if e[0] == 'energy']
    if stores:
        out.append({'type': 'energy', 'name': 'energy', 'io': 'IN', 'capacity': max(50000, *stores)})
    made = [e[1] for r in recipes for e in r['out'] if e[0] == 'energy']
    if made:
        capacity = max(50000, max(made) * 200)
        out.append({'type': 'energy', 'name': 'energy_out', 'io': 'OUT', 'capacity': capacity, 'max_receive': capacity})
    return out


def machine(name, title, stage, size, recipes, refractory_below=0, light=0, smoke=False, hatches_in_refractory=False,
            fuel=None, exhaust=False, layers=None, key=None, repeat=None, sound=None):
    """`hatches_in_refractory`: the Refractory Bricks take hatches too, for machines built of them alone. `fuel`: a
    fuel recipe type made in main() and the items it burns, see mbd2gen (`fuel`). `exhaust`: the machine makes fumes, so
    the middle of its top layer is an Exhaust Port (DESIGN.md: Exhaust); its smoke then comes from Fab Core (at the
    stacks, or around the machine), not from an effect of the machine. `layers`: a pattern of its own instead of the box,
    with further blocks in `key`. `repeat`: see mbd2gen. `sound`: the working sound, for a machine without one of its own
    name."""
    shaped = name in machine_shapes.SHAPES
    if shaped:
        layers, key = machine_shapes.SHAPES[name][1], machine_shapes.key(name)
        size = len(layers[0][0]), len(layers), len(layers[0])
    w, h, d = size
    layers = layers or box(w, h, d, refractory_below)
    if exhaust:
        row = layers[h - 1][d // 2]
        layers[h - 1][d // 2] = row[:w // 2] + 'E' + row[w // 2 + 1:]
        smoke = False
    m = dict(name=name, title=title, stage=stage, layers=layers,
             key={'X': CASING[stage], 'F': REFRACTORY, 'C': 'C', '.': 'any', 'E': EXHAUST_PORT, **(key or {})}, recipes=recipes,
             traits=traits_for(recipes), sound='metal', light=light,
             visible=True, connected=machine_shapes.connected(name) if shaped else (CASING[stage],),
             hatches={'stage': CASING[stage].split(':')[1].removesuffix('_casing'), 'casing': CASING[stage],
                      'also': (REFRACTORY,) if hatches_in_refractory else ()},
             box=((-(w // 2) - 0.5, -0.5, -0.5), (w // 2 + 1.5, h + 0.5, d + 0.5)))
    if fuel:
        m['fuel'] = fuel
    if repeat:
        m['repeat'] = repeat
    if sound:
        m['machine_sound'] = sound
    if smoke:
        m['fx'] = {'location': SMOKE, 'offset': (0, h - 0.4, (d - 1) / 2)}
    return m


AIR_ID = 'fabcore:compressed_air'


def STEAM(mb):  # noqa: N802
    return g('mekanism:steam', mb)


def AIR(mb):  # noqa: N802
    return f(AIR_ID, mb)


def r(rid, duration, ins, outs, priority=0):
    return {'id': rid, 'duration': duration, 'in': ins, 'out': outs, 'priority': priority}


def mould(shape):
    """A mould that stays in the machine."""
    return i(f'fabcore:{shape}_mould', 1, 0.0)


# metal: ingot, whether it is of a later stage than the Extrusion Press, whether FTB Materials has a blade of it
SHAPED = {'copper': ('minecraft:copper_ingot', False, True), 'bronze': (f'{FTB}:bronze_ingot', False, True),
          'iron': ('minecraft:iron_ingot', False, True), 'steel': (f'{FTB}:steel_ingot', False, False),
          'aluminum': (f'{FTB}:aluminum_ingot', False, True), 'titanium': (f'{FTB}:titanium_ingot', True, True)}


EARLY_METALS = [(m, SHAPED[m][0]) for m in ('copper', 'iron', 'bronze')]


def shaped_with_moulds():
    """Gears and blades of the Extrusion Press, for the same ingots as at the Metalworking Bench. With a mould in it the
    machine makes nothing without one (Fab Core's multiblock/Moulds), so the rods do not take the ingots."""
    out = []
    for metal, (ingot, later, blade) in SHAPED.items():
        power = fe(1024, True) if later else fe(128)
        out.append(r(f'{metal}_gear', 160, [i(ingot, 4), mould('gear'), power], [i(f'{FTB}:{metal}_gear')], priority=-1))
        if blade:
            out.append(r(f'{metal}_blade', 80, [i(ingot, 2), mould('blade'), power], [i(f'{FTB}:{metal}_blade')],
                         priority=-1))
    return out


# what the Boiler burns, in ticks with one middle layer (Fab Core burns it once for each: repeated_columns/boiler.json);
# coke burns twice as long as coal. One coal makes 16 000 mB of steam at any size
BOILER_FUEL = [('minecraft:coal', 800), ('minecraft:charcoal', 800), (COKE, 1600), ('minecraft:coal_block', 8000)]


def boiler_layers():
    """5 x 5 and hollow: two layers of Refractory Bricks for the firebox, a layer of casing, the middle layer that is built
    1 to 4 times, and the top. The inside must be empty: MBD2 takes the repeated layer as often as it fits, and would
    take the solid top for one more if its inside could be any block."""
    layers = box(5, 5, 5, 2)
    return [[row.replace('.', 'A') for row in layer] for layer in layers]


# every stage of weathering, waxed or not
COPPER = tuple(f'minecraft:{wax}{age}' for wax in ('', 'waxed_')
               for age in ('copper_block', 'exposed_copper', 'weathered_copper', 'oxidized_copper'))


def jumbo_layers():
    """7 x 3 x 3, long and low like Edison's: the steam engine at one end (west) and the field magnets, copper coils that
    lie along the machine, at the other, with an iron yoke behind them."""
    layers = box(7, 3, 3)
    return [layers[0]] + [[row[:3] + row[3:6].replace('X', 'K') + row[6] for row in layer] for layer in layers[1:]]

MACHINES = [
    # ------------------------------------------------------------ stage 4: steel
    machine('jaw_crusher', 'Jaw Crusher', 4, (3, 3, 3), [
        r('raw_iron', 100, [i('minecraft:raw_iron'), STEAM(50)], [i(f'{FTB}:iron_chunk'), i('fabcore:iron_ore_fines')]),
        r('sulfur_gem', 80, [i(f'{FTB}:sulfur_gem'), STEAM(50)], [i(f'{FTB}:sulfur_dust', 2)]),
        r('niter_gem', 80, [i(f'{FTB}:niter_gem'), STEAM(50)], [i(f'{FTB}:niter_dust', 2)]),  # for the NPK Fertilizer
        # the platinum route, step 1; its steps 3 to 6 are in platinum_route.py
        r('raw_platinum', 100, [i('#c:raw_materials/platinum'), STEAM(50)], [i(f'{FTB}:platinum_chunk')]),
        r('coal_coke', 80, [i(COKE), STEAM(50)], [i(f'{FTB}:coal_coke_dust')]),  # for the Sinter Plant
        *ore_chain.jaw_crusher(done=('iron',)),
        r('bauxite_ore', 100, [i('#c:ores/bauxite'), STEAM(50)], [i(f'{FTB}:bauxite_dust')]),
        # raw aluminium has no ore in the world, only Neo Vitae's meteors bring it
        r('raw_aluminum', 100, [i('#c:raw_materials/aluminum'), STEAM(50)], [i(f'{FTB}:bauxite_dust')]),
    ]),
    machine('sinter_plant', 'Sinter Plant', 4, (5, 2, 3), [
        r('iron_ore_fines', 200, [i('fabcore:iron_ore_fines', 4), i('fabcore:quicklime'), i(f'{FTB}:coal_coke_dust'),
                                  AIR(200)], [i('fabcore:iron_sinter', 3)]),
        # no furnace melts osmium: its grains are sintered together
        r('osmium_chunk', 200, [i(f'{FTB}:osmium_chunk', 2), i('fabcore:quicklime'), i(f'{FTB}:coal_coke_dust'),
                                AIR(200)], [i(f'{FTB}:osmium_ingot', 2)]),
        *ore_chain.sinter_plant(),
    ], light=10, exhaust=True),
    machine('coking_oven', 'Coking Oven', 4, (3, 4, 3), [
        # Carbon Black stands in for the coke oven gas until it is built (DESIGN.md: Rubber); the coal tar goes into the
        # Phenolic Board (Vulcanizer)
        r('coal', 300, [i('minecraft:coal')], [i(COKE), i('fabcore:carbon_black', 1, 0.25), f('fabcore:coal_tar', 100)]),
    ], refractory_below=4, light=12, exhaust=True, hatches_in_refractory=True),
    machine('blast_furnace', 'Blast Furnace', 4, (5, 7, 5), [
        r('iron_sinter', 300, [i('fabcore:iron_sinter', 2), i(COKE), i('fabcore:quicklime'), AIR(500)],
          [i('fabcore:pig_iron', 2), i('fabcore:slag')]),
        r('iron_chunk', 400, [i(f'{FTB}:iron_chunk', 2), i(COKE), i('fabcore:quicklime'), AIR(500)],
          [i('fabcore:pig_iron', 2), i('fabcore:slag')]),
    ], refractory_below=6, light=15, exhaust=True),
    # the gate of stage 4: steel the Bessemer way, air blown through pig iron (DESIGN.md: The steam stage)
    machine('bessemer_converter', 'Bessemer Converter', 4, (3, 4, 3), [
        r('pig_iron', 400, [i('fabcore:pig_iron', 4), AIR(2000)], [i(f'{FTB}:steel_ingot', 4), i('fabcore:slag')]),
    ], light=15, exhaust=True),
    machine('steam_hammer', 'Steam Hammer', 4, (3, 4, 2), [
        r('steel_plate', 100, [i(f'{FTB}:steel_ingot'), g('mekanism:steam', 250)], [i(f'{FTB}:steel_plate')]),
        r('iron_plate', 80, [i('minecraft:iron_ingot'), g('mekanism:steam', 250)], [i(f'{FTB}:iron_plate')]),
        r('aluminum_plate', 120, [i(f'{FTB}:aluminum_ingot'), g('mekanism:steam', 250)],
          [i(f'{FTB}:aluminum_plate')]),
        r('steel_beam', 160, [i(f'{FTB}:steel_plate', 2), g('mekanism:steam', 500)], [i('fabcore:steel_beam')]),
    ]),
    # turns steam into Compressed Air for the Sinter Plant, Blast Furnace and Bessemer Converter
    machine('blowing_engine', 'Blowing Engine', 4, (3, 4, 2), [
        r('steam', 20, [STEAM(100)], [f(AIR_ID, 200)]),
    ]),
    # burns solid fuel: the steam of the whole stage (DESIGN.md: Boiler)
    # one recipe for each middle layer at once (repeated_columns/boiler.json)
    machine('boiler', 'Boiler', 4, (5, 5, 5), [
        r('water', 1, [f('minecraft:water', 20)], [g('mekanism:steam', 20)]),  # 1 tick: steam comes out live, not in batches
    ], light=12, exhaust=True, layers=boiler_layers(), key={'A': 'air'}, repeat=(3, 1, 4),
        fuel={'type': 'boiler_fuel', 'items': [i for i, _ in BOILER_FUEL]}),
    # steam to electricity; up to 8 recipes at once (repeated_columns/jumbo_dynamo.json), so 40 mB/t at full load and
    # less power with less steam. All steam comes back as water; without a pipe for it Fab Core voids it
    # (machine_defaults/jumbo_dynamo.json)
    machine('jumbo_dynamo', 'Jumbo Dynamo', 4, (7, 3, 3), [
        r('steam', 1, [STEAM(5)], [f('minecraft:water', 5), fe(128)]),
    ], layers=jumbo_layers(), key={'K': COPPER}, sound='fabcore:machine.blowing_engine'),
    # the rubber of the steam stage: steam, no electricity (DESIGN.md: Rubber)
    machine('rubber_mixing_mill', 'Rubber Mixing Mill', 4, (3, 2, 2), [
        r('raw_rubber', 200, [i('fabcore:raw_rubber', 2), i('#c:dusts/sulfur'), i('fabcore:carbon_black'),
                              g('mekanism:steam', 250)], [i('fabcore:rubber_compound', 2)]),
    ]),
    machine('vulcanizer', 'Vulcanizer', 4, (3, 3, 3), [
        r('rubber_compound', 300, [i('fabcore:rubber_compound'), g('mekanism:steam', 500)],
          [i('fabcore:vulcanized_rubber')]),
        r('phenolic_board', 300, [i('#c:plates/copper', 3), i('minecraft:paper', 2), f('fabcore:coal_tar', 250),
                                  g('mekanism:steam', 500)],
          [i('fabcore:phenolic_board', 2)]),
    ]),
    # ------------------------------------------------------------ stage 5: aluminium
    machine('ball_mill', 'Ball Mill', 5, (5, 3, 3), [
        r('bauxite', 200, [i(f'{FTB}:bauxite_dust', 2), f('minecraft:water', 1000), fe(96)],
          [f('fabcore:bauxite_slurry', 1000)]),
        r('platinum_chunk', 160, [i(f'{FTB}:platinum_chunk'), f('minecraft:water', 250), fe(768, True)],  # step 2
          [i(f'{FTB}:platinum_dirty_dust', 2)]),
        # raw ore without the Jaw Crusher, at the same yield; iron loses the fines the Jaw Crusher gives
        r('raw_platinum', 240, [i('#c:raw_materials/platinum'), f('minecraft:water', 250), fe(768, True)],
          [i(f'{FTB}:platinum_dirty_dust', 2)]),
        *ore_chain.ball_mill(),
    ]),
    # hydrogen costs more electricity than Mekanism's Gas-Burning Generator gets back (80 FE per mB); the brine keeps
    # the ratio of Mekanism's Electrolytic Separator and feeds one Leaching Plant
    machine('electrolyzer', 'Electrolyzer', 5, (5, 3, 3), [
        r('water', 200, [f('minecraft:water', 500), fe(384)], [g('mekanism:hydrogen', 500), g('mekanism:oxygen', 250)]),
        r('brine', 200, [f('mekanism:brine', 2000), fe(256)], [g('mekanism:sodium', 200), g('mekanism:chlorine', 200)]),
    ]),
    # the ratios of Mekanism's Chemical Oxidizer, Infuser and Dissolution Chamber, with water instead of water vapour
    machine('chemical_reactor', 'Chemical Reactor', 5, (3, 5, 3), [
        r('hydrogen_chloride', 100, [g('mekanism:hydrogen', 500), g('mekanism:chlorine', 500), fe(128)],
          [g('mekanism:hydrogen_chloride', 500)]),
        r('sulfur_dioxide', 100, [i('#c:dusts/sulfur', 5), g('mekanism:oxygen', 500), fe(128)],
          [g('mekanism:sulfur_dioxide', 500)]),
        r('sulfuric_acid', 200, [g('mekanism:sulfur_dioxide', 500), g('mekanism:oxygen', 250),
                                 f('minecraft:water', 500), fe(256)], [g('mekanism:sulfuric_acid', 500)]),
        r('hydrofluoric_acid', 200, [i('#c:gems/fluorite'), g('mekanism:sulfuric_acid', 100), fe(256)],
          [g('mekanism:hydrofluoric_acid', 1000)]),
        # the fertilizers wait for the ammonia of stage 6
        r('ammonium_sulfate', 200, [g('fabcore:ammonia', 500), g('mekanism:sulfuric_acid', 250), fe(1024, True)],
          [i('fabcore:ammonium_sulfate', 4)]),
        r('npk_fertilizer', 200, [i('fabcore:ammonium_sulfate', 4), i('fabcore:phosphorus'), i('#c:dusts/niter', 2),
                                  fe(1024, True)], [i('fabcore:npk_fertilizer', 4)]),
    ]),
    machine('leaching_plant', 'Leaching Plant', 5, (3, 4, 3), [
        r('bauxite_slurry', 200, [f('fabcore:bauxite_slurry', 1000), g('mekanism:sodium', 200), fe(128)],
          [i('fabcore:alumina_hydrate', 2), i('fabcore:red_mud')]),
        r('brine', 160, [g('mekanism:brine', 1000), g('mekanism:hydrogen_chloride', 200), i('fabcore:quicklime'),
                         fe(96)], [i('fabcore:magnesium_chloride')]),
        # the same brine without Quicklime: tried after the Magnesium Chloride (MBD2 tries lower priorities first)
        r('boric_acid', 160, [g('mekanism:brine', 1000), g('mekanism:hydrogen_chloride', 200), fe(96)],
          [i('fabcore:boric_acid')], priority=1),
        # for the platinum route: the cresylic acid of the coal tar, washed out with lye, is the Frother of the
        # Flotation Cell; the ammonia of its gas liquor gives the Ammonium Chloride that precipitates the platinum
        r('frother', 160, [f('fabcore:coal_tar', 250), g('mekanism:sodium', 100), fe(768, True)],
          [f('fabcore:frother', 250)]),
        r('ammonium_chloride', 160, [f('fabcore:coal_tar', 250), g('mekanism:hydrogen_chloride', 200),
                                     fe(768, True)], [i('fabcore:ammonium_chloride')]),
        # platinum, step 8
        r('platinum_salt', 200, [f('fabcore:chloroplatinic_acid', 250), i('fabcore:ammonium_chloride'),
                                 fe(768, True)], [i('fabcore:platinum_salt')]),
        r('raw_uranium', 200, [i('#c:raw_materials/uranium'), g('mekanism:sulfuric_acid', 250), fe(768, True)],
          [i('mekanism:yellow_cake_uranium')]),
        *ore_chain.leaching_plant(),
    ]),
    machine('calciner', 'Calciner', 5, (3, 5, 3), [
        r('alumina_hydrate', 160, [i('fabcore:alumina_hydrate'), fe(128)], [i('fabcore:alumina')]),
        r('n_doped_plate', 200, [i('fabcore:metallurgical_silicon'), i('fabcore:phosphorus'), fe(1536, True)],
          [i('fabcore:n_doped_plate', 2)]),
        r('p_doped_plate', 200, [i('fabcore:metallurgical_silicon'), i('fabcore:boron'), fe(1536, True)],
          [i('fabcore:p_doped_plate', 2)]),
        r('ceramic_board', 200, [i('fabcore:alumina', 2), i('#c:plates/copper'), fe(1536, True)],
          [i('fabcore:ceramic_board', 2)]),
        # platinum, step 9: the chlorine goes back to step 7
        r('platinum_salt', 200, [i('fabcore:platinum_salt'), fe(1024, True)],
          [i('fabcore:platinum_sponge'), g('mekanism:chlorine', 100)]),
        # graphite for the anodes of the Electrolytic Cell, so it must not need anything that comes after it
        r('graphite', 200, [i(f'{FTB}:coal_coke_dust', 2), fe(192)], [i(f'{FTB}:graphite_ingot')]),
        # what the Lime Kiln and the Coking Oven make, faster; no tar and no Carbon Black, so the Coking Oven stays useful
        r('quicklime', 100, [i('minecraft:calcite'), fe(128)], [i('fabcore:quicklime', 2)]),
        r('coal', 150, [i('minecraft:coal'), fe(192)], [i(COKE)]),
    ], refractory_below=2, light=12),
    machine('electrolytic_cell', 'Electrolytic Cell', 5, (5, 3, 3), [
        r('alumina', 200, [i('fabcore:alumina', 2), i(f'{FTB}:graphite_ingot'), fe(512)],
          [i(f'{FTB}:aluminum_ingot', 2)]),
        r('magnesium_chloride', 160, [i('fabcore:magnesium_chloride'), fe(384)],
          [i('fabcore:magnesium_ingot'), g('mekanism:chlorine', 500)]),
        # the copper of the platinum route (Pressure Leach Vessel), the acid goes back to its step 6
        r('copper_sulfate', 200, [f('fabcore:copper_sulfate', 1000), fe(2048, True)],
          [i('minecraft:copper_ingot'), g('mekanism:sulfuric_acid', 250)]),
        *ore_chain.electrolytic_cell(),
    ], light=10),
    machine('extrusion_press', 'Extrusion Press', 5, (5, 3, 2), [
        # the profile takes a block, so it does not compete with the rod for the ingot (MBD2 runs the first match)
        r('aluminium_profile', 600, [i(f'{FTB}:aluminum_block'), fe(128)], [i('fabcore:aluminium_profile', 18)]),
        r('iron_rod', 60, [i('minecraft:iron_ingot'), fe(128)], [i(f'{FTB}:iron_rod', 2)]),
        r('steel_rod', 80, [i(f'{FTB}:steel_ingot'), fe(128)], [i(f'{FTB}:steel_rod', 2)]),
        r('aluminum_rod', 60, [i(f'{FTB}:aluminum_ingot'), fe(128)], [i(f'{FTB}:aluminum_rod', 2)]),
        r('titanium_rod', 120, [i(f'{FTB}:titanium_ingot'), fe(1024, True)], [i(f'{FTB}:titanium_rod', 2)]),
        r('copper_rod', 60, [i('minecraft:copper_ingot'), fe(128)], [i(f'{FTB}:copper_rod', 2)]),
        r('bronze_rod', 60, [i(f'{FTB}:bronze_ingot'), fe(128)], [i(f'{FTB}:bronze_rod', 2)]),
        *shaped_with_moulds(),
    ]),
    machine('cable_coater', 'Cable Coater', 5, (5, 2, 2), [
        r('copper_wire', 100, [i(f'{FTB}:copper_wire', 4), i('fabcore:vulcanized_rubber'), fe(64)],
          [i('fabcore:insulated_copper_wire', 4)]),
    ]),
    # ------------------------------------------------------------ stage 6: titanium alloys
    machine('magnet_separator', 'Magnet Separator', 6, (3, 3, 3), [
        r('sand', 80, [i('minecraft:sand'), fe(512)], [i('fabcore:ilmenite_sand', 1, 0.25)]),
    ]),
    machine('slag_furnace', 'Slag Furnace', 6, (3, 4, 3), [
        r('ilmenite_sand', 240, [i('fabcore:ilmenite_sand', 2), i(COKE), fe(3072)],
          [i('fabcore:titanium_slag'), i('fabcore:pig_iron', 1, 0.5)]),
        r('titanium_raw_ore', 240, [i(f'{FTB}:titanium_raw_ore'), i(COKE), fe(3072)], [i('fabcore:titanium_slag', 2)]),
    ], refractory_below=2, light=15),
    machine('chlorinator', 'Chlorinator', 6, (3, 4, 3), [
        r('titanium_slag', 200, [i('fabcore:titanium_slag'), i(COKE), g('mekanism:chlorine', 500), fe(1536)],
          [f('fabcore:titanium_tetrachloride', 500)]),
        # platinum, step 7
        r('pgm_residue', 300, [i('fabcore:pgm_residue'), g('mekanism:hydrogen_chloride', 200),
                               g('mekanism:chlorine', 200), fe(2048)],
          [f('fabcore:chloroplatinic_acid', 250), i(f'{FTB}:osmium_chunk', 1, 0.1)]),
    ]),
    # one Air Separator makes the argon of one Kroll Reactor
    machine('air_separator', 'Air Separator', 6, (3, 7, 3), [
        # the machine voids gas that does not fit (machine_defaults), so nobody has to use the nitrogen
        r('compressed_air', 200, [AIR(1000), fe(2048)],
          [g('fabcore:nitrogen', 750), g('mekanism:oxygen', 200), g('fabcore:argon', 50)]),
    ]),
    # three Electrolyzers make the hydrogen of one Haber-Bosch Converter, one Air Separator more than its nitrogen
    machine('haber_bosch_converter', 'Haber-Bosch Converter', 6, (3, 6, 3), [
        r('ammonia', 200, [g('fabcore:nitrogen', 500), g('mekanism:hydrogen', 1500), fe(4096)],
          [g('fabcore:ammonia', 1000)]),
    ]),
    # the kerosene and gasoline of the one-block refinery, or the naphtha of the refinery line, which gives more. Kerosene
    # and gasoline give less ethene than they are worth as fuel (Mekanism's Gas-Burning Generator gets 11 280 FE out of
    # 1 mB); naphtha is worth about as much as the gasoline the refinery line makes of it
    machine('steam_cracker', 'Steam Cracker', 6, (5, 5, 3), [
        r('naphtha', 300, [f('#c:naphtha', 1000), STEAM(500), fe(2048)], [g('mekanism:ethene', 500)]),
        r('gasoline', 300, [f('#c:gasoline', 1000), STEAM(500), fe(2048)], [g('mekanism:ethene', 350)]),
        r('kerosene', 300, [f('#c:kerosene', 1000), STEAM(500), fe(2048)], [g('mekanism:ethene', 250)]),
    ], refractory_below=2, light=12, exhaust=True),
    machine('kroll_reactor', 'Kroll Reactor', 6, (3, 4, 3), [
        r('titanium_tetrachloride', 400, [f('fabcore:titanium_tetrachloride', 500), i('fabcore:magnesium_ingot', 2),
                                          g('fabcore:argon', 100), fe(2048)],
          [i('fabcore:titanium_sponge'), i('fabcore:magnesium_chloride', 2)]),
        # the Ames process: a closed vessel without argon; the magnesium is lost in the slag
        r('yellow_cake_uranium', 400, [i('mekanism:yellow_cake_uranium'), i('fabcore:magnesium_ingot', 2), fe(2048)],
          [i(f'{FTB}:uranium_ingot')]),
    ], light=8),
    machine('vacuum_remelter', 'Vacuum Remelter', 6, (3, 5, 3), [
        r('titanium_sponge', 300, [i('fabcore:titanium_sponge', 2), fe(4096)], [i(f'{FTB}:titanium_ingot')]),
        r('platinum_sponge', 300, [i('fabcore:platinum_sponge', 2), fe(4096)], [i(f'{FTB}:platinum_ingot')]),  # step 10
    ], light=12),
    machine('rolling_mill', 'Rolling Mill', 6, (5, 3, 2), [
        r('steel_plate', 80, [i(f'{FTB}:steel_ingot'), fe(1024)], [i(f'{FTB}:steel_plate')]),
        r('aluminum_plate', 60, [i(f'{FTB}:aluminum_ingot'), fe(1024)], [i(f'{FTB}:aluminum_plate')]),
        r('titanium_plate', 120, [i(f'{FTB}:titanium_ingot'), fe(1024)], [i(f'{FTB}:titanium_plate')]),
        r('steel_wire', 80, [i(f'{FTB}:steel_rod'), fe(768)], [i(f'{FTB}:steel_wire', 2)]),
        r('aluminum_wire', 60, [i(f'{FTB}:aluminum_rod'), fe(768)], [i(f'{FTB}:aluminum_wire', 2)]),
        r('titanium_wire', 120, [i(f'{FTB}:titanium_rod'), fe(768)], [i(f'{FTB}:titanium_wire', 2)]),
        # the metals of the stages before
        *(r(f'{m}_plate', 60, [i(ingot), fe(1024)], [i(f'{FTB}:{m}_plate')]) for m, ingot in EARLY_METALS),
        *(r(f'{m}_wire', 60, [i(f'{FTB}:{m}_rod'), fe(768)], [i(f'{FTB}:{m}_wire', 2)]) for m, _ in EARLY_METALS),
        r('steel_beam', 100, [i(f'{FTB}:steel_plate', 2), fe(1024)], [i('fabcore:steel_beam')]),
    ]),
    # synthetic rubber from ethene, which adds to the Rubber Dandelion late (DESIGN.md: Rubber)
    machine('polymerization_reactor', 'Polymerization Reactor', 6, (3, 4, 3), [
        r('ethene', 200, [g('mekanism:ethene', 500), fe(2048)], [i('fabcore:raw_rubber', 2)]),
    ]),
    # silicon starts in stage 6 (DESIGN.md: Technical components)
    machine('arc_furnace', 'Arc Furnace', 6, (3, 4, 3), [
        r('quartz', 200, [i('minecraft:quartz', 2), i(COKE), fe(8192)], [i('fabcore:metallurgical_silicon')]),
        # bone meal first: the silicon recipe would take its quartz and coke too
        r('phosphorus', 200, [i('minecraft:bone_meal', 4), i('minecraft:quartz'), i(COKE), fe(8192)],
          [i('fabcore:phosphorus', 2)], priority=-1),
        r('boric_acid', 200, [i('fabcore:boric_acid', 2), i(COKE), fe(8192)], [i('fabcore:boron')]),
        # metals without an ore in the world (essences, bees, meteors)
        *(r(f'raw_{m}', 200, [i(f'#c:raw_materials/{m}'), i(COKE), fe(8192)], [i(f'{FTB}:{m}_ingot')])
          for m in ('nickel', 'silver', 'antimony', 'tungsten', 'iridium')),
        *ore_chain.arc_furnace(),
        # steel without pig iron, and bronze without the Crucible Furnace, at the same yield
        r('steel', 200, [i('minecraft:iron_ingot', 4), i(COKE), fe(8192)], [i(f'{FTB}:steel_ingot', 4)]),
        r('bronze', 200, [i('minecraft:copper_ingot', 3), i(f'{FTB}:tin_ingot'), fe(8192)],
          [i(f'{FTB}:bronze_ingot', 4)]),
    ], refractory_below=2, light=15, exhaust=True),
    # ------------------------------------------------------------ stage 7: composites and chips
    machine('carbon_oven', 'Carbon Oven', 7, (5, 3, 3), [
        r('precursor_fibre', 200, [i('fabcore:precursor_fibre'), g('fabcore:argon', 50), fe(8192)],
          [i('fabcore:carbon_fibre')]),
    ], light=10),
    machine('resin_reactor', 'Resin Reactor', 7, (3, 4, 3), [
        r('epoxy_resin', 160, [g('mekanism:ethene', 200), g('mekanism:oxygen', 100), fe(4096)],
          [f('fabcore:epoxy_resin', 250)]),
        r('precursor_fibre', 120, [g('mekanism:ethene', 200), i('minecraft:string'), fe(3072)],
          [i('fabcore:precursor_fibre', 2)]),
        # SU-8, the epoxy photoresist; glowstone stands in for the light-sensitive compound
        r('photoresist', 100, [f('fabcore:epoxy_resin', 100), i('minecraft:glowstone_dust'), fe(4096)],
          [f('fabcore:photoresist', 100)]),
    ]),
    machine('siemens_reactor', 'Siemens Reactor', 7, (3, 5, 3), [
        r('metallurgical_silicon', 300, [i('fabcore:metallurgical_silicon'), g('mekanism:hydrogen_chloride', 300),
                                         g('mekanism:hydrogen', 200), fe(16384)], [i('fabcore:polysilicon')]),
    ], light=12),
    machine('crystal_puller', 'Crystal Puller', 7, (3, 5, 3), [
        r('polysilicon', 600, [i('fabcore:polysilicon', 4), g('fabcore:argon', 100), fe(16384)],
          [i('fabcore:silicon_boule')]),
    ], light=10),
    machine('autoclave', 'Autoclave', 7, (5, 3, 3), [
        # the copper foil decides: with it the board, without it the composite (MBD2 tries lower priorities first)
        r('epoxy_board', 200, [i('fabcore:carbon_fibre', 2), i('#c:plates/copper', 4), f('fabcore:epoxy_resin', 100),
                               fe(8192)], [i('fabcore:epoxy_board', 2)]),
        r('carbon_composite', 400, [i('fabcore:carbon_fibre', 4), f('fabcore:epoxy_resin', 250), fe(8192)],
          [i('fabcore:carbon_composite')], priority=1),
        # the work of the Vulcanizer, heated with electricity instead of steam
        r('rubber_compound', 60, [i('fabcore:rubber_compound'), fe(4096)], [i('fabcore:vulcanized_rubber')]),
        r('phenolic_board', 60, [i('#c:plates/copper', 3), i('minecraft:paper', 2), f('fabcore:coal_tar', 250), fe(4096)],
          [i('fabcore:phenolic_board', 2)]),
    ]),
]

# from stage 4 on the blocks stay visible, so the models below are not shown in the game; newer machines have none
NO_MODEL = {'jumbo_dynamo', 'air_separator', 'electrolyzer', 'chemical_reactor', 'haber_bosch_converter',
            'steam_cracker'}
MODELS = {**stage4_5_models.MACHINES, **stage6_7_models.MACHINES, **rubber_models.MACHINES}


def main(instance, repo, only):
    gen = Generator(instance)
    assert set(MODELS) == {m['name'] for m in MACHINES} - NO_MODEL, set(MODELS) ^ {m['name'] for m in MACHINES}
    selected = [m for m in MACHINES if not only or m['name'] in only]
    if any(m.get('fuel') for m in selected):
        gen.fuel_type('boiler_fuel', BOILER_FUEL)
    stage2_3_machines.build(gen, instance, repo, selected, MODELS)


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2], sys.argv[3:])
