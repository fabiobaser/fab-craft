---
navigation:
  parent: stage-7.md
  title: Carbon Oven
  icon: fabcore:carbon_oven
  position: 5
item_ids:
  - fabcore:carbon_oven
---

# Carbon Oven

The Carbon Oven bakes precursor fibre into carbon fibre.

## How it works

Carbon fibre is made by baking a plastic fibre until nothing but carbon is left. The precursor fibre runs from a spool
through a row of long tube furnaces, each hotter than the one before. First it is heated in air to 200–300 °C, which
makes it stable enough to survive the next steps. Then it passes through furnaces at 1000–1500 °C filled with an inert
gas such as argon or nitrogen. Without oxygen the fibre cannot burn; instead almost every atom except carbon is driven
out, and the carbon atoms join into long, tightly bound sheets along the fibre. The fibre comes out black, thinner than
a hair and stronger than steel for its weight. It is wound onto a spool at the other end.

In the game, the oven takes argon and FE. While it works, the white fibre unwinds from one spool and the black fibre
winds onto the other, and the windows of the three heating zones glow one after another.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/carbon_oven_structure.snbt" />
</GameScene>

The Carbon Oven is 5 × 3 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:titanium_casing" />. The three
blocks in the middle of the middle layer (in the centre row, from left to right) may be anything, also air.

Place the controller, <ItemLink id="fabcore:carbon_oven" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/carbon_oven_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="3" z="3" />
</GameScene>

A long tube furnace with three heating zones whose windows glow brighter towards the east, a spool of white precursor
fibre at the west end and a spool of black carbon fibre at the east end. While working, the spools turn.

## Inputs and outputs

- 1 input slot
- 1 gas tank of 16 000 mB for argon
- 1 output slot
- FE storage of 51 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="fabcore:precursor_fibre" /> + 50 mB Argon | <ItemLink id="fabcore:carbon_fibre" /> | 10 s | 256 FE/t |

Before: [Resin Reactor](resin_reactor.md). Next: [Autoclave](autoclave.md)
