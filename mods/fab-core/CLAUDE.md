# Fab Core

Library mod for the other mods in this repository: items, blocks and systems that more than one mod could use, for example shared crafting items or a multiblock system. Minecraft 1.21.1, NeoForge 21.1 and Java 21. The build is shared; see [../CLAUDE.md](../CLAUDE.md).

## Design document

[docs/DESIGN.md](docs/DESIGN.md) holds the decisions about what Fab Core provides and marks what is built, planned and open. The rules for it are the same as for the design document of Fab Crops:

- Read it before you discuss, change or add something.
- When the user makes or changes a decision, update it in the same turn, even if no code changes yet.
- When you build something, update its state (**Built**, **Planned**, **Open**) in the same change.
- Record only what the user agreed to. Mark your own assumptions and unanswered questions as **Open**.

## Rules

- Fab Core depends on no other mod of this repository. The other mods depend on it.
- Classes other mods use are an API: keep them stable, and when you change one, build and test every mod that uses it.
- Move something into Fab Core only when the user agrees that it is shared.
- When you build or change a machine, material or block, update the guide book pages in `assets/fabcore/guides/fabcore/guide` and the wiki pages in `apps/wiki/docs/fab-core` in the same change. Both must always say the same (see the root `CLAUDE.md`).

## Commands

| Command | Purpose |
|---|---|
| `./gradlew :fab-core:runGameTestServer` | Run the game tests without a window |
| `./gradlew :fab-core:runClient` | Start a development client with Fab Core alone |
| `./gradlew :fab-core:deploy` | Build the mod and replace the old version in the playground instance |
| `./gradlew :fab-core:test` | Run the unit tests (the recipe dump's writer); `build` runs them too |
| `/recipedump static` (in game, with EMI) | Export every recipe EMI knows to `<game dir>/recipe-dumps/` for the wiki's Recipe Viewer; see the wiki README |
| `./gradlew :fab-core:importMultiblocks` | Copy the finished `fabcore:` recipe types and machines of Multiblocked2 from the playground instance into Fab Core |

## Code

All code is in `src/main/java/dev/fabmods/core`:

- `FabCore`: the mod class
- `ModContent`: all registrations (blocks, items, creative tabs)
- `sound`: `ModSounds` registers a sound event for every entry of `assets/fabcore/sounds.json`; `client/MachineSounds` plays the sound of the state an MBD2 machine is in (MBD2 itself starts the sound of the state it has just left) and makes it quieter for ear protection; `EarProtection` is the item data map `fabcore:ear_protection` for that
- `multiblock`: `Mbd2Definitions` registers the Multiblocked2 recipe types and machines of `assets/fabcore/mbd2` with MBD2; `RepeatedColumns` counts the repeated columns of a formed multiblock (settings in `data/<namespace>/repeated_columns`); `client/RepeatingGeckolibRenderer` is the MBD2 renderer that draws a repeated bone once per column; `ConnectedCasingBlock`, `FormedCasings` and `client/ConnectedCasingModel` join the textures of formed casings; `HandWorked` lets machines run only while a player holds right-click on them (`data/<namespace>/hand_worked`); `Exhaust` and `ExhaustPortBlock`: the fumes of burning machines leave through Exhaust Ports in their structure and give status effects unless an exhaust system leads them away (`data/<namespace>/exhaust`); `Hatches` knows the hatch blocks (`data/<namespace>/hatches`), turns a hatch into the other direction's block with its screen's buttons or a wrench, and sends outputs to the hatches first; `HatchAutoIO` is the hatches' own auto IO (sides on or off, locked towards the machine) and their IO tab; `MachineScreens` builds every machine screen in one layout from the machine's traits, styled by `assets/fabcore/lss/machine.lss`; `MachineTabs` adds its side tabs (Hatches); `MachineEnergy` measures the FE use of machines and adds the energy tab with its graph; `TraitUIs` adds the UI of traits without an element to hatch screens and to machines that keep their own UI
- `compat/create`: `KineticColumns` sets the torque of an MBD2 Create kinetic part from the number of columns, and passes its speed to the renderer; `ShaftInputs` swaps a plain Create shaft for a machine's rotation input when the machine forms (`data/<namespace>/shaft_inputs`). Create is optional; its classes are used only here
- `compat/mdg`: `MdgExhaust` follows the exhaust pipes and stacks of Mekanism Diesel Generators from an Exhaust Port, `MdgExhaustPortBlock` is the port they join. MDG is optional and not in the development runs (it needs Create, Create Deco and Copycats+)
- `compat/mekanism`: `ModChemicals` (Fab Core's chemicals) and `ChemicalContents` (lets `Hatches` see chemicals)
- `compat/emi`: `RecipeLookup` shows a machine's recipes in EMI (click on the progress arrow); `MetalworkingEmi` is the Metalworking Bench's category; `FtbLibraryEmi` opens EMI when its recipe or use key is pressed over a task or reward in the FTB Quests book (a screen of FTB Library)
- `compat/ftblibrary`: `IngredientUnderMouse` reads what the task or reward button of FTB Quests under the mouse shows (FTB Quests' classes by name). FTB Library is optional (`compileOnly`; in the development runs only as FTB Materials' library); its classes are used only here
- `compat/emi/recipedump`: the client commands `/recipedump animated|static|noicons|stats|clear [old]`, which export every recipe EMI knows, with rendered icons, as JSON (format version 3) to `<game dir>/recipe-dumps/` (`latest.json`, `recipes-<time>.json`, `icons/`). `RecipeDump` registers them, only on the client and only with EMI. The wiki imports the dump for its Recipe Viewer and item pages (`apps/wiki/src/lib/recipe-viewer/dump.ts` is the format; change both together). Moved here from the separate RecipeDump mod; unit tests in `src/test`
- `ae2`: the MBD2 traits Fab Core adds for AE2 (a required dependency): `MeOutputTraitDefinition`/`MeOutputTrait` (`fabcore_me_output`, the ME Output Hatch: a storage cell slot that takes the products and moves them into the network) and its screen part `MeOutputScreen`; `MeStockingTraitDefinition`/`MeStockingTrait` (`fabcore_me_stocking`, the ME Stocking Input Hatch: config slots kept in stock from the network) and `MeStockingScreen`; `MeHatchTrait` (the grid node both share); `MeHatches` (their text in the Hatches tab)
- `metalworking`: the Metalworking Bench, which makes metal parts by hand (no block entity, so it cannot be automated): `MetalworkingRecipe` (recipe type `fabcore:metalworking`, JSON in `data/fabcore/recipe/metalworking`), `MetalworkingMenu` and `client/MetalworkingScreen`; its EMI category is `compat/emi/MetalworkingEmi`
- `component`: `WaferItem`, the wafers of the chip production, whose type is the data component `fabcore:wafer_type` (registered in `ModContent`); `WaferIngredient`, the ingredient `fabcore:wafer` (an item with one wafer type) for MBD2 recipes, which MBD2 can decode without registry access (unlike `neoforge:components`). The other technical components are plain items in `ModContent`; their resources and hand recipes (`data/fabcore/recipe/component`) come from `.claude/skills/new-multiblock/scripts/examples/components.py` (the shaded icons are drawn by `component_icons.py` next to it)
- `projector`: the Machine Projector item; `ProjectorShape` reads the blocks of a multiblock from its MBD2 definition. `projector/client`: its screen (`ProjectorScreen`, look in `assets/fabcore/lss/projector.lss`), the placed `Hologram` and `ProjectorClient` (events, drawing the ghosts)
- `gametest`: game tests, left out of the released jar

## Multiblocks

Multiblocked2 (MBD2) is a required dependency. Its recipe types (`.rt`), multiblocks (`.mb`) and single machines (`.sm`) are built in its in-game editor in the playground instance and then shipped in Fab Core; the design document says how.

Everything that belongs to one machine or recipe type is in one folder, `src/main/mbd2/<name>/`: Blockbench file, exported model (`.json`), textures (`.png`, `.png.mcmeta`), definition (`.rt`, `.mb`, `.sm`) and predicates (`*.predicate.nbt`). The build puts each file where Minecraft and MBD2 expect it; the table is in the design document.

1. Build or change it in the playground instance. Its ID (for a recipe type the registry name) must be `fabcore:<name>`. A copy in the instance wins over the one in Fab Core.
2. Export the Blockbench model and textures into its folder. Textures are referred to as `fabcore:block/multiblock/<folder>/<texture>` (Blockbench: namespace `fabcore`, folder `block/multiblock/<folder>`); the model location in MBD2 is `fabcore:block/multiblock/<model name>`.
3. When it is finished, run `./gradlew :fab-core:importMultiblocks` (Minecraft may stay open). It copies every `fabcore:` definition and the resources it refers to into its folder and changes the references.
4. Run `./gradlew :fab-core:runGameTestServer`, then commit.

- `MultiblockGameTests` checks that each machine is registered and that its shape loads.
