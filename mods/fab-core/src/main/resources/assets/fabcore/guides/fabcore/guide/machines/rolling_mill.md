---
navigation:
  parent: machine_groups/shaping.md
  title: Rolling Mill
  icon: fabcore:rolling_mill
  position: 6
item_ids:
  - fabcore:rolling_mill
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Rolling Mill

The Rolling Mill rolls ingots into plates and rods into wire, from copper to titanium, and steel plates into beams.
It squeezes where a
smith would strike.

## How it works

In a rolling mill, metal is passed between two turning rolls that are set closer together than the metal is thick. The
rolls grip it, pull it through and squeeze it thinner and longer. It goes through again and again, each time with the
rolls a little closer, until it has the wanted thickness. Long thin work rolls make the most exact sheet, but they would
bend under the force. So in a four-high stand each work roll is backed by a much thicker backup roll. A big motor drives
the rolls through a pinion stand, which splits the drive between the upper and lower roll.

Rods are rolled into wire the same way, through rolls with grooves of shrinking size.

The Rolling Mill runs on FE. While it works, the work and backup rolls and the roller tables turn, and the
status light pulses.

## Crafting

<RecipeFor id="rolling_mill" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/rolling_mill_structure.snbt" />
</GameScene>

The Rolling Mill is 7 × 4 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:aluminium_casing" />
- three roll stands of <ItemLink id="fabcore:aluminium_casing" />, each with two rolls of <ItemLink id="create:industrial_iron_block" />

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Aluminium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:rolling_mill" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/rolling_mill_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="4" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 output slot
- FE storage of 204 800 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="ftbmaterials:steel_ingot" /> | <ItemLink id="ftbmaterials:steel_plate" /> | 4 s | 1024 FE/t |
| <ItemLink id="ftbmaterials:aluminum_ingot" /> | <ItemLink id="ftbmaterials:aluminum_plate" /> | 3 s | 1024 FE/t |
| <ItemLink id="ftbmaterials:titanium_ingot" /> | <ItemLink id="ftbmaterials:titanium_plate" /> | 6 s | 1024 FE/t |
| <ItemLink id="ftbmaterials:steel_rod" /> | 2 <ItemLink id="ftbmaterials:steel_wire" /> | 4 s | 768 FE/t |
| <ItemLink id="ftbmaterials:aluminum_rod" /> | 2 <ItemLink id="ftbmaterials:aluminum_wire" /> | 3 s | 768 FE/t |
| <ItemLink id="ftbmaterials:titanium_rod" /> | 2 <ItemLink id="ftbmaterials:titanium_wire" /> | 6 s | 768 FE/t |
| <ItemLink id="minecraft:copper_ingot" /> | <ItemLink id="ftbmaterials:copper_plate" /> | 3 s | 1024 FE/t |
| <ItemLink id="minecraft:iron_ingot" /> | <ItemLink id="ftbmaterials:iron_plate" /> | 3 s | 1024 FE/t |
| <ItemLink id="ftbmaterials:bronze_ingot" /> | <ItemLink id="ftbmaterials:bronze_plate" /> | 3 s | 1024 FE/t |
| <ItemLink id="ftbmaterials:copper_rod" /> | 2 <ItemLink id="ftbmaterials:copper_wire" /> | 3 s | 768 FE/t |
| <ItemLink id="ftbmaterials:iron_rod" /> | 2 <ItemLink id="ftbmaterials:iron_wire" /> | 3 s | 768 FE/t |
| <ItemLink id="ftbmaterials:bronze_rod" /> | 2 <ItemLink id="ftbmaterials:bronze_wire" /> | 3 s | 768 FE/t |
| 2 <ItemLink id="ftbmaterials:steel_plate" /> | <ItemLink id="fabcore:steel_beam" /> | 5 s | 1024 FE/t |

Before: [Vacuum Remelter](vacuum_remelter.md), [Bessemer Converter](bessemer_converter.md), [Electrolytic Cell](electrolytic_cell.md)

Production lines: [Aluminium](../lines/aluminium.md), [Titanium](../lines/titanium.md)
