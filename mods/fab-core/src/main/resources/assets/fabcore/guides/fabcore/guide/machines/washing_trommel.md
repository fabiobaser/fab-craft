---
navigation:
  parent: machine_groups/ore_processing.md
  title: Washing Trommel
  icon: fabcore:washing_trommel
  position: 3
item_ids:
  - fabcore:washing_trommel
  - fabcore:washing_trommel_input
since: "0.9.0"
since_sections:
  Crafting: "0.18.0"
---

# Washing Trommel

The Washing Trommel washes gravel and sorts tin chunks out of it. It is the first machine of the tin chain.
Later it washes the dirty dust of the [Ball Mill](ball_mill.md) clean.
Tin ore
is heavy, gravel is not, and water knows the difference.

## How it works

A trommel is a long, slightly sloped drum that turns slowly. Gravel goes in at the high end. As the drum turns, the
gravel tumbles over and over, and water sprayed into the drum washes off clay and sand. The fine material falls through
holes in the drum wall, while the coarse pieces roll on to the low end. Tumbling and washing free the heavy grains of tin
ore, cassiterite, from the clay that sticks to them.

Tin was mostly won this way: from stream gravels, where cassiterite collects because it is heavy and does not weather.

The drum is turned by Create rotation. While it works, the copper-clad drum turns and water sprays from the
pipe.

## Crafting

<RecipeFor id="washing_trommel" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/washing_trommel_structure.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

The Washing Trommel is 3 × 2 × 2 blocks (width × height × depth):

- Bottom layer: 6 <ItemLink id="fabcore:copper_bound_planks" />, with the controller,
  <ItemLink id="fabcore:washing_trommel" />, in the middle of the front row.
- Top layer: the rotation input, <ItemLink id="fabcore:washing_trommel_input" />, at the front left (east) corner. The
  other five blocks may be anything, also air.

Connect Create rotation to the rotation input from the side. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/washing_trommel_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="2" z="2" />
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
| <ItemLink id="minecraft:gravel" /> + 100 mB Water | <ItemLink id="minecraft:sand" />, 25 % <ItemLink id="ftbmaterials:tin_chunk" />, 15 % <ItemLink id="minecraft:flint" /> | 5 s |
| <ItemLink id="ftbmaterials:iron_dirty_dust" /> + 100 mB Water | <ItemLink id="ftbmaterials:iron_dust" /> | 5 s |
| <ItemLink id="ftbmaterials:copper_dirty_dust" /> + 100 mB Water | <ItemLink id="ftbmaterials:copper_dust" /> | 5 s |
| <ItemLink id="ftbmaterials:gold_dirty_dust" /> + 100 mB Water | <ItemLink id="ftbmaterials:gold_dust" /> | 5 s |
| <ItemLink id="ftbmaterials:tin_dirty_dust" /> + 100 mB Water | <ItemLink id="ftbmaterials:tin_dust" /> | 5 s |
| <ItemLink id="ftbmaterials:zinc_dirty_dust" /> + 100 mB Water | <ItemLink id="ftbmaterials:zinc_dust" /> | 5 s |
| <ItemLink id="ftbmaterials:lead_dirty_dust" /> + 100 mB Water | <ItemLink id="ftbmaterials:lead_dust" /> | 5 s |
| <ItemLink id="ftbmaterials:osmium_dirty_dust" /> + 100 mB Water | <ItemLink id="ftbmaterials:osmium_dust" /> | 5 s |
| <ItemLink id="ftbmaterials:uranium_dirty_dust" /> + 100 mB Water | <ItemLink id="ftbmaterials:uranium_dust" /> | 5 s |

Next: [Jig Table](jig_table.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Bronze](../lines/bronze.md)
