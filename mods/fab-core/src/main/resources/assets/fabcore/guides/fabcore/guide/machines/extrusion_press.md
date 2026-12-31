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
  Gears and blades: "0.36.0"
---

# Extrusion Press

The Extrusion Press presses ingots into rods, and blocks of aluminium into aluminium profiles. With a mould in it, it
presses gears or blades.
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

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/extrusion_press_structure.snbt" />
</GameScene>

The Extrusion Press is 7 × 3 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:steel_casing" />
- the press and the frame of the die, both of <ItemLink id="fabcore:steel_casing" />
- between them the ram of <ItemLink id="create:industrial_iron_block" /> with <ItemLink id="ftbmaterials:steel_block" /> above it
- the run-out of <ItemLink id="create:industrial_iron_block" /> behind the die

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Steel Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:extrusion_press" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/extrusion_press_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="3" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around
the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots, one of them for a mould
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
| <ItemLink id="minecraft:copper_ingot" /> | 2 <ItemLink id="ftbmaterials:copper_rod" /> | 3 s | 128 FE/t |
| <ItemLink id="ftbmaterials:bronze_ingot" /> | 2 <ItemLink id="ftbmaterials:bronze_rod" /> | 3 s | 128 FE/t |
| 4 <ItemLink id="minecraft:copper_ingot" /> + <ItemLink id="fabcore:gear_mould" /> (not used up) | <ItemLink id="ftbmaterials:copper_gear" /> | 8 s | 128 FE/t |
| 2 <ItemLink id="minecraft:copper_ingot" /> + <ItemLink id="fabcore:blade_mould" /> (not used up) | <ItemLink id="ftbmaterials:copper_blade" /> | 4 s | 128 FE/t |
| 4 <ItemLink id="ftbmaterials:bronze_ingot" /> + <ItemLink id="fabcore:gear_mould" /> (not used up) | <ItemLink id="ftbmaterials:bronze_gear" /> | 8 s | 128 FE/t |
| 2 <ItemLink id="ftbmaterials:bronze_ingot" /> + <ItemLink id="fabcore:blade_mould" /> (not used up) | <ItemLink id="ftbmaterials:bronze_blade" /> | 4 s | 128 FE/t |
| 4 <ItemLink id="minecraft:iron_ingot" /> + <ItemLink id="fabcore:gear_mould" /> (not used up) | <ItemLink id="ftbmaterials:iron_gear" /> | 8 s | 128 FE/t |
| 2 <ItemLink id="minecraft:iron_ingot" /> + <ItemLink id="fabcore:blade_mould" /> (not used up) | <ItemLink id="ftbmaterials:iron_blade" /> | 4 s | 128 FE/t |
| 4 <ItemLink id="ftbmaterials:steel_ingot" /> + <ItemLink id="fabcore:gear_mould" /> (not used up) | <ItemLink id="ftbmaterials:steel_gear" /> | 8 s | 128 FE/t |
| 4 <ItemLink id="ftbmaterials:aluminum_ingot" /> + <ItemLink id="fabcore:gear_mould" /> (not used up) | <ItemLink id="ftbmaterials:aluminum_gear" /> | 8 s | 128 FE/t |
| 2 <ItemLink id="ftbmaterials:aluminum_ingot" /> + <ItemLink id="fabcore:blade_mould" /> (not used up) | <ItemLink id="ftbmaterials:aluminum_blade" /> | 4 s | 128 FE/t |
| 4 <ItemLink id="ftbmaterials:titanium_ingot" /> + <ItemLink id="fabcore:gear_mould" /> (not used up) | <ItemLink id="ftbmaterials:titanium_gear" /> | 8 s | 1024 FE/t |
| 2 <ItemLink id="ftbmaterials:titanium_ingot" /> + <ItemLink id="fabcore:blade_mould" /> (not used up) | <ItemLink id="ftbmaterials:titanium_blade" /> | 4 s | 1024 FE/t |

## Gears and blades

Put a <ItemLink id="fabcore:gear_mould" /> or a <ItemLink id="fabcore:blade_mould" /> into the press next to the ingots. The mould stays in
the machine and does not wear out. While a mould is in it, the press makes only what the mould shapes: it waits for enough
ingots and makes no rods or profiles. Take the mould out for those, or build a second press.

Before: [Electrolytic Cell](electrolytic_cell.md)
