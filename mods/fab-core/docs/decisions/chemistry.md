# Chemistry

Own multiblocks for the chemistry that single blocks of Mekanism did before. Built in Fab Core 0.42.0. Recipes, amounts and power: `stage4_7_machines.py` of the skill `new-multiblock`; guide: group Chemistry. **Play test open.**

## What stays of Mekanism

- All its multiblocks, pipes, cables and tanks stay (Fabio, 2026-12-29). Only its single-block machines are in question.
- The Rotary Condensentrator (gas to liquid and back) stays as it is (Fabio, 2026-12-29). It makes nothing, and lithium for tritium needs it.
- The Digital Miner is disabled and hidden in EMI (Fabio, 2026-12-29).

## The machines

Fabio ordered all four with sounds (2026-12-29). Sizes, amounts, times, power and controller recipes are Claude's choices, not yet played.

| Multiblock | Stage | Replaces | Makes |
|---|---|---|---|
| Electrolyzer | 5 | Electrolytic Separator | hydrogen and oxygen from water, chlorine and sodium from brine |
| Chemical Reactor | 5 | Chemical Oxidizer, Chemical Infuser, Chemical Dissolution Chamber | sulfur dioxide, hydrogen chloride, sulfuric acid, hydrofluoric acid, Ammonium Sulfate, NPK Fertilizer |
| Haber-Bosch Converter | 6 | – | ammonia from nitrogen and hydrogen |
| Steam Cracker | 6 | Pressurized Reaction Chamber | ethene |

- **Electrolyzer and Chemical Reactor must need no aluminium**, neither in the casing nor in the controller, so no Analog Circuit either: the Leaching Plant needs sodium for the first alumina.
- **Steam Cracker:** ethene is first needed in stage 6 (Resin Reactor, Polymerization Reactor). Naphtha comes only from the refinery line, whose Process Controller needs an Electronic Circuit. So the cracker also takes kerosene and gasoline of the one-block refinery, which pile up there anyway, and gives more ethene from naphtha. Its controller must need neither Epoxy Resin nor an Electronic Circuit.
- **No free energy:** hydrogen costs about twice the 80 FE/mB that Mekanism's Gas-Burning Generator gets out of it, and kerosene and gasoline give less ethene than they are worth as fuel. Check this after every change of these recipes.
- **Chemical Reactor:** it takes water directly, so sulfuric acid needs no water vapour. The sulfur dioxide of the Peirce-Smith Converter goes straight in. Ores stay in the Leaching Plant and resins in the Resin Reactor.
- **Air Separator:** gives nitrogen as a third output and voids gases by default (`machine_defaults/air_separator.json`), so nobody has to use the nitrogen. The void mode looks at each output by itself, and a voided gas never takes a second tank or hatch while one holds it: otherwise the nitrogen would fill the tanks of the argon.
- **Mekanism's five replaced machines** need a Titanium Casing and Digital Circuits (`modpack/overrides/kubejs/server_scripts/chemistry.js`) instead of being removed, because fissile and fusion fuel, heavy water and the pellets still need them. Their replaced recipes are gone. No other mod of the pack needs these machines.
- The name Haber-Bosch Converter is Fabio's.

## Fertilizer

- Fabio has long wanted a better alternative than bone meal in Fab Crops. That is what the ammonia is for.
- Ammonium Sulfate (ammonia + sulfuric acid) and NPK Fertilizer; Fabio agreed to the name NPK. Fab Core gives them their values in the data map `fabcrops:soil_additives`.
- 50 and 100 Nutrients (Claude's proposal), against 25 of bone meal. **Open:** whether the better one also does something special, such as more good mutations. Faster growth stays out, as decided in Fab Crops.
- **Potassium is niter** (potassium nitrate) of FTB Materials (Fabio, 2026-12-29). Its vein lies only in deserts and badlands and is built: `modpack/ore_veins/generate.py`. It has the weight 0 elsewhere, so the veins of all other places stay the same in existing worlds. The Jaw Crusher grinds a niter gem into 2 dust.

## Left out for now

- Nitric acid: no recipe needs it yet. It could give the chips more depth later.
- Cement Kiln and Tar Still: ideas only.
