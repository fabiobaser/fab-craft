import fs from 'node:fs';
import path from 'node:path';
import type {ModConfig} from '../mods.config';
import type {DocFiles} from './guide-pages';

/**
 * A page for every item and block of the mods (from their lang files), in a folder per mod, and an overview of them. The
 * pages only hold the item's id: src/components/ItemDetails.tsx shows its recipes.
 */
export function itemPages(repoRoot: string, namespaces: Map<ModConfig, string>): DocFiles {
  const files: DocFiles = new Map();
  const overview: string[] = [];
  for (const [mod, namespace] of namespaces) {
    const modDir = path.join(repoRoot, 'mods', mod.folder);
    const lang = path.join(modDir, 'src/main/resources/assets', namespace, 'lang/en_us.json');
    if (!fs.existsSync(lang)) continue;
    for (const [key, name] of Object.entries<string>(JSON.parse(fs.readFileSync(lang, 'utf8')))) {
      const itemPath = key.match(new RegExp(`^(?:item|block)\\.${namespace}\\.([a-z0-9_]+)$`))?.[1];
      if (!itemPath) continue;
      const id = JSON.stringify(`${namespace}:${itemPath}`);
      files.set(
        `${mod.id}/${itemPath.replace(/_/g, '-')}.mdx`,
        [
          '---',
          `title: ${JSON.stringify(name)}`,
          `mod: ${mod.id}`,
          `item: ${id}`,
          'hide_table_of_contents: true',
          '---',
          '',
          `<ItemDetails id=${id} />`,
          '',
        ].join('\n'),
      );
    }
    overview.push(`<ItemList mod=${JSON.stringify(mod.id)} namespace=${JSON.stringify(namespace)} />`, '');
  }
  files.set(
    'index.mdx',
    [
      '---',
      'title: Items',
      'hide_table_of_contents: true',
      '---',
      '',
      'Every item and block of the mods, with what makes it and what it is used in.',
      '',
      ...overview,
    ].join('\n'),
  );
  return files;
}
