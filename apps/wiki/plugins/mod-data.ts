import fs from 'node:fs';
import path from 'node:path';
import GithubSlugger from 'github-slugger';
import type {LoadContext, Plugin} from '@docusaurus/types';
import type {ModConfig} from '../mods.config';
import type {HistoryEntry, ItemInfo, ModData, ModInfo} from '../src/lib/modData';
import {fallbackItemName} from '../src/lib/itemName';
import type {SearchDoc} from '../src/lib/search';
import {searchDocs} from './search-index';
import {modelReader, resolveBlockModel} from './models';

export type Options = {
  /** Root of the fab-mods repository */
  repoRoot: string;
  mods: ModConfig[];
  /** Static directory the item textures are copied to; must be in staticDirectories */
  generatedStaticDir: string;
};

type Loaded = {mods: Omit<ModInfo, 'history'>[]; items: Record<string, ItemInfo>};

/**
 * Reads what the wiki needs from the mods themselves: name and version from gradle.properties, item names from the
 * lang files and item icons from the textures. After all docs are loaded, it collects the version history of each mod
 * from the `since` front matter and the <Since> tags, and links items to the pages that list them under `items`.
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
        path.join(modDir(mod), 'src/main/mbd2/*/*_controller.json'),
      ]);
    },

    async loadContent() {
      const items: Record<string, ItemInfo> = {};
      const iconDir = path.join(generatedStaticDir, 'img/items');
      fs.rmSync(iconDir, {recursive: true, force: true});
      for (const mod of mods) {
        Object.assign(items, readItems(assetsDir(mod), iconDir, context.baseUrl));
      }
      addModels(items, mods.map((mod) => ({dir: modDir(mod), assets: assetsDir(mod)})), generatedStaticDir, context.baseUrl);
      const loadedMods = mods.map((mod) => {
        const props = readProperties(path.join(modDir(mod), 'gradle.properties'));
        if (!props.mod_version) throw new Error(`mods/${mod.folder}/gradle.properties has no mod_version`);
        return {
          id: mod.id,
          name: props.mod_name ?? mod.id,
          version: props.mod_version,
          description: mod.description,
          icon: items[mod.icon]?.icon,
          iconModel: items[mod.icon]?.model,
        };
      });
      return {mods: loadedMods, items};
    },

    async allContentLoaded({allContent, actions}) {
      const loaded = allContent['mod-data']?.default as Loaded;
      const items = structuredClone(loaded.items);
      const docsPlugins = allContent['docusaurus-plugin-content-docs'] ?? {};
      const searchPages: Parameters<typeof searchDocs>[0][] = [];
      const modsWithHistory: ModInfo[] = loaded.mods.map((mod) => {
        const content = docsPlugins[mod.id] as
          | {loadedVersions: {docs: {title: string; permalink: string; source: string; frontMatter: Record<string, unknown>}[]}[]}
          | undefined;
        const history: HistoryEntry[] = [];
        for (const doc of content?.loadedVersions[0]?.docs ?? []) {
          const since = doc.frontMatter.since;
          if (since !== undefined) {
            history.push({version: checkVersion(since, doc.source), title: doc.title, permalink: doc.permalink});
          }
          for (const id of (doc.frontMatter.items as string[] | undefined) ?? []) {
            items[id] = {...(items[id] ?? {name: id}), permalink: doc.permalink};
          }
          const file = path.join(context.siteDir, doc.source.replace(/^@site[\\/]/, ''));
          const source = fs.readFileSync(file, 'utf8');
          history.push(...readSinceTags(source, doc.title, doc.permalink));
          searchPages.push({modId: mod.id, modName: mod.name, title: doc.title, permalink: doc.permalink, source});
        }
        return {...mod, history};
      });
      const itemName = (id: string) => (items[id]?.name && items[id].name !== id ? items[id].name : fallbackItemName(id));
      const search: SearchDoc[] = searchPages.flatMap((page) => searchDocs(page, itemName));
      fs.writeFileSync(path.join(generatedStaticDir, 'search-index.json'), JSON.stringify(search));

      const data: ModData = {mods: modsWithHistory, items};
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

/** Item names from the lang files, and an icon for every item with a model. */
function readItems(assets: string, iconDir: string, baseUrl: string): Record<string, ItemInfo> {
  const items: Record<string, ItemInfo> = {};
  if (!fs.existsSync(assets)) return items;
  for (const namespace of fs.readdirSync(assets)) {
    const lang = readJson(path.join(assets, namespace, 'lang/en_us.json')) ?? {};
    for (const [key, name] of Object.entries<string>(lang)) {
      const match = key.match(/^(?:item|block|fluid_type)\.([a-z0-9_]+)\.([a-z0-9_/]+)$/);
      if (match) items[`${match[1]}:${match[2]}`] ??= {name};
    }
    const modelDir = path.join(assets, namespace, 'models/item');
    if (!fs.existsSync(modelDir)) continue;
    for (const file of fs.readdirSync(modelDir)) {
      if (!file.endsWith('.json')) continue;
      const id = `${namespace}:${file.slice(0, -5)}`;
      const texture = findTexture(assets, readJson(path.join(modelDir, file)));
      if (!texture) continue;
      const target = path.join(iconDir, texture.namespace, `${texture.path}.png`);
      fs.mkdirSync(path.dirname(target), {recursive: true});
      fs.copyFileSync(texture.file, target);
      const entry = (items[id] ??= {name: lang[`item.${namespace}.${file.slice(0, -5)}`] ?? id});
      entry.icon = `${baseUrl}img/items/${texture.namespace}/${texture.path}.png`;
    }
  }
  return items;
}

/** Follows the parents of an item model to a texture: layer0 of a flat item, or the side of a block. */
function findTexture(assets: string, model: any): {namespace: string; path: string; file: string} | undefined {
  const textures: Record<string, string> = {};
  for (let depth = 0; model && depth < 8; depth++) {
    for (const [key, value] of Object.entries<string>(model.textures ?? {})) textures[key] ??= value;
    if (!model.parent) break;
    const [ns, p] = splitId(model.parent);
    model = readJson(path.join(assets, ns, 'models', `${p}.json`));
  }
  const candidates = ['layer0', 'all', 'side', 'front', 'end', 'top', 'particle', ...Object.keys(textures)];
  for (const key of candidates) {
    let value = textures[key];
    for (let i = 0; value?.startsWith('#') && i < 8; i++) value = textures[value.slice(1)];
    if (!value || value.startsWith('#')) continue;
    const [ns, p] = splitId(value);
    const file = path.join(assets, ns, 'textures', `${p}.png`);
    if (fs.existsSync(file)) return {namespace: ns, path: p, file};
  }
  return undefined;
}

function splitId(id: string): [string, string] {
  const i = id.indexOf(':');
  return i < 0 ? ['minecraft', id] : [id.slice(0, i), id.slice(i + 1)];
}

/**
 * Adds a 3D model to every item that is a block with geometry: blocks with a cube or element model, and the
 * controllers of the Multiblocked2 machines (src/main/mbd2/<name>/<name>_controller.json). The resolved models are
 * written to models/<namespace>/<path>.json in the static folder, their textures to img/textures/.
 */
function addModels(
  items: Record<string, ItemInfo>,
  mods: {dir: string; assets: string}[],
  staticDir: string,
  baseUrl: string,
) {
  const assetDirs = mods.map((m) => m.assets);
  const mbd2Dirs = mods.map((m) => path.join(m.dir, 'src/main/mbd2'));
  const readModel = modelReader(assetDirs);
  fs.rmSync(path.join(staticDir, 'models'), {recursive: true, force: true});
  fs.rmSync(path.join(staticDir, 'img/textures'), {recursive: true, force: true});

  const findTexture = (id: string): string | undefined => {
    const [ns, p] = splitId(id);
    for (const assets of assetDirs) {
      const file = path.join(assets, ns, 'textures', `${p}.png`);
      if (fs.existsSync(file)) return file;
    }
    // Multiblock textures stay in the machine's folder until the build moves them.
    const multiblock = p.match(/^block\/multiblock\/([^/]+)\/(.+)$/);
    if (multiblock) {
      for (const dir of mbd2Dirs) {
        const file = path.join(dir, multiblock[1], `${multiblock[2]}.png`);
        if (fs.existsSync(file)) return file;
      }
    }
    return undefined;
  };
  const publish = (id: string, file: string): string => {
    const [ns, p] = splitId(id);
    const target = path.join(staticDir, 'img/textures', ns, `${p}.png`);
    if (!fs.existsSync(target)) {
      fs.mkdirSync(path.dirname(target), {recursive: true});
      fs.copyFileSync(file, target);
    }
    return `${baseUrl}img/textures/${ns}/${p}.png`;
  };
  const write = (id: string, model: unknown) => {
    const [ns, p] = splitId(id);
    const target = path.join(staticDir, 'models', ns, `${p}.json`);
    fs.mkdirSync(path.dirname(target), {recursive: true});
    fs.writeFileSync(target, JSON.stringify(model));
    (items[id] ??= {name: id}).model = `${baseUrl}models/${ns}/${p}.json`;
  };

  for (const assets of assetDirs) {
    if (!fs.existsSync(assets)) continue;
    for (const ns of fs.readdirSync(assets)) {
      const dir = path.join(assets, ns, 'models/item');
      if (!fs.existsSync(dir)) continue;
      for (const file of fs.readdirSync(dir)) {
        if (!file.endsWith('.json')) continue;
        const model = resolveBlockModel(readJson(path.join(dir, file)), readModel, findTexture, publish);
        if (model) write(`${ns}:${file.slice(0, -5)}`, model);
      }
    }
  }
  for (const [i, dir] of mbd2Dirs.entries()) {
    if (!fs.existsSync(dir)) continue;
    const modId = readProperties(path.join(mods[i].dir, 'gradle.properties')).mod_id;
    for (const name of fs.readdirSync(dir)) {
      const json = readJson(path.join(dir, name, `${name}_controller.json`));
      if (!json) continue;
      const model = resolveBlockModel(json, readModel, findTexture, publish);
      if (model) write(`${modId}:${name}`, model);
    }
  }
}
