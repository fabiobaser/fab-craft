---
title: Ion Implanter
sidebar_position: 26
since: "0.24.0"
items:
  - fabcore:ion_implanter
---

The Ion Implanter dopes the etched wafers with phosphorus and boron, which makes the silicon conduct in the right places: four Etched Wafers become four Doped Wafers.

## How it works

An ion source turns phosphorus or boron into charged atoms. A strong magnet bends their beam and lets only the wanted atoms through, an electric field speeds them up, and they shoot into the wafer where the etched pattern leaves the silicon bare. Each kind of doping makes the silicon carry current in a different way; where both meet, a transistor forms.

In the game, the Ion Implanter runs on FE and takes Phosphorus and Boron. Quantum wafers also need platinum.

## Crafting

<RecipeFor id="fabcore:ion_implanter" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="./scenes/ion_implanter_structure.snbt" />
</GameScene>

The Ion Implanter is 7 × 4 × 4 blocks (width × height × depth) of <Item id="fabcore:titanium_casing" />. The 20 blocks inside may be anything, also air.

Place the controller, <Item id="fabcore:ion_implanter" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="./scenes/ion_implanter_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Titanium Casing blocks join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 4 input slots
- 1 output slot
- FE storage of 409 600 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <Item id="fabcore:etched_wafer" /> (Logic) + <Item id="fabcore:phosphorus" /> + <Item id="fabcore:boron" /> | 4 <Item id="fabcore:doped_wafer" /> (Logic) | 20 s | 1024 FE/t |
| 4 <Item id="fabcore:etched_wafer" /> (Memory) + <Item id="fabcore:phosphorus" /> + <Item id="fabcore:boron" /> | 4 <Item id="fabcore:doped_wafer" /> (Memory) | 20 s | 1024 FE/t |
| 4 <Item id="fabcore:etched_wafer" /> (Processor) + <Item id="fabcore:phosphorus" /> + <Item id="fabcore:boron" /> | 4 <Item id="fabcore:doped_wafer" /> (Processor) | 20 s | 1024 FE/t |
| 4 <Item id="fabcore:etched_wafer" /> (Quantum) + <Item id="fabcore:phosphorus" /> + <Item id="fabcore:boron" /> + 2 platinum nuggets | 4 <Item id="fabcore:doped_wafer" /> (Quantum) | 30 s | 2048 FE/t |

Before: [Wet Bench](./wet-bench.md) · After: [Sputter Chamber](./sputter-chamber.md)
