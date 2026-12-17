import GithubSlugger from 'github-slugger';
import type {SearchDoc} from '../src/lib/search';

type Page = {
  modId: string;
  modName: string;
  title: string;
  permalink: string;
  /** Markdown source of the page */
  source: string;
};

/**
 * Splits a page into one search entry for its intro and one per ## or ### section, with the text as plain words:
 * front matter, code fences and components are removed, <Item> becomes the item's name.
 */
export function searchDocs(page: Page, itemName: (id: string) => string): SearchDoc[] {
  const docs: SearchDoc[] = [];
  const slugger = new GithubSlugger();
  const body = page.source.replace(/^---\r?\n[\s\S]*?\r?\n---\r?\n/, '');
  let section: {text: string; id: string} | undefined;
  let lines: string[] = [];
  let inCode = false;

  const flush = () => {
    const text = plainText(lines.join('\n'), itemName);
    if (text || section) {
      docs.push({
        id: `${page.permalink}#${section?.id ?? ''}`,
        mod: page.modId,
        modName: page.modName,
        page: page.title,
        section: section?.text,
        permalink: section ? `${page.permalink}#${section.id}` : page.permalink,
        text,
      });
    }
    lines = [];
  };

  for (const line of body.split(/\r?\n/)) {
    if (/^\s*(```|~~~)/.test(line)) {
      inCode = !inCode;
      continue;
    }
    const heading = !inCode && line.match(/^#{2,3}\s+(.*?)\s*$/);
    if (heading) {
      flush();
      const explicitId = heading[1].match(/\s*\{#([^}]+)\}$/);
      const text = heading[1].replace(/\s*\{#[^}]+\}$/, '').replace(/<[^>]+>/g, '').trim();
      section = {text, id: explicitId ? explicitId[1] : slugger.slug(text)};
    } else if (!inCode) {
      if (/^#{4,6}\s/.test(line)) slugger.slug(line.replace(/^#+\s+/, ''));
      lines.push(line);
    }
  }
  flush();
  return docs;
}

function plainText(markdown: string, itemName: (id: string) => string): string {
  return markdown
    .replace(/^import .*$/gm, '')
    .replace(/<Item\s+id=["']([^"']+)["'][^>]*\/>/g, (_, id) => itemName(id))
    .replace(/<[^>]+>/g, ' ')
    .replace(/!?\[([^\]]*)\]\([^)]*\)/g, '$1')
    .replace(/[*_`|>#]/g, ' ')
    .replace(/^\s*-{3,}\s*$/gm, ' ')
    .replace(/:?-{3,}:?/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}
