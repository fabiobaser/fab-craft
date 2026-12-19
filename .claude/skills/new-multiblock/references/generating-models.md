# Generating a model, and looking at it

Usually the user models in Blockbench. When they ask you to make the Blockbench file (as for the Crude Blast Furnace), generate it with a Python script and look at it before handing it over.

## Generating a .bbmodel

[scripts/bbmodel.py](../scripts/bbmodel.py) writes a complete Blockbench project: texture painted in code and embedded as base64, cubes, bones, animations. Standard library only; PIL is not installed. Start from an example, [scripts/examples/crude_blast_furnace.py](../scripts/examples/crude_blast_furnace.py) or [scripts/examples/stamp_mill.py](../scripts/examples/stamp_mill.py) (a machine with a repeated column, timber grain painted along the length of a part): copy it to the scratchpad, change it, run it with `python -I`, and write the `.bbmodel` to `mods/fab-core/src/main/mbd2/<name>/<name>.bbmodel` (the build leaves `.bbmodel` files out of the jar).

How the parts fit together:

- **Texture regions.** The texture is split into named regions, one per material (stone bricks, cobble, wood, iron, fire, ...). A cube names a region per face (`'stone'`, or `{'side': 'stone', 'up': 'stone', 'down': 'cobble'}`), and each face takes a random piece of its region of exactly the face's size. That gives 16 texels per block with no stretching, as long as every region is at least as large as the largest face using it. A 128 × 128 texture with 48 × 48 regions for the main materials covers a 3 × 3 × 3 machine.
- **Painters** in `Texture`: `bricks` (running bond, lit and shaded edges, optional soot towards the top), `cobble`, `planks`, `noise` (with sparse dots for embers or rust), `metal_band` (rivets and rust), `gradient` (fire, glow). Colours come from [style.md](style.md) for industrial machines.
- **Openings** (a fire mouth, a hatch) cannot be cut into a cube. Build the wall around the opening from several cubes, and line the opening with very thin dark cubes (0.1 px) so it reads as deep.
- **Hidden faces:** pass `skip=('south',)` and so on for faces that can never be seen.
- **Left and right:** a player standing in front of a machine whose front faces north looks south, so their left is east (+x). When the user draws the machine "seen from the front", their left column is at +x. Check it in the preview from the front (yaw 0). [scripts/examples/stamp_mill.py](../scripts/examples/stamp_mill.py) builds towards −x and mirrors at the end (`mirror_x`), which also shows how to mirror a model.
- Keep the generated file reproducible: seeded `random.Random`, never Python's `hash()` of strings (it changes on every run).
- Writing the file as a Blockbench project instead of the exported model keeps it editable: the user opens it, changes it, and exports from Blockbench.

## Exporting without Blockbench

[scripts/geoexport.py](../scripts/geoexport.py) writes what Blockbench's GeckoLib plugin exports: `python -I geoexport.py <model.bbmodel> <out folder>` gives `<name>.geo.json`, `<name>.animation.json` and the embedded texture `<name>.png`. It reads both project layouts (Blockbench 4 keeps the bone fields in `outliner`, Blockbench 5 in a separate list `groups`). [scripts/geoexport_check.py](../scripts/geoexport_check.py) compares its model with a Blockbench export; the Clay Kiln, Crude Blast Furnace, Stamp Mill and Wooden Sluice match bone for bone and UV for UV (only `visible_bounds` differ, which Blockbench takes from its viewport). Animations match for linear and catmullrom keyframes; it refuses `step` keyframes except a single one at time 0 (hiding a bone), because Blockbench exports a jump with a step keyframe by dropping the keyframe before it (seen in the Wooden Sluice's `bit_2`). For a jump, put two linear keyframes 0.01 s apart instead.

Once the user has edited the file in Blockbench, it is theirs: change it by hand, or ask before you regenerate it, which would throw their edits away.

## Looking at a model without Blockbench

[scripts/preview/index.html](../scripts/preview/index.html) renders a `.bbmodel` with three.js (from unpkg): one box per cube with its face UVs, groups as pivots, cube and group rotations, keyframes of position, rotation and scale played back with Blockbench's signs (`catmullrom` is drawn as linear). It reads both project layouts (bone fields in `outliner` or, from Blockbench 5, in `groups`). The camera aims at the centre of all cubes. The browser pane cannot drive a `file://` page, so serve it:

1. Copy `index.html` and the model (as `model.bbmodel`) into an empty folder in the scratchpad.
2. Start `python -I -m http.server 8765 --bind 127.0.0.1 --directory <folder>` in the background.
3. Open `http://127.0.0.1:8765/index.html?anim=working&t=0.8&yaw=30` in the browser pane and take screenshots. Parameters: `model` (file name), `anim` (end of the animation name), `t` (fixed time in seconds; without it the animation plays), `yaw` (camera angle in degrees, 0 = looking at the front), `pitch` (degrees above the horizon, default 28), `dist` (camera distance in pixels).
4. Look from all four sides, and at two or three points in time of each animation.
5. Stop the server (TaskStop) when you are done.

The preview is only a check of shapes, proportions and movement. Lighting and orientation in game can differ.

## Looking at other mods' assets

To see how MDG or Mekanism build something, extract the jar with Python into the scratchpad (`zipfile`; `unzip` with a pattern fails under Git Bash on Windows) and look at the models and textures. Count dominant colours with a short `zlib`/`struct` PNG decoder if you need exact values. Look, do not copy (see the rules in SKILL.md).
