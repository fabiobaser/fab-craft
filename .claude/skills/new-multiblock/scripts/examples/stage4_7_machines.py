"""The stage 4 to 7 multiblocks of Fab Core, generated into the playground instance: definitions, recipe types,
predicates and renderers (mbd2gen.py), the Blockbench projects (stage4_5_models.py, stage6_7_models.py) and their
GeckoLib exports (geoexport.py), and the block names.

    python -I stage4_7_machines.py <instance> <fab-mods repository> [<machine>...]

Every machine runs on electricity (an FE port), see DESIGN.md. The traits (ports) are derived from the recipes: as many
item slots, fluid tanks and chemical tanks as the largest recipe needs. Everything here is a first proposal (DESIGN.md:
Open): recipes, durations, power, sizes. The structures are solid boxes of the stage's casing (hot furnaces partly of
Refractory Bricks) with the controller in the middle of the front bottom row and any block inside.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, '..'))
sys.path.insert(0, HERE)
import stage2_3_machines  # noqa: E402  (reuses its export of models and names)
import stage4_5_models  # noqa: E402
import stage6_7_models  # noqa: E402
from mbd2gen import Generator  # noqa: E402

FTB = 'ftbmaterials'
COKE = f'{FTB}:coal_coke_gem'
SMOKE = 'fabcore:clay_kiln_smoke'
CASING = {4: 'fabcore:riveted_iron_casing', 5: 'fabcore:steel_casing', 6: 'fabcore:aluminium_casing',
          7: 'fabcore:titanium_casing'}
REFRACTORY = 'fabcore:refractory_bricks'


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


def fe(per_tick):
    return ('energy', per_tick)


def traits_for(recipes):
    """Ports from the recipes: item slots, fluid and chemical tanks as the largest recipe needs, and an FE storage
    for 200 ticks of the hungriest recipe (at least 50 000 FE)."""
    def most(kind, side):
        return max([sum(1 for e in r.get(side, []) if e[0] == kind) for r in recipes] + [0])

    out = []
    if most('item', 'in'):
        out.append({'type': 'item', 'name': 'in', 'io': 'IN', 'slots': most('item', 'in')})
    if most('fluid', 'in'):
        out.append({'type': 'fluid', 'name': 'fluid_in', 'io': 'IN', 'tanks': most('fluid', 'in'), 'capacity': 8000})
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
    peak = max(e[1] for r in recipes for e in r['in'] if e[0] == 'energy')
    out.append({'type': 'energy', 'name': 'energy', 'io': 'IN', 'capacity': max(50000, peak * 200)})
    return out


def machine(name, title, stage, size, recipes, refractory_below=0, light=0, smoke=False):
    w, h, d = size
    m = dict(name=name, title=title, stage=stage, layers=box(w, h, d, refractory_below),
             key={'X': CASING[stage], 'F': REFRACTORY, 'C': 'C', '.': 'any'}, recipes=recipes,
             traits=traits_for(recipes), sound='metal', light=light,
             box=((-(w // 2) - 0.5, -0.5, -0.5), (w // 2 + 1.5, h + 0.5, d + 0.5)))
    if smoke:
        m['fx'] = {'location': SMOKE, 'offset': (0, h - 0.4, (d - 1) / 2)}
    return m


def r(rid, duration, ins, outs, priority=0):
    return {'id': rid, 'duration': duration, 'in': ins, 'out': outs, 'priority': priority}


MACHINES = [
    # ------------------------------------------------------------ stage 4: steel
    machine('jaw_crusher', 'Jaw Crusher', 4, (3, 3, 3), [
        r('raw_iron', 100, [i('minecraft:raw_iron'), fe(32)], [i(f'{FTB}:iron_chunk'), i('fabcore:iron_ore_fines')]),
    ]),
    machine('sinter_plant', 'Sinter Plant', 4, (5, 2, 3), [
        r('iron_ore_fines', 200, [i('fabcore:iron_ore_fines', 4), i('fabcore:quicklime'), i(f'{FTB}:coal_coke_dust'),
                                  fe(64)], [i('fabcore:iron_sinter', 3)]),
    ], light=10, smoke=True),
    machine('coking_oven', 'Coking Oven', 4, (3, 4, 3), [
        r('coal', 300, [i('minecraft:coal'), fe(32)], [i(COKE)]),
    ], refractory_below=4, light=12, smoke=True),
    machine('blast_furnace', 'Blast Furnace', 4, (5, 7, 5), [
        r('iron_sinter', 300, [i('fabcore:iron_sinter', 2), i(COKE), i('fabcore:quicklime'), fe(128)],
          [i('fabcore:pig_iron', 2), i('fabcore:slag')]),
        r('iron_chunk', 400, [i(f'{FTB}:iron_chunk', 2), i(COKE), i('fabcore:quicklime'), fe(128)],
          [i('fabcore:pig_iron', 2), i('fabcore:slag')]),
    ], refractory_below=6, light=15, smoke=True),
    machine('converter', 'Converter', 4, (3, 4, 3), [
        r('pig_iron', 400, [i('fabcore:pig_iron', 4), g('mekanism:oxygen', 1000), fe(256)],
          [i(f'{FTB}:steel_ingot', 4), i('fabcore:slag')]),
    ], light=15, smoke=True),
    machine('steam_hammer', 'Steam Hammer', 4, (3, 4, 2), [
        r('steel_plate', 100, [i(f'{FTB}:steel_ingot'), g('mekanism:steam', 250), fe(64)], [i(f'{FTB}:steel_plate')]),
        r('iron_plate', 80, [i('minecraft:iron_ingot'), g('mekanism:steam', 250), fe(64)], [i(f'{FTB}:iron_plate')]),
        r('steel_beam', 160, [i(f'{FTB}:steel_plate', 2), g('mekanism:steam', 500), fe(64)], [i('fabcore:steel_beam')]),
    ]),
    # ------------------------------------------------------------ stage 5: aluminium
    machine('ball_mill', 'Ball Mill', 5, (5, 3, 3), [
        r('bauxite', 200, [i(f'{FTB}:bauxite_dust', 2), f('minecraft:water', 1000), fe(96)],
          [f('fabcore:bauxite_slurry', 1000)]),
    ]),
    machine('leaching_plant', 'Leaching Plant', 5, (3, 4, 3), [
        r('bauxite_slurry', 200, [f('fabcore:bauxite_slurry', 1000), g('mekanism:sodium', 200), fe(128)],
          [i('fabcore:alumina_hydrate', 2), i('fabcore:red_mud')]),
        r('brine', 160, [g('mekanism:brine', 1000), g('mekanism:hydrogen_chloride', 200), i('fabcore:quicklime'),
                         fe(96)], [i('fabcore:magnesium_chloride')]),
    ]),
    machine('calciner', 'Calciner', 5, (3, 5, 3), [
        r('alumina_hydrate', 160, [i('fabcore:alumina_hydrate'), fe(128)], [i('fabcore:alumina')]),
    ], refractory_below=2, light=12),
    machine('electrolytic_cell', 'Electrolytic Cell', 5, (5, 3, 3), [
        r('alumina', 200, [i('fabcore:alumina', 2), i(f'{FTB}:graphite_ingot'), fe(512)],
          [i(f'{FTB}:aluminum_ingot', 2)]),
        r('magnesium_chloride', 160, [i('fabcore:magnesium_chloride'), fe(384)],
          [i('fabcore:magnesium_ingot'), g('mekanism:chlorine', 500)]),
    ], light=10),
    machine('extrusion_press', 'Extrusion Press', 5, (5, 3, 2), [
        r('aluminium_profile', 120, [i(f'{FTB}:aluminum_ingot'), fe(128)], [i('fabcore:aluminium_profile', 2)]),
    ]),
    # ------------------------------------------------------------ stage 6: titanium alloys
    machine('magnet_separator', 'Magnet Separator', 6, (3, 3, 3), [
        r('sand', 80, [i('minecraft:sand'), fe(64)], [i('fabcore:ilmenite_sand', 1, 0.25)]),
    ]),
    machine('slag_furnace', 'Slag Furnace', 6, (3, 4, 3), [
        r('ilmenite_sand', 240, [i('fabcore:ilmenite_sand', 2), i(COKE), fe(384)],
          [i('fabcore:titanium_slag'), i('fabcore:pig_iron', 1, 0.5)]),
        r('titanium_raw_ore', 240, [i(f'{FTB}:titanium_raw_ore'), i(COKE), fe(384)], [i('fabcore:titanium_slag', 2)]),
    ], refractory_below=2, light=15),
    machine('chlorinator', 'Chlorinator', 6, (3, 4, 3), [
        r('titanium_slag', 200, [i('fabcore:titanium_slag'), i(COKE), g('mekanism:chlorine', 500), fe(192)],
          [f('fabcore:titanium_tetrachloride', 500)]),
    ]),
    machine('kroll_reactor', 'Kroll Reactor', 6, (3, 4, 3), [
        r('titanium_tetrachloride', 400, [f('fabcore:titanium_tetrachloride', 500), i('fabcore:magnesium_ingot', 2),
                                          g('fabcore:argon', 100), fe(256)],
          [i('fabcore:titanium_sponge'), i('fabcore:magnesium_chloride', 2)]),
    ], light=8),
    machine('vacuum_remelter', 'Vacuum Remelter', 6, (3, 5, 3), [
        r('titanium_sponge', 300, [i('fabcore:titanium_sponge', 2), fe(512)], [i(f'{FTB}:titanium_ingot')]),
    ], light=12),
    machine('rolling_mill', 'Rolling Mill', 6, (5, 3, 2), [
        r('steel_plate', 80, [i(f'{FTB}:steel_ingot'), fe(128)], [i(f'{FTB}:steel_plate')]),
        r('aluminum_plate', 60, [i(f'{FTB}:aluminum_ingot'), fe(128)], [i(f'{FTB}:aluminum_plate')]),
        r('titanium_plate', 120, [i(f'{FTB}:titanium_ingot'), fe(128)], [i(f'{FTB}:titanium_plate')]),
        r('steel_wire', 80, [i(f'{FTB}:steel_rod'), fe(96)], [i(f'{FTB}:steel_wire', 2)]),
        r('aluminum_wire', 60, [i(f'{FTB}:aluminum_rod'), fe(96)], [i(f'{FTB}:aluminum_wire', 2)]),
        r('titanium_wire', 120, [i(f'{FTB}:titanium_rod'), fe(96)], [i(f'{FTB}:titanium_wire', 2)]),
    ]),
    # ------------------------------------------------------------ stage 7: composites and chips
    machine('arc_furnace', 'Arc Furnace', 7, (3, 4, 3), [
        r('quartz', 200, [i('minecraft:quartz', 2), i(COKE), fe(1024)], [i('fabcore:metallurgical_silicon')]),
    ], refractory_below=2, light=15, smoke=True),
    machine('carbon_oven', 'Carbon Oven', 7, (5, 3, 3), [
        r('precursor_fibre', 200, [i('fabcore:precursor_fibre'), g('fabcore:argon', 50), fe(256)],
          [i('fabcore:carbon_fibre')]),
    ], light=10),
    machine('resin_reactor', 'Resin Reactor', 7, (3, 4, 3), [
        r('epoxy_resin', 160, [g('mekanism:ethene', 200), g('mekanism:oxygen', 100), fe(128)],
          [f('fabcore:epoxy_resin', 250)]),
        r('precursor_fibre', 120, [g('mekanism:ethene', 200), i('minecraft:string'), fe(96)],
          [i('fabcore:precursor_fibre', 2)]),
    ]),
    machine('siemens_reactor', 'Siemens Reactor', 7, (3, 5, 3), [
        r('metallurgical_silicon', 300, [i('fabcore:metallurgical_silicon'), g('mekanism:hydrogen_chloride', 300),
                                         g('mekanism:hydrogen', 200), fe(512)], [i('fabcore:polysilicon')]),
    ], light=12),
    machine('crystal_puller', 'Crystal Puller', 7, (3, 5, 3), [
        r('polysilicon', 600, [i('fabcore:polysilicon', 4), g('fabcore:argon', 100), fe(512)],
          [i('fabcore:silicon_boule')]),
    ], light=10),
    machine('autoclave', 'Autoclave', 7, (5, 3, 3), [
        r('carbon_composite', 400, [i('fabcore:carbon_fibre', 4), f('fabcore:epoxy_resin', 250), fe(256)],
          [i('fabcore:carbon_composite')]),
    ]),
]

MODELS = {**stage4_5_models.MACHINES, **stage6_7_models.MACHINES}


def main(instance, repo, only):
    gen = Generator(instance)
    assert sorted(MODELS) == sorted(m['name'] for m in MACHINES), set(MODELS) ^ {m['name'] for m in MACHINES}
    selected = [m for m in MACHINES if not only or m['name'] in only]
    stage2_3_machines.build(gen, instance, repo, selected, MODELS)


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2], sys.argv[3:])
