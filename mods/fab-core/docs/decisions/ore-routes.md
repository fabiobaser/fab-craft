# Ore routes of the unified metals

The modpack removed the shortcut recipes of the metals FTB Materials unifies (`modpack/overrides/kubejs/server_scripts/unification.js`), so a metal without a Fab Core machine has no route until one exists (decided). Gold keeps the vanilla furnace recipe.

Ores in the world: Mekanism tin, osmium, lead, uranium, fluorite; Create zinc; MDG platinum; bauxite from the modpack. FTB Materials generates none of its own.

## Decided

- Mystical Agriculture essences craft only into raw ores, never into ingots, so the ore processing keeps its purpose; aluminium essence gives bauxite ore. Alloy essences give the raw materials of their metals, in two recipes each (amounts **Open**).
- Create's route is closed: no crushed ores of the unified metals, neither made nor used. Crushed iron, copper and gold stay. Fab Core machines take no crushed ores.
- Bauxite comes from ore in every Overworld biome (`modpack/overrides/kubejs/data/fabcraft/`, values **Open**). MDG's aluminium ore is off, so there is no raw aluminium without a use.
- Silver, nickel and the metals without ore get no route for now; nothing needs them. Fluorite needs none.

## Planned (amounts and times Open)

| Material | Why | Route | Stage |
|---|---|---|---|
| Osmium, lead | Mekanism's steel casing and basic circuit, before stage 5 | Jaw Crusher: raw → chunk (steam); new **Reverberatory Furnace** (coke-fired, Compressed Air, no electricity): chunk + coal coke + quicklime → ingot + slag. A machine of its own, not recipes of the Blast Furnace | 4 |
| Raw tin | more tin than from gravel | Stamp Mill: raw tin → tin chunk | 2 |
| Zinc | Create brass for MDG | Stamp Mill → Jig Table → new **Zinc Retort** (charcoal) → ingot | 3 |
| Uranium | Mekanism fission | Leaching Plant: raw uranium + sulfuric acid → yellowcake; Kroll Reactor reduces it with magnesium | 6 |
| Bauxite | Ball Mill | Jaw Crusher: bauxite ore → bauxite dust | 4 |

## Platinum

- A complex route in ten steps, after the real one, ready at the end of stage 6. Its only use is the Quantum Wafer. **Decided:** 8 raw platinum per ingot; single amounts may change as long as that stays.
- Four new machines of stage 6: Flotation Cell, **Matte Smelter** (not a general electric blast furnace, which would overlap with Arc and Slag Furnace; may smelt other mattes later), **Peirce-Smith Converter** (the Bessemer Converter stays the gate of stage 4 and makes only steel), **Pressure Leach Vessel** (the name Autoclave is taken). Step 8 stays in the Leaching Plant, no Precipitation Tank. Looks: [design/platinum-machines](../design/platinum-machines/README.md).
- All ten steps are built (recipes in the wiki), and the way back of the Copper Sulfate in the Electrolytic Cell. Amounts and times **Open** until played. Frother and Ammonium Chloride both come from Coal Tar in the Leaching Plant, the gas decides which: there is no coke oven gas yet, and the gas liquor in the tar holds the same ammonia (Claude's choice).
- Raw platinum has no furnace recipe, or the line would be pointless.
- Step 6 gives back only copper, no nickel. Step 7 gives a chance of osmium as a bonus for Mekanism, no iridium.
- **Planned:** MDG's power cables (all metals and sizes) leave the modpack; power goes through Mekanism's cables. KubeJS removes their recipes and hides them in EMI. **Open:** whether another MDG recipe takes a cable.
- **Open:** whether the round parts of the machines become GeckoLib models.
- Not yet formed in game.
