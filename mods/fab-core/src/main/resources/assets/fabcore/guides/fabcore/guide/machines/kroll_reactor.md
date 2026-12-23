---
navigation:
  parent: machine_groups/chemistry.md
  title: Kroll Reactor
  icon: fabcore:kroll_reactor
  position: 4
item_ids:
  - fabcore:kroll_reactor
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Kroll Reactor

The Kroll Reactor reduces titanium tetrachloride with magnesium to titanium sponge. It is the heart of the titanium
chain.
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

The Kroll Reactor runs on FE. While it works, the heater bands around the retort glow one after another and
the status light pulses.

## Crafting

<RecipeFor id="kroll_reactor" />

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/kroll_reactor_structure.snbt" />
</GameScene>

The Kroll Reactor is 3 × 4 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:aluminium_casing" />. The centre
blocks of the second and third layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:kroll_reactor" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/kroll_reactor_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Aluminium Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 input tank of 8000 mB for titanium tetrachloride
- 1 gas tank of 16 000 mB for argon
- 2 output slots
- FE storage of 51 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 500 mB Titanium Tetrachloride + 2 <ItemLink id="fabcore:magnesium_ingot" /> + 100 mB Argon | <ItemLink id="fabcore:titanium_sponge" />, 2 <ItemLink id="fabcore:magnesium_chloride" /> | 20 s | 256 FE/t |

Put the magnesium chloride back into the [Electrolytic Cell](electrolytic_cell.md) to get magnesium and chlorine again.

Before: [Chlorinator](chlorinator.md), [Electrolytic Cell](electrolytic_cell.md). Next: [Vacuum Remelter](vacuum_remelter.md)

Production lines: [Titanium](../lines/titanium.md)
