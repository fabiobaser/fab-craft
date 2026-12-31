// Expeditions: what the factory cannot make and the player has to fetch (decided, see
// mods/fab-core/docs/decisions/stages.md, "Expeditions and magic").
//
// - The Bessemer Converter, the gate to stage 4, takes a Breeze Rod from a Trial Chamber instead of the Pressure Gauge.
// - The four phases of the Orbital Anchor take a boss trophy and an item of each of the four magic mods. They are in
//   data/fabcore/orbital_anchor/settings.json, a copy of Fab Core's file with five more deliveries per phase. The last one
//   also wants to see the Soul of Dimensions, the last talisman, and gives it back.
// - Upgrades of the factory take materials of bosses, so that one visit is not enough: the Overclocking Hatch Carminite,
//   the High-Current Energy Input Hatch a Fiery Ingot, the Deep Scanner a trophy of Cataclysm.
// - Crops and bees no longer make breeze rods, terrasteel, fiery ingots, knightmetal and demonite.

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

  const upgrade = (item, ingredients) => {
    const id = `fabcore:${item}`
    event.remove({ id: id })
    event.shapeless(id, ingredients).id(id)
  }
  upgrade('overclocking_hatch', ['fabcore:aluminium_casing', 'fabcore:analog_circuit', 'fabcore:analog_circuit', 'twilightforest:carminite'])
  upgrade('high_current_energy_input_hatch', ['fabcore:titanium_casing', 'mekanism:elite_universal_cable', 'twilightforest:fiery_ingot'])

  event.remove({ id: 'fabores:deep_scanner' })
  event.shaped('fabores:deep_scanner', ['CTC', 'SAS', 'UPU'], {
    C: 'fabcore:carbon_composite',
    T: ['cataclysm:monstrous_horn', 'cataclysm:ignitium_ingot', 'cataclysm:sandstorm_in_a_bottle', 'cataclysm:cursium_ingot'],
    S: 'fabcore:sensor',
    A: 'fabcore:advanced_digital_circuit',
    U: 'fabcore:field_emitter',
    P: 'fabores:electric_prospector'
  }).id('fabores:deep_scanner')

  const SHORTCUTS = [
    'mysticalagriculture:essence/twilightforest/fiery_ingot',
    'mysticalagriculture:essence/twilightforest/knightmetal_ingot',
    'mysticalagriculture:essence/minecraft/breeze_rod',
    'mysticalagriculture:essence/botania/terrasteel_ingot',
    'productivebees:centrifuge/comb_breeze',
    'productivebees:centrifuge/botania/honeycomb_terrasteel',
    'productivebees:centrifuge/neovitae/honeycomb_hellfire'
  ]
  SHORTCUTS.forEach(id => {
    if (!event.containsRecipe({ id: id })) console.warn(`Expeditions: no recipe ${id}, look for its new name`)
    event.remove({ id: id })
  })
})
