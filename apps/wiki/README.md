# Fab Mods Wiki

The official documentation of the Fab mods, built with [Docusaurus](https://docusaurus.io) (React). English only.

```sh
npm install
npm start          # development server on http://localhost:3000
npm run build      # static site in build/; fails on broken links
npm run typecheck
```

Set `WIKI_BASE_URL` (for example `/fab-mods/`) when the site is not served from the root of its domain.

## Structure

| Path | Purpose |
|---|---|
| `mods.config.ts` | The mods of the wiki: URL id, folder in `mods/`, description, icon item |
| `docs/<mod id>/` | The pages of a mod. The sidebar is made from this folder |
| `docs/<mod id>/changelog.mdx` | The mod's version history, made from the pages |
| `plugins/mod-data.ts` | Reads name and version (`gradle.properties`), item names (lang files) and item icons (textures) from the mods, collects the version history and writes the search index |
| `plugins/models.ts` | Resolves block models with their parents into elements and texture URLs, for the 3D icons |
| `src/lib/render3d.ts` | Renders those models in the browser (three.js) as inventory icons |
| `plugins/search-index.ts` | Splits each page into one search entry per section, as plain text |
| `src/css/custom.css` | The look: dark zinc theme with Inter and JetBrains Mono, after the docs of Effect (effect.website) |
| `src/components/` | Mod switcher, version badges, `Item`, `VersionHistory` |
| `src/theme/` | Changes to the Docusaurus theme: mod switcher in the navbar, version badge under the page title, components every page can use, search |

### Adding a mod

1. Add an entry to `mods.config.ts`.
2. Create `docs/<id>/index.md` (with `sidebar_label: Overview`) and copy `changelog.mdx` from another mod.

## Block icons

Items that are blocks with a model are shown in 3D, as in the inventory of the game: blocks with a cube model
(`minecraft:block/cube_all`, `cube`, `cube_column`, `cube_bottom_top`, `orientable`), blocks with their own elements, and
the controllers of the multiblocks (`mods/<mod>/src/main/mbd2/<name>/<name>_controller.json`). The build writes the
resolved models to `models/` and their textures to `img/textures/`; the browser renders each one once with three.js
and shows the flat texture until then. A page about a block (the first entry of `items`) shows it large next to its
title.

A model whose textures are not in the mods, such as Minecraft's own (the Crop Sticks use `minecraft:block/oak_planks`),
gets no 3D icon: Minecraft's textures may not be published with the wiki. Flat items (`item/generated`) stay flat.

## Search

The search button in the navbar, `Ctrl K` (`⌘ K`) or `/` opens a search over all mods, with hits of the open mod first.
It runs in the browser with [MiniSearch](https://github.com/lucaong/minisearch): the build writes `search-index.json`
with one entry per page intro and per `##`/`###` section, and the dialog loads it when it opens for the first time. New
pages are found without any further step.

## Writing pages

A page is a Markdown (MDX) file. Its title is in the front matter, so it has no `#` heading:

```md
---
title: Vacuum Freezer
sidebar_position: 7
since: "1.1.0"
items:
  - fabcore:vacuum_freezer
---

The Vacuum Freezer cools ...
```

| Front matter | Meaning |
|---|---|
| `title` | Page title |
| `sidebar_label` | Shorter name in the sidebar, if needed |
| `sidebar_position` | Order in the sidebar |
| `since` | The version of the mod that added it. Shows "Added in version 1.1.0" under the title, or "Coming in version 1.1.0" while the mod's `mod_version` is older. Always in quotes |
| `items` | Items and blocks the page is about. `<Item>` links to this page |

Folders are categories: `index.md` in a folder is the category's page, `_category_.json` gives its label and position.

### Versions

- A new page about a new feature gets `since` with the version that will release it.
- A section added to an existing page gets a `<Since>` tag on its own line under its heading:

  ```md
  ## Vacuum mode

  <Since version="1.1.0" />
  ```

- Both appear in the mod's version history automatically.

### Components

These work in every page without an import:

| Component | Shows |
|---|---|
| `<Item id="fabcore:pig_iron" />` | Icon and name of an item, as a link to its page |
| `<Item id="fabcore:pig_iron" iconOnly />` | Only the icon, for tables |
| `<Since version="1.1.0" />` | Version badge for a section |
| `<DocCardList />` | Cards of the pages in a category, in its `index.md` |
| `<VersionHistory />` | The version history of the mod |

Links between pages are relative paths to the Markdown files, for example `[Converter](./converter.md)`.
