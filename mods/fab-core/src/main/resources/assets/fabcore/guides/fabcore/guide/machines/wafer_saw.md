---
navigation:
  parent: machine_groups/chip_production.md
  title: Wafer Saw
  icon: fabcore:wafer_saw
  position: 3
item_ids:
  - fabcore:wafer_saw
since: "0.24.0"
---

# Wafer Saw

The Wafer Saw slices a silicon boule into eight Silicon Wafers, the first step of the chip production, and at the end cuts a finished wafer into eight Dies.

## How it works

A silicon boule is a single crystal as long as an arm. A saw with a thin wire or a blade edged with diamond cuts it into slices less than a millimetre thick, while water cools the cut and washes the dust away. At the end of the production the same kind of saw cuts the finished wafer along the lines between the chips, and each piece, a die, becomes one chip.

The Wafer Saw runs on FE and needs water. A Die keeps the type of its wafer.

## Crafting

<RecipeFor id="wafer_saw" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/wafer_saw_structure.snbt" />
</GameScene>

The Wafer Saw is 5 × 3 × 3 blocks (width × height × depth):

- a housing of <ItemLink id="fabcore:titanium_casing" />
- windows of <ItemLink id="minecraft:glass" /> at the front and in the roof
- inside the boule of <ItemLink id="minecraft:smooth_quartz" /> and the saw, an <ItemLink id="create:industrial_iron_block" />

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:wafer_saw" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/wafer_saw_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="3" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 input tank of 8000 mB
- 1 output slot
- FE storage of 1 638 400 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="fabcore:silicon_boule" /> + 250 mB Water | 8 <ItemLink id="fabcore:silicon_wafer" /> | 10 s | 8192 FE/t |
| <ItemLink id="fabcore:metallized_wafer" /> (Logic) + 100 mB Water | 8 <ItemLink id="fabcore:die" /> (Logic) | 8 s | 8192 FE/t |
| <ItemLink id="fabcore:metallized_wafer" /> (Memory) + 100 mB Water | 8 <ItemLink id="fabcore:die" /> (Memory) | 8 s | 8192 FE/t |
| <ItemLink id="fabcore:metallized_wafer" /> (Processor) + 100 mB Water | 8 <ItemLink id="fabcore:die" /> (Processor) | 8 s | 8192 FE/t |
| <ItemLink id="fabcore:metallized_wafer" /> (Quantum) + 100 mB Water | 8 <ItemLink id="fabcore:die" /> (Quantum) | 8 s | 8192 FE/t |

Before: [Crystal Puller](crystal_puller.md) · After: [Lapping Machine](lapping_machine.md), [Packaging Line](packaging_line.md)

Production lines: [Silicon and Chips](../lines/chips.md)
