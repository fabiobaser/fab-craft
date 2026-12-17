import React from 'react';
import Link from '@docusaurus/Link';
import {useDoc} from '@docusaurus/plugin-content-docs/client';
import {fallbackItemName, useModData} from '@site/src/lib/modData';
import {useModelIcon} from '@site/src/lib/useModelIcon';
import clsx from 'clsx';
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
 * An item or block of the game: its icon and name. Links to the item's own page, or for items of other mods to the
 * page that lists the item under `items` in its front matter. Names and icons come from the mods' assets; items of other mods show a name made from their id. Blocks
 * with a model get a 3D icon once the page has loaded.
 */
export default function Item({id, iconOnly}: {id: string; iconOnly?: boolean}) {
  const {items} = useModData();
  const current = useCurrentPermalink();
  const item = items[id];
  const modelIcon = useModelIcon(item?.model);
  const iconUrl = modelIcon ?? item?.icon;
  const name = item?.name && item.name !== id ? item.name : fallbackItemName(id);
  const icon = iconUrl ? (
    <img
      className={clsx(styles.icon, modelIcon && styles.icon3d)}
      src={iconUrl}
      alt={iconOnly ? name : ''}
      title={iconOnly ? name : undefined}
    />
  ) : iconOnly ? (
    <span className={styles.placeholder} title={name} />
  ) : null;
  const content = (
    <span className={styles.item}>
      {icon}
      {iconOnly ? null : <span>{name}</span>}
    </span>
  );
  const target = item?.page ?? item?.described?.[0]?.permalink;
  return target && target !== current ? (
    <Link className={styles.link} to={target}>
      {content}
    </Link>
  ) : (
    content
  );
}
