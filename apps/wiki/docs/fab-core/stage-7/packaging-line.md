---
title: Packaging Line
sidebar_position: 29
since: "0.24.0"
items:
  - fabcore:packaging_line
---

The Packaging Line turns a Die into a chip: a Logic, Memory, Processor or Quantum Die becomes Logic Gates, a Memory Chip, a Processing Unit or a Quantum Chip.

## How it works

A die is too small and too fragile to be used as it is. A bonder glues it onto a lead frame, fine gold wires join its pads to the legs of the frame, and a press moulds it into a block of black epoxy. The legs are cut apart, bent and marked, and the chip is ready.

In the game, the Packaging Line runs on FE and takes a Lead Frame and Epoxy Resin.

## Crafting

<RecipeFor id="fabcore:packaging_line" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="./scenes/packaging_line_structure.snbt" />
</GameScene>

The Packaging Line is 7 × 3 × 3 blocks (width × height × depth) of <Item id="fabcore:titanium_casing" />. The 5 blocks inside may be anything, also air.

Place the controller, <Item id="fabcore:packaging_line" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="./scenes/packaging_line_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Titanium Casing blocks join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 input tank of 8000 mB
- 1 output slot
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <Item id="fabcore:die" /> (Logic) + <Item id="fabcore:lead_frame" /> + 50 mB Epoxy Resin | <Item id="fabcore:logic_gates" /> | 6 s | 128 FE/t |
| <Item id="fabcore:die" /> (Memory) + <Item id="fabcore:lead_frame" /> + 50 mB Epoxy Resin | <Item id="fabcore:memory_chip" /> | 6 s | 128 FE/t |
| <Item id="fabcore:die" /> (Processor) + <Item id="fabcore:lead_frame" /> + 50 mB Epoxy Resin | <Item id="fabcore:processing_unit" /> | 6 s | 128 FE/t |
| <Item id="fabcore:die" /> (Quantum) + <Item id="fabcore:lead_frame" /> + 50 mB Epoxy Resin | <Item id="fabcore:quantum_chip" /> | 6 s | 128 FE/t |

Before: [Wafer Saw](./wafer-saw.md) · After: [Assembler](../stage-5/assembler.md)
