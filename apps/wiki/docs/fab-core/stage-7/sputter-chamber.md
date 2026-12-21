---
title: Sputter Chamber
sidebar_position: 27
since: "0.24.0"
items:
  - fabcore:sputter_chamber
---

The Sputter Chamber lays the metal wiring on the wafers: four Doped Wafers become four Metallized Wafers, the finished wafers.

## How it works

In a vacuum chamber, argon is turned into a glowing plasma. Its ions hit a plate of aluminium and knock atoms out of it, which settle on the wafer as a thin, even metal film. Etched like the layers before, it becomes the wires that join the transistors.

In the game, the Sputter Chamber runs on FE and takes an aluminium nugget and argon. The plasma glows in its view ports while it works.

## Crafting

<RecipeFor id="fabcore:sputter_chamber" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="./scenes/sputter_chamber_structure.snbt" />
</GameScene>

The Sputter Chamber is 5 × 4 × 5 blocks (width × height × depth) of <Item id="fabcore:titanium_casing" />. The 18 blocks inside may be anything, also air.

Place the controller, <Item id="fabcore:sputter_chamber" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="./scenes/sputter_chamber_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Titanium Casing blocks join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 input gas tank of 16000 mB
- 1 output slot
- FE storage of 153 600 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <Item id="fabcore:doped_wafer" /> (Logic) + aluminium nugget + 10 mB Argon | 4 <Item id="fabcore:metallized_wafer" /> (Logic) | 15 s | 768 FE/t |
| 4 <Item id="fabcore:doped_wafer" /> (Memory) + aluminium nugget + 10 mB Argon | 4 <Item id="fabcore:metallized_wafer" /> (Memory) | 15 s | 768 FE/t |
| 4 <Item id="fabcore:doped_wafer" /> (Processor) + aluminium nugget + 10 mB Argon | 4 <Item id="fabcore:metallized_wafer" /> (Processor) | 15 s | 768 FE/t |
| 4 <Item id="fabcore:doped_wafer" /> (Quantum) + aluminium nugget + 10 mB Argon | 4 <Item id="fabcore:metallized_wafer" /> (Quantum) | 15 s | 768 FE/t |

Before: [Ion Implanter](./ion-implanter.md) · After: [Wafer Saw](./wafer-saw.md)
