import fs from 'node:fs';
import path from 'node:path';
import {themes as prismThemes} from 'prism-react-renderer';
import type {Config} from '@docusaurus/types';
import type * as Preset from '@docusaurus/preset-classic';
import mods from './mods.config';
import modDataPlugin from './plugins/mod-data';
import questsPlugin from './plugins/quests';
import remarkGameScene from './plugins/remark-game-scene';
import {writeItemPages} from './plugins/item-pages';

const repoRoot = path.resolve(__dirname, '../..');
const generatedStaticDir = path.join(__dirname, '.generated/static');
fs.mkdirSync(generatedStaticDir, {recursive: true});
for (const dir of ['models', 'scenes', 'img/textures']) fs.mkdirSync(path.join(generatedStaticDir, dir), {recursive: true});

writeItemPages(repoRoot, __dirname, mods);

/** The mod's name from its gradle.properties, for the footer. */
function modName(folder: string): string {
  const props = fs.readFileSync(path.join(repoRoot, 'mods', folder, 'gradle.properties'), 'utf8');
  return props.match(/^mod_name=(.*)$/m)?.[1].trim() ?? folder;
}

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
    [questsPlugin, {repoRoot}],
    // One docs instance per mod: its own folder, URL path and sidebar.
    ...mods.map((mod) => [
      '@docusaurus/plugin-content-docs',
      {
        id: mod.id,
        path: `docs/${mod.id}`,
        routeBasePath: mod.id,
        sidebarPath: './sidebars.ts',
        breadcrumbs: false,
        beforeDefaultRemarkPlugins: [remarkGameScene],
      },
    ]),
  ],

  themeConfig: {
    colorMode: {defaultMode: 'dark', respectPrefersColorScheme: false},
    docs: {sidebar: {hideable: false, autoCollapseCategories: false}},
    navbar: {
      title: 'Fab Mods Wiki',
      logo: {alt: 'Fab Mods', src: 'img/logo.svg', srcDark: 'img/logo-dark.svg'},
      items: [
        {type: 'custom-modSwitcher', position: 'left'},
        {to: '/recipes', label: 'Recipes', position: 'left'},
        {to: '/quests', label: 'Quests', position: 'left'},
        {type: 'search', position: 'right'},
        {type: 'custom-modVersion', position: 'right'},
      ],
    },
    footer: {
      links: [
        {title: 'Mods', items: mods.map((mod) => ({label: modName(mod.folder), to: `/${mod.id}/`}))},
        {title: 'Version history', items: mods.map((mod) => ({label: modName(mod.folder), to: `/${mod.id}/changelog`}))},
      ],
      copyright: 'Fab Mods for Minecraft 1.21.1 and NeoForge. Numbers are the defaults of the mods; a modpack can change them.',
    },
    tableOfContents: {minHeadingLevel: 2, maxHeadingLevel: 3},
    prism: {theme: prismThemes.github, darkTheme: prismThemes.vsDark, additionalLanguages: ['json']},
  } satisfies Preset.ThemeConfig,
};

export default config;
