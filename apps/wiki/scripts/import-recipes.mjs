// Imports a recipe dump of Fab Core's /recipedump into static/recipes/ for the Recipe Viewer and the item pages.
//
//   npm run import-recipes                       the dump of the playground instance (see local.properties)
//   npm run import-recipes -- --dump <file>      another dump, such as <instance>/recipe-dumps/latest.json
//   npm run import-recipes -- --all              every recipe, not only those around the mods of the wiki
//   npm run import-recipes -- --namespace <ns>   (repeatable) other namespaces than the mods' ids
//
// Without --all, the import keeps the recipes that make or use an item of the mods, and, so that a plan can break
// ingredients down, the recipes that make their ingredients, down to the raw materials. Icons are copied only when a
// kept recipe or category shows them.

import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';

const FORMAT_VERSION = 3;
const wikiDir = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const repoRoot = path.resolve(wikiDir, '../..');
const outDir = path.join(wikiDir, 'static/recipes');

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
function selectRecipes(recipes, namespaces) {
  const inNamespace = (stack) => namespaces.has(stack.id?.split(':')[0]);
  const makers = new Map();
  for (const recipe of recipes) {
    for (const output of recipe.outputs) {
      const key = stackKey(output);
      if (!makers.has(key)) makers.set(key, []);
      makers.get(key).push(recipe);
    }
  }
  const kept = new Set(recipes.filter((recipe) => recipe.outputs.some(inNamespace) || ingredients(recipe).some(inNamespace)));
  const queue = [...kept];
  const seen = new Set();
  for (const recipe of queue) {
    for (const stack of ingredients(recipe)) {
      const key = stackKey(stack);
      if (seen.has(key)) continue;
      seen.add(key);
      for (const maker of makers.get(key) ?? []) {
        // EMI's own categories (world interaction, anvil, grindstone …) are no way to make an ingredient for a plan.
        if (kept.has(maker) || maker.category.startsWith('emi:')) continue;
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

const args = parseArgs(process.argv.slice(2));
const dumpFile = path.resolve(args.dump ?? defaultDump());
if (!fs.existsSync(dumpFile)) {
  throw new Error(`${dumpFile} does not exist. Run /recipedump static (or animated) in the game first.`);
}
const dump = JSON.parse(fs.readFileSync(dumpFile, 'utf8'));
if (dump.formatVersion !== FORMAT_VERSION) {
  throw new Error(`${dumpFile} has format version ${dump.formatVersion}; the wiki reads ${FORMAT_VERSION}.`);
}

const namespaces = new Set([...modIds(), ...args.namespaces]);
const recipes = (args.all ? dump.recipes : selectRecipes(dump.recipes, namespaces)).map(slim);
const usedCategories = new Set(recipes.map((recipe) => recipe.category));
const categories = dump.categories.filter((category) => usedCategories.has(category.id));
const icons = iconsOf(recipes, categories);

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
fs.writeFileSync(path.join(outDir, 'dump.json'), JSON.stringify({...dump, categories, recipes, errors: []}));

const size = (fs.statSync(path.join(outDir, 'dump.json')).size / 1e6).toFixed(1);
console.log(
  `Imported ${recipes.length} of ${dump.recipes.length} recipes (${size} MB) and ${icons.size - missing} icons` +
    `${args.all ? '' : ` around ${[...namespaces].join(', ')}`} from ${dumpFile}`,
);
if (missing) console.warn(`${missing} icons are missing in ${iconDir}`);
