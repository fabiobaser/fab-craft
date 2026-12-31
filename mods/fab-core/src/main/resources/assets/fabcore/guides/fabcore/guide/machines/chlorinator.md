---
navigation:
  parent: machine_groups/chemistry.md
  title: Chlorinator
  icon: fabcore:chlorinator
  position: 5
item_ids:
  - fabcore:chlorinator
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Chlorinator

The Chlorinator turns titanium slag into titanium tetrachloride, a liquid from which the
[Kroll Reactor](kroll_reactor.md) makes titanium metal. It also dissolves PGM Residue, the seventh step of the
[Platinum](../lines/platinum.md) line.
It is an unpleasant liquid that smokes in
moist air. But it can be distilled, and ore cannot.

## How it works

Titanium oxide cannot be reduced with carbon like iron oxide. Instead it is turned into a chloride first. In a tall
reactor column, a bed of fine slag and coke is kept floating by chlorine gas blown in from below: a fluidised bed, which
behaves almost like a boiling liquid. At about 1000 °C the chlorine and the carbon together take the titanium out of its
oxide. Titanium tetrachloride (TiCl4) forms, which is a gas at this heat, and the carbon leaves as carbon dioxide.

The hot gas climbs out of the top of the column to a condenser, where it cools to a clear liquid; TiCl4 boils at 136 °C.
Other metals in the slag form chlorides too, and are separated by distillation, so the TiCl4 is very pure. It fumes
strongly in moist air.

Platinum resists every single acid. Hydrochloric acid with chlorine dissolves it all the same: the chlorine attacks the
metal, and the acid holds it in solution as Chloroplatinic Acid. Osmium does not go along, and now and then a chunk of it
is left.

The Chlorinator takes chlorine as a Mekanism gas and runs on FE. While it works, the sight glass on the
column flickers with the glow of the bed and the status light pulses.

## Crafting

<RecipeFor id="chlorinator" />

## Building it

<GameScene zoom="1.5" interactive={true}>
  <ImportStructure src="scenes/chlorinator_structure.snbt" />
</GameScene>

The Chlorinator is 5 × 6 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:aluminium_casing" />
- the column: its foot of <ItemLink id="fabcore:refractory_bricks" />, the rest of <ItemLink id="fabcore:aluminium_casing" /> with a sight glass of <ItemLink id="minecraft:glass" /> at the front
- the condenser of <ItemLink id="ftbmaterials:steel_block" /> beside it, joined to the top of the column by one casing

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Any Aluminium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:chlorinator" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.5" interactive={true}>
  <ImportStructure src="scenes/chlorinator_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="6" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 2 gas tanks of 16 000 mB each, for chlorine and hydrogen chloride
- 1 output tank of 8000 mB for titanium tetrachloride or Chloroplatinic Acid
- 1 output slot for osmium chunks
- FE storage of 409 600 FE

Chlorine comes from the [Electrolytic Cell](electrolytic_cell.md), or from the [Electrolyzer](electrolyzer.md), which
splits brine into sodium and chlorine. The [Calciner](calciner.md) gives some of it back from Platinum Salt.

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="fabcore:titanium_slag" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> + 500 mB Chlorine | 500 mB Titanium Tetrachloride | 10 s | 1536 FE/t |
| <ItemLink id="fabcore:pgm_residue" /> + 200 mB Hydrogen Chloride + 200 mB Chlorine | 250 mB Chloroplatinic Acid, 10 % <ItemLink id="ftbmaterials:osmium_chunk" /> | 15 s | 2048 FE/t |

Before: [Slag Furnace](slag_furnace.md). Next: [Kroll Reactor](kroll_reactor.md)

For platinum, before: [Pressure Leach Vessel](pressure_leach_vessel.md). Next: [Leaching Plant](leaching_plant.md)

Production lines: [Titanium](../lines/titanium.md), [Platinum](../lines/platinum.md)
