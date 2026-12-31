---
navigation:
  parent: machine_groups/chemistry.md
  title: Haber-Bosch Converter
  icon: fabcore:haber_bosch_converter
  position: 7
item_ids:
  - fabcore:haber_bosch_converter
since: "0.42.0"
---

# Haber-Bosch Converter

The Haber-Bosch Converter makes ammonia from the nitrogen of the air and hydrogen. The
[Chemical Reactor](chemical_reactor.md) turns it into fertilizer.
On Earth, half of all people ate because of this machine. Few of them knew its name.

## How it works

Nitrogen is everywhere, but its two atoms hold on to each other so tightly that hardly anything can use it. Fritz Haber
found out how to make it react: at about 450 °C, under some 200 times the pressure of the air, and over a catalyst of
iron. Carl Bosch built the thick-walled steel converters that stood it.

Only a part of the gas reacts on each pass. The ammonia is cooled out, and the rest goes round again until nothing is
left. A catalyst is not used up, so the iron in the controller lasts.

## Crafting

<RecipeFor id="haber_bosch_converter" />

## Building it

<GameScene zoom="1.1" interactive={true}>
  <ImportStructure src="scenes/haber_bosch_converter_structure.snbt" />
</GameScene>

The Haber-Bosch Converter is 3 × 8 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:aluminium_casing" />
- the tower of <ItemLink id="ftbmaterials:steel_block" />
- two flanges of <ItemLink id="fabcore:aluminium_casing" /> around it, and a cap of <ItemLink id="fabcore:aluminium_casing" /> on top

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Any Aluminium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:haber_bosch_converter" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.1" interactive={true}>
  <ImportStructure src="scenes/haber_bosch_converter_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="8" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the
outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input gas tanks of 16 000 mB for nitrogen and hydrogen
- 1 output gas tank of 16 000 mB for ammonia
- FE storage of 819 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 500 mB Nitrogen + 1500 mB Hydrogen | 1000 mB Ammonia | 10 s | 4096 FE/t |

The nitrogen comes from the [Air Separator](air_separator.md), the hydrogen from the [Electrolyzer](electrolyzer.md). At
full speed one converter takes the hydrogen of three Electrolyzers and two thirds of the nitrogen of one Air Separator.
A batch is enough for 8 <ItemLink id="fabcore:ammonium_sulfate" />.

Before: [Air Separator](air_separator.md), [Electrolyzer](electrolyzer.md). Next:
[Chemical Reactor](chemical_reactor.md)
