---
navigation:
  parent: machine_groups/polymers.md
  title: Rubber Mixing Mill
  icon: fabcore:rubber_mixing_mill
  position: 3
item_ids:
  - fabcore:rubber_mixing_mill
since: "0.15.0"
since_sections:
  Crafting: "0.18.0"
---

# Rubber Mixing Mill

The Rubber Mixing Mill kneads <ItemLink id="fabcore:raw_rubber" /> with sulfur and
<ItemLink id="fabcore:carbon_black" /> into <ItemLink id="fabcore:rubber_compound" />, which the
[Vulcanizer](vulcanizer.md) cures.
The carbon black is what makes rubber last. It is also what makes it black.

## How it works

A two-roll mill has two heavy rolls side by side that turn towards each other at slightly different speeds. The rubber
wraps round the front roll, and in the narrow gap between the rolls it is squeezed and torn again and again. The worker
cuts the band, folds it and feeds in the powders until they are evenly worked in. Sulfur is what later links the rubber
molecules in the Vulcanizer; carbon black makes the rubber tough and resistant to wear. Mills like this, driven by a
steam engine, have mixed rubber since the 1830s.

The Rubber Mixing Mill runs on steam alone, a Mekanism gas from the [Boiler](boiler.md); it needs no
electricity. While it works, its rolls turn.

## Crafting

<RecipeFor id="rubber_mixing_mill" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/rubber_mixing_mill_structure.snbt" />
</GameScene>

The Rubber Mixing Mill is 5 × 3 × 3 blocks (width × height × depth):

- a base and two side frames of <ItemLink id="fabcore:riveted_iron_casing" />
- between them two rolls of <ItemLink id="create:industrial_iron_block" />

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Riveted Iron Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:rubber_mixing_mill" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/rubber_mixing_mill_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="3" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 3 input slots
- 1 gas tank of 16 000 mB for steam (Mekanism gas)
- 1 output slot

Sulfur dust comes from sulfur ore through the [Jaw Crusher](jaw_crusher.md), carbon black from the
[Coking Oven](coking_oven.md).

## Recipes

| Input | Output | Time |
|---|---|---|
| 2 <ItemLink id="fabcore:raw_rubber" /> + <ItemLink id="ftbmaterials:sulfur_dust" /> + <ItemLink id="fabcore:carbon_black" /> + 250 mB Steam | 2 <ItemLink id="fabcore:rubber_compound" /> | 10 s |

Any sulfur dust works (the tag `c:dusts/sulfur`, also that of Mekanism).

Before: [Coagulation Vat](coagulation_vat.md). Next: [Vulcanizer](vulcanizer.md)

Production lines: [Rubber](../lines/rubber.md)
