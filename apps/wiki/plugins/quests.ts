import fs from 'node:fs';
import path from 'node:path';
import type {LoadContext, Plugin} from '@docusaurus/types';
import type {Chapter, ChapterLabel, Quest, QuestBook, QuestReward, QuestStack, QuestTask} from '../src/lib/quests';
import {parseSnbt} from './snbt';

/** The quest book of the modpack, in the repository */
export function questsDir(repoRoot: string): string {
  return path.join(repoRoot, 'modpack/overrides/config/ftbquests/quests');
}

/**
 * Reads the FTB Quests book of the modpack (chapters, groups, texts of lang/en_us.snbt) for the Quest Book page
 * (/quests). The development server reloads it when a file of the book changes.
 */
export default function questsPlugin(context: LoadContext, options: unknown): Plugin {
  const dir = questsDir((options as {repoRoot: string}).repoRoot);
  return {
    name: 'quests',
    getPathsToWatch() {
      return [path.join(dir, '**/*.snbt')];
    },
    async loadContent() {
      return readQuestBook(dir);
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

export function readQuestBook(dir: string): QuestBook {
  const empty: QuestBook = {title: 'Quest Book', groups: [], chapters: []};
  if (!fs.existsSync(dir)) return empty;
  const read = (file: string) => (fs.existsSync(file) ? parseSnbt(fs.readFileSync(file, 'utf8')) : undefined);
  const data = read(path.join(dir, 'data.snbt')) ?? {};
  const lang: Record<string, unknown> = read(path.join(dir, 'lang/en_us.snbt')) ?? {};
  const text = (key: string): string | undefined => {
    const value = lang[key];
    return typeof value === 'string' ? value : Array.isArray(value) ? value.join('\n') : undefined;
  };
  const lines = (key: string): string[] => {
    const value = lang[key];
    return Array.isArray(value) ? value.map(String) : typeof value === 'string' ? [value] : [];
  };

  const groupIds: string[] = (read(path.join(dir, 'chapter_groups.snbt'))?.chapter_groups ?? []).map((g: any) => g.id);
  const groups = groupIds.map((id) => ({id, title: text(`chapter_group.${id}.title`) ?? id}));
  const defaultShape: string = data.default_quest_shape || 'circle';

  // Loot bags: a themed bag is a bag of a tier with a name of its own, whose text is in the pack's language file
  const packLang = path.join(dir, '../../../kubejs/assets/fabcraft/lang/en_us.json');
  const packTexts: Record<string, string> = fs.existsSync(packLang) ? JSON.parse(fs.readFileSync(packLang, 'utf8')) : {};
  const bagName = (item: any): string | undefined => {
    const tier = String(item?.id ?? '').match(/^mob_loot_bags:(\w+)lootbag$/)?.[1];
    if (!tier) return undefined;
    const name = item.components?.['minecraft:item_name'];
    return (name && packTexts[JSON.parse(name).translate]) ?? `${tier[0].toUpperCase()}${tier.slice(1)} Loot Bag`;
  };

  const chaptersDir = path.join(dir, 'chapters');
  const chapters: (Chapter & {order: number})[] = fs.existsSync(chaptersDir)
    ? fs
        .readdirSync(chaptersDir)
        .filter((f) => f.endsWith('.snbt'))
        .map((f) => {
          const raw = parseSnbt(fs.readFileSync(path.join(chaptersDir, f), 'utf8'));
          const chapterShape: string = raw.default_quest_shape || defaultShape;
          const quests: Quest[] = (raw.quests ?? []).map((q: any): Quest => {
            const tasks: QuestTask[] = (q.tasks ?? []).map((t: any): QuestTask => ({
              id: t.id,
              type: t.type,
              stack: stackOf(t, t.count),
              title: text(`task.${t.id}.title`),
            }));
            const rewards = (q.rewards ?? []).map((r: any): QuestReward => ({
              id: r.id,
              type: r.type,
              stack: stackOf(r, r.count),
              xp: r.xp ?? r.xp_levels,
              coins: r.type === 'currency' ? Number(r.amount) : undefined,
              title: text(`reward.${r.id}.title`) ?? bagName(r.item),
            }));
            return {
              id: q.id,
              x: q.x ?? 0,
              y: q.y ?? 0,
              shape: q.shape || chapterShape,
              size: q.size ?? 1,
              title: text(`quest.${q.id}.title`),
              subtitle: text(`quest.${q.id}.quest_subtitle`),
              description: lines(`quest.${q.id}.quest_desc`),
              icon: itemId(q.icon) ?? tasks.find((t) => t.stack?.kind === 'item')?.stack?.id,
              tasks,
              rewards,
              dependencies: q.dependencies ?? [],
              optional: q.optional === true,
            };
          });
          const labels: ChapterLabel[] = (raw.images ?? []).flatMap((image: any) => {
            const label = String(image.click_action ?? '').match(/quest_enhance:text_v\d+:.*?:minecraft:default(.*)$/);
            return label ? [{x: image.x, y: image.y, width: image.width, height: image.height, text: label[1]}] : [];
          });
          return {
            id: raw.id,
            filename: raw.filename ?? f.replace(/\.snbt$/, ''),
            title: text(`chapter.${raw.id}.title`) ?? raw.filename,
            subtitle: lines(`chapter.${raw.id}.chapter_subtitle`),
            group: raw.group || undefined,
            icon: itemId(raw.icon),
            quests,
            links: (raw.quest_links ?? []).map((l: any) => ({id: l.id, quest: l.linked_quest, x: l.x ?? 0, y: l.y ?? 0})),
            labels,
            order: raw.order_index ?? 0,
          };
        })
    : [];
  const groupIndex = (group?: string) => (group ? groupIds.indexOf(group) : -1);
  chapters.sort((a, b) => groupIndex(a.group) - groupIndex(b.group) || a.order - b.order);
  return {
    title: text('file.0000000000000001.title') ?? 'Quest Book',
    groups,
    chapters: chapters.map(({order, ...chapter}) => chapter),
  };
}

/** The item of an icon or stack: `{id: "..."}` or the id alone */
function itemId(value: unknown): string | undefined {
  if (typeof value === 'string') return value || undefined;
  if (value && typeof value === 'object' && 'id' in value) return String((value as {id: unknown}).id);
  return undefined;
}

function stackOf(entry: any, count: unknown): QuestStack | undefined {
  if (entry.item !== undefined) {
    const id = itemId(entry.item);
    if (!id) return undefined;
    const n = Number(count ?? entry.item?.count ?? 1);
    return {kind: 'item', id, count: n};
  }
  if (entry.fluid !== undefined) {
    const id = itemId(entry.fluid);
    if (!id) return undefined;
    return {kind: 'fluid', id, count: Number(entry.fluid?.amount ?? entry.amount ?? 1000)};
  }
  return undefined;
}
