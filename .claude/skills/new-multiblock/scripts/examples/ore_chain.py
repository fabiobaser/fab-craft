"""The ore multiplication (docs/decisions/ore-routes.md): eight metals run through machines that exist, for 1, 2 or 5
ingots per raw ore. This file holds the metals and the recipes; stage2_3_machines.py, stage4_7_machines.py,
platinum_route.py and editor_recipes.py add them to their machines.

    raw ore -> chunk (Jaw Crusher) -> 2 dirty dust (Ball Mill)
    x2: dirty dust -> dust (Washing Trommel), or 2 dirty dust -> 2 clumps and by-products (Flotation Cell)
        dust or clump -> ingot in the metal's own furnace
    x5: 2 clumps -> 5 shards (Pressure Leach Vessel) -> 5 crystals (Leaching Plant) -> 5 ingots (Electrolytic Cell)

The shards are made of clumps and not of dust: other mods grind ingots to dust, which would be a loop.

As a script it writes the changed machines into an instance: the recipe types, the FE storages, and the Flotation Cell
and the Extrusion Press anew because the one has a third output slot and the other a slot for moulds. Close Minecraft first; running it again changes nothing.

    python -I ore_chain.py <instance or run dir>...
"""
import os
import sys

FTB = 'ftbmaterials'
WATER = 'minecraft:water'

# metal: raw ore, ingot, by-product metal and its chance, by-product mineral and its chance (both for one raw ore)
METALS = {
    'iron': ('minecraft:raw_iron', 'minecraft:iron_ingot', ('nickel', 0.2), ('minecraft:quartz', 0.1)),
    'copper': ('minecraft:raw_copper', 'minecraft:copper_ingot', ('gold', 0.1), ('minecraft:lapis_lazuli', 0.1)),
    'gold': ('minecraft:raw_gold', 'minecraft:gold_ingot', ('silver', 0.2), ('minecraft:quartz', 0.2)),
    'tin': ('#c:raw_materials/tin', f'{FTB}:tin_ingot', ('tungsten', 0.1), ('minecraft:emerald', 0.03)),
    'zinc': ('#c:raw_materials/zinc', f'{FTB}:zinc_ingot', ('lead', 0.2), (f'{FTB}:sulfur_gem', 0.2)),
    'lead': ('#c:raw_materials/lead', f'{FTB}:lead_ingot', ('silver', 0.2), (f'{FTB}:fluorite_gem', 0.1)),
    'osmium': ('#c:raw_materials/osmium', f'{FTB}:osmium_ingot', ('iridium', 0.05), ('minecraft:diamond', 0.03)),
    'uranium': ('#c:raw_materials/uranium', f'{FTB}:uranium_ingot', None, (f'{FTB}:fluorite_gem', 0.2)),
}
# by-products without an ore in the world: the Arc Furnace smelts their dirty dust like their raw ore
BY_PRODUCTS = ('nickel', 'silver', 'tungsten', 'iridium')


def washed(metal):
    """Item tag of Fab Core: the dust and the clump of a metal, which melt alike."""
    return f'#fabcore:washed_ores/{metal}'


def item(ident, n=1, chance=None):
    return ('item', ident, n) if chance is None else ('item', ident, n, chance)


def recipe(rid, duration, ins, outs, priority=0):
    return {'id': rid, 'duration': duration, 'in': ins, 'out': outs, 'priority': priority}


def jaw_crusher(done):
    """`done`: metals whose raw ore the Jaw Crusher already takes."""
    return [recipe(f'raw_{m}', 100, [item(METALS[m][0]), ('chemical', 'mekanism:steam', 50)], [item(f'{FTB}:{m}_chunk')])
            for m in METALS if m not in done]


def ball_mill():
    return [recipe(f'{m}_chunk', 160, [item(f'{FTB}:{m}_chunk'), ('fluid', WATER, 250), ('energy', 96, False)],
                   [item(f'{FTB}:{m}_dirty_dust', 2)]) for m in METALS] + [
        recipe(f'raw_{m}', 240, [item(METALS[m][0]), ('fluid', WATER, 250), ('energy', 96, False)],
               [item(f'{FTB}:{m}_dirty_dust', 2)]) for m in METALS]  # without the Jaw Crusher


def washing_trommel():
    return [recipe(f'{m}_dirty_dust', 100, [item(f'{FTB}:{m}_dirty_dust'), ('fluid', WATER, 100), 'rotation'],
                   [item(f'{FTB}:{m}_dust')]) for m in METALS]


def flotation_cell():
    out = []
    for m, (_, _, metal, mineral) in METALS.items():
        by = [item(f'{FTB}:{metal[0]}_dirty_dust', 1, metal[1])] if metal else []
        out.append(recipe(f'{m}_dirty_dust', 100, [
            item(f'{FTB}:{m}_dirty_dust', 2), ('fluid', WATER, 500), ('fluid', 'fabcore:frother', 25),
            ('fluid', 'fabcore:compressed_air', 100), ('energy', 1024, False)],
            [item(f'{FTB}:{m}_clump', 2), *by, item(mineral[0], 1, mineral[1])]))
    return out


def pressure_leach_vessel():
    return [recipe(f'{m}_clump', 200, [
        item(f'{FTB}:{m}_clump', 2), ('chemical', 'mekanism:sulfuric_acid', 250), ('chemical', 'mekanism:oxygen', 100),
        ('chemical', 'mekanism:steam', 250), ('energy', 8192, True)], [item(f'{FTB}:{m}_shard', 5)]) for m in METALS]


def leaching_plant():
    """The resin takes the metal out of the solution (ion exchange); it comes from the Resin Reactor of stage 7."""
    return [recipe(f'{m}_shard', 200, [
        item(f'{FTB}:{m}_shard', 5), ('fluid', 'fabcore:epoxy_resin', 50), ('chemical', 'mekanism:hydrogen_chloride', 200),
        ('energy', 8192, True)], [item(f'{FTB}:{m}_crystal', 5)]) for m in METALS] + [
        recipe('washed_uranium', 200, [item(washed('uranium')), ('chemical', 'mekanism:sulfuric_acid', 250),
                                       ('energy', 768, True)], [item('mekanism:yellow_cake_uranium')])]


def electrolytic_cell():
    return [recipe(f'{m}_crystal', 200, [item(f'{FTB}:{m}_crystal', 5), ('energy', 8192, True)], [item(METALS[m][1], 5)])
            for m in METALS]


def sinter_plant():
    def batch(rid, ident, n, out):
        return recipe(rid, 200, [item(ident, n), item('fabcore:quicklime'), item(f'{FTB}:coal_coke_dust'),
                                 ('fluid', 'fabcore:compressed_air', 200)], [item(out, n)])
    return [batch('washed_iron', washed('iron'), 4, 'fabcore:iron_sinter'),
            batch('iron_crystal', f'{FTB}:iron_crystal', 4, 'fabcore:iron_sinter'),  # steel at the full yield too
            batch('washed_osmium', washed('osmium'), 2, f'{FTB}:osmium_ingot')]


def roasting_kiln():
    return [recipe('washed_iron', 160, [item(washed('iron'))], [item('fabcore:roasted_iron_ore')]),
            recipe('washed_lead', 160, [item(washed('lead'))], [item(f'{FTB}:lead_ingot')])]


def clay_kiln():
    return [recipe(f'washed_{m}', 160, [item(washed(m))], [item(METALS[m][1])]) for m in ('copper', 'zinc', 'gold')]


def smelting_pit():
    """Without the Compressed Air variants, which stage2_3_machines.with_air adds."""
    return [{'id': f'washed_{m}', 'duration': 200, 'in': [item(washed(m))], 'out': [('fluid', f'fabcore:molten_{m}', 144)]}
            for m in ('copper', 'tin')]


def arc_furnace():
    return [recipe(f'{m}_dirty_dust', 200, [item(f'{FTB}:{m}_dirty_dust'), item(f'{FTB}:coal_coke_gem'),
                                            ('energy', 8192, False)], [item(f'{FTB}:{m}_ingot')]) for m in BY_PRODUCTS] + [
        # the washed ore of every metal; uranium needs its yellowcake
        recipe(f'washed_{m}', 60, [item(washed(m)), ('energy', 8192, False)], [item(METALS[m][1])])
        for m in METALS if m != 'uranium']


def main(instance):
    import editor_recipes
    import platinum_route
    import power_use
    import stage2_3_machines
    import stage4_7_machines
    from mbd2gen import Generator
    gen = Generator(instance)
    for m in stage2_3_machines.MACHINES + stage4_7_machines.MACHINES:
        if m['name'] in ('washing_trommel', 'smelting_pit', 'roasting_kiln', 'jaw_crusher', 'sinter_plant'):
            fuel = {'type': 'charcoal_fuel'} if m.get('fuel') is True else m.get('fuel')
            gen.recipe_type(m['name'], m['recipes'], fuel)
    editor_recipes.main(instance)
    flotation = next(m for m in platinum_route.MACHINES if m['name'] == 'flotation_cell')
    gen.machine(dict(flotation, machine_sound='fabcore:machine.flotation_cell'))
    press = next(m for m in stage4_7_machines.MACHINES if m['name'] == 'extrusion_press')
    gen.machine(dict(press, machine_sound='fabcore:machine.extrusion_press'))
    power_use.main(instance)


if __name__ == '__main__':
    HERE = os.path.dirname(os.path.abspath(__file__))
    sys.path[:0] = [os.path.join(HERE, '..'), HERE]
    for path in sys.argv[1:]:
        main(path)
