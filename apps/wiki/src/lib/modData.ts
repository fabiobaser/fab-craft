import {usePluginData} from '@docusaurus/useGlobalData';
import type {Recipe} from './recipes';

/** A change found in the docs: a page with `since` in its front matter, or a section with a <Since> tag. */
export type HistoryEntry = {
  version: string;
  /** Page title */
  title: string;
  /** Heading of the section, for a <Since> tag */
  section?: string;
  permalink: string;
};

export type ModInfo = {
  id: string;
  name: string;
  /** Current version from gradle.properties */
  version: string;
  description: string;
  icon?: string;
  /** URL of the icon item's block model */
  iconModel?: string;
  history: HistoryEntry[];
};

export type ItemInfo = {
  name: string;
  /** URL of the texture */
  icon?: string;
  /** URL of the resolved block model (src/lib/blockModel.ts), for a 3D icon */
  model?: string;
  /** The item's own page (docs/<mod>/items/) */
  page?: string;
  /** Whether the Recipe Viewer has a plan for it */
  plannable?: boolean;
  /** Pages whose front matter lists this item under `items` */
  described?: {title: string; permalink: string}[];
};

export type ModData = {
  mods: ModInfo[];
  items: Record<string, ItemInfo>;
  recipes: Recipe[];
  /** Item tags of the mods: tag → item ids */
  tags: Record<string, string[]>;
};

export function useModData(): ModData {
  return usePluginData('mod-data') as ModData;
}

export function useMod(id: string | undefined): ModInfo | undefined {
  const {mods} = useModData();
  return mods.find((m) => m.id === id);
}

export {fallbackItemName} from './itemName';
