---
title: Roasting Kiln
sidebar_position: 2
since: "0.9.0"
items:
  - fabcore:roasting_kiln
---
The Roasting Kiln roasts ground iron ore, so the [Bloomery](./bloomery.md) can reduce it more easily.

## How it works

Roasting heats ore in plenty of air, well below its melting point. The heat drives out water and carbon dioxide that are
bound in the ore, and burns off sulfur, which would make the iron brittle. The ore loses weight, turns red-brown and
becomes porous and crumbly. In the furnace the reducing gases then get into the porous ore much more easily.

Early ironworkers roasted ore in a clamp: a low walled heap of ore and fuel that smoulders for days. Air comes in through
arches at the bottom.

In the game, the kiln burns <Item id="minecraft:charcoal" />, <Item id="minecraft:coal" /> or
<Item id="ftbmaterials:coal_coke_gem" />. While it works, the two fires in the front arches
flicker and the heap of ore glows.

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:roasting_kiln" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/roasting_kiln_structure.snbt" />
</GameScene>

The Roasting Kiln is 3 × 2 × 3 blocks (width × height × depth) of <Item id="minecraft:stone_bricks" />. The middle
block of the top layer may be anything, also air.

Place the controller, <Item id="fabcore:roasting_kiln" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/roasting_kiln_formed.snbt" />
</GameScene>

An open clamp: low stone walls with two fire arches in front around a smouldering heap of ore. While working, the fires
burn and the heap glows.

## Inputs and outputs

- 1 input slot
- 1 output slot
- 1 fuel slot for <Item id="minecraft:charcoal" /> or <Item id="minecraft:coal" /> (40 s each) or
  <Item id="ftbmaterials:coal_coke_gem" /> (80 s)

## Recipes

| Input | Output | Time |
|---|---|---|
| <Item id="fabcore:ground_iron_ore" /> | <Item id="fabcore:roasted_iron_ore" /> | 8 s |

Before: [Edge Runner Mill](./edge-runner-mill.md). Next: [Bloomery](./bloomery.md)
