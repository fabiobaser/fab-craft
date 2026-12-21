---
title: Bessemer Converter
sidebar_position: 5
since: "0.10.0"
items:
  - fabcore:bessemer_converter
---
The Bessemer Converter is the gate machine of stage 4. It blows air through pig iron and turns it into steel.

## How it works

Pig iron has too much carbon, about 4 %. Steel has less than 1 %, which makes it tough instead of brittle. A converter
burns the extra carbon out. It is a big pear-shaped vessel lined with refractory bricks that hangs on two trunnions, so
it can be tilted. It is tilted to take in the molten pig iron, set upright, and then air or oxygen is blown through or
onto the melt. The oxygen burns the carbon to carbon monoxide, which flares from the mouth, and also burns silicon and
manganese, which go into the slag. These reactions give off so much heat that the converter needs no fuel: the melt gets
hotter while it is blown. After about 20 minutes the steel is ready and is poured into a ladle.

Henry Bessemer blew air through the bottom of the vessel in 1856. Modern steel works blow pure oxygen from a lance onto
the melt, which is faster and keeps nitrogen out of the steel.

In the game, the Bessemer Converter works the way Bessemer's did: it blows Compressed Air from the
[Blowing Engine](./blowing-engine.md) through the melt and needs no fuel and no electricity. While it works, the vessel rocks on its trunnions, flames
flare from the mouth and the melt glows.

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:bessemer_converter" />

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/bessemer_converter_structure.snbt" />
</GameScene>

The Bessemer Converter is 3 × 4 × 3 blocks (width × height × depth) of <Item id="fabcore:riveted_iron_casing" />. The centre
blocks of the second and third layer may be anything, also air.

The middle block of the top layer is an <Item id="fabcore:exhaust_port" />.

Place the controller, <Item id="fabcore:bessemer_converter" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/bessemer_converter_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Riveted Iron Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Exhaust

<Since version="0.20.0" />

The Bessemer Converter's fumes leave through the Exhaust Port. Lead them away with an Exhaust Stack of Mekanism Diesel Generators
in the open air, on the port or at the end of Exhaust Pipes, as for the [Boiler](../stage-4/boiler.md#exhaust). Otherwise they collect where they
escape: everyone within 6 blocks gets Nausea and Weakness while the machine works.

## Inputs and outputs

- 1 input slot
- 1 fluid tank of 8000 mB for Compressed Air
- 2 output slots

## Recipes

| Input | Output | Time |
|---|---|---|
| 4 <Item id="fabcore:pig_iron" /> + 2000 mB Compressed Air | 4 <Item id="ftbmaterials:steel_ingot" />, <Item id="fabcore:slag" /> | 20 s |

Before: [Blast Furnace](./blast-furnace.md). Next: [Steam Hammer](./steam-hammer.md), and stage 5:
[Ball Mill](../stage-5/ball-mill.md)
