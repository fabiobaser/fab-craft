---
navigation:
  parent: machine_groups/chip_production.md
  title: Lithography Stepper
  icon: fabcore:lithography_stepper
  position: 7
item_ids:
  - fabcore:lithography_stepper
since: "0.24.0"
since_sections:
  Crafting: "0.32.0"
---

# Lithography Stepper

The Lithography Stepper projects the pattern of a chip onto the coated wafers. Its Photomask decides the type of the wafer: Logic, Memory, Processor or Quantum.

## How it works

The pattern of a chip is drawn on a photomask, a glass plate with a layer of chrome. The stepper shines ultraviolet light through the mask and a lens that makes the image smaller, onto one spot of the wafer. Then the stage moves the wafer one step and exposes the next spot, until the whole wafer is covered: step and repeat. The best of these machines are among the most precise things people have built.

The Lithography Stepper runs on FE. Put a Photomask in with the wafers: it is not used up. From here on, every wafer carries its type, and the machines after it keep it; the tooltip shows type and step.

## Crafting

<RecipeFor id="lithography_stepper" />

The <ItemLink id="fabcore:process_computer" /> comes from the ship: call another capsule of the
[Orbital Anchor](orbital_anchor.md)'s phase *Orbit Correction*.

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/lithography_stepper_structure.snbt" />
</GameScene>

The Lithography Stepper is 7 × 5 × 5 blocks (width × height × depth):

- the exposure room of <ItemLink id="fabcore:titanium_casing" /> with windows of <ItemLink id="minecraft:yellow_stained_glass" />: the wafers must not see blue light
- the lens column of <ItemLink id="create:industrial_iron_block" /> inside it
- the light source of <ItemLink id="create:industrial_iron_block" /> on top

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air. Iron Blocks do instead of the Industrial Iron.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:lithography_stepper" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/lithography_stepper_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="5" z="5" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 output slot
- FE storage of 6 553 600 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="fabcore:coated_wafer" /> + <ItemLink id="fabcore:logic_photomask" /> (not used up) | 4 <ItemLink id="fabcore:exposed_wafer" /> (Logic) | 20 s | 32768 FE/t |
| 4 <ItemLink id="fabcore:coated_wafer" /> + <ItemLink id="fabcore:memory_photomask" /> (not used up) | 4 <ItemLink id="fabcore:exposed_wafer" /> (Memory) | 20 s | 32768 FE/t |
| 4 <ItemLink id="fabcore:coated_wafer" /> + <ItemLink id="fabcore:processor_photomask" /> (not used up) | 4 <ItemLink id="fabcore:exposed_wafer" /> (Processor) | 20 s | 32768 FE/t |
| 4 <ItemLink id="fabcore:coated_wafer" /> + <ItemLink id="fabcore:quantum_photomask" /> (not used up) | 4 <ItemLink id="fabcore:exposed_wafer" /> (Quantum) | 20 s | 32768 FE/t |

Before: [Spin Coater](spin_coater.md) · After: [Wet Bench](wet_bench.md)

Production lines: [Silicon and Chips](../lines/chips.md)
