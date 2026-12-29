---
navigation:
  parent: machine_groups/polymers.md
  title: Vulcanizer
  icon: fabcore:vulcanizer
  position: 4
item_ids:
  - fabcore:vulcanizer
since: "0.15.0"
since_sections:
  Crafting: "0.18.0"
---

# Vulcanizer

The Vulcanizer cures <ItemLink id="fabcore:rubber_compound" /> with hot steam into
<ItemLink id="fabcore:vulcanized_rubber" />.
Without this step, rubber is sticky in the heat and brittle in the cold.

## How it works

Raw rubber goes sticky in the heat and brittle in the cold. In 1839 Charles Goodyear found that rubber heated with
sulfur becomes firm and elastic and stays so: the sulfur forms bridges between the long rubber molecules. Factories did
this in vulcanizers, large pressure vessels like a horizontal boiler, into which the goods were rolled on carts and
cooked under steam for hours.

The Vulcanizer runs on steam alone, a Mekanism gas from the [Boiler](boiler.md); it needs no electricity.
While it works, its safety valve puffs now and then.

## Crafting

<RecipeFor id="vulcanizer" />

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/vulcanizer_structure.snbt" />
</GameScene>

The Vulcanizer is 3 × 3 × 3 blocks (width × height × depth), all <ItemLink id="fabcore:riveted_iron_casing" />. The
inside can be any block.

Place the controller, <ItemLink id="fabcore:vulcanizer" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/vulcanizer_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="3" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The Riveted Iron Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 input tank of 8000 mB for coal tar
- 1 gas tank of 16 000 mB for steam (Mekanism gas)
- 1 output slot

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="fabcore:rubber_compound" /> + 500 mB Steam | <ItemLink id="fabcore:vulcanized_rubber" /> | 15 s |
| 3 copper plates + 2 <ItemLink id="minecraft:paper" /> + 250 mB Coal Tar + 500 mB Steam | 2 <ItemLink id="fabcore:phenolic_board" /> | 15 s |

The coal tar comes from the [Coking Oven](coking_oven.md). The Phenolic Board is the board of the Analog Circuit.

Before: [Rubber Mixing Mill](rubber_mixing_mill.md). Next: [Cable Coater](cable_coater.md)

Production lines: [Rubber](../lines/rubber.md)
