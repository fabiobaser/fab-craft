# Fab Mods Wiki

The official documentation of the Fab mods, built with [Docusaurus](https://docusaurus.io) (React). English only.

```sh
npm install
npm start          # development server on http://localhost:3000
npm run build      # static site in build/; fails on broken links
npm run typecheck
npm run import-recipes   # recipe dump of the playground instance for the Recipe Viewer, see below
```

Set `WIKI_BASE_URL` (for example `/fab-mods/`) when the site is not served from the root of its domain.

## Structure

| Path | Purpose |
|---|---|
| `mods.config.ts` | The mods of the wiki: id, folder in `mods/`, place of its chapter in the guide |
| `plugins/docs.ts` | Writes the guide books of all mods as one guide to `.generated/docs/guide/` (`/guide/`) and the item pages to `.generated/docs/items/` (`/items/`), both not in version control. The sidebar is made from the guide folder |
| `plugins/guide-pages.ts` | Turns the GuideME pages of a mod into wiki pages, see [Writing pages](#writing-pages) |
| `item-names.json` | Names of items of other mods for which the id gives a wrong name and the recipe dump has none, for example items the pack switches off |
| `src/pages/changelog.tsx` | The version history of the mods (`/changelog`), made from the pages |
| `plugins/mod-data.ts` | Reads name and version (`gradle.properties`), item names (lang files) and item icons from the mods, compiles the 3D scenes, collects the version history and writes the search index |
| `plugins/blocks.ts` | Everything about blocks: models and textures of the mods and of Minecraft, block states, Fab Crops plants, formed machines (Blockbench files) |
| `plugins/models.ts` | Resolves block models with their parents into elements and texture URLs |
| `plugins/item-pages.ts` | Makes a page per item |
| `plugins/recipes.ts` | Reads the recipes for the item pages |
| `plugins/dump-recipes.ts` | Turns the imported recipe dump into recipes for the item pages |
| `scripts/import-recipes.mjs` | Copies a recipe dump of Fab Core's `/recipedump` into `static/recipes/` (committed, the published wiki needs it) |
| `src/pages/recipes.tsx`, `src/components/RecipeViewer/`, `src/lib/recipe-viewer/` | The Recipe Viewer |
| `plugins/quests.ts`, `src/pages/quests.tsx`, `src/components/QuestBook/` | The Quest Book (`/quests`): the quest book of the modpack (Core RPG - Quests Engine, `modpack/overrides/config/corerpg_quests/book`) with chapters, dependency lines, descriptions, tasks and rewards. The development server reloads it when a file of the book changes |
| `plugins/vanilla.ts` | Extracts Minecraft's own models and textures from the client jar |
| `plugins/scenes.ts`, `plugins/remark-game-scene.ts` | Compile each `<GameScene>` of a page to `scenes/<hash>.json` and point the page to it |
| `src/lib/render3d.ts` | Renders models in the browser (three.js) as inventory icons |
| `src/components/GameScene.tsx` | Draws a compiled scene: turn, zoom, projection, layers, block names under the pointer |
| `plugins/search-index.ts` | Splits each page into one search entry per section, as plain text |
| `src/css/custom.css` | The look: dark zinc theme with Inter and JetBrains Mono, after the docs of Effect (effect.website) |
| `src/components/` | Version badges, `Item`, `VersionHistory` |
| `src/theme/` | Changes to the Docusaurus theme: icons in the sidebar, version badge under the page title, components every page can use, search |

### Adding a mod

Add an entry to `mods.config.ts`. Fab Core's guide book is the top level of the guide; the book of every other mod is one
chapter in it, at the place `chapter` gives among the `position`s of Fab Core's pages.

## Block icons

Items that are blocks with a model are shown in 3D, as in the inventory of the game: blocks with a cube model
(`minecraft:block/cube_all`, `cube`, `cube_column`, `cube_bottom_top`, `orientable`), blocks with their own elements, and
the controllers of the multiblocks (`mods/<mod>/src/main/mbd2/<name>/<name>_controller.json`). The build writes the
resolved models to `models/` and their textures to `img/textures/`; the browser renders each one once with three.js
and shows the flat texture until then. A page about a block (the first entry of `items`) shows it large next to its
title.

Minecraft's own models and textures come from the Minecraft client jar that the Gradle build of the mods downloads
(`~/.gradle/caches/neoformruntime/artifacts/minecraft_<version>_client.jar`, version from the root `gradle.properties`;
`MINECRAFT_CLIENT_JAR` sets another path). Without that jar, for example on a build server, the build downloads it from
Mojang. It extracts them once to `.generated/vanilla/`. If the download fails too, the wiki still builds, without
Minecraft's blocks.
`<Item id="minecraft:...">` in a page gets its icon from there too. Flat items (`item/generated`) stay flat.

## 3D scenes

A `<GameScene>` shows blocks in 3D, as in the GuideME books, and takes the same child tags:

```mdx
<GameScene zoom="4" interactive={true}>
  <ImportStructure src="./scenes/blast_furnace_structure.snbt" />
  <Block x="0" y="1" id="fabcrops:crop_sticks" state="crossed=true" />
  <BlockAnnotation x="0" y="1">Shown under the pointer.</BlockAnnotation>
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>
```

| Tag | Meaning |
|---|---|
| `ImportStructure` | Blocks from a GuideME structure file (SNBT), relative to the page |
| `Block` | One block. `id` with namespace, block state properties in `state` (`a=b,c=d`; in a guide page GuideME's `p:a="b"`) |
| `BlockAnnotation` | Text shown when the pointer is on the block at `x`, `y`, `z`, which gets an outline |
| `IsometricCamera` | Start view in degrees; default `yaw` 225, `pitch` 30 |

The build resolves each scene to models (block states of the mods and Minecraft) and writes it to `scenes/<hash>.json`.
Block entities are drawn as in the game where the wiki knows how: Crop Sticks with a `plant` show the crop's plant at
its `progress`, and the formed casings of Fab Core (`formed=true`, model loader `fabcore:connected_casing`) join with
their neighbours as in the game. Formed models of machines (MBD2 renderers) are not drawn: they live in the instance's
machine definitions, which the wiki does not read. The build warns about blocks without a model (for example blocks of other
mods, such as Create); they are left out.

In the browser:

- Drag turns the scene; Ctrl + wheel or the + and − buttons zoom; ⟲ resets the view.
- The Persp/Ortho button switches between perspective view (the default) and orthographic view.
- Scenes with more than one layer get a layer slider: all layers, or one layer at a time from the bottom up.
- The block under the pointer shows its name and icon (as `<Item>`), and its `BlockAnnotation` text if it has one.
  Names of Minecraft's blocks come from the language file in the client jar.

## Item pages

Every item and block of a mod (`item.<mod id>.*` and `block.<mod id>.*` in its lang file) gets a page,
`/items/<mod>/<item>`, listed under **Items** in the navbar, with its id, its tags, the pages that list it under `items`, and two lists of
recipes: **Made by** and **Used in**. `<Item>` links to these pages. The pages are made each
time the wiki starts or builds.

The recipes come from:

| Source | Recipes |
|---|---|
| `data/<namespace>/recipe/**/*.json` of the mods | Crafting (shaped, shapeless), smelting, blasting, smoking, campfire |
| `data/<namespace>/fabcrops/crop/*.json` | Harvest of a crop: seed → harvest items |
| `data/<namespace>/fabcrops/crossbreeding/*.json` | Crossbreeding: parent seeds → new seed |
| The `## Recipes` section of a page with `items` | Machine recipes, one per table row; the machine is the first entry of `items` |
| The imported recipe dump, if there is one | Every other recipe JEI or EMI knows that makes or uses an item of the mods, also of other mods. Data pack recipes it has replace the wiki's own copy; its categories of the mods themselves and of Multiblocked2 are left out, since the rows above say more |

With a dump, an item that a recipe makes also gets a link to its plan in the Recipe Viewer, and items of other mods get
their names and icons from it.

Machine recipes come from the pages because the Multiblocked2 recipe types are not yet in the repository. A recipe table
needs an `Output` column; `Time`, `Duration`, `Power`, `Energy` and `Fuel` columns are shown as facts, every other
column as inputs. In a cell, `+` and `,` separate the stacks; a stack is `<Item id="..." />` with an optional count
(`2 <Item .../>`) or chance (`25 % <Item .../>`), or a fluid as text (`100 mB Water`).

## Recipe Viewer

`/recipes` shows every imported recipe as a plan: pick an item on the left, and the graph shows its ingredients down to
raw materials, with amounts, machines and excess. Click a node to choose another recipe or another item of a group, to
mark an item as input, or to set the amount. When the wiki has a page about the item (or, for a recipe, about its machine), **Show in Guide** opens it. **Calculation** lists machines, tools and raw materials. **Defaults** keeps
preferred recipes, group items and inputs for all plans in the browser (localStorage).

The recipes come from Fab Core's client command `/recipedump` (needs JEI or EMI):

1. In the playground instance, join a world, wait until the recipe viewer has loaded, and run `/recipedump static` (or `animated` for
   moving icons, which takes longer). It writes `<instance>/recipe-dumps/latest.json` and `icons/`.
2. Run `npm run import-recipes`. It finds the instance through `playground_mods_dir` in the repository's
   `local.properties`; `-- --dump <file>` takes another dump. It keeps the recipes that make or use an item of the mods,
   and the recipes of their ingredients down to raw materials (`-- --all` keeps all; loot, uncrafting and the like do not count as making an
   ingredient, and a slot keeps 24 of its alternatives), and only the icons they show. Items of the quest book keep their name and icon even when no kept recipe has
   them, so import again after adding quests for other mods.
3. Restart `npm start`, so that the item pages read the new dump.

Commit `static/recipes/` after each import: the published wiki is built from the repository. Without it the Recipe Viewer says that there is no dump, and the item pages
use only the sources above. The Babel setup of Docusaurus compiles spread syntax loosely: write `Array.from(set)`, not
`[...set]`, for a Set, Map or other iterator in browser code.

## Search

The search button in the navbar, `Ctrl K` (`⌘ K`) or `/` opens a search over the guide and the item pages.
It runs in the browser with [MiniSearch](https://github.com/lucaong/minisearch): the build writes `search-index.json`
with one entry per page intro and per `##`/`###` section, and the dialog loads it when it opens for the first time. New
pages are found without any further step.

## Writing pages

Write pages in the guide books, `mods/<mod>/src/main/resources/assets/<mod id>/guides/<mod id>/guide/`; what only the
modpack has goes into the same path below `modpack/overrides/kubejs/assets/`. The wiki makes its pages from them, and the
development server follows changes. Text must fit both, so no "this book" or "this wiki".

| In the guide page | In the wiki |
|---|---|
| `navigation`: `title`, `position`, `icon` | Title, place and icon in the sidebar |
| `navigation`: `parent` | Folder, and with it the URL: a page with pages below it is the folder's overview. Changing a parent changes the URL |
| `item_ids` | `items`: `<Item>` links to this page |
| `since`, `since_sections` | Version badges, see below. The game ignores them |
| `# Heading` | Left out, the wiki shows the title |
| `<ItemLink>`, `<ItemImage>` | `<Item>`, `<Item iconOnly>` |
| `<RecipeFor>`, `<GameScene>`, `<Block>` | The wiki's component of the same name |
| `<SubPages />` | A list of links |
| Links, images, structure files | Point to the wiki page, or are copied next to it |

A link, parent, image or structure file that does not exist fails the build. Another GuideME tag needs a conversion in
`plugins/guide-pages.ts` or a component in `src/theme/MDXComponents.tsx`.

### Versions

- A new page about a new feature gets `since` with the version that will release it. It shows "Added in version 1.1.0"
  under the title, or "Coming in version 1.1.0" while the mod's `mod_version` is older. Always in quotes.
- A section added to an existing page gets a line under `since_sections`, with its heading as in the page:

  ```yaml
  since: "1.0.0"
  since_sections:
    Vacuum mode: "1.1.0"
  ```

- Both appear in the version history automatically.

### Components

These work in every generated page without an import:

| Component | Shows |
|---|---|
| `<Item id="fabcore:pig_iron" />` | Icon and name of an item, as a link to its page |
| `<Item id="fabcore:pig_iron" iconOnly />` | Only the icon, for tables |
| `<RecipeFor id="fabcore:clay_kiln" />` | The crafting recipes of an item, like GuideME's `<RecipeFor>` |
| `<Since version="1.1.0" />` | Version badge for a section |
| `<DocCardList />` | Cards of the pages in a category, in its `index.md` |
| `<GameScene>` | 3D scene of blocks, see [3D scenes](#3d-scenes) |

