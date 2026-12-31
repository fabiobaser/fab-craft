# Ore routes of the unified metals

The modpack removed the shortcut recipes of the metals FTB Materials unifies (`modpack/overrides/kubejs/server_scripts/unification.js`), so a metal without a Fab Core machine has no route until one exists (decided). Since 2026-12-30 this holds for iron, copper and gold too (`metal_shortcuts.js`).

Ores in the world: Mekanism tin, osmium, lead, uranium, fluorite; Create zinc; MDG platinum; bauxite from the modpack. FTB Materials generates none of its own.

## Decided

- Mystical Agriculture essences and Productive Bees combs of metals give only raw ore, never ingots, and only in the Flotation Cell (Fabio, 2026-12-29), so the veins are the way to metal until about stage 6; aluminium gives bauxite ore, alloys the raw materials of their metals. Essences keep their amounts, combs the average of the centrifuge, which now gives only wax. Coal, redstone, gems and the metals of magic mods and tools stay free. `modpack/overrides/kubejs/server_scripts/bees_and_essences.js`, amounts **Open** until played.
- FTB Materials changes the result of Mystical Agriculture's essence recipes to an item, which Cucumber's `cucumber:shaped_tag` cannot read, so eight of them did not load. Sulfur, niter, graphite, ruby, sapphire and apatite have a recipe of the modpack now. **Open:** silicon and lumium essence have no use: silicon would skip the way to stage 6, lumium is a metal.
- The same happened to Thaumaturge's quartz nugget: its crystal and elemental tool recipes take FTB Materials' nugget, which nothing made. Nether quartz gives that one now (`unification.js`).
- Create's route is closed: no crushed ores of the unified metals, neither made nor used, crushed iron, copper and gold included. Washing gravel or sand and crushing tuff or coloured stones give no metal either (Claude's choice). Fab Core machines take no crushed ores.
- Bauxite comes from ore in every Overworld biome (`modpack/overrides/kubejs/data/fabcraft/`, values **Open**). MDG's aluminium ore is off, so there is no raw aluminium without a use.
- Raw metals run through machines, not through the furnace (Fabio), and through machines that exist: no Reverberatory Furnace and no Zinc Retort. Lead smelts in the Roasting Kiln (roast and reaction), zinc in the Clay Kiln (closed retorts), osmium is sintered in the Sinter Plant, uranium goes through yellowcake into the Kroll Reactor. Recipes in the wiki, amounts and times **Open** until played.
- One ingot per raw ore in the first routes; later machines give more, see [Ore multiplication](#ore-multiplication).
- Uranium needs no argon (Ames process).
- Silver, nickel, antimony, tungsten and iridium have no ore in the world, only essences, bees and meteors. The Arc Furnace smelts them in one step; nothing important needs them. Raw aluminium becomes bauxite dust. Fluorite needs no route.
- Raw titanium does not smelt either: it goes into the Slag Furnace and through the Kroll process.

## Ore multiplication

- **Decided (Fabio):** several ways, counted per raw ore: 1:1 at the start, then 1:2, and 1:5 at the end. By-products are wanted, gems too. The forms of FTB Materials (dirty dust, dust, clump, shard, crystal) are the items in between; no new machines.
- For iron, copper, gold, tin, zinc, lead, osmium and uranium. Platinum (8 raw ore per ingot), titanium and aluminium stay out.
- Built in 0.34.0, recipes in the wiki (`lines/ore_multiplication.md`) and in `ore_chain.py` of the skill `new-multiblock`:
  - 1:2 from stage 5: chunk → 2 dirty dust (Ball Mill) → dust (Washing Trommel) → the metal's furnace. The Flotation Cell (stage 6) makes clumps instead of dust, with by-products.
  - 1:5 from stage 7: 2 clumps → 5 shards (Pressure Leach Vessel) → crystals (Leaching Plant) → ingots (Electrolytic Cell).
- Shards are made only of clumps, never of dust: other mods grind ingots to dust, which would be a loop.
- Epoxy Resin in the Leaching Plant is what ties 1:5 to stage 7 (Claude's choice).
- **Decided (Fabio approved the proposal):** Mekanism's ore processing of these metals is removed. Neo Vitae gives 1.5 per ore or raw ore, and has no way for aluminium, platinum, titanium and uranium. `modpack/overrides/kubejs/server_scripts/ore_processing.js`.
- **Decided (Fabio, 2026-12-30):** iron, copper and gold do not smelt in a furnace either. Only raw iron still does, to a single nugget: the Stamp Mill needs shafts and so Andesite Alloy. An ingot this way costs 9 raw iron.
- Claude's choices with it, **Open** until played: gold gets the way of copper (Stamp Mill → Wooden Sluice → Clay Kiln, one ingot per raw gold), as pack recipes, because the magic mods need gold before stage 5. Neo Vitae's dusts melt like the washed ores, those of nickel, silver, antimony, tungsten and iridium in the Arc Furnace. Thaumaturge's clusters keep their two ingots, but in the Clay Kiln, iron in the Roasting Kiln. Malum's nodes and the metal berries of the Twilight Forest still smelt.
- Ruby, sapphire and apatite exist as items but no recipe needs them, so they are no by-products (Claude's choice). Diamond, emerald, lapis, quartz, fluorite and sulfur are.
- **Decided (Fabio):** iron keeps its 0.75 ingots more in every way from stage 4 on, from the fines of the Jaw Crusher. The Ball Mill also takes raw ore directly, at the same 1:2; iron that skips the Jaw Crusher this way gives no fines.
- The Arc Furnace melts the washed ore of every metal but uranium, osmium included.
- **Open:** all amounts, times, power and chances until played; a use for silver, nickel, tungsten and iridium.

## Platinum

- A complex route in ten steps, after the real one, ready at the end of stage 6. Its only use is the Quantum Wafer. **Decided:** 8 raw platinum per ingot; single amounts may change as long as that stays.
- Four new machines of stage 6: Flotation Cell, **Matte Smelter** (not a general electric blast furnace, which would overlap with Arc and Slag Furnace; may smelt other mattes later), **Peirce-Smith Converter** (the Bessemer Converter stays the gate of stage 4 and makes only steel), **Pressure Leach Vessel** (the name Autoclave is taken). Step 8 stays in the Leaching Plant, no Precipitation Tank. Looks: [design/platinum-machines](../design/platinum-machines/README.md).
- All ten steps are built (recipes in the wiki), and the way back of the Copper Sulfate in the Electrolytic Cell. Amounts and times **Open** until played. Frother and Ammonium Chloride both come from Coal Tar in the Leaching Plant, the gas decides which: there is no coke oven gas yet, and the gas liquor in the tar holds the same ammonia (Claude's choice).
- Raw platinum has no furnace recipe, or the line would be pointless.
- Step 6 gives back only copper, no nickel. Step 7 gives a chance of osmium as a bonus for Mekanism, no iridium.
- **Planned:** MDG's power cables (all metals and sizes) leave the modpack; power goes through Mekanism's cables. KubeJS removes their recipes and hides them in EMI. **Open:** whether another MDG recipe takes a cable.
- **Open:** whether the round parts of the machines become GeckoLib models.
- Not yet formed in game.
