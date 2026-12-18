import {createContext, useEffect, useState} from 'react';
import useBaseUrl from '@docusaurus/useBaseUrl';
import type {Dump} from './dump';
import {FORMAT_VERSION} from './dump';
import type {Item} from './items';

export interface DumpState {
  dump?: Dump;
  error?: string;
}

/** Loads static/recipes/dump.json, which `npm run import-recipes` writes. */
export function useDump(): DumpState {
  const url = useBaseUrl('/recipes/dump.json');
  const [state, setState] = useState<DumpState>({});
  useEffect(() => {
    const controller = new AbortController();
    fetch(url, {signal: controller.signal})
      .then(async (response) => {
        if (!response.ok) throw new Error(`${url}: HTTP ${response.status}. Import a recipe dump first (see the wiki README).`);
        const dump = (await response.json()) as Dump;
        if (dump.formatVersion !== FORMAT_VERSION) {
          throw new Error(`The dump has format version ${dump.formatVersion}; the viewer reads ${FORMAT_VERSION}.`);
        }
        setState({dump});
      })
      .catch((error: unknown) => {
        if (controller.signal.aborted) return;
        setState({error: error instanceof Error ? error.message : String(error)});
      });
    return () => controller.abort();
  }, [url]);
  return state;
}

/** The URL of an icon of the dump */
export function useIconUrl(): (icon: string | null | undefined) => string | undefined {
  const base = useBaseUrl('/recipes/icons/');
  return (icon) => (icon ? base + icon : undefined);
}

/** What the viewer's parts share: the dump and the items made from it */
export interface ViewerData {
  dump: Dump | undefined;
  items: readonly Item[];
  theme: 'light' | 'dark';
}

export const ViewerContext = createContext<ViewerData>({dump: undefined, items: [], theme: 'dark'});
