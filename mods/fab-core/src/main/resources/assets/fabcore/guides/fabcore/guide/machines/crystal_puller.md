---
navigation:
  parent: stage-7.md
  title: Crystal Puller
  icon: fabcore:crystal_puller
  position: 3
item_ids:
  - fabcore:crystal_puller
---

# Crystal Puller

The Crystal Puller grows a single crystal of silicon, the silicon boule, from molten polysilicon.

## How it works

Polysilicon is pure, but it is made of many small crystals. Chips need one single, flawless crystal, in which all atoms
sit in one regular lattice. It is grown with the Czochralski process. Polysilicon is melted in a quartz crucible at
1414 °C, under argon so that nothing reacts with the melt. A small seed crystal on a rod is dipped into the melt and then
pulled up very slowly, a few millimetres a minute, while seed and crucible turn in opposite directions. At the cool
underside of the seed, the silicon freezes and takes over the seed's lattice, atom by atom. So a round crystal, the boule,
grows out of the melt, up to two metres long. It is later sawn into thin wafers, on which the chips are made.

In the game, the Crystal Puller needs argon. While it works, the boule rises slowly in the window of the pull chamber
and turns, and the melt glows in the viewport.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/crystal_puller_structure.snbt" />
</GameScene>

The Crystal Puller is 3 × 5 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:titanium_casing" />. The centre
blocks of the second, third and fourth layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:crystal_puller" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/crystal_puller_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="5" z="3" />
</GameScene>

A control cabinet carrying the round crucible chamber with a viewport onto the melt. Above the isolation valve rises the
narrow pull chamber with a window slot in front, and the pull head sits on top, held by a mast at the back. While
working, the boule rises and turns in the window.

## Inputs and outputs

- 1 input slot
- 1 gas tank of 16 000 mB for argon
- 1 output slot
- FE storage of 102 400 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="fabcore:polysilicon" /> + 100 mB Argon | <ItemLink id="fabcore:silicon_boule" /> | 30 s | 512 FE/t |

Before: [Siemens Reactor](siemens_reactor.md)
