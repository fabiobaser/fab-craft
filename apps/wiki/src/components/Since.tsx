import React, {type ReactNode} from 'react';
import {useDoc} from '@docusaurus/plugin-content-docs/client';
import VersionBadge from './VersionBadge';

/** The mod a page comes from: front matter `mod`, written by plugins/guide-pages.ts */
export function useDocMod(): string | undefined {
  return (useDoc().frontMatter as {mod?: string}).mod;
}

/**
 * Marks a section that came in a later version than its page, made from `since_sections` of the guide page. The version
 * history lists the section with its heading.
 */
export default function Since({version}: {version: string}): ReactNode {
  const mod = useDocMod();
  if (!mod) return null;
  return (
    <p>
      <VersionBadge modId={mod} version={version} />
    </p>
  );
}
