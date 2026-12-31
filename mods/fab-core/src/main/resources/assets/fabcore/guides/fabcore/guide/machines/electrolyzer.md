---
navigation:
  parent: machine_groups/chemistry.md
  title: Electrolyzer
  icon: fabcore:electrolyzer
  position: 1
item_ids:
  - fabcore:electrolyzer
since: "0.42.0"
---

# Electrolyzer

The Electrolyzer splits liquids with electricity: water into hydrogen and oxygen, brine into sodium and chlorine. The
[Leaching Plant](leaching_plant.md) needs the sodium for the first aluminium, so build this machine before it.
Both gases of the water burn very well together. The archive keeps them in separate folders.

## How it works

A current through a liquid pulls it apart. Two electrodes hang in it, and each collects what the current drives to it:
the cathode hydrogen, the anode oxygen. Water gives twice as much hydrogen as oxygen, because every molecule holds two
atoms of the one and one of the other.

Brine is salt water. Its salt is made of sodium and chlorine, and the current takes them apart too. A real plant melts
the salt for that or catches the sodium in mercury, because sodium reacts with water at once. Here the machine takes
care of it.

## Crafting

<RecipeFor id="electrolyzer" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/electrolyzer_structure.snbt" />
</GameScene>

The Electrolyzer is 7 × 4 × 3 blocks (width × height × depth):

- a base and two end walls of <ItemLink id="fabcore:steel_casing" />
- between them, side by side, cells of <ItemLink id="minecraft:glass" /> and electrodes of <ItemLink id="minecraft:copper_block" />
- a busbar of <ItemLink id="minecraft:waxed_cut_copper_slab" /> along the top

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air. Weathered and waxed copper blocks do too.
Any Steel Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:electrolyzer" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/electrolyzer_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="4" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the
outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input tank of 16 000 mB for water or brine
- 2 output gas tanks of 16 000 mB each
- FE storage of 76 800 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 500 mB Water | 500 mB Hydrogen, 250 mB Oxygen | 10 s | 384 FE/t |
| 2000 mB Brine | 200 mB Sodium, 200 mB Chlorine | 10 s | 256 FE/t |

One Electrolyzer on brine makes the sodium of one Leaching Plant. The brine comes from Mekanism's Thermal Evaporation
Plant, as a fluid, so it needs a fluid input hatch.

Hydrogen costs more electricity than a generator gets back from it.

Pipe both gases away: the machine stops when one of its tanks is full. If you need only one of them, switch on the void
mode for gases on the machine's screen.

Next: [Chemical Reactor](chemical_reactor.md), [Leaching Plant](leaching_plant.md),
[Haber-Bosch Converter](haber_bosch_converter.md)

Production lines: [Aluminium](../lines/aluminium.md), [Silicon and Chips](../lines/chips.md)
