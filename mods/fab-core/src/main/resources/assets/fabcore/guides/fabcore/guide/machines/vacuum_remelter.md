---
navigation:
  parent: stage-6.md
  title: Vacuum Remelter
  icon: fabcore:vacuum_remelter
  position: 5
item_ids:
  - fabcore:vacuum_remelter
---

# Vacuum Remelter

The Vacuum Remelter is the gate machine of stage 6. It melts titanium sponge into solid titanium ingots.

## How it works

Titanium sponge is porous and still holds traces of magnesium and its chloride. It is made into ingots by vacuum arc
remelting. The sponge is pressed into a long bar, the electrode, which hangs from a ram in a tall vacuum chamber. Below it
is a copper crucible cooled with water. An electric arc burns between the tip of the electrode and the crucible and melts
the electrode drop by drop, while the ram lowers it slowly. The molten titanium freezes into an ingot in the crucible;
the copper does not melt because the water cools it. The vacuum keeps air away from the hot titanium and draws off the
remains of magnesium and gases. For aircraft parts the ingot is often melted a second or third time.

In the game, the Vacuum Remelter runs on FE. While it works, the electrode ram sinks slowly, the arc flickers behind the
sight window and the status light pulses.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/vacuum_remelter_structure.snbt" />
</GameScene>

The Vacuum Remelter is 3 × 5 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:aluminium_casing" />. The
centre blocks of the second, third and fourth layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:vacuum_remelter" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/vacuum_remelter_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="5" z="3" />
</GameScene>

A water-cooled copper crucible at the bottom with a sight window on the arc, a tall vacuum chamber, the electrode ram
between two guide posts on top, the vacuum pump on the west side and the power cabinet at the back. While working, the
ram sinks and the arc flickers.

## Inputs and outputs

- 1 input slot
- 1 output slot
- FE storage of 102 400 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <ItemLink id="fabcore:titanium_sponge" /> | <ItemLink id="ftbmaterials:titanium_ingot" /> | 15 s | 512 FE/t |

Before: [Kroll Reactor](kroll_reactor.md). Next: [Rolling Mill](rolling_mill.md), and stage 7:
[Arc Furnace](arc_furnace.md)
