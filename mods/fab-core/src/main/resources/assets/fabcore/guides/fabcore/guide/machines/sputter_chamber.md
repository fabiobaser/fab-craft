---
navigation:
  parent: machine_groups/chip_production.md
  title: Sputter Chamber
  icon: fabcore:sputter_chamber
  position: 10
item_ids:
  - fabcore:sputter_chamber
since: "0.24.0"
---

# Sputter Chamber

The Sputter Chamber lays the metal wiring on the wafers: four Doped Wafers become four Metallized Wafers, the finished wafers.

## How it works

In a vacuum chamber, argon is turned into a glowing plasma. Its ions hit a plate of aluminium and knock atoms out of it, which settle on the wafer as a thin, even metal film. Etched like the layers before, it becomes the wires that join the transistors.

The Sputter Chamber runs on FE and takes an aluminium nugget and argon. The plasma glows in its view ports while it works.

## Crafting

<RecipeFor id="sputter_chamber" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/sputter_chamber_structure.snbt" />
</GameScene>

The Sputter Chamber is 5 × 4 × 5 blocks (width × height × depth) of <ItemLink id="fabcore:titanium_casing" />. The 18 blocks inside may be anything, also air.

Place the controller, <ItemLink id="fabcore:sputter_chamber" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/sputter_chamber_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Titanium Casing blocks join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 input gas tank of 16000 mB
- 1 output slot
- FE storage of 4 915 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="fabcore:doped_wafer" /> (Logic) + aluminium nugget + 10 mB Argon | 4 <ItemLink id="fabcore:metallized_wafer" /> (Logic) | 15 s | 24576 FE/t |
| 4 <ItemLink id="fabcore:doped_wafer" /> (Memory) + aluminium nugget + 10 mB Argon | 4 <ItemLink id="fabcore:metallized_wafer" /> (Memory) | 15 s | 24576 FE/t |
| 4 <ItemLink id="fabcore:doped_wafer" /> (Processor) + aluminium nugget + 10 mB Argon | 4 <ItemLink id="fabcore:metallized_wafer" /> (Processor) | 15 s | 24576 FE/t |
| 4 <ItemLink id="fabcore:doped_wafer" /> (Quantum) + aluminium nugget + 10 mB Argon | 4 <ItemLink id="fabcore:metallized_wafer" /> (Quantum) | 15 s | 24576 FE/t |

Before: [Ion Implanter](ion_implanter.md) · After: [Wafer Saw](wafer_saw.md)

Production lines: [Silicon and Chips](../lines/chips.md)
