// Imports a recipe dump of Fab Core's /recipedump into static/recipes/ for the Recipe Viewer and the item pages.
//
//   npm run import-recipes                       the dump of the playground instance (see local.properties)
//   npm run import-recipes -- --dump <file>      another dump, such as <instance>/recipe-dumps/latest.json
//   npm run import-recipes -- --all              every recipe, not only those around the mods of the wiki
//   npm run import-recipes -- --namespace <ns>   (repeatable) other namespaces than the mods' ids
//
// Without --all, the import keeps the recipes that make or use an item of the mods, and, so that a plan can break
// ingredients down, the recipes that make their ingredients, down to the raw materials. Loot, uncrafting and similar
// recipes (NOT_FOR_PLANS) are no way to make an ingredient, and a slot keeps at most MAX_OPTIONS of its items: the whole
// modpack's dump would otherwise be far too large for the repository and the browser. Icons are copied only when a
// kept recipe or category shows them, or the quest book: its items keep name and icon also without a kept recipe.

import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';

const FORMAT_VERSION = 3;
/** Categories that do not make an ingredient for a plan: those of EMI and JEI (world interaction, anvil, fuel …) and others */
const NOT_FOR_PLANS =
  /^(emi:|jei:|minecraft:(anvil|grindstone|brewing|compostable|fuel)$|ali:|justenoughstructures:|emi_ores:|awi:|starcatcher:|twilightforest:uncrafting$|ars_nouveau:(apparatus_enchanting|armor_upgrade)$|forgeweave:tool_repair$|minecraft:(overworld|the_nether|the_end)$)/;
/**
 * Left out also for the mods' items: Twilight Forest takes every crafting recipe apart again, Create shows in JEI what
 * its machines can craft, cut and pack too, and JEI has a page for each tag.
 */
const LEFT_OUT = /^(twilightforest:uncrafting|create:(automatic_(shaped|shapeless|packing|brewing)|block_cutting)|minecraft:tag_recipes\/.*)$/;
const MAX_OPTIONS = 24;
const wikiDir = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const repoRoot = path.resolve(wikiDir, '../..');
const outDir = path.join(wikiDir, 'static/recipes');
const questsDir = path.join(repoRoot, 'modpack/overrides/config/corerpg_quests/book/chapters');

function readProperties(file) {
  if (!fs.existsSync(file)) return {};
  const entries = fs
    .readFileSync(file, 'utf8')
    .split(/\r?\n/)
    .filter((line) => line.trim() && !line.trimStart().startsWith('#') && line.includes('='))
    .map((line) => [line.slice(0, line.indexOf('=')).trim(), line.slice(line.indexOf('=') + 1).trim()]);
  return Object.fromEntries(entries);
}

function parseArgs(argv) {
  const args = {dump: undefined, all: false, namespaces: []};
  for (let i = 0; i < argv.length; i++) {
    if (argv[i] === '--dump') args.dump = argv[++i];
    else if (argv[i] === '--all') args.all = true;
    else if (argv[i] === '--namespace') args.namespaces.push(argv[++i]);
    else throw new Error(`Unknown argument ${argv[i]}`);
  }
  return args;
}

/** The dump of the playground instance: <mods dir>/../recipe-dumps/latest.json */
function defaultDump() {
  const modsDir = readProperties(path.join(repoRoot, 'local.properties')).playground_mods_dir;
  if (!modsDir) throw new Error('No --dump given and no playground_mods_dir in local.properties.');
  return path.join(path.dirname(modsDir), 'recipe-dumps', 'latest.json');
}

/** The mod ids of all mods in mods/ */
function modIds() {
  return fs
    .readdirSync(path.join(repoRoot, 'mods'), {withFileTypes: true})
    .filter((entry) => entry.isDirectory())
    .map((entry) => readProperties(path.join(repoRoot, 'mods', entry.name, 'gradle.properties')).mod_id)
    .filter(Boolean);
}

const stackKey = (stack) => JSON.stringify([stack.kind, stack.id ?? [stack.otherType, stack.name, stack.icon], stack.components]);
const ingredients = (recipe) => [...recipe.inputs, ...recipe.catalysts].flatMap((slot) => slot.options);

/** Recipes that make or use an item of the namespaces, and the recipes of all their ingredients */
function selectRecipes(recipes, inNamespace) {
  // An item counts as used when its slot shows it or is a tag with it, as in plugins/dump-recipes.ts: slots for any item
  // (enchanting, repairing …) list every item of the game.
  const uses = (slot) => (slot.tag ? slot.options.some(inNamespace) : slot.options.length > 0 && inNamespace(slot.options[0]));
  const makers = new Map();
  for (const recipe of recipes) {
    for (const output of recipe.outputs) {
      const key = stackKey(output);
      if (!makers.has(key)) makers.set(key, []);
      makers.get(key).push(recipe);
    }
  }
  const kept = new Set(
    recipes.filter(
      (recipe) =>
        !LEFT_OUT.test(recipe.category) &&
        (recipe.outputs.some(inNamespace) || [...recipe.inputs, ...recipe.catalysts].some(uses)),
    ),
  );
  const queue = [...kept];
  const seen = new Set();
  for (const recipe of queue) {
    for (const stack of ingredients(recipe)) {
      const key = stackKey(stack);
      if (seen.has(key)) continue;
      seen.add(key);
      for (const maker of makers.get(key) ?? []) {
        if (kept.has(maker) || NOT_FOR_PLANS.test(maker.category) || LEFT_OUT.test(maker.category)) continue;
        kept.add(maker);
        queue.push(maker);
      }
    }
  }
  // Dump order stays, so that the viewer's ties are decided the same way as with the whole dump.
  return recipes.filter((recipe) => kept.has(recipe));
}

/** The JSON of the backing recipe is most of a dump's size; only the item pages' crafting grids need it. */
function slim(recipe) {
  const {backingRecipe} = recipe;
  if (!backingRecipe || backingRecipe.serializer === 'minecraft:crafting_shaped') return recipe;
  return {...recipe, backingRecipe: {...backingRecipe, json: null}};
}

/** The recipe with at most MAX_OPTIONS items per slot, and all items of the namespaces */
function trimSlots(recipe, inNamespace) {
  const trim = (slot) =>
    slot.options.length <= MAX_OPTIONS
      ? slot
      : {...slot, options: slot.options.filter((stack, index) => index < MAX_OPTIONS || inNamespace(stack))};
  return {...recipe, inputs: recipe.inputs.map(trim), catalysts: recipe.catalysts.map(trim)};
}

/**
 * Reads a dump recipe by recipe: the dump of the whole modpack is longer than the longest string Node.js can hold. The
 * exporter indents by two spaces and writes the recipes last, so each recipe ends at a brace indented by four.
 */
function readDump(file) {
  const data = fs.readFileSync(file);
  const start = data.indexOf('\n  "recipes": [');
  if (start < 0) return JSON.parse(data.toString('utf8'));
  const listStart = data.indexOf('[', start) + 1;
  const dump = JSON.parse(`${data.toString('utf8', 0, listStart)}]}`);
  let from = listStart;
  for (let end; (end = data.indexOf('\n    }', from)) >= 0; ) {
    dump.recipes.push(slim(JSON.parse(data.toString('utf8', from, end + 6))));
    from = end + 6;
    if (data[from] === 0x2c) from++;
  }
  const rest = data.toString('utf8', from).replace(/\s/g, '');
  if (rest !== ']}') throw new Error(`${file} does not have the expected layout after ${dump.recipes.length} recipes.`);
  return dump;
}

function iconsOf(recipes, categories) {
  const icons = new Set(categories.map((category) => category.icon).filter(Boolean));
  const add = (stack) => {
    if (stack.icon) icons.add(stack.icon);
    if (stack.remainder) add(stack.remainder);
  };
  for (const recipe of recipes) {
    recipe.outputs.forEach(add);
    ingredients(recipe).forEach(add);
  }
  return icons;
}

/** All ids in the chapters of the quest book: items, and a few others (advancements) that match no item */
function questIds() {
  if (!fs.existsSync(questsDir)) return new Set();
  const files = fs.readdirSync(questsDir).filter((file) => file.endsWith('.json'));
  return new Set(
    files.flatMap((file) =>
      Array.from(fs.readFileSync(path.join(questsDir, file), 'utf8').matchAll(/"([a-z0-9_.-]+:[a-z0-9_./-]+)"/g), (m) => m[1]),
    ),
  );
}

/** Name and icon of the quest items, from any recipe of the whole dump; a plain stack wins over one with components */
function questItems(allRecipes) {
  const wanted = questIds();
  const found = new Map();
  for (const recipe of allRecipes) {
    for (const stack of [...recipe.outputs, ...ingredients(recipe)]) {
      if (stack.kind !== 'item' || !wanted.has(stack.id) || !stack.name) continue;
      if (!found.has(stack.id) || (found.get(stack.id).components && !stack.components)) found.set(stack.id, stack);
    }
  }
  return Object.fromEntries(Array.from(found.values(), ({id, name, icon}) => [id, {name, icon}]));
}

const args = parseArgs(process.argv.slice(2));
const dumpFile = path.resolve(args.dump ?? defaultDump());
if (!fs.existsSync(dumpFile)) {
  throw new Error(`${dumpFile} does not exist. Run /recipedump static (or animated) in the game first.`);
}
const dump = readDump(dumpFile);
if (dump.formatVersion !== FORMAT_VERSION) {
  throw new Error(`${dumpFile} has format version ${dump.formatVersion}; the wiki reads ${FORMAT_VERSION}.`);
}

const namespaces = new Set([...modIds(), ...args.namespaces]);
const inNamespace = (stack) => namespaces.has(stack.id?.split(':')[0]);
const recipes = args.all
  ? dump.recipes.map(slim)
  : selectRecipes(dump.recipes, inNamespace).map((recipe) => trimSlots(slim(recipe), inNamespace));
const usedCategories = new Set(recipes.map((recipe) => recipe.category));
const categories = dump.categories.filter((category) => usedCategories.has(category.id));
const icons = iconsOf(recipes, categories);
const quests = questItems(dump.recipes);
for (const {icon} of Object.values(quests)) if (icon) icons.add(icon);

fs.rmSync(outDir, {recursive: true, force: true});
fs.mkdirSync(path.join(outDir, 'icons'), {recursive: true});
const iconDir = path.join(path.dirname(dumpFile), 'icons');
let missing = 0;
for (const icon of icons) {
  const source = path.join(iconDir, icon);
  if (fs.existsSync(source)) fs.copyFileSync(source, path.join(outDir, 'icons', icon));
  else missing++;
}
// meta.mods is kept whole: it says which modpack the dump is of.
fs.writeFileSync(path.join(outDir, 'dump.json'), JSON.stringify({...dump, categories, recipes, questItems: quests, errors: []}));

const size = (fs.statSync(path.join(outDir, 'dump.json')).size / 1e6).toFixed(1);
console.log(
  `Imported ${recipes.length} of ${dump.recipes.length} recipes (${size} MB) and ${icons.size - missing} icons` +
    `${args.all ? '' : ` around ${[...namespaces].join(', ')}`} from ${dumpFile}`,
);
console.log(`${Object.keys(quests).length} items of the quest book found in the dump`);
if (missing) console.warn(`${missing} icons are missing in ${iconDir}`);
