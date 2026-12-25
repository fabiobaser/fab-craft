---
navigation:
  parent: production_lines.md
  title: Steel
  icon: ftbmaterials:steel_ingot
  position: 3
since: "0.26.0"
---

# Steel

The steel line works like a steel works of the 19th century: crush the ore, bake the fines
into sinter, make coke from coal, smelt pig iron in the blast furnace and blow its carbon out with air. It runs on
steam and Compressed Air alone, without electricity.

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Jaw Crusher](../machines/jaw_crusher.md) | <ItemLink id="minecraft:raw_iron" /> + 50 mB Steam | <ItemLink id="ftbmaterials:iron_chunk" />, <ItemLink id="fabcore:iron_ore_fines" /> |
| 2 | [Coking Oven](../machines/coking_oven.md) | <ItemLink id="minecraft:coal" /> | <ItemLink id="ftbmaterials:coal_coke_gem" />, 25 % <ItemLink id="fabcore:carbon_black" />, 100 mB Coal Tar |
| 3 | [Lime Kiln](../machines/lime_kiln.md) (stage 3) | <ItemLink id="minecraft:calcite" /> | 2 <ItemLink id="fabcore:quicklime" /> |
| 4 | [Sinter Plant](../machines/sinter_plant.md) | 4 <ItemLink id="fabcore:iron_ore_fines" /> + <ItemLink id="fabcore:quicklime" /> + <ItemLink id="ftbmaterials:coal_coke_dust" /> + 200 mB Compressed Air | 3 <ItemLink id="fabcore:iron_sinter" /> |
| 5 | [Blast Furnace](../machines/blast_furnace.md) | 2 <ItemLink id="fabcore:iron_sinter" /> or 2 <ItemLink id="ftbmaterials:iron_chunk" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> + <ItemLink id="fabcore:quicklime" /> + 500 mB Compressed Air | 2 <ItemLink id="fabcore:pig_iron" />, <ItemLink id="fabcore:slag" /> |
| 6 | [Bessemer Converter](../machines/bessemer_converter.md) | 4 <ItemLink id="fabcore:pig_iron" /> + 2000 mB Compressed Air | 4 <ItemLink id="ftbmaterials:steel_ingot" />, <ItemLink id="fabcore:slag" /> |
| 7 | [Steam Hammer](../machines/steam_hammer.md) | <ItemLink id="ftbmaterials:steel_ingot" /> + 250 mB Steam | <ItemLink id="ftbmaterials:steel_plate" /> |

## Steam and air

| Machine | Input | Output |
|---|---|---|
| [Boiler](../machines/boiler.md) | 20 mB Water each tick for each middle layer, burns coal, charcoal or coke | 20 mB Steam each tick for each middle layer |
| [Blowing Engine](../machines/blowing_engine.md) | 100 mB Steam | 200 mB Compressed Air |

The smallest Boiler runs a Blowing Engine, a Steam Hammer and a Jaw Crusher; one Blowing Engine runs the Sinter Plant, the
Blast Furnace and the Bessemer Converter. So one small Boiler and one Blowing Engine run the whole line.

## Notes

- **Two ways into the Blast Furnace:** each raw iron gives a chunk and fines. The chunks go straight into the Blast
  Furnace (20 s); the fines go through the Sinter Plant first, and sinter smelts faster (15 s). Per raw iron that is
  1.75 pig iron: one from the chunk and 0.75 from the sinter of the fines. Each pig iron gives one steel ingot.
- **Coke:** the Blast Furnace takes coke as fuel, the Sinter Plant coke dust, which the
  [Jaw Crusher](../machines/jaw_crusher.md) makes from coke; the Boiler can burn coke too.
- **By-products:** carbon black and coal tar from the Coking Oven go into the [Rubber](rubber.md) line and the
  Phenolic Board. Slag is left over.
- **Shapes:** the Steam Hammer forges iron and aluminium plates too, and 2 steel plates with 500 mB steam into a
  <ItemLink id="fabcore:steel_beam" />. Later the [Extrusion Press](../machines/extrusion_press.md) makes steel rods and
  the [Rolling Mill](../machines/rolling_mill.md) plates and wire.

Steel plates make the <ItemLink id="fabcore:steel_casing" /> of stage 5 and the plain hatches.
