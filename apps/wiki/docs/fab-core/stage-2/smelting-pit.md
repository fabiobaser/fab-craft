---
title: Smelting Pit
sidebar_position: 3
since: "0.9.0"
items:
  - fabcore:smelting_pit
---
The Smelting Pit melts copper and tin into liquid metal for the [Crucible Furnace](./crucible-furnace.md) and the
[Foundry](./foundry.md).

## How it works

The oldest way to melt metal is a clay pot, the crucible, set into a pit of burning charcoal. Charcoal burns hotter than
wood, and the pit keeps the heat in. Air blown into the fire through a clay nozzle, the tuyere, makes it burn hotter
still. Copper melts at 1085 °C and tin at only 232 °C, so both can be molten in such a fire. Ore concentrate in the
crucible is reduced by the charcoal gases at the same time, and the molten metal collects at the bottom and is poured
off.

In the game, the pit burns <Item id="minecraft:charcoal" />, <Item id="minecraft:coal" /> or
<Item id="ftbmaterials:coal_coke_gem" />. Compressed Air makes it work faster, but it also works
without. While it works, the fire in the front mouth flickers and the melt in the pot glows.

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:smelting_pit" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/smelting_pit_structure.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

The Smelting Pit is 3 × 2 × 3 blocks (width × height × depth) of <Item id="fabcore:fire_bricks" />. The middle
block of the top layer may be anything, also air.

Place the controller, <Item id="fabcore:smelting_pit" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/smelting_pit_formed.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

A sunken pit with a clay pot in a bed of embers, the fire mouth and tap spout in front and the tuyere for air on the east
side. While working, the embers flicker and the melt glows.

## Inputs and outputs

- 1 input slot
- 1 Compressed Air tank of 2000 mB (optional)
- 1 output tank of 4000 mB for molten metal
- 1 fuel slot for <Item id="minecraft:charcoal" /> or <Item id="minecraft:coal" /> (40 s each) or
  <Item id="ftbmaterials:coal_coke_gem" /> (80 s)

## Recipes

| Input | Output | Time |
|---|---|---|
| <Item id="ftbmaterials:copper_cluster" /> | 144 mB Molten Copper | 10 s, with 50 mB Compressed Air 6 s |
| <Item id="ftbmaterials:tin_cluster" /> | 144 mB Molten Tin | 10 s, with 50 mB Compressed Air 6 s |
| <Item id="minecraft:copper_ingot" /> | 144 mB Molten Copper | 5 s |
| <Item id="ftbmaterials:tin_ingot" /> | 144 mB Molten Tin | 5 s |

Before: [Jig Table](./jig-table.md). Next: [Crucible Furnace](./crucible-furnace.md), [Foundry](./foundry.md)
