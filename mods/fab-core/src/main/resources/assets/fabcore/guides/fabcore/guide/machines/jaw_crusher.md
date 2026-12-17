---
navigation:
  parent: stage-4.md
  title: Jaw Crusher
  icon: fabcore:jaw_crusher
  position: 1
item_ids:
  - fabcore:jaw_crusher
---

# Jaw Crusher

The Jaw Crusher breaks raw iron into chunks and fines. It is the first machine of the steel chain: the chunks can go
straight into the [Blast Furnace](blast_furnace.md), the fines go to the [Sinter Plant](sinter_plant.md).

## How it works

A jaw crusher has two heavy steel plates, the jaws, that form a V-shaped gap, wide at the top and narrow at the bottom.
One jaw is fixed. The other, the swing jaw, hangs from an eccentric shaft: as the shaft turns, the swing jaw moves
towards the fixed jaw and away again a few times a second. Rock falls into the gap from the hopper above. Each time the
jaws close, they squeeze the rock until it breaks; when they open, the pieces drop a little lower into the narrower gap.
They are broken again and again until they are small enough to fall out at the bottom. Two big flywheels on the shaft
store energy, so the crusher does not stall on a hard stone.

Crushing always makes some fine dust besides the lumps. A blast furnace cannot use the fines directly, because they
would choke the flow of gas through the furnace, so they are sintered first.

In the game, the crusher runs on FE. While it works, the eccentric shaft and the flywheels turn, the swing jaw rocks
and crushed ore pours down the chute.

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/jaw_crusher_structure.snbt" />
</GameScene>

The Jaw Crusher is 3 × 3 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:riveted_iron_casing" />. The block
in the centre may be anything, also air.

Place the controller, <ItemLink id="fabcore:jaw_crusher" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/jaw_crusher_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="3" z="3" />
</GameScene>

A Blake jaw crusher between two riveted cheek plates: the fixed jaw in front, the swing jaw hung from the eccentric shaft
at the back, a flywheel on each end of the shaft, the feed hopper on top and the discharge chute in front. While working,
the jaw rocks, the flywheels turn and ore pours from the chute.

## Inputs and outputs

- 1 input slot
- 2 output slots
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="minecraft:raw_iron" /> | <ItemLink id="ftbmaterials:iron_chunk" />, <ItemLink id="fabcore:iron_ore_fines" /> | 5 s | 32 FE/t |

Next: [Sinter Plant](sinter_plant.md), [Blast Furnace](blast_furnace.md)
