---
navigation:
  parent: stage-4.md
  title: Sinter Plant
  icon: fabcore:sinter_plant
  position: 3
item_ids:
  - fabcore:sinter_plant
---

# Sinter Plant

The Sinter Plant bakes fine iron ore into porous lumps of sinter, the best feed for the
[Blast Furnace](blast_furnace.md).

## How it works

Fine ore would choke a blast furnace, so it is baked into lumps first. On a sinter strand, an endless chain of grate
pallets runs slowly along between two rails. A feed bin lays a bed of fine ore, flux and coke breeze on the pallets. Under
the ignition hood, burners light the coke on the surface. Fans in the windboxes under the strand then suck air down
through the bed, so the burning zone moves down through it while the pallets travel on. The heat fuses the grains at
their edges into a hard, porous cake, which breaks into lumps when the pallets tip over at the end of the strand.

Lime in the sinter is useful later: it is already mixed into the ore, so it melts into slag in the furnace more easily.

In the game, the Sinter Plant runs on FE. While it works, the pallets run along the strand, the drive sprocket turns and
the ignition hood glows.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/sinter_plant_structure.snbt" />
</GameScene>

The Sinter Plant is 5 × 2 × 3 blocks (width × height × depth), all <ItemLink id="fabcore:riveted_iron_casing" />.

Place the controller, <ItemLink id="fabcore:sinter_plant" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/sinter_plant_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="2" z="3" />
</GameScene>

A sinter strand: grate pallets between two rails over the windboxes, under the feed bin, the glowing ignition hood and
the long hood, with the drive sprocket at the east end. While working, the pallets run west to east.

## Inputs and outputs

- 3 input slots
- 1 output slot
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="fabcore:iron_ore_fines" /> + <ItemLink id="fabcore:quicklime" /> + <ItemLink id="ftbmaterials:coal_coke_dust" /> | 3 <ItemLink id="fabcore:iron_sinter" /> | 10 s | 64 FE/t |

Before: [Jaw Crusher](jaw_crusher.md), [Coking Oven](coking_oven.md), [Lime Kiln](lime_kiln.md). Next:
[Blast Furnace](blast_furnace.md)
