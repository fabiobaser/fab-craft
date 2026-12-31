---
navigation:
  parent: machine_groups/chip_production.md
  title: Oxidation Furnace
  icon: fabcore:oxidation_furnace
  position: 5
item_ids:
  - fabcore:oxidation_furnace
since: "0.24.0"
---

# Oxidation Furnace

The Oxidation Furnace grows a thin glass layer on the wafers: four Polished Wafers become four Oxidized Wafers. Silicon grows its own insulator, and most of electronics rests on this courtesy.

## How it works

In a long quartz tube, heated to about 1000 °C, oxygen flows over the wafers. It joins with the silicon on the surface into silicon dioxide, a thin layer of glass that insulates and protects. Its thickness is set by the heat and the time, to a few billionths of a metre.

The Oxidation Furnace runs on FE and takes oxygen from Mekanism. Its heater zones glow while it works.

## Crafting

<RecipeFor id="oxidation_furnace" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/oxidation_furnace_structure.snbt" />
</GameScene>

The Oxidation Furnace is 7 × 4 × 3 blocks (width × height × depth):

- a housing of <ItemLink id="fabcore:titanium_casing" />
- behind windows of <ItemLink id="minecraft:glass" /> at the front the glowing tube of <ItemLink id="minecraft:magma_block" />
- two gas valves of <ItemLink id="create:industrial_iron_block" /> on top

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:oxidation_furnace" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/oxidation_furnace_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="4" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 input gas tank of 16000 mB
- 1 output slot
- FE storage of 3 276 800 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="fabcore:polished_wafer" /> + 100 mB Oxygen | 4 <ItemLink id="fabcore:oxidized_wafer" /> | 15 s | 16384 FE/t |

Before: [Lapping Machine](lapping_machine.md) · After: [Spin Coater](spin_coater.md)

Production lines: [Silicon and Chips](../lines/chips.md)
