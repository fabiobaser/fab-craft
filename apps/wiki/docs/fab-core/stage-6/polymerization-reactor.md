---
title: Polymerization Reactor
sidebar_position: 7
since: "0.15.0"
items:
  - fabcore:polymerization_reactor
---
The Polymerization Reactor makes synthetic <Item id="fabcore:raw_rubber" /> from ethene, so that rubber no longer
depends on the Rubber Dandelion alone.

## How it works

Natural rubber was scarce in wartime, so chemists learned to build it from small molecules. In a stirred, cooled
reactor the small molecules of a gas link up into long chains, a polymer: the rubber forms as a pale crumb in the
liquid and is washed and dried. The synthetic rubber plants of the 1940s made more rubber than all the plantations of
the world.

In the game, the Polymerization Reactor runs on electricity (FE). Its rubber is raw like that of the
[Coagulation Vat](../stage-2/coagulation-vat.md) and still has to go through the [Rubber Mixing Mill](../stage-4/rubber-mixing-mill.md) and
the [Vulcanizer](../stage-4/vulcanizer.md). While it works, the stirrer motor turns.

## Crafting

<Since version="0.22.0" />

<RecipeFor id="fabcore:polymerization_reactor" />

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/polymerization_reactor_structure.snbt" />
</GameScene>

The Polymerization Reactor is 3 × 4 × 3 blocks (width × height × depth), all
<Item id="fabcore:aluminium_casing" />. The inside can be any block.

Place the controller, <Item id="fabcore:polymerization_reactor" />, in the middle of the front bottom row. It forms
by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/polymerization_reactor_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="4" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The Aluminium Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 gas tank of 16 000 mB for ethene (Mekanism gas)
- 1 output slot
- FE storage of 51 200 FE

Ethene comes from a Mekanism Pressurized Reaction Chamber.

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 500 mB Ethene | 2 <Item id="fabcore:raw_rubber" /> | 10 s | 256 FE/t |
