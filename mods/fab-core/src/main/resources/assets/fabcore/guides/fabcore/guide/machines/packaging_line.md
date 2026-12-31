---
navigation:
  parent: machine_groups/chip_production.md
  title: Packaging Line
  icon: fabcore:packaging_line
  position: 11
item_ids:
  - fabcore:packaging_line
since: "0.24.0"
---

# Packaging Line

The Packaging Line turns a Die into a chip: a Logic, Memory, Processor or Quantum Die becomes Logic Gates, a Memory Chip, a Processing Unit or a Quantum Chip.

## How it works

A die is too small and too fragile to be used as it is. A bonder glues it onto a lead frame, fine gold wires join its pads to the legs of the frame, and a press moulds it into a block of black epoxy. The legs are cut apart, bent and marked, and the chip is ready.

The Packaging Line runs on FE and takes a Lead Frame and Epoxy Resin.

## Crafting

<RecipeFor id="packaging_line" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/packaging_line_structure.snbt" />
</GameScene>

The Packaging Line is 7 × 3 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:titanium_casing" />
- three stations of <ItemLink id="fabcore:titanium_casing" />
- the belt of <ItemLink id="create:industrial_iron_block" /> through the stations
- <ItemLink id="minecraft:glass" /> over the belt between them

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:packaging_line" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/packaging_line_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="3" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 input tank of 8000 mB
- 1 output slot
- FE storage of 819 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="fabcore:die" /> (Logic) + <ItemLink id="fabcore:lead_frame" /> + 50 mB Epoxy Resin | <ItemLink id="fabcore:logic_gates" /> | 6 s | 4096 FE/t |
| <ItemLink id="fabcore:die" /> (Memory) + <ItemLink id="fabcore:lead_frame" /> + 50 mB Epoxy Resin | <ItemLink id="fabcore:memory_chip" /> | 6 s | 4096 FE/t |
| <ItemLink id="fabcore:die" /> (Processor) + <ItemLink id="fabcore:lead_frame" /> + 50 mB Epoxy Resin | <ItemLink id="fabcore:processing_unit" /> | 6 s | 4096 FE/t |
| <ItemLink id="fabcore:die" /> (Quantum) + <ItemLink id="fabcore:lead_frame" /> + 50 mB Epoxy Resin | <ItemLink id="fabcore:quantum_chip" /> | 6 s | 4096 FE/t |

Before: [Wafer Saw](wafer_saw.md) · After: [Assembler](assembler.md)

Production lines: [Silicon and Chips](../lines/chips.md)
