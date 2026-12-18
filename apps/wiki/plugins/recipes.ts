import fs from 'node:fs';
import path from 'node:path';
import type {Recipe, Stack} from '../src/lib/recipes';

/**
 * The recipes of the mods, for the item pages:
 * - crafting and smelting recipes of `data/<namespace>/recipe`
 * - harvests and crossbreeding of Fab Crops (`data/<namespace>/fabcrops/crop` and `crossbreeding`)
 * - the machine recipes: the tables under `## Recipes` of the machine pages, since the Multiblocked2 recipe types are
 *   not yet in the repository. The machine is the first entry of the page's `items`.
 */
export function readDataRecipes(modDirs: string[], cropNames: Record<string, string>): Recipe[] {
  const recipes: Recipe[] = [];
  for (const modDir of modDirs) {
    const data = path.join(modDir, 'src/main/resources/data');
    if (!fs.existsSync(data)) continue;
    for (const ns of fs.readdirSync(data)) {
      const recipeDir = path.join(data, ns, 'recipe');
      for (const file of jsonFiles(recipeDir)) {
        const recipe = vanillaRecipe(JSON.parse(fs.readFileSync(file, 'utf8')));
        const id = `${ns}:${path.relative(recipeDir, file).replace(/\\/g, '/').replace(/\.json$/, '')}`;
        if (recipe) recipes.push({id, ...recipe});
      }
    }
    // Crops first, so that crossbreeding knows their seeds
    const crops = new Map<string, any>();
    for (const ns of fs.readdirSync(data)) {
      for (const file of jsonFiles(path.join(data, ns, 'fabcrops/crop'))) {
        crops.set(`${ns}:${path.basename(file, '.json')}`, JSON.parse(fs.readFileSync(file, 'utf8')));
      }
    }
    const seed = (crop: string): Stack => {
      const json = crops.get(crop);
      const name = cropNames[crop];
      return json?.seed ? {id: json.seed} : {id: 'fabcrops:seed', text: name ?? crop};
    };
    for (const [id, crop] of crops) {
      recipes.push({
        kind: 'harvest',
        by: 'fabcrops:crop_sticks',
        label: 'Harvest',
        inputs: [seed(id)],
        outputs: (crop.harvest ?? []).map((h: {item: string; count?: number}) => countOrChance(h.item, h.count ?? 1)),
        info: crop.growth_seconds ? [`Grows in ${duration(crop.growth_seconds)}`] : [],
      });
    }
    for (const ns of fs.readdirSync(data)) {
      for (const file of jsonFiles(path.join(data, ns, 'fabcrops/crossbreeding'))) {
        const json = JSON.parse(fs.readFileSync(file, 'utf8'));
        const info = [];
        if (json.chance !== undefined) info.push(`Chance: ${round(json.chance * 100)} %`);
        for (const [gene, range] of Object.entries<{min?: number; max?: number}>(json.requires ?? {})) {
          const name = gene[0].toUpperCase() + gene.slice(1);
          if (range.min !== undefined) info.push(`${name} at least ${range.min}`);
          if (range.max !== undefined) info.push(`${name} at most ${range.max}`);
        }
        recipes.push({
          kind: 'crossbreeding',
          by: 'fabcrops:crop_sticks',
          label: 'Crossbreeding',
          inputs: (json.parents ?? []).map(seed),
          outputs: [seed(json.result)],
          info,
        });
      }
    }
  }
  return recipes;
}

const STATIONS: Record<string, {by: string; label: string}> = {
  'minecraft:crafting_shaped': {by: 'minecraft:crafting_table', label: 'Crafting'},
  'minecraft:crafting_shapeless': {by: 'minecraft:crafting_table', label: 'Crafting'},
  'minecraft:smelting': {by: 'minecraft:furnace', label: 'Smelting'},
  'minecraft:blasting': {by: 'minecraft:blast_furnace', label: 'Blasting'},
  'minecraft:smoking': {by: 'minecraft:smoker', label: 'Smoking'},
  'minecraft:campfire_cooking': {by: 'minecraft:campfire', label: 'Campfire'},
};

/** The blocks that the recipes name as their station, which need an icon */
export const STATION_IDS = [...new Set(Object.values(STATIONS).map((s) => s.by))];

function vanillaRecipe(json: any): Recipe | undefined {
  const station = STATIONS[json.type];
  if (!station) return undefined;
  const result = resultStack(json.result);
  if (!result) return undefined;
  if (json.type === 'minecraft:crafting_shaped') {
    const grid = (json.pattern as string[]).map((row) =>
      [...row].map((c) => (c === ' ' ? null : ingredient(json.key[c]))),
    );
    return {kind: 'shaped', ...station, grid, inputs: merge(grid.flat()), outputs: [result], info: []};
  }
  if (json.type === 'minecraft:crafting_shapeless') {
    return {kind: 'shapeless', ...station, inputs: merge(json.ingredients.map(ingredient)), outputs: [result], info: []};
  }
  const info = json.cookingtime ? [`Time: ${round(json.cookingtime / 20)} s`] : [];
  return {kind: 'smelting', ...station, inputs: [ingredient(json.ingredient)], outputs: [result], info};
}

function ingredient(json: any): Stack {
  const first = Array.isArray(json) ? json[0] : json;
  if (first?.tag) return {tag: first.tag};
  return {id: first?.item ?? String(first)};
}

function resultStack(json: any): Stack | undefined {
  if (typeof json === 'string') return {id: json};
  const id = json?.id ?? json?.item;
  return id ? {id, count: json.count > 1 ? json.count : undefined} : undefined;
}

/** Equal ingredients of a crafting recipe as one stack with a count */
function merge(stacks: (Stack | null)[]): Stack[] {
  const byKey = new Map<string, Stack>();
  for (const stack of stacks) {
    if (!stack) continue;
    const key = stack.id ?? `#${stack.tag}`;
    const existing = byKey.get(key);
    if (existing) existing.count = (existing.count ?? 1) + 1;
    else byKey.set(key, {...stack});
  }
  return [...byKey.values()];
}

function countOrChance(id: string, count: number): Stack {
  if (count < 1) return {id, chance: round(count * 100)};
  return {id, count: count > 1 ? count : undefined};
}

type Doc = {permalink: string; source: string; frontMatter: Record<string, unknown>};

/** The machine recipes in the `## Recipes` tables of a mod's pages */
export function readMachineRecipes(docs: Doc[], readSource: (doc: Doc) => string): Recipe[] {
  const recipes: Recipe[] = [];
  for (const doc of docs) {
    const machine = ((doc.frontMatter.items as string[] | undefined) ?? [])[0];
    if (!machine) continue;
    const source = readSource(doc).replace(/\r\n/g, '\n');
    const section = source.match(/^## Recipes\n([\s\S]*?)(?=^## |(?![\s\S]))/m)?.[1];
    if (!section) continue;
    for (const table of tables(section)) {
      const header = table[0].map((h) => h.toLowerCase());
      for (const row of table.slice(1)) {
        const inputs: Stack[] = [];
        const outputs: Stack[] = [];
        const info: string[] = [];
        row.forEach((cell, i) => {
          const column = header[i] ?? '';
          if (/output/.test(column)) outputs.push(...stacks(cell));
          else if (/time|duration|power|energy|fuel/.test(column)) info.push(`${table[0][i]}: ${plain(cell)}`);
          else inputs.push(...stacks(cell));
        });
        recipes.push({kind: 'machine', by: machine, label: String(doc.frontMatter.title ?? machine), page: doc.permalink, inputs, outputs, info});
      }
    }
  }
  return recipes;
}

/** The rows of the Markdown tables in a text, each a list of cells; the first row is the header */
function tables(text: string): string[][][] {
  const result: string[][][] = [];
  let current: string[][] | undefined;
  for (const line of text.split('\n')) {
    if (!line.trim().startsWith('|')) {
      current = undefined;
      continue;
    }
    const cells = line.trim().replace(/^\||\|$/g, '').split('|').map((c) => c.trim());
    if (cells.every((c) => /^:?-+:?$/.test(c))) continue;
    if (!current) result.push((current = []));
    current.push(cells);
  }
  return result;
}

const ITEM = /<Item\s+id="([^"]+)"[^>]*\/>/;

/** "2 <Item id=x /> + 100 mB Water" or "<Item id=a />, 25 % <Item id=b />" as stacks */
function stacks(cell: string): Stack[] {
  return cell
    .split(/\s+\+\s+|,\s+/)
    .map((part) => part.trim())
    .filter(Boolean)
    .map((part): Stack => {
      const item = part.match(new RegExp(`^(?:(\\d+(?:\\.\\d+)?)\\s*(%|×|x)?\\s*)?${ITEM.source}$`));
      if (item) {
        const n = item[1] === undefined ? undefined : Number(item[1]);
        if (item[2] === '%') return {id: item[3], chance: n};
        return {id: item[3], count: n !== undefined && n > 1 ? n : undefined};
      }
      const fluid = part.match(/^(\d+(?:\.\d+)?\s*mB)\s*(.*)$/);
      if (fluid) return {amount: fluid[1], text: plain(fluid[2]) || undefined};
      return {text: plain(part)};
    });
}

function plain(text: string): string {
  return text.replace(new RegExp(ITEM.source, 'g'), (_, id) => id).replace(/<[^>]+>/g, '').trim();
}

function jsonFiles(dir: string): string[] {
  if (!fs.existsSync(dir)) return [];
  return fs.readdirSync(dir, {withFileTypes: true}).flatMap((entry) => {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) return jsonFiles(full);
    return entry.name.endsWith('.json') ? [full] : [];
  });
}

function duration(seconds: number): string {
  return seconds >= 60 ? `${round(seconds / 60)} min` : `${seconds} s`;
}

function round(n: number): number {
  return Math.round(n * 100) / 100;
}

/** Item tags of the mods (`data/<namespace>/tags/item`), as tag → item ids */
export function readItemTags(modDirs: string[]): Record<string, string[]> {
  const tags: Record<string, string[]> = {};
  for (const modDir of modDirs) {
    const data = path.join(modDir, 'src/main/resources/data');
    if (!fs.existsSync(data)) continue;
    for (const ns of fs.readdirSync(data)) {
      const dir = path.join(data, ns, 'tags/item');
      for (const file of jsonFiles(dir)) {
        const tag = `${ns}:${path.relative(dir, file).replace(/\\/g, '/').replace(/\.json$/, '')}`;
        const values = JSON.parse(fs.readFileSync(file, 'utf8')).values ?? [];
        (tags[tag] ??= []).push(...values.map((v: string | {id: string}) => (typeof v === 'string' ? v : v.id)));
      }
    }
  }
  return tags;
}
