---
navigation:
  parent: machine_groups/steam.md
  title: Blowing Engine
  icon: fabcore:blowing_engine
  position: 2
item_ids:
  - fabcore:blowing_engine
since: "0.15.1"
since_sections:
  Crafting: "0.18.0"
---

# Blowing Engine

The Blowing Engine turns steam from the [Boiler](boiler.md) into Compressed Air for the
[Sinter Plant](sinter_plant.md), the [Blast Furnace](blast_furnace.md) and the
[Bessemer Converter](bessemer_converter.md).
A furnace is only as hot as the breath it gets.

## How it works

A blast furnace or a converter needs a strong, steady stream of air, far more than bellows can give. In the 19th
century, iron works built blowing engines for it: a steam engine and a large air cylinder on one walking beam. The steam
cylinder rocks the beam, and at its other end the beam works the piston of the air cylinder, which pushes the air into
the air main that leads to the furnaces.

The Blowing Engine needs no electricity: it runs on steam alone, a Mekanism gas from the Boiler. While it
works, the beam rocks over the two cylinders and the exhaust puffs.

## Crafting

<RecipeFor id="blowing_engine" />

Its seals are <ItemLink id="fabcore:raw_rubber" /> from the [Coagulation Vat](coagulation_vat.md).

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/blowing_engine_structure.snbt" />
</GameScene>

The Blowing Engine is 7 × 5 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:riveted_iron_casing" />
- the air cylinder of <ItemLink id="fabcore:riveted_iron_casing" /> and the steam cylinder of <ItemLink id="create:industrial_iron_block" />
- above them the beam of <ItemLink id="fabcore:riveted_iron_casing" /> on three posts of <ItemLink id="create:metal_girder" />

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron. Iron Bars do instead of the Metal Girders.
Any Riveted Iron Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:blowing_engine" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/blowing_engine_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="5" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 gas tank of 16 000 mB for steam (Mekanism gas)
- 1 fluid tank of 8 000 mB for Compressed Air

## Recipes

| Input | Output | Time |
|---|---|---|
| 100 mB Steam | 200 mB Compressed Air | 1 s |

One Blowing Engine makes 10 mB of Compressed Air per tick and uses 5 mB of steam per tick, a quarter of what the
smallest Boiler makes. That is enough for a Bessemer Converter, a Blast Furnace and a Sinter Plant together.

Before: [Boiler](boiler.md). Next, in stage 6: [Air Separator](air_separator.md)

Production lines: [Steel](../lines/steel.md)
