---
navigation:
  parent: machine_groups/kilns.md
  title: Sinter Plant
  icon: fabcore:sinter_plant
  position: 5
item_ids:
  - fabcore:sinter_plant
since: "0.10.0"
since_sections:
  Crafting: "0.18.0"
  Exhaust: "0.20.0"
---

# Sinter Plant

The Sinter Plant bakes fine iron ore into porous lumps of sinter, the best feed for the
[Blast Furnace](blast_furnace.md). It also bakes osmium into ingots.
Dust thrown straight into the furnace would choke it.

## How it works

Fine ore would choke a blast furnace, so it is baked into lumps first. On a sinter strand, an endless chain of grate
pallets runs slowly along between two rails. A feed bin lays a bed of fine ore, flux and coke breeze on the pallets. Under
the ignition hood, burners light the coke on the surface. Fans in the windboxes under the strand then suck air down
through the bed, so the burning zone moves down through it while the pallets travel on. The heat fuses the grains at
their edges into a hard, porous cake, which breaks into lumps when the pallets tip over at the end of the strand.

Lime in the sinter is useful later: it is already mixed into the ore, so it melts into slag in the furnace more easily.

Osmium takes the same way for another reason. It melts only at about 3000 °C, and no furnace here gets that hot. But its
grains fuse at their edges long before they melt, so it is sintered and never becomes liquid.

The Sinter Plant needs no electricity: Compressed Air from the [Blowing Engine](blowing_engine.md) draws
the fire through the bed. While it works, the pallets run along the strand, the drive sprocket turns and the ignition
hood glows.

## Crafting

<RecipeFor id="sinter_plant" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/sinter_plant_structure.snbt" />
</GameScene>

The Sinter Plant is 5 × 3 × 3 blocks (width × height × depth):

- a base and two end walls of <ItemLink id="fabcore:riveted_iron_casing" />
- between them the bed of <ItemLink id="fabcore:refractory_bricks" />, with a drum of <ItemLink id="create:industrial_iron_block" /> at each end
- above it the hood of <ItemLink id="fabcore:riveted_iron_casing" />, with an <ItemLink id="fabcore:exhaust_port" /> in the middle

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Riveted Iron Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:sinter_plant" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/sinter_plant_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="3" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Exhaust

The Sinter Plant's fumes leave through the Exhaust Port. Lead them away with an Exhaust Stack of Mekanism Diesel Generators
in the open air, on the port or at the end of Exhaust Pipes, see [Exhaust](../mechanics/exhaust.md). Otherwise they collect where they
escape: everyone within 5 blocks gets Nausea and Weakness while the machine works.

## Inputs and outputs

- 3 input slots
- 1 fluid tank of 8000 mB for Compressed Air
- 1 output slot

## Recipes

| Input | Output | Time |
|---|---|---|
| 4 <ItemLink id="fabcore:iron_ore_fines" /> + <ItemLink id="fabcore:quicklime" /> + <ItemLink id="ftbmaterials:coal_coke_dust" /> + 200 mB Compressed Air | 3 <ItemLink id="fabcore:iron_sinter" /> | 10 s |
| 2 <ItemLink id="ftbmaterials:osmium_chunk" /> + <ItemLink id="fabcore:quicklime" /> + <ItemLink id="ftbmaterials:coal_coke_dust" /> + 200 mB Compressed Air | 2 <ItemLink id="ftbmaterials:osmium_ingot" /> | 10 s |
| 4 <ItemLink id="ftbmaterials:iron_dust" /> + <ItemLink id="fabcore:quicklime" /> + <ItemLink id="ftbmaterials:coal_coke_dust" /> + 200 mB Compressed Air | 4 <ItemLink id="fabcore:iron_sinter" /> | 10 s |
| 4 <ItemLink id="ftbmaterials:iron_clump" /> + <ItemLink id="fabcore:quicklime" /> + <ItemLink id="ftbmaterials:coal_coke_dust" /> + 200 mB Compressed Air | 4 <ItemLink id="fabcore:iron_sinter" /> | 10 s |
| 4 <ItemLink id="ftbmaterials:iron_crystal" /> + <ItemLink id="fabcore:quicklime" /> + <ItemLink id="ftbmaterials:coal_coke_dust" /> + 200 mB Compressed Air | 4 <ItemLink id="fabcore:iron_sinter" /> | 10 s |
| 2 <ItemLink id="ftbmaterials:osmium_dust" /> + <ItemLink id="fabcore:quicklime" /> + <ItemLink id="ftbmaterials:coal_coke_dust" /> + 200 mB Compressed Air | 2 <ItemLink id="ftbmaterials:osmium_ingot" /> | 10 s |
| 2 <ItemLink id="ftbmaterials:osmium_clump" /> + <ItemLink id="fabcore:quicklime" /> + <ItemLink id="ftbmaterials:coal_coke_dust" /> + 200 mB Compressed Air | 2 <ItemLink id="ftbmaterials:osmium_ingot" /> | 10 s |

Before: [Jaw Crusher](jaw_crusher.md), [Coking Oven](coking_oven.md), [Lime Kiln](lime_kiln.md). Next: [Blast Furnace](blast_furnace.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Steel](../lines/steel.md), [Zinc, Lead, Osmium and Uranium](../lines/other_metals.md)
