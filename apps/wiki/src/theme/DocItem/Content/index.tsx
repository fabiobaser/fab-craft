import React, {type ReactNode} from 'react';
import clsx from 'clsx';
import {ThemeClassNames} from '@docusaurus/theme-common';
import {useDoc} from '@docusaurus/plugin-content-docs/client';
import Heading from '@theme/Heading';
import MDXContent from '@theme/MDXContent';
import {useDocMod} from '@site/src/components/Since';
import VersionBadge from '@site/src/components/VersionBadge';
import {useModData} from '@site/src/lib/modData';
import {useModelIcon} from '@site/src/lib/useModelIcon';

/**
 * The page with its title from the front matter, and under it the badge of the version the page came in (front
 * matter `since`). Pages therefore have no # heading of their own. A page about a block (the first entry of `items`
 * has a model) shows the block in 3D next to its title.
 */
export default function DocItemContent({children}: {children: ReactNode}): ReactNode {
  const {metadata, frontMatter, contentTitle} = useDoc();
  const mod = useDocMod();
  const since = (frontMatter as {since?: string}).since;
  const showTitle = !frontMatter.hide_title && typeof contentTitle === 'undefined';
  const {items} = useModData();
  // An item page shows its item, other pages the first item they are about
  const itemPage = (frontMatter as {item?: string}).item;
  const firstItem = itemPage ?? ((frontMatter as {items?: string[]}).items ?? [])[0];
  const modelIcon = useModelIcon(firstItem ? items[firstItem]?.model : undefined);
  const blockIcon = modelIcon ?? (itemPage ? items[itemPage]?.icon : undefined);
  return (
    <div className={clsx(ThemeClassNames.docs.docMarkdown, 'markdown')}>
      {showTitle || since ? (
        <header className="doc-header">
          {showTitle ? (
            <div className="doc-title">
              {blockIcon ? (
                <img className={clsx('doc-title-icon', !modelIcon && 'doc-title-icon-flat')} src={blockIcon} alt="" />
              ) : null}
              <Heading as="h1">{metadata.title}</Heading>
            </div>
          ) : null}
          {since && mod ? <VersionBadge modId={mod} version={String(since)} /> : null}
        </header>
      ) : null}
      <MDXContent>{children}</MDXContent>
    </div>
  );
}
