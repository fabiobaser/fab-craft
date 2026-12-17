import {usePluginData} from '@docusaurus/useGlobalData';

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
  history: HistoryEntry[];
};

export type ItemInfo = {
  name: string;
  /** URL of the texture */
  icon?: string;
  /** Page whose front matter lists this item */
  permalink?: string;
};

export type ModData = {
  mods: ModInfo[];
  items: Record<string, ItemInfo>;
};

export function useModData(): ModData {
  return usePluginData('mod-data') as ModData;
}

export function useMod(id: string | undefined): ModInfo | undefined {
  const {mods} = useModData();
  return mods.find((m) => m.id === id);
}

/** Title-cases the path of an id that no lang file names, for example minecraft:wheat_seeds -> Wheat Seeds. */
export function fallbackItemName(id: string): string {
  const path = id.includes(':') ? id.split(':')[1] : id;
  return path
    .split(/[_/]/)
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(' ');
}
