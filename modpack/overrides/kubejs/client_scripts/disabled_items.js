// Hides the disabled items of the AE2 addons and Powah from EMI. The list is in startup_scripts/disabled_items.js.

RecipeViewerEvents.removeEntries('item', event => {
  const ids = global.DISABLED_ADDON_ITEMS.filter(id => Item.exists(id))
  ids.forEach(id => event.remove(id))
  console.info(`Hid ${ids.length} disabled items of the AE2 addons and Powah`)
})
