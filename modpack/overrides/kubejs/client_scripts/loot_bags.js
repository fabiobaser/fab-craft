// Hides the items of Mob Lootbags that cannot be had in this pack (server_scripts/loot_bags.js) from EMI.

RecipeViewerEvents.removeEntries('item', event => {
  const HIDDEN = ['cursed_lootbag', 'timed_loot_bag', 'locked_lootbags', 'summoning_lootbags', 'diamond_key',
    'fortune_talisman', 'loot_bag_recycle_block']
  HIDDEN.forEach(name => event.remove(`mob_loot_bags:${name}`))
})
