// Removes every recipe that makes a disabled item (AE2 addons, Powah, Draconic Evolution, ...). The list is in startup_scripts/disabled_items.js.
//
// KubeJS may not know the outputs of the addons' own recipe types, so their recipes are also removed by ID. AE2
// Lightning Tech names a recipe of its Lightning Assembly Chamber after the item it makes.

const DISABLED_RECIPE_IDS = [
  // The spirit cores of the Celestweave armor and the base of its modules
  'ae2lt:firmament_conversion/inactive_firmament_spirit_core',
  'ae2lt:firmament_conversion/overload_module_base',
  'ae2lt:lightning_assembly/advanced_wireless_overloaded_controller_without_appflux',
  'extendedae:water_cell',
  'extendedae:cobblestone_cell',
  // Fusion crafting of Draconic Evolution
  'draconicevolution:machines/reactor_core',
  'draconicevolution:machines/reactor_injector',
  'draconicevolution:machines/reactor_stabilizer',
  // The quarry cards of RFTools Builder have a recipe type of McJtyLib
  'rftoolsbuilder:shape_card_quarry',
  'rftoolsbuilder:shape_card_quarry_silk',
  'rftoolsbuilder:shape_card_quarry_silk_dirt',
  'rftoolsbuilder:shape_card_quarry_fortune',
  'rftoolsbuilder:shape_card_quarry_fortune_dirt',
  'rftoolsbuilder:shape_card_quarry_dirt',
  'rftoolsbuilder:shape_card_quarry_clear',
  'rftoolsbuilder:shape_card_quarry_clear_silk',
  'rftoolsbuilder:shape_card_quarry_clear_fortune',
  // Mekanism's own recipe type (mek_data)
  'mekanism:digital_miner',
]

ServerEvents.recipes(event => {
  const ids = global.DISABLED_ADDON_ITEMS.filter(id => Item.exists(id))
  ids.forEach(id => {
    event.remove({ output: id })
    if (id.startsWith('ae2lt:')) event.remove({ id: id.replace('ae2lt:', 'ae2lt:lightning_assembly/') })
  })
  DISABLED_RECIPE_IDS.forEach(id => event.remove({ id: id }))
  console.info(`Removed the recipes of ${ids.length} disabled items`)
})
