---
navigation:
  parent: machine_groups/smelting.md
  title: Bessemer Converter
  icon: fabcore:bessemer_converter
  position: 5
item_ids:
  - fabcore:bessemer_converter
since: "0.10.0"
since_sections:
  Crafting: "0.18.0"
  Exhaust: "0.20.0"
---

# Bessemer Converter

The Bessemer Converter blows air through pig iron and turns it into steel.
What burns out of the iron is the only fuel it needs.
Before this machine, steel was a metal for blades and springs; after it, for rails and bridges.

## How it works

Pig iron has too much carbon, about 4 %. Steel has less than 1 %, which makes it tough instead of brittle. A converter
burns the extra carbon out. It is a big pear-shaped vessel lined with refractory bricks that hangs on two trunnions, so
it can be tilted. It is tilted to take in the molten pig iron, set upright, and then air or oxygen is blown through or
onto the melt. The oxygen burns the carbon to carbon monoxide, which flares from the mouth, and also burns silicon and
manganese, which go into the slag. These reactions give off so much heat that the converter needs no fuel: the melt gets
hotter while it is blown. After about 20 minutes the steel is ready and is poured into a ladle.

Henry Bessemer blew air through the bottom of the vessel in 1856. Modern steel works blow pure oxygen from a lance onto
the melt, which is faster and keeps nitrogen out of the steel.

The Bessemer Converter works the way Bessemer's did: it blows Compressed Air from the
[Blowing Engine](blowing_engine.md) through the melt and needs no fuel and no electricity. While it works, the vessel rocks on its trunnions, flames
flare from the mouth and the melt glows.

## Crafting

<RecipeFor id="bessemer_converter" />

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/bessemer_converter_structure.snbt" />
</GameScene>

The Bessemer Converter is 3 × 4 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:riveted_iron_casing" />. The centre
blocks of the second and third layer may be anything, also air.

The middle block of the top layer is an <ItemLink id="fabcore:exhaust_port" />.

Place the controller, <ItemLink id="fabcore:bessemer_converter" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/bessemer_converter_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Riveted Iron Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Exhaust

The Bessemer Converter's fumes leave through the Exhaust Port. Lead them away with an Exhaust Stack of Mekanism Diesel Generators
in the open air, on the port or at the end of Exhaust Pipes, see [Exhaust](../mechanics/exhaust.md). Otherwise they collect where they
escape: everyone within 6 blocks gets Nausea and Weakness while the machine works.

## Inputs and outputs

- 1 input slot
- 1 fluid tank of 16 000 mB for Compressed Air
- 2 output slots

## Recipes

| Input | Output | Time |
|---|---|---|
| 4 <ItemLink id="fabcore:pig_iron" /> + 2000 mB Compressed Air | 4 <ItemLink id="ftbmaterials:steel_ingot" />, <ItemLink id="fabcore:slag" /> | 20 s |

Before: [Blast Furnace](blast_furnace.md). Next: [Steam Hammer](steam_hammer.md)

Production lines: [Steel](../lines/steel.md)
