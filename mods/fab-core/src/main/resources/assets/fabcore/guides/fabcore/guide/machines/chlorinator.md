---
navigation:
  parent: machine_groups/chemistry.md
  title: Chlorinator
  icon: fabcore:chlorinator
  position: 3
item_ids:
  - fabcore:chlorinator
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Chlorinator

The Chlorinator turns titanium slag into titanium tetrachloride, a liquid from which the
[Kroll Reactor](kroll_reactor.md) makes titanium metal.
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

The Chlorinator takes chlorine as a Mekanism gas and runs on FE. While it works, the sight glass on the
column flickers with the glow of the bed and the status light pulses.

## Crafting

<RecipeFor id="chlorinator" />

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/chlorinator_structure.snbt" />
</GameScene>

The Chlorinator is 3 × 4 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:aluminium_casing" />. The centre
blocks of the second and third layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:chlorinator" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/chlorinator_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Aluminium Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 gas tank of 16 000 mB for chlorine
- 1 output tank of 8000 mB for titanium tetrachloride
- FE storage of 50 000 FE

Chlorine comes from the [Electrolytic Cell](electrolytic_cell.md), or from Mekanism (an Electrolytic Separator splits
brine into sodium and chlorine).

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="fabcore:titanium_slag" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> + 500 mB Chlorine | 500 mB Titanium Tetrachloride | 10 s | 192 FE/t |

Before: [Slag Furnace](slag_furnace.md). Next: [Kroll Reactor](kroll_reactor.md)

Production lines: [Titanium](../lines/titanium.md), [Platinum](../lines/platinum.md)
