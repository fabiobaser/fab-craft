---
navigation:
  parent: machine_groups/shaping.md
  title: Extrusion Press
  icon: fabcore:extrusion_press
  position: 5
item_ids:
  - fabcore:extrusion_press
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Extrusion Press

The Extrusion Press presses ingots into rods (iron, steel, aluminium, titanium), and blocks of aluminium into aluminium profiles.
Metal flows like dough if you push hard enough. You have to push very hard.

## How it works

Extrusion works like squeezing a tube of toothpaste. A block of aluminium, the billet, is heated to about 450 °C. At
that heat it is still solid but soft. It is put into a strong steel container, and a hydraulic ram pushes it with
thousands of tonnes of force against a steel plate with a shaped hole, the die. The metal flows through the hole and
comes out on the other side as a long bar with exactly the cross-section of the hole: a frame profile, a rail, a tube.
The profile runs out onto a table, cools and is cut to length. Aluminium is ideal for this because it flows easily when
hot.

The press runs on FE. While it works, the ram pushes slowly into the container, the profile grows out of
the die, and the ram returns.

## Crafting

<RecipeFor id="extrusion_press" />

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
</GameScene>

Formed, the machine keeps its blocks. The Steel Casing blocks join into one frame: the bevelled edge stays only around
the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 output slot
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="ftbmaterials:aluminum_block" /> | 18 <ItemLink id="fabcore:aluminium_profile" /> | 30 s | 128 FE/t |
| <ItemLink id="minecraft:iron_ingot" /> | 2 <ItemLink id="ftbmaterials:iron_rod" /> | 3 s | 128 FE/t |
| <ItemLink id="ftbmaterials:steel_ingot" /> | 2 <ItemLink id="ftbmaterials:steel_rod" /> | 4 s | 128 FE/t |
| <ItemLink id="ftbmaterials:aluminum_ingot" /> | 2 <ItemLink id="ftbmaterials:aluminum_rod" /> | 3 s | 128 FE/t |
| <ItemLink id="ftbmaterials:titanium_ingot" /> | 2 <ItemLink id="ftbmaterials:titanium_rod" /> | 6 s | 1024 FE/t |

Before: [Electrolytic Cell](electrolytic_cell.md)
