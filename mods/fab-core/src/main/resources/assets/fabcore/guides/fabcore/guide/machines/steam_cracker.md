---
navigation:
  parent: machine_groups/chemistry.md
  title: Steam Cracker
  icon: fabcore:steam_cracker
  position: 8
item_ids:
  - fabcore:steam_cracker
since: "0.42.0"
---

# Steam Cracker

The Steam Cracker breaks the long molecules of oil products into ethene, the gas that rubber, resin and carbon fibre
begin with.
It is the loudest way to make something small.

## How it works

Oil products are chains of carbon atoms. In the cracker they rush through glowing tubes at about 850 °C, for less than a
second, and the chains break. The shortest useful piece is ethene, with two carbon atoms. Steam thins the vapour, so
that the pieces do not join up again and less soot settles in the tubes. Then everything is cooled at once, before it can
react any further.

Naphtha, the light part of the oil, cracks best.

## Crafting

<RecipeFor id="steam_cracker" />

## Building it

<GameScene zoom="1.5" interactive={true}>
  <ImportStructure src="scenes/steam_cracker_structure.snbt" />
</GameScene>

The Steam Cracker is 5 × 6 × 3 blocks (width × height × depth):

- the firebox of <ItemLink id="fabcore:refractory_bricks" />, with two burners of <ItemLink id="minecraft:magma_block" /> at the front
- its roof and the slimmer part above it of <ItemLink id="fabcore:aluminium_casing" />
- on top the stack: an <ItemLink id="fabcore:exhaust_port" /> between two casings

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Any Aluminium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:steam_cracker" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.5" interactive={true}>
  <ImportStructure src="scenes/steam_cracker_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="6" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the
outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Exhaust

The fumes of the burners leave through the Exhaust Port. Lead them away with an Exhaust Stack of Mekanism Diesel
Generators, see [Exhaust](../mechanics/exhaust.md).

## Inputs and outputs

- 1 input tank of 8000 mB for naphtha, gasoline or kerosene
- 1 input gas tank of 16 000 mB for steam
- 1 output gas tank of 16 000 mB for ethene
- FE storage of 409 600 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 1000 mB Naphtha + 500 mB Steam | 500 mB Ethene | 15 s | 2048 FE/t |
| 1000 mB Gasoline + 500 mB Steam | 350 mB Ethene | 15 s | 2048 FE/t |
| 1000 mB Kerosene + 500 mB Steam | 250 mB Ethene | 15 s | 2048 FE/t |

The small Oil Refinery of Mekanism Diesel Generators already gives gasoline and kerosene. Naphtha comes from its big
refinery line, whose Process Controller needs an Electronic Circuit. The steam comes from the [Boiler](boiler.md).

Before: [Boiler](boiler.md). Next: [Polymerization Reactor](polymerization_reactor.md), [Resin Reactor](resin_reactor.md)

Production lines: [Rubber](../lines/rubber.md), [Carbon Composites](../lines/carbon_composites.md)
