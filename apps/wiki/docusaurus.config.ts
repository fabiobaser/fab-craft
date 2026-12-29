import fs from 'node:fs';
import path from 'node:path';
import {themes as prismThemes} from 'prism-react-renderer';
import type {Config} from '@docusaurus/types';
import type * as Preset from '@docusaurus/preset-classic';
import mods from './mods.config';
import modDataPlugin from './plugins/mod-data';
import questsPlugin from './plugins/quests';
import remarkGameScene from './plugins/remark-game-scene';
import {DOCS_DIR, writeDocs} from './plugins/docs';

const repoRoot = path.resolve(__dirname, '../..');
const generatedStaticDir = path.join(__dirname, '.generated/static');
fs.mkdirSync(generatedStaticDir, {recursive: true});
for (const dir of ['models', 'scenes', 'img/textures']) fs.mkdirSync(path.join(generatedStaticDir, dir), {recursive: true});

const config: Config = {
  title: 'Fab Mods Wiki',
  tagline: 'The official documentation of the Fab mods',
  favicon: 'img/favicon.svg',

  url: 'https://example.com',
  baseUrl: process.env.WIKI_BASE_URL ?? '/',

  onBrokenLinks: 'throw',
  onBrokenAnchors: 'throw',
  markdown: {hooks: {onBrokenMarkdownLinks: 'throw'}},

  i18n: {defaultLocale: 'en', locales: ['en']},

  staticDirectories: ['static', generatedStaticDir],

  presets: [
    [
      'classic',
      {
        docs: false,
        blog: false,
        theme: {customCss: './src/css/custom.css'},
      } satisfies Preset.Options,
    ],
  ],

  plugins: [
    [modDataPlugin, {repoRoot, mods, generatedStaticDir}],
    [questsPlugin, {repoRoot, mods}],
    [
      '@docusaurus/plugin-content-docs',
      {
        id: 'guide',
        path: `${DOCS_DIR}/guide`,
        routeBasePath: 'guide',
        sidebarPath: './sidebars.ts',
        breadcrumbs: false,
        beforeDefaultRemarkPlugins: [remarkGameScene],
      },
    ],
    [
      '@docusaurus/plugin-content-docs',
      {id: 'items', path: `${DOCS_DIR}/items`, routeBasePath: 'items', sidebarPath: false, breadcrumbs: false},
    ],
  ],

  themeConfig: {
    colorMode: {defaultMode: 'dark', respectPrefersColorScheme: false},
    docs: {sidebar: {hideable: false, autoCollapseCategories: false}},
    navbar: {
      title: 'Fab Mods Wiki',
      logo: {alt: 'Fab Mods', src: 'img/logo.svg', srcDark: 'img/logo-dark.svg'},
      items: [
        {to: '/guide/', activeBasePath: '/guide/', label: 'Guide Book', position: 'left'},
        {to: '/quests', label: 'Quest Book', position: 'left'},
        {to: '/items/', activeBasePath: '/items/', label: 'Items', position: 'left'},
        {type: 'search', position: 'right'},
      ],
    },
    footer: {
      links: [
        {
          title: 'Wiki',
          items: [
            {label: 'Guide Book', to: '/guide/'},
            {label: 'Quest Book', to: '/quests'},
            {label: 'Items', to: '/items/'},
          ],
        },
        {
          title: 'More',
          items: [
            {label: 'Recipe Viewer', to: '/recipes'},
            {label: 'Version history', to: '/changelog'},
          ],
        },
      ],
      copyright: 'Fab Mods for Minecraft 1.21.1 and NeoForge. Numbers are the defaults of the mods; a modpack can change them.',
    },
    tableOfContents: {minHeadingLevel: 2, maxHeadingLevel: 3},
    prism: {theme: prismThemes.github, darkTheme: prismThemes.vsDark, additionalLanguages: ['json']},
  } satisfies Preset.ThemeConfig,
};

export default async function createConfig(): Promise<Config> {
  // The docs plugins read these files when they start
  await writeDocs(repoRoot, __dirname, mods);
  return config;
}
