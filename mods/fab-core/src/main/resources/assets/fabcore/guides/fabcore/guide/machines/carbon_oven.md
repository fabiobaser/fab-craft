---
navigation:
  parent: machine_groups/polymers.md
  title: Carbon Oven
  icon: fabcore:carbon_oven
  position: 6
item_ids:
  - fabcore:carbon_oven
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Carbon Oven

The Carbon Oven bakes precursor fibre into carbon fibre.
What is left when everything but the carbon has gone is lighter than
aluminium and stiffer than steel.

## How it works

Carbon fibre is made by baking a plastic fibre until nothing but carbon is left. The precursor fibre runs from a spool
through a row of long tube furnaces, each hotter than the one before. First it is heated in air to 200–300 °C, which
makes it stable enough to survive the next steps. Then it passes through furnaces at 1000–1500 °C filled with an inert
gas such as argon or nitrogen. Without oxygen the fibre cannot burn; instead almost every atom except carbon is driven
out, and the carbon atoms join into long, tightly bound sheets along the fibre. The fibre comes out black, thinner than
a hair and stronger than steel for its weight. It is wound onto a spool at the other end.

The oven takes argon and FE. While it works, the white fibre unwinds from one spool and the black fibre
winds onto the other, and the windows of the three heating zones glow one after another.

## Crafting

<RecipeFor id="carbon_oven" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/carbon_oven_structure.snbt" />
</GameScene>

The Carbon Oven is 7 × 4 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:titanium_casing" />
- the tunnel of <ItemLink id="fabcore:titanium_casing" />, with two glowing <ItemLink id="minecraft:magma_block" /> at the front
- a spool of <ItemLink id="create:industrial_iron_block" /> at each end

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:carbon_oven" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/carbon_oven_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="4" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 gas tank of 16 000 mB for argon, from the [Air Separator](air_separator.md)
- 1 output slot
- FE storage of 1 638 400 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="fabcore:precursor_fibre" /> + 50 mB Argon | <ItemLink id="fabcore:carbon_fibre" /> | 10 s | 8192 FE/t |

Before: [Resin Reactor](resin_reactor.md). Next: [Autoclave](autoclave.md)

Production lines: [Carbon Composites](../lines/carbon_composites.md)
