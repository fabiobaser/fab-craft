---
name: new-multiblock
description: Design and build a new Fab Core multiblock with Multiblocked2 (MBD2) and a custom Blockbench model (static or animated with GeckoLib), in the style of Mekanism Diesel Generators and complementary to it. Use this skill whenever the user wants a new multiblock, machine, generator, plant, furnace, tower or other formed structure, wants to model or animate one in Blockbench (or have you generate the .bbmodel), export it, get it into the game, set it up in the MBD2 editor, test it in the playground instance, or move a finished one from the instance into fab-core — even if they only say "neue Maschine", "Multiblock" or name a machine idea.
---

# New multiblock

Fab Core multiblocks sit next to **Mekanism Diesel Generators** (MDG, mod id `mekanismdieselgenerators`) in the same modpack. They should look as if they came from the same mod set, and fill gaps in its production chains instead of repeating its machines.

Before you start, read:

- `mods/fab-core/docs/decisions/multiblocks.md` and `stages.md` next to it: what the user decided about multiblocks and their stages (`mods/fab-core/docs/DESIGN.md` is the index of all topics). If this skill and a decision disagree, the decision wins, and tell the user.
- [references/style.md](references/style.md): the visual style (palette, port colours, texel density, model rules).

Read when needed:

- [references/mbd2-internals.md](references/mbd2-internals.md): how MBD2 loads and stores content, where the build puts files, parts, recipes, Create rotation and AE2 traits. Read it before you decompile MBD2.
- [references/geckolib.md](references/geckolib.md): everything about animated (GeckoLib) multiblocks: mods, the Blockbench plugin and its format ID, coordinates, bones and animations, file places, MBD2 setup.
- [references/generating-models.md](references/generating-models.md): generating a `.bbmodel` with [scripts/bbmodel.py](scripts/bbmodel.py), previewing a model in the browser pane with [scripts/preview/index.html](scripts/preview/index.html), and looking at other mods' assets.

The vending machine (`mods/fab-core/src/main/mbd2/vending_machine/`) is the worked example of a finished multiblock.

The user works in two phases: first the multiblock is made complete in the **playground instance**, and only later copied into **fab-core**. Do not touch fab-core in phase 1 unless the user asks.

Paths:

- Instance: the parent folder of `playground_mods_dir` in `local.properties` (called `<instance>` below)
- Repository: the folder that contains this `.claude` folder

## Step 1: Concept

Agree on the machine with the user before anything is modelled. Settle:

1. **Role.** What it takes in and gives out, and how that connects to MDG and Mekanism. Good fits make what MDG machines consume (fuels, feedstocks, coolant, lubricating oil, methane), or use what they give off (hot water, exhaust, steam, electricity). MDG already has a lot (generators, a full refinery, offshore drilling, steam, gas and hydrogen plants, cooling towers), so check what it has before proposing:
   ```bash
   unzip -l "<instance>/mods/"mekanismdieselgenerators-*.jar | grep -o 'textures/block/[a-z0-9_]*/' | sort -u
   ```
   One folder per machine or part. If an idea already exists there, say so and suggest how ours differs or what it could feed.
2. **Size.** Width × height × depth in blocks, front facing north. Keep in mind the model size limit in [references/style.md](references/style.md#model-size): larger than 3 × 3 × 3 around the controller needs a split model.
3. **Controller and ports.** Which block is the controller, and where the ports are (energy, fluid, gas, item, hot/cold water). Ports belong where pipes can reach them: on the sides or the back, low down.
4. **Mechanics** worth configuring through JSON (rates, buffer sizes, recipes): every mechanic must be configurable, see the repository `CLAUDE.md`.

Record what the user agreed in the topic file in `mods/fab-core/docs/decisions/` (usually `stages.md`): the machine as **Planned**, open points as **Open**. Do this in the same turn as the decision.

## Step 2: Model in Blockbench

Usually the user models and you help with structure, sizes, texture layout and checking the export. If they ask you to make the Blockbench file, generate it and look at it in the preview first ([references/generating-models.md](references/generating-models.md)). Settings:

- Format: **Java Block/Item** for a static model (LDLib2 loads it through the normal Minecraft model loader), or **GeckoLib Animated Model** (`geckolib_model`, model type *Block*) for an animated one; see [references/geckolib.md](references/geckolib.md). A GeckoLib model has no size limit.
- Ask about the look if the machine is not an industrial one: the first machines (Crude Blast Furnace) are primitive stone on purpose.
- Texture namespace `fabcore`, folder `block/multiblock/<name>`, so textures are referred to as `fabcore:block/multiblock/<name>/<texture>`.
- Front of the machine facing north (−z). The origin is the controller block: 0…16 in the Java block format, −8…8 (x, z) and 0…16 (y) in the centred GeckoLib grid.
- One texture atlas per machine plus small extra textures for animated parts (a screen, a fan), see the style guide.
- Keep the `.bbmodel` next to the export; it goes into the repository later.

After the export, check the JSON yourself: all texture references use the `fabcore:block/multiblock/<name>/` path, element names are meaningful, and for a Java block model no coordinate lies outside −16…32.

## Step 3: Put it into the instance

Models and textures must be real resources; MBD2 does not find them in `<instance>/ldlib2/assets/mbd2/`. In the instance they go into the KubeJS assets, which KubeJS loads like a resource pack:

| File | Place |
|---|---|
| `<name>.json` (model) | `<instance>/kubejs/assets/fabcore/models/block/multiblock/<name>.json` |
| `*.png`, `*.png.mcmeta` | `<instance>/kubejs/assets/fabcore/textures/block/multiblock/<name>/` |
| `<name>.geo.json` (GeckoLib) | `<instance>/kubejs/assets/fabcore/geo/<name>.geo.json` |
| `<name>.animation.json` (GeckoLib) | `<instance>/kubejs/assets/fabcore/animations/<name>.animation.json` |
| `<name>_<effect>.fx` (Photon effect) | `<instance>/kubejs/assets/fabcore/fx/<name>_<effect>.fx` |
| translations | `<instance>/kubejs/assets/fabcore/lang/en_us.json` |

Names shown in Jade, tooltips and EMI come from translation keys: the machine block and its item use `block.fabcore.<name>`. Minecraft merges the language files of all packs, so the instance file only adds keys. When a raw key shows up somewhere else (recipe type, trait), add exactly that key. They move into Fab Core's `lang/en_us.json` in step 6.

Create the folders and copy the files there when the user exports (or tell the user to export straight into them). Changes show after **F3+T** in game, no rebuild. If the model shows as the missing-model cube, check the log (`<instance>/logs/latest.log`) for the model location first.

## Step 4: Set it up in the MBD2 editor

This happens in game, by the user. Remind them of:

- ID `fabcore:<name>`, so block, item, translations and recipes belong to Fab Core.
- Formed model `fabcore:block/multiblock/<name>`, or for GeckoLib the GeckoLib renderer with model `fabcore:geo/<name>.geo.json`, animation `fabcore:animations/<name>.animation.json` and texture `fabcore:textures/block/multiblock/<name>/<name>.png`, and the animation per machine state.
- **Where files go.** Definitions (`.mb`, `.sm`, `.rt`) must stay where the editor saves them, `<instance>/ldlib2/assets/mbd2/<kind>/`: MBD2 reads no other folder. Give each one a `fabcore:` ID (or the ID namespace of the mod it belongs to, such as `fabcrops:` for the Managed Greenhouse); `:<mod>:importMultiblocks` takes only the mod's own namespace and leaves test definitions alone. A machine of another mod also needs its namespace in `data/<namespace>/fabcore/machine_namespaces.json` to get Fab Core's machine screen and hatches, and `Mbd2Definitions.register(bus, container, <mod class>)` in its constructor.
- **Resources** (renderers, predicates, ...) are saved as `<instance>/ldlib2/assets/fabcore/mbd2/<kind>/<name>.<kind>.nbt`, named after the machine, e.g. `fabcore/mbd2/renderer/wooden_sluice.renderer.nbt`. That is the place they get in the Fab Core jar, so the reference in the definition stays the same after the import. The import needs the `.<kind>.nbt` ending and skips files without it. Do not save them in the editor's `ldlib2/resources/global` folder (only in this instance, names like `new_res_2`) or next to the definitions. To move one later, change every reference in the definitions too, with Minecraft closed (the editor would save its own copy over the change).
- Recipe types (`.rt`) are separate files; a machine that processes something needs one.
- A GeckoLib machine needs GeckoLib in the instance first, and its structure blocks must be hidden while formed (proxy blocks with an empty renderer), see [references/geckolib.md](references/geckolib.md#setting-it-up-in-mbd2).

The definitions land in `<instance>/ldlib2/assets/mbd2/<kind>/`, their resources in `<instance>/ldlib2/assets/fabcore/mbd2/<kind>/` (see above). To change them without the editor (Minecraft closed, or the editor saves over it), use [scripts/nbtio.py](scripts/nbtio.py): it loads and saves the uncompressed NBT byte for byte and keeps tag types; copy a finished machine's parts (traits, UI, recipe logic) from its `.mb` as a template. Read them with `python -I scripts/nbtdump.py <file> [max list items]` (prints NBT as a tree; the `.mb` is long because of the UI, so filter or search the output).

To make many machines without the editor, [scripts/mbd2gen.py](scripts/mbd2gen.py) generates `.mb`, `.rt`, fuel `.rt`, `.cm` (Create input), predicates and GeckoLib renderer from a short spec (pattern layers, key, traits, recipes) with copies of finished machines in `scripts/templates/` as the base. [scripts/examples/stage2_3_machines.py](scripts/examples/stage2_3_machines.py) is the worked example (ten machines, models and exports included); [scripts/examples/stage4_7_machines.py](scripts/examples/stage4_7_machines.py) adds FE storage (`('energy', fe_per_tick)` in recipes), Mekanism chemical tanks (`('chemical', id, amount)`), a `box` (rendering box in blocks from the controller's corner; LDLib2 stores an AABB as `{min:[d,d,d], max:[d,d,d]}`) and `sound` (`'wood'`/`'metal'` block sounds), and derives the ports from the recipes. An item ingredient may be a tag, `('item', '#c:dusts/sulfur', 1)` (NeoForge's flat sized ingredient; not yet seen in game). [scripts/examples/rubber_models.py](scripts/examples/rubber_models.py) and the rubber entries of both machine scripts are the rubber chain (DESIGN.md: Rubber). The shapes of machines that are not plain boxes are in [scripts/examples/machine_shapes.py](scripts/examples/machine_shapes.py), in the block palette of `decisions/multiblocks.md`; run alone it puts a shape into an existing `.mb` and changes nothing else in it. The output is unchecked in game until the user forms each machine once. Every machine also gets its own controller model (`scripts/examples/controller_models.py`, Java block model written by `scripts/javaexport.py`; `mbd2gen.set_controller_model` points the root state at it) and its name as UI title (`set_ui_title`); `scripts/examples/patch_controllers.py` sets both in existing `.mb` files without regenerating them. A new machine also needs a guide book page (`mods/fab-core/src/main/resources/assets/fabcore/guides/fabcore/guide/machines/<name>.md`, with the lines `<!-- structure scene -->` and `<!-- formed scene -->`) and its scenes from `scripts/examples/guide_scenes.py` (add it to `MACHINES` in `patch_controllers.py`), and an advancement: `mods/fab-core/src/main/resources/data/fabcore/advancement/machine/<name>.json` (copy a neighbour; the parent is the machine before it) with its description in `en_us.json`. Its quest gets the advancement as a second task beside the controller. The game test `everyMachineHasAnAdvancement` fails without it.

Settings that are easy to get wrong in the editor:

- **Item slot traits:** every trait has a `recipeHandlerIO`. Input slots need `IN`, output slots `OUT`. An output slot left on `IN` (the default) means the recipe finds no place for its output and never starts, without any message. `capabilityIO` (which sides pipes may use) and `guiIO` are separate settings. A fluid input needs `guiIO` `BOTH`: with `OUT` the tank in the screen refuses a full bucket (the Wooden Sluice had this).
- **Recipe type:** `recipeLogicSettings.recipeType` must be the `.rt`'s registry name (`fabcore:<name>`); recipes made in the recipe type editor are stored in the `.rt` as `builtinRecipes`.
- **Fuel:** fuel recipes are the recipes of a **separate recipe type**. Make a second recipe type (e.g. `fabcore:<name>_fuel`) whose recipes have the fuel as item input, no output, and the burn time in ticks as duration (vanilla coal: 1600). In the machine's recipe type, enable *Fuel Recipe Config* (`fuelRecipeConfig`, off by default) and add the fuel type under *Fuel Recipe Types* (`fuelRecipeTypes`, a list of recipe type IDs). There is no fuel recipe tab in MBD2 21.1.1.a, although its language file has a "Fuel Recipes" key. The machine then burns one fuel at a time and only works while something burns (*Insufficient Fuel* otherwise). Give the fuel its own item trait (`IN`/`IN`, filtered to the fuel) instead of sharing a one-slot input with the ore. The machine UI has a *Fuel Bar* element. (Read from the MBD2 classes; not yet tested in game.)
- **New recipe types need a game restart.** MBD2 registers recipe types at start-up; saving a machine reloads it (chat: `<id> reloaded!`), but a recipe type created while the game runs is not registered until the next start. Recipes of an existing type may still need `/reload`.
- **Catalyst** (`multiblockSettings.catalyst`): if enabled, the structure only forms when the player right-clicks it with the catalyst item (`CONSUME_ITEM` uses it up). Without it, it forms on its own. Mention it when "nothing happens" after building. **Bug in MBD2 21.1.1.a: the catalyst's *item amount* is never saved with `CONSUME_ITEM`** (`ToggleCatalyst.skipIntFieldPersisted` skips `consumeItemAmount` exactly when the type is `CONSUME_ITEM`), so after a reload it is 0 and nothing is used up, whatever the editor shows. The user does not want workaround scripts for this; just tell them. Check newer MBD2 versions for a fix. Also, **in creative mode the catalyst is not used up** (MBD2 checks `isCreative`); test consumption in survival. The player's game mode is `playerGameType` in `<instance>/saves/<world>/playerdata/*.dat` (0 survival, 1 creative), readable with `scripts/nbtdump.py`.
- **Shape** (per machine state, `shape.aabbs` in block units, front north): MBD2 turns it with the facing and caches the turned shapes for east, south and west, but takes north fresh from the definition. After changing a shape while the game runs, the other three facings keep the old shape until a restart (seen with the Wooden Sluice). A shape that reaches into a neighbouring cell is drawn as the outline, but clicks there mostly miss: Minecraft only tests a block's shape when the ray passes through the block's own cell. So a single machine can only be used (right-click, pipes, auto IO) through its own block.
- **Auto IO** of an item slot (`autoIO`, sides `IN`): every `interval` ticks the slot pulls from the inventories touching the machine's block on those sides (`IN`) or pushes into them (`OUT`). The machine's *Auto IO panel* can override it per machine at run time (`RuntimeAutoIO`, saved with the block entity).
- **Blueprints in a multiblock:** In MBD2 21.1.1.a the multiblock editor's resource panel has *Predicates* instead of *Blueprints* (`MultiblockMachineProject.createResources` leaves the blueprint resource out), so blueprints cannot be made or edited there. Built-in ones (`built-in(mbd2:auto_io_panel)`, ...) are referenced by name and work anyway. Make an own blueprint in a single machine project, save it as `fabcore/mbd2/blueprint/<name>.bp.nbt` and refer to it from the `.mb`.
- **Particles (smoke, sparks): Machine FX with Photon.** Each machine state has a list of Machine FX (`MachineFXConfig`, editor toggle per state): `name`, `fxLocation` (a Photon effect, `<namespace>:<path>` = resource `assets/<namespace>/fx/<path>.fx`; the editor searches all loaded effects), `offset` (blocks, from the centre of the controller block, in the north-facing frame: +y up, +z towards the back), `rotation`, `scale`, `delay` (ticks), `followFacing` (default on: offset and rotation turn with the machine), `forcedDeath`, `replaceExisting`, `maxDistance` (default 64). The client compares the synced state every tick (`MBDMachine.syncStateFX`), so unlike machine sounds the swapped update listener does not affect it (read in the code, not yet seen in game). Needs Photon in the instance (2.2.13 there); the effect is made in Photon's in-game editor. Photon 2.2.13 no longer embeds textures in an `.fx` (it warns and asks for a re-export as `.fxpack`). The Photon editor saves its project as `<instance>/ldlib2/assets/<name>.fxproj`; the game needs the export: *File > Export FX (Definition Only)* into `kubejs/assets/fabcore/fx/<name>.fx`. The export dialog starts in `<instance>/ldlib2/assets/photon/fx/` (namespace `photon`); move or copy the file to the KubeJS folder, so the effect is `fabcore:<name>`. That is enough as long as the effect uses only textures that are resources already (vanilla or the mod's); its own textures would need *Export to FXPack* (the game loads `.fxpack` files only from `<game dir>/photon/fxpacks/`). Keep the `.fxproj` like the `.bbmodel` (where it and the `.fx` go in Fab Core is not settled yet; `Mbd2Layout` does not know either file). Fading out (alpha) is set in *Color over Lifetime* with the type *Gradient*: click the colour bar to open the gradient editor; the thin row above the bar holds the alpha keys, the row below the colour keys. Double-click a row to add a key, drag it to move, right-click to remove it; a selected alpha key shows an alpha slider in the colour picker below (read in `GradientColorSelector`, not yet tried).
- **Machine sounds** (`machineSound` per state) **do not work on the client** with MBD2 21.1.1.a and 21.1.3 and LDLib2 2.2.51 and 2.2.52: `MBDMachine.updateState(newState, oldState)` is the `@UpdateListener` of `machineState`, but LDLib2 calls listeners as `(oldValue, newValue)` after setting the field. So the client starts the sound of the state it just left, whose predicate (`machineState` equals that state) is already false, and the sound stops on the next tick: the subtitle shows, you hear at most a blip. The sound itself must also be a registered sound event (`BuiltInRegistries.SOUND_EVENT`), else it is silent; Fab Core registers every entry of its `sounds.json`. Fab Core works around it since 0.19.3 (`sound/client/MachineSounds`: on every `MachineClientTickEvent` it starts the current state's sound if none plays for it), so machine sounds set in the editor now play.
- **Pattern:** `placeholders.pattern` is a flat list indexed `x * 9 + y * 3 + z` for 3 × 3 × 3 (z = 0 is the front; inferred from where the Crude Blast Furnace's controller and hollow centre are, not checked in the code); the controller holder has `isController: 1`. `built-in:any` allows any block including air (useful for the hollow inside).
- **Recipes at once:** a machine that makes bulk materials runs up to 8 (decisions/stages.md). Add `data/fabcore/repeated_columns/<name>.json` with `"axis":"none","parallel_per_column":8`, and `"fuel_per_recipe":true` if it burns fuel. Input tanks must hold 8 recipes; `traits_for` in `stage4_7_machines.py` sees to it.
- **Repeated aisles:** an MBD2 pattern can repeat an aisle (a slice of the structure) between a minimum and a maximum number of times. In the `.mb` these are `layer_axis` (X, Y or Z, default Y: which axis the aisles follow) and `aisle_repetitions` (a flat int array, min and max per aisle); the editor's pattern view has a repetition row per aisle. MBD2 does not store how often an aisle matched; measure it from `MultiblockState.getCache()`. **MBD2 21.1.3 bug:** the structure check runs on a snapshot that tracks only the cells a repeated aisle covers at its *maximum* repetition with a predicate other than plain `built-in:any`; aisles after a shorter repetition lie on untracked cells (read as air) and the machine never forms by itself, although `checkPatternAt` passes. Give the open cells `built-in:any` plus `built-in:air` (Managed Greenhouse). For cells that must be empty use a predicate with the block `minecraft:air`, not `built-in:air`: that one reads the world instead of the snapshot, on the thread of the check, and the machine does not form by itself (seen in a game test with the Boiler). MBD2 takes a repeated layer as often as it fits and does not step back, so the layer above it must not match it too: that is why the Boiler must be hollow. In `mbd2gen.py`: `repeat: (layer, min, max)` and the key value `'air'`; a tuple of block IDs as key value allows any of them. Fab Core then scales the machine with `data/fabcore/repeated_columns/<name>.json`. MBD2's GeckoLib renderer draws one fixed model, so a machine with repeated aisles needs a renderer of its own (Stamp Mill, DESIGN.md). Read in the decompiled code of 21.1.1.a, not yet tried in the editor.
- **Reading MBD2's code:** there is no sources jar. Decompile the classes with Vineflower (in the Gradle cache, `org.vineflower/vineflower`): unzip the MBD2 jar from the Gradle cache into a scratch folder, then `java -jar vineflower-*.jar <folder>/com/lowdragmc/mbd2 <output folder>`. MBD2's own game tests (`com/lowdragmc/mbd2/test`) show how features are meant to be set up.

## Step 5: Test in the instance

Ask the user to build the structure, form it, look at it from all four sides and run a recipe. If something does not work, read the definition files (see the list in step 4) and `<instance>/logs/latest.log` before guessing. Things that commonly go wrong: model offset by one block (origin not on the controller), model mirrored or turned (GeckoLib: fix it on the root bone), structure blocks showing through the model, z-fighting where model faces lie on block faces, dark faces from `shade`, textures missing because of a wrong namespace.

## Step 6: Move it into fab-core (later, when the user asks)

1. `./gradlew :fab-core:importMultiblocks` in the repository: copies the `.mb`/`.rt`/`.sm` with a `fabcore:` ID and the resources they refer to into `mods/fab-core/src/main/mbd2/<name>/`.
2. Move the `.bbmodel`, the model JSON and the textures into the same folder. `Mbd2Layout` puts each file in its place in the jar. Then delete the copies in `<instance>/kubejs/assets/fabcore/`, so they do not hide the jar's version.
3. Add translations to `mods/fab-core/src/main/resources/assets/fabcore/lang/en_us.json`, recipes to `data/fabcore/recipe`.
4. Add game tests in `mods/fab-core/src/main/java/dev/fabmods/core/gametest/MultiblockGameTests.java` like the vending machine's (block and item registered, shape uses the shipped predicate) and run `./gradlew :fab-core:runGameTestServer`.
5. Shorten the entry in `mods/fab-core/docs/decisions/`: remove **Planned** and everything the wiki page or the code now says, keep the decisions with their reasons and the open points. Raise `mod_version` in `mods/fab-core/gradle.properties`, and `./gradlew :fab-core:deploy` (Minecraft closed).

The instance copies of the definitions in `<instance>/ldlib2/assets/mbd2/` still win over Fab Core's. The same goes for resources: a file of the same name in `<instance>/ldlib2/assets/fabcore/mbd2/` wins, however old, so start a predicate that is not the shared standard one with the machine's name. Tell the user, and let them decide whether to keep them for further editing.

When something is found out in game (orientation of GeckoLib models, where files must go, what the editor needs), write it into this skill or its references in the same turn, and into `mods/fab-core/docs/decisions/` if it is a decision.

## Rules

- Do not copy MDG's (or Mekanism's) models or textures, also not as a starting point to paint over. Look at them to understand the style, then make our own. The style guide gives colours and conventions to match.
- In-game text, file names and documentation in English; conversation in the user's language.
- Never guess IDs or property names of tools (Blockbench formats, plugin properties, MBD2 fields): look them up in the installed files (`%APPDATA%/Blockbench/plugins/*.js`, the mod jars in `<instance>/mods`) first.
- Do not download mods or plugins yourself; tell the user what to install and from where.
