# Chemistry

Own multiblocks for the chemistry that single blocks of Mekanism do today. Nothing of this is built yet, except the niter vein.

## What stays of Mekanism

- All its multiblocks, pipes, cables and tanks stay (Fabio, 2026-12-29). Only its single-block machines are in question.
- The Rotary Condensentrator (gas to liquid and back) stays as it is (Fabio, 2026-12-29). It makes nothing, and lithium for tritium needs it.
- The Digital Miner is disabled and hidden in EMI (Fabio, 2026-12-29).

## The machines

**Planned (Claude's proposal; Fabio has not yet confirmed that they replace Mekanism's machines):**

| Multiblock | Stage | Replaces | Makes |
|---|---|---|---|
| Electrolyzer | 5 | Electrolytic Separator | hydrogen and oxygen from water, chlorine and sodium from brine |
| Chemical Reactor | 5 | Chemical Oxidizer, Chemical Infuser, Chemical Dissolution Chamber | sulfur dioxide, hydrogen chloride, sulfuric acid, hydrofluoric acid, Ammonium Sulfate, NPK Fertilizer |
| Haber-Bosch Converter | 6 | – | ammonia from nitrogen and hydrogen |
| Steam Cracker | 6 | Pressurized Reaction Chamber | ethene |

- **Electrolyzer and Chemical Reactor must need no aluminium**, neither in the casing nor in the controller: the Leaching Plant needs sodium for the first alumina.
- **Steam Cracker:** ethene is first needed in stage 6 (Resin Reactor, Polymerization Reactor). Naphtha comes only from the refinery line, whose Process Controller needs an Electronic Circuit. So the cracker also takes kerosene and gasoline of the one-block refinery, which pile up there anyway, and gives more ethene from naphtha. Its controller must need neither Epoxy Resin nor a circuit.
- **Chemical Reactor:** it takes water directly, so sulfuric acid needs no water vapour. The sulfur dioxide of the Peirce-Smith Converter goes straight in. Ores stay in the Leaching Plant and resins in the Resin Reactor.
- **Air Separator:** gets nitrogen as a third output. What does not fit has to leave by itself, or the machine stops for everyone who needs no nitrogen.
- Mekanism's replaced machines become craftable in the endgame instead of being removed, because fissile fuel needs some of them. A replaced recipe goes only when its replacement is built.
- The name Haber-Bosch Converter is Fabio's.
- **Open:** whether other mods of the pack need the replaced machines; amounts, times, power, sizes and looks.

Amounts proposed so far; the first two keep Mekanism's ratios:

| Input | Output |
|---|---|
| 1000 mB Hydrogen + 1000 mB Chlorine | 1000 mB Hydrogen Chloride |
| 1000 mB Sulfur Dioxide + 500 mB Oxygen + 1000 mB Water | 1000 mB Sulfuric Acid |
| 4 Ammonium Sulfate + 1 Phosphorus + 2 Niter Dust | 4 NPK Fertilizer |

## Fertilizer

- Fabio has long wanted a better alternative than bone meal in Fab Crops. That is what the ammonia is for.
- **Planned:** Ammonium Sulfate (ammonia + sulfuric acid) and NPK Fertilizer; Fabio agreed to the name NPK.
- **Open (Claude's proposal):** 50 and 100 Nutrients, against 25 of bone meal; whether the better one also does something special, such as more good mutations. Faster growth stays out, as decided in Fab Crops.
- **Potassium is niter** (potassium nitrate) of FTB Materials (Fabio, 2026-12-29). Its vein lies only in deserts and badlands and is built: `modpack/ore_veins/generate.py`. It has the weight 0 elsewhere, so the veins of all other places stay the same in existing worlds. **Open:** how the niter gem becomes dust.

## Left out for now

- Nitric acid: no recipe needs it yet. It could give the chips more depth later.
- Cement Kiln and Tar Still: ideas only.
