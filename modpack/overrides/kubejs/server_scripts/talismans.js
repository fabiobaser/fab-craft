// Fargo's Talismans: the recipes follow the stages of the factory (free hand given by Fabio, 2026-12-29, see
// mods/fab-core/docs/decisions/quests.md, "Fargo's Talismans").
//
// - Each base takes ONE of the base before it, the casings and components of its stage and one Abominable Energy. The
//   mod's own recipes take two of the base before, so the last talisman needed 281 totems.
//   Normal: stage 3, Advanced: 4, Epic: 5, Legendary: 6, Ultimate: 7, Godly: Quantum Circuits.
// - From the Legendary Base on, and in Forces and Souls, there is material of bosses.
// - The trinkets of the dungeon, before only random loot, can also be made. So can the elytra, which the wings need.
// - What only chests give, or what is only a long wait, is replaced in single talismans.
// The Talisman Pedestal has no recipe, see startup_scripts/disabled_items.js.

ServerEvents.recipes(event => {
  const F = name => `fargostalismans:${name}`
  const C = name => `fabcore:${name}`
  const T = name => `twilightforest:${name}`
  const K = name => `cataclysm:${name}`
  const ENERGY = F('abominable_energy')

  const checked = id => {
    if (!event.containsRecipe({ id: id })) console.warn(`Talismans: no recipe ${id}, look for its new name`)
    return id
  }
  const shaped = (id, result, pattern, key) => {
    event.remove({ id: checked(id) })
    event.shaped(result, pattern, key).id(id)
  }

  // --- Bases
  const base = (name, count, pattern, key) => shaped(F(`talismans/talisman_base_${name}`),
    Item.of(F(`talisman_base_${name}`), count), pattern, key)
  base('normal', 2, ['CBC', 'ATA', 'CHC'], {
    C: C('riveted_iron_casing'), B: 'minecraft:glow_berries', A: 'minecraft:golden_apple',
    T: 'minecraft:totem_of_undying', H: 'minecraft:honey_bottle',
  })
  base('advanced', 1, ['CGC', 'RBR', 'CEC'], {
    C: C('steel_casing'), G: C('gearbox'), R: C('magnetic_steel_rod'), B: F('talisman_base_normal'), E: ENERGY,
  })
  base('epic', 1, ['CMC', 'ABA', 'CEC'], {
    C: C('aluminium_casing'), M: C('motor'), A: C('analog_circuit'), B: F('talisman_base_advanced'), E: ENERGY,
  })
  base('legendary', 1, ['CXC', 'ABA', 'CEC'], {
    C: C('titanium_casing'), X: T('fiery_ingot'), A: C('electronic_circuit'), B: F('talisman_base_epic'), E: ENERGY,
  })
  base('ultimate', 1, ['CXC', 'ABA', 'CEC'], {
    C: C('carbon_composite'),
    X: [K('monstrous_horn'), K('ignitium_ingot'), K('sandstorm_in_a_bottle'), K('cursium_ingot')],
    A: C('advanced_digital_circuit'), B: F('talisman_base_legendary'), E: ENERGY,
  })
  base('godly', 1, ['QXQ', 'LBL', 'QEQ'], {
    Q: C('quantum_circuit'),
    X: ['remnant_bosses:crypt_sigil', 'remnant_bosses:watchers_eye', 'remnant_bosses:sovereigns_sigil'],
    L: C('lightweight_frame'), B: F('talisman_base_ultimate'), E: ENERGY,
  })

  // --- Single talismans
  const swap = (id, from, to) => event.replaceInput({ id: checked(F(id)) }, from, to)
  // only in chests
  swap('talismans/battle_talisman', 'minecraft:enchanted_golden_apple', 'minecraft:golden_apple')
  swap('talismans/enchanting_talisman', 'minecraft:enchanted_golden_apple', 'minecraft:lapis_block')
  // nether stars and elytras where they say nothing about the talisman
  swap('talismans/diamond_talisman', 'minecraft:nether_star', C('steel_beam'))
  swap('talismans/redstone_talisman', 'minecraft:nether_star', C('redstone_control_module'))
  swap('talismans/storm_talisman', 'minecraft:nether_star', C('copper_coil'))
  swap('talismans/apple_talisman', 'minecraft:nether_star', 'minecraft:golden_apple')
  swap('talismans/mooshroom_talisman', 'minecraft:nether_star', 'minecraft:mushroom_stew')
  swap('talismans/shulker_talisman', 'minecraft:nether_star', 'minecraft:shulker_shell')
  swap('talismans/shulker_talisman', 'minecraft:elytra', 'minecraft:shulker_shell')
  swap('talismans/void_talisman', 'minecraft:elytra', 'minecraft:ender_pearl')
  // parts of the factory that fit: 64 blocks of reach wait for the Robot Arm of stage 6
  swap('talismans/architect_talisman', 'minecraft:ender_pearl', C('robot_arm'))
  swap('talismans/iron_golem_talisman', 'minecraft:piston', C('small_piston'))

  // --- Forces with room for something else than talismans
  const force = (name, tier, pattern, talismans, key) => {
    const all = Object.assign({ B: F(`talisman_base_${tier}`), E: ENERGY }, key)
    Object.keys(talismans).forEach(k => { all[k] = F(`${talismans[k]}_talisman`) })
    shaped(F(`forces/force_of_${name}`), F(`force_of_${name}`), pattern, all)
  }
  force('nature', 'epic', ['XaE', 'bBc', 'EdX'],
    { a: 'air', b: 'water', c: 'fire', d: 'earth' }, { X: T('naga_scale') })
  force('overworld', 'epic', ['abc', 'EBX', 'def'],
    { a: 'amethyst', b: 'gold', c: 'emerald', d: 'lapis', e: 'redstone', f: 'diamond' }, { X: T('carminite') })
  force('explorer', 'epic', ['abc', 'XBX', 'dEe'],
    { a: 'enderman', b: 'spectral', c: 'arctic', d: 'glowstone', e: 'architect' }, { X: T('alpha_yeti_fur') })
  force('warrior', 'legendary', ['abc', 'XBX', 'dEe'],
    { a: 'cactus', b: 'thorny', c: 'void', d: 'battle', e: 'iron_golem' }, { X: T('knightmetal_ingot') })
  force('mystic', 'legendary', ['abc', 'EBX', 'def'],
    { a: 'vampiric', b: 'shulker', c: 'undying', d: 'enchanting', e: 'librarian', f: 'witch' }, { X: T('exanimate_essence') })

  // --- Halves of the Souls: the same wings and trinkets, and one piece of a boss or two
  const half = (id, items, bosses) => {
    event.remove({ id: checked(F(`souls/${id}`)) })
    event.shapeless(F(id), items.map(F).concat(bosses, [ENERGY])).id(F(`souls/${id}`))
  }
  half('soul_of_flight_mastery_1', ['ancient', 'astral', 'dusty', 'frozen', 'ghastly', 'wither'].map(n => `${n}_wings_elytra`)
    .concat(['volcanic_ash_elytra']), [K('gauntlet_of_guard')])
  half('soul_of_flight_mastery_2', ['blazing', 'dragon', 'enchanted', 'ender', 'forest', 'phantom'].map(n => `${n}_wings_elytra`)
    .concat(['oceans_fins_elytra']), [T('fiery_tears')])
  half('soul_of_colossus_1', ['ankh_shield', 'bee_cloak', 'pocket_mirror', 'shiny_stone', 'star_veil', 'worm_scarf'],
    [K('ancient_metal_block'), T('knightmetal_ingot')])
  half('soul_of_colossus_2', ['brain_of_confusion', 'charm_of_myths', 'frozen_shield', 'hand_warmer', 'hero_shield', 'obsidian_horseshoe'],
    [K('lava_power_cell'), K('ignitium_ingot')])
  half('soul_of_supersonic_1', ['blessed_apple', 'brain_scrambler', 'bundle_of_horseshoe_balloons', 'flying_carpet', 'master_ninja_gear',
    'mechanical_cart'], [K('essence_of_the_storm'), K('witherite_block')])
  half('soul_of_supersonic_2', ['aeolus_boots', 'amber_horseshoe_balloon', 'ancient_horn', 'reindeer_bells', 'shield_of_cthulhu',
    'sweetheart_necklace'], [K('cursium_ingot'), K('abyssal_egg')])

  // --- Souls
  const soul = (name, corner, side) => shaped(F(`souls/${name}`), F(name), ['C1C', 'SBS', 'C2C'],
    { C: C(corner), S: C(side), B: F('talisman_base_ultimate'), 1: F(`${name}_1`), 2: F(`${name}_2`) })
  soul('soul_of_flight_mastery', 'lightweight_frame', 'rotor_blade')
  soul('soul_of_supersonic', 'turbine_blade', 'large_advanced_motor')
  soul('soul_of_colossus', 'carbon_composite', 'advanced_pump')

  // --- Wings
  swap('wings/dragon_wings_elytra', 'minecraft:dragon_egg', 'minecraft:dragon_breath')
  swap('wings/wither_wings_elytra', 'minecraft:nether_star', 'minecraft:wither_rose')
  event.shaped('minecraft:elytra', ['MLM', 'CDC', 'M M'], {
    M: 'minecraft:phantom_membrane', L: C('lightweight_frame'), C: C('carbon_composite'), D: 'minecraft:dragon_breath',
  }).id('fabcraft:elytra')

  // --- Trinkets of the dungeon
  const trinket = (name, parts) => event.shapeless(F(name), [ENERGY].concat(parts)).id(`fabcraft:talismans/${name}`)
  const of = (count, item) => Array(count).fill(item)
  // Soul of Colossus, otherwise in the chests
  trinket('ankh_shield', of(4, C('titanium_casing')).concat(of(2, 'minecraft:golden_apple')))
  trinket('bee_cloak', of(4, C('carbon_fibre')).concat(of(4, 'minecraft:honeycomb')))
  trinket('pocket_mirror', of(4, C('polished_wafer')).concat(of(2, '#c:ingots/gold')))
  trinket('shiny_stone', [C('silicon_boule')].concat(of(4, 'minecraft:glowstone')))
  trinket('star_veil', of(4, C('carbon_fibre')).concat(['minecraft:nether_star']))
  trinket('worm_scarf', of(4, C('carbon_fibre')).concat(of(4, 'minecraft:red_wool')))
  trinket('brain_of_confusion', of(2, C('processing_unit')).concat(of(4, 'minecraft:fermented_spider_eye')))
  trinket('charm_of_myths', [C('advanced_pump')].concat(of(2, 'minecraft:ghast_tear'), of(2, '#c:ingots/gold')))
  trinket('frozen_shield', of(4, C('titanium_casing')).concat(of(4, 'minecraft:blue_ice')))
  trinket('hand_warmer', [C('medium_heat_exchanger')].concat(of(4, '#c:leathers'), of(2, 'minecraft:blaze_powder')))
  trinket('hero_shield', of(4, C('titanium_casing')).concat(of(2, T('knightmetal_ingot'))))
  trinket('obsidian_horseshoe', of(4, '#c:plates/titanium').concat(of(4, 'minecraft:obsidian')))
  // Soul of Supersonic, otherwise on the guards
  trinket('blessed_apple', of(2, C('lightweight_frame')).concat(['minecraft:golden_apple']))
  trinket('brain_scrambler', of(2, C('processing_unit')).concat(of(2, C('sensor'))))
  trinket('bundle_of_horseshoe_balloons', of(4, C('vulcanized_rubber')).concat(of(3, '#c:plates/titanium')))
  trinket('flying_carpet', of(2, C('rotor_blade')).concat(of(4, 'minecraft:red_carpet')))
  trinket('master_ninja_gear', of(4, C('carbon_fibre')).concat(of(2, 'minecraft:echo_shard')))
  trinket('mechanical_cart', of(2, C('advanced_motor')).concat(['minecraft:minecart'], of(4, 'minecraft:powered_rail')))
  trinket('aeolus_boots', of(2, C('lightweight_frame')).concat(of(4, '#c:leathers'), of(2, 'minecraft:feather')))
  trinket('amber_horseshoe_balloon', of(4, C('vulcanized_rubber')).concat(of(2, '#c:plates/titanium'), ['minecraft:honey_block']))
  trinket('ancient_horn', of(4, C('turbine_blade')).concat(of(2, 'minecraft:copper_block')))
  trinket('reindeer_bells', of(4, C('spring')).concat([C('lightweight_frame'), 'minecraft:bell']))
  trinket('shield_of_cthulhu', of(4, C('titanium_casing')).concat([C('large_motor')], of(2, 'minecraft:ender_eye')))
  trinket('sweetheart_necklace', of(2, C('sensor')).concat(of(4, '#c:ingots/gold'), ['minecraft:ghast_tear']))
})
