---
title: Arc Furnace
sidebar_position: 1
since: "0.10.0"
items:
  - fabcore:arc_furnace
---
The Arc Furnace reduces quartz with coke to metallurgical silicon. It is the first machine of the silicon chain.

## How it works

Quartz is silicon dioxide, and silicon holds its oxygen very tightly. Carbon can only take it at about 2000 °C, and
that heat is reached with electric arcs. In a submerged arc furnace, three huge graphite electrodes, each as thick as a
tree trunk, reach down into a charge of quartz and coke. The current flows through the charge and through arcs at the
electrode tips, deep inside it. The carbon takes the oxygen from the quartz and leaves as carbon monoxide, which burns
at the top under the fume hood:

SiO2 + 2 C → Si + 2 CO

Liquid silicon collects at the bottom and is tapped. It is about 98 % pure: good enough for alloys and chemistry, but
far too impure for chips. The [Siemens Reactor](./siemens-reactor.md) purifies it.

In the game, the Arc Furnace needs more power than any other machine. While it works, the arcs flicker, the electrodes
twitch, the tap glows and the status light pulses.

## Crafting

<Since version="0.22.0" />

<RecipeFor id="fabcore:arc_furnace" />

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/arc_furnace_structure.snbt" />
</GameScene>

The Arc Furnace is 3 × 4 × 3 blocks (width × height × depth):

- The bottom two layers are <Item id="fabcore:refractory_bricks" />.
- The top two layers are <Item id="fabcore:titanium_casing" />.
- The centre blocks of the second and third layer may be anything, also air.

The middle block of the top layer is an <Item id="fabcore:exhaust_port" />.

Place the controller, <Item id="fabcore:arc_furnace" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/arc_furnace_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Titanium Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Exhaust

<Since version="0.20.0" />

The Arc Furnace's fumes leave through the Exhaust Port. Lead them away with an Exhaust Stack of Mekanism Diesel Generators
in the open air, on the port or at the end of Exhaust Pipes, as for the [Boiler](../stage-4/boiler.md#exhaust). Otherwise they collect where they
escape: everyone within 5 blocks gets Nausea and Weakness while the machine works.

## Inputs and outputs

- 2 input slots
- 1 output slot
- FE storage of 204 800 FE, filled with up to 20 480 FE per tick

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <Item id="minecraft:quartz" /> + <Item id="ftbmaterials:coal_coke_gem" /> | <Item id="fabcore:metallurgical_silicon" /> | 10 s | 1024 FE/t |

Before: [Vacuum Remelter](../stage-6/vacuum-remelter.md). Next: [Siemens Reactor](./siemens-reactor.md)
