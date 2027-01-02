# Fab Core

Library mod for the other mods in this repository: items, blocks and systems that more than one mod could use, for example shared crafting items or a multiblock system. Minecraft 1.21.1, NeoForge 21.1 and Java 21. The build is shared; see [the root CLAUDE.md](../../CLAUDE.md).

## Design decisions

[docs/DESIGN.md](docs/DESIGN.md) is the index; the decisions are in one file per topic in [docs/decisions](docs/decisions). Read the index and then only the file of your topic.

- Read the topic you work on before you discuss, change or add something.
- When the user makes or changes a decision, write it down in the same turn, even if no code changes yet. Replace the old statement; do not add a second version next to it.
- Record only what the user agreed to. Mark your own assumptions and unanswered questions as **Open**, and what is agreed but not built as **Planned**.
- Write down only what cannot be looked up: decisions with their reason, plans, open questions. No recipes, sizes, numbers, class descriptions, test names, versions or build reports; they are in the code, the data files, the wiki and git.
- When you build something, delete its plan and keep only the decisions that are still needed to understand it.
- If the code and a decision disagree, tell the user and ask which one is right.

## Rules

- Fab Core depends on no other mod of this repository. The other mods depend on it.
- Classes other mods use are an API: keep them stable, and when you change one, build and test every mod that uses it.
- Move something into Fab Core only when the user agrees that it is shared.
- When you build or change a machine, material or block, update the guide book pages in `assets/fabcore/guides/fabcore/guide` in the same change. The wiki makes its pages from them (see the root `CLAUDE.md`).

## Commands

| Command | Purpose |
|---|---|
| `./gradlew :fab-core:runGameTestServer` | Run the game tests without a window, with the machine definitions of `modpack/overrides/ldlib2` (game folder: `build/gametest`, not `run/`) |
| `./gradlew :fab-core:runClient` | Start a development client with Fab Core alone |
| `./gradlew :fab-core:deploy` | Build the mod and replace the old version in the playground instance |
| `./gradlew :fab-core:test` | Run the unit tests (the recipe dump's writer); `build` runs them too |
| `/recipedump static` (in game, with JEI or EMI) | Export every recipe the viewer knows to `<game dir>/recipe-dumps/` for the wiki's Recipe Viewer; see the wiki README |
| `/fabcore machines <stage>` (in game, operators) | Build all machines of a stage side by side in front of you; a new machine goes into its block tag `fabcore:machines/stage_<n>` |
| `./gradlew :fab-core:importMultiblocks` | Copy the finished `fabcore:` recipe types and machines of Multiblocked2 from the playground instance into Fab Core |

## Code

All code is in `src/main/java/dev/fabmods/core`; the Javadoc of each class says what it does and why. `ModContent` has all registrations.

| Package | Content |
|---|---|
| `multiblock` | everything around MBD2 machines: definitions, machine screens and their tabs, hatches, exhaust, casings, repeated columns |
| `ae2` | the MBD2 traits of the ME Output and ME Stocking Input Hatch |
| `component` | the wafers of the chip production and their ingredient `fabcore:wafer` |
| `metalworking` | the Metalworking Bench and its recipe type |
| `gui` | the look of the machine screens for screens without LDLib2: frame, slots, buttons, tabs; Fab Crops uses it too |
| `projector` | the Machine Projector and its hologram, building whole machines |
| `command` | the command `/fabcore` |
| `worldinfo` | the world info overlay: its rows (`InfoRow`), what the server tells it, and the drawing and client settings (`client`) |
| `sound` | sound events, machine sounds, ear protection |
| `compat/<mod>` | classes of optional mods are used only here. MDG is not in the development runs (it needs Create, Create Deco and Copycats+) |
| `compat/cirrus` | the machines and the Metalworking Bench as recipe systems of the planner Calculator Cirrus (compiled against, not in the development runs); `mixin/cirrus` keeps it from taking machine steps for recycling; the item tag `fabcore:cirrus/not_made_with/<mod id>` keeps it from making items with the recipes of that mod |
| `compat/RecipeViewers`, `compat/emi`, `compat/jei` | the recipe pages and clicks in EMI and JEI. With both, only the code for EMI runs, because EMI shows the pages of JEI too |
| `compat/recipedump` | `/recipedump`, from EMI or JEI (`RecipeSource`); its format is also in `apps/wiki/src/lib/recipe-viewer/dump.ts`, change both together |
| `gametest` | game tests, left out of the released jar |

## Multiblocks

Multiblocked2 (MBD2) is a required dependency. Its recipe types (`.rt`), multiblocks (`.mb`) and single machines (`.sm`) are built in its in-game editor in the playground instance and then shipped in Fab Core.

Everything that belongs to one machine or recipe type is in one folder, `src/main/mbd2/<name>/`: Blockbench file, exported model (`.json`), textures (`.png`, `.png.mcmeta`), definition (`.rt`, `.mb`, `.sm`) and predicates (`*.predicate.nbt`). The build puts each file where Minecraft and MBD2 expect it; the table is in the skill `new-multiblock` (`references/mbd2-internals.md`).

1. Build or change it in the playground instance. Its ID (for a recipe type the registry name) must be `fabcore:<name>`. A copy in the instance wins over the one in Fab Core.
2. Export the Blockbench model and textures into its folder. Textures are referred to as `fabcore:block/multiblock/<folder>/<texture>` (Blockbench: namespace `fabcore`, folder `block/multiblock/<folder>`); the model location in MBD2 is `fabcore:block/multiblock/<model name>`.
3. When it is finished, run `./gradlew :fab-core:importMultiblocks` (Minecraft may stay open). It copies every `fabcore:` definition and the resources it refers to into its folder and changes the references.
4. Run `./gradlew :fab-core:runGameTestServer`, then commit.

- `MultiblockGameTests` checks that each machine is registered and that its shape loads.
