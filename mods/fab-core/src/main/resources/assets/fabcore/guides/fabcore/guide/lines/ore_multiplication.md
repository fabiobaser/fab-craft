---
navigation:
  parent: production_lines.md
  title: Ore Multiplication
  icon: ftbmaterials:copper_crystal
  position: 11
since: "0.34.0"
---

# Ore Multiplication

The first machines get one ingot out of one raw ore, and leave the rest in the waste. Later machines go back for it.
The archive counts three ways, and each one builds on the machines of the one before.

| Way | From stage | Ingots for each raw ore |
|---|---|---|
| Crush, wash, melt | 1 | 1 |
| Grind to dirty dust, clean, melt | 5 | 2 |
| Dissolve and grow crystals | 7 | 5 |

It works for iron, copper, gold, tin, zinc, lead, osmium and uranium. Aluminium, titanium and platinum have lines of
their own and do not multiply. The tables show copper; the other metals take the same amounts.

## One ingot

This is the way of the first stages, see [Copper](copper.md), [Bronze](bronze.md), [Iron](iron.md) and
[Zinc, Lead, Osmium and Uranium](other_metals.md). Iron gives a little more from stage 4 on: the
[Jaw Crusher](../machines/jaw_crusher.md) keeps its fines, and they add to every way below.

## Two ingots

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Jaw Crusher](../machines/jaw_crusher.md) (4) | <ItemLink id="minecraft:raw_copper" /> + 50 mB Steam | <ItemLink id="ftbmaterials:copper_chunk" /> |
| 2 | [Ball Mill](../machines/ball_mill.md) (5) | <ItemLink id="ftbmaterials:copper_chunk" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:copper_dirty_dust" /> |
| 3 | [Washing Trommel](../machines/washing_trommel.md) (2) | <ItemLink id="ftbmaterials:copper_dirty_dust" /> + 100 mB Water | <ItemLink id="ftbmaterials:copper_dust" /> |
| 4 | the furnace of the metal | <ItemLink id="ftbmaterials:copper_dust" /> | <ItemLink id="minecraft:copper_ingot" /> |

A chunk from the [Stamp Mill](../machines/stamp_mill.md) does as well. From stage 6 on, the
[Flotation Cell](../machines/flotation_cell.md) can take the place of the Washing Trommel. It makes clumps, which melt like dust,
and it also saves the by-products:

| Machine | Input | Output |
|---|---|---|
| [Flotation Cell](../machines/flotation_cell.md) (6) | 2 <ItemLink id="ftbmaterials:copper_dirty_dust" /> + 500 mB Water + 25 mB Frother + 100 mB Compressed Air | 2 <ItemLink id="ftbmaterials:copper_clump" />, by-products |

## Five ingots

Steps 1 and 2 stay the same, and the Flotation Cell makes the clumps. Then no furnace is needed any more:

| Step | Machine | Input | Output |
|---|---|---|---|
| 4 | [Pressure Leach Vessel](../machines/pressure_leach_vessel.md) (6) | 2 <ItemLink id="ftbmaterials:copper_clump" /> + 250 mB Sulfuric Acid + 100 mB Oxygen + 250 mB Steam | 5 <ItemLink id="ftbmaterials:copper_shard" /> |
| 5 | [Leaching Plant](../machines/leaching_plant.md) (5) | 5 <ItemLink id="ftbmaterials:copper_shard" /> + 50 mB Epoxy Resin + 200 mB Hydrogen Chloride | 5 <ItemLink id="ftbmaterials:copper_crystal" /> |
| 6 | [Electrolytic Cell](../machines/electrolytic_cell.md) (5) | 5 <ItemLink id="ftbmaterials:copper_crystal" /> | 5 <ItemLink id="minecraft:copper_ingot" /> |

The Epoxy Resin comes from the [Resin Reactor](../machines/resin_reactor.md) of stage 7, and each of these steps takes 8192 FE/t.
Iron crystals also go into the [Sinter Plant](../machines/sinter_plant.md), so steel gets the full yield too.

## Furnaces and by-products

The chances are for each batch of the Flotation Cell, which is one raw ore.

| Metal | Dust and clumps melt in | Second metal | Mineral |
|---|---|---|---|
| <ItemLink id="minecraft:iron_ingot" /> | [Sinter Plant](../machines/sinter_plant.md) for steel, [Roasting Kiln](../machines/roasting_kiln.md) and [Bloomery](../machines/bloomery.md) for iron | 20 % <ItemLink id="ftbmaterials:nickel_dirty_dust" /> | 10 % <ItemLink id="minecraft:quartz" /> |
| <ItemLink id="minecraft:copper_ingot" /> | [Clay Kiln](../machines/clay_kiln.md), or [Smelting Pit](../machines/smelting_pit.md) for molten copper | 10 % <ItemLink id="ftbmaterials:gold_dirty_dust" /> | 10 % <ItemLink id="minecraft:lapis_lazuli" /> |
| <ItemLink id="minecraft:gold_ingot" /> | [Clay Kiln](../machines/clay_kiln.md) | 20 % <ItemLink id="ftbmaterials:silver_dirty_dust" /> | 20 % <ItemLink id="minecraft:quartz" /> |
| <ItemLink id="ftbmaterials:tin_ingot" /> | [Smelting Pit](../machines/smelting_pit.md) | 10 % <ItemLink id="ftbmaterials:tungsten_dirty_dust" /> | 3 % <ItemLink id="minecraft:emerald" /> |
| <ItemLink id="ftbmaterials:zinc_ingot" /> | [Clay Kiln](../machines/clay_kiln.md) | 20 % <ItemLink id="ftbmaterials:lead_dirty_dust" /> | 20 % <ItemLink id="ftbmaterials:sulfur_gem" /> |
| <ItemLink id="ftbmaterials:lead_ingot" /> | [Roasting Kiln](../machines/roasting_kiln.md) | 20 % <ItemLink id="ftbmaterials:silver_dirty_dust" /> | 10 % <ItemLink id="ftbmaterials:fluorite_gem" /> |
| <ItemLink id="ftbmaterials:osmium_ingot" /> | [Sinter Plant](../machines/sinter_plant.md) | 5 % <ItemLink id="ftbmaterials:iridium_dirty_dust" /> | 3 % <ItemLink id="minecraft:diamond" /> |
| <ItemLink id="ftbmaterials:uranium_ingot" /> | [Leaching Plant](../machines/leaching_plant.md), then [Kroll Reactor](../machines/kroll_reactor.md) | none | 20 % <ItemLink id="ftbmaterials:fluorite_gem" /> |

The dirty dust of gold and lead goes back to the start of the cleaning. Nickel, silver, tungsten and iridium melt in the
[Arc Furnace](../machines/arc_furnace.md) with coal coke. Sulfur, quartz and fluorite are not beautiful, but rubber, silicon and
Mekanism's nuclear fuel ask for them.
