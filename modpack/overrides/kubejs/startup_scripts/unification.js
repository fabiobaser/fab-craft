// Removes the items that FTB Materials replaces with its own from the creative tabs of the mods that add them.
// The list comes from the unifier DB of FTB Materials (see client_scripts/unification.js, which hides them in EMI).
// A mod that adds more duplicates needs its creative tab ID in UNIFIED_TABS.

const FTBM_UNIFIER_DB = 'config/ftbmaterials/unifier-db.json'
const UNIFIED_TABS = [
  'mekanism:mekanism',
  'mekanismdieselgenerators:main',
  'create:base',
  'createdeco:props_tab',
  'ae2:main',
  'forgeweave:general',
  'forgeweave:world',
  'forgeweave:smeltery',
]

function unifiedItems() {
  const db = JsonIO.read(FTBM_UNIFIER_DB)
  if (!db) return []
  const ids = []
  for (const map of [db.items, db.ore_blocks]) {
    if (!map) continue
    for (const id of Object.keys(map)) {
      if (!id.startsWith('ftbmaterials:') && !id.startsWith('minecraft:') && !ids.includes(id)) ids.push(id)
    }
  }
  return ids
}

UNIFIED_TABS.forEach(tab => {
  StartupEvents.modifyCreativeTab(tab, event => {
    const ids = unifiedItems()
    event.remove(stack => ids.includes(stack.id))
    console.info(`Removed the items that FTB Materials replaces from the creative tab ${tab}`)
  })
})
