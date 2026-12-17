import React from 'react';
import Link from '@docusaurus/Link';
import Layout from '@theme/Layout';
import Heading from '@theme/Heading';
import {ModIcon} from '@site/src/components/ModSwitcher';
import {useModData} from '@site/src/lib/modData';
import styles from './index.module.css';

export default function Home() {
  const {mods} = useModData();
  return (
    <Layout title="Home" description="The official documentation of the Fab mods for Minecraft 1.21.1">
      <header className={styles.hero}>
        <div className="container">
          <Heading as="h1">Fab Mods Wiki</Heading>
          <p className={styles.tagline}>
            The official documentation of the Fab mods for Minecraft 1.21.1 and NeoForge. Choose a mod to get started.
          </p>
        </div>
      </header>
      <main className="container margin-vert--lg">
        <div className={styles.grid}>
          {mods.map((mod) => (
            <Link key={mod.id} to={`/${mod.id}/`} className={styles.card}>
              <div className={styles.cardHead}>
                <ModIcon mod={mod} size={40} />
                <div>
                  <Heading as="h2" className={styles.cardTitle}>
                    {mod.name}
                  </Heading>
                  <span className={styles.version}>Version {mod.version}</span>
                </div>
              </div>
              <p>{mod.description}</p>
              <span className={styles.more}>Read the docs ›</span>
            </Link>
          ))}
        </div>
      </main>
    </Layout>
  );
}
