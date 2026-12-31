---
navigation:
  parent: machine_groups/chemistry.md
  title: Kroll Reactor
  icon: fabcore:kroll_reactor
  position: 9
item_ids:
  - fabcore:kroll_reactor
since: "0.10.0"
since_sections:
  Crafting: "0.32.0"
---

# Kroll Reactor

The Kroll Reactor reduces titanium tetrachloride with magnesium to titanium sponge. It is the heart of the titanium
chain. It makes uranium the same way.
Its inventor expected the process to be replaced soon. It was not.

## How it works

The Kroll process, invented by William Kroll in the 1940s, is still how almost all titanium is made. A sealed steel
retort stands in an electric furnace. It is filled with argon, because hot titanium would take up oxygen and nitrogen
from air and become brittle. Magnesium is melted in the retort at about 850 °C, and liquid titanium tetrachloride is
dripped slowly onto it. The magnesium takes the chlorine from the titanium:

TiCl4 + 2 Mg → Ti + 2 MgCl2

The titanium forms as a porous solid mass, the titanium sponge, that grows in the retort. The molten magnesium chloride
sinks and is drawn off from time to time. A batch takes days. In the end the sponge is drilled or pressed out of the
retort.

The magnesium chloride is not waste: electrolysis splits it back into magnesium and chlorine, which are used again. So
magnesium and chlorine go round in a loop.

**Uranium.** Magnesium takes the oxygen from yellowcake too. This is the Ames process of the 1940s. It runs in a closed
steel vessel lined with lime, so it needs no argon, but the magnesium ends in the slag and is lost.

The Kroll Reactor runs on FE. While it works, the heater bands around the retort glow one after another and
the status light pulses.

## Crafting

<RecipeFor id="kroll_reactor" />

The <ItemLink id="fabcore:heat_regulator" /> comes from the ship: it lies in the capsule at the end of the
[Orbital Anchor](orbital_anchor.md)'s phase *Anchor Field*.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/kroll_reactor_structure.snbt" />
</GameScene>

The Kroll Reactor is 5 × 5 × 5 blocks (width × height × depth):

- a round base of <ItemLink id="fabcore:aluminium_casing" />
- the furnace of <ItemLink id="fabcore:refractory_bricks" />, with an <ItemLink id="minecraft:magma_block" /> in the front and both sides as fire
- the round cover of <ItemLink id="fabcore:aluminium_casing" />, with the lid of the retort of <ItemLink id="ftbmaterials:steel_block" /> on top

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Any Aluminium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:kroll_reactor" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/kroll_reactor_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="5" z="5" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 input tank of 8000 mB for titanium tetrachloride
- 1 gas tank of 16 000 mB for argon
- 2 output slots
- FE storage of 409 600 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 500 mB Titanium Tetrachloride + 2 <ItemLink id="fabcore:magnesium_ingot" /> + 100 mB Argon | <ItemLink id="fabcore:titanium_sponge" />, 2 <ItemLink id="fabcore:magnesium_chloride" /> | 20 s | 2048 FE/t |
| <ItemLink id="mekanism:yellow_cake_uranium" /> + 2 <ItemLink id="fabcore:magnesium_ingot" /> | <ItemLink id="ftbmaterials:uranium_ingot" /> | 20 s | 2048 FE/t |

Put the magnesium chloride back into the [Electrolytic Cell](electrolytic_cell.md) to get magnesium and chlorine again.

The argon comes from the [Air Separator](air_separator.md).

Before: [Chlorinator](chlorinator.md), [Air Separator](air_separator.md), [Electrolytic Cell](electrolytic_cell.md). Next: [Vacuum Remelter](vacuum_remelter.md)

Production lines: [Titanium](../lines/titanium.md), [Zinc, Lead, Osmium and Uranium](../lines/other_metals.md)
