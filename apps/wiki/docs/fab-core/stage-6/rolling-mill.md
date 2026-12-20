---
title: Rolling Mill
sidebar_position: 6
since: "0.10.0"
items:
  - fabcore:rolling_mill
---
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

## Crafting

<Since version="0.22.0" />

<RecipeFor id="fabcore:rolling_mill" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="./scenes/rolling_mill_structure.snbt" />
</GameScene>

The Rolling Mill is 5 × 3 × 2 blocks (width × height × depth), all <Item id="fabcore:aluminium_casing" />.

Place the controller, <Item id="fabcore:rolling_mill" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="./scenes/rolling_mill_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Aluminium Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 output slot
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <Item id="ftbmaterials:steel_ingot" /> | <Item id="ftbmaterials:steel_plate" /> | 4 s | 128 FE/t |
| <Item id="ftbmaterials:aluminum_ingot" /> | <Item id="ftbmaterials:aluminum_plate" /> | 3 s | 128 FE/t |
| <Item id="ftbmaterials:titanium_ingot" /> | <Item id="ftbmaterials:titanium_plate" /> | 6 s | 128 FE/t |
| <Item id="ftbmaterials:steel_rod" /> | 2 <Item id="ftbmaterials:steel_wire" /> | 4 s | 96 FE/t |
| <Item id="ftbmaterials:aluminum_rod" /> | 2 <Item id="ftbmaterials:aluminum_wire" /> | 3 s | 96 FE/t |
| <Item id="ftbmaterials:titanium_rod" /> | 2 <Item id="ftbmaterials:titanium_wire" /> | 6 s | 96 FE/t |

Before: [Vacuum Remelter](./vacuum-remelter.md), [Bessemer Converter](../stage-4/bessemer-converter.md), [Electrolytic Cell](../stage-5/electrolytic-cell.md)
