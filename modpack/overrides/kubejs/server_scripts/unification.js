// Metals and ores are processed in machines, not by crafting or in a furnace. This removes:
// - every recipe of FTB Materials except its storage recipes (nugget <-> ingot <-> block, raw ore <-> raw block):
//   furnace and blast furnace (ore, raw ore, dust, cluster -> ingot or gem) and the crafting of other forms
//   (dust <-> tiny dust, chunk -> cluster, tiny coal and charcoal);
// - the furnace and blast furnace recipes of other mods whose input is a material that FTB Materials unifies
//   (the items of its unifier DB and their FTB Materials counterparts), e.g. Mekanism's raw tin -> tin ingot.
// - Create's crushed ores of the unified metals: crushing and milling into them, and smelting, blasting and washing
//   them into ingots or nuggets.
// Vanilla recipes and the crushed iron, copper and gold are in metal_shortcuts.js. Metal from crops and bees is in bees_and_essences.js. See modpack/README.md, "Duplicate materials".

const FTBM_UNIFIER_DB = 'config/ftbmaterials/unifier-db.json'
// The lookahead keeps <metal>_ingot_from_smelting_<metal>_raw_ore out: it ends like a storage recipe.
const FTBM_STORAGE_RECIPE = /^ftbmaterials:(?![a-z_]+_from_(?:smelting|blasting)_)[a-z_]+_(block|ingot|nugget|raw_block|raw_ore|ingot_from_[a-z_]+_block|raw_ore_from_[a-z_]+_raw_block)$/
const FURNACE_TYPES = ['minecraft:smelting', 'minecraft:blasting']
const CREATE_CRUSHED_METALS = ['zinc', 'osmium', 'platinum', 'silver', 'tin', 'lead', 'quicksilver', 'aluminum', 'uranium', 'nickel']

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

  removed.forEach(id => event.remove({ id: id }))

  // FTB Materials puts its quartz nugget into Thaumaturge's recipes (all Vis Crystals of the crucible, the elemental
  // tools), but leaves the result of Thaumaturge's own nugget recipe alone. So quartz gives FTB Materials' nugget, and
  // Thaumaturge's nuggets from loot can be exchanged.
  event.shapeless('9x ftbmaterials:quartz_nugget', ['#c:gems/quartz']).id('thaumaturge:nugget_quartz')
  event.shapeless('ftbmaterials:quartz_nugget', ['thaumaturge:nugget_quartz']).id('fabcraft:quartz_nugget_from_thaumaturge')

  const perMod = {}
  removed.forEach(id => { const mod = id.split(':')[0]; perMod[mod] = (perMod[mod] || 0) + 1 })
  console.info(`Removed ${removed.length} material recipes: ${JSON.stringify(perMod)}`)
})
