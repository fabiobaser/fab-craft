import React, {useState, type ReactNode} from 'react';
import Link from '@docusaurus/Link';
import clsx from 'clsx';
import {useIconUrl} from '@site/src/lib/recipe-viewer/useDump';
import {itemQuery, searchItems, type Item, type ItemLink} from '@site/src/lib/recipe-viewer/items';
import styles from './styles.module.css';

/** An icon the export rendered; without one an empty space of the same size */
export function StackIcon({icon}: {icon: string | null | undefined}): ReactNode {
  const url = useIconUrl()(icon);
  if (!url) return <span aria-hidden className={styles.icon} />;
  return <img src={url} alt="" loading="lazy" draggable={false} className={styles.icon} />;
}

/** Link to an item in the Recipe Viewer */
export function ItemLinkTo({link, className, children, current}: {link: ItemLink; className?: string; children: ReactNode; current?: boolean}) {
  return (
    <Link to={`/recipes${itemQuery(link)}`} className={className} aria-current={current ? 'page' : undefined}>
      {children}
    </Link>
  );
}

/** Icon, name and id of an item in a list */
export function Entry({icon, name, id}: {icon: string | null | undefined; name: string; id?: string | null}): ReactNode {
  return (
    <span className={styles.entry}>
      <StackIcon icon={icon} />
      <span className={styles.entryText}>
        <span className={styles.truncate}>{name}</span>
        {id ? <span className={clsx(styles.truncate, styles.muted, styles.small)}>{id}</span> : null}
      </span>
    </span>
  );
}

export function SearchInput({label, value, onChange}: {label: string; value: string; onChange: (value: string) => void}) {
  return (
    <input
      type="search"
      className={styles.search}
      aria-label={label}
      placeholder={`${label}…`}
      value={value}
      onChange={(e) => onChange(e.target.value)}
    />
  );
}

/** A real dump has thousands of items; without virtualisation only the first matches are drawn. */
const MAX_VISIBLE = 200;

/** The item list on the left, with search */
export function Sidebar({items, selectedKey}: {items: readonly Item[]; selectedKey: string | undefined}): ReactNode {
  const [query, setQuery] = useState('');
  const matches = searchItems(items, query);
  return (
    <aside className={styles.sidebar}>
      <div className={styles.sidebarSearch}>
        <SearchInput label="Search item" value={query} onChange={setQuery} />
      </div>
      <nav aria-label="Items" className={styles.sidebarList}>
        {matches.slice(0, MAX_VISIBLE).map((item) => (
          <ItemLinkTo
            key={item.key}
            link={item.link}
            current={item.key === selectedKey}
            className={clsx(styles.button, styles.buttonFull)}>
            <Entry icon={item.stack.icon} name={item.name} id={item.stack.id} />
          </ItemLinkTo>
        ))}
        {matches.length === 0 ? <p className={clsx(styles.muted, styles.small)}>No matches.</p> : null}
      </nav>
      <p className={styles.sidebarFoot}>
        {Math.min(matches.length, MAX_VISIBLE)} of {items.length} items
      </p>
    </aside>
  );
}
