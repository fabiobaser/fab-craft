import React from 'react';
import Link from '@docusaurus/Link';
import Heading from '@theme/Heading';
import {useActivePlugin} from '@docusaurus/plugin-content-docs/client';
import {useMod, type HistoryEntry} from '@site/src/lib/modData';
import {compareVersions} from '@site/src/lib/semver';
import {versionAnchor} from './VersionBadge';
import styles from './VersionHistory.module.css';

/** All versions of the mod, newest first, with the pages and sections that came in each. Made from the docs. */
export default function VersionHistory() {
  const plugin = useActivePlugin();
  const mod = useMod(plugin?.pluginId);
  if (!mod) return null;
  const byVersion = new Map<string, HistoryEntry[]>();
  for (const entry of mod.history) {
    byVersion.set(entry.version, [...(byVersion.get(entry.version) ?? []), entry]);
  }
  const versions = Array.from(byVersion.keys()).sort((a, b) => compareVersions(b, a));
  if (versions.length === 0) return <p>No page has a version yet.</p>;
  return (
    <div>
      {versions.map((version) => {
        const cmp = compareVersions(version, mod.version);
        const entries = byVersion.get(version)!.sort((a, b) => a.title.localeCompare(b.title));
        return (
          <section key={version} className={styles.version}>
            <Heading as="h2" id={versionAnchor(version)}>
              Version {version}
              {cmp > 0 ? <span className={styles.unreleased}>not released yet</span> : null}
              {cmp === 0 ? <span className={styles.current}>current</span> : null}
            </Heading>
            <ul>
              {entries.map((entry) => (
                <li key={entry.permalink + (entry.section ?? '')}>
                  <Link to={entry.permalink}>{entry.title}</Link>
                  {entry.section ? <> › {entry.section}</> : null}
                </li>
              ))}
            </ul>
          </section>
        );
      })}
    </div>
  );
}
