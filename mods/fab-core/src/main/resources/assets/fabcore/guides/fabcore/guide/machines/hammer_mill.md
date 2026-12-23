---
navigation:
  parent: machine_groups/shaping.md
  title: Hammer Mill
  icon: fabcore:hammer_mill
  position: 3
item_ids:
  - fabcore:hammer_mill
  - fabcore:hammer_mill_input
since: "0.9.0"
since_sections:
  Crafting: "0.18.0"
---

# Hammer Mill

The Hammer Mill forges iron blooms into iron ingots and hammers ingots into plates.
Slag does not survive the
hammer. Iron does.

## How it works

A hammer mill, or tilt hammer, is a heavy hammer head on a long wooden handle, the helve. The helve rests on a pivot, the
gudgeon, like a seesaw. A turning cam shaft presses down the short tail end of the helve, so the head rises, and when
the cam lets go the head falls on the anvil. Driven by a water wheel, such a hammer struck a hundred times a minute or
more, much harder than a smith could.

A hot bloom is hammered again and again. Each blow squeezes slag out of it and welds the iron together into dense wrought
iron. The same hammer beats ingots flat into plates.

The cam shaft is driven by Create rotation. While it works, the cam shaft turns and the hammer rises and
falls on the anvil.

## Crafting

<RecipeFor id="hammer_mill" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/hammer_mill_structure.snbt" />
</GameScene>

The Hammer Mill is 3 × 3 × 2 blocks (width × height × depth) of <ItemLink id="fabcore:bronze_bound_planks" />:

- The controller, <ItemLink id="fabcore:hammer_mill" />, is in the middle of the front bottom row.
- The two blocks above the controller may be anything, also air.
- The rotation input, <ItemLink id="fabcore:hammer_mill_input" />, is in the middle layer of the back row, on the right
  (west) side as seen from the front.

Connect Create rotation to the rotation input from the west side. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/hammer_mill_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="3" z="2" />
</GameScene>

A timber frame bound with bronze, with a cam shaft at the back, the helve and hammer head over the anvil in front. While
working, the cam shaft turns and the hammer strikes.

## Inputs and outputs

- 1 input slot
- 1 output slot
- Create rotation through the rotation input: at least 1 RPM, at most 64 RPM, 16 su per RPM

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="fabcore:iron_bloom" /> | 2 <ItemLink id="minecraft:iron_ingot" /> | 8 s |
| <ItemLink id="minecraft:iron_ingot" /> | <ItemLink id="ftbmaterials:iron_plate" /> | 6 s |
| <ItemLink id="ftbmaterials:bronze_ingot" /> | <ItemLink id="ftbmaterials:bronze_plate" /> | 5 s |
| <ItemLink id="minecraft:copper_ingot" /> | <ItemLink id="ftbmaterials:copper_plate" /> | 4 s |

Before: [Bloomery](bloomery.md)

Production lines: [Iron](../lines/iron.md)
