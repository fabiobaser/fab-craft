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

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/spin_coater_structure.snbt" />
</GameScene>

The Spin Coater is 3 × 4 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:titanium_casing" />. The 2 blocks inside may be anything, also air.

Place the controller, <ItemLink id="fabcore:spin_coater" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/spin_coater_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Titanium Casing blocks join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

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
