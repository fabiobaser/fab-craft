// Applied Energistics 2 and its addons, tied to the stages by the components of Fab Core. See the guide page Applied
// Energistics 2 (kubejs/assets/fabcore/guides/fabcore/guide/applied_energistics.md) and the decisions in
// mods/fab-core/docs/decisions/ae2.md.
//
// Only key devices take a component; processors, cables, buses and small cells keep AE2's recipes:
// - Stage 5: the Inscriber (and so every processor) takes an Insulated Copper Wire, autocrafting and the ME Controller
//   take Vacuum Tubes.
// - Stage 6: 16k components (and so 64k), Crafting Co-Processing Units, 4k Crafting Storage and the housing of the
//   chemical cells take an Electronic Circuit.
// - Stage 7: 256k components, the quantum bridge and what the machines of the addons are built from take Digital,
//   Advanced Digital and Quantum Circuits.

ServerEvents.recipes(event => {
  const IRON = '#c:ingots/iron'
  const WIRE = 'fabcore:insulated_copper_wire'
  const TUBE = 'fabcore:vacuum_tube'
  const ELECTRONIC = 'fabcore:electronic_circuit'
  const DIGITAL = 'fabcore:digital_circuit'
  const ADVANCED = 'fabcore:advanced_digital_circuit'
  const QUANTUM = 'fabcore:quantum_circuit'

  const shaped = (id, result, pattern, key) => {
    event.remove({ id: id })
    event.shaped(result, pattern, key).id(id)
  }
  const shapeless = (id, result, ingredients) => {
    event.remove({ id: id })
    event.shapeless(result, ingredients).id(id)
  }

  // Stage 5
  shaped('ae2:network/blocks/inscribers', 'ae2:inscriber',
    ['IPI', 'W I', 'IPI'],
    { I: IRON, P: 'minecraft:piston', W: WIRE })
  shaped('ae2:network/blocks/pattern_providers_interface', 'ae2:pattern_provider',
    ['ITI', 'A F', 'ITI'],
    { I: IRON, T: TUBE, A: 'ae2:annihilation_core', F: 'ae2:formation_core' })
  shaped('ae2:network/crafting/molecular_assembler', 'ae2:molecular_assembler',
    ['IGI', 'ATF', 'IGI'],
    { I: IRON, G: 'ae2:quartz_glass', A: 'ae2:annihilation_core', T: TUBE, F: 'ae2:formation_core' })
  shaped('ae2:network/crafting/cpu_crafting_unit', 'ae2:crafting_unit',
    ['ICI', 'TLT', 'ICI'],
    { I: IRON, C: 'ae2:calculation_processor', T: TUBE, L: 'ae2:logic_processor' })
  shaped('ae2:network/blocks/controller', 'ae2:controller',
    ['SFS', 'TET', 'SFS'],
    { S: 'ae2:smooth_sky_stone_block', F: 'ae2:fluix_crystal', T: TUBE, E: 'ae2:engineering_processor' })

  // Stage 6
  shaped('ae2:network/cells/item_storage_components_cell_16k_part', 'ae2:cell_component_16k',
    ['DPD', 'CEC', 'DCD'],
    { D: '#c:dusts/glowstone', P: 'ae2:calculation_processor', C: 'ae2:cell_component_4k', E: ELECTRONIC })
  shapeless('ae2:network/crafting/cpu_crafting_accelerator', 'ae2:crafting_accelerator',
    ['ae2:crafting_unit', 'ae2:engineering_processor', ELECTRONIC])
  shapeless('ae2:network/crafting/4k_cpu_crafting_storage', 'ae2:4k_crafting_storage',
    ['ae2:crafting_unit', 'ae2:cell_component_4k', ELECTRONIC])
  shaped('appmek:chemical_cell_housing', 'appmek:chemical_cell_housing',
    ['GRG', 'RER', 'OOO'],
    { G: 'ae2:quartz_glass', R: '#c:dusts/redstone', E: ELECTRONIC, O: '#c:ingots/osmium' })

  // Stage 7
  shaped('ae2:network/cells/item_storage_components_cell_256k_part', 'ae2:cell_component_256k',
    ['DPD', 'CEC', 'DCD'],
    { D: '#c:dusts/sky_stone', P: 'ae2:calculation_processor', C: 'ae2:cell_component_64k', E: DIGITAL })
  shaped('ae2:network/blocks/quantum_ring', 'ae2:quantum_ring',
    ['ILI', 'EAC', 'ILI'],
    { I: IRON, L: 'ae2:logic_processor', E: 'ae2:engineering_processor', A: ADVANCED, C: '#ae2:smart_dense_cable' })

  // Stage 7, ExtendedAE: its Crystal Assembler and with it all its devices are built from this frame
  const frameKey = { E: '#c:ingots/infused_entro', C: '#c:ingots/copper', I: IRON, D: DIGITAL }
  shaped('extendedae:machine_frame', 'extendedae:machine_frame', ['ECE', 'IDI', 'ECE'], frameKey)
  shaped('extendedae:machine_frame_mirror', 'extendedae:machine_frame', ['EIE', 'CDC', 'EIE'], frameKey)

  // Stage 7, Advanced AE. The mod has one recipe of the unit with ExtendedAE and one without.
  shaped('advanced_ae:reactionchamber', 'advanced_ae:reaction_chamber',
    ['FCF', 'FDF', 'GBG'],
    { F: 'ae2:fluix_dust', C: 'ae2:condenser', D: DIGITAL, G: 'minecraft:glowstone_dust', B: 'minecraft:bucket' })
  event.remove({ id: 'advanced_ae:quantumunit' })
  shapeless('advanced_ae:eaequantumunit', 'advanced_ae:quantum_unit',
    ['ae2:crafting_unit', 'ae2:singularity', 'extendedae:concurrent_processor', QUANTUM])

  // Stage 7, AE2 Lightning Tech
  shaped('ae2lt:overload_machine_frame', 'ae2lt:overload_machine_frame',
    ['PRP', 'RAR', 'PRP'],
    { P: 'ae2lt:overload_alloy_plate', R: 'minecraft:redstone', A: ADVANCED })
  shaped('ae2lt:tianshu_supercomputer_controller', 'ae2lt:tianshu_supercomputer_controller',
    ['CBC', 'PSQ', 'CBC'],
    {
      C: 'ae2lt:tianshu_supercomputer_casing', B: 'ae2lt:overload_crystal_block', P: 'ae2lt:overload_processor',
      S: 'ae2:singularity', Q: QUANTUM,
    })
  shaped('ae2lt:matter_warping_matrix_controller', 'ae2lt:matter_warping_matrix_controller',
    ['CFC', 'FSQ', 'CFC'],
    {
      C: 'ae2lt:matter_warping_matrix_casing', F: 'ae2lt:matter_warping_matrix_constraint_frame',
      S: 'ae2:singularity', Q: QUANTUM,
    })
})
