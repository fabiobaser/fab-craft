---
navigation:
  parent: stage-5.md
  title: Extrusion Press
  icon: fabcore:extrusion_press
  position: 5
item_ids:
  - fabcore:extrusion_press
---

# Extrusion Press

The Extrusion Press presses aluminium ingots into aluminium profiles.

## How it works

Extrusion works like squeezing a tube of toothpaste. A block of aluminium, the billet, is heated to about 450 °C. At
that heat it is still solid but soft. It is put into a strong steel container, and a hydraulic ram pushes it with
thousands of tonnes of force against a steel plate with a shaped hole, the die. The metal flows through the hole and
comes out on the other side as a long bar with exactly the cross-section of the hole: a frame profile, a rail, a tube.
The profile runs out onto a table, cools and is cut to length. Aluminium is ideal for this because it flows easily when
hot.

In the game, the press runs on FE. While it works, the ram pushes slowly into the container, the profile grows out of
the die, and the ram returns.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/extrusion_press_structure.snbt" />
</GameScene>

The Extrusion Press is 5 × 3 × 2 blocks (width × height × depth), all <ItemLink id="fabcore:steel_casing" />.

Place the controller, <ItemLink id="fabcore:extrusion_press" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/extrusion_press_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="3" z="2" />
</GameScene>

A horizontal hydraulic press: the main cylinder at the west end, four tie rods to the die platen, the ram and the billet
container, the die at the east end with the profile coming out over the run-out table, and the blue hydraulic power
unit. While working, the ram pushes and the profile comes out.

## Inputs and outputs

- 1 input slot
- 1 output slot
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="ftbmaterials:aluminum_ingot" /> | 2 <ItemLink id="fabcore:aluminium_profile" /> | 6 s | 128 FE/t |

Before: [Electrolytic Cell](electrolytic_cell.md)
