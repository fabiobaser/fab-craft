---
navigation:
  parent: machine_groups/smelting.md
  title: Blast Furnace
  icon: fabcore:blast_furnace
  position: 4
item_ids:
  - fabcore:blast_furnace
since: "0.10.0"
since_sections:
  Crafting: "0.18.0"
  Exhaust: "0.20.0"
---

# Blast Furnace

The Blast Furnace smelts iron ore with coke into liquid pig iron. It is the largest machine of stage 4.
Once lit, such
furnaces used to burn for years, and nobody wanted to be the one who let them go out.

## How it works

A blast furnace is a tall shaft lined with refractory bricks. Ore, coke and lime are charged at the top in layers and
sink slowly down the shaft. At the bottom, hot air, the blast, is blown in through a ring of nozzles, the tuyeres. The
coke burns in the blast and reaches about 2000 °C. With little oxygen left, it burns to carbon monoxide, and this hot
gas rises through the charge and takes the oxygen out of the iron ore on the way. Lower down the reduced iron takes up
carbon from the coke and melts.

At the bottom, in the hearth, two liquids collect. The lime has bonded with the waste rock into slag, which is lighter
and floats on the iron. Both are tapped through holes in the hearth: the iron into the runner, the slag aside. A blast
furnace runs without a break for years.

The iron from a blast furnace is pig iron. It holds about 4 % carbon, which makes it hard and brittle. The
[Bessemer Converter](bessemer_converter.md) turns it into steel.

The Blast Furnace needs no electricity: its blast is Compressed Air from the
[Blowing Engine](blowing_engine.md). While it works, the tuyere eyes glow, iron runs from the tap hole and the skip car
runs up the tower to charge the furnace.

## Crafting

<RecipeFor id="blast_furnace" />

## Building it

<GameScene zoom="1.1" interactive={true}>
  <ImportStructure src="scenes/blast_furnace_structure.snbt" />
</GameScene>

The Blast Furnace is 5 × 8 × 5 blocks (width × height × depth):

- the hearth of <ItemLink id="fabcore:refractory_bricks" />, with a ring of <ItemLink id="fabcore:riveted_iron_casing" /> around it: the blast main
- the shaft of <ItemLink id="fabcore:refractory_bricks" />, between four posts of <ItemLink id="create:metal_girder" />
- the charging platform of <ItemLink id="fabcore:riveted_iron_casing" /> on the posts, and above it the top with an <ItemLink id="fabcore:exhaust_port" /> in the middle

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air. Iron Bars do as posts too.
Any Riveted Iron Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:blast_furnace" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.1" interactive={true}>
  <ImportStructure src="scenes/blast_furnace_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="8" z="5" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Exhaust

The Blast Furnace's fumes leave through the Exhaust Port. Lead them away with an Exhaust Stack of Mekanism Diesel Generators
in the open air, on the port or at the end of Exhaust Pipes, see [Exhaust](../mechanics/exhaust.md). Otherwise they collect where they
escape: everyone within 8 blocks gets Nausea, Weakness and Poison while the machine works.

## Inputs and outputs

- 3 input slots
- 1 fluid tank of 8000 mB for Compressed Air
- 2 output slots

## Recipes

| Input | Output | Time |
|---|---|---|
| 2 <ItemLink id="fabcore:iron_sinter" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> + <ItemLink id="fabcore:quicklime" /> + 500 mB Compressed Air | 2 <ItemLink id="fabcore:pig_iron" />, <ItemLink id="fabcore:slag" /> | 15 s |
| 2 <ItemLink id="ftbmaterials:iron_chunk" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> + <ItemLink id="fabcore:quicklime" /> + 500 mB Compressed Air | 2 <ItemLink id="fabcore:pig_iron" />, <ItemLink id="fabcore:slag" /> | 20 s |

Sinter makes the same pig iron faster than chunks.

Before: [Sinter Plant](sinter_plant.md), [Jaw Crusher](jaw_crusher.md), [Coking Oven](coking_oven.md). Next: [Bessemer Converter](bessemer_converter.md)

Production lines: [Steel](../lines/steel.md)
