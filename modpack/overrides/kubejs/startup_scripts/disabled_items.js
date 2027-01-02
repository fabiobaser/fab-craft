// Items of the AE2 addons that are too strong for this modpack, the generators of Powah, Draconic Evolution and Productive
// Bees and Powah's energy storage, which would skip the pack's own way to power, and the quarry cards of RFTools Builder
// and Mekanism's Digital Miner, which would mine whole areas alone, and the Talisman Pedestal. server_scripts/disabled_items.js removes every recipe
// that makes them, client_scripts/disabled_items.js hides them in JEI. The list is a global so that both scripts read
// the same one. IDs of items that do not exist are skipped there.
//
// The guide page (kubejs/assets/fabcore/guides/fabcore/guide/disabled_items.md) lists every disabled item: change it
// together with this list.
//
// Two sources are not recipes: the Mysterious Cells come from an easter egg of Overload TNT, switched off with
// easterEgg.enabled = false in config/ae2lt-common.toml, and the Inactive Firmament Spirit Core from End City chests,
// switched off in kubejs/data/ae2lt/loot_modifiers.

const inMod = (mod, names) => names.map(name => `${mod}:${name}`)

const POWAH_TIERS = ['starter', 'basic', 'hardened', 'blazing', 'niotic', 'spirited', 'nitro']
// The names as an outer list: Rhino does not know flatMap.
const inTiers = names => [].concat.apply([], names.map(name => POWAH_TIERS.map(tier => `powah:${name}_${tier}`)))

global.DISABLED_ADDON_ITEMS = [].concat(
  // Advanced AE: Quantum Armor and its upgrade cards
  inMod('advanced_ae', [
    'quantum_helmet', 'quantum_chestplate', 'quantum_leggings', 'quantum_boots', 'quantum_upgrade_base',
    'attack_speed_card', 'auto_feeding_card', 'auto_stock_card', 'camo_card', 'evasion_card', 'flight_card',
    'flight_drift_card', 'hp_buffer_card', 'jump_height_card', 'lava_immunity_card', 'luck_card', 'magnet_card',
    'night_vision_card', 'pick_craft_card', 'portable_workbench_card', 'reach_card', 'recharging_card',
    'regeneration_card', 'sprint_speed_card', 'step_assist_card', 'strength_card', 'swim_speed_card',
    'walk_speed_card', 'water_breathing_card',
  ]),
  // AE2 Lightning Tech: Celestweave armor and its modules, the Electromagnetic Railgun and its modules, and the parts
  // and the workbench that serve only them
  inMod('ae2lt', [
    'celestweave_oculus', 'celestweave_core', 'celestweave_conduit', 'celestweave_stride', 'phase_lock_projection',
    'energy_module_t1', 'energy_module_t2', 'energy_module_t3', 'module_creative_flight', 'module_dash',
    'module_dig_affinity', 'module_laser_protection', 'module_matrix_shield', 'module_movement_assist',
    'module_multidimensional_protection', 'module_night_vision', 'module_overload_protection', 'module_phase_flight',
    'module_phase_lock', 'module_phase_shield', 'module_purification', 'module_radiation_protection',
    'module_reach_extension', 'module_reflect', 'module_saturation', 'module_water_breathing',
    'electromagnetic_railgun', 'railgun_module_acceleration', 'railgun_module_compute', 'railgun_module_core',
    'railgun_module_ehv_beam', 'railgun_module_multidimensional_execution', 'railgun_module_overload_execution',
    'railgun_module_range',
    'overload_module_base', 'overload_device_workbench', 'inactive_firmament_spirit_core',
    'firmament_spirit_core_oculus', 'firmament_spirit_core_core', 'firmament_spirit_core_conduit',
    'firmament_spirit_core_stride',
  ]),
  // AE2 Lightning Tech: cells without a limit
  inMod('ae2lt', ['infinite_storage_cell', 'mysterious_cell']),
  // AE2 Lightning Tech: controllers that lift the channel limit, and the card and receiver that need one of them
  inMod('ae2lt', [
    'overloaded_controller', 'wireless_overloaded_controller', 'advanced_wireless_overloaded_controller',
    'overloaded_frequency_card', 'wireless_receiver',
  ]),
  // ExtendedAE: endless water and cobblestone
  inMod('extendedae', ['infinity_water_cell', 'infinity_cobblestone_cell']),
  // Powah: every generator and every energy storage, in all tiers
  inTiers(['furnator', 'magmator', 'thermo_generator', 'solar_panel', 'reactor']),
  inTiers(['energy_cell', 'ender_cell', 'battery']),
  // Draconic Evolution: the Generator and the Draconic Reactor with its parts. The Energy Core stays.
  inMod('draconicevolution', [
    'generator', 'reactor_core', 'reactor_injector', 'reactor_stabilizer', 'reactor_prt_focus_ring',
    'reactor_prt_in_rotor', 'reactor_prt_out_rotor', 'reactor_prt_rotor_full', 'reactor_prt_stab_frame',
  ]),
  // Productive Bees: power from honey
  inMod('productivebees', ['honey_generator']),
  // RFTools Builder: the quarry. The Builder stays for building, also switched off in config/rftoolsbuilder-server.toml.
  inMod('rftoolsbuilder', [
    'shape_card_quarry', 'shape_card_quarry_silk', 'shape_card_quarry_fortune', 'shape_card_quarry_clear',
    'shape_card_quarry_clear_silk', 'shape_card_quarry_clear_fortune',
  ]),
  // Mekanism: the Digital Miner, which would skip the ore veins
  inMod('mekanism', ['digital_miner']),
  // Fargo's Talismans: with an Emerald Talisman it gives every plant around it a random tick in every game tick
  inMod('fargostalismans', ['pedestal'])
)
