---
title: Washing Trommel
sidebar_position: 1
since: "0.9.0"
items:
  - fabcore:washing_trommel
  - fabcore:washing_trommel_input
---
The Washing Trommel washes gravel and sorts tin chunks out of it. It is the first machine of the tin chain of stage 2.

## How it works

A trommel is a long, slightly sloped drum that turns slowly. Gravel goes in at the high end. As the drum turns, the
gravel tumbles over and over, and water sprayed into the drum washes off clay and sand. The fine material falls through
holes in the drum wall, while the coarse pieces roll on to the low end. Tumbling and washing free the heavy grains of tin
ore, cassiterite, from the clay that sticks to them.

Tin was mostly won this way: from stream gravels, where cassiterite collects because it is heavy and does not weather.

In the game, the drum is turned by Create rotation. While it works, the copper-clad drum turns and water sprays from the
pipe.

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:washing_trommel" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/washing_trommel_structure.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

The Washing Trommel is 3 × 2 × 2 blocks (width × height × depth):

- Bottom layer: 6 <Item id="fabcore:copper_bound_planks" />, with the controller,
  <Item id="fabcore:washing_trommel" />, in the middle of the front row.
- Top layer: the rotation input, <Item id="fabcore:washing_trommel_input" />, at the front left (east) corner. The
  other five blocks may be anything, also air.

Connect Create rotation to the rotation input from the side. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="./scenes/washing_trommel_formed.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

A copper-clad drum on a timber bed, with a hopper at the west end and a water pipe. While working, the drum turns and the
water spray pulses.

## Inputs and outputs

- 1 input slot
- 1 water tank of 4000 mB
- 3 output slots
- Create rotation through the rotation input: at least 1 RPM, at most 64 RPM, 8 su per RPM

## Recipes

| Input | Output | Time |
|---|---|---|
| <Item id="minecraft:gravel" /> + 100 mB Water | <Item id="minecraft:sand" />, 25 % <Item id="ftbmaterials:tin_chunk" />, 15 % <Item id="minecraft:flint" /> | 5 s |

Next: [Jig Table](./jig-table.md)
