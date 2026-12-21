---
title: Wet Bench
sidebar_position: 25
since: "0.24.0"
items:
  - fabcore:wet_bench
---

The Wet Bench etches the exposed pattern into the wafers: four Exposed Wafers become four Etched Wafers of the same type.

## How it works

After the exposure, a developer washes the lit photoresist away. Where the glass layer is now bare, hydrofluoric acid eats it away, while the resist protects the rest. A robot dips the wafers in their cassette from bath to bath: developer, rinse, acid, rinse.

In the game, the Wet Bench runs on FE and takes Hydrofluoric Acid from Mekanism.

## Crafting

<RecipeFor id="fabcore:wet_bench" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="./scenes/wet_bench_structure.snbt" />
</GameScene>

The Wet Bench is 7 × 3 × 3 blocks (width × height × depth) of <Item id="fabcore:titanium_casing" />. The 5 blocks inside may be anything, also air.

Place the controller, <Item id="fabcore:wet_bench" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="./scenes/wet_bench_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Titanium Casing blocks join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 input gas tank of 16000 mB
- 1 output slot
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <Item id="fabcore:exposed_wafer" /> (Logic) + 50 mB Hydrofluoric Acid | 4 <Item id="fabcore:etched_wafer" /> (Logic) | 10 s | 128 FE/t |
| 4 <Item id="fabcore:exposed_wafer" /> (Memory) + 50 mB Hydrofluoric Acid | 4 <Item id="fabcore:etched_wafer" /> (Memory) | 10 s | 128 FE/t |
| 4 <Item id="fabcore:exposed_wafer" /> (Processor) + 50 mB Hydrofluoric Acid | 4 <Item id="fabcore:etched_wafer" /> (Processor) | 10 s | 128 FE/t |
| 4 <Item id="fabcore:exposed_wafer" /> (Quantum) + 50 mB Hydrofluoric Acid | 4 <Item id="fabcore:etched_wafer" /> (Quantum) | 10 s | 128 FE/t |

Before: [Lithography Stepper](./lithography-stepper.md) · After: [Ion Implanter](./ion-implanter.md)
