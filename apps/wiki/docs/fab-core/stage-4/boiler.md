---
title: Boiler
sidebar_position: 7
since: "0.14.9"
items:
  - fabcore:boiler
  - fabcore:exhaust_port
---
The Boiler burns coal or coke and turns water into steam, the power of stage 4: for the [Jaw Crusher](./jaw-crusher.md),
the [Steam Hammer](./steam-hammer.md), the [Blowing Engine](./blowing-engine.md) and the rubber machines.

## How it works

A vertical fire-tube boiler stands on its firebox: the hot gases of the fire rise through tubes inside the water-filled
shell and leave by the chimney, and the steam collects in the dome on top. The safety valve on the dome lifts when the
pressure gets too high. Small boilers like this drove the pumps, cranes and hammers of 19th-century works.

In the game, the Boiler needs no electricity: it works only while fuel burns. While it works, it gives off light and
fumes, which leave through the Exhaust Port on its top (see [Exhaust](#exhaust)).

## Crafting

<Since version="0.18.0" />

<RecipeFor id="fabcore:boiler" />

Its seals are <Item id="fabcore:raw_rubber" /> from the [Coagulation Vat](../stage-2/coagulation-vat.md).

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/boiler_structure.snbt" />
</GameScene>

The Boiler is 3 × 4 × 3 blocks (width × height × depth): the bottom layer is <Item id="fabcore:refractory_bricks" />,
the rest <Item id="fabcore:riveted_iron_casing" />, with an <Item id="fabcore:exhaust_port" /> in the middle of the
top layer. The inside can be any block.

Place the controller, <Item id="fabcore:boiler" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/boiler_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="4" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The Riveted Iron Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Exhaust

<Since version="0.20.0" />

The fumes of the fire leave through the Exhaust Port. Lead them away with the exhaust system of Mekanism Diesel
Generators: put an Exhaust Stack on the port, or Exhaust Pipes (with Silencers and Wall Bulkheads, if you like) up to a
stack in the open air. The stack then smokes while the Boiler works.

Without a stack, with a stack under a roof or with an open pipe, the fumes collect where they escape: everyone within 5
blocks gets Nausea and Weakness while the Boiler works. The machine itself keeps working.

<RecipeFor id="fabcore:exhaust_port" />

## Inputs and outputs

- 1 fuel slot
- 1 fluid tank of 8 000 mB for water
- 1 gas tank of 16 000 mB for steam (Mekanism gas)

## Fuel

| Fuel | Burns for |
|---|---|
| <Item id="minecraft:coal" /> | 80 s |
| <Item id="minecraft:charcoal" /> | 80 s |
| <Item id="ftbmaterials:coal_coke_gem" /> | 160 s |
| <Item id="minecraft:coal_block" /> | 800 s |

## Recipes

| Input | Output | Time |
|---|---|---|
| 10 mB Water | 10 mB Steam | 0.05 s (1 tick) |

One Boiler makes 10 mB of steam every tick, steadily and not in batches, enough for a basic line: a Blowing Engine (5 mB per tick), a Steam Hammer
(about 2.5) and a Jaw Crusher (0.5).

Before: [Steam Hammer](./steam-hammer.md). Next: [Blowing Engine](./blowing-engine.md)
