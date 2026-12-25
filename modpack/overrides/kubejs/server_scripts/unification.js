// Metals and ores are processed in machines, not by crafting or in a furnace. This removes:
// - every recipe of FTB Materials except its storage recipes (nugget <-> ingot <-> block, raw ore <-> raw block):
//   furnace and blast furnace (ore, raw ore, dust, cluster -> ingot or gem) and the crafting of other forms
//   (dust <-> tiny dust, chunk -> cluster, tiny coal and charcoal);
// - the furnace and blast furnace recipes of other mods whose input is a material that FTB Materials unifies
//   (the items of its unifier DB and their FTB Materials counterparts), e.g. Mekanism's raw tin -> tin ingot.
// - Create's crushed ores of the unified metals: crushing and milling into them, and smelting, blasting and washing
//   them into ingots or nuggets. Create's crushed iron, copper and gold stay.
// Vanilla recipes stay. Mystical Agriculture's metal and alloy essences craft into raw ores instead of ingots, so the
// ore processing keeps its purpose. See modpack/README.md, "Duplicate materials".

const FTBM_UNIFIER_DB = 'config/ftbmaterials/unifier-db.json'
const FTBM_STORAGE_RECIPE = /^ftbmaterials:[a-z_]+_(block|ingot|nugget|raw_block|raw_ore|ingot_from_[a-z_]+_block|raw_ore_from_[a-z_]+_raw_block)$/
const FURNACE_TYPES = ['minecraft:smelting', 'minecraft:blasting']
const CREATE_CRUSHED_METALS = ['zinc', 'osmium', 'platinum', 'silver', 'tin', 'lead', 'quicksilver', 'aluminum', 'uranium', 'nickel']

// Metal essence -> raw ore, with Mystical Agriculture's own amounts (8 essences in a ring).
// Aluminium has no raw ore in the pack: its ore is bauxite.
const ESSENCE_RAW_ORES = {
  iron: ['minecraft:raw_iron', 6],
  copper: ['minecraft:raw_copper', 6],
  gold: ['minecraft:raw_gold', 4],
  osmium: ['ftbmaterials:osmium_raw_ore', 4],
  tin: ['ftbmaterials:tin_raw_ore', 4],
  lead: ['ftbmaterials:lead_raw_ore', 4],
  zinc: ['ftbmaterials:zinc_raw_ore', 4],
  silver: ['ftbmaterials:silver_raw_ore', 4],
  nickel: ['ftbmaterials:nickel_raw_ore', 4],
  aluminum: ['ftbmaterials:bauxite_stone_ore', 8],
  platinum: ['ftbmaterials:platinum_raw_ore', 2],
  uranium: ['ftbmaterials:uranium_raw_ore', 2],
  iridium: ['ftbmaterials:iridium_raw_ore', 2],
}

// Alloy essence -> the raw materials of its metals, in two recipes: the ring of 8 gives the main metal, a plus of 5
// the second one. Together about Mystical Agriculture's amount of alloy ingots, in the alloy's ratio.
const ALLOY_ESSENCE_RAW_ORES = {
  bronze: [['minecraft:raw_copper', 3], ['ftbmaterials:tin_raw_ore', 1]],
  brass: [['minecraft:raw_copper', 2], ['ftbmaterials:zinc_raw_ore', 2]],
  steel: [['minecraft:raw_iron', 3], ['minecraft:coal', 1]],
  constantan: [['minecraft:raw_copper', 2], ['ftbmaterials:nickel_raw_ore', 2]],
  electrum: [['minecraft:raw_gold', 2], ['ftbmaterials:silver_raw_ore', 2]],
  invar: [['minecraft:raw_iron', 3], ['ftbmaterials:nickel_raw_ore', 1]],
}

function unifiedMaterials() {
  const db = JsonIO.read(FTBM_UNIFIER_DB)
  if (!db || !db.items) return []
  const ids = []
  for (const [from, to] of Object.entries(db.items)) {
    for (const id of [from, to]) {
      if (!id.startsWith('minecraft:') && Item.exists(id) && !ids.includes(id)) ids.push(id)
    }
  }
  return ids
}

ServerEvents.recipes(event => {
  const removed = []
  const remove = filter => event.forEachRecipe(filter, recipe => {
    const id = String(recipe.getId())
    if (!removed.includes(id)) removed.push(id)
  })

  remove({ mod: 'ftbmaterials', not: { id: FTBM_STORAGE_RECIPE } })
  // FTBM_STORAGE_RECIPE also matches <metal>_ingot_from_smelting_<metal>_raw_ore, so those furnace recipes stay. Raw
  // platinum has its whole line in Fab Core, so it loses them here.
  remove({ id: /^ftbmaterials:platinum_ingot_from_(smelting|blasting)_[a-z_]+$/ })

  const materials = unifiedMaterials()
  if (materials.length === 0) console.warn(`No ${FTBM_UNIFIER_DB}: furnace recipes of other mods stay`)
  for (const type of FURNACE_TYPES) {
    for (const item of materials) {
      remove({ type: type, input: item, not: [{ mod: 'minecraft' }, { mod: 'ftbmaterials' }] })
    }
  }

  // Rhino rejects const inside a loop body ("redeclaration"), so the loops below use forEach.
  CREATE_CRUSHED_METALS.forEach(metal => {
    const crushed = `create:crushed_raw_${metal}`
    if (!Item.exists(crushed)) return
    remove({ output: crushed })
    remove({ input: crushed })
  })

  const essences = []
  Object.keys(ESSENCE_RAW_ORES).forEach(metal => {
    const raw = ESSENCE_RAW_ORES[metal][0]
    const count = ESSENCE_RAW_ORES[metal][1]
    const essence = `mysticalagriculture:${metal}_essence`
    if (!Item.exists(essence) || !Item.exists(raw)) return
    const ingotRecipe = new RegExp(`^mysticalagriculture:essence/[a-z0-9_]+/${metal}_ingot$`)
    let found = false
    event.forEachRecipe({ id: ingotRecipe }, recipe => {
      found = true
      const id = String(recipe.getId())
      if (!removed.includes(id)) removed.push(id)
    })
    // Only for crops that are enabled: their ingot recipe exists.
    if (found) essences.push([metal, essence, raw, count])
  })

  const alloyEssences = []
  Object.keys(ALLOY_ESSENCE_RAW_ORES).forEach(alloy => {
    const parts = ALLOY_ESSENCE_RAW_ORES[alloy]
    const essence = `mysticalagriculture:${alloy}_essence`
    if (!Item.exists(essence) || !Item.exists(parts[0][0]) || !Item.exists(parts[1][0])) return
    const ingotRecipe = new RegExp(`^mysticalagriculture:essence/[a-z0-9_]+/${alloy}_ingot$`)
    let found = false
    event.forEachRecipe({ id: ingotRecipe }, recipe => {
      found = true
      const id = String(recipe.getId())
      if (!removed.includes(id)) removed.push(id)
    })
    if (found) alloyEssences.push([alloy, essence, parts])
  })

  removed.forEach(id => event.remove({ id: id }))
  const perMod = {}
  removed.forEach(id => { const mod = id.split(':')[0]; perMod[mod] = (perMod[mod] || 0) + 1 })
  console.info(`Removed ${removed.length} material recipes: ${JSON.stringify(perMod)}`)

  for (const e of essences) {
    event.shaped(Item.of(e[2], e[3]), ['EEE', 'E E', 'EEE'], { E: e[1] })
      .id(`kubejs:mysticalagriculture/essence/${e[0]}_raw_ore`)
  }
  for (const e of alloyEssences) {
    event.shaped(Item.of(e[2][0][0], e[2][0][1]), ['EEE', 'E E', 'EEE'], { E: e[1] })
      .id(`kubejs:mysticalagriculture/essence/${e[0]}_main_raw_ore`)
    event.shaped(Item.of(e[2][1][0], e[2][1][1]), [' E ', 'EEE', ' E '], { E: e[1] })
      .id(`kubejs:mysticalagriculture/essence/${e[0]}_second_raw_ore`)
  }
  console.info(`Mystical Agriculture essences to raw ores: ${essences.concat(alloyEssences).map(e => e[0]).join(', ')}`)
})
