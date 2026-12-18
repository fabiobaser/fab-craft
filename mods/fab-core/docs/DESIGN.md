# Fab Core: design

Fab Core holds what more than one mod of the modpack could use.

## Contents

| Part | State | Notes |
|---|---|---|
| Mod skeleton (registrations, game tests) | **Built** | |
| Sounds | **Built** | See [Sounds](#sounds) |
| Machine effects (Photon) | **Planned** | See [Effects](#effects) |
| Multiblocks with Multiblocked2 | **Built** | See [Multiblocks](#multiblocks) |
| Creative tab | **Built** | Tab "Fab Core" (`fabcore:fabcore`, icon Fire Bricks) with the guide book (with GuideME) and every item of the namespace `fabcore`, also the machine items of the Multiblocked2 definitions |
| Guide book (GuideME) | **Built** | See [Guide book](#guide-book) |
| Fire clay ceramics | **Built** | See [Primitive stages](#primitive-stages) |
| Recipe dump for the wiki | **Built** | See [Recipe dump](#recipe-dump) |
| Shared items | **Open** | Which further items, and which mods use them |

## Primitive stages

The modpack's technology follows a plan by material, in stages, each opened by a gate multiblock ([whiteboard](https://claude.ai/artifact/UptyqP9GzkRGdsZogKu8Fa)). The progression itself belongs to the modpack, not to this repository, but the multiblocks and items it needs are made in Fab Core. Work starts with the first three stages, before electricity: 1 Stone & Copper, 2 Bronze, 3 Iron.

- **Decided:** Metals and their forms (ingots, plates, rods, dusts, raw ores of tin, zinc and others) come from FTB Materials, which is in the playground instance. Fab Core adds only what FTB Materials lacks.
- **Decided:** The early stages are meant to be laborious. Their ore processing uses the FTB Materials forms chunk and cluster: the Stamp Mill crushes raw ore into chunks, the Sluice turns chunks into clusters, and clusters are what the early furnaces smelt. Dirty dust and dust are kept for the later ore processing, so that it can give a higher yield than the early chain.
- **Decided:** The Clay Kiln is built from clay bricks of its own that differ from the vanilla bricks: tan, not red.
- **Built:** The fire clay ceramics of stage 1, with textures of our own: Fire Clay (`fabcore:fire_clay`), Unfired Fire Brick (`fabcore:unfired_fire_brick`), Fire Brick (`fabcore:fire_brick`) and the block Fire Bricks (`fabcore:fire_bricks`, mined with a pickaxe, as hard as vanilla bricks). The recipes are JSON in `data/fabcore/recipe`, so a modpack can replace them:
  | Recipe | Input | Output |
  |---|---|---|
  | `fire_clay` (shapeless) | clay ball + one of `#c:sands` | 1 Fire Clay |
  | `unfired_fire_brick` (shapeless) | 1 Fire Clay | 1 Unfired Fire Brick |
  | `fire_brick` (vanilla furnace) | 1 Unfired Fire Brick, 400 ticks (twice a vanilla brick) | 1 Fire Brick |
  | `fire_bricks` (shaped, 2 × 2) | 4 Fire Bricks | 1 Fire Bricks block |
- **Open:** The recipes above are a first proposal: whether Fire Clay takes sand, gravel or flint, the amounts, and whether the Unfired Fire Brick needs more than one Fire Clay. Also stairs, slab and wall for Fire Bricks.
- **Decided:** The remaining multiblocks of stages 1–3 are made next, without the support machines (Charcoal Pit, Bellows Bank, Waterwheel Array): Washing Trommel, Jig Table, Smelting Pit, Crucible Furnace, Foundry (stage 2), Edge Runner Mill, Roasting Kiln, Lime Kiln, Bloomery, Hammer Mill (stage 3).
  - Primitive look like the Clay Kiln and the Stamp Mill (stone, wood, bricks, more iron in stage 3), each animated with GeckoLib (`idle`, `working`).
  - Built from vanilla blocks and Fire Bricks, with a few new building blocks only where needed (for example a bronze-bound block for stage 2 and an iron casing for stage 3).
  - Materials FTB Materials lacks (intermediate products such as iron bloom or slag, building blocks, fluids) are registered in Java in Fab Core, like the fire clay ceramics. Liquids are NeoForge fluids of Fab Core; gases are Mekanism chemicals, reusing Mekanism's where they exist.
  - Inputs that the support machines will provide later get real ports now: Create rotation like the Stamp Mill for the Washing Trommel, Jig Table, Edge Runner Mill and Hammer Mill; steam as the Mekanism chemical `mekanism:steam` and electricity as an FE port (both only from stage 4 on, see below).
  - Air of the Bellows Bank is an optional boost: the Smelting Pit, Crucible Furnace and Bloomery get a fluid port for a new fluid Compressed Air (Fab Core) and work faster with it, but also work without.
  - Recipes, durations, sizes and port positions are Claude's proposals and stay **Open** until the user has checked them.
- **Built:** The materials of stages 2 and 3 that FTB Materials lacks, with placeholder textures (drawn by `.claude/skills/new-multiblock/scripts/examples/stage2_3_textures.py`). Recipes are JSON in `data/fabcore/recipe`.
  | Material | ID | Made by |
  |---|---|---|
  | Clay moulds (ingot, plate, rod, gear) | `fabcore:<shape>_mould`, unfired `fabcore:unfired_<shape>_mould` | Fire Clay shaped like the mould (ingot `F F / FFF`, plate `FFF / FFF`, rod three in a column, gear a ring of four), fired in the vanilla furnace (400 ticks) or the Clay Kiln |
  | Ground Iron Ore | `fabcore:ground_iron_ore` | Edge Runner Mill |
  | Roasted Iron Ore | `fabcore:roasted_iron_ore` | Roasting Kiln |
  | Quicklime | `fabcore:quicklime` | Lime Kiln |
  | Iron Bloom, Slag | `fabcore:iron_bloom`, `fabcore:slag` | Bloomery |
  | Copper-Bound Planks, Bronze-Bound Planks (blocks, axe) | `fabcore:copper_bound_planks`, `fabcore:bronze_bound_planks` | 4 planks and 4 copper or bronze ingots (`#c:ingots/...`) → 4 |
  | Molten Copper, Molten Tin, Molten Bronze, Compressed Air (fluids with block and bucket) | `fabcore:molten_copper` ..., buckets `fabcore:<fluid>_bucket` | Smelting Pit, Crucible Furnace; Compressed Air later the Bellows Bank |

  The fluids are drawn with the water textures in their own colour (`fluid/client/ModFluidsClient`). The molten metals glow (light 12), are heavy and hot like lava; Compressed Air is lighter than air.
- **Planned (phase 1, in the playground instance, not yet tested in game):** the ten multiblocks of stages 2 and 3. Their MBD2 files are generated by `.claude/skills/new-multiblock/scripts/examples/stage2_3_machines.py` (with `mbd2gen.py`, from the Clay Kiln, Wooden Sluice and Stamp Mill as templates) into `<instance>/ldlib2/assets/`; their Blockbench projects (`stage2_3_models.py`) are in `src/main/mbd2/<name>/`, exported with `geoexport.py` into the instance's KubeJS assets. Sizes are width × height × depth, front north; the controller is in the middle of the front bottom row (Jig Table: front west). Every recipe below is a first proposal (**Open**).
  | Machine | Size, blocks | Inputs | Recipes |
  |---|---|---|---|
  | Washing Trommel | 3 × 2 × 2, copper-bound planks | item, water, Create rotation (top east, torque 8) | gravel + 100 mB water → sand, 25 % tin chunk, 15 % flint, 100 ticks |
  | Jig Table | 2 × 2 × 1, copper-bound planks | item, water, Create rotation (top east, torque 4) | tin chunk + 100 mB water → tin cluster, 20 % gravel, 80 ticks |
  | Smelting Pit | 3 × 2 × 3, Fire Bricks | item, charcoal, Compressed Air | copper or tin cluster → 144 mB molten metal, 200 ticks (120 with 50 mB air); copper or tin ingot → 144 mB, 100 ticks |
  | Crucible Furnace | 3 × 3 × 3, Fire Bricks | two fluid tanks, charcoal, Compressed Air | 108 mB molten copper + 36 mB molten tin → 144 mB molten bronze, 100 ticks (60 with 25 mB air) |
  | Foundry (gate 2) | 3 × 2 × 2, Fire Bricks and copper-bound planks | fluid, mould (not used up) | molten copper, tin or bronze in an ingot (144 mB, 60 ticks), plate (144 mB, 80), rod (72 mB, 40) or gear mould (576 mB, 160) → FTB Materials item (copper ingot: vanilla) |
  | Edge Runner Mill | 3 × 2 × 3, stone bricks | item, Create rotation (top centre, from any side, torque 8) | iron cluster → ground iron ore, 25 % a second, 100 ticks |
  | Roasting Kiln | 3 × 2 × 3, stone bricks | item, charcoal | ground → roasted iron ore, 160 ticks |
  | Lime Kiln | 3 × 3 × 3, stone bricks | item, charcoal | calcite → 2 quicklime, 200 ticks |
  | Bloomery | 3 × 3 × 3, Fire Bricks | 2 item slots, charcoal, Compressed Air | 2 roasted iron ore + 1 quicklime → iron bloom + slag, 400 ticks (240 with 100 mB air) |
  | Hammer Mill (gate 3) | 3 × 3 × 2, bronze-bound planks | item, Create rotation (west side, middle layer, torque 16) | iron bloom → 2 iron ingots, 160 ticks; iron, bronze or copper ingot → plate, 120 / 100 / 80 ticks |

  - Fuel is one shared recipe type `fabcore:charcoal_fuel` (charcoal, 800 ticks), since charcoal is the fuel of the primitive stages.
  - The air boost is a second recipe with Compressed Air and a shorter duration and priority 0; the plain recipe has priority 1, so MBD2 tries the boosted one first. Not yet seen in game whether MBD2 falls back to the plain one when there is no air.
  - Each Create input is a kinetic machine `fabcore:<machine>_input` (`.cm`) like the Stamp Mill's, max 64 RPM.
  - The burning machines use the Clay Kiln's smoke effect (`fabcore:clay_kiln_smoke`) and light 15 while working, the Foundry light 10.
- **Open:** Whether the Clay Kiln should also fire the moulds (now only the vanilla furnace does). Port sides and auto IO are copied from the templates and not yet set per machine.
- **Open:** Claude's proposal changed one agreed point: stage 2 machines are built from **copper**-bound planks, not bronze-bound ones, because bronze only exists after the Foundry, the gate of stage 2, and the Washing Trommel and Jig Table come before it. Bronze-bound planks are the building block of stage 3.
- **Open:** Whether the moulds wear out (durability) instead of lasting for ever. Mekanism chemicals and electricity are not needed in stages 2–3, so none were added.
- **Decided:** The multiblocks of stages 4–7 are made next, all 23 at once, without the support machines (Boiler House, Dynamo Hall, Air Separator) and without the Cleanroom, which comes later on its own because it is more complex:
  - Stage 4 Steel: Jaw Crusher, Sinter Plant, Coking Oven, Blast Furnace, Converter (gate), Steam Hammer.
  - Stage 5 Aluminium: Ball Mill, Leaching Plant, Calciner, Electrolytic Cell (gate), Extrusion Press.
  - Stage 6 Titanium alloys: Magnet Separator, Slag Furnace, Chlorinator, Kroll Reactor, Vacuum Remelter (gate), Rolling Mill.
  - Stage 7 Composites & Chips: Arc Furnace, Carbon Oven, Resin Reactor, Siemens Reactor, Crystal Puller, Autoclave.
- **Decided:** The look changes gradually: stage 4 is heavy riveted iron of the steam era; stages 5–7 are industrial in the style of Mekanism Diesel Generators (casings, coloured ports). All GeckoLib with `idle` and `working`.
- **Decided:** Every machine from stage 4 on runs on electricity (an FE energy port, which Mekanism cables fill). Fab Core makes no electricity: power comes only from other mods, above all Mekanism Diesel Generators. So the Dynamo Hall is not made.
- **Decided:** The Steam Hammer takes steam as the Mekanism chemical `mekanism:steam` (as MDG and the Mekanism boilers make it), besides electricity.
- **Decided:** Each stage gets its own casing block in Fab Core: Riveted Iron Casing (4), Steel Casing (5), Aluminium Casing (6), Titanium Casing (7), plus refractory bricks for the hot furnaces.
- **Decided:** The machines may be as large as the machine needs; there is no size limit.
- **Decided:** The stage 4 Blast Furnace replaces the Crude Blast Furnace, which is removed.
- **Built:** The materials of stages 4 to 7 that FTB Materials and Mekanism lack, with placeholder textures and resources from `.claude/skills/new-multiblock/scripts/examples/stage4_7_materials.py`. FTB Materials provides steel, aluminium, titanium, silicon, graphite and coal coke (with ores, plates, rods, wires); Mekanism the gases oxygen, chlorine, hydrogen, hydrogen chloride, steam, brine, sodium and ethene.
  | Material | ID | Made by |
  |---|---|---|
  | Iron Ore Fines, Iron Sinter, Pig Iron, Steel Beam | `fabcore:iron_ore_fines`, `iron_sinter`, `pig_iron`, `steel_beam` | Jaw Crusher, Sinter Plant, Blast Furnace, Steam Hammer |
  | Red Mud, Alumina Hydrate, Alumina | `fabcore:red_mud`, `alumina_hydrate`, `alumina` | Leaching Plant, Calciner |
  | Magnesium Chloride, Magnesium Ingot | `fabcore:magnesium_chloride`, `magnesium_ingot` | Leaching Plant (from brine) and Kroll Reactor; Electrolytic Cell |
  | Aluminium Profile | `fabcore:aluminium_profile` | Extrusion Press |
  | Ilmenite Sand, Titanium Slag, Titanium Sponge | `fabcore:ilmenite_sand`, `titanium_slag`, `titanium_sponge` | Magnet Separator, Slag Furnace, Kroll Reactor |
  | Metallurgical Silicon, Polysilicon, Silicon Boule | `fabcore:metallurgical_silicon`, `polysilicon`, `silicon_boule` | Arc Furnace, Siemens Reactor, Crystal Puller |
  | Precursor Fibre, Carbon Fibre, Carbon Composite | `fabcore:precursor_fibre`, `carbon_fibre`, `carbon_composite` | Resin Reactor, Carbon Oven, Autoclave |
  | Refractory Bricks (block) | `fabcore:refractory_bricks` | 5 Fire Bricks + 4 Quicklime → 4 |
  | Riveted Iron, Steel, Aluminium, Titanium Casing (blocks) | `fabcore:<metal>_casing` | 4 plates + 4 rods of the metal (`#c:plates/...`, `#c:rods/...`) → 4 |
  | Bauxite Slurry, Titanium Tetrachloride, Epoxy Resin (fluids with block and bucket) | `fabcore:bauxite_slurry` ... | Ball Mill, Chlorinator, Resin Reactor |
  | Argon (Mekanism chemical, gas) | `fabcore:argon` | later the Air Separator; registered only with Mekanism (`compat/mekanism/ModChemicals`) |
- **Planned (phase 1, in the playground instance, not yet tested in game):** the 23 multiblocks of stages 4 to 7, generated by `scripts/examples/stage4_7_machines.py` like those of stages 2–3; models from `stage4_5_models.py` and `stage6_7_models.py`. Each structure is a solid box of the stage's casing (the lower layers of the hot furnaces of Refractory Bricks), any block inside, the controller in the middle of the front bottom row. All items, fluids, gases and power go through the controller. Every recipe below is a first proposal (**Open**); FE values are per tick.
  | Machine | Stage | Size | Recipes |
  |---|---|---|---|
  | Jaw Crusher | 4 | 3 × 3 × 3 | raw iron → iron chunk + iron ore fines, 100 ticks, 32 FE |
  | Sinter Plant | 4 | 5 × 2 × 3 | 4 fines + quicklime + coal coke dust → 3 iron sinter, 200 ticks, 64 FE |
  | Coking Oven | 4 | 3 × 4 × 3, refractory | coal → coal coke, 300 ticks, 32 FE |
  | Blast Furnace | 4 | 5 × 7 × 5, refractory below the top layer | 2 sinter (or 2 iron chunks, 400 ticks) + coke + quicklime → 2 pig iron + slag, 300 ticks, 128 FE |
  | Converter (gate 4) | 4 | 3 × 4 × 3 | 4 pig iron + 1000 mB oxygen → 4 steel ingots + slag, 400 ticks, 256 FE |
  | Steam Hammer | 4 | 3 × 4 × 2 | steel or iron ingot + 250 mB steam → plate; 2 steel plates + 500 mB steam → steel beam; 64 FE |
  | Ball Mill | 5 | 5 × 3 × 3 | 2 bauxite dust + 1000 mB water → 1000 mB bauxite slurry, 200 ticks, 96 FE |
  | Leaching Plant | 5 | 3 × 4 × 3 | 1000 mB slurry + 200 mB sodium → 2 alumina hydrate + red mud, 128 FE; 1000 mB brine + 200 mB hydrogen chloride + quicklime → magnesium chloride, 96 FE |
  | Calciner | 5 | 3 × 5 × 3 | alumina hydrate → alumina, 160 ticks, 128 FE |
  | Electrolytic Cell (gate 5) | 5 | 5 × 3 × 3 | 2 alumina + graphite ingot → 2 aluminium ingots, 200 ticks, 512 FE; magnesium chloride → magnesium ingot + 500 mB chlorine, 384 FE |
  | Extrusion Press | 5 | 5 × 3 × 2 | aluminium ingot → 2 profiles, 120 ticks, 128 FE |
  | Magnet Separator | 6 | 3 × 3 × 3 | sand → 25 % ilmenite sand, 80 ticks, 64 FE |
  | Slag Furnace | 6 | 3 × 4 × 3 | 2 ilmenite sand + coke → titanium slag + 50 % pig iron; titanium raw ore + coke → 2 titanium slag; 240 ticks, 384 FE |
  | Chlorinator | 6 | 3 × 4 × 3 | titanium slag + coke + 500 mB chlorine → 500 mB titanium tetrachloride, 200 ticks, 192 FE |
  | Kroll Reactor | 6 | 3 × 4 × 3 | 500 mB TiCl4 + 2 magnesium + 100 mB argon → titanium sponge + 2 magnesium chloride, 400 ticks, 256 FE |
  | Vacuum Remelter (gate 6) | 6 | 3 × 5 × 3 | 2 titanium sponge → titanium ingot, 300 ticks, 512 FE |
  | Rolling Mill | 6 | 5 × 3 × 2 | steel, aluminium or titanium ingot → plate; rod → 2 wire; 128 / 96 FE |
  | Arc Furnace | 7 | 3 × 4 × 3 | 2 quartz + coke → metallurgical silicon, 200 ticks, 1024 FE |
  | Carbon Oven | 7 | 5 × 3 × 3 | precursor fibre + 50 mB argon → carbon fibre, 200 ticks, 256 FE |
  | Resin Reactor | 7 | 3 × 4 × 3 | 200 mB ethene + 100 mB oxygen → 250 mB epoxy resin, 128 FE; 200 mB ethene + string → 2 precursor fibre, 96 FE |
  | Siemens Reactor | 7 | 3 × 5 × 3 | metallurgical silicon + 300 mB hydrogen chloride + 200 mB hydrogen → polysilicon, 300 ticks, 512 FE |
  | Crystal Puller | 7 | 3 × 5 × 3 | 4 polysilicon + 100 mB argon → silicon boule, 600 ticks, 512 FE |
  | Autoclave | 7 | 5 × 3 × 3 | 4 carbon fibre + 250 mB epoxy resin → carbon composite, 400 ticks, 256 FE |

  - The ports are derived from the recipes (`traits_for`): item slots, fluid tanks and Mekanism chemical tanks as the largest recipe needs, and an FE storage for 200 ticks of the hungriest recipe. No filters.
  - Each machine has a rendering box as large as its structure, so the model is not culled when the controller is off screen. The box is in block units from the controller's corner (`min`/`max` lists of doubles, LDLib2's AABB codec), turned with the facing like the shape; read in the code, not yet seen in game.
- **Open:** The recipe pages (EMI and the MBD2 recipe UI) show only item and fluid slots; energy and chemicals of a recipe are not drawn there yet. The machine UI shows chemical tanks as `chemical-slot` elements copied from the fluid tank's layout and the energy as a bar; not yet seen in game.
- **Open:** How rods of steel, aluminium and titanium are made (the Rolling Mill makes wire from them). Rolling Mill, Steam Hammer and Extrusion Press have one output per input, because MBD2 runs the first recipe that matches; choosing between plate, rod and wire would need non-consumed tools like the moulds.
- **Open:** Whether the Boiler House and the Air Separator remain support machines to make (steam and argon/oxygen come from Mekanism for now), and what the Cleanroom does.
- **Open:** The magnesium loop: the Leaching Plant makes the first magnesium chloride from brine, the Kroll Reactor gives it back, the Electrolytic Cell splits it into magnesium and chlorine for the Chlorinator.

## Multiblocks

The first multiblocks are made with Multiblocked2 (MBD2): structure, logic and the formed look are set up in its in-game editor. Fab Core provides the assets that MBD2 cannot hold itself.

- **Decided:** The multiblocks are meant to complement Mekanism Diesel Generators (MDG): they fill gaps in its production chains instead of repeating its machines, and they look like MDG (and therefore Mekanism): steel casings, mostly grey, colour only for function, the same port colours. The project skill `new-multiblock` (`.claude/skills/new-multiblock`) describes the workflow and the style guide. Our models and textures are our own, not copied from MDG or Mekanism.
- **Decided:** A new multiblock is first made complete in the playground instance and only later moved into Fab Core. In the instance, its model and textures are in `kubejs/assets/fabcore/` (KubeJS loads them like a resource pack), so changes show after F3+T without a build.
- **Decided:** Animated multiblocks use GeckoLib, through MBD2's GeckoLib renderer (model `.geo.json`, animations `.animation.json`, texture). GeckoLib is a dependency of Fab Core, and the playground instance needs it too. A GeckoLib model has no size limit.
- **Open:** How a multiblock larger than 3 × 3 × 3 around its controller is rendered when it needs no animation: a Java block model only allows coordinates from −16 to 32.
- **Open:** Where the GeckoLib files go in the jar, and how `Mbd2Layout` handles `.geo.json` and `.animation.json`.
- **Removed:** Crude Blast Furnace (`fabcore:crude_blast_furnace`), the first primitive furnace (raw iron with coal). The stage 4 Blast Furnace replaces it. Its generator `scripts/examples/crude_blast_furnace.py` stays in the skill as an example; its Blockbench file is in the git history.
- **Planned:** Wooden Sluice (`fabcore:wooden_sluice`): the Sluice of the early ore processing (chunks → clusters, see [Primitive stages](#primitive-stages)). An MBD2 multiblock (`.mb`) of 1 × 2 blocks: the machine block (controller) in front and a bottom oak slab behind it (south), hidden while formed. It forms without a catalyst, and its UI also opens from the slab. It was first a single machine, but a single machine can only be clicked on its own block, so the half of the model that reaches beyond it could not be used. A wooden chute with a hopper at the top, over both blocks. It takes chunks and water from a fluid tank (water per recipe set in the recipe). It works by hand, not on its own. GeckoLib animations `idle` (dry chute) and `working` (water runs down the chute, the chute shakes). While working it plays its own sound `fabcore:machine.wooden_sluice` (running water with washed gravel, made by the user) in a loop. The Blockbench file is `src/main/mbd2/wooden_sluice/wooden_sluice.bbmodel`.
- **Open:** How the Wooden Sluice is worked by hand in MBD2 (right-click per step, or holding), and whether it gives byproducts besides the cluster.
- **Planned:** Clay Kiln (`fabcore:clay_kiln`): the gate machine of stage 1 (smelts copper and fires ceramics, see [Primitive stages](#primitive-stages)). A bottle kiln of tan fire bricks, 3 × 3 × 3, GeckoLib. A plinth of darker bricks, a round body (a cross of three boxes) with two iron hoops and a spy hole on each side, a stepped shoulder and a hollow chimney neck. The controller is the front middle block at the bottom, with the fire mouth (iron frame, ember bed, an open iron fire door to the east). Animations `idle` (no fire, no glow) and `working` (flames flicker in the mouth, spy holes and chimney throat glow). The Blockbench file is `src/main/mbd2/clay_kiln/clay_kiln.bbmodel`.
  - **Decided:** The chimney smoke is not part of the model but particles: a Photon effect that MBD2 plays in the state `working` (Machine FX, see [Effects](#effects)).
  - **Decided:** The structure is 3 × 3 × 3 of Fire Bricks (`fabcore:fire_bricks`) with the controller at the front middle of the bottom layer; the centre and the top middle block may be anything. It forms on its own, without a catalyst.
  - **Decided:** One recipe type `fabcore:clay_kiln` with two recipes: copper cluster → copper ingot and Unfired Fire Brick → Fire Brick. Its fuel is charcoal only (recipe type `fabcore:clay_kiln_fuel`).
  - **Open:** Durations: first values are 160 ticks for copper, 200 for the Fire Brick and 800 per charcoal. Also whether the Fire Brick recipe in the vanilla furnace stays.
- **Planned:** Stamp Mill (`fabcore:stamp_mill`): the Stamp Mill of the early ore processing (raw ore → chunks, see [Primitive stages](#primitive-stages)). Primitive look like the Crude Blast Furnace and the Wooden Sluice: a wooden frame, a stone trough at the bottom, stamps with iron heads, a wooden cam shaft. 1 block deep, 5 high, 3 to 7 wide; front facing north. As a player standing in front of it sees it (y from the bottom, starting at 0; with the front facing north, the player's left is east):
  ```
  y4  [R][S]..[S][R]   roof
  y3  [K][=]..[=][R]   K = Create rotation input, = cam shaft
  y2  [R][S]..[S][R]   S = stamp
  y1  [R][S]..[S][C]   C = controller
  y0  [R][M]..[M][R]   M = trough (mortar)
  ```
  The outer columns are the frame. The middle column (one stamp) is a repeated aisle of the MBD2 pattern, 1 to 5 times, so the machine has 1 to 5 stamps. The controller is the right frame block at y1 (the west end, with the front facing north). The cam shaft runs along y3 through all stamp columns; it is driven by Create rotation at the left frame block at y3 (the east end), whose axis points away from the machine.
- **Planned:** The Stamp Mill really needs Create rotation (MBD2's Create integration): without rotation it stands still, and it uses stress per stamp. Each stamp processes one recipe at a time, so 5 stamps run 5 recipes in parallel and need 5 times the stress. A stamp puts about 4 su per RPM on the Create network (configurable), so the whole mill puts 4 × RPM × stamps su on it, like a Create machine whose stress grows with speed. The stress applies always while the shaft turns, also when the mill has nothing to do, as with Create machines. It takes at most 64 RPM (`maxRPM` of the kinetic part); MBD2 destroys the Create input when it turns faster.
- **Planned:** Items go in and out through the controller only (its own slots). No other ports.
- **Planned:** The Stamp Mill is animated with GeckoLib, but MBD2's GeckoLib renderer draws one fixed model. So it gets a renderer of its own in Fab Core: one model with the bones `frame_controller`, `stamp` (one stamp column, with cam, stamp and trough) and `frame_input`, and the renderer draws `frame_controller` at the controller, then `stamp` once per stamp column, one block further away from the controller each time, then `frame_input`. The Blockbench file is `src/main/mbd2/stamp_mill/stamp_mill.bbmodel`, generated by the skill's `scripts/examples/stamp_mill.py`. It shows the smallest mill (one stamp), so the frames sit where they belong for one stamp. With the front facing north the controller is x −8…8, the stamps lie towards +x (east), so the model spans x −8…40, y −16…64, z −8…8. The cam shaft lies on the centre line of y3 (y 40, z 0), where a Create shaft attached to `K` turns. Bones that move: `cam` (the cam shaft piece and lobe of a stamp column, turns about x), `stem` (stamp, head and tappet, moves up and down), `shaft_controller` and `shaft_input` (the shaft ends in the frames). The animation `working` is one turn of the cam shaft in 1 s: the lobe lifts the stamp by 5 px and lets it fall; `idle` is empty.
- **Planned:** The stamps do not fall together but one after another, like on a real cam shaft: the cams are spread evenly around the shaft, 360° ÷ stamps apart, so the stamps fall in turn at equal intervals during one turn (with 4 stamps one every quarter turn). The cam shaft turns as fast as the Create rotation it gets, and the stamps follow it, so the mill works faster or slower visibly with the input speed.
- What MBD2 21.1.1.a can do for the Stamp Mill (read in its decompiled code, not yet tried in game):
  - **Repeated aisle:** a multiblock definition has a `layer_axis` (X, Y or Z, default Y) and `aisle_repetitions` (min and max per aisle). With `layer_axis` X each aisle is one column from west to east, so the stamp column can repeat 1 to 5 times. The controller may sit in an aisle after the repeated one; MBD2 then searches for where the structure starts.
  - **Stamp count:** MBD2 does not store how often an aisle matched. After forming, the controller's `MultiblockState.getCache()` holds every matched position, so the width (and from it the stamp count) can be measured. Each MBD2 machine has `customData`, a tag that is saved and synced to the client. `MachineStructureFormedEvent` (NeoForge bus) is posted after forming.
  - **Create rotation in a multiblock:** a Create kinetic machine of MBD2 (`CreateKineticMachineDefinition`) with part settings enabled is an MBD2 part (`MBDPartMachine`), so it can be a block of the pattern. Its rotation handler then belongs to the controller's recipes, and recipes take rotation as input in `STRESS` or `RPM` mode. MBD2 tests exactly this (`CreateRotationPartConditionFixtures`: a controller with a kinetic part next to it).
  - **Parallel recipes:** the controller runs a recipe up to `maxParallel` times at once (the value is applied to 1). The controller's recipe modifiers and every part's `partSettings.recipeModifiers` add to it (additions are summed, multipliers multiplied). The parallel recipe multiplies all its contents, also its rotation input.
  - **Stress on the Create network:** it does not come from the recipe. The kinetic part applies `torque` su per RPM (a setting of its definition, the same for every machine of that kind) as long as it turns. A recipe can replace it while it runs (`torque_override`), but a parallel recipe does not multiply that override, and after each recipe MBD2 sets it back. A recipe's `STRESS` input only checks that speed × torque is large enough. A part whose speed is above its `maxRPM` is destroyed.
  - **Speed on the client:** the kinetic part is a Create `KineticBlockEntity`, whose speed Create syncs to the client. The controller's part positions are synced too (`partPositions`), so the renderer can find the part and read its speed.
  - **Own renderer:** MBD2 renderers are LDLib2 renderers (registry `ldlib2:renderer`, annotation `@LDLRegisterClient`). LDLib2 finds annotated classes in every mod, so a subclass of MBD2's `GeckolibRenderer` in Fab Core would show up in the MBD2 editor as a renderer of its own, with the same fields (model, animation, texture, animations per state). MBD2's `custom_script` renderer is meant for KubeJS scripts and is not used. The render bounding box is a setting of the machine state (`renderingBox`), so it can be set to the largest size.
- **Built:** Fab Core depends on GeckoLib (required, 4.9.6 for NeoForge) and compiles against Create (optional, 6.0.10) for `compat/create`. Both are pinned in the root `gradle.properties` by their Modrinth version ID, because the version numbers on Modrinth are the same for the Fabric and NeoForge builds.
- **Built:** Multiblocks with a repeated column (`multiblock/RepeatedColumns`). Which machines have one is data, `data/<namespace>/repeated_columns/<name>.json`, so a modpack can change it:
  | Field | Meaning |
  |---|---|
  | `machine` | the MBD2 machine ID, e.g. `fabcore:stamp_mill` |
  | `fixed_columns` | columns that are not repeated (the frames), default 2 |
  | `stress_per_rpm_per_column` | Create stress per RPM that each repeated column puts on the network, default 0 (none) |
  | `parallel_per_column` | recipes each repeated column runs at once, default 0 (left to MBD2) |

  When such a machine forms, Fab Core measures the width of the structure across its front and stores width − `fixed_columns` as `fabcore.columns` in the controller's custom data, which MBD2 saves and syncs to the client. `data/fabcore/repeated_columns/stamp_mill.json` gives the Stamp Mill 2 fixed columns, 4 su per RPM per stamp and one recipe per stamp.
- **Built:** Parallel recipes per column. With `parallel_per_column` above 0, Fab Core runs each recipe of the formed machine columns × `parallel_per_column` times at once (as far as inputs and output space reach), after MBD2 has modified it. MBD2 itself only counts parallel recipes from its part blocks, and a proxied plain block is no part, so this lets the repeated column be built from plain blocks. The machine should then have no Max Parallel modifier of its own.
- **Built:** Recipes that count strokes. With `strokes_per_turn` above 0 in the `repeated_columns` JSON, the duration of a recipe of that machine is a number of strokes of one column, not ticks, and the recipe progresses as fast as the Create input turns: at r RPM a column makes r × `strokes_per_turn` strokes per minute. The Stamp Mill has 1 stroke per turn (one cam lobe), so a recipe of 8 strokes takes 8 s at 60 RPM and 16 s at 30 RPM; without rotation it stands still. Fab Core turns the duration into progress units of 1/12000 turn when MBD2 has modified the recipe, and adds RPM × 10 units per tick while it works. **Open:** EMI and the recipe editor still show the duration as ticks.
- **Built:** Labels in the machine UI of such a machine: a label with the ID `fabcore:parallel` shows how many recipes the formed machine runs at once at most (translation `fabcore.machine.parallel`, "Parallel: %s"), one with the ID `fabcore:columns` the number of repeated columns (`fabcore.machine.columns`, "Columns: %s"). The server sends the values, and they update while the UI is open. It is the maximum, not how many the running recipe really got (fewer when inputs or output space run short).
- **Built:** Create rotation for these machines (`compat/create/KineticColumns`, only loaded with Create). An MBD2 Create kinetic machine that is a part of such a formed machine gets the torque `stress_per_rpm_per_column` × columns, so the whole machine puts that times its RPM on the network, always while it turns. MBD2 resets the torque at the start and end of each recipe, so Fab Core sets it again on every tick of the part and the controller and while a recipe runs; for about one tick after a recipe the part has its definition's own torque. When the part no longer belongs to such a machine, it gets its definition's torque back. The part's speed is stored as `fabcore.rpm` in the controller's custom data.
- **Built:** The renderer "fabcore_repeating_geckolib_model" (`multiblock/client/RepeatingGeckolibRenderer`), a subclass of MBD2's GeckoLib renderer that shows up in the MBD2 editor with all its fields plus four: *Repeated bone* (default `stamp`), *Anchor bone* (`frame_controller`), *Tail bone* (`frame_input`) and *Driven animation*. It draws the repeated bone `fabcore.columns` times, each copy one step further, where the step is the distance from the anchor bone's pivot to the repeated bone's pivot, and moves the tail bone along with the last copy. The driven animation is one turn of the machine: it is not played by time, but by the shaft angle from `fabcore.rpm` (0.3° per tick per RPM, like Create's shafts). Copy i is i ÷ columns of a turn ahead of copy 0, so the stamps fall in turn, 360° ÷ stamps apart. Bones it moves should not also be animated by the machine states.
- **Planned:** The Stamp Mill in MBD2: the stamp column is built from plain blocks with Proxy While Formed; Fab Core gives it one parallel recipe per stamp (`parallel_per_column` 1), so there is no stamp part block and the controller has no Max Parallel modifier. The Create input `K` is an MBD2 Create kinetic machine with part settings (`fabcore:stamp_mill_input`), max 64 RPM, which the player crafts and builds in: a proxied plain block cannot take Create rotation. Its recipe input is rotation in `RPM` mode, because Fab Core sets the torque and a `STRESS` input would be checked against MBD2's own value. Set up in the editor of the playground instance by the user.
- **Open:** Which blocks the frame, trough, roof and stamp column are built from, and whether the Stamp Mill model is placed and turned right in game (GeckoLib's x is not yet checked against MBD2's placement).
- **Open:** For the Stamp Mill: the recipes (which raw ores give which chunks, and how long they take).
- **Decided:** The Stamp Mill works as fast as its Create input turns: a recipe takes a number of stamp strokes, not a fixed time.
- **Open:** The crafting recipes for the blocks the player builds into the Stamp Mill: the controller and the Create input (`fabcore:stamp_mill_input`). **Open:** whether the player places a Create shaft at `K` instead, which Fab Core swaps for the input block when the mill forms.

- **Built:** In the repository, everything that belongs to one machine or recipe type is in one folder, `src/main/mbd2/<name>/`: the Blockbench file, the exported model, the textures, the definition and its predicates. Minecraft and MBD2 expect these files in fixed places, so the build (`Mbd2Layout` in `build-logic`, task `mbd2Assets`) puts each file there by its kind; the folder name only matters for the textures. Paths below are those in the jar, below `assets/fabcore/`.
  | File in the folder | Place in the jar |
  |---|---|
  | `*.bbmodel` | left out |
  | `*.json` (model) | `models/block/multiblock/<file>` |
  | `*.png`, `*.png.mcmeta` | `textures/block/multiblock/<folder>/<file>` |
  | `*.rt`, `*.mb`, `*.sm` | `mbd2/recipe_type/`, `mbd2/multiblock/`, `mbd2/machine/` |
  | `*.<kind>.nbt` | `mbd2/<kind>/<file>`, for example `mbd2/predicate/` |

  Two folders may hold the same file (for example a predicate both use) if the copies are equal; different files for the same place stop the build.
- **Built:** Each multiblock controller has its own static block model, so the controller block (placed, before the structure forms) and its item show which machine it is: `fabcore:block/multiblock/<name>_controller`, made by the skill's `scripts/examples/controller_models.py` into `src/main/mbd2/<name>/` (`<name>_controller.bbmodel`, `.json`, `.png`). It is the renderer of the root state of the `.mb` (type `json_model`). Not the formed model made smaller, but one feature that names the machine on the front.
- **Built:** The names of the machines and of their recipe types (`block.fabcore.<name>`, `recipe_type.fabcore.<name>`, shown by EMI) are in Fab Core's language file, not in the instance's KubeJS assets. The machine UI's title shows the machine's name (`block.fabcore.<name>`).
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

## Guide book

- **Decided:** Fab Core has a GuideME guide book (`fabcore:guide`) that explains every multiblock machine: one page per machine with what it does and how the real process works, the structure to build in 3D, the formed machine in 3D, its inputs and outputs and its default recipes; an overview page per stage and a start page.
- **Built:** GuideME is optional (`compat/guideme/GuideBook`, `compileOnly` plus `localRuntime`). The book is crafted from a book and a Fire Brick (`data/fabcore/recipe/guide.json`, only with GuideME) and is in the creative tab. Its pages are in `assets/fabcore/guides/fabcore/guide/`: `index.md`, `stage-<n>.md`, `machines/<name>.md`.
- **Built:** The 3D scenes are generated from the machine definitions by the skill's `scripts/examples/guide_scenes.py` into `machines/scenes/`: `<name>_structure.snbt` (the blocks to build, from the `.mb` pattern, the first block state each predicate allows) and `<name>_formed.snbt` (the formed machine in the state `working`, `managed: {isFormed: 1b, machineState: "working"}`). From stage 4 on, where there is no formed model, it is the whole structure with the casings in their state `formed=true`, so they connect as in the game, and the formed texts on the pages say so. For the primitive machines it is the controller alone, so that MBD2 draws the formed model with its working animation; GuideME frames a scene around its visible blocks and entities, so such a scene gets two invisible `minecraft:marker` entities in opposite corners of the structure. **Open:** in the playground instance the primitive machines have no formed renderer set up yet, so their formed scenes show only the controller. The script also puts the scenes into the pages where they have the lines `<!-- structure scene -->` and `<!-- formed scene -->`. Run it again after a structure changes.
- **Open (found while writing the guide):** gaps in the chain with the current default recipes. Nothing makes copper or iron clusters (`ftbmaterials:copper_cluster`, `iron_cluster`), which the Clay Kiln, Smelting Pit and Edge Runner Mill need; the Wooden Sluice's recipe is raw iron → iron chunk (like the Stamp Mill), not chunks → clusters as planned, and it runs on its own, not by hand. Nothing grinds coal coke into `ftbmaterials:coal_coke_dust` for the Sinter Plant. Nothing makes argon (Mekanism has none; the Air Separator is not built) or Compressed Air (the Bellows Bank is not built). No Fab Core machine makes iron or steel rods for the casings. Aluminium plates come only from the Rolling Mill, which needs Aluminium Casing. The Stamp Mill's recipe has 100 strokes (100 s at 60 RPM), probably meant as ticks. The instance still has test definitions (`new.rt`, `test-furnace`, `test_multiblock`).
- **Open:** The pages list the default recipes as text; a modpack that changes recipes has to change the pages too. GuideME cannot show MBD2 recipes itself.

## Effects

- **Decided:** Particle effects of machines (smoke, sparks) are Photon effects, played by MBD2's Machine FX per machine state. So Photon is part of the modpack.
- A Photon effect is a resource, `assets/<namespace>/fx/<path>.fx` (compressed NBT), referred to as `<namespace>:<path>` (read in Photon 2.2.13, `FXHelper`). No code of ours is needed.
- Photon 2.2.13 no longer embeds textures in an `.fx` file. In the instance, effects go into `kubejs/assets/<namespace>/fx/` like the models; in Fab Core into its resources.
- **Open:** Proposal: effects of Fab Core are named `fabcore:<machine>_<effect>`, for example `fabcore:clay_kiln_smoke`.
- **Open:** Whether Photon becomes a required dependency of Fab Core or stays a mod of the modpack only. MBD2 plays the effects only if Photon is installed.

## Sounds

- **Built:** Fab Core registers a sound event for every entry of its `assets/fabcore/sounds.json` (`sound/ModSounds`), so a new sound needs no code: an entry in `sounds.json` and the `.ogg` under `assets/fabcore/sounds/`. A registered sound event is needed because Multiblocked2 looks machine sounds up in the registry and stays silent otherwise. So sounds go into Fab Core right away (`src/main/resources/assets/fabcore/`), not into the instance's KubeJS assets, and need a deploy.
- **Open** (my proposal, used for the first sound, not yet confirmed): sounds are mono `.ogg` files (stereo sounds do not fade with distance), loudness about −20 dB, machine loops cut so their end runs into their start. Machine sounds are named `machine.<machine>`, with a subtitle `subtitles.fabcore.machine.<machine>`.
- **Built:** `machine.wooden_sluice`, the working sound of the Wooden Sluice.
- **Open:** Machine sounds of MBD2 are silent in game: MBD2 21.1.1.a with LDLib2 2.2.51 starts on the client the sound of the state the machine has just left, which stops at once (details in the skill `new-multiblock`). The user decided to leave it for now: no fix in Fab Core, the sound stays set in the Wooden Sluice's `working` state. Check newer MBD2 versions.

## Recipe dump

- **Built:** The recipe export of the former RecipeDump mod is part of Fab Core (`compat/emi/recipedump`), so the playground instance needs no extra mod. With EMI installed (optional), the client command `/recipedump` exports every recipe EMI knows, with rendered icons: `animated`, `static` (no animation, much faster), `noicons`, `stats` (counts items and recipes), `clear` (deletes all dumps and icons in `recipe-dumps/`) and `clear old` (only the dated dumps). The format (version 3) is unchanged; `meta.exporter` is now `fabcore` with Fab Core's version.
- **Built:** The wiki shows the dump in its Recipe Viewer (`/recipes`, the former minecraft-recipe-visualizer) and uses it for **Made by** and **Used in** of the item pages. `npm run import-recipes` in `apps/wiki` copies it from the playground instance.
- **Open:** The dump is not in version control (about 8 MB plus 60 MB of icons); each machine that builds the wiki imports its own. Whether a smaller, committed dump is wanted for a published wiki.
- **Open:** The import keeps the recipes around the wiki's mods (what makes or uses their items, and what makes their ingredients, down to raw materials), not the whole modpack. `--all` takes everything.
- **Open:** The item pages skip the dump's recipe categories of the mods themselves and of Multiblocked2, because the data files and the machine pages say more (time, power, genes). Whether EMI's view of the machines should replace the `## Recipes` tables once the dump has them.
- **Open:** The old RecipeDump jar is still in the Viewer instance; with Fab Core in the same instance both would register `/recipedump`.
