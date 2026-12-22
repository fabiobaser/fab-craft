---
title: Steel
sidebar_position: 3
since: "0.26.0"
---
The steel line of [stage 4](../stage-4/index.md) works like a steel works of the 19th century: crush the ore, bake the fines
into sinter, make coke from coal, smelt pig iron in the blast furnace and blow its carbon out with air. It runs on
steam and Compressed Air alone, without electricity.

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Jaw Crusher](../stage-4/jaw-crusher.md) | <Item id="minecraft:raw_iron" /> + 50 mB Steam | <Item id="ftbmaterials:iron_chunk" />, <Item id="fabcore:iron_ore_fines" /> |
| 2 | [Coking Oven](../stage-4/coking-oven.md) | <Item id="minecraft:coal" /> | <Item id="ftbmaterials:coal_coke_gem" />, 25 % <Item id="fabcore:carbon_black" />, 100 mB Coal Tar |
| 3 | [Lime Kiln](../stage-3/lime-kiln.md) (stage 3) | <Item id="minecraft:calcite" /> | 2 <Item id="fabcore:quicklime" /> |
| 4 | [Sinter Plant](../stage-4/sinter-plant.md) | 4 <Item id="fabcore:iron_ore_fines" /> + <Item id="fabcore:quicklime" /> + <Item id="ftbmaterials:coal_coke_dust" /> + 200 mB Compressed Air | 3 <Item id="fabcore:iron_sinter" /> |
| 5 | [Blast Furnace](../stage-4/blast-furnace.md) | 2 <Item id="fabcore:iron_sinter" /> or 2 <Item id="ftbmaterials:iron_chunk" /> + <Item id="ftbmaterials:coal_coke_gem" /> + <Item id="fabcore:quicklime" /> + 500 mB Compressed Air | 2 <Item id="fabcore:pig_iron" />, <Item id="fabcore:slag" /> |
| 6 | [Bessemer Converter](../stage-4/bessemer-converter.md) | 4 <Item id="fabcore:pig_iron" /> + 2000 mB Compressed Air | 4 <Item id="ftbmaterials:steel_ingot" />, <Item id="fabcore:slag" /> |
| 7 | [Steam Hammer](../stage-4/steam-hammer.md) | <Item id="ftbmaterials:steel_ingot" /> + 250 mB Steam | <Item id="ftbmaterials:steel_plate" /> |

## Steam and air

| Machine | Input | Output |
|---|---|---|
| [Boiler](../stage-4/boiler.md) | 20 mB Water each tick for each middle layer, burns coal, charcoal or coke | 20 mB Steam each tick for each middle layer |
| [Blowing Engine](../stage-4/blowing-engine.md) | 100 mB Steam | 200 mB Compressed Air |

The smallest Boiler runs a Blowing Engine, a Steam Hammer and a Jaw Crusher; one Blowing Engine runs the Sinter Plant, the
Blast Furnace and the Bessemer Converter. So one small Boiler and one Blowing Engine run the whole line.

## Notes

- **Two ways into the Blast Furnace:** each raw iron gives a chunk and fines. The chunks go straight into the Blast
  Furnace (20 s); the fines go through the Sinter Plant first, and sinter smelts faster (15 s). Per raw iron that is
  1.75 pig iron: one from the chunk and 0.75 from the sinter of the fines. Each pig iron gives one steel ingot.
- **Coke:** the Blast Furnace takes coke as fuel, the Sinter Plant coke dust; the Boiler can burn coke too.
- **By-products:** carbon black and coal tar from the Coking Oven go into the [Rubber](./rubber.md) line and the
  Phenolic Board. Slag is left over.
- **Shapes:** the Steam Hammer forges iron and aluminium plates too, and 2 steel plates with 500 mB steam into a
  <Item id="fabcore:steel_beam" />. Later the [Extrusion Press](../stage-5/extrusion-press.md) makes steel rods and
  the [Rolling Mill](../stage-6/rolling-mill.md) plates and wire.

Steel plates make the <Item id="fabcore:steel_casing" /> of stage 5 and the plain hatches.
