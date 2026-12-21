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
})

ServerEvents.recipes(event => {
  FORGEWEAVE_STEEL_PARTS.forEach(id => event.remove({ id: `forgeweave:${id}` }))
  console.info(`Removed ${FORGEWEAVE_STEEL_PARTS.length} Forgeweave steel crafting recipes`)
})
