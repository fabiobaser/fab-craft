---
navigation:
  parent: production_lines.md
  title: Iron
  icon: minecraft:iron_ingot
  position: 2
---

# Iron

A charcoal fire cannot melt iron. The iron line of [stage 3](../stage-3.md) reduces the ore to a solid bloom and forges
it into ingots, the way iron was made before the blast furnace.

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Stamp Mill](../machines/stamp_mill.md) (1) | <ItemLink id="minecraft:raw_iron" /> | <ItemLink id="ftbmaterials:iron_chunk" /> |
| 2 | [Wooden Sluice](../machines/wooden_sluice.md) (1) | <ItemLink id="ftbmaterials:iron_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:iron_cluster" /> |
| 3 | [Edge Runner Mill](../machines/edge_runner_mill.md) (3) | <ItemLink id="ftbmaterials:iron_cluster" /> | <ItemLink id="fabcore:ground_iron_ore" />, 25 % a second one |
| 4 | [Roasting Kiln](../machines/roasting_kiln.md) (3) | <ItemLink id="fabcore:ground_iron_ore" /> | <ItemLink id="fabcore:roasted_iron_ore" /> |
| 5 | [Lime Kiln](../machines/lime_kiln.md) (3) | <ItemLink id="minecraft:calcite" /> | 2 <ItemLink id="fabcore:quicklime" /> |
| 6 | [Bloomery](../machines/bloomery.md) (3) | 2 <ItemLink id="fabcore:roasted_iron_ore" /> + <ItemLink id="fabcore:quicklime" /> | <ItemLink id="fabcore:iron_bloom" />, <ItemLink id="fabcore:slag" /> |
| 7 | [Hammer Mill](../machines/hammer_mill.md) (3) | <ItemLink id="fabcore:iron_bloom" /> | 2 <ItemLink id="minecraft:iron_ingot" /> |

The number after the machine is its stage.

- **Per ingot:** one raw iron gives 1.25 ground ore on average, so 1.6 raw iron make one bloom and two ingots: about
  0.8 raw iron per ingot. Each bloom also takes half a calcite.
- **Power:** the Stamp Mill, the Wooden Sluice, the Edge Runner Mill and the Hammer Mill turn with Create rotation; the kilns and the
  Bloomery burn charcoal, coal or coke. Compressed Air makes the Bloomery faster (12 s instead of 20 s).
- **Plates:** the Hammer Mill also hammers iron, copper and bronze ingots into plates.

Iron plates make the <ItemLink id="fabcore:riveted_iron_casing" /> of stage 4, and Quicklime with Fire Bricks makes
the <ItemLink id="fabcore:refractory_bricks" /> of the hot furnaces from stage 4 on. From there the [Steel](steel.md)
line goes on.
