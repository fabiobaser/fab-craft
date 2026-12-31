---
navigation:
  parent: machine_groups/chemistry.md
  title: Electrolytic Cell
  icon: fabcore:electrolytic_cell
  position: 4
item_ids:
  - fabcore:electrolytic_cell
since: "0.10.0"
since_sections:
  Crafting: "0.30.0"
---

# Electrolytic Cell

The Electrolytic Cell splits alumina into aluminium with electric current, and
magnesium chloride into magnesium and chlorine. It also takes the copper out of Copper Sulfate.
Before current could do this, aluminium was a metal for jewellery.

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

**Copper.** Copper Sulfate from the [Pressure Leach Vessel](pressure_leach_vessel.md) needs no molten bath, because it is a
solution. Copper settles on the negative plate, and the sulfate is left in the water as sulfuric acid.

For aluminium, a <ItemLink id="ftbmaterials:graphite_ingot" /> is the carbon anode that is used up. The
[Calciner](calciner.md) bakes it from coke dust. The cell needs a lot
of FE. While it works, the anodes move, the bath glows along the edges of the crust and the status lamp blinks.

## Crafting

<RecipeFor id="electrolytic_cell" />

The <ItemLink id="fabcore:power_regulator" /> comes from the ship: call a second capsule with the
[Orbital Anchor](orbital_anchor.md).

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/electrolytic_cell_structure.snbt" />
</GameScene>

The Electrolytic Cell is 7 × 4 × 3 blocks (width × height × depth):

- a base and the bath of <ItemLink id="fabcore:steel_casing" />, with <ItemLink id="minecraft:magma_block" /> in it as the melt
- three anodes of <ItemLink id="ftbmaterials:graphite_block" /> that stand in the bath
- a busbar of <ItemLink id="minecraft:waxed_cut_copper_slab" /> on the anodes, between two posts of <ItemLink id="fabcore:steel_casing" />

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Any Steel Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:electrolytic_cell" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/electrolytic_cell_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="4" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around
the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 input tank of 8000 mB for Copper Sulfate
- 1 output slot
- 1 output gas tank of 16 000 mB for chlorine or sulfuric acid. It holds one of them at a time, so empty it before you
  switch.
- FE storage of 163 840 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <ItemLink id="fabcore:alumina" /> + <ItemLink id="ftbmaterials:graphite_ingot" /> | 2 <ItemLink id="ftbmaterials:aluminum_ingot" /> | 10 s | 512 FE/t |
| <ItemLink id="fabcore:magnesium_chloride" /> | <ItemLink id="fabcore:magnesium_ingot" />, 500 mB Chlorine | 8 s | 384 FE/t |
| 1000 mB Copper Sulfate | <ItemLink id="minecraft:copper_ingot" />, 250 mB Sulfuric Acid | 10 s | 2048 FE/t |
| 5 <ItemLink id="ftbmaterials:iron_crystal" /> | 5 <ItemLink id="minecraft:iron_ingot" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:copper_crystal" /> | 5 <ItemLink id="minecraft:copper_ingot" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:gold_crystal" /> | 5 <ItemLink id="minecraft:gold_ingot" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:tin_crystal" /> | 5 <ItemLink id="ftbmaterials:tin_ingot" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:zinc_crystal" /> | 5 <ItemLink id="ftbmaterials:zinc_ingot" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:lead_crystal" /> | 5 <ItemLink id="ftbmaterials:lead_ingot" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:osmium_crystal" /> | 5 <ItemLink id="ftbmaterials:osmium_ingot" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:uranium_crystal" /> | 5 <ItemLink id="ftbmaterials:uranium_ingot" /> | 10 s | 8192 FE/t |

The magnesium goes to the [Kroll Reactor](kroll_reactor.md) and the chlorine to the [Chlorinator](chlorinator.md). The
Kroll Reactor gives the magnesium chloride back.

Before: [Calciner](calciner.md), [Leaching Plant](leaching_plant.md). Next: [Extrusion Press](extrusion_press.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Aluminium](../lines/aluminium.md), [Titanium](../lines/titanium.md), [Platinum](../lines/platinum.md)
