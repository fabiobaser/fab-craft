# Stages

The modpack's technology follows a plan by material in seven stages, each opened by a gate multiblock ([whiteboard](https://claude.ai/artifact/UptyqP9GzkRGdsZogKu8Fa)): 1 Stone & Copper (Clay Kiln), 2 Bronze (Foundry), 3 Iron (Hammer Mill), 4 Steel, steam (Bessemer Converter, then the first phase of the [Orbital Anchor](orbital-anchor.md)), 5 Aluminium, electricity (Electrolytic Cell, then its second phase), 6 Titanium (Vacuum Remelter, then its third), 7 Composites & Chips (its last phase, the end of the modpack). There is no stage 8.

## All stages

- Metals and their forms come from FTB Materials; Fab Core adds only what it lacks. Liquids are NeoForge fluids of Fab Core, gases are Mekanism chemicals (Mekanism's own where they exist). Compressed Air is a fluid.
- Each machine makes one form, so that no recipes compete for one input (MBD2 runs the first match): Steam Hammer plates, Extrusion Press rods and profiles, Rolling Mill wire and faster plates. The Extrusion Press also makes gears and blades, but only with a mould in it, and then nothing else.
- **Better machines also make what the machines before them make** (Fabio, 2026-12-28), so that nobody needs slow machines of an early stage in the endgame. Which machine takes over what was approved by Fabio on 2026-12-28; it is on the pages of Calciner, Ball Mill, Extrusion Press, Rolling Mill, Arc Furnace and Autoclave. The speed beyond that comes from the [Overclocking Hatch](hatches.md).
  - The Calciner makes coke without tar and Carbon Black, so that the Coking Oven stays useful.
  - **Open (Claude's choice, not yet played):** times and power of these recipes; that the Autoclave needs no steam.
- **Bulk machines run up to 8 recipes at once** (approved by Fabio on 2026-12-29), from the first stage on and without a block for it, so that nobody has to build the same machine many times. Ingredients, fuel, steam and power grow with the number; with less of them fewer run. The Assembler and the chip machines stay at one and get faster by overclocking only, the Stamp Mill keeps its stamps. Overclocking multiplies on top. There are no mega machines for now. The number is data for each machine (`repeated_columns/<machine>.json`).
  - **Open (Claude's choice, not yet played):** rotation does not grow with the number, neither speed nor stress; the Blowing Engine counts as a bulk machine, the Siemens Reactor as a chip machine.
- Machines may be as large as they need, and larger than first planned if that makes their shape more distinctive.

## Primitive stages (1–3)

- They are meant to be laborious. Raw ore → chunk (Stamp Mill) → cluster (Sluice) → furnace. Dirty dust and dust belong to the later ore processing, which yields more ([ore-routes](ore-routes.md#ore-multiplication)).
- The Clay Kiln has clay bricks of its own, tan and not red. Fire Bricks get no stairs, slab or wall.
- Primitive look (stone, wood, bricks, more iron in stage 3), GeckoLib models with `idle` and `working`. The furnaces burn charcoal, coal and coal coke.
- Stage 2 machines are built of **copper**-bound planks, because bronze exists only after the Foundry. Bronze-bound planks are for stage 3.
- Moulds do not wear out. No electricity and no Mekanism chemicals before stage 4.
- Compressed Air is an optional boost for Smelting Pit, Crucible Furnace and Bloomery; they also work without.
- **Planned:** the support machines Charcoal Pit, Bellows Bank (makes Compressed Air early) and Waterwheel Array.
- **Open:** whether the furnaces of stages 2–3 also take air from the Blowing Engine (they would, it is the same fluid); whether MBD2 falls back to the plain recipe without air (not seen in game).

## The steam stage (4)

- No machine of stage 4 needs electricity: they run on `mekanism:steam`, Compressed Air or their own heat. The core is Boiler → Blowing Engine (makes the Compressed Air) → Bessemer Converter. The Converter has only the air recipe, no oxygen variant.
- The Boiler makes its steam live and not in batches, only while fuel burns. It exists because nothing else in the modpack makes `mekanism:steam` early enough. The smallest one runs a basic line.
- The Boiler is 5 × 5 blocks wide and deep, at least 5 high, with a middle layer that repeats 1 to 4 times: 20 mB of steam per tick for each middle layer, so at most 80 mB/t, exactly two Jumbo Dynamos. Fuel use grows with the steam made. The inside is hollow (Claude's choice, MBD2 cannot tell the top from another middle layer otherwise).
- **Jumbo Dynamo** (`fabcore:jumbo_dynamo`), named after Edison's Jumbo steam dynamo: the way to electricity before MDG. 40 mB/t steam → 1,024 FE/t, less steam gives less power. The condenser is part of it: all of the steam comes back as water, for a closed loop with the Boiler (100 %, decided). Without a return line it keeps running and the water is lost (Claude's choice). Its controller needs no Insulated Copper Wire, because the Cable Coater needs power. Boiler and Jumbo run in game tests; not yet seen in the playground.
- Coal and coke burn in the furnaces of stages 1–3 too (user's wish): coal like charcoal (40 s), coke twice as long, the values are Claude's.
- Steam need not be worth the same FE everywhere, and Mekanism's Fission Reactor may outscale the Jumbo. The Jumbo must stay below about 33 FE per mB of steam: that is what Mekanism's Resistive Heater and Thermoelectric Boiler use to make it, and more would be free energy.
- There is no electric steam machine of our own: Resistive Heater and Thermoelectric Boiler do that.
- The Blast Furnace replaced the Crude Blast Furnace.
- Iron rods are crafted by hand (2 ingots → 2 rods), half the yield of the Extrusion Press, because the Riveted Iron Casing needs them before stage 5.
- **Planned (values Open):**
  - **Steam Engine:** steam → Create rotation (about 5 mB/t at full load) for the machines of stages 1–3 and Create. The user confirmed that MBD2 can output SU; how is still to be found.
  - **Hot Blast Stove:** a brick tower heated with blast furnace gas turns Compressed Air into hot blast (a fluid); the Blast Furnace needs less coke with it and gives off blast furnace gas (Mekanism chemical).
  - **Puddling Furnace:** pig iron → wrought iron, a new material. **Open:** what needs it.
  - **Rod Mill:** iron rods at a better yield than by hand. **Open:** whether the hand recipe stays, and how it differs from the Extrusion Press.
  - **Machine Shop:** lathes on a steam-driven line shaft. 2 steel plates → steel gear; Gearbox and Iron Bolts at twice the hand yield. The Steel Casing stays at plates and rods.
  - **By-products of the Coking Oven:** coke oven gas (Mekanism chemical), fuel for the Boiler and the Hot Blast Stove, so the Boiler gets a gas port. Coal tar (built) → pitch; pitch + coal coke dust → **carbon anode**, which replaces the graphite ingot in the Electrolytic Cell.
  - **Hoffmann Kiln:** fires Fire Bricks and Refractory Bricks in batches of 8 with solid fuel at about twice the hand yield (5 fire bricks + 4 quicklime → 8 refractory bricks). The hand recipes stay.
- **Left out on purpose:** Boiler House, a Surface Condenser of its own (it is part of the Jumbo Dynamo), steam stamp battery (would take the yield from the later ore processing), steam pump, steam saw mill.
- **Open (ideas):** Wire Drawing Bench, Cement Kiln, a fluid fuel port for the Boiler.

## Stages 5–7

- Every machine from stage 5 on runs on electricity (FE port). The first of it comes from the Jumbo Dynamo of the steam stage, then from MDG (see [quests.md](quests.md#power)).
- **The use of power grows with the stages**, so that the diesel generators are needed. No machine that is needed for a generator may need more than the power before it gives. The values are in the machine scripts of the skill `new-multiblock`; `power_use.py` writes them into an instance.
- **Open (Claude's choice, not yet played):** stage 6 takes 8 times and stage 7 32 times the first values, stage 5 stays. A recipe with materials of a later stage takes that stage's power, also in an older machine; such a machine stores only a second of it, so that it does not swallow the early power. With too little power a machine only gets slower: MBD2's loss of progress is off for all machines that take FE, so nobody is locked out.
- Look: stage 4 heavy riveted iron, stages 5–7 industrial in the style of MDG. Each stage has its own casing (Riveted Iron, Steel, Aluminium, Titanium), plus Refractory Bricks for hot furnaces. Steel, Aluminium and Titanium Casings come out one per recipe, Riveted Iron four, so that big machines are dear but the start is not slow. Casings are grey and differ by surface, not by colour. In a formed machine only the outer edge of the casing area keeps the frame, and each block keeps its motif so that the size still shows ([mockup](../design/casings/README.md)).
- The Arc Furnace is in stage 6, not 7, so that stage 6 gets the Electronic Circuit.
- The **Air Separator** makes argon and oxygen from Compressed Air (Fabio asked for a source of argon). It is in stage 6 and its controller needs no titanium, because the Kroll Reactor needs argon for the first titanium. One Air Separator keeps one Kroll Reactor running (Claude's choice).
- Graphite is baked from Coal Coke Dust in the Calciner, because the Electrolytic Cell needs it in its controller and as anode. So this recipe must never need anything that comes after the cell.
- Cleanroom is left out for now.
- **Open:** the magnesium loop: the Leaching Plant makes the first magnesium chloride, the Kroll Reactor gives it back, the Electrolytic Cell splits it into magnesium and chlorine.
- **Open:** the energy of a recipe is not drawn on its recipe page.

## Expeditions and magic

Concept with bosses, items and shortcuts: [artifact](https://claude.ai/artifact/JBae6Fbkavq8Ya3Pjv3Bga).

- Fighting and exploring are required to progress, and the player has to gear up for them. Before, nothing made anyone leave the factory (Fabio, 2026-12-26).
- Five required gates: the Bessemer Converter and each of the four phases of the Orbital Anchor need something from outside the factory (Fabio, 2026-12-26).
- Of the magic mods, Botania, Malum, Thaumaturge and Neo Vitae lead to the gates. Ars Nouveau does not and stays optional, because it has too few items that make sense for it (Fabio, 2026-12-26).
- What they take from outside (Claude's proposal, accepted by Fabio on 2026-12-26), one of each:

| Gate | From outside |
|---|---|
| Bessemer Converter | Breeze Rod, in the place of the Pressure Gauge |
| Signal | trophy of the Naga or the Twilight Lich |
| Anchor Field | trophy of the Hydra, the Ur-Ghast or the Snow Queen |
| Orbit Correction | Monstrous Horn, Ignitium Ingot, Sandstorm in a Bottle or Cursium Ingot (Cataclysm) |
| Landing | Crypt Sigil, Watcher's Eye or Sovereign's Sigil (Remnants, Eclipsed Realm) |

- Every phase takes a milestone of each of the four magic mods, deeper into the mod from phase to phase, instead of one mod per phase (Fabio's idea, 2026-12-31; Claude's table, accepted by Fabio). So all four mods are required almost to their end, and players can share them out:

| Phase | Malum | Botania | Thaumaturge | Neo Vitae |
|---|---|---|---|---|
| Signal | Soulstained Steel | Rune of Mana | Thaumium | Discipulus Orb |
| Anchor Field | Cthonic Gold | Terrasteel | Boots of the Traveller | Veneficus Orb |
| Orbit Correction | Malignant Lead | Dragonstone | Void Metal | Magus Orb |
| Landing | Malignant Pewter | Gaia Spirit Ingot | Primordial Pearl | Dominus Orb |

- The Dominus Orb and not the Divinus Orb, the real end of Neo Vitae, because the Landing already asks for the Soul of Dimensions.
- Mystical Agriculture and Productive Bees no longer make breeze rods, terrasteel and demonite (`expeditions.js`). The loot bags hold none of the milestones and no Gaia Spirits or demonite (`GATE_ITEMS` in `loot_bags/bags.py`). The mods' own loot stays, such as the very rare Primordial Pearl in Thaumaturge's loot bags.
- The gates are in the modpack, not in Fab Core, which runs without these mods: an unknown item in the Anchor's settings stops the Anchor. `kubejs/data/fabcore/orbital_anchor/settings.json` is a **copy** of Fab Core's file with more deliveries per phase, so a change of the numbers there has to be made in both.
- The trophy quests have an advancement task (`fabcraft:expedition/phase_1` to `4`), because an item task cannot ask for one of several items. The magic quests are linked from their own chapters. The quest Breeze Rod depends on a full set of armor.
- Old worlds: finished phases and built controllers stay valid. A phase that is under way asks for the new parts and keeps its charge.
- Checked on a dedicated server with the mods of the pack: recipe, removed recipes, deliveries, advancements and quests load.
- Bosses need more reasons than one trophy each (the user, 2026-12-29). Agreed: upgrades that take boss materials, an optional chapter "The Hunt", and no further required trophies. The last talisman (below) needs pieces of most bosses all the same:
  - Overclocking Hatch: Carminite. High-Current Energy Input Hatch: Fiery Ingot. Deep Scanner: one of the four Cataclysm items. Phase 3 of the Anchor practically needs the High-Current Hatch, so the Hydra or the Ur-Ghast is needed even if the Snow Queen gave the second trophy. Mystical Agriculture no longer makes fiery ingots and knightmetal (`expeditions.js`).
  - The Hunt (`the_hunt.json`): the bosses of the Twilight Forest and Cataclysm, Wither and Ender Dragon. Item tasks, so that players of a server can pass a trophy round.
- The last talisman of Fargo's Talismans, the Soul of Dimensions, is required (the user, 2026-12-29). Claude's choices, **Open**: the phase Landing asks for it, because it needs all of the pack and gives creative flight; the Anchor only looks at it (`"keep": true` in the settings) and one is enough for each Anchor. What it takes is in [quests.md](quests.md#fargos-talismans).
- Claude's choice, **Open**: bosses drop 8 to 12 Abominable Energy (`BOSS_ENERGY` in `loot_bags/bags.py`). Otherwise the 138 for the last talisman are 46 chests of the mod's dungeon, with three in each. Wither, Warden and dragon get nothing on top of the 1 to 4 that the mod itself lets them drop, because they can be farmed.
- **Open:** no boss has been seen or fought in the modpack yet, so whether the gear of each stage is enough is a guess.
- Chests of the structures hold iron parts of Forgeweave and diamonds instead of finished iron and diamond gear, because gear comes from Forgeweave (`structure_loot.js`, with a switch). Claude's choice, **Open**: the user has not answered yet. Golden, leather and chainmail gear, bows and crossbows stay.

## Rubber

- The modpack's first rubber comes from the Rubber Dandelion of Fab Crops ([its design](../../../fab-crops/docs/DESIGN.md#fab-core-integration)); this ties the two mods together. All rubber items, Latex included, are in Fab Core, which does not depend on Fab Crops.
- Chain: Coagulation Vat (2, no energy, acid or smoke) → Rubber Mixing Mill and Vulcanizer (4, steam only) → Cable Coater (5). The Polymerization Reactor (6) adds synthetic Raw Rubber late, so the crop stays needed for long; it still goes through mill and vulcanizer.
- Only Raw Rubber is in `c:rubbers`. The Rubber crop of Mystical Agriculture so replaces only the first step.
- Needed for: seals of the steam machines (Raw Rubber), insulated wire in the electric controllers, Create belts.
- Carbon Black comes from the Coking Oven, for now as a 25 % by-product; **Planned:** from its tar or gas.
- Sulfur comes from the ore of FTB Materials, by hand and later in the Jaw Crusher; later also from MDG's desulfurization. **Open:** whether that ore generates; the user leaves it until the whole world generation is checked.
