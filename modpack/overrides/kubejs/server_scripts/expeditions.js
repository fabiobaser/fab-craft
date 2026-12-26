// Expeditions: what the factory cannot make and the player has to fetch (decided, see
// mods/fab-core/docs/decisions/stages.md, "Expeditions and magic").
//
// - The Bessemer Converter, the gate to stage 4, takes a Breeze Rod from a Trial Chamber instead of the Pressure Gauge.
// - The four phases of the Orbital Anchor take a boss trophy and an item of a magic mod each. They are in
//   data/fabcore/orbital_anchor/settings.json, a copy of Fab Core's file with two more deliveries per phase.
// - Crops and bees no longer make breeze rods and terrasteel.

ServerEvents.recipes(event => {
  const BESSEMER = 'fabcore:controller/bessemer_converter'
  event.remove({ id: BESSEMER })
  event.shaped('fabcore:bessemer_converter', ['RmR', 'QKQ', 'RBR'], {
    R: 'fabcore:riveted_iron_casing',
    m: 'fabcore:redstone_control_module',
    Q: 'fabcore:refractory_bricks',
    K: 'minecraft:cauldron',
    B: 'minecraft:breeze_rod'
  }).id(BESSEMER)

  const SHORTCUTS = [
    'mysticalagriculture:essence/minecraft/breeze_rod',
    'mysticalagriculture:essence/botania/terrasteel_ingot',
    'productivebees:centrifuge/comb_breeze',
    'productivebees:centrifuge/botania/honeycomb_terrasteel'
  ]
  SHORTCUTS.forEach(id => {
    if (!event.containsRecipe({ id: id })) console.warn(`Expeditions: no recipe ${id}, look for its new name`)
    event.remove({ id: id })
  })
})
