---
navigation:
  parent: machine_groups/chip_production.md
  title: Crystal Puller
  icon: fabcore:crystal_puller
  position: 2
item_ids:
  - fabcore:crystal_puller
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Crystal Puller

The Crystal Puller grows a single crystal of silicon, the silicon boule, from molten polysilicon.
It works
slowly, because a crystal that is hurried stops being one.

## How it works

Polysilicon is pure, but it is made of many small crystals. Chips need one single, flawless crystal, in which all atoms
sit in one regular lattice. It is grown with the Czochralski process. Polysilicon is melted in a quartz crucible at
1414 °C, under argon so that nothing reacts with the melt. A small seed crystal on a rod is dipped into the melt and then
pulled up very slowly, a few millimetres a minute, while seed and crucible turn in opposite directions. At the cool
underside of the seed, the silicon freezes and takes over the seed's lattice, atom by atom. So a round crystal, the boule,
grows out of the melt, up to two metres long. It is later sawn into thin wafers, on which the chips are made.

The Crystal Puller needs argon. While it works, the boule rises slowly in the window of the pull chamber
and turns, and the melt glows in the viewport.

## Crafting

<RecipeFor id="crystal_puller" />

## Building it

<GameScene zoom="1.1" interactive={true}>
  <ImportStructure src="scenes/crystal_puller_structure.snbt" />
</GameScene>

The Crystal Puller is 3 × 8 × 3 blocks (width × height × depth):

- the hot chamber of <ItemLink id="fabcore:titanium_casing" />, with three windows of <ItemLink id="minecraft:glass" /> and a <ItemLink id="minecraft:magma_block" /> as the melt
- the tower of <ItemLink id="fabcore:titanium_casing" />, in which the crystal of <ItemLink id="minecraft:smooth_quartz" /> hangs behind <ItemLink id="minecraft:glass" />

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:crystal_puller" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.1" interactive={true}>
  <ImportStructure src="scenes/crystal_puller_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="8" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 gas tank of 16 000 mB for argon, from the [Air Separator](air_separator.md)
- 1 output slot
- FE storage of 3 276 800 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="fabcore:polysilicon" /> + 100 mB Argon | <ItemLink id="fabcore:silicon_boule" /> | 30 s | 16384 FE/t |

Before: [Siemens Reactor](siemens_reactor.md)

Production lines: [Silicon and Chips](../lines/chips.md)
