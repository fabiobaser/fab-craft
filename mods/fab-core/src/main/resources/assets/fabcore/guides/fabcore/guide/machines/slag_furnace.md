---
navigation:
  parent: machine_groups/smelting.md
  title: Slag Furnace
  icon: fabcore:slag_furnace
  position: 6
item_ids:
  - fabcore:slag_furnace
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Slag Furnace

The Slag Furnace smelts the iron out of ilmenite and leaves titanium slag, rich in titanium oxide, for the
[Chlorinator](chlorinator.md).
For once, the slag is the product.

## How it works

Ilmenite is half iron oxide, half titanium oxide. Before the titanium can be won, the iron has to go. In an electric
smelting furnace, ilmenite and coke are heated to about 1700 °C by electric arcs from three graphite electrodes that
reach through the roof. The coke takes the oxygen from the iron oxide, which is easy, but not from the titanium oxide,
which holds its oxygen much more tightly. So the iron melts and sinks to the bottom as pig iron, and the titanium oxide
stays in a molten slag that floats on top. The slag is tapped and set: it holds about 85 % titanium oxide.

The furnace runs on FE. Titanium ore needs no separation and gives more slag. While it works, the arcs
flicker under the electrodes, the electrodes twitch, the sight window glows and slag pours from the tap.

## Crafting

<RecipeFor id="slag_furnace" />

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/slag_furnace_structure.snbt" />
</GameScene>

The Slag Furnace is 3 × 4 × 3 blocks (width × height × depth):

- The bottom two layers are <ItemLink id="fabcore:refractory_bricks" />.
- The top two layers are <ItemLink id="fabcore:aluminium_casing" />.
- The centre blocks of the second and third layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:slag_furnace" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/slag_furnace_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Aluminium Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 2 output slots
- FE storage of 614 400 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <ItemLink id="fabcore:ilmenite_sand" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="fabcore:titanium_slag" />, 50 % <ItemLink id="fabcore:pig_iron" /> | 12 s | 3072 FE/t |
| <ItemLink id="ftbmaterials:titanium_raw_ore" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | 2 <ItemLink id="fabcore:titanium_slag" /> | 12 s | 3072 FE/t |

The pig iron can go into the [Bessemer Converter](bessemer_converter.md).

Before: [Magnet Separator](magnet_separator.md). Next: [Chlorinator](chlorinator.md)

Production lines: [Titanium](../lines/titanium.md)
