import React, {useMemo, useState, type ReactNode} from 'react';
import clsx from 'clsx';
import Link from '@docusaurus/Link';
import {useLocation} from '@docusaurus/router';
import {useColorMode} from '@docusaurus/theme-common';
import {CategoriesContext} from '@site/src/lib/recipe-viewer/categories';
import {buildItems, findByLink, itemQuery, parseItemQuery, type Item} from '@site/src/lib/recipe-viewer/items';
import {useDump, ViewerContext} from '@site/src/lib/recipe-viewer/useDump';
import {RecipeGraph} from './RecipeGraph';
import {Defaults} from './Defaults';
import {Sidebar} from './parts';
import styles from './styles.module.css';
import '@xyflow/react/dist/style.css';

/** The item shown when the address names none: the first Fab Core item, else the first item */
function startItem(items: readonly Item[]): Item | undefined {
  return items.find((item) => item.stack.id?.startsWith('fabcore:')) ?? items[0];
}

/**
 * The Recipe Viewer: every recipe of the dump that `npm run import-recipes` took from Fab Core's /recipedump.
 * The item is in the address (`?item=item/fabcore/pig_iron`), the defaults view is `?view=defaults`.
 */
export default function RecipeViewer(): ReactNode {
  const {dump, error} = useDump();
  const {colorMode} = useColorMode();
  const {search} = useLocation();
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const items = useMemo(() => (dump ? buildItems(dump.recipes) : []), [dump]);
  const itemsByKey = useMemo(() => new Map(items.map((item) => [item.key, item])), [items]);
  const categories = useMemo(() => new Map(dump?.categories.map((c) => [c.id, c])), [dump]);

  const showDefaults = new URLSearchParams(search).get('view') === 'defaults';
  const link = parseItemQuery(search);
  const item = link ? findByLink(items, link) : startItem(items);

  return (
    <ViewerContext value={{dump, items, theme: colorMode}}>
      <CategoriesContext value={categories}>
        <div className={styles.viewer}>
          <div className={styles.bar}>
            <div className={styles.barStart}>
              <button
                type="button"
                className={clsx(styles.button, styles.iconButton)}
                aria-label={sidebarOpen ? 'Hide item list' : 'Show item list'}
                aria-pressed={sidebarOpen}
                onClick={() => setSidebarOpen(!sidebarOpen)}>
                ☰
              </button>
              <h1 className={styles.title}>Recipe Viewer</h1>
              {dump ? (
                <span className={clsx(styles.small, styles.muted, styles.truncate)}>
                  {dump.recipes.length.toLocaleString('en')} recipes · Minecraft {dump.meta.minecraftVersion}
                </span>
              ) : null}
            </div>
            <div className={styles.tabs}>
              <Link to={item ? `/recipes${itemQuery(item.link)}` : '/recipes'} className={styles.button} aria-current={showDefaults ? undefined : 'page'}>
                Plan
              </Link>
              <Link to="/recipes?view=defaults" className={styles.button} aria-current={showDefaults ? 'page' : undefined}>
                Defaults
              </Link>
            </div>
            <div />
          </div>
          <div className={styles.body}>
            {sidebarOpen && !showDefaults ? <Sidebar items={items} selectedKey={item?.key} /> : null}
            {error ? <p className={styles.error}>{error}</p> : null}
            {!dump && !error ? <p className={styles.notice}>Loading recipes…</p> : null}
            {dump && showDefaults ? <Defaults /> : null}
            {dump && !showDefaults && item ? (
              <RecipeGraph key={`${dump.meta.timestamp}:${item.key}`} item={item} items={itemsByKey} theme={colorMode} />
            ) : null}
            {dump && !showDefaults && !item ? (
              <p className={styles.notice}>No recipe makes {link ? `${link.namespace}:${link.path}` : 'anything'}.</p>
            ) : null}
          </div>
        </div>
      </CategoriesContext>
    </ViewerContext>
  );
}
