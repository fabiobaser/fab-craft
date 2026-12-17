---
navigation:
  parent: stage-5.md
  title: Electrolytic Cell
  icon: fabcore:electrolytic_cell
  position: 4
item_ids:
  - fabcore:electrolytic_cell
---

# Electrolytic Cell

The Electrolytic Cell is the gate machine of stage 5. It splits alumina into aluminium with electric current, and
magnesium chloride into magnesium and chlorine.

## How it works

**Aluminium (Hall-Héroult process).** Alumina melts at over 2000 °C, far too hot to work with. But it dissolves in molten
cryolite, a fluoride salt, at about 960 °C. The cell is a steel pot lined with carbon, which is the negative pole, filled
with this molten bath. Big carbon blocks, the anodes, hang into the bath from above on copper rods. A very large current
of a few volts flows from the anodes through the bath to the pot. It splits the alumina: liquid aluminium collects on
the bottom of the pot, and the oxygen burns the carbon anodes away to carbon dioxide. The anodes are used up and must be
replaced, and a crust of frozen bath and alumina covers the cell, through which fresh alumina is fed. A potline of
hundreds of such cells uses as much power as a city.

**Magnesium.** Molten magnesium chloride is split the same way: magnesium collects in the cell, chlorine gas rises at the
anode.

In the game, a <ItemLink id="ftbmaterials:graphite_ingot" /> is the carbon anode that is used up. The cell needs a lot
of FE. While it works, the anodes move, the bath glows along the edges of the crust and the status lamp blinks.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/electrolytic_cell_structure.snbt" />
</GameScene>

The Electrolytic Cell is 5 × 3 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:steel_casing" />. The three
blocks in the middle of the middle layer (in the centre row, from left to right) may be anything, also air.

Place the controller, <ItemLink id="fabcore:electrolytic_cell" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/electrolytic_cell_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="3" z="3" />
</GameScene>

A long potline cell: a ribbed steel pot on insulators, the alumina crust with the molten bath glowing between the anode
rows, ten carbon anodes on copper stems hung from two copper busbars under the anode beam. While working, the bath glows
and the anodes move.

## Inputs and outputs

- 2 input slots
- 1 output slot
- 1 output gas tank of 16 000 mB for chlorine
- FE storage of 102 400 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <ItemLink id="fabcore:alumina" /> + <ItemLink id="ftbmaterials:graphite_ingot" /> | 2 <ItemLink id="ftbmaterials:aluminum_ingot" /> | 10 s | 512 FE/t |
| <ItemLink id="fabcore:magnesium_chloride" /> | <ItemLink id="fabcore:magnesium_ingot" />, 500 mB Chlorine | 8 s | 384 FE/t |

The magnesium goes to the [Kroll Reactor](kroll_reactor.md) and the chlorine to the [Chlorinator](chlorinator.md). The
Kroll Reactor gives the magnesium chloride back.

Before: [Calciner](calciner.md), [Leaching Plant](leaching_plant.md). Next: [Extrusion Press](extrusion_press.md), and
stage 6: [Magnet Separator](magnet_separator.md)
