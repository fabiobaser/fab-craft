import fs from 'node:fs';
import path from 'node:path';
import type {ModConfig} from '../mods.config';
import {guideDirs, guidePages, type DocFiles} from './guide-pages';
import {itemPages} from './item-pages';

/** Folder with the docs, which the docs plugins read. It is made by writeDocs and not in version control. */
export const DOCS_DIR = '.generated/docs';

/**
 * Writes the docs: the guide books of all mods as one guide in .generated/docs/guide, and the item pages in
 * .generated/docs/items. Files that did not change are left alone, so that the development server reloads only what
 * changed.
 */
export async function writeDocs(repoRoot: string, siteDir: string, mods: ModConfig[]) {
  const guide: DocFiles = new Map();
  const namespaces = new Map<ModConfig, string>();
  for (const mod of mods) {
    const props = fs.readFileSync(path.join(repoRoot, 'mods', mod.folder, 'gradle.properties'), 'utf8');
    const namespace = props.match(/^mod_id=(.*)$/m)?.[1].trim();
    if (!namespace) throw new Error(`mods/${mod.folder}/gradle.properties has no mod_id`);
    namespaces.set(mod, namespace);
    for (const [file, content] of await guidePages(guideDirs(repoRoot, mod.folder, namespace), mod, namespace)) {
      if (guide.has(file)) throw new Error(`Two guide books have the page ${file}`);
      guide.set(file, content);
    }
  }
  const files: DocFiles = new Map();
  for (const [file, content] of guide) files.set(`guide/${file}`, content);
  for (const [file, content] of itemPages(repoRoot, namespaces)) files.set(`items/${file}`, content);
  sync(path.join(siteDir, DOCS_DIR), files);
}

function filesIn(dir: string): string[] {
  if (!fs.existsSync(dir)) return [];
  return fs
    .readdirSync(dir, {recursive: true, withFileTypes: true})
    .filter((entry) => entry.isFile())
    .map((entry) => path.relative(dir, path.join(entry.parentPath, entry.name)).replace(/\\/g, '/'));
}

/** Makes the folder hold exactly these files. */
function sync(dir: string, files: DocFiles) {
  for (const file of filesIn(dir)) if (!files.has(file)) fs.rmSync(path.join(dir, file));
  for (const [file, content] of files) {
    const target = path.join(dir, file);
    if (fs.existsSync(target) && fs.readFileSync(target).equals(Buffer.from(content as string))) continue;
    fs.mkdirSync(path.dirname(target), {recursive: true});
    fs.writeFileSync(target, content);
  }
}
