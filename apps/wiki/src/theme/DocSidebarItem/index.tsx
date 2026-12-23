import React, {type CSSProperties, type ReactNode} from 'react';
import DocSidebarItem from '@theme-original/DocSidebarItem';
import type DocSidebarItemType from '@theme/DocSidebarItem';
import type {WrapperProps} from '@docusaurus/types';
import {useModData} from '@site/src/lib/modData';
import {useModelIcon} from '@site/src/lib/useModelIcon';

type Props = WrapperProps<typeof DocSidebarItemType>;

/** A sidebar entry with the icon of its page in the guide book. The theme passes the extra attributes on to the link. */
export default function DocSidebarItemWrapper(props: Props): ReactNode {
  const {items} = useModData();
  const id = props.item.customProps?.icon as string | undefined;
  const item = id ? items[id] : undefined;
  const modelIcon = useModelIcon(item?.model);
  const icon = modelIcon ?? item?.icon;
  // Without a picture of the item, its place stays empty, so that the titles line up
  const attributes = id
    ? {'data-icon': modelIcon ? '3d' : 'flat', style: {'--sidebar-icon': icon ? `url("${icon}")` : 'none'} as CSSProperties}
    : {};
  return <DocSidebarItem {...props} {...attributes} />;
}
