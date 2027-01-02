import type {Recipe, Stack} from './dump';

/** What is mined or grown in the world; as an ingredient it is not broken down further. */
const NATURAL_IDS = new Set(
  [
    'sand', 'red_sand', 'gravel', 'dirt', 'clay_ball', 'stone', 'cobblestone', 'deepslate', 'cobbled_deepslate',
    'netherrack', 'obsidian', 'sugar_cane', 'wheat',
  ].map((name) => `minecraft:${name}`),
);

export function isNatural(stack: Stack): boolean {
  const id = stack.id ?? '';
  return NATURAL_IDS.has(id) || /:raw_|_ore$|_log$/.test(id);
}

/** By category, lower is simpler. Everything else is in the middle. */
const CATEGORY_RANK: Record<string, number> = {
  'minecraft:crafting': 0,
  'minecraft:smelting': 1,
  'mekanism:smelting': 1,
  'minecraft:blasting': 2,
  'mekanism:enriching': 2,
  'mekanism:crushing': 2,
  // Happens in the machine itself, unlike oxidizing in a machine of its own.
  'mekanism:chemical_conversion': 2,
  'emi:world_interaction': 4,
  // Taking apart what exists, and late machines
  'mekanism:sawing': 8,
  'mekanism:nucleosynthesizing': 8,
};
const DEFAULT_RANK = 3;
/** Other pages of EMI and JEI themselves: anvil, grindstone, fuel … */
const MAKES_NOTHING = /^(emi:|jei:|minecraft:(anvil|grindstone|brewing|compostable|fuel|tag_recipes\/.*)$)/;

/** Smelting tools and armour is recycling. */
const GEAR = /_(sword|pickaxe|paxel|axe|shovel|hoe|helmet|chestplate|leggings|boots|horse_armor)$/;
const LAST_RESORT = 8;

function categoryRank({category, inputs}: Recipe): number {
  if (/smelting|blasting/.test(category) && GEAR.test(inputs[0]?.options[0].id ?? '')) return LAST_RESORT;
  return CATEGORY_RANK[category] ?? (MAKES_NOTHING.test(category) ? 9 : DEFAULT_RANK);
}

/** Whether the recipe counts as a real source of an item, not only as a last resort */
export function isRegularSource(recipe: Recipe): boolean {
  return categoryRank(recipe) < LAST_RESORT;
}

/**
 * Order: category, then as many mined ingredients as possible, raw material before ore, enriched material first.
 * Otherwise dump order.
 */
export function bySimplicity(a: Recipe, b: Recipe): number {
  const processed = (recipe: Recipe) => recipe.inputs.filter((slot) => !slot.options.some(isNatural)).length;
  const ores = (recipe: Recipe) => recipe.inputs.filter((slot) => slot.options[0].id?.endsWith('_ore')).length;
  // Enriched material gives several times the chemical per raw material.
  const plain = (recipe: Recipe) => recipe.inputs.filter((slot) => !slot.options[0].id?.startsWith('mekanism:enriched_')).length;
  return categoryRank(a) - categoryRank(b) || processed(a) - processed(b) || ores(a) - ores(b) || plain(a) - plain(b);
}
