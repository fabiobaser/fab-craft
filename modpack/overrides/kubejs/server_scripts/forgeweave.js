// Forgeweave is only for tools: pack metals are processed in machines. See modpack/README.md, "Forgeweave".
//
// - The smeltery's own melting recipes for ores, raw ores and dusts of pack metals are switched off by the datapack
//   overrides in kubejs/data/forgeweave (written by modpack/forgeweave/generate_overrides.py). Without a recipe the
//   smeltery derives one from the item's tags (c:raw_materials/iron melts like c:ingots/iron), so these forms of the
//   pack metals also go into the tag forgeweave:smeltery/no_form_melting, which switches that derivation off.
// - Forgeweave's steel is a pack metal (FTB Materials unifies it): its plates, gears, rods, wires and dusts are made in
//   machines, not by hand. Create's and Immersive Engineering's pressing recipes stay.

const NO_FORM_MELTING = 'forgeweave:smeltery/no_form_melting'

// Vanilla and FTB Materials metals. Forgeweave's own metals (cobalt, ardite, ...) may be melted in any form.
const PACK_METALS = [
  'iron', 'gold', 'copper', 'netherite', 'netherite_scrap',
  'aluminum', 'aluminium', 'antimony', 'brass', 'bronze', 'chromium', 'constantan', 'electrum', 'graphite', 'invar',
  'iridium', 'lead', 'lumium', 'nickel', 'osmium', 'platinum', 'plutonium', 'refined_glowstone', 'refined_obsidian',
  'silicon', 'silver', 'stainless_steel', 'steel', 'tin', 'titanium', 'tungsten', 'uranium', 'zinc',
]

// Every form before the ingot, as Forgeweave's smeltery matches them (dev.gkissel.forgeweave.recipe.MeltingForms).
const PRE_INGOT_FORMS = [
  'c:ores/%s', 'c:raw_materials/%s', 'c:storage_blocks/raw_%s', 'c:raw_blocks/%s',
  'c:dusts/%s', 'c:small_dusts/%s', 'c:tiny_dusts/%s', 'c:dirty_dusts/%s', 'c:dust_blocks/%s',
  'c:clumps/%s', 'c:small_clumps/%s', 'c:shards/%s', 'mekanism:shards/%s', 'c:crystals/%s',
  'c:ore_gems/%s', 'c:gem_shards/%s', 'c:enriched/%s', 'mekanism:enriched/%s', 'c:enriched_blocks/%s',
]
const PRE_INGOT_ITEMS = ['create:crushed_raw_%s']

// What the smeltery casts from pack metals. It only melts finished metal again, so Calculator Cirrus must not plan with it:
// it would melt lanterns and blocks without a recipe instead of using the machines. Tool parts and casts are not in here.
const NOT_PLANNED_FROM_SMELTERY = 'fabcore:cirrus/not_made_with/forgeweave'
const CAST_FORMS = ['ingots', 'nuggets', 'storage_blocks', 'plates', 'gears', 'rods', 'wires']

const FORGEWEAVE_STEEL_PARTS = [
  'steel_plate', 'steel_double_plate', 'steel_gear', 'steel_rod', 'steel_wire',
  'steel_dust', 'steel_tiny_dust', 'steel_small_dust_from_dust', 'steel_small_dust_from_tiny_dust',
]

ServerEvents.tags('item', event => {
  // forEach instead of nested for-of loops: Rhino rejects a const declared again in a nested loop.
  const added = []
  PACK_METALS.forEach(metal => {
    PRE_INGOT_FORMS.forEach(form => {
      const formTag = form.replace('%s', metal)
      if (event.get(formTag).getObjectIds().size() > 0) added.push(`#${formTag}`)
    })
    PRE_INGOT_ITEMS.forEach(form => {
      const formItem = form.replace('%s', metal)
      if (Item.exists(formItem)) added.push(formItem)
    })
  })
  added.forEach(entry => event.add(NO_FORM_MELTING, entry))
  console.info(`Added ${added.length} pre-ingot forms of pack metals to ${NO_FORM_MELTING}`)

  PACK_METALS.forEach(metal => CAST_FORMS.forEach(form => {
    const formTag = `c:${form}/${metal}`
    if (event.get(formTag).getObjectIds().size() > 0) event.add(NOT_PLANNED_FROM_SMELTERY, `#${formTag}`)
  }))
})

ServerEvents.recipes(event => {
  FORGEWEAVE_STEEL_PARTS.forEach(id => event.remove({ id: `forgeweave:${id}` }))
  console.info(`Removed ${FORGEWEAVE_STEEL_PARTS.length} Forgeweave steel crafting recipes`)

  // Tools, weapons and armor of other mods: every recipe that makes them. The list is in
  // startup_scripts/forgeweave_gear.js. The trident from the Nucleosynthesizer goes too.
  const gear = global.FORGEWEAVE_REPLACED_GEAR.filter(id => Item.exists(id))
  gear.forEach(id => event.remove({ output: id }))
  event.remove({ id: 'mekanism:nucleosynthesizing/trident' })
  console.info(`Removed the recipes of ${gear.length} items that Forgeweave replaces`)

  // Recipes that only exist for the removed gear: Mystical Agriculture's augments and souls (Fab Crops makes the
  // mob drops), its Multishot from a bow, Farmer's Delight's leather armor salvaging and Create's netherite diving
  // gear from netherite armor (the normal smithing recipe from copper diving gear stays).
  event.remove({ id: /^mysticalagriculture:augment\// })
  ;['mysticalagriculture:enchanter/multishot', 'mysticalagriculture:soul_extractor', 'mysticalagriculture:soul_jar',
    'mysticalagriculture:soul_jar_empty', 'farmersdelight:salvaging/leather_armor',
    'create:crafting/appliances/netherite_diving_helmet_from_netherite',
    'create:crafting/appliances/netherite_diving_boots_from_netherite',
    'create:crafting/appliances/netherite_backtank_from_netherite',
  ].forEach(id => event.remove({ id: id }))

  // Recipes that keep using removed gear as an ingredient (dispenser, cooking pot, Mekanism modules, MekaSuit, ...)
  // get one item of its material instead: one crafting slot holds one item. Smelting and blasting are left out:
  // there the gear is recycled into nuggets, and an ingot must not turn into nuggets.
  const materialOf = id => {
    const name = id.split(':')[1]
    if (name === 'bow' || name === 'crossbow') return '#c:strings'
    if (name === 'shield') return '#minecraft:planks'
    const material = name.split('_')[0]
    return {
      wooden: '#minecraft:planks', stone: '#minecraft:stone_tool_materials', iron: '#c:ingots/iron',
      golden: '#c:ingots/gold', diamond: '#c:gems/diamond', netherite: '#c:ingots/netherite', leather: '#c:leathers',
      chainmail: '#c:ingots/iron',
    }[material]
  }
  const notRecycling = { not: [{ type: 'minecraft:smelting' }, { type: 'minecraft:blasting' }] }
  gear.filter(id => id.startsWith('minecraft:')).forEach(id => event.replaceInput(notRecycling, id, materialOf(id)))
})
