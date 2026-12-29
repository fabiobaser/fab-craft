// Chemistry: five single blocks of Mekanism are replaced by the multiblocks of Fab Core (Electrolyzer, Chemical Reactor,
// Steam Cracker; mods/fab-core/docs/decisions/chemistry.md).
// - The five machines need parts of stage 7. They are still needed then: for fissile and fusion fuel, for heavy water, and
//   for the pellets.
// - Their recipes that the multiblocks took over are gone, so EMI shows one way to each gas.

const REPLACED_RECIPES = [
  'mekanism:separator/water',
  'mekanism:separator/brine',
  'mekanism:chemical_infusing/hydrogen_chloride',
  'mekanism:chemical_infusing/sulfur_trioxide',
  'mekanism:chemical_infusing/sulfuric_acid',
  'mekanism:oxidizing/sulfur_dioxide',
  'mekanism:processing/uranium/hydrofluoric_acid',
  'mekanism:processing/uranium/hydrofluoric_acid_from_block',
]

ServerEvents.recipes(event => {
  REPLACED_RECIPES.forEach(id => event.remove({ id: id }))

  const CASING = 'fabcore:titanium_casing'
  const CIRCUIT = 'fabcore:digital_circuit'
  const TANK = 'mekanism:basic_chemical_tank'
  const machine = (name, pattern, key) => {
    event.remove({ id: `mekanism:${name}` })
    event.shaped(`mekanism:${name}`, pattern, key).id(`fabcraft:${name}`)
  }

  machine('electrolytic_separator', ['CEC', 'TXT', 'CEC'],
    { C: CIRCUIT, E: 'mekanism:electrolytic_core', T: TANK, X: CASING })
  machine('chemical_infuser', ['ACA', 'TXT', 'ACA'],
    { A: '#mekanism:alloys/infused', C: CIRCUIT, T: TANK, X: CASING })
  machine('chemical_oxidizer', ['ACA', 'DXT', 'ACA'],
    { A: '#mekanism:alloys/infused', C: CIRCUIT, D: 'mekanism:dynamic_tank', T: TANK, X: CASING })
  machine('pressurized_reaction_chamber', ['ACA', 'EXE', 'TDT'],
    { A: '#mekanism:alloys/infused', C: CIRCUIT, E: 'mekanism:enrichment_chamber', D: 'mekanism:dynamic_tank', T: TANK, X: CASING })
  machine('chemical_dissolution_chamber', ['ITI', 'CXC', 'ITI'],
    { I: '#c:ingots/refined_obsidian', C: CIRCUIT, T: TANK, X: CASING })
})
