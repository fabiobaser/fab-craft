import MiniSearch, {type SearchResult} from 'minisearch';

/** One entry of the search index: the intro of a page or one of its sections. Made by plugins/search-index.ts. */
export type SearchDoc = {
  id: string;
  /** Mod id */
  mod: string;
  modName: string;
  /** Page title */
  page: string;
  /** Section heading; none for the intro of a page */
  section?: string;
  permalink: string;
  text: string;
};

export type SearchHit = SearchDoc & {score: number; terms: string[]};

let index: Promise<MiniSearch<SearchDoc>> | undefined;

/** Loads search-index.json the first time and builds the index from it. */
export function loadIndex(url: string): Promise<MiniSearch<SearchDoc>> {
  index ??= fetch(url)
    .then((response) => {
      if (!response.ok) throw new Error(`Search index: ${response.status}`);
      return response.json() as Promise<SearchDoc[]>;
    })
    .then((docs) => {
      const search = new MiniSearch<SearchDoc>({
        fields: ['page', 'section', 'text'],
        storeFields: ['mod', 'modName', 'page', 'section', 'permalink', 'text'],
        searchOptions: {
          boost: {page: 4, section: 2},
          prefix: true,
          fuzzy: (term) => (term.length > 4 ? 0.2 : false),
          combineWith: 'AND',
        },
      });
      search.addAll(docs);
      return search;
    })
    .catch((error) => {
      index = undefined;
      throw error;
    });
  return index;
}

/** Search with the hits of the open mod first. */
export function search(miniSearch: MiniSearch<SearchDoc>, query: string, activeMod?: string): SearchHit[] {
  const results = miniSearch.search(query, {
    boostDocument: (_id, _term, stored) => (stored?.mod === activeMod ? 1.5 : 1),
  }) as (SearchResult & SearchDoc)[];
  return results.slice(0, 30).map((r) => ({
    id: r.id,
    mod: r.mod,
    modName: r.modName,
    page: r.page,
    section: r.section,
    permalink: r.permalink,
    text: r.text,
    score: r.score,
    terms: r.terms,
  }));
}

/** A piece of the text around the first search term. */
export function excerpt(text: string, terms: string[], length = 140): string {
  const lower = text.toLowerCase();
  const positions = terms.map((t) => lower.indexOf(t.toLowerCase())).filter((p) => p >= 0);
  const at = positions.length ? Math.min(...positions) : 0;
  const start = Math.max(0, at - 40);
  const end = Math.min(text.length, start + length);
  return (start > 0 ? '… ' : '') + text.slice(start, end).trim() + (end < text.length ? ' …' : '');
}
