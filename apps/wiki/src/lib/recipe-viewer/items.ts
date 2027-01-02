import type {Recipe, Stack} from './dump';

export interface Item {
  key: string;
  /** Address of the item in the Recipe Viewer */
  link: ItemLink;
  stack: Stack;
  name: string;
  /** All recipes that make the item, in dump order */
  recipes: Recipe[];
}

/** The same item is the same kind, id and components; the amount does not count. */
export function stackKey(stack: Stack): string {
  return JSON.stringify([stack.kind, stack.id ?? [stack.otherType, stack.name, stack.icon], stack.components]);
}

/** `minecraft:cake` is item/minecraft/cake; variants with components add a hash of them. */
export interface ItemLink {
  kind: Stack['kind'];
  namespace: string;
  path: string;
  variant?: string;
}

/** The address of an item in the Recipe Viewer, below the viewer's own URL */
export function itemQuery({kind, namespace, path, variant}: ItemLink): string {
  const item = `item=${encodeURIComponent(`${kind}/${namespace}/${path}`)}`;
  return variant ? `?${item}&variant=${variant}` : `?${item}`;
}

/** Reads the item address from a location's search string */
export function parseItemQuery(search: string): ItemLink | undefined {
  const params = new URLSearchParams(search);
  const item = params.get('item');
  if (!item) return undefined;
  const [kind, namespace, ...path] = item.split('/');
  return {kind: kind as Stack['kind'], namespace, path: path.join('/'), variant: params.get('variant') ?? undefined};
}

/** JSON with sorted keys: the order of the components must not change the link. */
function canonical(value: unknown): string {
  return JSON.stringify(value, (_, v: unknown) =>
    v && typeof v === 'object' && !Array.isArray(v) ? Object.fromEntries(Object.entries(v).sort()) : v,
  );
}

/** FNV-1a */
function hash(text: string): string {
  let value = 0x811c9dc5;
  for (let i = 0; i < text.length; i++) value = Math.imul(value ^ text.charCodeAt(i), 0x01000193);
  return `h${(value >>> 0).toString(16).padStart(8, '0')}`;
}

/** The link depends only on the item, not on the dump. */
export function linkOf({kind, id, name, otherType, components}: Stack): ItemLink {
  // Stacks without a registry id (some "other" stacks) are addressed by name and Java class.
  const [namespace, ...path] = id?.split(':') ?? ['_', (name ?? '').toLowerCase().replace(/[^a-z0-9]+/g, '-')];
  const variant = id ? components && hash(canonical(components)) : hash(canonical([otherType, components]));
  return {kind, namespace, path: path.join(':'), variant: variant ?? undefined};
}

export function findByLink(items: readonly Item[], link: ItemLink): Item | undefined {
  return items.find(
    (item) =>
      item.link.kind === link.kind &&
      item.link.namespace === link.namespace &&
      item.link.path === link.path &&
      item.link.variant === link.variant,
  );
}

/**
 * For Mekanism, the viewers list as catalysts the items the machine gets the needed chemical from (and a chemical tank).
 * They are no further ingredient: the chemical is already an input.
 */
function withoutChemicalSupply(recipe: Recipe): Recipe {
  if (!recipe.category.startsWith('mekanism:')) return recipe;
  const catalysts = recipe.catalysts.filter((slot) => !slot.options.some((o) => o.id === 'mekanism:basic_chemical_tank'));
  return catalysts.length === recipe.catalysts.length ? recipe : {...recipe, catalysts};
}

/** All items that some recipe makes, sorted by name */
export function buildItems(recipes: readonly Recipe[]): Item[] {
  const items = new Map<string, Item>();
  for (const recipe of recipes.map(withoutChemicalSupply)) {
    for (const stack of recipe.outputs) {
      const key = stackKey(stack);
      let item = items.get(key);
      if (!item) {
        item = {key, link: linkOf(stack), stack, name: stack.name ?? stack.id ?? '?', recipes: []};
        items.set(key, item);
      }
      // A recipe can have the same item in more than one output slot.
      if (item.recipes.at(-1) !== recipe) item.recipes.push(recipe);
    }
  }
  return Array.from(items.values()).sort((a, b) => a.name.localeCompare(b.name, 'en'));
}

/** Matches in name or id; exact names first, then names that start with the query */
export function searchItems(items: readonly Item[], query: string): readonly Item[] {
  const needle = query.trim().toLowerCase();
  if (!needle) return items;
  const rank = ({name}: Item) => {
    const lower = name.toLowerCase();
    return lower === needle ? 0 : lower.startsWith(needle) ? 1 : 2;
  };
  return items
    .filter((item) => `${item.name} ${item.stack.id ?? ''}`.toLowerCase().includes(needle))
    .sort((a, b) => rank(a) - rank(b));
}
