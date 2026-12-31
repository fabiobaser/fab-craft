---
navigation:
  parent: machine_groups/chip_production.md
  title: Lapping Machine
  icon: fabcore:lapping_machine
  position: 4
item_ids:
  - fabcore:lapping_machine
since: "0.24.0"
---

# Lapping Machine

The Lapping Machine grinds the sawn wafers flat and smooth: four Silicon Wafers become four Polished Wafers. Flat is meant more strictly here than you are used to.

## How it works

Sawing leaves marks and bends in the slices. A lapping machine presses the wafers in carriers onto a large turning plate, while a slurry of water and a hard abrasive powder grinds away the damaged layer. A finer polish follows, until the surface is flatter than a mirror: the light of the lithography would blur on the smallest bump.

The Lapping Machine runs on FE and uses Alumina as the abrasive and water.

## Crafting

<RecipeFor id="lapping_machine" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/lapping_machine_structure.snbt" />
</GameScene>

The Lapping Machine is 5 × 3 × 5 blocks (width × height × depth):

- a round base of <ItemLink id="fabcore:titanium_casing" />
- the lapping plate of <ItemLink id="create:industrial_iron_block" /> on it
- the arm of <ItemLink id="fabcore:titanium_casing" />, which reaches over the plate from behind

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:lapping_machine" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/lapping_machine_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="3" z="5" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 input tank of 8000 mB
- 1 output slot
- FE storage of 1 228 800 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="fabcore:silicon_wafer" /> + <ItemLink id="fabcore:alumina" /> + 200 mB Water | 4 <ItemLink id="fabcore:polished_wafer" /> | 12 s | 6144 FE/t |

Before: [Wafer Saw](wafer_saw.md) · After: [Oxidation Furnace](oxidation_furnace.md)

Production lines: [Silicon and Chips](../lines/chips.md)
