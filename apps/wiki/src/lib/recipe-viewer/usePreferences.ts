import {useState} from 'react';
import type {Choices} from './recipeGraph';

/** Keys in localStorage, with a prefix of their own so that they do not clash with other pages of the wiki */
const PREFIX = 'recipe-viewer.';

/** A value kept in localStorage; `parse` gets `null` when nothing is stored. */
function useStored<T>(storageKey: string, parse: (json: unknown) => T, serialize: (value: T) => unknown) {
  const [value, setValue] = useState(() => {
    try {
      return parse(JSON.parse(localStorage.getItem(PREFIX + storageKey) ?? 'null'));
    } catch {
      return parse(null);
    }
  });

  const store = (next: T) => {
    setValue(next);
    try {
      localStorage.setItem(PREFIX + storageKey, JSON.stringify(serialize(next)));
    } catch {
      // Storage blocked: the choice lasts until the view changes.
    }
    return next;
  };

  return [value, store] as const;
}

/** Items (`stackKey`) that count as input and are not broken down further; for all plans */
export function useInputs() {
  const [inputs, store] = useStored<ReadonlySet<string>>(
    'inputs',
    (json) => new Set(Array.isArray(json) ? (json as string[]) : []),
    (set) => Array.from(set),
  );

  const setInput = (key: string, isInput: boolean) => {
    const next = new Set(inputs);
    if (isInput) next.add(key);
    else next.delete(key);
    return store(next);
  };

  return {inputs, setInput};
}

/** A stored mapping; without a value the automatic choice applies again. */
function useStoredChoices(storageKey: string) {
  const [defaults, store] = useStored<Choices>(
    storageKey,
    (json) => new Map(Array.isArray(json) ? (json as [string, string][]) : []),
    (map) => Array.from(map),
  );

  const setDefault = (key: string, value: string | undefined) => {
    const next = new Map(defaults);
    if (value) next.set(key, value);
    else next.delete(key);
    store(next);
  };

  return {defaults, setDefault};
}

/** Preferred item (`stackKey`) per group (`defaultKey`); for all plans */
export const useGroupDefaults = () => useStoredChoices('groupDefaults');

/** Preferred recipe (`Recipe.key`) per item (`stackKey`); for all plans */
export const useRecipeDefaults = () => useStoredChoices('recipeDefaults');
