// Hides the gear that Forgeweave replaces from EMI. The list is in startup_scripts/forgeweave_gear.js.

RecipeViewerEvents.removeEntries('item', event => {
  const ids = global.FORGEWEAVE_REPLACED_GEAR.filter(id => Item.exists(id))
  ids.forEach(id => event.remove(id))
  console.info(`Hid ${ids.length} items that Forgeweave replaces`)
})
