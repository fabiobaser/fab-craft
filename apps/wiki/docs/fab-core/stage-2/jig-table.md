---
title: Jig Table
sidebar_position: 2
since: "0.9.0"
items:
  - fabcore:jig_table
  - fabcore:jig_table_input
---
The Jig Table cleans tin chunks into tin clusters, which the [Smelting Pit](./smelting-pit.md) can melt.

## How it works

A jig is a box of water with a sieve in it. The ore lies on the sieve, and the sieve is jerked up and down many times a
minute. Each jerk lifts the grains in the water for a moment. When they settle again, heavy grains sink faster than light
ones. After many jerks the ore has sorted itself into layers: heavy ore at the bottom, light rock on top, where it is
skimmed off. Jigs were worked by hand with a lever, later by a water wheel through an eccentric.

In the game, the eccentric is driven by Create rotation. While it works, the rocker arm jerks the sieve up and down.

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:jig_table" />

## Building it

<GameScene zoom="4.0" interactive={true}>
  <ImportStructure src="./scenes/jig_table_structure.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

The Jig Table is 2 × 2 × 1 blocks (width × height × depth):

- Bottom right (west): the controller, <Item id="fabcore:jig_table" />.
- Bottom left (east) and top right (west): <Item id="fabcore:copper_bound_planks" />.
- Top left (east): the rotation input, <Item id="fabcore:jig_table_input" />.

Right and left are seen from the front. Connect Create rotation to the rotation input from the side. It forms by itself.

## Formed

<GameScene zoom="4.0" interactive={true}>
  <ImportStructure src="./scenes/jig_table_formed.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

A water box with a sieve and a rocker arm. While working, the eccentric turns and the arm jerks the sieve.

## Inputs and outputs

- 1 input slot
- 1 water tank of 4000 mB
- 2 output slots
- Create rotation through the rotation input: at least 1 RPM, at most 64 RPM, 4 su per RPM

## Recipes

| Input | Output | Time |
|---|---|---|
| <Item id="ftbmaterials:tin_chunk" /> + 100 mB Water | <Item id="ftbmaterials:tin_cluster" />, 20 % <Item id="minecraft:gravel" /> | 4 s |

Before: [Washing Trommel](./washing-trommel.md). Next: [Smelting Pit](./smelting-pit.md)
