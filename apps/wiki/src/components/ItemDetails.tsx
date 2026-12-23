import React, {type ReactNode} from 'react';
import Link from '@docusaurus/Link';
import Heading from '@theme/Heading';
import {useDoc} from '@docusaurus/plugin-content-docs/client';
import {useMod, useModData} from '@site/src/lib/modData';
import {madeBy, usedIn} from '@site/src/lib/recipes';
import {useModelIcon} from '@site/src/lib/useModelIcon';
import RecipeCard from './RecipeCard';
import styles from './ItemDetails.module.css';

/**
 * The body of an item page (made by plugins/item-pages.ts): the item's id, the pages about it, and the recipes that
 * make it and that use it.
 */
export default function ItemDetails({id}: {id: string}): ReactNode {
  const {items, recipes, tags} = useModData();
  const current = useDoc().metadata.permalink;
  const item = items[id];
  const made = madeBy(recipes, id);
  const used = usedIn(recipes, id, tags);
  const itemTags = Object.entries(tags)
    .filter(([, ids]) => ids.includes(id))
    .map(([tag]) => tag);
  return (
    <>
      <dl className={styles.facts}>
        <dt>ID</dt>
        <dd>
          <code>{id}</code>
        </dd>
        {itemTags.length ? (
          <>
            <dt>Tags</dt>
            <dd>
              {itemTags.map((tag) => (
                <code key={tag}>#{tag}</code>
              ))}
            </dd>
          </>
        ) : null}
        {item?.plannable ? (
          <>
            <dt>Plan</dt>
            <dd>
              <Link to={`/recipes?item=${encodeURIComponent(`item/${id.replace(':', '/')}`)}`}>Open in the Recipe Viewer</Link>
            </dd>
          </>
        ) : null}
        {item?.described?.length ? (
          <>
            <dt>Described in</dt>
            <dd>
              {item.described.map((page, i) => (
                <React.Fragment key={page.permalink}>
                  {i > 0 ? ', ' : null}
                  <Link to={page.permalink}>{page.title}</Link>
                </React.Fragment>
              ))}
            </dd>
          </>
        ) : null}
      </dl>

      <Heading as="h2" id="made-by">
        Made by
      </Heading>
      {made.length ? (
        <div className={styles.recipes}>
          {made.map((recipe, i) => (
            <RecipeCard key={i} recipe={recipe} current={current} />
          ))}
        </div>
      ) : (
        <p className={styles.none}>No recipe in this wiki makes it.</p>
      )}

      <Heading as="h2" id="used-in">
        Used in
      </Heading>
      {used.length ? (
        <div className={styles.recipes}>
          {used.map((recipe, i) => (
            <RecipeCard key={i} recipe={recipe} current={current} />
          ))}
        </div>
      ) : (
        <p className={styles.none}>No recipe in this wiki uses it.</p>
      )}
    </>
  );
}

/** All items of a mod that have a page, as a grid of icons and names under the mod's name (the Items overview) */
export function ItemList({mod, namespace}: {mod: string; namespace: string}): ReactNode {
  const {items} = useModData();
  const name = useMod(mod)?.name;
  const list = Object.entries(items)
    .filter(([id, item]) => id.startsWith(`${namespace}:`) && item.page)
    .sort((a, b) => a[1].name.localeCompare(b[1].name));
  return (
    <>
      <Heading as="h2" id={mod}>
        {name}
      </Heading>
      <ul className={styles.list}>
        {list.map(([id, item]) => (
          <li key={id}>
            <Link to={item.page!} className={styles.entry}>
              <ListIcon id={id} />
              <span>{item.name}</span>
            </Link>
          </li>
        ))}
      </ul>
    </>
  );
}

export function ListIcon({id}: {id: string}): ReactNode {
  const {items} = useModData();
  const model = useModelIcon(items[id]?.model);
  const url = model ?? items[id]?.icon;
  return url ? (
    <img className={model ? styles.icon : styles.iconFlat} src={url} alt="" />
  ) : (
    <span className={styles.iconFlat} />
  );
}
