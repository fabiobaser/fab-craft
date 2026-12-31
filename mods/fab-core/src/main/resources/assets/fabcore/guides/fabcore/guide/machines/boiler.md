---
navigation:
  parent: machine_groups/steam.md
  title: Boiler
  icon: fabcore:boiler
  position: 1
item_ids:
  - fabcore:boiler
since: "0.14.9"
since_sections:
  Crafting: "0.18.0"
  Size: "0.28.0"
  Exhaust: "0.20.0"
---

# Boiler

The Boiler burns coal or coke and turns water into steam. It drives the [Jaw Crusher](jaw_crusher.md),
the [Steam Hammer](steam_hammer.md), the [Blowing Engine](blowing_engine.md), the rubber machines and the
[Jumbo Dynamo](jumbo_dynamo.md), which turns steam into electricity.
Most of an age was built on this.

## How it works

A vertical fire-tube boiler stands on its firebox: the hot gases of the fire rise through tubes inside the water-filled
shell and leave by the chimney, and the steam collects in the dome on top. The safety valve on the dome lifts when the
pressure gets too high. Small boilers like this drove the pumps, cranes and hammers of 19th-century works.

The Boiler needs no electricity: it works only while fuel burns. While it works, it gives off light and
fumes, which leave through the Exhaust Port on its top (see [Exhaust](#exhaust)).

## Crafting

<RecipeFor id="boiler" />

Its seals are <ItemLink id="fabcore:raw_rubber" /> from the [Coagulation Vat](coagulation_vat.md).

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/boiler_structure.snbt" />
</GameScene>

The Boiler is 5 blocks wide and deep and 5 to 8 blocks high. From the bottom up:

- the firebox: two layers of <ItemLink id="fabcore:refractory_bricks" />, with two doors of <ItemLink id="fabcore:riveted_iron_casing" /> at the front
- a layer of Riveted Iron Casing with a post of <ItemLink id="create:metal_girder" /> at each corner; Iron Bars do too
- 1 to 4 middle layers, built like the layer below them
- the top of Riveted Iron Casing without its corners, with an <ItemLink id="fabcore:exhaust_port" /> in its middle

The scene shows the smallest one. The inside must be empty. Any Riveted Iron Casing may be a hatch.

Place the controller, <ItemLink id="fabcore:boiler" />, in the middle of the front bottom row. It forms by itself.

## Size

Each middle layer makes 20 mB of steam per tick, and the fire burns faster with every layer: a piece of coal always
makes 16,000 mB of steam. To make a Boiler bigger, take the top layer off, add layers and put the top back.

| Middle layers | Height | Steam |
|---|---|---|
| 1 | 5 | 20 mB/t |
| 2 | 6 | 40 mB/t |
| 3 | 7 | 60 mB/t |
| 4 | 8 | 80 mB/t |

A hatch moves its contents once a second, so a crude hatch of 1,000 mB passes about 50 mB per tick. From 3 middle layers
on, give the Boiler two crude hatches for water and two for steam, or hatches of steel, which hold 4,000 mB.

Which pump brings that much water is on the page [Water](../mechanics/water.md).

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/boiler_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="5" z="5" />
</GameScene>

Formed, the machine keeps its blocks. The Riveted Iron Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Exhaust

The fumes of the fire leave through the Exhaust Port. Lead them away with an Exhaust Stack of Mekanism Diesel Generators
in the open air, on the port or at the end of Exhaust Pipes, see [Exhaust](../mechanics/exhaust.md).
Otherwise they collect where they escape: everyone within 5 blocks gets Nausea and Weakness while the Boiler works.

## Inputs and outputs

- 1 fuel slot
- 1 fluid tank of 8 000 mB for water
- 1 gas tank of 16 000 mB for steam (Mekanism gas)

## Fuel

| Fuel | Steam | Burns for (1 middle layer) | Burns for (4 middle layers) |
|---|---|---|---|
| <ItemLink id="minecraft:coal" /> | 16,000 mB | 40 s | 10 s |
| <ItemLink id="minecraft:charcoal" /> | 16,000 mB | 40 s | 10 s |
| <ItemLink id="ftbmaterials:coal_coke_gem" /> | 32,000 mB | 80 s | 20 s |
| <ItemLink id="minecraft:coal_block" /> | 160,000 mB | 400 s | 100 s |

## Recipes

| Input | Output | Time |
|---|---|---|
| 20 mB Water | 20 mB Steam | 0.05 s (1 tick) |

This is for one middle layer; more layers run the recipe up to 4 times at once. The steam comes steadily and not in
batches. The smallest Boiler is enough for a basic line: a Blowing Engine (5 mB per tick), a Steam Hammer (about 2.5) and
a Jaw Crusher (0.5). The largest one runs two Jumbo Dynamos at full load.

Next: [Blowing Engine](blowing_engine.md), [Jumbo Dynamo](jumbo_dynamo.md)

Production lines: [Steel](../lines/steel.md)
