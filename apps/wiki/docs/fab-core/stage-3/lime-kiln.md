---
title: Lime Kiln
sidebar_position: 3
since: "0.9.0"
items:
  - fabcore:lime_kiln
---
The Lime Kiln burns calcite into quicklime. Quicklime is the flux of the [Bloomery](./bloomery.md) and the
[Blast Furnace](../stage-4/blast-furnace.md), and it goes into <Item id="fabcore:refractory_bricks" />.

## How it works

Calcite and limestone are calcium carbonate. Heated to about 900 °C, calcium carbonate gives off carbon dioxide and
leaves calcium oxide: quicklime. The process is called calcination. It needs a lot of heat for a long time, so lime
kilns are tall shafts: limestone is filled in at the top, sinks slowly through the hot zone and is drawn out as burnt
lime at the bottom, where the fire is. A shaft kiln can run for weeks without stopping.

In a furnace, quicklime is a flux. It bonds with the sand and clay in the ore and turns them into a slag that melts
easily and runs off, instead of clogging the furnace.

In the game, the kiln burns <Item id="minecraft:charcoal" />, <Item id="minecraft:coal" /> or
<Item id="ftbmaterials:coal_coke_gem" />. While it works, the fire in the front arch flickers,
the inside glows and smoke rises from the top.

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:lime_kiln" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/lime_kiln_structure.snbt" />
</GameScene>

The Lime Kiln is 3 × 3 × 3 blocks (width × height × depth) of <Item id="minecraft:stone_bricks" />. The block in the
centre and the middle block of the top layer may be anything, also air.

Place the controller, <Item id="fabcore:lime_kiln" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/lime_kiln_formed.snbt" />
</GameScene>

A tapering stone shaft kiln with the fire arch in front. While working, the fire burns and the kiln glows.

## Inputs and outputs

- 1 input slot
- 1 output slot
- 1 fuel slot for <Item id="minecraft:charcoal" /> or <Item id="minecraft:coal" /> (40 s each) or
  <Item id="ftbmaterials:coal_coke_gem" /> (80 s)

## Recipes

| Input | Output | Time |
|---|---|---|
| <Item id="minecraft:calcite" /> | 2 <Item id="fabcore:quicklime" /> | 10 s |

Next: [Bloomery](./bloomery.md), [Sinter Plant](../stage-4/sinter-plant.md), [Blast Furnace](../stage-4/blast-furnace.md)
