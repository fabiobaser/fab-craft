---
navigation:
  parent: stage-7.md
  title: Resin Reactor
  icon: fabcore:resin_reactor
  position: 4
item_ids:
  - fabcore:resin_reactor
---

# Resin Reactor

The Resin Reactor makes the two raw materials of carbon composites: epoxy resin, and precursor fibre for the
[Carbon Oven](carbon_oven.md).

## How it works

Plastics and resins are made in stirred reactors: steel vessels with a jacket around them, through which steam or
cooling water flows to keep the reaction at the right temperature. A motor on top turns an agitator inside, so the
ingredients mix well and the heat is spread evenly. The chemicals are fed in through pipes, and the product is drained at
the bottom.

Real epoxy resin is made from epichlorohydrin and bisphenol A. Its name comes from the epoxide group, a ring of two
carbon atoms and one oxygen atom, which is also made from ethene and oxygen. Real precursor fibre for carbon fibre is
mostly polyacrylonitrile (PAN), spun into fine threads. The game keeps both simpler: ethene with oxygen gives resin, and
ethene with string gives precursor fibre.

In the game, ethene and oxygen are Mekanism gases. While it works, the agitator coupling and the motor fan turn, and the
status light pulses.

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/resin_reactor_structure.snbt" />
</GameScene>

The Resin Reactor is 3 × 4 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:titanium_casing" />. The centre
blocks of the second and third layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:resin_reactor" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/resin_reactor_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="4" z="3" />
</GameScene>

A jacketed stainless reactor vessel on four legs, the agitator motor with its coupling on top, feed pipes, a gauge panel
in front and the drive cabinet at the back. While working, the agitator drive turns.

## Inputs and outputs

- 1 input slot
- 2 gas tanks of 16 000 mB each
- 1 output slot
- 1 output tank of 8000 mB for epoxy resin
- FE storage of 50 000 FE

Ethene comes from a Mekanism Pressurized Reaction Chamber, oxygen from a Mekanism Electrolytic Separator.

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 200 mB Ethene + 100 mB Oxygen | 250 mB Epoxy Resin | 8 s | 128 FE/t |
| 200 mB Ethene + <ItemLink id="minecraft:string" /> | 2 <ItemLink id="fabcore:precursor_fibre" /> | 6 s | 96 FE/t |

Next: [Carbon Oven](carbon_oven.md), [Autoclave](autoclave.md)
