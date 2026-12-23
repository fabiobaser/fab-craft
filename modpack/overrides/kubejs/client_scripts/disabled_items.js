// Hides the disabled items (AE2 addons, Powah, Draconic Evolution, ...) from EMI. The list is in startup_scripts/disabled_items.js.

RecipeViewerEvents.removeEntries('item', event => {
  const ids = global.DISABLED_ADDON_ITEMS.filter(id => Item.exists(id))
  ids.forEach(id => event.remove(id))
  console.info(`Hid ${ids.length} disabled items`)
})
