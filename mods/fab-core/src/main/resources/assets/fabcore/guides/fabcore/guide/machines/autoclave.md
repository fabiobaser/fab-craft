---
navigation:
  parent: machine_groups/polymers.md
  title: Autoclave
  icon: fabcore:autoclave
  position: 7
item_ids:
  - fabcore:autoclave
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Autoclave

The Autoclave cures carbon fibre and epoxy resin into a carbon composite, the last product of the carbon chain.
Heat and pressure together leave no room for bubbles, and a bubble is where a composite breaks.

## How it works

A carbon composite is carbon fibre held together by hardened resin. Layers of fibre fabric, soaked with resin, are laid
over a form in the shape of the part. The stack is sealed in a plastic bag and the air is sucked out, which presses the
layers together. Then the part goes into the autoclave: a large horizontal pressure vessel with a heavy round door that
is locked by a turning ring. Inside, hot gas presses on the part with several times the pressure of the air while it is
heated to 120–180 °C for some hours. The heat hardens the resin, and the pressure squeezes out bubbles and extra resin.
What comes out is light, stiff and very strong: the material of racing cars, aircraft and bicycle frames.

The Autoclave runs on FE. When a cycle starts, the locking ring of the door turns, and the vessel glows
softly while it cures.

## Crafting

<RecipeFor id="autoclave" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/autoclave_structure.snbt" />
</GameScene>

The Autoclave is 5 × 3 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:titanium_casing" />. The three blocks
in the middle of the middle layer (in the centre row, from left to right) may be anything, also air.

Place the controller, <ItemLink id="fabcore:autoclave" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/autoclave_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Titanium Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 input tank of 8000 mB for epoxy resin or coal tar
- 1 output slot
- FE storage of 1 638 400 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <ItemLink id="fabcore:carbon_fibre" /> + 4 copper plates + 100 mB Epoxy Resin | 2 <ItemLink id="fabcore:epoxy_board" /> | 10 s | 8192 FE/t |
| 4 <ItemLink id="fabcore:carbon_fibre" /> + 250 mB Epoxy Resin | <ItemLink id="fabcore:carbon_composite" /> | 20 s | 8192 FE/t |
| <ItemLink id="fabcore:rubber_compound" /> | <ItemLink id="fabcore:vulcanized_rubber" /> | 3 s | 4096 FE/t |
| 3 copper plates + 2 <ItemLink id="minecraft:paper" /> + 250 mB Coal Tar | 2 <ItemLink id="fabcore:phenolic_board" /> | 3 s | 4096 FE/t |

With a copper plate in it the Autoclave presses an Epoxy Board, the board of the Digital Circuits; without one it
makes Carbon Composite.

It also does the work of the [Vulcanizer](vulcanizer.md) in a fifth of the time and without steam: Vulcanized Rubber and
Phenolic Board. The one tank holds one liquid, so do not send it Coal Tar and Epoxy Resin at once.

Before: [Carbon Oven](carbon_oven.md), [Resin Reactor](resin_reactor.md)

Production lines: [Carbon Composites](../lines/carbon_composites.md)
