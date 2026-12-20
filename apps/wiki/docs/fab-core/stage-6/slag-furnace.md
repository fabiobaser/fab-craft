---
title: Slag Furnace
sidebar_position: 2
since: "0.10.0"
items:
  - fabcore:slag_furnace
---
The Slag Furnace smelts the iron out of ilmenite and leaves titanium slag, rich in titanium oxide, for the
[Chlorinator](./chlorinator.md).

## How it works

Ilmenite is half iron oxide, half titanium oxide. Before the titanium can be won, the iron has to go. In an electric
smelting furnace, ilmenite and coke are heated to about 1700 °C by electric arcs from three graphite electrodes that
reach through the roof. The coke takes the oxygen from the iron oxide, which is easy, but not from the titanium oxide,
which holds its oxygen much more tightly. So the iron melts and sinks to the bottom as pig iron, and the titanium oxide
stays in a molten slag that floats on top. The slag is tapped and set: it holds about 85 % titanium oxide.

In the game, the furnace runs on FE. Titanium ore needs no separation and gives more slag. While it works, the arcs
flicker under the electrodes, the electrodes twitch, the sight window glows and slag pours from the tap.

## Crafting

<Since version="0.22.0" />

<RecipeFor id="fabcore:slag_furnace" />

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/slag_furnace_structure.snbt" />
</GameScene>

The Slag Furnace is 3 × 4 × 3 blocks (width × height × depth):

- The bottom two layers are <Item id="fabcore:refractory_bricks" />.
- The top two layers are <Item id="fabcore:aluminium_casing" />.
- The centre blocks of the second and third layer may be anything, also air.

Place the controller, <Item id="fabcore:slag_furnace" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="./scenes/slag_furnace_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Aluminium Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 2 output slots
- FE storage of 76 800 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <Item id="fabcore:ilmenite_sand" /> + <Item id="ftbmaterials:coal_coke_gem" /> | <Item id="fabcore:titanium_slag" />, 50 % <Item id="fabcore:pig_iron" /> | 12 s | 384 FE/t |
| <Item id="ftbmaterials:titanium_raw_ore" /> + <Item id="ftbmaterials:coal_coke_gem" /> | 2 <Item id="fabcore:titanium_slag" /> | 12 s | 384 FE/t |

The pig iron can go into the [Bessemer Converter](../stage-4/bessemer-converter.md).

Before: [Magnet Separator](./magnet-separator.md). Next: [Chlorinator](./chlorinator.md)
