// Hides the items of Mob Lootbags that cannot be had in this pack (server_scripts/loot_bags.js) from JEI.

RecipeViewerEvents.removeEntries('item', event => {
  const HIDDEN = ['cursed_lootbag', 'timed_loot_bag', 'locked_lootbags', 'summoning_lootbags', 'diamond_key',
    'fortune_talisman']
  HIDDEN.forEach(name => event.remove(`mob_loot_bags:${name}`))
})
