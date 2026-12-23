import React from 'react';
import clsx from 'clsx';
import Link from '@docusaurus/Link';
import {useMod} from '@site/src/lib/modData';
import {compareVersions} from '@site/src/lib/semver';
import styles from './VersionBadge.module.css';

export function versionAnchor(modId: string, version: string): string {
  return `${modId}-v${version.replace(/\./g, '-')}`;
}

/**
 * "Added in version X" for a page or section. If X is newer than the mod's current version, the feature is not
 * released yet and the badge says "Coming in version X". Links to the version history.
 */
export default function VersionBadge({modId, version}: {modId: string; version: string}) {
  const mod = useMod(modId);
  const unreleased = mod ? compareVersions(version, mod.version) > 0 : false;
  const label = unreleased ? 'Coming in version' : 'Added in version';
  return (
    <Link
      to={`/changelog#${versionAnchor(modId, version)}`}
      className={clsx(styles.badge, unreleased && styles.unreleased)}
      title={unreleased ? `Not released yet. ${mod?.name} is at version ${mod?.version}.` : `See what came in ${mod?.name} ${version}`}>
      <span className={styles.dot} aria-hidden />
      {label} {version}
    </Link>
  );
}
