---
navigation:
  parent: machine_groups/shaping.md
  title: Cable Coater
  icon: fabcore:cable_coater
  position: 7
item_ids:
  - fabcore:cable_coater
since: "0.15.0"
since_sections:
  Crafting: "0.30.0"
---

# Cable Coater

The Cable Coater sheathes copper wire in <ItemLink id="fabcore:vulcanized_rubber" />: the result is
<ItemLink id="fabcore:insulated_copper_wire" />.
Bare wire carries current just as well, but it does not care where to.

## How it works

Bare wire cannot be laid next to other wire or touched while it carries current. A wire coating line pulls the copper
from a reel through the crosshead of an extruder, which presses a hot, even sleeve of rubber round it. A water trough
cools the coating, and a second reel winds up the finished cable. The first electric cables of the 1880s were
insulated with rubber in just this way.

The Cable Coater runs on electricity (FE). While it works, its two reels turn.

## Crafting

<RecipeFor id="cable_coater" />

The <ItemLink id="fabcore:power_regulator" /> cannot be made on the ground. It comes down in the first capsule of the
[Orbital Anchor](orbital_anchor.md).

Build it first: the controller of every other electric machine needs two <ItemLink id="fabcore:insulated_copper_wire" />.

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/cable_coater_structure.snbt" />
</GameScene>

The Cable Coater is 7 × 3 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:steel_casing" />
- the coating head of <ItemLink id="fabcore:steel_casing" /> in the middle
- on the right as seen from the front the reel of <ItemLink id="minecraft:copper_block" /> with the bare wire, on the left the reel of <ItemLink id="create:industrial_iron_block" /> with the finished cable, each between four posts of <ItemLink id="create:metal_girder" />

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron. Iron Bars do instead of the Metal Girders.
Any Steel Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:cable_coater" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/cable_coater_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="3" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around
the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 output slot
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="ftbmaterials:copper_wire" /> + <ItemLink id="fabcore:vulcanized_rubber" /> | 4 <ItemLink id="fabcore:insulated_copper_wire" /> | 5 s | 64 FE/t |

Before: [Vulcanizer](vulcanizer.md), [Orbital Anchor](orbital_anchor.md)

Production lines: [Rubber](../lines/rubber.md)
