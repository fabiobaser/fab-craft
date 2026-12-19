---
title: Coking Oven
sidebar_position: 2
since: "0.10.0"
items:
  - fabcore:coking_oven
---
The Coking Oven bakes coal into coal coke, the fuel and reducing agent of the [Blast Furnace](./blast-furnace.md).

## How it works

Coke is to coal what charcoal is to wood. Coal is heated to about 1000 °C in a closed chamber, without air, so it cannot
burn. The heat drives out water, tar and gases. What is left is almost pure carbon, hard and full of pores. A coke oven
charge bakes for most of a day; then the door is opened and the glowing coke is pushed out and quenched with water.

Coke is better than coal in a blast furnace because it does not soften and melt when it gets hot. It stays a strong,
open bed through which the hot gas can rise, even under the weight of the whole furnace charge. With coke, blast
furnaces could grow far larger than with charcoal.

In the game, the oven needs no energy: as in a real coke oven, the coal heats itself. While it works, the seams of the
oven door glow and the peep holes flicker, and smoke rises.

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:coking_oven" />

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/coking_oven_structure.snbt" />
</GameScene>

The Coking Oven is 3 × 4 × 3 blocks (width × height × depth) of <Item id="fabcore:refractory_bricks" />. The centre
blocks of the second and third layer may be anything, also air.

The oven has no casing, so its hatches take the place of Refractory Bricks: any of them may be a hatch
(for example a <Item id="fabcore:crude_fluid_input_hatch" />), as many as you like, of every kind.

Place the controller, <Item id="fabcore:coking_oven" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/coking_oven_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 2 output slots

## Recipes

| Input | Output | Time |
|---|---|---|
| <Item id="minecraft:coal" /> | <Item id="ftbmaterials:coal_coke_gem" />, 25 % <Item id="fabcore:carbon_black" /> | 15 s |

Carbon black is for the [Rubber Mixing Mill](./rubber-mixing-mill.md).

Next: [Sinter Plant](./sinter-plant.md), [Blast Furnace](./blast-furnace.md)
