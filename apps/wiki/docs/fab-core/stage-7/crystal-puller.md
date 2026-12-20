---
title: Crystal Puller
sidebar_position: 3
since: "0.10.0"
items:
  - fabcore:crystal_puller
---
The Crystal Puller grows a single crystal of silicon, the silicon boule, from molten polysilicon.

## How it works

Polysilicon is pure, but it is made of many small crystals. Chips need one single, flawless crystal, in which all atoms
sit in one regular lattice. It is grown with the Czochralski process. Polysilicon is melted in a quartz crucible at
1414 °C, under argon so that nothing reacts with the melt. A small seed crystal on a rod is dipped into the melt and then
pulled up very slowly, a few millimetres a minute, while seed and crucible turn in opposite directions. At the cool
underside of the seed, the silicon freezes and takes over the seed's lattice, atom by atom. So a round crystal, the boule,
grows out of the melt, up to two metres long. It is later sawn into thin wafers, on which the chips are made.

In the game, the Crystal Puller needs argon. While it works, the boule rises slowly in the window of the pull chamber
and turns, and the melt glows in the viewport.

## Crafting

<Since version="0.22.0" />

<RecipeFor id="fabcore:crystal_puller" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="./scenes/crystal_puller_structure.snbt" />
</GameScene>

The Crystal Puller is 3 × 5 × 3 blocks (width × height × depth) of <Item id="fabcore:titanium_casing" />. The centre
blocks of the second, third and fourth layer may be anything, also air.

Place the controller, <Item id="fabcore:crystal_puller" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="./scenes/crystal_puller_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Titanium Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 gas tank of 16 000 mB for argon
- 1 output slot
- FE storage of 102 400 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <Item id="fabcore:polysilicon" /> + 100 mB Argon | <Item id="fabcore:silicon_boule" /> | 30 s | 512 FE/t |

Before: [Siemens Reactor](./siemens-reactor.md)
