import {usePluginData} from '@docusaurus/useGlobalData';

/** An item, fluid or XP that a task asks for or a reward gives. */
export type QuestStack = {kind: 'item' | 'fluid'; id: string; count: number};

export type QuestTask = {
  id: string;
  /** FTB Quests task type: item, fluid, checkmark, ... */
  type: string;
  stack?: QuestStack;
  /** Title from the lang file, if the task has its own */
  title?: string;
};

export type QuestReward = {
  id: string;
  /** FTB Quests reward type: item, xp, xp_levels, ... */
  type: string;
  stack?: QuestStack;
  xp?: number;
  coins?: number;
  title?: string;
};

export type Quest = {
  id: string;
  x: number;
  y: number;
  /** circle, square, hexagon, gear, ... */
  shape: string;
  size: number;
  /** Title from the lang file; without one, the book shows the first task's name */
  title?: string;
  subtitle?: string;
  /** Lines of the description, with FTB Quests' & colour codes; an empty line starts a new paragraph */
  description: string[];
  /** Item id of the icon: the quest's own, else the first task's */
  icon?: string;
  tasks: QuestTask[];
  rewards: QuestReward[];
  dependencies: string[];
  optional: boolean;
};

/** A link to a quest of another chapter, shown in this chapter */
export type QuestLink = {id: string; quest: string; x: number; y: number};

/** A text of the chapter (Quest Enhance text image) */
export type ChapterLabel = {x: number; y: number; width: number; height: number; text: string};

export type Chapter = {
  id: string;
  filename: string;
  title: string;
  subtitle: string[];
  group?: string;
  icon?: string;
  quests: Quest[];
  links: QuestLink[];
  labels: ChapterLabel[];
};

export type QuestBook = {
  title: string;
  groups: {id: string; title: string}[];
  /** In the book's order: chapters without a group first, then by group and order_index */
  chapters: Chapter[];
};

export function useQuestBook(): QuestBook {
  return usePluginData('quests') as QuestBook;
}
