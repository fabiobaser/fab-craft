// Chests, vaults and suspicious blocks of all structures. See modpack/README.md, "Structures".
//
// - Finished netherite gear (the Dragon Arena of Moog's Nether Structures, the mines of Neo Vitae) becomes netherite scrap.
// - Finished iron and diamond gear becomes something for Forgeweave: iron gear the part of iron that makes the same tool
//   or armor, diamond gear a diamond, which is a modifier there. Mobs still wear and drop their gear.
//   To get the gear back, set REPLACE_IRON_AND_DIAMOND_GEAR to false and run /reload. Opened chests do not change.

const REPLACE_IRON_AND_DIAMOND_GEAR = true

const PART_OF_GEAR = {
  sword: 'sword_blade', pickaxe: 'pickaxe_head', axe: 'axe_head', shovel: 'shovel_head', hoe: 'kama_head',
  helmet: 'plating_helmet', chestplate: 'plating_chestplate', leggings: 'plating_leggings', boots: 'plating_boots',
}

LootJS.modifiers(event => {
  const chests = event.addTableModifier(LootType.CHEST, LootType.VAULT, LootType.ARCHAEOLOGY)
  chests.replaceLoot(/^minecraft:netherite_(sword|axe|pickaxe|shovel|hoe|helmet|chestplate|leggings|boots)$/, 'minecraft:netherite_scrap')

  if (!REPLACE_IRON_AND_DIAMOND_GEAR) return
  Object.keys(PART_OF_GEAR).forEach(gear => {
    chests.replaceLoot(`minecraft:iron_${gear}`, Item.of(`forgeweave:${PART_OF_GEAR[gear]}`, 1, { 'forgeweave:material': 'forgeweave:iron' }))
    chests.replaceLoot(`minecraft:diamond_${gear}`, 'minecraft:diamond')
  })
})
