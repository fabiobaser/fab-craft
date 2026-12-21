# MBD2 internals

What we read in the decompiled code of MBD2 21.1.1.a and 21.1.3, so that nobody has to decompile it again. Points marked (code) are not confirmed in game.

## Loading

- MBD2 reads `<game dir>/ldlib2/assets/mbd2/<folder>/`. It also posts `MBDRegistryEvent.MBDRecipeType` and then `MBDRegistryEvent.Machine` on the mod bus; both have `registerFromResource`, which reads an uncompressed NBT file from `/assets/<path>` of the jar. Fab Core's `Mbd2Definitions` uses that. MBD2 loads the instance's folder first, and Fab Core skips a definition that exists there.
- LDLib2 treats `file(./ldlib2/assets/<namespace>/<path>)` and the asset `<namespace>:<path>` as the same resource. A reference to the editor's `ldlib2/resources/global` works only in the instance where it was made.
- Models load through Minecraft's model loader, so they must be real resources, not files in `ldlib2/assets`.
- Recipes of a `.rt` are decoded with plain `NbtOps`, without registry access. An entry that needs a registry (such as `neoforge:components`) is dropped without an error; use `fabcore:wafer` for wafers.

## Files in the repository

`Mbd2Layout` (task `mbd2Assets`) puts the files of `src/main/mbd2/<name>/` in place:

| File | Place below `assets/<mod id>/` |
|---|---|
| `*.bbmodel` | left out |
| `*.json` (model) | `models/block/multiblock/` |
| `*.geo.json`, `*.animation.json` | `geo/`, `animations/` |
| `*.png`, `*.png.mcmeta` | `textures/block/multiblock/<folder>/` |
| `*.rt`, `*.mb`, `*.sm` | `mbd2/recipe_type/`, `mbd2/multiblock/`, `mbd2/machine/` |
| `*.<kind>.nbt` | `mbd2/<kind>/`, for example `mbd2/predicate/` |

Two folders may hold the same file if the copies are equal; different files for one place stop the build. The importer skips resources whose name has no kind and says so.

## Structures and parts

- A position may belong to several formed structures, and a part may have several controllers if `canShared()` allows it. Seen in game: breaking a shared block unforms both.
- Predicates can be counted per layer (`layerCount`).
- Each predicate has an IO (`PatternPredicate.io`). On forming, the controller uses a part's handler with that IO if the handler's own IO is `BOTH` or the same (code).
- The controller's handlers come before those of the parts, and OUT handlers before BOTH ones; Fab Core reorders them (`Hatches.hatchesFirst`).
- MBD2 ignores block state changes that keep the block; they do not check the structure again.
- The `states_*` predicates of the GeckoLib machines hide the blocks while formed; from stage 4 on use the `visible_*` ones. Casing predicates must take `formed=false` and `formed=true`.
- A Create Metal Girder changes its state with its neighbours, so its predicate must take every state.

## Recipes

- The first matching recipe runs; a lower priority number is tried first.
- Whether outputs fit is checked at the start and again at the end, where the machine waits.
- Parallel recipes: `maxParallel`, the controller's modifiers and each part's `partSettings.recipeModifiers`. A parallel recipe multiplies all contents, also a rotation input.

## Create rotation

- A kinetic machine with part settings can be a block of the pattern; recipes take rotation as `STRESS` or `RPM`. A proxied plain block cannot take rotation.
- Stress on the network does not come from the recipe: the part applies `torque` su per RPM while it turns. A recipe can override it (`torque_override`), a parallel recipe does not multiply that, and MBD2 resets it after each recipe. A `STRESS` input only checks speed × torque.
- A part above its `maxRPM` is destroyed.

## AE2 traits

- Pattern Provider and ME Interface serve inputs and outputs at once and have no IO setting. The Pattern Provider hatch keeps every side closed (`capabilityIO` NONE, `internal` BOTH); otherwise pipes and neighbouring hatches fill its ingredient cache.

## Editor and UI

- Shape and `renderingBox` are in block units from the controller's corner, turned with the facing. LDLib2 stores an AABB as `min` and `max` lists of doubles.
- MBD2's `auto_io_panel` blueprint is bound once per trait and needs its variable `trait` set (`mbd2gen.set_auto_io`). Fab Core's machines and hatches do not use it.
- A machine keeps its own MBD2 UI if an element has the ID `fabcore:keep_ui`; Fab Core fills labels with the IDs `fabcore:parallel` and `fabcore:columns`.
- Own renderers: LDLib2 registry `ldlib2:renderer`, annotation `@LDLRegisterClient`; a subclass shows up in the editor.
