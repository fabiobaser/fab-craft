/** Recipes as the wiki shows them on the item pages (Made by, Used in). plugins/recipes.ts reads them. */

/** One slot of a recipe: an item, a tag or a text (fluids, which have no id in the pages) */
export type Stack = {
  id?: string;
  tag?: string;
  text?: string;
  count?: number;
  /** Amount with unit, such as "144 mB" */
  amount?: string;
  /** Chance in percent, below 100 */
  chance?: number;
};

export type Recipe = {
  /** Id of the data pack recipe */
  id?: string;
  kind: 'shaped' | 'shapeless' | 'smelting' | 'machine' | 'harvest' | 'crossbreeding';
  /** The block that makes it: a machine, a crafting table, a furnace, crop sticks */
  by?: string;
  /** Icon URL when there is no `by`, such as the icon of a recipe category of the dump */
  byIcon?: string;
  /** What the recipe is, such as "Crafting" or "Blast Furnace" */
  label: string;
  /** Page that describes it */
  page?: string;
  /** Shaped crafting: rows of the pattern; null is an empty slot */
  grid?: (Stack | null)[][];
  inputs: Stack[];
  outputs: Stack[];
  /** Further facts, such as "Time: 15 s" */
  info: string[];
};

/** Items in a stack list, for Made by and Used in */
export function stackIds(stacks: Stack[]): string[] {
  return stacks.flatMap((s) => (s.id ? [s.id] : []));
}

export function madeBy(recipes: Recipe[], id: string): Recipe[] {
  return recipes.filter((r) => r.outputs.some((s) => s.id === id));
}

export function usedIn(recipes: Recipe[], id: string, tags: Record<string, string[]>): Recipe[] {
  const uses = (s: Stack) => s.id === id || (s.tag !== undefined && (tags[s.tag] ?? []).includes(id));
  return recipes.filter((r) => r.inputs.some(uses) || r.grid?.some((row) => row.some((s) => s && uses(s))));
}
