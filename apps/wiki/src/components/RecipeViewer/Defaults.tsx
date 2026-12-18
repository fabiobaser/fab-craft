import React, {use, useMemo, useState, type ReactNode} from 'react';
import clsx from 'clsx';
import type {Stack} from '@site/src/lib/recipe-viewer/dump';
import {useGroupDefaults, useInputs, useRecipeDefaults} from '@site/src/lib/recipe-viewer/usePreferences';
import {ViewerContext} from '@site/src/lib/recipe-viewer/useDump';
import {CategoriesContext, recipeName} from '@site/src/lib/recipe-viewer/categories';
import {searchItems, stackKey} from '@site/src/lib/recipe-viewer/items';
import {bySimplicity} from '@site/src/lib/recipe-viewer/preference';
import {allGroups, automaticOption, automaticRecipe, yieldOf, type Group} from '@site/src/lib/recipe-viewer/recipeGraph';
import {RecipeSummary} from './RecipeList';
import {Entry, SearchInput, StackIcon} from './parts';
import styles from './styles.module.css';

/** As in the item list: without virtualisation only the first matches are drawn. */
const MAX_GROUPS = 50;
const MAX_ITEMS = 50;
const MAX_MATCHES = 20;

const nameOf = (stack: Stack) => stack.name ?? stack.id ?? '?';

function titleOf({tag, options}: Group): string {
  if (tag) return `#${tag}`;
  const names = options.slice(0, 3).map(nameOf).join(', ');
  return options.length > 3 ? `${names}, …` : names;
}

const rowButton = clsx(styles.button, styles.buttonFull);

function InputSettings() {
  const {items} = use(ViewerContext);
  const {inputs, setInput} = useInputs();
  const [query, setQuery] = useState('');
  const itemsByKey = useMemo(() => new Map(items.map((item) => [item.key, item])), [items]);
  const matches = query.trim() ? searchItems(items, query).filter((item) => !inputs.has(item.key)) : [];

  return (
    <section>
      <h3>Always input</h3>
      <p className={clsx(styles.muted, styles.small)}>These items are not broken down further in a plan, unless they are its target.</p>
      <ul className={styles.list}>
        {Array.from(inputs).map((key) => {
          const item = itemsByKey.get(key);
          const name = item?.name ?? `Not in the current dump: ${key}`;
          return (
            <li key={key} className={styles.entry} style={{padding: '0.2rem 0'}}>
              <StackIcon icon={item?.stack.icon} />
              <span className={styles.truncate} style={{flex: 1}}>
                {name}
              </span>
              <button type="button" className={styles.button} aria-label={`Remove ${name}`} onClick={() => setInput(key, false)}>
                Remove
              </button>
            </li>
          );
        })}
      </ul>
      {inputs.size === 0 ? <p className={clsx(styles.muted, styles.small)}>No inputs yet.</p> : null}
      <SearchInput label="Add item" value={query} onChange={setQuery} />
      {matches.slice(0, MAX_MATCHES).map((item) => (
        <button key={item.key} type="button" className={rowButton} onClick={() => setInput(item.key, true)}>
          <Entry icon={item.stack.icon} name={item.name} id={item.stack.id} />
        </button>
      ))}
      {query.trim() && matches.length === 0 ? <p className={clsx(styles.muted, styles.small)}>No matches.</p> : null}
    </section>
  );
}

/** A card that opens to a list of choices */
function Choice({open, onToggle, head, children}: {open: boolean; onToggle: () => void; head: ReactNode; children: ReactNode}) {
  return (
    <li className={styles.card}>
      <button type="button" className={rowButton} aria-expanded={open} onClick={onToggle}>
        {head}
      </button>
      {open ? <div className={styles.cardOptions}>{children}</div> : null}
    </li>
  );
}

function GroupSettings() {
  const {items} = use(ViewerContext);
  const {defaults, setDefault} = useGroupDefaults();
  const [query, setQuery] = useState('');
  const [openKey, setOpenKey] = useState<string>();
  const groups = useMemo(() => allGroups(items).sort((a, b) => titleOf(a).localeCompare(titleOf(b), 'en')), [items]);

  const needle = query.trim().toLowerCase();
  const matches = groups
    .filter(
      (group) =>
        !needle ||
        group.tag?.toLowerCase().includes(needle) ||
        group.options.some((option) => `${option.name ?? ''} ${option.id ?? ''}`.toLowerCase().includes(needle)),
    )
    // Groups with a default first
    .sort((a, b) => Number(defaults.has(b.key)) - Number(defaults.has(a.key)));

  return (
    <section>
      <h3>Group defaults</h3>
      <p className={clsx(styles.muted, styles.small)}>Which item a plan takes when an ingredient accepts several. Automatic takes the shortest ID.</p>
      <SearchInput label="Search group or item" value={query} onChange={setQuery} />
      <ul className={styles.list} style={{marginTop: '0.5rem'}}>
        {matches.slice(0, MAX_GROUPS).map((group) => {
          const chosen = group.options.find((option) => stackKey(option) === defaults.get(group.key));
          const open = openKey === group.key;
          const automaticName = `Automatic (${nameOf(automaticOption(group.options)!)})`;
          return (
            <Choice
              key={group.key}
              open={open}
              onToggle={() => setOpenKey(open ? undefined : group.key)}
              head={<Entry icon={(chosen ?? group.options[0]).icon} name={titleOf(group)} id={chosen ? `Default: ${nameOf(chosen)}` : automaticName} />}>
              {[undefined, ...group.options].map((option) => (
                <button
                  key={option ? stackKey(option) : ''}
                  type="button"
                  className={rowButton}
                  aria-pressed={option === chosen}
                  onClick={() => {
                    setDefault(group.key, option && stackKey(option));
                    setOpenKey(undefined);
                  }}>
                  {option ? <Entry icon={option.icon} name={nameOf(option)} /> : automaticName}
                </button>
              ))}
            </Choice>
          );
        })}
      </ul>
      <p className={clsx(styles.muted, styles.small)}>
        {Math.min(matches.length, MAX_GROUPS)} of {groups.length} groups
      </p>
    </section>
  );
}

function RecipeSettings() {
  const {items} = use(ViewerContext);
  const categories = use(CategoriesContext);
  const {defaults, setDefault} = useRecipeDefaults();
  const [query, setQuery] = useState('');
  const [openKey, setOpenKey] = useState<string>();
  const itemsByKey = useMemo(() => new Map(items.map((item) => [item.key, item])), [items]);
  const choosable = useMemo(() => items.filter((item) => item.recipes.filter((recipe) => yieldOf(recipe, item.key) > 0).length > 1), [items]);

  // Items with a default first
  const matches = searchItems(choosable, query).toSorted((a, b) => Number(defaults.has(b.key)) - Number(defaults.has(a.key)));

  return (
    <section>
      <h3>Recipe defaults</h3>
      <p className={clsx(styles.muted, styles.small)}>Which recipe a plan takes when an item has several. A recipe that would create a loop is skipped.</p>
      <SearchInput label="Search item" value={query} onChange={setQuery} />
      <ul className={styles.list} style={{marginTop: '0.5rem'}}>
        {matches.slice(0, MAX_ITEMS).map((item) => {
          const recipes = item.recipes.filter((recipe) => yieldOf(recipe, item.key) > 0);
          const chosen = recipes.find((recipe) => recipe.key === defaults.get(item.key));
          const open = openKey === item.key;
          const automatic = automaticRecipe(item, itemsByKey);
          const automaticName = automatic ? `Automatic (${recipeName(categories, automatic)})` : 'Automatic (none)';
          return (
            <Choice
              key={item.key}
              open={open}
              onToggle={() => setOpenKey(open ? undefined : item.key)}
              head={
                <Entry
                  icon={item.stack.icon}
                  name={item.name}
                  id={`${chosen ? `Default: ${recipeName(categories, chosen)}` : automaticName} · ${recipes.length} recipes`}
                />
              }>
              {[undefined, ...recipes.toSorted(bySimplicity)].map((recipe) => (
                <button
                  key={recipe?.key ?? ''}
                  type="button"
                  className={rowButton}
                  aria-pressed={recipe === chosen}
                  onClick={() => {
                    setDefault(item.key, recipe?.key);
                    setOpenKey(undefined);
                  }}>
                  {recipe ? <RecipeSummary product={item.key} recipe={recipe} /> : automaticName}
                </button>
              ))}
            </Choice>
          );
        })}
      </ul>
      <p className={clsx(styles.muted, styles.small)}>
        {Math.min(matches.length, MAX_ITEMS)} of {choosable.length} items
      </p>
    </section>
  );
}

/** Settings that apply to all plans, kept in the browser */
export function Defaults(): ReactNode {
  return (
    <div className={styles.page}>
      <div className={styles.pageInner}>
        <h2>Defaults</h2>
        <p className={clsx(styles.muted, styles.small)}>These settings apply to all plans and are kept in this browser.</p>
        <InputSettings />
        <RecipeSettings />
        <GroupSettings />
      </div>
    </div>
  );
}
