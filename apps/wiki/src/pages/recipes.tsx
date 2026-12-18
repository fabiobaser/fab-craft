import React, {type ReactNode} from 'react';
import Layout from '@theme/Layout';
import BrowserOnly from '@docusaurus/BrowserOnly';

/** The Recipe Viewer runs only in the browser: it loads the dump and keeps its defaults in localStorage. */
export default function RecipesPage(): ReactNode {
  return (
    <Layout title="Recipe Viewer" description="Every recipe of the modpack as a plan, with amounts, machines and raw materials" noFooter>
      <BrowserOnly fallback={<p style={{padding: '1rem'}}>Loading the Recipe Viewer…</p>}>
        {() => {
          const RecipeViewer = require('@site/src/components/RecipeViewer').default;
          return <RecipeViewer />;
        }}
      </BrowserOnly>
    </Layout>
  );
}
