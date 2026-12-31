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
// - Flux Core (every plug, point, controller and storage of Flux Networks): Quantum Circuit and Fission Reactor Casing
//   instead of an ender eye and obsidian, so wireless power comes with the reactors and not with the first redstone.
// - Exhaust pipes, stacks, outlets, silencers and wall bulkheads: iron instead of steel, the other way round. The Boiler
//   and the other early burning machines need them before there is steel.
// The Inline-6, V8 and V12 keep MDG's recipes: their blocks are the first electricity of stage 5.

const STEEL = '#mekanismdieselgenerators:steel'

ServerEvents.recipes(event => {
  const IRON = '#c:ingots/iron'
  const EXHAUST_PIPE = 'mekanismdieselgenerators:exhaust_pipe'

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

  replace(EXHAUST_PIPE, Item.of(EXHAUST_PIPE, 8),
    ['PPP', '   ', 'PPP'],
    { P: IRON })

  replace('mekanismdieselgenerators:exhaust_stack', 'mekanismdieselgenerators:exhaust_stack',
    ['P P', 'P P', 'PXP'],
    { P: IRON, X: EXHAUST_PIPE })

  replace('mekanismdieselgenerators:exhaust_outlet', 'mekanismdieselgenerators:exhaust_outlet',
    [' P', 'XP', ' P'],
    { P: IRON, X: EXHAUST_PIPE })

  replace('mekanismdieselgenerators:exhaust_silencer', 'mekanismdieselgenerators:exhaust_silencer',
    ['PBP', 'XWX', 'PBP'],
    { P: IRON, B: 'minecraft:iron_bars', X: EXHAUST_PIPE, W: 'minecraft:white_wool' })

  replace('mekanismdieselgenerators:exhaust_bulkhead', Item.of('mekanismdieselgenerators:exhaust_bulkhead', 2),
    ['PSP', 'SXS', 'PSP'],
    { P: IRON, S: '#c:stones', X: EXHAUST_PIPE })

  replace('mekanismgenerators:fission_reactor/casing', Item.of('mekanismgenerators:fission_reactor_casing', 4),
    [' I ', 'IXI', ' I '],
    { I: '#c:ingots/lead', X: 'fabcore:titanium_casing' })

  replace('mekanismgenerators:reactor/controller', 'mekanismgenerators:fusion_reactor_controller',
    ['CGC', 'FTF', 'FFF'],
    {
      C: 'fabcore:quantum_circuit', G: '#c:glass_panes', F: 'mekanismgenerators:fusion_reactor_frame',
      T: 'mekanism:basic_chemical_tank',
    })

  replace('fluxnetworks:flux_core', Item.of('fluxnetworks:flux_core', 4),
    ['DCD', 'CQC', 'DCD'],
    { D: 'fluxnetworks:flux_dust', C: 'mekanismgenerators:fission_reactor_casing', Q: 'fabcore:quantum_circuit' })
})
