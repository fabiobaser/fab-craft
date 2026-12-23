import React from 'react';
import Layout from '@theme/Layout';
import Heading from '@theme/Heading';
import VersionHistory from '@site/src/components/VersionHistory';
import {useModData} from '@site/src/lib/modData';

export default function Changelog() {
  const {mods} = useModData();
  return (
    <Layout title="Version history" description="What came in each version of the mods">
      <main className="container margin-vert--lg markdown">
        <Heading as="h1">Version history</Heading>
        <p>
          What came in each version of the mods: the pages that carry an “Added in version” badge, and the sections with
          a badge of their own. This list is made from the wiki pages, so it is complete only as far as the pages are.
        </p>
        {mods.map((mod) => (
          <section key={mod.id}>
            <Heading as="h2" id={mod.id}>
              {mod.name}
            </Heading>
            <VersionHistory mod={mod} />
          </section>
        ))}
      </main>
    </Layout>
  );
}
