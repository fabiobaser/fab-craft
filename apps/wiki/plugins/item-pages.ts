import fs from 'node:fs';
import path from 'node:path';
import type {ModConfig} from '../mods.config';

/** Folder of the item pages in each mod's docs. It is made anew on every start and not in version control. */
export const ITEM_FOLDER = 'items';

/**
 * Writes a page for every item and block of each mod (from its lang file) to docs/<mod>/items/, and an overview of
 * them. The pages only hold the item's id: src/components/ItemDetails.tsx shows its recipes. This runs when the
 * config is loaded, before the docs plugins read the folder; a new item needs a restart of the dev server.
 */
export function writeItemPages(repoRoot: string, siteDir: string, mods: ModConfig[]) {
  for (const mod of mods) {
    const modDir = path.join(repoRoot, 'mods', mod.folder);
    const props = fs.readFileSync(path.join(modDir, 'gradle.properties'), 'utf8');
    const namespace = props.match(/^mod_id=(.*)$/m)?.[1].trim();
    if (!namespace) continue;
    const lang = path.join(modDir, 'src/main/resources/assets', namespace, 'lang/en_us.json');
    const names = new Map<string, string>();
    if (fs.existsSync(lang)) {
      for (const [key, name] of Object.entries<string>(JSON.parse(fs.readFileSync(lang, 'utf8')))) {
        const match = key.match(new RegExp(`^(?:item|block)\\.${namespace}\\.([a-z0-9_]+)$`));
        if (match) names.set(match[1], name);
      }
    }

    const dir = path.join(siteDir, 'docs', mod.id, ITEM_FOLDER);
    fs.rmSync(dir, {recursive: true, force: true});
    fs.mkdirSync(dir, {recursive: true});
    const sorted = [...names].sort((a, b) => a[1].localeCompare(b[1]));
    sorted.forEach(([itemPath, name], i) => {
      const id = `${namespace}:${itemPath}`;
      fs.writeFileSync(
        path.join(dir, `${itemPath.replace(/_/g, '-')}.mdx`),
        [
          '---',
          `title: ${JSON.stringify(name)}`,
          `sidebar_position: ${i + 1}`,
          `item: ${JSON.stringify(id)}`,
          'hide_table_of_contents: true',
          '---',
          '',
          `<ItemDetails id=${JSON.stringify(id)} />`,
          '',
        ].join('\n'),
      );
    });
    fs.writeFileSync(
      path.join(dir, 'index.mdx'),
      [
        '---',
        'title: Items',
        'sidebar_position: 900',
        'hide_table_of_contents: true',
        '---',
        '',
        `Every item and block of the mod, with what makes it and what it is used in.`,
        '',
        `<ItemList namespace=${JSON.stringify(namespace)} />`,
        '',
      ].join('\n'),
    );
    fs.writeFileSync(
      path.join(dir, '_category_.json'),
      JSON.stringify({label: 'Items', position: 900, collapsed: true}, null, 2),
    );
  }
}
