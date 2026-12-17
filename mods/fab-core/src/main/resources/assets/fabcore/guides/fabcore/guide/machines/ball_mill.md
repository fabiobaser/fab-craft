---
navigation:
  parent: stage-5.md
  title: Ball Mill
  icon: fabcore:ball_mill
  position: 1
item_ids:
  - fabcore:ball_mill
---

# Ball Mill

The Ball Mill grinds bauxite with water into bauxite slurry. It is the first step of the Bayer process, which makes
alumina for aluminium.

## How it works

A ball mill is a large steel drum that lies on its side and turns slowly. It is partly filled with hard steel balls.
As the drum turns, the balls are carried up the wall and then tumble and roll down onto the ore, crushing and rubbing it
into a fine powder. The drum is driven by a big ring gear around it, the girth gear, and a small pinion from the motor.

Bauxite is milled wet: water, or in a real plant the caustic soda liquor, is fed in with the ore, and a thick mud, the
slurry, runs out at the other end. A fine grind gives the liquor a large surface to attack in the
[Leaching Plant](leaching_plant.md).

In the game, the Ball Mill runs on FE. While it works, the drum and the pinion turn and the status lamp blinks.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/ball_mill_structure.snbt" />
</GameScene>

The Ball Mill is 5 × 3 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:steel_casing" />. The three blocks in
the middle of the middle layer (in the centre row, from left to right) may be anything, also air.

Place the controller, <ItemLink id="fabcore:ball_mill" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/ball_mill_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="3" z="3" />
</GameScene>

A drum turning about the east-west axis in two bearings, with a girth gear driven by a pinion from the blue electric
motor in front, a feed hopper in the west, a discharge hood in the east and the control cabinet at the back. While
working, the drum turns.

## Inputs and outputs

- 1 input slot
- 1 input tank of 8000 mB for water
- 1 output tank of 8000 mB for slurry
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <ItemLink id="ftbmaterials:bauxite_dust" /> + 1000 mB Water | 1000 mB Bauxite Slurry | 10 s | 96 FE/t |

Before: [Converter](converter.md). Next: [Leaching Plant](leaching_plant.md)
