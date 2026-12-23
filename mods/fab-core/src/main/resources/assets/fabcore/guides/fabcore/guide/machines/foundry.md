---
navigation:
  parent: machine_groups/shaping.md
  title: Foundry
  icon: fabcore:foundry
  position: 2
item_ids:
  - fabcore:foundry
since: "0.9.0"
since_sections:
  Crafting: "0.18.0"
---

# Foundry

The Foundry casts molten copper, tin and bronze into ingots, plates, rods and gears.
Most things made of metal
began as a hole of the right shape.

## How it works

Casting means pouring liquid metal into a hollow form, the mould, and letting it cool. The metal takes the shape of the
hollow. Early foundries used moulds of stone or fired clay. The molten metal is kept hot on a hearth, taken up in a
ladle, a pot with a long handle or a crane, and poured into the mould in one steady stream, so no cold seams form. When
the metal has set, the casting is knocked out and the mould is used again.

The mould lies in its own slot and is not used up. The mould decides what is cast. Moulds are made from
<ItemLink id="fabcore:fire_clay" /> and fired: <ItemLink id="fabcore:ingot_mould" />,
<ItemLink id="fabcore:plate_mould" />, <ItemLink id="fabcore:rod_mould" /> and <ItemLink id="fabcore:gear_mould" />.
While it works, the ladle on the crane tilts over the mould, pours, and the cast fills the mould.

## Crafting

<RecipeFor id="foundry" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/foundry_structure.snbt" />
</GameScene>

The Foundry is 3 × 2 × 2 blocks (width × height × depth). Seen from the front:

- Right column (west): 4 <ItemLink id="fabcore:fire_bricks" />, the hearth.
- Middle column: the controller, <ItemLink id="fabcore:foundry" />, at the front bottom, with
  <ItemLink id="fabcore:fire_bricks" /> behind it and behind the block above it. The block above the controller may be
  anything, also air.
- Left column (east): 2 <ItemLink id="fabcore:copper_bound_planks" /> in the bottom layer. The two blocks above them may
  be anything.

It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/foundry_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="2" z="2" />
</GameScene>

A fire-brick hearth in the west and a casting table of copper-bound planks with a clay mould on it, under a ladle on a
crane. While working, the ladle tilts and pours.

## Inputs and outputs

- 1 input tank of 8000 mB for molten metal
- 1 mould slot (the mould is not used up)
- 1 output slot

## Recipes

Each metal works with each mould. The metal is Molten Copper, Molten Tin or Molten Bronze.

| Mould | Metal | Output | Time |
|---|---|---|---|
| <ItemLink id="fabcore:ingot_mould" /> | 144 mB | <ItemLink id="minecraft:copper_ingot" />, <ItemLink id="ftbmaterials:tin_ingot" />, <ItemLink id="ftbmaterials:bronze_ingot" /> | 3 s |
| <ItemLink id="fabcore:plate_mould" /> | 144 mB | <ItemLink id="ftbmaterials:copper_plate" />, <ItemLink id="ftbmaterials:tin_plate" />, <ItemLink id="ftbmaterials:bronze_plate" /> | 4 s |
| <ItemLink id="fabcore:rod_mould" /> | 72 mB | <ItemLink id="ftbmaterials:copper_rod" />, <ItemLink id="ftbmaterials:tin_rod" />, <ItemLink id="ftbmaterials:bronze_rod" /> | 2 s |
| <ItemLink id="fabcore:gear_mould" /> | 576 mB | <ItemLink id="ftbmaterials:copper_gear" />, <ItemLink id="ftbmaterials:tin_gear" />, <ItemLink id="ftbmaterials:bronze_gear" /> | 8 s |

Before: [Smelting Pit](smelting_pit.md), [Crucible Furnace](crucible_furnace.md)

Production lines: [Bronze](../lines/bronze.md)
