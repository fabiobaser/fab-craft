---
navigation:
  parent: machine_groups/polymers.md
  title: Resin Reactor
  icon: fabcore:resin_reactor
  position: 5
item_ids:
  - fabcore:resin_reactor
since: "0.10.0"
since_sections:
  Crafting: "0.32.0"
---

# Resin Reactor

The Resin Reactor makes the two raw materials of carbon composites: epoxy resin, and precursor fibre for the
[Carbon Oven](carbon_oven.md).
One glues, the other holds. Neither is worth much alone.

## How it works

Plastics and resins are made in stirred reactors: steel vessels with a jacket around them, through which steam or
cooling water flows to keep the reaction at the right temperature. A motor on top turns an agitator inside, so the
ingredients mix well and the heat is spread evenly. The chemicals are fed in through pipes, and the product is drained at
the bottom.

Real epoxy resin is made from epichlorohydrin and bisphenol A. Its name comes from the epoxide group, a ring of two
carbon atoms and one oxygen atom, which is also made from ethene and oxygen. Real precursor fibre for carbon fibre is
mostly polyacrylonitrile (PAN), spun into fine threads. The game keeps both simpler: ethene with oxygen gives resin, and
ethene with string gives precursor fibre.

Ethene and oxygen are Mekanism gases. While it works, the agitator coupling and the motor fan turn, and the
status light pulses.

## Crafting

<RecipeFor id="resin_reactor" />

The <ItemLink id="fabcore:process_computer" /> comes from the ship: it lies in the capsule at the end of the
[Orbital Anchor](orbital_anchor.md)'s phase *Orbit Correction*.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/resin_reactor_structure.snbt" />
</GameScene>

The Resin Reactor is 5 × 5 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:titanium_casing" />
- the kettle of <ItemLink id="fabcore:titanium_casing" />, with a band of <ItemLink id="minecraft:glass" /> around its front and sides
- the dosing tank of <ItemLink id="ftbmaterials:steel_block" /> beside it, joined to the kettle by one casing
- on top the motor of the stirrer, an <ItemLink id="create:industrial_iron_block" />

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Titanium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:resin_reactor" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/resin_reactor_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="5" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 input tank of 8000 mB for epoxy resin
- 2 gas tanks of 16 000 mB each
- 1 output slot
- 1 output tank of 8000 mB for epoxy resin
- FE storage of 819 200 FE

Ethene comes from the [Steam Cracker](steam_cracker.md), oxygen from the [Air Separator](air_separator.md) or the
[Electrolyzer](electrolyzer.md).

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 200 mB Ethene + 100 mB Oxygen | 250 mB Epoxy Resin | 8 s | 4096 FE/t |
| 200 mB Ethene + <ItemLink id="minecraft:string" /> | 2 <ItemLink id="fabcore:precursor_fibre" /> | 6 s | 3072 FE/t |
| 100 mB Epoxy Resin + <ItemLink id="minecraft:glowstone_dust" /> | 100 mB Photoresist | 5 s | 4096 FE/t |

Photoresist coats the wafers in the [Spin Coater](spin_coater.md). Like the real SU-8 it is an epoxy resin that
hardens where light falls on it; the glowstone makes it sensitive to light.

Next: [Carbon Oven](carbon_oven.md), [Autoclave](autoclave.md)

Production lines: [Carbon Composites](../lines/carbon_composites.md)
