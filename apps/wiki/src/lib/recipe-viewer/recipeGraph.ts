import {MarkerType, type Edge, type Node} from '@xyflow/react';
import type {Recipe, Slot, Stack} from './dump';
import {recipeName, type Categories} from './categories';
import {stackKey, type Item} from './items';
import {bySimplicity, isNatural, isRegularSource} from './preference';

/** A slot that takes other items as well. */
export interface Group {
  /** The same for all slots with the same choice, see `groupKey` */
  key: string;
  /** Tag id, if the viewer knows the slot as a tag */
  tag: string | null;
  /** All stacks the slot takes, the item itself included */
  options: readonly Stack[];
}

export type StackNodeData = {
  label: string;
  /** Registry id, as tooltip */
  id?: string;
  icon?: string | null;
  detail: string;
  /** `detail` with shortened numbers for the node; the inspector shows `detail` */
  shortDetail?: string;
  /** `excess`: what a recipe leaves over */
  role: 'input' | 'intermediate' | 'recipe' | 'output' | 'excess';
  /** An intermediate marked as input; the plan treats it as a raw material (`role: 'input'`) */
  usedAsInput?: boolean;
  /** Components of the stack, only for item nodes */
  components?: Stack['components'];
  /** Only the target: the amount the plan is for */
  targetAmount?: number;
  /** Only the target: unit of `targetAmount` */
  unit?: string;
  /** Only recipe nodes: the item (`stackKey`) made here, and the recipe for it */
  product?: string;
  recipe?: Recipe;
  /** Only recipe nodes: how often the recipe runs */
  runs?: number;
  /** Only recipe nodes: all recipes in the dump that make the item */
  alternatives?: readonly Recipe[];
  /** Only ingredients: groups through which the item can be swapped in the slots of its consumers */
  groups?: Group[];
};
/** Chosen item (`stackKey`) per group (`Group.key`) */
export type Choices = ReadonlyMap<string, string>;

export interface PlanOptions {
  /** Wanted amount of the target; without it the yield of one run */
  amount?: number;
  /** Names and icons of the recipe nodes */
  categories?: Categories;
  choices?: Choices;
  /** Preferred item (`stackKey`) per group (`defaultKey`); `choices` come first */
  defaults?: Choices;
  /** Items (`stackKey`) that are not broken down further */
  inputs?: ReadonlySet<string>;
  /** Preferred recipe (`Recipe.key`) per item (`stackKey`); `recipes` come first */
  recipeDefaults?: Choices;
  /** Chosen recipe per item (`stackKey`) */
  recipes?: ReadonlyMap<string, Recipe>;
}
export type StackNode = Node<StackNodeData, 'stack'>;
/** `quantity`: amount per run of the recipe at the edge; for `excess` the whole excess */
export type StackEdge = Edge<{quantity: string; catalyst: boolean; excess?: boolean}>;

const COLUMN = 340;
const ROW = 130;

interface Ingredient {
  key: string;
  stack: Stack;
  amount: number;
  /** Catalysts are not used up, so they are not multiplied by the number of runs. */
  catalyst: boolean;
  /** Slots of the recipe this item was chosen for */
  slots: Slot[];
}

interface Step {
  key: string;
  stack: Stack;
  recipe?: Recipe;
  ingredients: Ingredient[];
}

/** The only item a recipe uses, if it is one */
function soleInput(recipe: Recipe): {key: string; amount: number} | undefined {
  const keys = new Set(recipe.inputs.map((slot) => stackKey(slot.options[0])));
  if (keys.size !== 1) return undefined;
  return {key: Array.from(keys)[0], amount: recipe.inputs.reduce((sum, slot) => sum + slot.amount, 0)};
}

/** Expected amount of the item per run */
export function yieldOf(recipe: Recipe, key: string): number {
  return recipe.outputs.reduce((sum, o) => (stackKey(o) === key ? sum + o.amount * o.chance : sum), 0);
}

/**
 * Recipes there and back (block ⇄ ingot, hay bale ⇄ wheat) are no source: only the direction away from the item that
 * can also be made otherwise is allowed, and without one only packing.
 */
function conversionFilter(items: ReadonlyMap<string, Item>) {
  const isConversion = (key: string, recipe: Recipe) => {
    const input = soleInput(recipe);
    return !!input && !!items.get(input.key)?.recipes.some((back) => soleInput(back)?.key === key);
  };
  const hasOtherSource = (key: string) =>
    !!items.get(key)?.recipes.some((recipe) => isRegularSource(recipe) && !isConversion(key, recipe));

  return (key: string, recipe: Recipe) => {
    if (!isConversion(key, recipe)) return true;
    const input = soleInput(recipe)!;
    return hasOtherSource(input.key) || (!hasOtherSource(key) && input.amount > yieldOf(recipe, key));
  };
}

function groupKey({tag, options}: Slot): string {
  return JSON.stringify([tag, Array.from(new Set(options.map(stackKey))).sort()]);
}

/** The automatic choice of a group: the shortest id, the first on a tie; without id last */
export function automaticOption(options: readonly Stack[]): Stack | undefined {
  const length = ({id}: Stack) => id?.length ?? Infinity;
  return options.length ? options.reduce((best, option) => (length(option) < length(best) ? option : best)) : undefined;
}

/** The recipe a plan takes without choice and default, as long as it closes no loop there */
export function automaticRecipe({key, recipes}: Item, items: ReadonlyMap<string, Item>): Recipe | undefined {
  const allowed = conversionFilter(items);
  return recipes.toSorted(bySimplicity).find((recipe) => yieldOf(recipe, key) > 0 && allowed(key, recipe));
}

/** Key of a default: a tag stays the same even when the mods change its items. */
export function defaultKey(slot: Slot | Group): string {
  if (slot.tag) return JSON.stringify(['tag', slot.options[0].kind, slot.tag]);
  return 'key' in slot ? slot.key : groupKey(slot);
}

/** All groups of the dump, one per default; `key` is the `defaultKey` here */
export function allGroups(items: readonly Item[]): Group[] {
  const recipes = new Set(items.flatMap((item) => item.recipes));
  const slots = Array.from(recipes).flatMap((recipe) => [...recipe.inputs, ...recipe.catalysts]);
  const groups = new Map<string, Group>();
  for (const group of groupsOf(slots)) {
    const key = defaultKey(group);
    const options = new Map([...(groups.get(key)?.options ?? []), ...group.options].map((option) => [stackKey(option), option]));
    groups.set(key, {key, tag: group.tag, options: Array.from(options.values())});
  }
  return Array.from(groups.values());
}

/**
 * Breaks each needed item down once, with the chosen recipe, otherwise its simplest one that closes no loop.
 * The result is sorted topologically: each item comes before its ingredients.
 */
function resolveSteps(
  root: Item,
  items: ReadonlyMap<string, Item>,
  {choices = new Map(), defaults = new Map(), inputs = new Set(), recipes = new Map(), recipeDefaults = new Map()}: PlanOptions,
): Step[] {
  const allowed = conversionFilter(items);
  const done = new Set<string>();
  const path = new Set<string>();
  const steps: Step[] = [];

  /** Per slot an option that is not being made right now: the chosen one, then the default, else the automatic one */
  const pick = (slot: Slot) => {
    const free = slot.options.filter((option) => !path.has(stackKey(option)));
    const choice = choices.size > 0 && slot.options.length > 1 ? choices.get(groupKey(slot)) : undefined;
    const preferred = defaults.size > 0 && slot.options.length > 1 ? defaults.get(defaultKey(slot)) : undefined;
    const find = (key: string | undefined) => (key ? free.find((option) => stackKey(option) === key) : undefined);
    return find(choice) ?? find(preferred) ?? automaticOption(free);
  };

  const visit = (key: string, stack: Stack) => {
    if (done.has(key)) return;
    path.add(key);
    // What is mined and what is marked as input stays a raw material, unless it is the item looked for.
    const candidates = key !== root.key && (isNatural(stack) || inputs.has(key)) ? [] : (items.get(key)?.recipes ?? []);
    const works = (r: Recipe) => yieldOf(r, key) > 0 && [...r.inputs, ...r.catalysts].every(pick);
    const preferred = candidates.find((r) => r.key === recipeDefaults.get(key));
    // A deliberate choice may also be a conversion recipe.
    const recipe =
      [recipes.get(key), preferred].find((r) => r && candidates.includes(r) && works(r)) ??
      candidates.toSorted(bySimplicity).find((r) => allowed(key, r) && works(r));

    const ingredients = new Map<string, Ingredient>();
    const add = (slot: Slot, catalyst: boolean) => {
      const option = pick(slot)!;
      const id = stackKey(option);
      const existing = ingredients.get(id);
      if (existing) {
        existing.amount += slot.amount;
        existing.slots.push(slot);
      } else ingredients.set(id, {key: id, stack: option, amount: slot.amount, catalyst, slots: [slot]});
    };
    recipe?.inputs.forEach((slot) => add(slot, false));
    recipe?.catalysts.forEach((slot) => add(slot, true));
    for (const ingredient of ingredients.values()) visit(ingredient.key, ingredient.stack);

    path.delete(key);
    done.add(key);
    steps.push({key, stack, recipe, ingredients: Array.from(ingredients.values())});
  };

  visit(root.key, root.stack);
  return steps.reverse();
}

/** The slots with alternatives, each choice once */
function groupsOf(slots: Iterable<Slot>): Group[] {
  const groups = new Map<string, Group>();
  for (const slot of slots) {
    const unique = new Map(slot.options.map((option) => [stackKey(option), option]));
    if (unique.size < 2) continue;
    const key = groupKey(slot);
    groups.set(key, {key, tag: slot.tag, options: Array.from(unique.values())});
  }
  return Array.from(groups.values());
}

/** Mekanism's class in a dump made with EMI or with JEI */
export const isChemical = (otherType?: string | null): boolean => /\.Chemical(Emi)?Stack$/.test(otherType ?? '');

/** Fluids and Mekanism chemicals are measured in mB, from 1000 mB in B; everything else in pieces. */
export function quantity({kind, otherType}: Stack, amount: number, format: (n: number) => string = String): string {
  if (kind !== 'fluid' && !isChemical(otherType)) return `${format(amount)}×`;
  return amount >= 1000 ? `${format(amount / 1000)} B` : `${format(amount)} mB`;
}

/** From 1000 cut to three digits, such as 100200 → `+100k`; the `+` stands for the rest left out. */
function compact(n: number): string {
  if (n < 1000) return String(n);
  const [unit, suffix] = n >= 1e9 ? [1e9, 'G'] : n >= 1e6 ? [1e6, 'M'] : [1e3, 'k'];
  const factor = n >= 100 * unit ? 1 : n >= 10 * unit ? 10 : 100;
  const cut = Math.floor(n / (unit / factor)) / factor;
  return `${cut * unit < n ? '+' : ''}${cut}${suffix}`;
}

interface Excess {
  stack: Stack;
  amount: number;
  /** Depends on chance, so the amount is only the expected value */
  expected: boolean;
}

/**
 * What is left after all runs of a step: too much made, by-products and what stays behind like empty buckets.
 * `needed` is missing for the target without a wanted amount, whose whole yield is wanted.
 */
function excessOf({key, stack, recipe, ingredients}: Step, runs: number, needed: number | undefined): Map<string, Excess> {
  const excess = new Map<string, Excess>();
  const add = (stack: Stack, amount: number, expected = false) => {
    const id = stackKey(stack);
    const before = excess.get(id);
    excess.set(id, {stack, amount: (before?.amount ?? 0) + amount, expected: expected || !!before?.expected});
  };

  if (needed !== undefined) {
    const surplus = runs * yieldOf(recipe!, key) - needed;
    // Rounding rests of chance yields are no excess.
    if (surplus > 0.005) add(stack, surplus, recipe!.outputs.some((o) => o.chance < 1 && stackKey(o) === key));
  }
  for (const output of recipe!.outputs) {
    if (stackKey(output) !== key && output.chance > 0) add(output, output.amount * output.chance * runs, output.chance < 1);
  }
  for (const {stack: used, amount, catalyst} of ingredients) {
    const {remainder} = used;
    if (!catalyst && remainder && stackKey(remainder) !== stackKey(used)) add(remainder, remainder.amount * amount * runs);
  }
  return excess;
}

/**
 * The whole ingredient tree of an item: raw materials on the left, the target on the right. Each item is a node with
 * the total amount for the wanted amount of the target.
 */
export function buildRecipeGraph(
  root: Item,
  items: ReadonlyMap<string, Item>,
  options: PlanOptions = {},
): {nodes: StackNode[]; edges: StackEdge[]} {
  const steps = resolveSteps(root, items, options);

  // Amounts and columns from the target: all consumers are counted before the ingredient.
  const needed = new Map<string, number>(options.amount ? [[root.key, options.amount]] : []);
  const depth = new Map<string, number>([[root.key, 0]]);
  const runs = new Map<string, number>();
  for (const {key, recipe, ingredients} of steps) {
    if (!recipe) continue;
    const count = key === root.key && !options.amount ? 1 : Math.ceil((needed.get(key) ?? 0) / yieldOf(recipe, key));
    runs.set(key, count);
    for (const ingredient of ingredients) {
      const before = needed.get(ingredient.key) ?? 0;
      needed.set(ingredient.key, ingredient.catalyst ? Math.max(before, ingredient.amount) : before + ingredient.amount * count);
      depth.set(ingredient.key, Math.max(depth.get(ingredient.key) ?? 0, depth.get(key)! + 1));
    }
  }

  const nodes: StackNode[] = [];
  const {categories = new Map()} = options;
  const edges: StackEdge[] = [];
  /** Slots of the consumers of an item */
  const consumerSlots = new Map<string, Slot[]>();
  /** Rows of the consumers of an item */
  const consumerRows = new Map<string, number[]>();
  const height = (key: string) => {
    const rows = consumerRows.get(key) ?? [0];
    return rows.reduce((a, b) => a + b, 0) / rows.length;
  };
  const node = (id: string, column: number, row: number, data: StackNodeData): StackNode => ({
    id,
    type: 'stack',
    position: {x: column * COLUMN, y: row * ROW},
    data,
  });
  const connect = (
    source: string,
    target: string,
    quantity: string,
    {catalyst = false, excess = false, label}: {catalyst?: boolean; excess?: boolean; label?: string} = {},
  ) =>
    edges.push({
      id: `${source}>${target}`,
      source,
      target,
      label,
      markerEnd: {type: MarkerType.ArrowClosed},
      style: catalyst ? {strokeDasharray: '5 5'} : undefined,
      data: {quantity, catalyst, excess},
    });

  // Column by column from the target; nodes in the order of the height of their consumers.
  const maxDepth = Math.max(...Array.from(depth.values()));
  for (let level = 0; level <= maxDepth; level++) {
    const here = steps.filter((step) => depth.get(step.key) === level).sort((a, b) => height(a.key) - height(b.key));

    const column = -2 * level;
    // Excesses stand below what made them and need rows of their own.
    const blocks = here.map((step) => ({
      step,
      excess: step.recipe ? Array.from(excessOf(step, runs.get(step.key)!, needed.get(step.key))) : [],
    }));
    let nextRow = -(blocks.reduce((sum, {excess}) => sum + 1 + excess.length, 0) - 1) / 2;

    blocks.forEach(({step: {key, stack, recipe, ingredients}, excess}) => {
      const row = nextRow;
      nextRow += 1 + excess.length;
      const isRoot = key === root.key;
      const amount = needed.get(key) ?? (recipe ? yieldOf(recipe, key) : 1);
      nodes.push(
        node(key, column, row, {
          label: stack.name ?? stack.id ?? '?',
          id: stack.id ?? undefined,
          icon: stack.icon,
          detail: quantity(stack, amount),
          shortDetail: quantity(stack, amount, compact),
          role: isRoot ? 'output' : recipe ? 'intermediate' : 'input',
          targetAmount: isRoot ? amount : undefined,
          unit: isRoot ? quantity(stack, 1, () => '').trim() : undefined,
          usedAsInput: !isRoot && !!options.inputs?.has(key),
          components: stack.components,
          // Consumers are in flatter columns, so their slots are already collected.
          groups: groupsOf(consumerSlots.get(key) ?? []),
        }),
      );
      if (!recipe) return;
      const recipeNode = `recipe:${key}`;
      nodes.push(
        node(recipeNode, column - 1, row, {
          label: recipeName(categories, recipe),
          icon: categories.get(recipe.category)?.icon,
          detail: `${runs.get(key)}× run`,
          shortDetail: runs.get(key)! < 1000 ? undefined : `${compact(runs.get(key)!)} runs`,
          id: recipe.id ?? undefined,
          role: 'recipe',
          product: key,
          recipe,
          runs: runs.get(key),
          alternatives: items.get(key)!.recipes.filter((r) => yieldOf(r, key) > 0),
        }),
      );
      // With several outputs, each line says how much goes there.
      connect(recipeNode, key, quantity(stack, yieldOf(recipe, key)), {
        label: excess.length > 0 ? quantity(stack, amount, compact) : undefined,
      });
      excess.forEach(([excessKey, {stack, amount, expected}], index) => {
        const id = `excess:${key}:${excessKey}`;
        const rounded = Math.round(amount * 100) / 100;
        const prefix = expected ? '≈ ' : '';
        const total = prefix + quantity(stack, rounded);
        const shortTotal = prefix + quantity(stack, rounded, compact);
        nodes.push(
          node(id, column, row + index + 1, {
            label: stack.name ?? stack.id ?? '?',
            id: stack.id ?? undefined,
            icon: stack.icon,
            detail: `${total} excess`,
            shortDetail: `${shortTotal} excess`,
            role: 'excess',
            components: stack.components,
          }),
        );
        connect(recipeNode, id, total, {excess: true, label: shortTotal});
      });
      for (const ingredient of ingredients) {
        connect(ingredient.key, recipeNode, quantity(ingredient.stack, ingredient.amount), {catalyst: ingredient.catalyst});
        consumerRows.set(ingredient.key, [...(consumerRows.get(ingredient.key) ?? []), row]);
        consumerSlots.set(ingredient.key, [...(consumerSlots.get(ingredient.key) ?? []), ...ingredient.slots]);
      }
    });
  }

  return {nodes, edges};
}

/** The node, its whole ingredient tree and everything made from it */
export function lineage(id: string, edges: readonly Edge[]): ReadonlySet<string> {
  const visible = new Set([id]);
  for (const [from, to] of [
    ['target', 'source'],
    ['source', 'target'],
  ] as const) {
    const queue = new Set([id]);
    // A Set also yields the entries added while iterating.
    for (const current of queue) {
      for (const edge of edges) {
        if (edge[from] !== current) continue;
        queue.add(edge[to]);
        visible.add(edge[to]);
      }
    }
  }
  return visible;
}
