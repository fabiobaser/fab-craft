// Mekanism's Control Circuits hold a circuit of Fab Core, so that its machines cost about as much as Fab Core's:
// Vacuum Tube, Analog, Electronic and Digital Circuit. The Metallurgic Infuser takes a single item, so its recipes for
// the Control Circuits are removed.
//
// Two machines get a cheaper circuit, or the pack would lock itself:
// - Thermal Evaporation Plant: Basic instead of Advanced. It makes the brine for sodium, sodium makes the first
//   aluminium, and the Analog Circuit of the Advanced Control Circuit needs aluminium.
// - Chemical Dissolution Chamber: Elite instead of Ultimate. It makes the hydrofluoric acid of the Wet Bench, and
//   without that there are no chips for the Digital Circuit of the Ultimate Control Circuit.

ServerEvents.recipes(event => {
  const upgrade = (tier, alloy, before, circuit) => {
    const id = `mekanism:control_circuit/${tier}`
    event.remove({ id: id })
    event.remove({ id: `mekanism:control_circuit/infused_${tier}` })
    event.shaped(`mekanism:${tier}_control_circuit`, ['ACA', ' F '],
      { A: `#mekanism:alloys/${alloy}`, C: `#c:circuits/${before}`, F: `fabcore:${circuit}` }).id(id)
  }

  event.remove({ id: 'mekanism:control_circuit/basic' })
  event.shaped('mekanism:basic_control_circuit', ['ROR', ' F '],
    { R: '#c:dusts/redstone', O: '#c:ingots/osmium', F: 'fabcore:vacuum_tube' }).id('mekanism:control_circuit/basic')
  upgrade('advanced', 'infused', 'basic', 'analog_circuit')
  upgrade('elite', 'reinforced', 'advanced', 'electronic_circuit')
  upgrade('ultimate', 'atomic', 'elite', 'digital_circuit')

  const swapCircuit = (id, from, to) => {
    const recipes = []
    event.forEachRecipe({ id: id }, recipe => { recipes.push(String(recipe.json)) })
    if (recipes.length !== 1 || !recipes[0].includes(`c:circuits/${from}`)) {
      console.error(`${id} has no ${from} circuit any more`)
      return
    }
    event.remove({ id: id })
    event.custom(JSON.parse(recipes[0].replace(`c:circuits/${from}`, `c:circuits/${to}`))).id(id)
  }

  swapCircuit('mekanism:thermal_evaporation/controller', 'advanced', 'basic')
  swapCircuit('mekanism:thermal_evaporation/valve', 'advanced', 'basic')
  swapCircuit('mekanism:chemical_dissolution_chamber', 'ultimate', 'elite')
})
