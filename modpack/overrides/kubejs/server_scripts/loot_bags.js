// Loot bags of Mob Lootbags. What they hold is written by modpack/loot_bags/generate.py; see modpack/README.md, "Loot bags".

// The recipes of the mod: four bags into one of the next tier (ours also cost a component of the stage, and keep the theme),
// one bag back into four, the recycler (a farm would print bags), and the items for bags that never drop here.
ServerEvents.recipes(event => {
  const TIERS = ['uncommon', 'rare', 'epic', 'legendary', 'mythic']
  const ids = [].concat(
    TIERS.map(tier => `mob_loot_bags:${tier}_loot_bag_recipe`),
    TIERS.map(tier => `mob_loot_bags:${tier}_loot_bag_downgrade_recipe`),
    ['mob_loot_bags:recycle_block_recipe', 'mob_loot_bags:diamond_key_recipe', 'mob_loot_bags:fortune_talisman_recipe']
  )
  ids.forEach(id => {
    if (!event.containsRecipe({ id: id })) console.warn(`Loot bags: no recipe ${id}, look for its new name`)
    event.remove({ id: id })
  })
})

// The mod shows with Shift what a bag can hold, but it knows only its own tables and those of dimensions. The client gets
// its message once more, with the list of the generator.
const $SyncPayload = Java.loadClass('tn.naizo.moblootbags.common.network.SyncPayload')
const $BagNetwork = Java.loadClass('tn.naizo.moblootbags.common.network.Network')
const $BagPreview = Java.loadClass('tn.naizo.moblootbags.common.loot.LootService$PreviewEntry')
const $MobLootBags = Java.loadClass('tn.naizo.moblootbags.common.MobLootBagsCommon')
const $ServerLifecycle = Java.loadClass('net.neoforged.neoforge.server.ServerLifecycleHooks')
const $LinkedHashMap = Java.loadClass('java.util.LinkedHashMap')
const $ArrayList = Java.loadClass('java.util.ArrayList')

let bagPreviews = null

const readBagPreviews = () => {
  const previews = new $LinkedHashMap()
  const bags = JSON.parse(JsonIO.toString(JsonIO.readJson('kubejs/data/fabcraft/loot_bags/previews.json')))
  Object.keys(bags).forEach(bag => {
    const list = new $ArrayList()
    bags[bag].forEach(entry => {
      const icon = Item.of(entry[0], 1, entry[1])
      if (icon.isEmpty()) console.warn(`Loot bags: no item ${entry[0]} for the preview of ${bag}`)
      else list.add(new $BagPreview(icon, entry[2], entry[3], entry[4]))
    })
    previews.put(bag, list)
  })
  return previews
}

const sendBagPreviews = player => {
  if (bagPreviews == null) bagPreviews = readBagPreviews()
  const own = $BagNetwork.syncPayload()
  $MobLootBags.platform().sendToPlayer(player,
    new $SyncPayload(own.holdTicks(), own.sneakOpensStack(), own.previewLines(), bagPreviews))
}

PlayerEvents.loggedIn(event => sendBagPreviews(event.player))

// After /reload the mod sends its own list again.
ServerEvents.afterRecipes(event => {
  const server = $ServerLifecycle.getCurrentServer()
  if (server != null) server.scheduleInTicks(40, () => server.players.forEach(player => sendBagPreviews(player)))
})
