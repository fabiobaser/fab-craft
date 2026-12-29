import fs from 'node:fs';
import path from 'node:path';
import {DEFAULT_PARSE_FRONT_MATTER} from '@docusaurus/utils';
import type {ModConfig} from '../mods.config';

/** Files of a docs folder: path with forward slashes -> content */
export type DocFiles = Map<string, string | Buffer>;

type Navigation = {title: string; parent?: string; position?: number; icon?: string};
type GuidePage = {
  /** Path in the guide, for example machines/ball_mill.md */
  id: string;
  file: string;
  navigation: Navigation;
  frontMatter: Record<string, any>;
  body: string;
  /** Path in the wiki, for example machines/ore-processing/ball-mill.md */
  target: string;
};

/** The start page of every guide book. Its children are on the top level of the book, as pages without a parent. */
const START_PAGE = 'index.md';

/** The folders with the pages of a mod's GuideME book: the mod's own, and what the modpack adds with KubeJS. */
export function guideDirs(repoRoot: string, modFolder: string, namespace: string): string[] {
  const guide = path.join('assets', namespace, 'guides', namespace, 'guide');
  return [
    path.join(repoRoot, 'mods', modFolder, 'src/main/resources', guide),
    path.join(repoRoot, 'modpack/overrides/kubejs', guide),
  ].filter((dir) => fs.existsSync(dir));
}

/**
 * Turns the pages of a GuideME book into wiki pages. The folders of the wiki follow the navigation of the book: a page
 * with pages below it becomes the index.md of a folder. GuideME's tags become the wiki's components, and the structure
 * files and images a page uses are copied next to it. The book of a mod with `chapter` goes into a folder of its own.
 */
export async function guidePages(dirs: string[], mod: ModConfig, namespace: string): Promise<DocFiles> {
  const pages = await readPages(dirs, mod.chapter === undefined ? '' : `${mod.id}/`);
  const files: DocFiles = new Map();
  for (const page of pages.values()) {
    const {navigation, frontMatter, target} = page;
    // The start page of the whole guide; that of a chapter is a page like others
    const start = page.id === START_PAGE && mod.chapter === undefined;
    const position = (page.id === START_PAGE ? mod.chapter : navigation.position) ?? 0;
    const customProps = navigation.icon ? {icon: withNamespace(navigation.icon, namespace)} : {};
    files.set(
      target,
      [
        '---',
        `title: ${JSON.stringify(navigation.title)}`,
        `sidebar_position: ${position}`,
        `sidebar_custom_props: ${JSON.stringify(customProps)}`,
        `mod: ${mod.id}`,
        ...(frontMatter.since === undefined ? [] : [`since: ${JSON.stringify(frontMatter.since)}`]),
        ...(frontMatter.item_ids?.length
          ? ['items:', ...frontMatter.item_ids.map((id: string) => `  - ${withNamespace(id, namespace)}`)]
          : []),
        '---',
        '',
        convertBody(page, pages, namespace, files),
      ].join('\n'),
    );
    if (!start && target.endsWith('/index.md')) {
      files.set(
        target.replace(/index\.md$/, '_category_.json'),
        JSON.stringify({label: navigation.title, position, customProps}, null, 2),
      );
    }
  }
  return files;
}

/** Reads the pages of a book. `root` is the folder of the book in the guide, empty or with a slash at the end. */
async function readPages(dirs: string[], root: string): Promise<Map<string, GuidePage>> {
  const pages = new Map<string, GuidePage>();
  for (const dir of dirs) {
    for (const entry of fs.readdirSync(dir, {recursive: true, encoding: 'utf8'})) {
      if (!entry.endsWith('.md')) continue;
      const id = entry.replace(/\\/g, '/');
      const file = path.join(dir, entry);
      const {frontMatter, content} = await DEFAULT_PARSE_FRONT_MATTER({
        filePath: file,
        fileContent: fs.readFileSync(file, 'utf8').replace(/\r\n/g, '\n'),
      });
      const {navigation, ...rest} = frontMatter as {navigation?: Navigation};
      if (!navigation) throw new Error(`${file}: no navigation in the front matter`);
      pages.set(id, {id, file, navigation, frontMatter: rest, body: content, target: ''});
    }
  }

  const parentOf = (page: GuidePage) => {
    const id = page.navigation.parent?.replace(/^.*:/, '');
    if (!id || id === START_PAGE) return undefined;
    const parent = pages.get(id);
    if (!parent) throw new Error(`${page.file}: parent ${id} does not exist`);
    return parent;
  };
  const withChildren = new Set([...pages.values()].map(parentOf));
  const slug = (page: GuidePage) => path.posix.basename(page.id, '.md').replace(/_/g, '-');
  const folder = (page: GuidePage | undefined): string => (page ? `${folder(parentOf(page))}${slug(page)}/` : root);
  for (const page of pages.values()) {
    if (page.id === START_PAGE) page.target = `${root}${START_PAGE}`;
    else page.target = withChildren.has(page) ? `${folder(page)}index.md` : `${folder(parentOf(page))}${slug(page)}.md`;
  }
  return pages;
}

/** The wiki page of every page of a mod's guide book: machines/ball_mill.md -> /guide/machines/ore-processing/ball-mill */
export async function guideRoutes(dirs: string[], mod: ModConfig): Promise<Map<string, string>> {
  const pages = await readPages(dirs, mod.chapter === undefined ? '' : `${mod.id}/`);
  return new Map([...pages].map(([id, page]) => [id, `/guide/${page.target.replace(/(^|\/)index\.md$/, '$1').replace(/\.md$/, '')}`]));
}

function withNamespace(id: string, namespace: string): string {
  return id.includes(':') ? id : `${namespace}:${id}`;
}

function convertBody(page: GuidePage, pages: Map<string, GuidePage>, namespace: string, files: DocFiles): string {
  const targetDir = path.posix.dirname(page.target);
  const idAttribute = (attributes: string) =>
    attributes.replace(/\bid=(["'])([^"']+)\1/, (_, quote, id) => `id=${quote}${withNamespace(id, namespace)}${quote}`);
  const relative = (target: string) => {
    const link = path.posix.relative(targetDir, target);
    return link.startsWith('.') ? link : `./${link}`;
  };
  /** Copies a file the page uses into the page's folder and returns the link to it. */
  const asset = (source: string) => {
    const file = path.resolve(path.dirname(page.file), source);
    if (!fs.existsSync(file)) throw new Error(`${page.file}: ${source} not found`);
    const name = `${path.basename(path.dirname(file))}/${path.basename(file)}`;
    files.set(path.posix.join(targetDir, name), fs.readFileSync(file));
    return `./${name}`;
  };

  const body = page.body
    // The wiki shows the title of the front matter
    .replace(/^\s*# .*\n+/, '')
    .replace(/<ItemLink\b([^>]*?)\s*\/>/g, (_, attributes) => `<Item${idAttribute(attributes)} />`)
    .replace(/<ItemImage\b([^>]*?)\s*\/>/g, (_, attributes) => {
      const id = attributes.match(/\bid=["']([^"']+)["']/)?.[1];
      if (!id) throw new Error(`${page.file}: <ItemImage> without id`);
      return `<Item id="${withNamespace(id, namespace)}" iconOnly />`;
    })
    .replace(/<RecipeFor\b([^>]*?)\s*\/>/g, (_, attributes) => `<RecipeFor${idAttribute(attributes)} />`)
    .replace(/<SubPages\b[^>]*\/>/g, () =>
      [...pages.values()]
        .filter((other) => other !== page && (other.navigation.parent ?? START_PAGE).replace(/^.*:/, '') === page.id)
        .sort((a, b) => (a.navigation.position ?? 0) - (b.navigation.position ?? 0))
        .map((other) => `- [${other.navigation.title}](${relative(other.target)})`)
        .join('\n'),
    )
    // Entities in a scene only set its bounds in the game
    .replace(/^\s*<Entity\b[^>]*\/>\n/gm, '')
    .replace(/<Block\b([^>]*?)\s*\/>/g, (_, attributes: string) => {
      const state: string[] = [];
      const rest = attributes.replace(/\s+p:([\w-]+)=["']([^"']*)["']/g, (__, name, value) => {
        state.push(`${name}=${value}`);
        return '';
      });
      return `<Block${idAttribute(rest)}${state.length ? ` state="${state.join(',')}"` : ''} />`;
    })
    .replace(/(<ImportStructure\b[^>]*?\bsrc=")([^"]+)"/g, (_, start, source) => `${start}${asset(source)}"`)
    .replace(/(!?)\[([^\]]*)\]\(([^)\s]+)\)/g, (link, image, text, href: string) => {
      if (/^[a-z]+:\/\//.test(href) || href.startsWith('#')) return link;
      if (image) return `![${text}](${asset(href)})`;
      const [target, anchor] = href.replace(/^[a-z0-9_.-]+:/, '/').split('#');
      const id = target.startsWith('/') ? target.slice(1) : path.posix.join(path.posix.dirname(page.id), target);
      const other = pages.get(id);
      if (!other) throw new Error(`${page.file}: link to ${href}, which does not exist`);
      return `[${text}](${relative(other.target)}${anchor ? `#${anchor}` : ''})`;
    });
  return addSinceTags(body, page);
}

/** `since_sections` of the front matter (heading: version) as <Since> tags below the headings. */
function addSinceTags(body: string, page: GuidePage): string {
  const versions = new Map(Object.entries<string>(page.frontMatter.since_sections ?? {}));
  const result = body.replace(/^#{2,6} +(.*?) *$/gm, (line, heading) => {
    const version = versions.get(heading);
    if (version === undefined) return line;
    versions.delete(heading);
    return `${line}\n\n<Since version=${JSON.stringify(version)} />`;
  });
  if (versions.size) throw new Error(`${page.file}: since_sections names no heading of the page: ${[...versions.keys()].join(', ')}`);
  return result;
}
