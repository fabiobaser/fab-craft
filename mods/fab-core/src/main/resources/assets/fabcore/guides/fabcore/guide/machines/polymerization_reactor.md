---
navigation:
  parent: machine_groups/polymers.md
  title: Polymerization Reactor
  icon: fabcore:polymerization_reactor
  position: 2
item_ids:
  - fabcore:polymerization_reactor
since: "0.15.0"
since_sections:
  Crafting: "0.22.0"
---

# Polymerization Reactor

The Polymerization Reactor makes synthetic <ItemLink id="fabcore:raw_rubber" /> from ethene, so that rubber no longer
depends on the Rubber Dandelion alone.
Our ancestors learned this when a war cut them off from their
plantations.

## How it works

Natural rubber was scarce in wartime, so chemists learned to build it from small molecules. In a stirred, cooled
reactor the small molecules of a gas link up into long chains, a polymer: the rubber forms as a pale crumb in the
liquid and is washed and dried. The synthetic rubber plants of the 1940s made more rubber than all the plantations of
the world.

The Polymerization Reactor runs on electricity (FE). Its rubber is raw like that of the
[Coagulation Vat](coagulation_vat.md) and still has to go through the [Rubber Mixing Mill](rubber_mixing_mill.md) and
the [Vulcanizer](vulcanizer.md). While it works, the stirrer motor turns.

## Crafting

<RecipeFor id="polymerization_reactor" />

## Building it

<GameScene zoom="1.5" interactive={true}>
  <ImportStructure src="scenes/polymerization_reactor_structure.snbt" />
</GameScene>

The Polymerization Reactor is 5 × 6 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:aluminium_casing" />
- three tall pipes of <ItemLink id="fabcore:aluminium_casing" />, the outer two with a foot of <ItemLink id="ftbmaterials:steel_block" />
- a pipe of <ItemLink id="ftbmaterials:steel_block" /> across the top

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Any Aluminium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:polymerization_reactor" />, in the middle of the front bottom row. It forms
by itself.

## Formed

<GameScene zoom="1.5" interactive={true}>
  <ImportStructure src="scenes/polymerization_reactor_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="6" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 gas tank of 16 000 mB for ethene (Mekanism gas)
- 1 output slot
- FE storage of 409 600 FE

Ethene comes from the [Steam Cracker](steam_cracker.md).

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 500 mB Ethene | 2 <ItemLink id="fabcore:raw_rubber" /> | 10 s | 2048 FE/t |

Production lines: [Rubber](../lines/rubber.md)
