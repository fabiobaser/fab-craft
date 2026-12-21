---
title: Peirce-Smith Converter
sidebar_position: 11
since: "0.25.0"
items:
  - fabcore:peirce_smith_converter
---

The Peirce-Smith Converter is the fifth step of the platinum route. It blows air through the Furnace Matte of the
[Matte Smelter](./matte-smelter.md) and burns most of its iron and sulfur away.

## How it works

A Peirce-Smith converter is a lying steel drum lined with refractory bricks. Air is blown into the melt through a row of
tuyeres along its side. The oxygen burns the iron sulfide: the iron goes into a slag, and the sulfur leaves as sulfur
dioxide through the mouth on top, into a hood. What stays is converter matte, mostly nickel and copper sulfides with the
platinum metals in them. To pour, the whole drum is turned on its rollers until the mouth points down.

In the game, the Converter takes Furnace Matte and Compressed Air from the [Blowing Engine](../stage-4/blowing-engine.md) and runs on
FE. Its sulfur dioxide is a Mekanism gas: Mekanism makes sulfuric acid from it, which the
[Pressure Leach Vessel](./pressure-leach-vessel.md) needs. Its fumes leave through the Exhaust Port in its hood; lead them
away with an exhaust system, or they make the players around it sick.

## Crafting

<RecipeFor id="fabcore:peirce_smith_converter" />

## Building it

<GameScene zoom="1.1" interactive={true}>
  <ImportStructure src="./scenes/peirce_smith_converter_structure.snbt" />
</GameScene>

The Peirce-Smith Converter is 7 × 8 × 5 blocks (width × height × depth): a base of <Item id="fabcore:aluminium_casing" />, a lying
drum of <Item id="fabcore:steel_casing" /> (five blocks across, hollow inside) on four Aluminium Casing supports, a
<Item id="minecraft:magma_block" /> as the glowing mouth on top of the drum, and one block above it a hood of Aluminium Casing with
an <Item id="fabcore:exhaust_port" /> in its middle. The ends of the drum are the side walls of the machine, so two converters
side by side can share one. The inside of the drum may be anything, also air. Any Aluminium Casing may be a hatch.

Place the controller, <Item id="fabcore:peirce_smith_converter" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.1" interactive={true}>
  <ImportStructure src="./scenes/peirce_smith_converter_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="8" z="5" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge
stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 input tank of 8000 mB for Compressed Air
- 1 output slot
- 1 output gas tank of 16 000 mB for sulfur dioxide
- FE storage of 51 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <Item id="fabcore:furnace_matte" /> + 1000 mB Compressed Air | <Item id="fabcore:converter_matte" /> + 500 mB Sulfur Dioxide | 15 s | 256 FE/t |

Before: [Matte Smelter](./matte-smelter.md). Next: [Pressure Leach Vessel](./pressure-leach-vessel.md)
