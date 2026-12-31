---
navigation:
  parent: machine_groups/chip_production.md
  title: Wet Bench
  icon: fabcore:wet_bench
  position: 8
item_ids:
  - fabcore:wet_bench
since: "0.24.0"
---

# Wet Bench

The Wet Bench etches the exposed pattern into the wafers: four Exposed Wafers become four Etched Wafers of the same type. The acid it works with goes through skin as well. The archive recommends gloves.

## How it works

After the exposure, a developer washes the lit photoresist away. Where the glass layer is now bare, hydrofluoric acid eats it away, while the resist protects the rest. A robot dips the wafers in their cassette from bath to bath: developer, rinse, acid, rinse.

The Wet Bench runs on FE and takes Hydrofluoric Acid from Mekanism.

## Crafting

<RecipeFor id="wet_bench" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/wet_bench_structure.snbt" />
</GameScene>

The Wet Bench is 7 × 4 × 3 blocks (width × height × depth):

- a bench of <ItemLink id="fabcore:titanium_casing" />, two layers high
- three baths in it, covered with <ItemLink id="minecraft:glass" />
- the back wall and the hood of <ItemLink id="fabcore:titanium_casing" />, with two posts of <ItemLink id="create:metal_girder" /> at the front of the hood

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Bars do instead of the Metal Girders.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:wet_bench" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/wet_bench_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="4" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 input gas tank of 16000 mB
- 1 output slot
- FE storage of 819 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="fabcore:exposed_wafer" /> (Logic) + 50 mB Hydrofluoric Acid | 4 <ItemLink id="fabcore:etched_wafer" /> (Logic) | 10 s | 4096 FE/t |
| 4 <ItemLink id="fabcore:exposed_wafer" /> (Memory) + 50 mB Hydrofluoric Acid | 4 <ItemLink id="fabcore:etched_wafer" /> (Memory) | 10 s | 4096 FE/t |
| 4 <ItemLink id="fabcore:exposed_wafer" /> (Processor) + 50 mB Hydrofluoric Acid | 4 <ItemLink id="fabcore:etched_wafer" /> (Processor) | 10 s | 4096 FE/t |
| 4 <ItemLink id="fabcore:exposed_wafer" /> (Quantum) + 50 mB Hydrofluoric Acid | 4 <ItemLink id="fabcore:etched_wafer" /> (Quantum) | 10 s | 4096 FE/t |

Before: [Lithography Stepper](lithography_stepper.md) · After: [Ion Implanter](ion_implanter.md)

Production lines: [Silicon and Chips](../lines/chips.md)
