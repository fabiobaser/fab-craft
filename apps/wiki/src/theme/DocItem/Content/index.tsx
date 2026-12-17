import React, {type ReactNode} from 'react';
import clsx from 'clsx';
import {ThemeClassNames} from '@docusaurus/theme-common';
import {useActivePlugin, useDoc} from '@docusaurus/plugin-content-docs/client';
import Heading from '@theme/Heading';
import MDXContent from '@theme/MDXContent';
import VersionBadge from '@site/src/components/VersionBadge';

/**
 * The page with its title from the front matter, and under it the badge of the version the page came in (front
 * matter `since`). Pages therefore have no # heading of their own.
 */
export default function DocItemContent({children}: {children: ReactNode}): ReactNode {
  const {metadata, frontMatter, contentTitle} = useDoc();
  const plugin = useActivePlugin();
  const since = (frontMatter as {since?: string}).since;
  const showTitle = !frontMatter.hide_title && typeof contentTitle === 'undefined';
  return (
    <div className={clsx(ThemeClassNames.docs.docMarkdown, 'markdown')}>
      {showTitle || since ? (
        <header className="doc-header">
          {showTitle ? <Heading as="h1">{metadata.title}</Heading> : null}
          {since && plugin ? <VersionBadge modId={plugin.pluginId} version={String(since)} /> : null}
        </header>
      ) : null}
      <MDXContent>{children}</MDXContent>
    </div>
  );
}
