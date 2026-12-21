# GeckoLib multiblocks

Animated multiblocks use GeckoLib through MBD2's GeckoLib renderer. What we found out while building the Crude Blast Furnace:

## Mods

- MBD2 has GeckoLib only as an **optional** integration (`com.lowdragmc.mbd2.integration.geckolib.GeckolibRenderer`); its `neoforge.mods.toml` does not require it. So GeckoLib must be installed in the instance by hand: **GeckoLib for NeoForge 1.21.1, newest 4.x** (MBD2 uses the 4.x packages `software.bernie.geckolib.*`). The user installs it through CurseForge; do not download it yourself.
- Without GeckoLib, the MBD2 editor simply offers **no GeckoLib renderer** (MBD2 checks `isGeckolibLoaded`). If the user cannot find it, first check `<instance>/mods` for a `geckolib-*.jar` and `<instance>/logs/latest.log` for `geckolib`.
- For Fab Core, GeckoLib becomes a dependency once the first GeckoLib multiblock ships.

## Blockbench plugin

- The plugin is "GeckoLib Animation Utils" (File → Plugins). Installed plugins are in `%APPDATA%/Blockbench/plugins/` (`geckolib.js`). When in doubt about an ID or property name, grep that file instead of guessing.
- Format ID **`geckolib_model`** (name "GeckoLib Animated Model"). `animated_entity_model` is wrong: Blockbench says *invalid format*.
- Project properties: `geckolib_model_type` with one of `Entity`, `Block`, `Item`, `Armor`, `Object` (we use `Block`), and `geckolib_modid` (`fabcore`).
- Exports: *File → Export → Export GeckoLib Model* (`<name>.geo.json`) and *Export Animations* (`<name>.animation.json`). The texture is saved separately (right click → Save as).

## Coordinates

- The grid is centred: the controller block is x −8…8, y 0…16, z −8…8 in Blockbench pixels; north (the machine's front) is −z.
- A 3 × 3 × 3 machine whose controller is the front middle block at the bottom spans x −24…24, y 0…48, z −8…40.
- No size limit like the −16…32 of Java block models.
- **Not verified yet:** whether MBD2's renderer places and turns the model exactly like that. If it is mirrored, turned or off by a block in game, move or turn the root bone; then record the right convention here.

## Bones and animations

- One root bone for the whole machine (pivot 0, 0, 0), so the model can be moved as a whole.
- One bone per moving part. Its pivot is where the part turns or grows from: a flame at its foot, a bellows bag at its bottom, a lever at its hinge.
- Names `animation.<name>.<state>`, one per MBD2 machine state that looks different. At least `idle` and `working`.
- Hide parts for a whole state with a `scale 0` keyframe with `step` interpolation at time 0 (fire and smoke in `idle`).
- Looping a part that moves one way (smoke rising): start a second copy half a cycle later, and jump it back to the start with a `step` keyframe, so the loop has no gap.
- Use `catmullrom` for smooth back-and-forth motion (bellows), `linear` for flicker.
- GeckoLib can also make parts glow (a `_glowmask` texture), but only if the renderer supports it; MBD2's probably does not. Ask before relying on it.

## Files in the instance

| File | Place | Location in the MBD2 editor |
|---|---|---|
| `<name>.geo.json` | `<instance>/kubejs/assets/fabcore/geo/` | `fabcore:geo/<name>.geo.json` |
| `<name>.animation.json` | `<instance>/kubejs/assets/fabcore/animations/` | `fabcore:animations/<name>.animation.json` |
| `<name>.png` | `<instance>/kubejs/assets/fabcore/textures/block/multiblock/<name>/` | `fabcore:textures/block/multiblock/<name>/<name>.png` |

The MBD2 renderer takes full resource locations including the folder and extension (its own test uses `geo/fire_pedestal.geo.json`, `animations/fire_pedestal.animation.json`, `textures/block/fire_pedestal.png`).

**Built:** GeckoLib files go in the jar where GeckoLib loads them, like the paths in the renderer: `<name>.geo.json` to `assets/fabcore/geo/`, `<name>.animation.json` to `assets/fabcore/animations/`, the texture to `textures/block/multiblock/<name>/` like every texture. They are kept in the machine's folder `src/main/mbd2/<name>/`, and `Mbd2Layout` puts them in place (tested in `Mbd2ImporterTest`).

## Setting it up in MBD2

- The renderer is called **Geckolib Model** in the renderer list (it only appears with GeckoLib installed). Set it on the root state `base`; the other states inherit it as long as their own *Block Renderer* is disabled. Fields: Model Path, Animation Path, Texture Path.
- Animations per state do not happen by themselves (verified with the Crude Blast Furnace). In the renderer:
  - Enable **Schedule State Animation**: MBD2 then plays the *raw animation* whose name equals the current machine state.
  - Under **Raw Animation Group**, add one raw animation per state that should animate, named exactly like the state. The multiblock states are `base`, `formed`, `working`, `waiting`, `suspend`.
  - Each raw animation has **Animation Stages**: a stage *Play* with the animation name from the file (e.g. `animation.crude_blast_furnace.working`) and a loop type (`DEFAULT` = as in the file, `LOOP`, `PLAY_ONCE`, `HOLD_ON_LAST_FRAME`), or *Wait* for some ticks. Several stages run one after another, e.g. a start-up animation once, then the running loop.
  - Without Schedule State Animation, raw animations must be triggered by hand (node graph or KubeJS). In the saved renderer (`*.renderer.nbt`, type `geckolib_model`) the switch is `scheduleStateAnimation`, the raw animations are `_additional` (`name`, `stages`).
- If the renderer was saved as a resource file (`file(./ldlib2/assets/fabcore/mbd2/renderer/<name>.renderer.nbt)` in the `.mb`), its settings live in that file, not in the `.mb`. Check that the file's time stamp and content changed after an edit (`scripts/nbtdump.py`); an unsaved resource keeps the old settings even though the editor shows the new ones.
- A new multiblock gives `waiting` and `suspend` their own renderer (`built-in(mbd:MACHINE_WAITING)`). `waiting` is a child of `working`: whenever the machine waits for a recipe, it would show that renderer instead of the model. Disable *Block Renderer* in both, so they inherit the GeckoLib renderer, and add raw animations named `waiting` and `suspend` if they should animate.
- Choose **Geckolib Model**, not *JSON Model*, for a `.geo.json`: a JSON model renderer tries to load it as a vanilla model and logs `Unable to load model ... models/geo/<name>.geo.json.json`.
- Other options: *Use Translucent* (for transparent textures), *Use Glowing Layer* (emissive `_glowmask` texture).
- The structure blocks must not show while the machine is formed, or they poke through the model wherever it is smaller than the full cube. MBD2 replaces them with proxy blocks while formed (`ProxyWhileFormed` on the pattern predicate); give those an empty renderer.

## Multiblocks with a repeated column

For a machine whose middle column repeats (MBD2 `layer_axis` and `aisle_repetitions`, see SKILL.md), use Fab Core's renderer **fabcore_repeating_geckolib_model** instead of *Geckolib Model* (its Javadoc: `multiblock/client/RepeatingGeckolibRenderer`):

- Model the smallest machine with one column. Give the column its own bone (*Repeated bone*), the part next to the controller one bone (*Anchor bone*) and the far end one bone (*Tail bone*). The step between copies is the distance between the pivots of the anchor bone and the repeated bone, so put both pivots on the column centres.
- Add `data/<namespace>/repeated_columns/<name>.json` with the machine ID and the number of fixed columns, or the renderer always draws one column.
- A machine turned by Create: make one animation that is exactly one turn of the shaft and set it as *Driven animation*. The renderer plays it by the RPM, each copy a fraction of a turn later. Do not also animate those bones through the machine states (*Schedule State Animation*).
- Set the machine state's rendering box large enough for the widest machine, or the model vanishes when the controller is off screen.
- Parallel recipes per repeated column: set `parallel_per_column` in the `repeated_columns` JSON, build the column from plain blocks with Proxy While Formed, and give the controller no Max Parallel modifier. (MBD2 only counts parallel recipes from real part blocks: 1 × product of multipliers + sum of additions, and its editor allows no negative numbers. A proxied plain block is not a part.)
- Part blocks (Multiblock Part Settings on) switch to the state `formed` when their multiblock forms, if the definition has one, and to `working`, `waiting` or `suspend` while the controller runs recipes, but only while formed. MBD2 21.1.1.a does not create `formed` for you (the "auto-gen" text in its language file is unused). Add it in the state editor (*add state*, name `formed`) under `base`, give it an empty renderer, and give `working`, `waiting` and `suspend` an empty renderer too, because they still inherit from `base`.
- To show the parallel recipes or the column count in the machine UI, add a **Label** and set its ID to `fabcore:parallel` or `fabcore:columns`; Fab Core fills the text ("Parallel: 5"). Change the wording through the translation keys `fabcore.machine.parallel` and `fabcore.machine.columns`.
- A machine that should work as fast as its Create input turns: set `strokes_per_turn` in the `repeated_columns` JSON. Recipe durations of that machine are then strokes of one column (the Stamp Mill: 8 strokes = 8 s at 60 RPM), not ticks.
