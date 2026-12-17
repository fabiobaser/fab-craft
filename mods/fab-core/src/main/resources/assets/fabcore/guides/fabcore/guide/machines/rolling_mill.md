---
navigation:
  parent: stage-6.md
  title: Rolling Mill
  icon: fabcore:rolling_mill
  position: 6
item_ids:
  - fabcore:rolling_mill
---

# Rolling Mill

The Rolling Mill rolls steel, aluminium and titanium ingots into plates, and rods into wire.

## How it works

In a rolling mill, metal is passed between two turning rolls that are set closer together than the metal is thick. The
rolls grip it, pull it through and squeeze it thinner and longer. It goes through again and again, each time with the
rolls a little closer, until it has the wanted thickness. Long thin work rolls make the most exact sheet, but they would
bend under the force. So in a four-high stand each work roll is backed by a much thicker backup roll. A big motor drives
the rolls through a pinion stand, which splits the drive between the upper and lower roll.

Rods are rolled into wire the same way, through rolls with grooves of shrinking size.

In the game, the Rolling Mill runs on FE. While it works, the work and backup rolls and the roller tables turn, and the
status light pulses.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/rolling_mill_structure.snbt" />
</GameScene>

The Rolling Mill is 5 × 3 × 2 blocks (width × height × depth), all <ItemLink id="fabcore:aluminium_casing" />.

Place the controller, <ItemLink id="fabcore:rolling_mill" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/rolling_mill_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="3" z="2" />
</GameScene>

A four-high stand in the middle: two blue housings with work rolls and backup rolls, the entry and exit roller tables
to the west and east, and the pinion stand, the motor and the power cabinet at the back. While working, the rolls turn.

## Inputs and outputs

- 1 input slot
- 1 output slot
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="ftbmaterials:steel_ingot" /> | <ItemLink id="ftbmaterials:steel_plate" /> | 4 s | 128 FE/t |
| <ItemLink id="ftbmaterials:aluminum_ingot" /> | <ItemLink id="ftbmaterials:aluminum_plate" /> | 3 s | 128 FE/t |
| <ItemLink id="ftbmaterials:titanium_ingot" /> | <ItemLink id="ftbmaterials:titanium_plate" /> | 6 s | 128 FE/t |
| <ItemLink id="ftbmaterials:steel_rod" /> | 2 <ItemLink id="ftbmaterials:steel_wire" /> | 4 s | 96 FE/t |
| <ItemLink id="ftbmaterials:aluminum_rod" /> | 2 <ItemLink id="ftbmaterials:aluminum_wire" /> | 3 s | 96 FE/t |
| <ItemLink id="ftbmaterials:titanium_rod" /> | 2 <ItemLink id="ftbmaterials:titanium_wire" /> | 6 s | 96 FE/t |

Before: [Vacuum Remelter](vacuum_remelter.md), [Converter](converter.md), [Electrolytic Cell](electrolytic_cell.md)
