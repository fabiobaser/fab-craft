---
navigation:
  parent: production_lines.md
  title: Bronze
  icon: ftbmaterials:bronze_ingot
  position: 1
since: "0.26.0"
---

# Bronze

Bronze is three parts copper and one part tin. The copper comes as clusters from the first two steps of the
[Copper](copper.md) line; the tin is washed out of gravel or mined as ore.
Neither metal is hard. Together they are.

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Stamp Mill](../machines/stamp_mill.md) (1) | <ItemLink id="minecraft:raw_copper" /> | <ItemLink id="ftbmaterials:copper_chunk" /> |
| 2 | [Wooden Sluice](../machines/wooden_sluice.md) (1) | <ItemLink id="ftbmaterials:copper_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:copper_cluster" /> |
| 3 | [Washing Trommel](../machines/washing_trommel.md) (2) | <ItemLink id="minecraft:gravel" /> + 100 mB Water | <ItemLink id="minecraft:sand" />, 25 % <ItemLink id="ftbmaterials:tin_chunk" />, 15 % <ItemLink id="minecraft:flint" /> |
| 4 | [Jig Table](../machines/jig_table.md) (2) | <ItemLink id="ftbmaterials:tin_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:tin_cluster" />, 20 % <ItemLink id="minecraft:gravel" /> |
| 5 | [Smelting Pit](../machines/smelting_pit.md) (2) | <ItemLink id="ftbmaterials:copper_cluster" /> or <ItemLink id="ftbmaterials:tin_cluster" /> | 144 mB Molten Copper or Molten Tin |
| 6 | [Crucible Furnace](../machines/crucible_furnace.md) (2) | 108 mB Molten Copper + 36 mB Molten Tin | 144 mB Molten Bronze |
| 7 | [Foundry](../machines/foundry.md) (2) | 144 mB Molten Bronze + <ItemLink id="fabcore:ingot_mould" /> | <ItemLink id="ftbmaterials:bronze_ingot" /> |

The number after the machine is its stage.

- **Per ingot:** three quarters of a copper cluster and a quarter of a tin cluster. At 25 % tin per gravel, that is
  about one gravel per bronze ingot.
- **Raw tin** from tin ore gives more tin than gravel: the Stamp Mill crushes it into <ItemLink id="ftbmaterials:tin_chunk" />,
  one from each, and step 4 goes on from there.
- **Power:** the Stamp Mill, the Wooden Sluice, the Washing Trommel and the Jig Table turn with Create rotation. The
  Smelting Pit and the Crucible Furnace burn charcoal, coal or coke; Compressed Air makes them faster, but they work without it.
- **Carrying:** the [Fluid Ladle](../mechanics/fluid_ladle.md) takes the molten metal from machine to machine by hand.
- **Shapes:** the Foundry casts the molten bronze into plates, rods and gears too, with the other
  [moulds](../materials.md); it casts copper and tin the same way.
- **By-products:** the gravel from the Jig Table goes back into the Washing Trommel. Sand and flint are left over.

Bronze makes <ItemLink id="fabcore:bronze_bound_planks" />, the building block of the
[Hammer Mill](../machines/hammer_mill.md) of stage 3.
