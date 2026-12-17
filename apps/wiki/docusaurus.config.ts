import fs from 'node:fs';
import path from 'node:path';
import {themes as prismThemes} from 'prism-react-renderer';
import type {Config} from '@docusaurus/types';
import type * as Preset from '@docusaurus/preset-classic';
import mods from './mods.config';
import modDataPlugin from './plugins/mod-data';

const repoRoot = path.resolve(__dirname, '../..');
const generatedStaticDir = path.join(__dirname, '.generated/static');
fs.mkdirSync(generatedStaticDir, {recursive: true});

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
    // One docs instance per mod: its own folder, URL path and sidebar.
    ...mods.map((mod) => [
      '@docusaurus/plugin-content-docs',
      {
        id: mod.id,
        path: `docs/${mod.id}`,
        routeBasePath: mod.id,
        sidebarPath: './sidebars.ts',
        editUrl: undefined,
      },
    ]),
  ],

  themeConfig: {
    colorMode: {respectPrefersColorScheme: true},
    docs: {sidebar: {hideable: true, autoCollapseCategories: false}},
    navbar: {
      title: 'Fab Mods Wiki',
      logo: {alt: 'Fab Mods', src: 'img/logo.svg'},
      items: [{type: 'custom-modSwitcher', position: 'left'}],
    },
    footer: {
      style: 'dark',
      copyright: 'Fab Mods for Minecraft 1.21.1 and NeoForge. Numbers are the defaults of the mods; a modpack can change them.',
    },
    tableOfContents: {minHeadingLevel: 2, maxHeadingLevel: 3},
    prism: {theme: prismThemes.github, darkTheme: prismThemes.dracula, additionalLanguages: ['json']},
  } satisfies Preset.ThemeConfig,
};

export default config;
