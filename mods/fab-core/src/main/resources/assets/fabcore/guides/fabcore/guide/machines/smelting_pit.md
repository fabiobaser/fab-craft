---
navigation:
  parent: machine_groups/smelting.md
  title: Smelting Pit
  icon: fabcore:smelting_pit
  position: 1
item_ids:
  - fabcore:smelting_pit
since: "0.9.0"
since_sections:
  Crafting: "0.18.0"
---

# Smelting Pit

The Smelting Pit melts copper and tin into liquid metal for the [Crucible Furnace](crucible_furnace.md) and the
[Foundry](foundry.md).
It is little more than a hole with a fire in it, and that is enough.

## How it works

The oldest way to melt metal is a clay pot, the crucible, set into a pit of burning charcoal. Charcoal burns hotter than
wood, and the pit keeps the heat in. Air blown into the fire through a clay nozzle, the tuyere, makes it burn hotter
still. Copper melts at 1085 °C and tin at only 232 °C, so both can be molten in such a fire. Ore concentrate in the
crucible is reduced by the charcoal gases at the same time, and the molten metal collects at the bottom and is poured
off.

The pit burns <ItemLink id="minecraft:charcoal" />, <ItemLink id="minecraft:coal" /> or
<ItemLink id="ftbmaterials:coal_coke_gem" />. Compressed Air makes it work faster, but it also works
without. While it works, the fire in the front mouth flickers and the melt in the pot glows.

## Crafting

<RecipeFor id="smelting_pit" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/smelting_pit_structure.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

The Smelting Pit is 3 × 2 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:fire_bricks" />. The middle
block of the top layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:smelting_pit" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/smelting_pit_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="2" z="3" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

A sunken pit with a clay pot in a bed of embers, the fire mouth and tap spout in front and the tuyere for air on the east
side. While working, the embers flicker and the melt glows.

## Inputs and outputs

- 1 input slot
- 1 Compressed Air tank of 2000 mB (optional)
- 1 output tank of 4000 mB for molten metal
- 1 fuel slot for <ItemLink id="minecraft:charcoal" /> or <ItemLink id="minecraft:coal" /> (40 s each) or
  <ItemLink id="ftbmaterials:coal_coke_gem" /> (80 s)

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="ftbmaterials:copper_cluster" /> | 144 mB Molten Copper | 10 s, with 50 mB Compressed Air 6 s |
| <ItemLink id="ftbmaterials:tin_cluster" /> | 144 mB Molten Tin | 10 s, with 50 mB Compressed Air 6 s |
| <ItemLink id="minecraft:copper_ingot" /> | 144 mB Molten Copper | 5 s |
| <ItemLink id="ftbmaterials:tin_ingot" /> | 144 mB Molten Tin | 5 s |
| <ItemLink id="ftbmaterials:copper_dust" /> | 144 mB Molten Copper | 10 s, with 50 mB Compressed Air 6 s |
| <ItemLink id="ftbmaterials:copper_clump" /> | 144 mB Molten Copper | 10 s, with 50 mB Compressed Air 6 s |
| <ItemLink id="ftbmaterials:tin_dust" /> | 144 mB Molten Tin | 10 s, with 50 mB Compressed Air 6 s |
| <ItemLink id="ftbmaterials:tin_clump" /> | 144 mB Molten Tin | 10 s, with 50 mB Compressed Air 6 s |

Before: [Jig Table](jig_table.md). Next: [Crucible Furnace](crucible_furnace.md), [Foundry](foundry.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Bronze](../lines/bronze.md)
