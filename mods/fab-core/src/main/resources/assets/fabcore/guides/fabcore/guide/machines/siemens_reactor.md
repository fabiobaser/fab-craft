---
navigation:
  parent: machine_groups/chip_production.md
  title: Siemens Reactor
  icon: fabcore:siemens_reactor
  position: 1
item_ids:
  - fabcore:siemens_reactor
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Siemens Reactor

The Siemens Reactor purifies metallurgical silicon into polysilicon, pure enough for chips.
At this point, one
wrong atom in a million counts as dirt.

## How it works

A chip needs silicon with less than one foreign atom in a billion. No smelting can reach that, so the silicon is turned
into a liquid that can be distilled, and then turned back into silicon.

First, metallurgical silicon powder reacts with hydrogen chloride to trichlorosilane (SiHCl3), a liquid that boils at
32 °C. It is distilled again and again until it is extremely pure. Then it goes into the Siemens reactor: a steel bell
over a base plate, with thin rods of pure silicon standing inside it in pairs. An electric current heats the rods to
about 1100 °C. Trichlorosilane and hydrogen flow into the bell, and on the hot rods the silicon comes out of the gas
and grows on them, layer by layer, while hydrogen chloride leaves with the offgas. After several days the rods have
grown as thick as an arm. They are broken into chunks of polysilicon.

Here, both steps happen in one machine, with hydrogen chloride and hydrogen as Mekanism gases. While it works,
the silicon rods glow and pulse behind the viewing port.

## Crafting

<RecipeFor id="siemens_reactor" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/siemens_reactor_structure.snbt" />
</GameScene>

The Siemens Reactor is 3 × 7 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:titanium_casing" />, two layers high
- the bell of <ItemLink id="minecraft:glass" /> with the silicon rod of <ItemLink id="minecraft:smooth_quartz" /> inside
- the cover of <ItemLink id="fabcore:titanium_casing" />, with a <ItemLink id="minecraft:copper_block" /> on top that feeds the current: weathered and waxed ones do too

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:siemens_reactor" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/siemens_reactor_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="7" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 2 gas tanks of 16 000 mB each
- 1 output slot
- FE storage of 3 276 800 FE

Hydrogen comes from the [Electrolyzer](electrolyzer.md), hydrogen chloride from the
[Chemical Reactor](chemical_reactor.md).

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="fabcore:metallurgical_silicon" /> + 300 mB Hydrogen Chloride + 200 mB Hydrogen | <ItemLink id="fabcore:polysilicon" /> | 15 s | 16384 FE/t |

Before: [Arc Furnace](arc_furnace.md). Next: [Crystal Puller](crystal_puller.md)

Production lines: [Silicon and Chips](../lines/chips.md)
