---
navigation:
  parent: machine_groups/chip_production.md
  title: Ion Implanter
  icon: fabcore:ion_implanter
  position: 9
item_ids:
  - fabcore:ion_implanter
since: "0.24.0"
---

# Ion Implanter

The Ion Implanter dopes the etched wafers with phosphorus and boron, which makes the silicon conduct in the right places: four Etched Wafers become four Doped Wafers.

## How it works

An ion source turns phosphorus or boron into charged atoms. A strong magnet bends their beam and lets only the wanted atoms through, an electric field speeds them up, and they shoot into the wafer where the etched pattern leaves the silicon bare. Each kind of doping makes the silicon carry current in a different way; where both meet, a transistor forms.

The Ion Implanter runs on FE and takes Phosphorus and Boron. Quantum wafers also need platinum.

## Crafting

<RecipeFor id="ion_implanter" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/ion_implanter_structure.snbt" />
</GameScene>

The Ion Implanter is 7 × 4 × 4 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:titanium_casing" />
- on the right as seen from the front the wafer chamber of <ItemLink id="fabcore:titanium_casing" /> with a window of <ItemLink id="minecraft:glass" />
- on the left the magnet of <ItemLink id="minecraft:copper_block" />, which bends the beam, and behind it the ion source of <ItemLink id="fabcore:titanium_casing" />: weathered and waxed copper does too
- the beam tube of <ItemLink id="ftbmaterials:steel_block" /> between magnet and chamber

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:ion_implanter" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/ion_implanter_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="4" z="4" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 4 input slots
- 1 output slot
- FE storage of 13 107 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="fabcore:etched_wafer" /> (Logic) + <ItemLink id="fabcore:phosphorus" /> + <ItemLink id="fabcore:boron" /> | 4 <ItemLink id="fabcore:doped_wafer" /> (Logic) | 20 s | 32768 FE/t |
| 4 <ItemLink id="fabcore:etched_wafer" /> (Memory) + <ItemLink id="fabcore:phosphorus" /> + <ItemLink id="fabcore:boron" /> | 4 <ItemLink id="fabcore:doped_wafer" /> (Memory) | 20 s | 32768 FE/t |
| 4 <ItemLink id="fabcore:etched_wafer" /> (Processor) + <ItemLink id="fabcore:phosphorus" /> + <ItemLink id="fabcore:boron" /> | 4 <ItemLink id="fabcore:doped_wafer" /> (Processor) | 20 s | 32768 FE/t |
| 4 <ItemLink id="fabcore:etched_wafer" /> (Quantum) + <ItemLink id="fabcore:phosphorus" /> + <ItemLink id="fabcore:boron" /> + 2 platinum nuggets | 4 <ItemLink id="fabcore:doped_wafer" /> (Quantum) | 30 s | 65536 FE/t |

Before: [Wet Bench](wet_bench.md) · After: [Sputter Chamber](sputter_chamber.md)

Production lines: [Silicon and Chips](../lines/chips.md)
