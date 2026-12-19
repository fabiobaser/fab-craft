---
title: Foundry
sidebar_position: 5
since: "0.9.0"
items:
  - fabcore:foundry
---
The Foundry is the gate machine of stage 2. It casts molten copper, tin and bronze into ingots, plates, rods and gears.

## How it works

Casting means pouring liquid metal into a hollow form, the mould, and letting it cool. The metal takes the shape of the
hollow. Early foundries used moulds of stone or fired clay. The molten metal is kept hot on a hearth, taken up in a
ladle, a pot with a long handle or a crane, and poured into the mould in one steady stream, so no cold seams form. When
the metal has set, the casting is knocked out and the mould is used again.

In the game, the mould lies in its own slot and is not used up. The mould decides what is cast. Moulds are made from
<Item id="fabcore:fire_clay" /> and fired: <Item id="fabcore:ingot_mould" />,
<Item id="fabcore:plate_mould" />, <Item id="fabcore:rod_mould" /> and <Item id="fabcore:gear_mould" />.
While it works, the ladle on the crane tilts over the mould, pours, and the cast fills the mould.

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:foundry" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/foundry_structure.snbt" />
</GameScene>

The Foundry is 3 × 2 × 2 blocks (width × height × depth). Seen from the front:

- Right column (west): 4 <Item id="fabcore:fire_bricks" />, the hearth.
- Middle column: the controller, <Item id="fabcore:foundry" />, at the front bottom, with
  <Item id="fabcore:fire_bricks" /> behind it and behind the block above it. The block above the controller may be
  anything, also air.
- Left column (east): 2 <Item id="fabcore:copper_bound_planks" /> in the bottom layer. The two blocks above them may
  be anything.

It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/foundry_formed.snbt" />
</GameScene>

A fire-brick hearth in the west and a casting table of copper-bound planks with a clay mould on it, under a ladle on a
crane. While working, the ladle tilts and pours.

## Inputs and outputs

- 1 input tank of 8000 mB for molten metal
- 1 mould slot (the mould is not used up)
- 1 output slot

## Recipes

Each metal works with each mould. The metal is Molten Copper, Molten Tin or Molten Bronze.

| Mould | Metal | Output | Time |
|---|---|---|---|
| <Item id="fabcore:ingot_mould" /> | 144 mB | <Item id="minecraft:copper_ingot" />, <Item id="ftbmaterials:tin_ingot" />, <Item id="ftbmaterials:bronze_ingot" /> | 3 s |
| <Item id="fabcore:plate_mould" /> | 144 mB | <Item id="ftbmaterials:copper_plate" />, <Item id="ftbmaterials:tin_plate" />, <Item id="ftbmaterials:bronze_plate" /> | 4 s |
| <Item id="fabcore:rod_mould" /> | 72 mB | <Item id="ftbmaterials:copper_rod" />, <Item id="ftbmaterials:tin_rod" />, <Item id="ftbmaterials:bronze_rod" /> | 2 s |
| <Item id="fabcore:gear_mould" /> | 576 mB | <Item id="ftbmaterials:copper_gear" />, <Item id="ftbmaterials:tin_gear" />, <Item id="ftbmaterials:bronze_gear" /> | 8 s |

Before: [Smelting Pit](./smelting-pit.md), [Crucible Furnace](./crucible-furnace.md). Next stage:
[Edge Runner Mill](../stage-3/edge-runner-mill.md), [Hammer Mill](../stage-3/hammer-mill.md)
