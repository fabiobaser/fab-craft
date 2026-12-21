// Power: the engines of Mekanism Diesel Generators from stage 5 to 7, the reactors of Mekanism Generators in the
// endgame. See the Fab Core guide page Power and the quest chapter Power.
//
// MDG builds everything from steel, so every engine could be built as soon as steel exists. These recipes tie the
// bigger machines to the components of their stage:
// - Turbo Casing (V16, gas turbine, Wärtsilä, marine two-stroke, petrol I4 Turbo): Turbine Blades (stage 6, titanium)
//   instead of elite circuits or observers.
// - Process Controller (the units of the oil refinery line): an Electronic Circuit (stage 6).
// - Starting Air Compressor (starts the Wärtsilä and the marine two-stroke): Lightweight Frames (stage 7) instead of
//   andesite alloy.
// - Fission Reactor Casing: Titanium Casing (the casing of stage 7) instead of Mekanism's Steel Casing.
// - Fusion Reactor Controller: Quantum Circuits (the last goal of stage 7) instead of ultimate circuits.
// The Inline-6, V8 and V12 keep MDG's recipes: their blocks are the first electricity of stage 5.

const STEEL = '#mekanismdieselgenerators:steel'

ServerEvents.recipes(event => {
  const replace = (id, result, pattern, key) => {
    event.remove({ id: id })
    event.shaped(result, pattern, key).id(id)
  }

  replace('mekanismdieselgenerators:turbo_casing', Item.of('mekanismdieselgenerators:turbo_casing', 2),
    ['PBP', 'PFP', 'PBP'],
    { P: STEEL, B: 'fabcore:turbine_blade', F: 'mekanismdieselgenerators:genset_frame' })

  replace('mekanismdieselgenerators:controller_process', 'mekanismdieselgenerators:controller_process',
    ['PD', 'C '],
    { P: 'mekanismdieselgenerators:control_panel', D: '#c:dyes/blue', C: 'fabcore:electronic_circuit' })

  replace('mekanismdieselgenerators:air_compressor', 'mekanismdieselgenerators:air_compressor',
    ['PBP', 'LSL', 'PPP'],
    { P: STEEL, B: '#c:buckets/empty', L: 'fabcore:lightweight_frame', S: 'create:shaft' })

  replace('mekanismgenerators:fission_reactor/casing', Item.of('mekanismgenerators:fission_reactor_casing', 4),
    [' I ', 'IXI', ' I '],
    { I: '#c:ingots/lead', X: 'fabcore:titanium_casing' })

  replace('mekanismgenerators:reactor/controller', 'mekanismgenerators:fusion_reactor_controller',
    ['CGC', 'FTF', 'FFF'],
    {
      C: 'fabcore:quantum_circuit', G: '#c:glass_panes', F: 'mekanismgenerators:fusion_reactor_frame',
      T: 'mekanism:basic_chemical_tank',
    })
})
