---
navigation:
  parent: machine_groups/chip_production.md
  title: Spin Coater
  icon: fabcore:spin_coater
  position: 6
item_ids:
  - fabcore:spin_coater
since: "0.24.0"
---

# Spin Coater

The Spin Coater spreads Photoresist on the wafers: four Oxidized Wafers become four Coated Wafers.

## How it works

Photoresist is a liquid that changes where light falls on it. A drop of it goes on the middle of the wafer, and the wafer spins thousands of times a minute: the liquid runs outwards into a perfectly even film, and the rest flies off into the bowl. A short bake then dries the film.

The Spin Coater runs on FE and takes Photoresist.

## Crafting

<RecipeFor id="spin_coater" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/spin_coater_structure.snbt" />
</GameScene>

The Spin Coater is 3 × 5 × 3 blocks (width × height × depth):

- a base and the bowl of <ItemLink id="fabcore:titanium_casing" />, with the chuck, an <ItemLink id="create:industrial_iron_block" />, in its middle
- a hood of <ItemLink id="minecraft:yellow_stained_glass" />: Photoresist must not see blue light
- the cover of <ItemLink id="fabcore:titanium_casing" />, with the resist tank, a <ItemLink id="ftbmaterials:steel_block" />, on top

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:spin_coater" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/spin_coater_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="5" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 input tank of 8000 mB
- 1 output slot
- FE storage of 819 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="fabcore:oxidized_wafer" /> + 50 mB Photoresist | 4 <ItemLink id="fabcore:coated_wafer" /> | 8 s | 4096 FE/t |

Before: [Oxidation Furnace](oxidation_furnace.md) · After: [Lithography Stepper](lithography_stepper.md)

Production lines: [Silicon and Chips](../lines/chips.md)
