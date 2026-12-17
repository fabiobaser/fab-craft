import React from 'react';
import {useActivePlugin} from '@docusaurus/plugin-content-docs/client';
import VersionBadge from './VersionBadge';

/**
 * Marks a section that came in a later version than its page. Put it on its own line below the heading:
 *
 *   ## Vacuum mode
 *
 *   <Since version="1.1.0" />
 *
 * The version history of the mod lists the section with its heading.
 */
export default function Since({version}: {version: string}) {
  const plugin = useActivePlugin();
  if (!plugin) return null;
  return (
    <p>
      <VersionBadge modId={plugin.pluginId} version={version} />
    </p>
  );
}
