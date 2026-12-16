# Fab Core: design

Fab Core holds what more than one mod of the modpack could use.

## Contents

| Part | State | Notes |
|---|---|---|
| Mod skeleton (registrations, game tests) | **Built** | |
| Multiblocks with Multiblocked2 | **Built** | See [Multiblocks](#multiblocks) |
| Fire clay ceramics | **Built** | See [Primitive stages](#primitive-stages) |
| Shared items | **Open** | Which further items, and which mods use them |

## Primitive stages

The modpack's technology follows a plan by material, in stages, each opened by a gate multiblock ([whiteboard](https://claude.ai/artifact/UptyqP9GzkRGdsZogKu8Fa)). The progression itself belongs to the modpack, not to this repository, but the multiblocks and items it needs are made in Fab Core. Work starts with the first three stages, before electricity: 1 Stone & Copper, 2 Bronze, 3 Iron.

- **Decided:** Metals and their forms (ingots, plates, rods, dusts, raw ores of tin, zinc and others) come from FTB Materials, which is in the playground instance. Fab Core adds only what FTB Materials lacks.
- **Decided:** The early stages are meant to be laborious. Their ore processing uses the FTB Materials forms chunk and cluster: the Stamp Mill crushes raw ore into chunks, the Sluice turns chunks into clusters, and clusters are what the early furnaces smelt. Dirty dust and dust are kept for the later ore processing, so that it can give a higher yield than the early chain.
- **Decided:** The Clay Kiln is built from clay bricks of its own that differ from the vanilla bricks: tan, not red.
- **Built:** The fire clay ceramics of stage 1, with textures of our own: Fire Clay (`fabcore:fire_clay`), Unfired Fire Brick (`fabcore:unfired_fire_brick`), Fire Brick (`fabcore:fire_brick`) and the block Fire Bricks (`fabcore:fire_bricks`, mined with a pickaxe, as hard as vanilla bricks). The items are in the vanilla creative tab Ingredients, the block in Building Blocks. The recipes are JSON in `data/fabcore/recipe`, so a modpack can replace them:
  | Recipe | Input | Output |
  |---|---|---|
  | `fire_clay` (shapeless) | clay ball + one of `#c:sands` | 1 Fire Clay |
  | `unfired_fire_brick` (shapeless) | 1 Fire Clay | 1 Unfired Fire Brick |
  | `fire_brick` (vanilla furnace) | 1 Unfired Fire Brick, 400 ticks (twice a vanilla brick) | 1 Fire Brick |
  | `fire_bricks` (shaped, 2 × 2) | 4 Fire Bricks | 1 Fire Bricks block |
- **Open:** The recipes above are a first proposal: whether Fire Clay takes sand, gravel or flint, the amounts, and whether the Unfired Fire Brick needs more than one Fire Clay. Also stairs, slab and wall for Fire Bricks.
- **Open:** The Crude Blast Furnace (below) smelts raw iron with coal and stands before everything else; the stage plan has iron only in stage 3 (Bloomery). Whether it is dropped, moved to stage 3 or becomes one of the stage 1–2 machines.

## Multiblocks

The first multiblocks are made with Multiblocked2 (MBD2): structure, logic and the formed look are set up in its in-game editor. Fab Core provides the assets that MBD2 cannot hold itself.

- **Decided:** The multiblocks are meant to complement Mekanism Diesel Generators (MDG): they fill gaps in its production chains instead of repeating its machines, and they look like MDG (and therefore Mekanism): steel casings, mostly grey, colour only for function, the same port colours. The project skill `new-multiblock` (`.claude/skills/new-multiblock`) describes the workflow and the style guide. Our models and textures are our own, not copied from MDG or Mekanism.
- **Decided:** A new multiblock is first made complete in the playground instance and only later moved into Fab Core. In the instance, its model and textures are in `kubejs/assets/fabcore/` (KubeJS loads them like a resource pack), so changes show after F3+T without a build.
- **Decided:** Animated multiblocks use GeckoLib, through MBD2's GeckoLib renderer (model `.geo.json`, animations `.animation.json`, texture). GeckoLib becomes a dependency of Fab Core, and the playground instance needs it too. A GeckoLib model has no size limit.
- **Open:** How a multiblock larger than 3 × 3 × 3 around its controller is rendered when it needs no animation: a Java block model only allows coordinates from −16 to 32.
- **Open:** Where the GeckoLib files go in the jar, and how `Mbd2Layout` handles `.geo.json` and `.animation.json`.
- **Planned:** Crude Blast Furnace (`fabcore:crude_blast_furnace`): the very first ore processing. A primitive furnace of stone, 3 × 3 × 3, that smelts raw ores and burns coal (the recipes are made by the user). Unlike the later steel machines it is built from rough stone, bricks, wood and a little iron. The controller is the front middle block at the bottom, with the fire mouth; the front faces north. GeckoLib animations `idle` (no fire, no smoke) and `working` (bellows on the west side pump, the fire flares with each push, smoke rises from the chimney). The Blockbench file is `src/main/mbd2/crude_blast_furnace/crude_blast_furnace.bbmodel`. It works in the playground instance (recipe raw iron → iron ingot, animations per state); not yet moved into Fab Core.

- **Built:** In the repository, everything that belongs to one machine or recipe type is in one folder, `src/main/mbd2/<name>/`: the Blockbench file, the exported model, the textures, the definition and its predicates. Minecraft and MBD2 expect these files in fixed places, so the build (`Mbd2Layout` in `build-logic`, task `mbd2Assets`) puts each file there by its kind; the folder name only matters for the textures. Paths below are those in the jar, below `assets/fabcore/`.
  | File in the folder | Place in the jar |
  |---|---|
  | `*.bbmodel` | left out |
  | `*.json` (model) | `models/block/multiblock/<file>` |
  | `*.png`, `*.png.mcmeta` | `textures/block/multiblock/<folder>/<file>` |
  | `*.rt`, `*.mb`, `*.sm` | `mbd2/recipe_type/`, `mbd2/multiblock/`, `mbd2/machine/` |
  | `*.<kind>.nbt` | `mbd2/<kind>/<file>`, for example `mbd2/predicate/` |

  Two folders may hold the same file (for example a predicate both use) if the copies are equal; different files for the same place stop the build.
- **Built:** Models and textures of multiblocks are resources of Fab Core, because LDLib2 loads a model by its location through the normal Minecraft model loader. A model in `<game dir>/ldlib2/assets/mbd2/...` is not found. The model location in MBD2 is `fabcore:block/multiblock/<model file name>`; the model refers to its textures as `fabcore:block/multiblock/<folder>/<texture>` (in Blockbench: namespace `fabcore`, folder `block/multiblock/<folder>`).
- **Built:** Vending machine model (`fabcore:block/multiblock/vending_machine`): 2 blocks wide, 3 high, 1 deep, front facing north, with an animated screen. Relative to the block the model belongs to, it reaches one block to the east, one down and one up.
- **Open:** What the vending machine does, and which block of it is the controller.
- **Built:** The MBD2 definitions are part of Fab Core, not of the instance: recipe types (`.rt`), multiblocks (`.mb`) and single machines (`.sm`). MBD2 itself only reads `<game dir>/ldlib2/assets/mbd2/<folder>/`, but it posts `MBDRegistryEvent.MBDRecipeType` and then `MBDRegistryEvent.Machine` on the mod bus, and both have a `registerFromResource` that reads an uncompressed NBT file from `/assets/<path>` of the mod jar. So:
  - In the jar, each definition is in the folder MBD2 uses for it: `mbd2/recipe_type/` (`.rt`), `mbd2/multiblock/` (`.mb`, MBD2 type `multiblock`) or `mbd2/machine/` (`.sm`, MBD2 type `single_machine`). `multiblock/Mbd2Definitions` registers every file in these folders; a new definition needs no code.
  - Its ID is `fabcore:<name>` (set in the editor; for a recipe type it is the registry name), so the block, item, translations (`assets/fabcore/lang`) and recipes (`data/fabcore/recipe`) belong to Fab Core.
  - A definition with the same ID in the instance's `ldlib2/assets/mbd2` folder wins: MBD2 loads that folder first, and Fab Core skips its own copy. So recipe types and machines are built and changed in the editor of the playground instance, and the finished modpack, which has no such copy, uses the ones in Fab Core.
- **Built:** Resources a definition refers to ship with Fab Core too. LDLib2 treats `file(./ldlib2/assets/<namespace>/<path>)` and the asset `<namespace>:<path>` of a mod jar as the same resource. So a block predicate is `assets/fabcore/mbd2/predicate/<name>.predicate.nbt` in the jar, and the definition refers to it as `file(./ldlib2/assets/fabcore/mbd2/predicate/<name>.predicate.nbt)`. The import task (below) does this. A reference to the editor's `ldlib2/resources/global` folder only works in the instance where it was made.
- **Built:** The vending machine definition (`fabcore:vending_machine`), with the predicate `states_minecraft_iron_block`.
- **Built:** MBD2 (and with it LDLib2) is a required dependency of Fab Core. Its classes may be used anywhere in Fab Core, not only in a `compat` package.
- **Built:** `gradlew :fab-core:importMultiblocks` brings finished recipe types and machines from the playground instance into Fab Core. It copies every `.rt`, `.mb` and `.sm` with a `fabcore:` ID into the folder `src/main/mbd2/<path of the ID>/`, together with every resource it refers to (also inside those resources). The reference is changed to where the build puts the resource, `mbd2/<kind>/<file name>` (the kind from the name, `x.predicate.nbt` is a `predicate`). Resources whose name has no kind are not copied, and the task says so. The code is `Mbd2Importer` in `build-logic`.
- **Built:** Fab Core compiles against MBD2 `21.1.1.a` (an alpha version) from the FirstDark Maven; the development runs also load LDLib2 and KilaGraph.

## Open questions

- Does Fab Core get its own creative tab, or does each mod show the core items it uses?
