---
title: Calciner
sidebar_position: 3
since: "0.10.0"
items:
  - fabcore:calciner
---
The Calciner burns alumina hydrate into alumina, the white powder that the
[Electrolytic Cell](./electrolytic-cell.md) turns into aluminium.

## How it works

Alumina hydrate is aluminium oxide with water bound in its crystals. To drive the water out it is heated to about
1000 °C, a step called calcination, like burning lime. What is left is alumina, pure aluminium oxide, a dry white powder
that does not take up water again.

Modern plants do this in a gas suspension calciner: the fine powder is blown upwards through a hot furnace shell by the
burner gases and is calcined within seconds. A cyclone then spins the hot powder out of the gas stream, and a large fan
at the end of the line pulls the gas through the whole plant.

In the game, the Calciner runs on FE. While it works, the refractory lining glows behind the inspection window, the fan
turns and the status lamp blinks.

## Crafting

<Since version="0.22.0" />

<RecipeFor id="fabcore:calciner" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="./scenes/calciner_structure.snbt" />
</GameScene>

The Calciner is 3 × 5 × 3 blocks (width × height × depth):

- The bottom two layers are <Item id="fabcore:refractory_bricks" />.
- The top three layers are <Item id="fabcore:steel_casing" />.
- The centre blocks of the second, third and fourth layer may be anything, also air.

Place the controller, <Item id="fabcore:calciner" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="./scenes/calciner_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Steel Casing blocks join into one frame: the bevelled edge stays only around
the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 output slot
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <Item id="fabcore:alumina_hydrate" /> | <Item id="fabcore:alumina" /> | 8 s | 128 FE/t |

Before: [Leaching Plant](./leaching-plant.md). Next: [Electrolytic Cell](./electrolytic-cell.md)
