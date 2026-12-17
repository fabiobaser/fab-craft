---
title: Converter
sidebar_position: 5
since: "0.10.0"
items:
  - fabcore:converter
---
The Converter is the gate machine of stage 4. It blows oxygen through pig iron and turns it into steel.

## How it works

Pig iron has too much carbon, about 4 %. Steel has less than 1 %, which makes it tough instead of brittle. A converter
burns the extra carbon out. It is a big pear-shaped vessel lined with refractory bricks that hangs on two trunnions, so
it can be tilted. It is tilted to take in the molten pig iron, set upright, and then air or oxygen is blown through or
onto the melt. The oxygen burns the carbon to carbon monoxide, which flares from the mouth, and also burns silicon and
manganese, which go into the slag. These reactions give off so much heat that the converter needs no fuel: the melt gets
hotter while it is blown. After about 20 minutes the steel is ready and is poured into a ladle.

Henry Bessemer blew air through the bottom of the vessel in 1856. Modern steel works blow pure oxygen from a lance onto
the melt, which is faster and keeps nitrogen out of the steel.

In the game, the Converter takes oxygen as a Mekanism gas and runs on FE. While it works, the vessel rocks on its
trunnions, flames flare from the mouth and the melt glows.

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/converter_structure.snbt" />
</GameScene>

The Converter is 3 × 4 × 3 blocks (width × height × depth) of <Item id="fabcore:riveted_iron_casing" />. The centre
blocks of the second and third layer may be anything, also air.

Place the controller, <Item id="fabcore:converter" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/converter_formed.snbt" />
</GameScene>

A pear-shaped converter on trunnions between two riveted stands, with the tilting gear on the east trunnion, a hood and
offtake above the mouth and a ladle on a car in front. While working, the vessel rocks and fire flares from its mouth.

## Inputs and outputs

- 1 input slot
- 1 gas tank of 16 000 mB for oxygen
- 2 output slots
- FE storage of 51 200 FE

Oxygen comes from Mekanism, for example from an Electrolytic Separator that splits water.

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <Item id="fabcore:pig_iron" /> + 1000 mB Oxygen | 4 <Item id="ftbmaterials:steel_ingot" />, <Item id="fabcore:slag" /> | 20 s | 256 FE/t |

Before: [Blast Furnace](./blast-furnace.md). Next: [Steam Hammer](./steam-hammer.md), and stage 5:
[Ball Mill](../stage-5/ball-mill.md)
