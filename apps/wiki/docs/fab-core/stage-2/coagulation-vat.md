---
title: Coagulation Vat
sidebar_position: 6
since: "0.15.0"
items:
  - fabcore:coagulation_vat
---
The Coagulation Vat turns <Item id="fabcore:latex" /> into <Item id="fabcore:raw_rubber" />. Latex is the
harvest of the Rubber Dandelion, a crop of Fab Crops.

## How it works

Latex is a milky sap: tiny drops of rubber floating in water. Left standing in a vat, the drops clump together over a
day or two and the rubber separates from the water as a soft, pale mass. Rubber farmers pressed it into sheets and hung
them to dry. Acid or smoke makes it faster, but time alone is enough.

In the game, the Coagulation Vat needs no fuel and no power, only time. While it works, the latex firms up and a fresh
sheet appears on the drying rail.

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:coagulation_vat" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/coagulation_vat_structure.snbt" />
</GameScene>

The Coagulation Vat is 3 × 1 × 2 blocks (width × height × depth), all <Item id="fabcore:copper_bound_planks" />
except the controller, <Item id="fabcore:coagulation_vat" />, in the middle of the front row. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/coagulation_vat_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="1" z="2" />
</GameScene>

A long wooden trough of latex with a drying rail along the back.

## Inputs and outputs

- 1 input slot
- 1 output slot

## Recipes

| Input | Output | Time |
|---|---|---|
| 4 <Item id="fabcore:latex" /> | <Item id="fabcore:raw_rubber" /> | 30 s |

Next: [Rubber Mixing Mill](../stage-4/rubber-mixing-mill.md)
