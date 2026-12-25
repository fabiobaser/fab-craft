---
navigation:
  parent: machine_groups/ore_processing.md
  title: Jig Table
  icon: fabcore:jig_table
  position: 4
item_ids:
  - fabcore:jig_table
  - fabcore:jig_table_input
since: "0.9.0"
since_sections:
  Crafting: "0.18.0"
---

# Jig Table

The Jig Table cleans tin, zinc and lead chunks into clusters. The [Smelting Pit](smelting_pit.md) can melt the tin
clusters; zinc goes to the [Clay Kiln](clay_kiln.md) and lead to the [Roasting Kiln](roasting_kiln.md).
What is left after it is metal ore, and very little else.

## How it works

A jig is a box of water with a sieve in it. The ore lies on the sieve, and the sieve is jerked up and down many times a
minute. Each jerk lifts the grains in the water for a moment. When they settle again, heavy grains sink faster than light
ones. After many jerks the ore has sorted itself into layers: heavy ore at the bottom, light rock on top, where it is
skimmed off. Jigs were worked by hand with a lever, later by a water wheel through an eccentric.

The eccentric is driven by Create rotation. While it works, the rocker arm jerks the sieve up and down.

## Crafting

<RecipeFor id="jig_table" />

## Building it

<GameScene zoom="4.0" interactive={true}>
  <ImportStructure src="scenes/jig_table_structure.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

The Jig Table is 2 × 2 × 1 blocks (width × height × depth):

- Bottom right (west): the controller, <ItemLink id="fabcore:jig_table" />.
- Bottom left (east) and top right (west): <ItemLink id="fabcore:copper_bound_planks" />.
- Top left (east): the rotation input, <ItemLink id="fabcore:jig_table_input" />.

Right and left are seen from the front. Connect Create rotation to the rotation input from the side. It forms by itself.

## Formed

<GameScene zoom="4.0" interactive={true}>
  <ImportStructure src="scenes/jig_table_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="2" y="2" z="1" />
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
| <ItemLink id="ftbmaterials:tin_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:tin_cluster" />, 20 % <ItemLink id="minecraft:gravel" /> | 4 s |
| <ItemLink id="ftbmaterials:zinc_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:zinc_cluster" />, 20 % <ItemLink id="minecraft:gravel" /> | 4 s |
| <ItemLink id="ftbmaterials:lead_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:lead_cluster" />, 20 % <ItemLink id="minecraft:gravel" /> | 4 s |

Before: [Washing Trommel](washing_trommel.md), [Stamp Mill](stamp_mill.md). Next: [Smelting Pit](smelting_pit.md),
[Clay Kiln](clay_kiln.md), [Roasting Kiln](roasting_kiln.md)

Production lines: [Bronze](../lines/bronze.md), [Zinc, Lead, Osmium and Uranium](../lines/other_metals.md)
