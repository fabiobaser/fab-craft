---
navigation:
  parent: machine_groups/kilns.md
  title: Coking Oven
  icon: fabcore:coking_oven
  position: 4
item_ids:
  - fabcore:coking_oven
since: "0.10.0"
since_sections:
  Crafting: "0.18.0"
  Exhaust: "0.20.0"
---

# Coking Oven

The Coking Oven bakes coal into coal coke, the fuel and reducing agent of the [Blast Furnace](blast_furnace.md).
Coal burns.
Coke burns hotter and cleaner, and it carries the weight of the ore above it without crumbling.

## How it works

Coke is to coal what charcoal is to wood. Coal is heated to about 1000 °C in a closed chamber, without air, so it cannot
burn. The heat drives out water, tar and gases. What is left is almost pure carbon, hard and full of pores. A coke oven
charge bakes for most of a day; then the door is opened and the glowing coke is pushed out and quenched with water.

Coke is better than coal in a blast furnace because it does not soften and melt when it gets hot. It stays a strong,
open bed through which the hot gas can rise, even under the weight of the whole furnace charge. With coke, blast
furnaces could grow far larger than with charcoal.

The oven needs no energy: as in a real coke oven, the coal heats itself. While it works, the seams of the
oven door glow and the peep holes flicker, and its fumes leave through the Exhaust Port (see [Exhaust](#exhaust)).

## Crafting

<RecipeFor id="coking_oven" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/coking_oven_structure.snbt" />
</GameScene>

The Coking Oven is 5 × 4 × 3 blocks (width × height × depth):

- the oven of <ItemLink id="fabcore:refractory_bricks" />
- two doors of <ItemLink id="fabcore:riveted_iron_casing" /> at the front
- on top the chimney: an <ItemLink id="fabcore:exhaust_port" /> between two bricks

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Any of the Refractory Bricks and of the casing may be a hatch, as many as you like, of every kind. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:coking_oven" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/coking_oven_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="4" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The controller in front shows which machine it is.

## Exhaust

The Coking Oven's fumes leave through the Exhaust Port. Lead them away with an Exhaust Stack of Mekanism Diesel Generators
in the open air, on the port or at the end of Exhaust Pipes, see [Exhaust](../mechanics/exhaust.md). Otherwise they collect where they
escape: everyone within 6 blocks gets Nausea, Weakness and Poison while the machine works.

## Inputs and outputs

- 1 input slot
- 2 output slots
- 1 output tank of 8000 mB for coal tar

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="minecraft:coal" /> | <ItemLink id="ftbmaterials:coal_coke_gem" />, 25 % <ItemLink id="fabcore:carbon_black" />, 100 mB Coal Tar | 15 s |

Carbon black is for the [Rubber Mixing Mill](rubber_mixing_mill.md). Coal tar gives Frother and Ammonium Chloride in the
[Leaching Plant](leaching_plant.md) and the Phenolic Board in the
[Vulcanizer](vulcanizer.md).

Next: [Sinter Plant](sinter_plant.md), [Blast Furnace](blast_furnace.md)

Production lines: [Steel](../lines/steel.md), [Rubber](../lines/rubber.md)
