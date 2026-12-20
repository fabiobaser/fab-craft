// Hides the items that FTB Materials replaces with its own (ingots, ores, dusts, ... of Mekanism, Mekanism Diesel
// Generators and other mods) from EMI. The list comes from the unifier DB of FTB Materials, so nothing here needs
// changing when mods are added: rebuild the DB with '/ftbmaterials dev build-unifier-db' (see modpack/README.md).
// The same list is removed from the creative tabs in startup_scripts/unification.js.

const FTBM_UNIFIER_DB = 'config/ftbmaterials/unifier-db.json'

function unifiedItems() {
  const db = JsonIO.read(FTBM_UNIFIER_DB)
  if (!db) {
    console.warn(`No ${FTBM_UNIFIER_DB}: no duplicate materials hidden. Run /ftbmaterials dev build-unifier-db`)
    return []
  }
  const ids = []
  for (const map of [db.items, db.ore_blocks]) {
    if (!map) continue
    for (const id of Object.keys(map)) {
      if (!id.startsWith('ftbmaterials:') && !id.startsWith('minecraft:') && Item.exists(id) && !ids.includes(id)) {
        ids.push(id)
      }
    }
  }
  return ids
}

RecipeViewerEvents.removeEntries('item', event => {
  const ids = unifiedItems()
  ids.forEach(id => event.remove(id))
  console.info(`Hid ${ids.length} items that FTB Materials replaces`)
})
