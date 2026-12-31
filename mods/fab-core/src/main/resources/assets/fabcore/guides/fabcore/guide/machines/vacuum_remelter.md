---
navigation:
  parent: machine_groups/smelting.md
  title: Vacuum Remelter
  icon: fabcore:vacuum_remelter
  position: 10
item_ids:
  - fabcore:vacuum_remelter
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Vacuum Remelter

The Vacuum Remelter melts titanium sponge into solid titanium ingots, and Platinum Sponge into platinum ingots, the last
step of the [Platinum](../lines/platinum.md) line.
Hot titanium takes up air and turns
brittle, so there is no air.

## How it works

Titanium sponge is porous and still holds traces of magnesium and its chloride. It is made into ingots by vacuum arc
remelting. The sponge is pressed into a long bar, the electrode, which hangs from a ram in a tall vacuum chamber. Below it
is a copper crucible cooled with water. An electric arc burns between the tip of the electrode and the crucible and melts
the electrode drop by drop, while the ram lowers it slowly. The molten titanium freezes into an ingot in the crucible;
the copper does not melt because the water cools it. The vacuum keeps air away from the hot titanium and draws off the
remains of magnesium and gases. For aircraft parts the ingot is often melted a second or third time.

The Vacuum Remelter runs on FE. While it works, the electrode ram sinks slowly, the arc flickers behind the
sight window and the status light pulses.

## Crafting

<RecipeFor id="vacuum_remelter" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/vacuum_remelter_structure.snbt" />
</GameScene>

The Vacuum Remelter is 3 × 7 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:aluminium_casing" />
- the crucible of <ItemLink id="minecraft:copper_block" /> between four corners of <ItemLink id="fabcore:aluminium_casing" />: weathered and waxed blocks do too
- the vacuum chamber of <ItemLink id="fabcore:aluminium_casing" /> above it, with a window of <ItemLink id="minecraft:glass" />
- on top the drive of the electrode, an <ItemLink id="create:industrial_iron_block" />

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Aluminium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:vacuum_remelter" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/vacuum_remelter_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="7" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 output slot
- FE storage of 819 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <ItemLink id="fabcore:titanium_sponge" /> | <ItemLink id="ftbmaterials:titanium_ingot" /> | 15 s | 4096 FE/t |
| 2 <ItemLink id="fabcore:platinum_sponge" /> | <ItemLink id="ftbmaterials:platinum_ingot" /> | 15 s | 4096 FE/t |

Before: [Kroll Reactor](kroll_reactor.md). Next: [Rolling Mill](rolling_mill.md)

For platinum, before: [Calciner](calciner.md). Next: [Ion Implanter](ion_implanter.md)

Production lines: [Titanium](../lines/titanium.md), [Platinum](../lines/platinum.md)
