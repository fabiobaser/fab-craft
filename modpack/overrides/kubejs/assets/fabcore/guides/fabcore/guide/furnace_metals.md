---
navigation:
  parent: production_lines.md
  title: Gold, and What a Furnace Cannot Do
  icon: minecraft:gold_ingot
  position: 12
since: "0.45.3"
---

# Gold, and What a Furnace Cannot Do

An ordinary furnace does not make ingots out of ore here. Raw iron, copper and gold go through machines, like every other
metal. The archive keeps one exception, because every beginning needs one.

## The first nuggets

| Where | Input | Output |
|---|---|---|
| Furnace | <ItemLink id="minecraft:raw_iron" /> | <ItemLink id="minecraft:iron_nugget" /> |

Two nuggets and two andesite make <ItemLink id="create:andesite_alloy" />, and that makes the shafts of the
[Stamp Mill](machines/stamp_mill.md). An ingot this way costs nine raw iron. The [Iron](lines/iron.md) line needs less than one.

## Gold

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Stamp Mill](machines/stamp_mill.md) (1) | <ItemLink id="minecraft:raw_gold" /> | <ItemLink id="ftbmaterials:gold_chunk" /> |
| 2 | [Wooden Sluice](machines/wooden_sluice.md) (1) | <ItemLink id="ftbmaterials:gold_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:gold_cluster" /> |
| 3 | [Clay Kiln](machines/clay_kiln.md) (1) | <ItemLink id="ftbmaterials:gold_cluster" /> | <ItemLink id="minecraft:gold_ingot" /> |

The number after the machine is its stage. From stage 5 on, [Ore Multiplication](lines/ore_multiplication.md) gets more
out of gold, too.

## Other ways that end at a machine

- **Create** crushes and washes stone, sand and gravel as before, but no metal comes out of it.
- **Thaumaturge:** purified clusters still give two for one. Copper and gold melt in the [Clay Kiln](machines/clay_kiln.md).
  An iron cluster becomes two <ItemLink id="fabcore:roasted_iron_ore" /> in the [Roasting Kiln](machines/roasting_kiln.md).
- **Neo Vitae:** its dusts melt where the washed ore of the same metal melts. Nickel, silver, antimony, tungsten and
  iridium need the [Arc Furnace](machines/arc_furnace.md) and coal coke.
