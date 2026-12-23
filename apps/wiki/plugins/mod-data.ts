import fs from 'node:fs';
import path from 'node:path';
import GithubSlugger from 'github-slugger';
import type {LoadContext, Plugin} from '@docusaurus/types';
import type {ModConfig} from '../mods.config';
import type {HistoryEntry, ItemInfo, ModData, ModInfo} from '../src/lib/modData';
import type {Recipe} from '../src/lib/recipes';
import {fallbackItemName} from '../src/lib/itemName';
import type {SearchDoc} from '../src/lib/search';
import {searchDocs} from './search-index';
import {BlockWorld, splitId} from './blocks';
import {compileScenes} from './scenes';
import {vanillaAssets} from './vanilla';
import {DOCS_DIR, writeDocs} from './docs';
import {guideDirs} from './guide-pages';
import {readDataRecipes, readItemTags, readMachineRecipes, STATION_IDS} from './recipes';
import {readDumpRecipes} from './dump-recipes';
import {questItemIds, questsDir, readQuestBook} from './quests';

export type Options = {
  /** Root of the fab-mods repository */
  repoRoot: string;
  mods: ModConfig[];
  /** Static directory the item textures are copied to; must be in staticDirectories */
  generatedStaticDir: string;
};

type Loaded = {mods: Omit<ModInfo, 'history'>[]; items: Record<string, ItemInfo>; cropNames: Record<string, string>};

/**
 * Reads what the wiki needs from the mods themselves: name and version from gradle.properties, item names from the
 * lang files, item icons (flat or 3D) from the models and textures, also of Minecraft's own items that pages name, and
 * compiles the 3D scenes (<GameScene>) of the pages. After all docs are loaded, it collects the version history of each mod
 * (front matter `mod` of the pages) from the `since` front matter and the <Since> tags, and links items to the pages that list them under `items`.
 */
export default function modDataPlugin(context: LoadContext, rawOptions: unknown): Plugin {
  const options = rawOptions as Options;
  const {repoRoot, mods, generatedStaticDir} = options;
  const modDir = (mod: ModConfig) => path.join(repoRoot, 'mods', mod.folder);
  const assetsDir = (mod: ModConfig) => path.join(modDir(mod), 'src/main/resources/assets');

  return {
    name: 'mod-data',

    getPathsToWatch() {
      return mods.flatMap((mod) => [
        path.join(modDir(mod), 'gradle.properties'),
        path.join(assetsDir(mod), '*/lang/en_us.json'),
        path.join(assetsDir(mod), '*/models/**/*.json'),
        path.join(modDir(mod), 'src/main/mbd2/*/*.{json,bbmodel,png}'),
        path.join(modDir(mod), 'src/main/resources/data/*/fabcrops/crop/*.json'),
      ]).concat(path.join(context.siteDir, 'item-names.json'), ...mods.flatMap((mod) => guideDirs(repoRoot, mod.folder, readProperties(path.join(modDir(mod), 'gradle.properties')).mod_id)).map((dir) => path.join(dir, '**/*')), path.join(context.siteDir, 'static/recipes/dump.json'), path.join(questsDir(repoRoot), '**/*.snbt'));
    },

    async loadContent() {
      // Again after a change: the development server calls this for the watched files
      await writeDocs(repoRoot, context.siteDir, mods);
      const modDirs = mods.map((mod) => ({
        dir: modDir(mod),
        modId: readProperties(path.join(modDir(mod), 'gradle.properties')).mod_id,
      }));
      const vanilla = await vanillaAssets(repoRoot, path.join(path.dirname(generatedStaticDir), 'vanilla'));
      const world = new BlockWorld(modDirs, vanilla, generatedStaticDir, context.baseUrl);
      world.clean();

      const items: Record<string, ItemInfo> = {};
      for (const mod of mods) Object.assign(items, readItemNames(assetsDir(mod)));
      const docsDir = path.join(context.siteDir, DOCS_DIR);
      const sceneIds = compileScenes(docsDir, world, generatedStaticDir);
      const vanillaNames = vanilla ? readItemNames(vanilla) : {};
      const recipeIds = readDataRecipes(modDirs.map((m) => m.dir), {}).flatMap((r) =>
        [...r.inputs, ...r.outputs].flatMap((s) => (s.id ? [s.id] : [])),
      );
      const ids = new Set([
        ...world.modItemIds(mods.map(assetsDir)),
        ...[...idsInDocs(docsDir)].filter((id) => id.startsWith('minecraft:')),
        ...sceneIds,
        ...recipeIds,
        ...STATION_IDS,
        ...questItemIds(readQuestBook(questsDir(repoRoot))),
      ]);
      // Names of Minecraft's items only for those the wiki shows, to keep the site data small
      for (const id of ids) if (!items[id] && vanillaNames[id]) items[id] = {...vanillaNames[id]};
      for (const id of ids) {
        const icon = world.flatTexture(id);
        const model = world.itemModel(id);
        if (!icon && !model) continue;
        const entry = (items[id] ??= {name: id});
        entry.icon = icon;
        if (model) {
          const [ns, p] = splitId(id);
          const target = path.join(generatedStaticDir, 'models', ns, `${p}.json`);
          fs.mkdirSync(path.dirname(target), {recursive: true});
          fs.writeFileSync(target, JSON.stringify(model));
          entry.model = `${context.baseUrl}models/${ns}/${p}.json`;
        }
      }

      const loadedMods = mods.map((mod) => {
        const props = readProperties(path.join(modDir(mod), 'gradle.properties'));
        if (!props.mod_version) throw new Error(`mods/${mod.folder}/gradle.properties has no mod_version`);
        return {
          id: mod.id,
          name: props.mod_name ?? mod.id,
          version: props.mod_version,
        };
      });
      return {mods: loadedMods, items, cropNames: readCropNames(mods.map(assetsDir))};
    },

    async allContentLoaded({allContent, actions}) {
      const loaded = allContent['mod-data']?.default as Loaded;
      const items = structuredClone(loaded.items);
      const docsPlugins = allContent['docusaurus-plugin-content-docs'] ?? {};
      const searchPages: Parameters<typeof searchDocs>[0][] = [];
      const machineRecipes: Recipe[] = [];
      const readDoc = (doc: {source: string}) =>
        fs.readFileSync(path.join(context.siteDir, doc.source.replace(/^@site[\\/]/, '')), 'utf8');
      const modsWithHistory: ModInfo[] = loaded.mods.map((mod) => ({...mod, history: []}));
      for (const [plugin, area] of [['guide', 'Guide Book'], ['items', 'Items']]) {
        const content = docsPlugins[plugin] as
          | {loadedVersions: {docs: {title: string; permalink: string; source: string; frontMatter: Record<string, unknown>}[]}[]}
          | undefined;
        const docs = content?.loadedVersions[0]?.docs ?? [];
        machineRecipes.push(...readMachineRecipes(docs, readDoc));
        for (const doc of docs) {
          const history: HistoryEntry[] = modsWithHistory.find((mod) => mod.id === doc.frontMatter.mod)?.history ?? [];
          const since = doc.frontMatter.since;
          if (since !== undefined) {
            history.push({version: checkVersion(since, doc.source), title: doc.title, permalink: doc.permalink});
          }
          const itemPage = doc.frontMatter.item as string | undefined;
          if (itemPage) items[itemPage] = {...(items[itemPage] ?? {name: itemPage}), page: doc.permalink};
          for (const id of (doc.frontMatter.items as string[] | undefined) ?? []) {
            const item = (items[id] = {...(items[id] ?? {name: id})});
            item.described = [...(item.described ?? []), {title: doc.title, permalink: doc.permalink}];
          }
          const source = readDoc(doc);
          history.push(...readSinceTags(source, doc.title, doc.permalink));
          searchPages.push({area, title: doc.title, permalink: doc.permalink, source});
        }
      }
      const itemName = (id: string) => (items[id]?.name && items[id].name !== id ? items[id].name : fallbackItemName(id));
      const search: SearchDoc[] = searchPages.flatMap((page) => searchDocs(page, itemName));
      fs.writeFileSync(path.join(generatedStaticDir, 'search-index.json'), JSON.stringify(search));

      const modDirs = mods.map((mod) => modDir(mod));
      const modIds = modDirs.map((dir) => readProperties(path.join(dir, 'gradle.properties')).mod_id);
      // With an imported recipe dump, its recipes replace the wiki's copies of the same data pack recipes.
      const dump = readDumpRecipes(path.join(context.siteDir, 'static'), modIds, context.baseUrl);
      const ownRecipes = readDataRecipes(modDirs, loaded.cropNames).filter((r) => !r.id || !dump?.recipeIds.has(r.id));
      const recipes = [...ownRecipes, ...machineRecipes, ...(dump?.recipes ?? [])];
      // Names and icons from the dump only for the items the pages show, to keep the site data small
      const shown = new Set(recipes.flatMap((r) => [...r.inputs, ...r.outputs, ...(r.grid?.flat() ?? [])].flatMap((s) => (s?.id ? [s.id] : []))));
      for (const id of Object.keys(items)) shown.add(id);
      const idsInPages = idsInDocs(path.join(context.siteDir, DOCS_DIR));
      for (const id of idsInPages) shown.add(id);
      for (const id of questItemIds(readQuestBook(questsDir(repoRoot)))) shown.add(id);
      for (const [id, {name, icon}] of Object.entries(dump?.items ?? {})) {
        if (!shown.has(id)) continue;
        const item = (items[id] ??= {name});
        if (item.name === id) item.name = name;
        if (!item.icon && !item.model) item.icon = icon;
      }
      for (const id of dump?.plannable ?? []) if (items[id]) items[id].plannable = true;
      // Names of items the dump lacks (it has none the pack switches off) or names otherwise
      const listedNames: Record<string, string> = readJson(path.join(context.siteDir, 'item-names.json')) ?? {};
      for (const id of idsInPages) if (listedNames[id]) items[id] = {...items[id], name: listedNames[id]};
      const tags = {...dump?.tags, ...readItemTags(modDirs)};
      const data: ModData = {mods: modsWithHistory, items, recipes, tags};
      actions.setGlobalData(data);
    },
  };
}

function readProperties(file: string): Record<string, string> {
  const result: Record<string, string> = {};
  for (const line of fs.readFileSync(file, 'utf8').split(/\r?\n/)) {
    const match = line.match(/^\s*([^#!=\s][^=]*?)\s*=\s*(.*)$/);
    if (match) result[match[1]] = match[2].trim();
  }
  return result;
}

/** YAML reads 1.1 as a number, and 1.10 as 1.1. Versions must therefore be quoted unless they have two dots. */
function checkVersion(value: unknown, source: string): string {
  if (typeof value !== 'string' || !/^\d+(\.\d+)*$/.test(value)) {
    throw new Error(`${source}: since must be a version in quotes, for example since: "1.1.0", not ${String(value)}`);
  }
  return value;
}

/** Finds <Since version="..."/> tags and the heading of the section each one is in. */
function readSinceTags(source: string, title: string, permalink: string): HistoryEntry[] {
  const entries: HistoryEntry[] = [];
  const slugger = new GithubSlugger();
  let section: {text: string; id: string} | undefined;
  let inCode = false;
  for (const line of source.split(/\r?\n/)) {
    if (/^\s*(```|~~~)/.test(line)) inCode = !inCode;
    if (inCode) continue;
    const heading = line.match(/^#{2,6}\s+(.*?)\s*$/);
    if (heading) {
      const explicitId = heading[1].match(/\s*\{#([^}]+)\}$/);
      const text = heading[1].replace(/\s*\{#[^}]+\}$/, '').replace(/<[^>]+>/g, '').trim();
      section = {text, id: explicitId ? explicitId[1] : slugger.slug(text)};
      continue;
    }
    for (const match of line.matchAll(/<Since\s+version=["']([^"']+)["']/g)) {
      entries.push({
        version: match[1],
        title,
        section: section?.text,
        permalink: section ? `${permalink}#${section.id}` : permalink,
      });
    }
  }
  return entries;
}

function readJson(file: string): any {
  try {
    return JSON.parse(fs.readFileSync(file, 'utf8'));
  } catch {
    return undefined;
  }
}

/** Item names from the lang files of a mod. */
function readItemNames(assets: string): Record<string, ItemInfo> {
  const items: Record<string, ItemInfo> = {};
  if (!fs.existsSync(assets)) return items;
  for (const namespace of fs.readdirSync(assets)) {
    const lang = readJson(path.join(assets, namespace, 'lang/en_us.json')) ?? {};
    for (const [key, name] of Object.entries<string>(lang)) {
      const match = key.match(/^(?:item|block|fluid_type)\.([a-z0-9_]+)\.([a-z0-9_/]+)$/);
      if (match) items[`${match[1]}:${match[2]}`] ??= {name};
    }
  }
  return items;
}

/** The ids of the items that the pages name with <Item> or have as their icon in the sidebar. */
function idsInDocs(docsDir: string): Set<string> {
  const ids = new Set<string>();
  const walk = (dir: string) => {
    if (!fs.existsSync(dir)) return;
    for (const entry of fs.readdirSync(dir, {withFileTypes: true})) {
      const full = path.join(dir, entry.name);
      if (entry.isDirectory()) walk(full);
      else if (/\.mdx?$/.test(entry.name)) {
        for (const m of fs.readFileSync(full, 'utf8').matchAll(/(?:<Item\s+id=|^sidebar_custom_props: \{"icon":)["']([a-z0-9_.-]+:[a-z0-9_/.-]+)["']/gm)) ids.add(m[1]);
      }
    }
  };
  walk(docsDir);
  return ids;
}

/** Names of the Fab Crops crops (crop.<namespace>.<name> in the lang files) */
function readCropNames(assetDirs: string[]): Record<string, string> {
  const names: Record<string, string> = {};
  for (const assets of assetDirs) {
    if (!fs.existsSync(assets)) continue;
    for (const namespace of fs.readdirSync(assets)) {
      const lang = readJson(path.join(assets, namespace, 'lang/en_us.json')) ?? {};
      for (const [key, name] of Object.entries<string>(lang)) {
        const match = key.match(/^crop\.([a-z0-9_]+)\.([a-z0-9_/]+)$/);
        if (match) names[`${match[1]}:${match[2]}`] = name;
      }
    }
  }
  return names;
}
