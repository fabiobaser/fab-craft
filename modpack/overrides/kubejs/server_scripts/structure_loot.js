// Chests and vaults of the structure mods. See modpack/README.md, "Structures".
//
// The Dragon Arena of Moog's Nether Structures gives finished netherite gear, which no other chest does. Gear comes from
// Forgeweave, so its finds become netherite scrap, which Forgeweave can use.

LootJS.modifiers(event => {
  event.addTableModifier(/^mns:.*dragon_arena.*/)
    .replaceLoot(/^minecraft:netherite_(sword|axe|pickaxe|shovel|hoe|helmet|chestplate|leggings|boots)$/, 'minecraft:netherite_scrap')
})
