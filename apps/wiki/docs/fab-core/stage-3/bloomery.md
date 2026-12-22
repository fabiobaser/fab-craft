---
title: Bloomery
sidebar_position: 4
since: "0.9.0"
items:
  - fabcore:bloomery
---
The Bloomery turns roasted iron ore into an iron bloom, the first iron of the chain.

## How it works

A bloomery is a clay shaft furnace filled with layers of charcoal and ore. Air is blown in at the bottom through a
tuyere, by bellows. The charcoal burns to carbon monoxide, and this gas takes the oxygen out of the iron ore as it rises
through the shaft. The furnace reaches about 1200 °C. That is not hot enough to melt iron, which melts at 1538 °C, so
the iron forms as solid, spongy lumps that grow together into a bloom at the bottom of the furnace. The waste rock melts
into slag, which runs out through the tap arch.

The bloom is still full of slag. It has to be hammered while it is hot to squeeze the slag out, which the
[Hammer Mill](./hammer-mill.md) does.

In the game, the Bloomery burns <Item id="minecraft:charcoal" />, <Item id="minecraft:coal" /> or
<Item id="ftbmaterials:coal_coke_gem" />, and <Item id="fabcore:quicklime" /> helps the
waste rock melt into slag. Compressed Air makes it work faster, but it also works without. While it works, the fire in
the tap arch flickers and the glowing bloom sits in the arch.

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:bloomery" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/bloomery_structure.snbt" />
</GameScene>

The Bloomery is 3 × 3 × 3 blocks (width × height × depth) of <Item id="fabcore:fire_bricks" />:

- Bottom layer: 9 Fire Bricks, with the controller, <Item id="fabcore:bloomery" />, in the middle of the front row.
- Middle layer: 8 Fire Bricks around a centre that may be anything, also air.
- Top layer: 4 Fire Bricks in a cross, in the middle of each side. The centre and the four corners may be anything.

It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/bloomery_formed.snbt" />
</GameScene>

A clay shaft furnace on a stone base, bound with bronze, with a tap arch in front and the tuyere on the east side. While
working, the fire burns and the bloom glows in the arch.

## Inputs and outputs

- 2 input slots
- 1 Compressed Air tank of 2000 mB (optional)
- 2 output slots
- 1 fuel slot for <Item id="minecraft:charcoal" /> or <Item id="minecraft:coal" /> (40 s each) or
  <Item id="ftbmaterials:coal_coke_gem" /> (80 s)

## Recipes

| Input | Output | Time |
|---|---|---|
| 2 <Item id="fabcore:roasted_iron_ore" /> + <Item id="fabcore:quicklime" /> | <Item id="fabcore:iron_bloom" />, <Item id="fabcore:slag" /> | 20 s, with 100 mB Compressed Air 12 s |

Before: [Roasting Kiln](./roasting-kiln.md), [Lime Kiln](./lime-kiln.md). Next: [Hammer Mill](./hammer-mill.md)
