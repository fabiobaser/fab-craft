---
navigation:
  parent: production_lines.md
  title: Copper and Fire Bricks
  icon: minecraft:copper_ingot
  position: 0
---

# Copper and Fire Bricks

Copper and fired clay need no other metal and no electricity: raw ore is crushed, washed and smelted over a coal fire, and
the kiln that does it is built from the bricks it fires.
Our ancestors began here as well.

## Copper

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Stamp Mill](../machines/stamp_mill.md) (1) | <ItemLink id="minecraft:raw_copper" /> | <ItemLink id="ftbmaterials:copper_chunk" /> |
| 2 | [Wooden Sluice](../machines/wooden_sluice.md) (1) | <ItemLink id="ftbmaterials:copper_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:copper_cluster" /> |
| 3 | [Clay Kiln](../machines/clay_kiln.md) (1) | <ItemLink id="ftbmaterials:copper_cluster" /> | <ItemLink id="minecraft:copper_ingot" /> |

The number after the machine is its stage.

- **Per ingot:** one raw copper.
- **Power:** the Stamp Mill and the Wooden Sluice turn with Create rotation; the Clay Kiln burns charcoal, coal or coke.
- **Molten copper:** for [bronze](bronze.md) the clusters go into the Smelting Pit instead of the Clay Kiln. The
  [Foundry](../machines/foundry.md) casts molten copper into plates, rods and gears.

## Fire Bricks and moulds

| Step | Where | Input | Output |
|---|---|---|---|
| 1 | Crafting | clay ball + sand + gravel | 2 <ItemLink id="fabcore:fire_clay" /> |
| 2 | Crafting | <ItemLink id="fabcore:fire_clay" /> | <ItemLink id="fabcore:unfired_fire_brick" />, or an unfired mould |
| 3 | [Clay Kiln](../machines/clay_kiln.md) (1) or a furnace | <ItemLink id="fabcore:unfired_fire_brick" /> | <ItemLink id="fabcore:fire_brick" /> |
| 4 | Crafting | 4 <ItemLink id="fabcore:fire_brick" /> | <ItemLink id="fabcore:fire_bricks" /> |
| 5 | Crafting | 5 <ItemLink id="fabcore:fire_brick" /> + 4 <ItemLink id="fabcore:quicklime" /> | 4 <ItemLink id="fabcore:refractory_bricks" /> |

- **The first bricks** go through a plain furnace, 20 seconds each, because the Clay Kiln itself is built from Fire
  Bricks. The kiln takes 10 seconds.
- **Moulds** are fired the same way and do not wear out. The [Foundry](../machines/foundry.md) needs them.
- **Refractory Bricks** line the hot furnaces from stage 4 on. The quicklime comes from the
  [Lime Kiln](../machines/lime_kiln.md) (3).

Copper also makes <ItemLink id="fabcore:copper_bound_planks" />, the building block of the wooden machines of stage 2.
