---
navigation:
  parent: stage-1.md
  title: Wooden Sluice
  icon: fabcore:wooden_sluice
  position: 1
item_ids:
  - fabcore:wooden_sluice
---

# Wooden Sluice

The Wooden Sluice washes ore with running water. It is the smallest machine of the first stage and works next to the
[Stamp Mill](stamp_mill.md).

## How it works

A sluice is a sloped wooden chute with low cross bars, called riffles, on its floor. Crushed ore is shovelled in at the
top and water runs down the chute. Light sand and clay are carried away by the water. Heavy ore grains sink and get
caught behind the riffles, where they are collected. Gold panners and tin miners have used sluices for thousands of
years, because they need nothing but wood and a stream.

The sluice does not change the ore chemically. It only sorts by weight, so what is left is richer in metal.

In the game, the sluice takes raw ore and water and gives ore chunks. While it works, water runs down the chute, the
chute shakes, and you hear water and washed gravel.

## Building it

<GameScene zoom="4.0" interactive={true}>
  <ImportStructure src="scenes/wooden_sluice_structure.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

The Wooden Sluice is 1 block wide, 1 high and 2 deep:

- the controller, <ItemLink id="fabcore:wooden_sluice" />, in front;
- a bottom <ItemLink id="minecraft:oak_slab" /> directly behind it.

It forms by itself. When it is formed, the slab is hidden under the chute, and a click on the slab also opens the
screen.

## Formed

<GameScene zoom="4.0" interactive={true}>
  <ImportStructure src="scenes/wooden_sluice_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="1" y="1" z="2" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

A wooden chute with a hopper at its top end, reaching over both blocks. While working, water runs down the chute and
the chute shakes.

## Inputs and outputs

- 1 input slot for ore
- 1 water tank of 1000 mB
- 1 output slot

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="minecraft:raw_iron" /> + 100 mB Water | <ItemLink id="ftbmaterials:iron_chunk" /> | 5 s |

Next: [Stamp Mill](stamp_mill.md), [Clay Kiln](clay_kiln.md)
