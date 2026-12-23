import React from 'react';
import Link from '@docusaurus/Link';
import Layout from '@theme/Layout';
import Heading from '@theme/Heading';
import {ListIcon} from '@site/src/components/ItemDetails';
import {useModData} from '@site/src/lib/modData';
import styles from './index.module.css';

const AREAS = [
  {
    to: '/guide/',
    title: 'Guide Book',
    icon: 'fabcore:riveted_iron_casing',
    text: 'Machines, production lines, power, materials and crops: how everything works and how to build it.',
  },
  {to: '/quests', title: 'Quest Book', icon: 'fabcore:machine_projector', text: 'The quests of the modpack, chapter by chapter.'},
  {to: '/items/', title: 'Items', icon: 'fabcrops:crop_sticks', text: 'Every item and block, with what makes it and what it is used in.'},
];

export default function Home() {
  const {mods} = useModData();
  return (
    <Layout title="Home" description="The official documentation of the Fab mods for Minecraft 1.21.1">
      <header className={styles.hero}>
        <div className="container">
          <Heading as="h1">Fab Mods Wiki</Heading>
          <p className={styles.tagline}>
            The official documentation of the Fab mods for Minecraft 1.21.1 and NeoForge.
          </p>
          <Link to="/changelog" className={styles.version}>
            {mods.map((mod) => `${mod.name} ${mod.version}`).join(' · ')}
          </Link>
        </div>
      </header>
      <main className="container margin-vert--lg">
        <div className={styles.grid}>
          {AREAS.map((area) => (
            <Link key={area.to} to={area.to} className={styles.card}>
              <div className={styles.cardHead}>
                <ListIcon id={area.icon} />
                <Heading as="h2" className={styles.cardTitle}>
                  {area.title}
                </Heading>
              </div>
              <p>{area.text}</p>
              <span className={styles.more}>Open ›</span>
            </Link>
          ))}
        </div>
      </main>
    </Layout>
  );
}
