import React, {Fragment, useCallback, useEffect, useLayoutEffect, useMemo, useRef, useState, type ReactNode} from 'react';
import Link from '@docusaurus/Link';
import {useHistory, useLocation} from '@docusaurus/router';
import clsx from 'clsx';
import Item from '@site/src/components/Item';
import {fallbackItemName, useModData, type ItemInfo} from '@site/src/lib/modData';
import {useModelIcon} from '@site/src/lib/useModelIcon';
import {useQuestBook, type Chapter, type GuideLink, type Quest, type QuestStack} from '@site/src/lib/quests';
import styles from './styles.module.css';

/** Pixels of one grid unit of the quest book at zoom 1 */
const UNIT = 64;
/** Empty grid units around the quests of a chapter */
const MARGIN = 1.25;

type Located = {quest: Quest; chapter: Chapter};

/**
 * The quest book of the modpack as in the game: chapters on the left, the quests of a chapter on a grid with their
 * dependency lines, and the selected quest with description, tasks and rewards on the right. Chapter and quest are in
 * the URL (?chapter=<file name>&quest=<id>), so a link opens the same quest.
 */
export default function QuestBookViewer(): ReactNode {
  const book = useQuestBook();
  const {items} = useModData();
  const location = useLocation();
  const history = useHistory();
  const params = new URLSearchParams(location.search);
  const [query, setQuery] = useState('');

  const byId = useMemo(() => {
    const map = new Map<string, Located>();
    for (const chapter of book.chapters) for (const quest of chapter.quests) map.set(quest.id, {quest, chapter});
    return map;
  }, [book]);
  const dependents = useMemo(() => {
    const map = new Map<string, Quest[]>();
    for (const {quest} of byId.values()) for (const dep of quest.dependencies) map.set(dep, [...(map.get(dep) ?? []), quest]);
    return map;
  }, [byId]);

  const itemName = useCallback((id: string) => nameOf(items, id), [items]);
  const title = useCallback((quest: Quest) => questTitle(quest, itemName), [itemName]);

  const selected = byId.get(params.get('quest')?.toLowerCase() ?? '');
  const chapter =
    book.chapters.find((c) => c.filename === params.get('chapter')) ?? selected?.chapter ?? book.chapters[0];

  const go = useCallback(
    (chapterFile: string | undefined, questId?: string) => {
      const next = new URLSearchParams();
      if (chapterFile) next.set('chapter', chapterFile);
      if (questId) next.set('quest', questId);
      history.replace({search: `?${next.toString()}`});
    },
    [history],
  );
  const open = useCallback((id: string) => go(byId.get(id)?.chapter.filename, id), [byId, go]);

  if (!chapter) {
    return <p className={styles.empty}>The modpack has no quest book (modpack/overrides/config/corerpg_quests/book).</p>;
  }

  const results = query.trim() ? search(book.chapters, query, title, itemName) : undefined;

  return (
    <div className={styles.viewer}>
      <aside className={styles.chapters}>
        <input
          className={styles.search}
          type="search"
          placeholder="Search quests…"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
        {results ? (
          <div className={styles.list}>
            {results.length === 0 && <p className={styles.muted}>No quest found.</p>}
            {results.map(({quest, chapter: c}) => (
              <button
                key={quest.id}
                className={clsx(styles.entry, quest.id === selected?.quest.id && styles.entryActive)}
                onClick={() => go(c.filename, quest.id)}
              >
                <ItemIcon id={quest.icon} />
                <span className={styles.entryText}>
                  <span className={styles.truncate}>{plain(title(quest))}</span>
                  <span className={clsx(styles.muted, styles.small, styles.truncate)}>{plain(c.title)}</span>
                </span>
              </button>
            ))}
          </div>
        ) : (
          <div className={styles.list}>
            {chapterGroups(book).map(({title: groupTitle, chapters}) => (
              <Fragment key={groupTitle ?? ''}>
                {groupTitle && <div className={styles.group}>{plain(groupTitle)}</div>}
                {chapters.map((c) => (
                  <button
                    key={c.id}
                    className={clsx(styles.entry, c.id === chapter.id && styles.entryActive)}
                    onClick={() => go(c.filename)}
                  >
                    <ItemIcon id={c.icon} />
                    <span className={styles.entryText}>
                      <span className={styles.truncate}>{plain(c.title)}</span>
                      <span className={clsx(styles.muted, styles.small)}>{c.quests.length} quests</span>
                    </span>
                  </button>
                ))}
              </Fragment>
            ))}
          </div>
        )}
      </aside>

      <ChapterMap
        key={chapter.id}
        chapter={chapter}
        byId={byId}
        selected={selected?.quest.id}
        title={title}
        onSelect={(id) => (byId.get(id)?.chapter.id === chapter.id ? go(chapter.filename, id) : open(id))}
        onDeselect={() => go(chapter.filename)}
      />

      {selected && (
        <QuestDetails
          located={selected}
          dependents={dependents.get(selected.quest.id) ?? []}
          byId={byId}
          title={title}
          itemName={itemName}
          onOpen={open}
          onClose={() => go(chapter.filename)}
        />
      )}
    </div>
  );
}

function ChapterMap({
  chapter,
  byId,
  selected,
  title,
  onSelect,
  onDeselect,
}: {
  chapter: Chapter;
  byId: Map<string, Located>;
  selected?: string;
  title: (quest: Quest) => ReactNode;
  onSelect: (id: string) => void;
  onDeselect: () => void;
}) {
  const scroller = useRef<HTMLDivElement>(null);
  const [zoom, setZoom] = useState(1);
  const drag = useRef<{x: number; y: number; left: number; top: number; moved: boolean} | undefined>(undefined);

  // Everything placed on the grid: quests, links to quests of other chapters, texts
  const bounds = useMemo(() => {
    const points = [
      ...chapter.quests.map((q) => ({x: q.x, y: q.y, r: q.size / 2})),
      ...chapter.links.map((l) => ({x: l.x, y: l.y, r: 0.5})),
      ...chapter.labels.map((l) => ({x: l.x, y: l.y, r: Math.max(l.width, l.height) / 2})),
    ];
    if (points.length === 0) return {minX: 0, minY: 0, width: 4, height: 4};
    const minX = Math.min(...points.map((p) => p.x - p.r)) - MARGIN;
    const minY = Math.min(...points.map((p) => p.y - p.r)) - MARGIN;
    const maxX = Math.max(...points.map((p) => p.x + p.r)) + MARGIN;
    const maxY = Math.max(...points.map((p) => p.y + p.r)) + MARGIN;
    return {minX, minY, width: maxX - minX, height: maxY - minY};
  }, [chapter]);

  const scale = UNIT * zoom;
  const px = (x: number) => (x - bounds.minX) * scale;
  const py = (y: number) => (y - bounds.minY) * scale;

  const fit = useCallback(() => {
    const el = scroller.current;
    if (!el) return;
    const z = Math.min(el.clientWidth / (bounds.width * UNIT), el.clientHeight / (bounds.height * UNIT));
    setZoom(clamp(z, 0.8, 1.5));
  }, [bounds]);

  useLayoutEffect(fit, [fit]);

  // Bring the selected quest into view, for example after a link from another chapter
  useEffect(() => {
    const el = scroller.current;
    const quest = chapter.quests.find((q) => q.id === selected);
    if (!el || !quest) return;
    const x = px(quest.x);
    const y = py(quest.y);
    if (x < el.scrollLeft || x > el.scrollLeft + el.clientWidth || y < el.scrollTop || y > el.scrollTop + el.clientHeight) {
      el.scrollTo({left: x - el.clientWidth / 2, top: y - el.clientHeight / 2, behavior: 'smooth'});
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selected, chapter]);

  // Ctrl + wheel zooms around the pointer
  useEffect(() => {
    const el = scroller.current;
    if (!el) return;
    const onWheel = (e: WheelEvent) => {
      if (!e.ctrlKey) return;
      e.preventDefault();
      setZoom((z) => {
        const next = clamp(z * (e.deltaY < 0 ? 1.15 : 1 / 1.15), 0.3, 3);
        const rect = el.getBoundingClientRect();
        const ox = e.clientX - rect.left;
        const oy = e.clientY - rect.top;
        requestAnimationFrame(() => {
          el.scrollLeft = ((el.scrollLeft + ox) * next) / z - ox;
          el.scrollTop = ((el.scrollTop + oy) * next) / z - oy;
        });
        return next;
      });
    };
    el.addEventListener('wheel', onWheel, {passive: false});
    return () => el.removeEventListener('wheel', onWheel);
  }, []);

  // Lines from each dependency to the quest, also to and from the links to quests of other chapters
  const nodes = [
    ...chapter.quests.map((q) => ({key: q.id, quest: q, x: q.x, y: q.y})),
    ...chapter.links.flatMap((l) => {
      const linked = byId.get(l.quest)?.quest;
      return linked ? [{key: l.id, quest: linked, x: l.x, y: l.y}] : [];
    }),
  ];
  const lines = nodes.flatMap((to) =>
    to.quest.dependencies.flatMap((dep) =>
      nodes
        .filter((from) => from.quest.id === dep)
        .map((from) => ({
          key: `${from.key}-${to.key}`,
          from,
          to,
          state: selected === to.quest.id ? 'requires' : selected === dep ? 'unlocks' : undefined,
        })),
    ),
  );

  return (
    <main className={styles.map}>
      <div className={styles.mapBar}>
        <div className={styles.mapTitle}>
          <h1 className={styles.title}>
            <Formatted text={chapter.title} />
          </h1>
          {chapter.subtitle.length > 0 && (
            <span className={clsx(styles.muted, styles.small, styles.truncate)}>
              <Formatted text={chapter.subtitle.join(' ')} />
            </span>
          )}
        </div>
        <div className={styles.zoom}>
          <button className={styles.button} onClick={() => setZoom((z) => clamp(z / 1.25, 0.3, 3))} title="Zoom out">
            −
          </button>
          <span className={clsx(styles.muted, styles.small)}>{Math.round(zoom * 100)} %</span>
          <button className={styles.button} onClick={() => setZoom((z) => clamp(z * 1.25, 0.3, 3))} title="Zoom in">
            +
          </button>
          <button className={styles.button} onClick={fit} title="Fit the chapter">
            Fit
          </button>
        </div>
      </div>
      <div
        ref={scroller}
        className={styles.scroller}
        onPointerDown={(e) => {
          if (e.button !== 0) return;
          const el = scroller.current!;
          drag.current = {x: e.clientX, y: e.clientY, left: el.scrollLeft, top: el.scrollTop, moved: false};
        }}
        onPointerMove={(e) => {
          const d = drag.current;
          if (!d) return;
          const dx = e.clientX - d.x;
          const dy = e.clientY - d.y;
          if (!d.moved && Math.hypot(dx, dy) < 4) return;
          if (!d.moved) scroller.current!.setPointerCapture(e.pointerId);
          d.moved = true;
          scroller.current!.scrollLeft = d.left - dx;
          scroller.current!.scrollTop = d.top - dy;
        }}
        onPointerUp={(e) => {
          // A click (no drag) on the empty grid closes the quest
          if (drag.current && !drag.current.moved && !(e.target as Element).closest('button')) onDeselect();
          drag.current = undefined;
        }}
        onPointerCancel={() => (drag.current = undefined)}
      >
        <div className={styles.canvas} style={{width: bounds.width * scale, height: bounds.height * scale, ['--unit' as string]: `${scale}px`}}>
          <svg className={styles.lines} width={bounds.width * scale} height={bounds.height * scale}>
            {lines.map(({key, from, to, state}) => (
              <line
                key={key}
                x1={px(from.x)}
                y1={py(from.y)}
                x2={px(to.x)}
                y2={py(to.y)}
                className={clsx(state === 'requires' && styles.lineRequires, state === 'unlocks' && styles.lineUnlocks)}
                strokeWidth={Math.max(1.5, 3 * zoom)}
              />
            ))}
          </svg>
          {chapter.labels.map((label, i) => (
            <div
              key={i}
              className={styles.label}
              style={{left: px(label.x), top: py(label.y), fontSize: Math.max(10, label.height * scale * 0.6)}}
            >
              <Formatted text={label.text} />
            </div>
          ))}
          {chapter.links.map((link) => {
            const target = byId.get(link.quest);
            if (!target) return null;
            return (
              <QuestNode
                key={link.id}
                quest={target.quest}
                x={px(link.x)}
                y={py(link.y)}
                size={target.quest.size * scale * 0.8}
                link={plain(target.chapter.title)}
                selected={selected === target.quest.id}
                title={title(target.quest)}
                onClick={() => onSelect(target.quest.id)}
              />
            );
          })}
          {chapter.quests.map((quest) => (
            <QuestNode
              key={quest.id}
              quest={quest}
              x={px(quest.x)}
              y={py(quest.y)}
              size={quest.size * scale * 0.8}
              selected={selected === quest.id}
              title={title(quest)}
              onClick={() => onSelect(quest.id)}
            />
          ))}
        </div>
      </div>
    </main>
  );
}

function QuestNode({
  quest,
  x,
  y,
  size,
  link,
  selected,
  title,
  onClick,
}: {
  quest: Quest;
  x: number;
  y: number;
  size: number;
  /** Chapter of the quest, for a link to a quest of another chapter */
  link?: string;
  selected: boolean;
  title: ReactNode;
  onClick: () => void;
}) {
  return (
    <button
      className={clsx(
        styles.node,
        styles[`shape_${quest.shape}`] ?? styles.shape_circle,
        link && styles.nodeLink,
        quest.optional && styles.nodeOptional,
        selected && styles.nodeSelected,
      )}
      style={{left: x - size / 2, top: y - size / 2, width: size, height: size}}
      onClick={onClick}
      title={`${plain(title)}${link ? ` (${link})` : ''}`}
    >
      <span className={styles.nodeShape} />
      {quest.icon ? <ItemIcon id={quest.icon} className={styles.nodeIcon} /> : <span className={styles.nodeCheck}>✓</span>}
      {link && <span className={styles.linkMark}>↗</span>}
    </button>
  );
}

function QuestDetails({
  located: {quest, chapter},
  dependents,
  byId,
  title,
  itemName,
  onOpen,
  onClose,
}: {
  located: Located;
  dependents: Quest[];
  byId: Map<string, Located>;
  title: (quest: Quest) => ReactNode;
  itemName: (id: string) => string;
  onOpen: (id: string) => void;
  onClose: () => void;
}) {
  const paragraphs = quest.description.reduce<(string | GuideLink)[][]>(
    (all, line) => (line === '' ? [...all, []] : [...all.slice(0, -1), [...(all.at(-1) ?? []), line]]),
    [[]],
  );
  const questRef = (id: string) => {
    const target = byId.get(id);
    if (!target) return <li key={id} className={styles.muted}>Unknown quest {id}</li>;
    return (
      <li key={id}>
        <button className={styles.questRef} onClick={() => onOpen(id)}>
          <ItemIcon id={target.quest.icon} />
          <span>
            <Formatted text={title(target.quest)} />
            {target.chapter.id !== chapter.id && (
              <span className={clsx(styles.muted, styles.small)}> · {plain(target.chapter.title)}</span>
            )}
          </span>
        </button>
      </li>
    );
  };

  return (
    <aside className={styles.details}>
      <div className={styles.detailsHead}>
        <ItemIcon id={quest.icon} className={styles.detailsIcon} />
        <div className={styles.detailsTitle}>
          <h2>
            <Formatted text={title(quest)} />
          </h2>
          {quest.subtitle && (
            <div className={styles.muted}>
              <Formatted text={quest.subtitle} />
            </div>
          )}
        </div>
        <button className={styles.button} onClick={onClose} title="Close">
          ✕
        </button>
      </div>
      {quest.optional && <span className={styles.badge}>Optional</span>}

      {paragraphs.some((p) => p.length) && (
        <div className={styles.description}>
          {paragraphs
            .filter((p) => p.length)
            .map((p, i) => (
              <p key={i}>
                {p.map((line, j) => (
                  <Fragment key={j}>
                    {j > 0 && <br />}
                    {typeof line === 'string' ? <Formatted text={line} /> : line.to ? <Link to={line.to}>{line.text}</Link> : line.text}
                  </Fragment>
                ))}
              </p>
            ))}
        </div>
      )}

      <h3>Tasks</h3>
      <ul className={styles.stacks}>
        {quest.tasks.map((task) => (
          <li key={task.id}>
            {task.title ? (
              <Formatted text={task.title} />
            ) : task.stack ? (
              <StackView stack={task.stack} itemName={itemName} />
            ) : task.type === 'checkmark' ? (
              <span>✓ Click to complete</span>
            ) : (
              <span>{fallbackItemName(task.type)}</span>
            )}
          </li>
        ))}
      </ul>

      {quest.rewards.length > 0 && (
        <>
          <h3>Rewards</h3>
          <ul className={styles.stacks}>
            {quest.rewards.filter((reward) => reward.type !== 'stage').map((reward) => (
              <li key={reward.id}>
                {reward.title ? (
                  <Formatted text={reward.title} />
                ) : reward.stack ? (
                  <StackView stack={reward.stack} itemName={itemName} />
                ) : reward.type === 'fabcore:coins' ? (
                  <span>{reward.coins} coins</span>
                ) : reward.type === 'xp' ? (
                  <span>{reward.xp} XP</span>
                ) : reward.type === 'xp_levels' ? (
                  <span>{reward.xp} levels</span>
                ) : (
                  <span>{fallbackItemName(reward.type)}</span>
                )}
              </li>
            ))}
          </ul>
        </>
      )}

      {quest.dependencies.length > 0 && (
        <>
          <h3>Requires</h3>
          <ul className={styles.refs}>{quest.dependencies.map(questRef)}</ul>
        </>
      )}
      {dependents.length > 0 && (
        <>
          <h3>Unlocks</h3>
          <ul className={styles.refs}>{dependents.map((d) => questRef(d.id))}</ul>
        </>
      )}

      <div className={clsx(styles.muted, styles.small, styles.meta)}>
        <span>
          {plain(chapter.title)} · <code>{quest.id}</code>
        </span>
        <button className={styles.button} onClick={() => navigator.clipboard?.writeText(quest.id)} title="Copy the quest id">
          Copy id
        </button>
      </div>
    </aside>
  );
}

function StackView({stack, itemName}: {stack: QuestStack; itemName: (id: string) => string}) {
  if (stack.kind === 'fluid') {
    return (
      <span>
        {stack.count.toLocaleString('en')} mB {itemName(stack.id)}
      </span>
    );
  }
  return (
    <span className={styles.stack}>
      {stack.count > 1 && <span className={styles.count}>{stack.count.toLocaleString('en')} ×</span>}
      <Item id={stack.id} />
    </span>
  );
}

/** The icon of an item, 3D for blocks with a model; a blank square for unknown items */
function ItemIcon({id, className}: {id?: string; className?: string}) {
  const {items} = useModData();
  const item = id ? items[id] : undefined;
  const model = useModelIcon(item?.model);
  const url = model ?? item?.icon;
  return url ? (
    <img className={clsx(styles.icon, className)} src={url} alt="" draggable={false} />
  ) : (
    <span className={clsx(styles.icon, styles.iconBlank, className)} />
  );
}

const COLORS: Record<string, string> = {
  '0': 'black', '1': 'dark_blue', '2': 'dark_green', '3': 'dark_aqua', '4': 'dark_red', '5': 'dark_purple',
  '6': 'gold', '7': 'gray', '8': 'dark_gray', '9': 'blue', a: 'green', b: 'aqua', c: 'red', d: 'light_purple',
  e: 'yellow', f: 'white',
};

/** Text with the quest book's formatting codes: &e colour, &l bold, &o italic, &n underlined, &m struck, &r reset; \& is an & */
function Formatted({text}: {text: ReactNode}) {
  if (typeof text !== 'string') return <>{text}</>;
  const parts: ReactNode[] = [];
  let color: string | undefined;
  let decor = new Set<string>();
  let buffer = '';
  const flush = () => {
    if (!buffer) return;
    parts.push(
      color || decor.size ? (
        <span key={parts.length} className={clsx(color && styles[`mc_${color}`], [...decor].map((d) => styles[`mc_${d}`]))}>
          {buffer}
        </span>
      ) : (
        buffer
      ),
    );
    buffer = '';
  };
  for (let i = 0; i < text.length; i++) {
    const c = text[i];
    if (c === '\\' && text[i + 1] === '&') {
      buffer += '&';
      i++;
    } else if ((c === '&' || c === '§') && i + 1 < text.length && /[0-9a-fk-or]/i.test(text[i + 1])) {
      flush();
      const code = text[++i].toLowerCase();
      if (COLORS[code]) {
        color = COLORS[code];
        decor = new Set();
      } else if (code === 'r') {
        color = undefined;
        decor = new Set();
      } else if (code === 'l') decor.add('bold');
      else if (code === 'o') decor.add('italic');
      else if (code === 'n') decor.add('underline');
      else if (code === 'm') decor.add('strike');
    } else buffer += c;
  }
  flush();
  return <>{parts}</>;
}

/** Text without formatting codes */
function plain(text: ReactNode): string {
  return typeof text === 'string' ? text.replace(/\\&/g, '\u0000').replace(/[&§][0-9a-fk-or]/gi, '').replace(/\u0000/g, '&') : '';
}

function nameOf(items: Record<string, ItemInfo>, id: string): string {
  const item = items[id];
  return item?.name && item.name !== id ? item.name : fallbackItemName(id);
}

/** The title the game shows: the quest's own, else the first task's */
function questTitle(quest: Quest, itemName: (id: string) => string): string {
  if (quest.title) return quest.title;
  const task = quest.tasks.find((t) => t.title || t.stack);
  if (task?.title) return task.title;
  if (task?.stack) return itemName(task.stack.id);
  return quest.subtitle ?? 'Quest';
}

function chapterGroups(book: ReturnType<typeof useQuestBook>): {title?: string; chapters: Chapter[]}[] {
  const groups: {title?: string; chapters: Chapter[]}[] = [];
  for (const chapter of book.chapters) {
    const title = chapter.group ? book.groups.find((g) => g.id === chapter.group)?.title ?? chapter.group : undefined;
    const last = groups.at(-1);
    if (last && last.title === title) last.chapters.push(chapter);
    else groups.push({title, chapters: [chapter]});
  }
  return groups;
}

function search(chapters: Chapter[], query: string, title: (q: Quest) => ReactNode, itemName: (id: string) => string): Located[] {
  const words = query.toLowerCase().split(/\s+/).filter(Boolean);
  const results: Located[] = [];
  for (const chapter of chapters) {
    for (const quest of chapter.quests) {
      const haystack = [
        plain(title(quest)),
        quest.subtitle ?? '',
        ...quest.description.map((line) => (typeof line === 'string' ? line : line.text)),
        quest.id,
        ...[...quest.tasks, ...quest.rewards].flatMap((e) => (e.stack ? [itemName(e.stack.id), e.stack.id] : [])),
      ]
        .join('\n')
        .toLowerCase();
      if (words.every((w) => haystack.includes(w))) results.push({quest, chapter});
    }
  }
  return results;
}

function clamp(value: number, min: number, max: number): number {
  return Math.min(max, Math.max(min, value));
}
