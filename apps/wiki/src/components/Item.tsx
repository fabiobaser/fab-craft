import React from 'react';
import Link from '@docusaurus/Link';
import {useDoc} from '@docusaurus/plugin-content-docs/client';
import {fallbackItemName, useModData} from '@site/src/lib/modData';
import styles from './Item.module.css';

function useCurrentPermalink(): string | undefined {
  try {
    // eslint-disable-next-line react-hooks/rules-of-hooks
    return useDoc().metadata.permalink;
  } catch {
    return undefined;
  }
}

/**
 * An item or block of the game: its icon and name. Links to the page that lists the item under `items` in its front
 * matter. Names and icons come from the mods' assets; items of other mods show a name made from their id.
 */
export default function Item({id, iconOnly}: {id: string; iconOnly?: boolean}) {
  const {items} = useModData();
  const current = useCurrentPermalink();
  const item = items[id];
  const name = item?.name && item.name !== id ? item.name : fallbackItemName(id);
  const icon = item?.icon ? (
    <img className={styles.icon} src={item.icon} alt={iconOnly ? name : ''} title={iconOnly ? name : undefined} />
  ) : iconOnly ? (
    <span className={styles.placeholder} title={name} />
  ) : null;
  const content = (
    <span className={styles.item}>
      {icon}
      {iconOnly ? null : <span>{name}</span>}
    </span>
  );
  return item?.permalink && item.permalink !== current ? (
    <Link className={styles.link} to={item.permalink}>
      {content}
    </Link>
  ) : (
    content
  );
}
