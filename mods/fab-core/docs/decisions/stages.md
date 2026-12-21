# Stages

The modpack's technology follows a plan by material in seven stages, each opened by a gate multiblock ([whiteboard](https://claude.ai/artifact/UptyqP9GzkRGdsZogKu8Fa)): 1 Stone & Copper (Clay Kiln), 2 Bronze (Foundry), 3 Iron (Hammer Mill), 4 Steel, steam (Bessemer Converter), 5 Aluminium, electricity (Electrolytic Cell), 6 Titanium (Vacuum Remelter), 7 Composites & Chips (no gate). There is no stage 8.

## All stages

- Metals and their forms come from FTB Materials; Fab Core adds only what it lacks. Liquids are NeoForge fluids of Fab Core, gases are Mekanism chemicals (Mekanism's own where they exist). Compressed Air is a fluid.
- Each machine makes one form, so that no recipes compete for one input (MBD2 runs the first match): Steam Hammer plates, Extrusion Press rods and profiles, Rolling Mill wire and faster plates.
- Machines may be as large as they need, and larger than first planned if that makes their shape more distinctive.

## Primitive stages (1–3)

- They are meant to be laborious. Raw ore → chunk (Stamp Mill) → cluster (Sluice) → furnace. Dirty dust and dust are kept for the later ore processing, so that it can yield more.
- The Clay Kiln has clay bricks of its own, tan and not red. Fire Bricks get no stairs, slab or wall.
- Primitive look (stone, wood, bricks, more iron in stage 3), GeckoLib models with `idle` and `working`. Charcoal is the only fuel.
- Stage 2 machines are built of **copper**-bound planks, because bronze exists only after the Foundry. Bronze-bound planks are for stage 3.
- Moulds do not wear out. No electricity and no Mekanism chemicals before stage 4.
- Compressed Air is an optional boost for Smelting Pit, Crucible Furnace and Bloomery; they also work without.
- **Planned:** the support machines Charcoal Pit, Bellows Bank (makes Compressed Air early) and Waterwheel Array.
- **Open:** whether the furnaces of stages 2–3 also take air from the Blowing Engine (they would, it is the same fluid); whether MBD2 falls back to the plain recipe without air (not seen in game).

## The steam stage (4)

- No machine of stage 4 needs electricity: they run on `mekanism:steam`, Compressed Air or their own heat. The core is Boiler → Blowing Engine (makes the Compressed Air) → Bessemer Converter. The Converter has only the air recipe, no oxygen variant.
- The Boiler makes 10 mB of steam per tick, live and not in batches, only while fuel burns. It exists because nothing else in the modpack makes `mekanism:steam` early enough. One Boiler runs a basic line.
- The Blast Furnace replaced the Crude Blast Furnace.
- Iron rods are crafted by hand (2 ingots → 2 rods), half the yield of the Extrusion Press, because the Riveted Iron Casing needs them before stage 5.
- **Planned (values Open):**
  - **Steam Engine:** steam → Create rotation (about 5 mB/t at full load) for the machines of stages 1–3 and Create. The user confirmed that MBD2 can output SU; how is still to be found.
  - **Hot Blast Stove:** a brick tower heated with blast furnace gas turns Compressed Air into hot blast (a fluid); the Blast Furnace needs less coke with it and gives off blast furnace gas (Mekanism chemical).
  - **Puddling Furnace:** pig iron → wrought iron, a new material. **Open:** what needs it.
  - **Rod Mill:** iron rods at a better yield than by hand. **Open:** whether the hand recipe stays, and how it differs from the Extrusion Press.
  - **Jaw Crusher:** coal coke → coal coke dust. Until then nothing makes the dust the Sinter Plant needs.
  - **Machine Shop:** lathes on a steam-driven line shaft. 2 steel plates → steel gear; Gearbox and Iron Bolts at twice the hand yield. The Steel Casing stays at plates and rods.
  - **By-products of the Coking Oven:** coke oven gas (Mekanism chemical), fuel for the Boiler and the Hot Blast Stove, so the Boiler gets a gas port. Coal tar (built) → pitch; pitch + coal coke dust → **carbon anode**, which replaces the graphite ingot in the Electrolytic Cell.
  - **Hoffmann Kiln:** fires Fire Bricks and Refractory Bricks in batches of 8 with solid fuel at about twice the hand yield (5 fire bricks + 4 quicklime → 8 refractory bricks). The hand recipes stay.
- **Left out on purpose:** Boiler House, Surface Condenser and exhaust steam loop, steam stamp battery (would take the yield from the later ore processing), steam pump, steam saw mill, steam turbine for electricity.
- **Open (ideas):** Wire Drawing Bench, Cement Kiln, a fluid fuel port for the Boiler.

## Stages 5–7

- Every machine from stage 5 on runs on electricity (FE port). Fab Core makes no electricity; it comes from MDG (see [quests.md](quests.md#power)). So there is no Dynamo Hall.
- Look: stage 4 heavy riveted iron, stages 5–7 industrial in the style of MDG. Each stage has its own casing (Riveted Iron, Steel, Aluminium, Titanium), plus Refractory Bricks for hot furnaces. Casings are grey and differ by surface, not by colour. In a formed machine only the outer edge of the casing area keeps the frame, and each block keeps its motif so that the size still shows ([mockup](../design/casings/README.md)).
- The Arc Furnace is in stage 6, not 7, so that stage 6 gets the Electronic Circuit.
- Air Separator and Cleanroom are left out for now.
- **Open:** argon (Kroll Reactor, Carbon Oven, Crystal Puller, Sputter Chamber) has no source until the Air Separator exists.
- **Open:** the magnesium loop: the Leaching Plant makes the first magnesium chloride, the Kroll Reactor gives it back, the Electrolytic Cell splits it into magnesium and chlorine.
- **Open:** the energy of a recipe is not drawn on its recipe page.

## Rubber

- The modpack's first rubber comes from the Rubber Dandelion of Fab Crops ([its design](../../../fab-crops/docs/DESIGN.md#fab-core-integration)); this ties the two mods together. All rubber items, Latex included, are in Fab Core, which does not depend on Fab Crops.
- Chain: Coagulation Vat (2, no energy, acid or smoke) → Rubber Mixing Mill and Vulcanizer (4, steam only) → Cable Coater (5). The Polymerization Reactor (6) adds synthetic Raw Rubber late, so the crop stays needed for long; it still goes through mill and vulcanizer.
- Only Raw Rubber is in `c:rubbers`. The Rubber crop of Mystical Agriculture so replaces only the first step.
- Needed for: seals of the steam machines (Raw Rubber), insulated wire in the electric controllers, Create belts.
- Carbon Black comes from the Coking Oven, for now as a 25 % by-product; **Planned:** from its tar or gas.
- Sulfur comes from the ore of FTB Materials, by hand and later in the Jaw Crusher; later also from MDG's desulfurization. **Open:** whether that ore generates; the user leaves it until the whole world generation is checked.
