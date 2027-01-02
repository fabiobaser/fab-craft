import fs from 'node:fs';
import path from 'node:path';
import {isChemical} from '../src/lib/recipe-viewer/recipeGraph';
import type {Recipe, Stack} from '../src/lib/recipes';

/**
 * Recipes for the item pages from the recipe dump that `npm run import-recipes` puts into static/recipes/: every
 * recipe JEI or EMI knows that makes or uses an item of the wiki's mods.
 *
 * Recipe categories of the mods themselves and of Multiblocked2 are left out: the wiki reads those from the mods'
 * data files and the machine pages, which say more (time, power, genes).
 */
export type DumpRecipes = {
  recipes: Recipe[];
  /** Ids of the dump's recipes, so that the wiki's own copy of a data pack recipe is dropped */
  recipeIds: Set<string>;
  /** Names and icons of all items of the dump */
  items: Record<string, {name: string; icon?: string}>;
  /** Items the Recipe Viewer can plan: all that a recipe of the dump makes */
  plannable: Set<string>;
  /** Item tags of the kept recipes' slots with their items, for Used in */
  tags: Record<string, string[]>;
};

const SKIPPED_NAMESPACES = ['mbd2'];

const STATIONS: Record<string, {by: string; kind: Recipe['kind']}> = {
  'minecraft:crafting': {by: 'minecraft:crafting_table', kind: 'shapeless'},
  'minecraft:smelting': {by: 'minecraft:furnace', kind: 'smelting'},
  'minecraft:blasting': {by: 'minecraft:blast_furnace', kind: 'smelting'},
  'minecraft:smoking': {by: 'minecraft:smoker', kind: 'smelting'},
  'minecraft:campfire_cooking': {by: 'minecraft:campfire', kind: 'smelting'},
};

type DumpStack = {kind: string; id: string | null; amount: number; chance: number; otherType: string | null; name: string | null; icon: string | null};
type DumpSlot = {amount: number; options: DumpStack[]; tag: string | null};
type DumpRecipe = {
  id: string | null;
  category: string;
  inputs: DumpSlot[];
  catalysts: DumpSlot[];
  outputs: DumpStack[];
  backingRecipe: {id: string; serializer: string | null; json: any} | null;
};

export function readDumpRecipes(staticDir: string, namespaces: string[], baseUrl: string): DumpRecipes | undefined {
  const file = path.join(staticDir, 'recipes', 'dump.json');
  if (!fs.existsSync(file)) return undefined;
  const dump = JSON.parse(fs.readFileSync(file, 'utf8'));
  const categories = new Map<string, {name: string | null; icon: string | null}>(dump.categories.map((c: any) => [c.id, c]));
  const iconUrl = (icon: string | null) => (icon ? `${baseUrl}recipes/icons/${icon}` : undefined);
  const ours = (stack: DumpStack) => namespaces.includes(stack.id?.split(':')[0] ?? '');
  const skipped = new Set([...namespaces, ...SKIPPED_NAMESPACES]);

  const result: DumpRecipes = {recipes: [], recipeIds: new Set(), items: {}, plannable: new Set(), tags: {}};
  // A slot uses an item when it shows it, or when it is a tag with the item. Other slots with many options (such as
  // "any fluid container") would make every option look used.
  const uses = (slot: DumpSlot) => (slot.tag ? slot.options.some(ours) : ours(slot.options[0]));
  const remember = (stack: DumpStack) => {
    if (stack.kind === 'item' && stack.id && stack.name) result.items[stack.id] ??= {name: stack.name, icon: iconUrl(stack.icon)};
  };

  for (const recipe of dump.recipes as DumpRecipe[]) {
    for (const output of recipe.outputs) if (output.kind === 'item' && output.id) result.plannable.add(output.id);
    recipe.outputs.forEach(remember);
    recipe.inputs.forEach((slot) => slot.options.forEach(remember));
    const id = recipe.backingRecipe?.id ?? recipe.id;
    if (id) result.recipeIds.add(id);
    if (skipped.has(recipe.category.split(':')[0])) continue;
    const slots = [...recipe.inputs, ...recipe.catalysts];
    if (!recipe.outputs.some(ours) && !slots.some(uses)) continue;
    // A block that drops itself is no recipe worth a card.
    const outputIds = new Set(recipe.outputs.map((o) => o.id));
    if (recipe.inputs.length > 0 && recipe.inputs.every((slot) => outputIds.has(slot.options[0].id))) continue;
    for (const slot of slots) {
      if (slot.tag && slot.options[0].kind === 'item') {
        result.tags[slot.tag] = Array.from(new Set([...(result.tags[slot.tag] ?? []), ...slot.options.flatMap((o) => (o.id ? [o.id] : []))]));
      }
    }

    const category = categories.get(recipe.category);
    const station = STATIONS[recipe.category];
    const shaped = recipe.backingRecipe?.serializer === 'minecraft:crafting_shaped' ? recipe.backingRecipe.json : undefined;
    const grid = shaped?.pattern && shaped.key ? gridOf(shaped) : undefined;
    result.recipes.push({
      kind: grid ? 'shaped' : (station?.kind ?? 'machine'),
      by: station?.by,
      byIcon: station ? undefined : iconUrl(category?.icon ?? null),
      label: category?.name ?? recipe.category,
      grid,
      inputs: recipe.inputs.map(slotStack),
      outputs: recipe.outputs.map(stackOf),
      info: recipe.catalysts.map((slot) => `Needs ${slotName(slot)} (not consumed)`),
    });
  }
  // Items of the quest book whose recipes the import leaves out
  for (const [id, {name, icon}] of Object.entries((dump.questItems ?? {}) as Record<string, {name: string; icon: string | null}>)) {
    result.items[id] ??= {name, icon: iconUrl(icon)};
  }
  return result;
}

function quantity(stack: DumpStack, amount: number): string | undefined {
  const measured = stack.kind === 'fluid' || isChemical(stack.otherType);
  if (!measured) return undefined;
  return amount >= 1000 ? `${+(amount / 1000).toFixed(3)} B` : `${amount} mB`;
}

function stackOf(stack: DumpStack): Stack {
  const amount = quantity(stack, stack.amount);
  const chance = stack.chance < 1 ? Math.round(stack.chance * 10000) / 100 : undefined;
  if (stack.kind !== 'item') return {text: stack.name ?? stack.id ?? '?', amount, chance};
  return {id: stack.id ?? undefined, text: stack.id ? undefined : (stack.name ?? '?'), count: stack.amount > 1 ? stack.amount : undefined, chance};
}

function slotStack(slot: DumpSlot): Stack {
  const first = slot.options[0];
  if (slot.tag && first.kind === 'item') return {tag: slot.tag, count: slot.amount > 1 ? slot.amount : undefined};
  return stackOf({...first, amount: slot.amount});
}

function slotName(slot: DumpSlot): string {
  return slot.tag ? `#${slot.tag}` : (slot.options[0].name ?? slot.options[0].id ?? '?');
}

/** The crafting grid of a shaped recipe, from the JSON the export rebuilt */
function gridOf(json: {pattern: string[]; key: Record<string, any>}): (Stack | null)[][] {
  const ingredient = (value: any): Stack => {
    const first = Array.isArray(value) ? value[0] : value;
    return first?.tag ? {tag: first.tag} : {id: first?.item ?? String(first)};
  };
  return json.pattern.map((row) => [...row].map((c) => (c === ' ' ? null : ingredient(json.key[c]))));
}
