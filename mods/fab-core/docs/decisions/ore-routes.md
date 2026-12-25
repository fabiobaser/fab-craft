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
- Steps 3 to 6 are built (recipes in the wiki), and Frother and Ammonium Chloride. Both come from Coal Tar in the Leaching Plant, the gas decides which. Ammonium Chloride was planned from coke oven gas in the Chlorinator; the gas does not exist yet, and the gas liquor in the tar holds the same ammonia (Claude's choice, amounts **Open**). **Planned**, amounts are proposals:

  | Step | Machine | Recipe |
  |---|---|---|
  | 1 | Jaw Crusher | raw platinum + 50 mB steam → platinum chunk, 100 ticks |
  | 2 | Ball Mill | platinum chunk + 250 mB water → 2 platinum dirty dust, 160 ticks, 96 FE |
  | 7 | Chlorinator | PGM Residue + 200 mB hydrogen chloride + 200 mB chlorine → 250 mB Chloroplatinic Acid + 10 % osmium chunk, 300 ticks, 256 FE |
  | 8 | Leaching Plant | 250 mB Chloroplatinic Acid + Ammonium Chloride → Platinum Salt, 200 ticks, 96 FE |
  | 9 | Calciner | Platinum Salt → Platinum Sponge + 100 mB chlorine (back to step 7), 200 ticks, 128 FE |
  | 10 | Vacuum Remelter | 2 Platinum Sponge → platinum ingot, 300 ticks, 512 FE |
  | after 6 | Electrolytic Cell | 1000 mB Copper Sulfate → copper ingot + 250 mB sulfuric acid, 200 ticks, 256 FE |

- Step 6 gives back only copper, no nickel. Step 7 gives a chance of osmium as a bonus for Mekanism, no iridium.
- **Planned:** MDG's power cables (all metals and sizes) leave the modpack; power goes through Mekanism's cables. KubeJS removes their recipes and hides them in EMI. **Open:** whether another MDG recipe takes a cable.
- **Open:** whether the round parts of the machines become GeckoLib models.
- Not yet formed in game.
