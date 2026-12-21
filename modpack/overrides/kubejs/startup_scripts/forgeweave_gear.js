// Tools, weapons and armor are made with Forgeweave. The gear of other mods that does the same job is switched off:
// server_scripts/forgeweave.js removes every recipe that makes it, client_scripts/forgeweave_gear.js hides it in EMI.
// The list is a global so that both scripts read the same one. IDs of items that do not exist are skipped there.
//
// Kept on purpose: Farmer's Delight knives (the cutting board needs c:tools/knife, which no Forgeweave tool has),
// AE2 cutting knives and wrenches, Create's cardboard sword and diving gear, Mekanism's Hazmat suit and MekaSuit,
// shears, fishing rods, flint and steel, the mace, the turtle shell and Mystical Agriculture's watering cans.

const VANILLA_TOOLS = ['sword', 'pickaxe', 'axe', 'shovel', 'hoe']
const ARMOR = ['helmet', 'chestplate', 'leggings', 'boots']
// concat instead of spread syntax, which Rhino does not know.
const MA_GEAR = VANILLA_TOOLS.concat(['sickle', 'scythe', 'bow', 'crossbow', 'shears'], ARMOR)
const MA_TIERS = ['inferium', 'prudentium', 'tertium', 'imperium', 'supremium', 'awakened_supremium']

const gear = []
const addAll = (prefixes, suffixes) =>
  prefixes.forEach(prefix => suffixes.forEach(suffix => gear.push(`${prefix}_${suffix}`)))

// Vanilla
addAll(['minecraft:wooden', 'minecraft:stone', 'minecraft:iron', 'minecraft:golden', 'minecraft:diamond',
  'minecraft:netherite'], VANILLA_TOOLS)
addAll(['minecraft:leather', 'minecraft:chainmail', 'minecraft:iron', 'minecraft:golden', 'minecraft:diamond',
  'minecraft:netherite'], ARMOR)
gear.push('minecraft:bow', 'minecraft:crossbow', 'minecraft:shield')

// Applied Energistics 2
addAll(['ae2:certus_quartz', 'ae2:nether_quartz', 'ae2:fluix'], VANILLA_TOOLS)
gear.push('ae2:fluix_upgrade_smithing_template')

// Create
addAll(['create:cardboard'], ARMOR)

// Mystical Agriculture
addAll(MA_TIERS.map(tier => `mysticalagriculture:${tier}`), MA_GEAR)
gear.push('mysticalagriculture:soulium_dagger', 'mysticalagriculture:passive_soulium_dagger',
  'mysticalagriculture:hostile_soulium_dagger', 'mysticalagriculture:creative_soulium_dagger')

// Mekanism
gear.push('mekanism:atomic_disassembler', 'mekanism:meka_tool', 'mekanism:electric_bow')

global.FORGEWEAVE_REPLACED_GEAR = gear
