---
navigation:
  parent: machine_groups/kilns.md
  title: Lime Kiln
  icon: fabcore:lime_kiln
  position: 3
item_ids:
  - fabcore:lime_kiln
since: "0.9.0"
since_sections:
  Crafting: "0.18.0"
---

# Lime Kiln

The Lime Kiln burns calcite into quicklime. Quicklime is the flux of the [Bloomery](bloomery.md) and the
[Blast Furnace](blast_furnace.md), and it goes into <ItemLink id="fabcore:refractory_bricks" />.
The stone loses almost half its
weight in the fire and gains a temper: it does not take water well afterwards.

## How it works

Calcite and limestone are calcium carbonate. Heated to about 900 °C, calcium carbonate gives off carbon dioxide and
leaves calcium oxide: quicklime. The process is called calcination. It needs a lot of heat for a long time, so lime
kilns are tall shafts: limestone is filled in at the top, sinks slowly through the hot zone and is drawn out as burnt
lime at the bottom, where the fire is. A shaft kiln can run for weeks without stopping.

In a furnace, quicklime is a flux. It bonds with the sand and clay in the ore and turns them into a slag that melts
easily and runs off, instead of clogging the furnace.

The kiln burns <ItemLink id="minecraft:charcoal" />, <ItemLink id="minecraft:coal" /> or
<ItemLink id="ftbmaterials:coal_coke_gem" />. While it works, the fire in the front arch flickers,
the inside glows and smoke rises from the top.

## Crafting

<RecipeFor id="lime_kiln" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/lime_kiln_structure.snbt" />
</GameScene>

The Lime Kiln is 3 × 3 × 3 blocks (width × height × depth) of <ItemLink id="minecraft:stone_bricks" />. The block in the
centre and the middle block of the top layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:lime_kiln" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/lime_kiln_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="3" z="3" />
</GameScene>

A tapering stone shaft kiln with the fire arch in front. While working, the fire burns and the kiln glows.

## Inputs and outputs

- 1 input slot
- 1 output slot
- 1 fuel slot for <ItemLink id="minecraft:charcoal" /> or <ItemLink id="minecraft:coal" /> (40 s each) or
  <ItemLink id="ftbmaterials:coal_coke_gem" /> (80 s)

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="minecraft:calcite" /> | 2 <ItemLink id="fabcore:quicklime" /> | 10 s |

Next: [Bloomery](bloomery.md), [Sinter Plant](sinter_plant.md), [Blast Furnace](blast_furnace.md)

Production lines: [Iron](../lines/iron.md), [Steel](../lines/steel.md)
