---
title: Bronze
sidebar_position: 1
since: "0.26.0"
---
Bronze is three parts copper and one part tin. The copper comes from the machines of [stage 1](../stage-1/index.md); the tin
is washed out of gravel in [stage 2](../stage-2/index.md).

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Stamp Mill](../stage-1/stamp-mill.md) (1) | <Item id="minecraft:raw_copper" /> | <Item id="ftbmaterials:copper_chunk" /> |
| 2 | [Wooden Sluice](../stage-1/wooden-sluice.md) (1) | <Item id="ftbmaterials:copper_chunk" /> + 100 mB Water | <Item id="ftbmaterials:copper_cluster" /> |
| 3 | [Washing Trommel](../stage-2/washing-trommel.md) (2) | <Item id="minecraft:gravel" /> + 100 mB Water | <Item id="minecraft:sand" />, 25 % <Item id="ftbmaterials:tin_chunk" />, 15 % <Item id="minecraft:flint" /> |
| 4 | [Jig Table](../stage-2/jig-table.md) (2) | <Item id="ftbmaterials:tin_chunk" /> + 100 mB Water | <Item id="ftbmaterials:tin_cluster" />, 20 % <Item id="minecraft:gravel" /> |
| 5 | [Smelting Pit](../stage-2/smelting-pit.md) (2) | <Item id="ftbmaterials:copper_cluster" /> or <Item id="ftbmaterials:tin_cluster" /> | 144 mB Molten Copper or Molten Tin |
| 6 | [Crucible Furnace](../stage-2/crucible-furnace.md) (2) | 108 mB Molten Copper + 36 mB Molten Tin | 144 mB Molten Bronze |
| 7 | [Foundry](../stage-2/foundry.md) (2) | 144 mB Molten Bronze + <Item id="fabcore:ingot_mould" /> | <Item id="ftbmaterials:bronze_ingot" /> |

The number after the machine is its stage.

- **Per ingot:** three quarters of a copper cluster and a quarter of a tin cluster. At 25 % tin per gravel, that is
  about one gravel per bronze ingot.
- **Power:** the Stamp Mill, the Wooden Sluice, the Washing Trommel and the Jig Table turn with Create rotation. The
  Smelting Pit and the Crucible Furnace burn charcoal, coal or coke; Compressed Air makes them faster, but they work without it.
- **Shapes:** the Foundry casts the molten bronze into plates, rods and gears too, with the other
  [moulds](../materials.md); it casts copper and tin the same way.
- **By-products:** the gravel from the Jig Table goes back into the Washing Trommel. Sand and flint are left over.

Bronze makes <Item id="fabcore:bronze_bound_planks" />, the building block of the
[Hammer Mill](../stage-3/hammer-mill.md) of stage 3.
