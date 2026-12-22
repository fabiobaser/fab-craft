---
title: Iron
sidebar_position: 2
since: "0.26.0"
---
A charcoal fire cannot melt iron. The iron line of [stage 3](../stage-3/index.md) reduces the ore to a solid bloom and forges
it into ingots, the way iron was made before the blast furnace.

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Stamp Mill](../stage-1/stamp-mill.md) (1) | <Item id="minecraft:raw_iron" /> | <Item id="ftbmaterials:iron_chunk" /> |
| 2 | [Wooden Sluice](../stage-1/wooden-sluice.md) (1) | <Item id="ftbmaterials:iron_chunk" /> + 100 mB Water | <Item id="ftbmaterials:iron_cluster" /> |
| 3 | [Edge Runner Mill](../stage-3/edge-runner-mill.md) (3) | <Item id="ftbmaterials:iron_cluster" /> | <Item id="fabcore:ground_iron_ore" />, 25 % a second one |
| 4 | [Roasting Kiln](../stage-3/roasting-kiln.md) (3) | <Item id="fabcore:ground_iron_ore" /> | <Item id="fabcore:roasted_iron_ore" /> |
| 5 | [Lime Kiln](../stage-3/lime-kiln.md) (3) | <Item id="minecraft:calcite" /> | 2 <Item id="fabcore:quicklime" /> |
| 6 | [Bloomery](../stage-3/bloomery.md) (3) | 2 <Item id="fabcore:roasted_iron_ore" /> + <Item id="fabcore:quicklime" /> | <Item id="fabcore:iron_bloom" />, <Item id="fabcore:slag" /> |
| 7 | [Hammer Mill](../stage-3/hammer-mill.md) (3) | <Item id="fabcore:iron_bloom" /> | 2 <Item id="minecraft:iron_ingot" /> |

The number after the machine is its stage.

- **Per ingot:** one raw iron gives 1.25 ground ore on average, so 1.6 raw iron make one bloom and two ingots: about
  0.8 raw iron per ingot. Each bloom also takes half a calcite.
- **Power:** the Stamp Mill, the Wooden Sluice, the Edge Runner Mill and the Hammer Mill turn with Create rotation; the kilns and the
  Bloomery burn charcoal, coal or coke. Compressed Air makes the Bloomery faster (12 s instead of 20 s).
- **Plates:** the Hammer Mill also hammers iron, copper and bronze ingots into plates.

Iron plates make the <Item id="fabcore:riveted_iron_casing" /> of stage 4, and Quicklime with Fire Bricks makes
the <Item id="fabcore:refractory_bricks" /> of the hot furnaces from stage 4 on. From there the [Steel](./steel.md)
line goes on.
