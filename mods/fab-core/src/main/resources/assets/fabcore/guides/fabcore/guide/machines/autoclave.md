---
navigation:
  parent: stage-7.md
  title: Autoclave
  icon: fabcore:autoclave
  position: 6
item_ids:
  - fabcore:autoclave
---

# Autoclave

The Autoclave cures carbon fibre and epoxy resin into a carbon composite, the last product of the carbon chain.

## How it works

A carbon composite is carbon fibre held together by hardened resin. Layers of fibre fabric, soaked with resin, are laid
over a form in the shape of the part. The stack is sealed in a plastic bag and the air is sucked out, which presses the
layers together. Then the part goes into the autoclave: a large horizontal pressure vessel with a heavy round door that
is locked by a turning ring. Inside, hot gas presses on the part with several times the pressure of the air while it is
heated to 120–180 °C for some hours. The heat hardens the resin, and the pressure squeezes out bubbles and extra resin.
What comes out is light, stiff and very strong: the material of racing cars, aircraft and bicycle frames.

In the game, the Autoclave runs on FE. When a cycle starts, the locking ring of the door turns, and the vessel glows
softly while it cures.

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
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="3" z="3" />
</GameScene>

A horizontal pressure vessel on three saddles, with a dished head at the west end and the big round door at the east
end, whose locking ring has eight lugs. The control cabinet is at the back and the gas inlet in front. While working,
the locking ring turns and the vessel glows.

## Inputs and outputs

- 1 input slot
- 1 input tank of 8000 mB for epoxy resin
- 1 output slot
- FE storage of 51 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="fabcore:carbon_fibre" /> + 250 mB Epoxy Resin | <ItemLink id="fabcore:carbon_composite" /> | 20 s | 256 FE/t |

Before: [Carbon Oven](carbon_oven.md), [Resin Reactor](resin_reactor.md)
