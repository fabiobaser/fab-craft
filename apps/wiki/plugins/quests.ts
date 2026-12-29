import fs from 'node:fs';
import path from 'node:path';
import type {LoadContext, Plugin} from '@docusaurus/types';
import type {ModConfig} from '../mods.config';
import type {Chapter, ChapterLabel, Quest, QuestBook, QuestReward, QuestStack, QuestTask} from '../src/lib/quests';
import {guideDirs, guideRoutes} from './guide-pages';

/** The quest book of the modpack (Core RPG - Quests Engine), in the repository */
export function questsDir(repoRoot: string): string {
  return path.join(repoRoot, 'modpack/overrides/config/corerpg_quests/book');
}

/**
 * Reads the quest book of the modpack for the Quest Book page (/quests): book.json with the groups and the order of the
 * chapters, and one file per chapter. The development server reloads it when a file of the book changes.
 */
export default function questsPlugin(context: LoadContext, options: unknown): Plugin {
  const {repoRoot, mods} = options as {repoRoot: string; mods: ModConfig[]};
  const dir = questsDir(repoRoot);
  return {
    name: 'quests',
    getPathsToWatch() {
      return [path.join(dir, '**/*.json')];
    },
    async loadContent() {
      return readQuestBook(dir, await guideLinks(repoRoot, mods));
    },
    async contentLoaded({content, actions}) {
      actions.setGlobalData(content as QuestBook);
    },
  };
}

/** All item ids the book shows, so that the wiki keeps their names and icons */
export function questItemIds(book: QuestBook): string[] {
  const ids = new Set<string>();
  for (const chapter of book.chapters) {
    if (chapter.icon) ids.add(chapter.icon);
    for (const quest of chapter.quests) {
      if (quest.icon) ids.add(quest.icon);
      for (const entry of [...quest.tasks, ...quest.rewards]) if (entry.stack?.kind === 'item') ids.add(entry.stack.id);
    }
  }
  return [...ids];
}

/** The wiki page of every page of our guide books, by the id GuideME opens it with (fabcore:machines/ball_mill.md) */
async function guideLinks(repoRoot: string, mods: ModConfig[]): Promise<Map<string, string>> {
  const links = new Map<string, string>();
  for (const mod of mods) {
    const properties = fs.readFileSync(path.join(repoRoot, 'mods', mod.folder, 'gradle.properties'), 'utf8');
    const namespace = properties.match(/^mod_id=(.*)$/m)![1].trim();
    for (const [id, route] of await guideRoutes(guideDirs(repoRoot, mod.folder, namespace), mod)) links.set(`${namespace}:${id}`, route);
  }
  return links;
}

export function readQuestBook(dir: string, guide: Map<string, string> = new Map()): QuestBook {
  const read = (file: string) => JSON.parse(fs.readFileSync(path.join(dir, file), 'utf8'));
  if (!fs.existsSync(path.join(dir, 'book.json'))) return {title: 'Quest Book', groups: [], chapters: []};
  const book = read('book.json');

  // Loot bags: a themed bag is a bag of a tier with a name of its own, whose text is in the pack's language file
  const packLang = path.join(dir, '../../../kubejs/assets/fabcraft/lang/en_us.json');
  const packTexts: Record<string, string> = fs.existsSync(packLang) ? JSON.parse(fs.readFileSync(packLang, 'utf8')) : {};
  const bagName = (item: any): string | undefined => {
    const tier = String(itemId(item) ?? '').match(/^mob_loot_bags:(\w+)lootbag$/)?.[1];
    if (!tier) return undefined;
    const name = item.components?.['minecraft:item_name'];
    return (name && packTexts[JSON.parse(name).translate]) ?? `${tier[0].toUpperCase()}${tier.slice(1)} Loot Bag`;
  };

  /** A line that is a JSON text component is a link into the guide book, which Fab Core makes clickable. */
  const line = (text: string): Quest['description'][number] => {
    if (!text.startsWith('{"')) return text;
    const component = JSON.parse(text);
    const page = String(component.clickEvent?.value ?? '').match(/ open (\S+)$/)?.[1];
    return {text: component.text, to: page && guide.get(page)};
  };

  const chapter = (id: string): Chapter => {
    const raw = read(`chapters/${id.replace(/\//g, '~')}.json`);
    const chapterShape: string = raw.default_quest_shape || book.default_quest_shape || 'circle';
    const quests: Quest[] = (raw.quests ?? []).map((q: any): Quest => {
      const tasks: QuestTask[] = (q.tasks ?? []).map((t: any): QuestTask => ({
        id: t.id,
        type: t.type,
        stack: stackOf(t),
        title: t.title,
      }));
      const rewards = (q.rewards ?? []).map((r: any): QuestReward => ({
        id: r.id,
        type: r.type,
        stack: stackOf(r),
        xp: r.xp ?? r.levels,
        coins: r.coins,
        title: r.title ?? bagName(r.item),
      }));
      return {
        id: q.id,
        x: q.x ?? 0,
        y: q.y ?? 0,
        shape: q.shape || chapterShape,
        size: q.size || raw.default_quest_size || book.default_quest_size || 1,
        title: q.title,
        subtitle: q.subtitle,
        description: (q.description ?? []).map(line),
        icon: itemId(q.icon) ?? tasks.find((t) => t.stack?.kind === 'item')?.stack?.id,
        tasks,
        rewards,
        dependencies: q.dependencies ?? [],
        optional: q.optional === true,
      };
    });
    // The images of the book are texts, which are also their tooltips
    const labels: ChapterLabel[] = (raw.images ?? []).flatMap((image: any) =>
      image.hover?.length ? [{x: image.x ?? 0, y: image.y ?? 0, width: image.width ?? 1, height: image.height ?? 1, text: image.hover[0]}] : [],
    );
    return {
      id,
      filename: id,
      title: raw.title ?? id,
      subtitle: raw.subtitle ?? [],
      group: raw.group || undefined,
      icon: itemId(raw.icon),
      quests,
      links: (raw.links ?? []).map((l: any) => ({id: l.id, quest: l.quest, x: l.x ?? 0, y: l.y ?? 0})),
      labels,
    };
  };

  const groups: QuestBook['groups'] = (book.groups ?? []).map((g: any) => ({id: g.id, title: g.title ?? g.id}));
  // The game lists the chapters without a group first, then group by group
  const groupIndex = (c: Chapter) => groups.findIndex((g) => g.id === c.group);
  const chapters = (book.chapter_order as string[]).map(chapter).sort((a, b) => groupIndex(a) - groupIndex(b));
  return {title: book.title ?? 'Quest Book', groups, chapters};
}

/** The item of an icon or stack: `{id: "..."}` or the id alone */
function itemId(value: unknown): string | undefined {
  if (typeof value === 'string') return value || undefined;
  if (value && typeof value === 'object' && 'id' in value) return String((value as {id: unknown}).id);
  return undefined;
}

function stackOf(entry: any): QuestStack | undefined {
  const item = itemId(entry.item);
  if (item) return {kind: 'item', id: item, count: entry.count ?? 1};
  if (entry.fluid) return {kind: 'fluid', id: entry.fluid, count: entry.amount ?? 1000};
  return undefined;
}
