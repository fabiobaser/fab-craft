---
title: Blast Furnace
sidebar_position: 4
since: "0.10.0"
items:
  - fabcore:blast_furnace
---
The Blast Furnace smelts iron ore with coke into liquid pig iron. It is the largest machine of stage 4.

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
[Bessemer Converter](./bessemer-converter.md) turns it into steel.

In the game, the Blast Furnace needs no electricity: its blast is Compressed Air from the
[Blowing Engine](./blowing-engine.md). While it works, the tuyere eyes glow, iron runs from the tap hole and the skip car
runs up the tower to charge the furnace.

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:blast_furnace" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="./scenes/blast_furnace_structure.snbt" />
</GameScene>

The Blast Furnace is 5 × 7 × 5 blocks (width × height × depth):

- The bottom six layers are <Item id="fabcore:refractory_bricks" />. In the second to sixth layer, the inner
  3 × 3 blocks may be anything, also air: that is the shaft.
- The top layer is <Item id="fabcore:riveted_iron_casing" />.

The middle block of the top layer is an <Item id="fabcore:exhaust_port" />.

Place the controller, <Item id="fabcore:blast_furnace" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="./scenes/blast_furnace_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Riveted Iron Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Exhaust

<Since version="0.20.0" />

The Blast Furnace's fumes leave through the Exhaust Port. Lead them away with an Exhaust Stack of Mekanism Diesel Generators
in the open air, on the port or at the end of Exhaust Pipes, as for the [Boiler](../stage-4/boiler.md#exhaust). Otherwise they collect where they
escape: everyone within 8 blocks gets Nausea, Weakness and Poison while the machine works.

## Inputs and outputs

- 3 input slots
- 1 fluid tank of 8000 mB for Compressed Air
- 2 output slots

## Recipes

| Input | Output | Time |
|---|---|---|
| 2 <Item id="fabcore:iron_sinter" /> + <Item id="ftbmaterials:coal_coke_gem" /> + <Item id="fabcore:quicklime" /> + 500 mB Compressed Air | 2 <Item id="fabcore:pig_iron" />, <Item id="fabcore:slag" /> | 15 s |
| 2 <Item id="ftbmaterials:iron_chunk" /> + <Item id="ftbmaterials:coal_coke_gem" /> + <Item id="fabcore:quicklime" /> + 500 mB Compressed Air | 2 <Item id="fabcore:pig_iron" />, <Item id="fabcore:slag" /> | 20 s |

Sinter makes the same pig iron faster than chunks.

Before: [Sinter Plant](./sinter-plant.md), [Jaw Crusher](./jaw-crusher.md), [Coking Oven](./coking-oven.md). Next:
[Bessemer Converter](./bessemer-converter.md)
