---
navigation:
  title: Growing and Harvesting
  parent: index.md
  icon: minecraft:wheat
  position: 20
item_ids:
  - seed
since: "0.3.0"
---

# Growing and Harvesting

A plant grows on its own as long as its chunk is loaded. Most crops need 8 minutes at Growth 1. Each more point of
[Growth](genetics.md) makes them 25% faster. Plants without water or with too few nutrients grow slower, see [Soil](soil.md). So do plants infested by
[weeds](weeds.md). With Mystical Agriculture, Growth Accelerators below the soil make plants faster, see
[Mystical Agriculture](mystical-agriculture.md#growth-accelerators).

**Right-click** a ripe plant to harvest it. The plant stays in the sticks, keeps its genome and starts to grow again. Each
point of [Yield](genetics.md) above 1 gives 25% more items.

A harvest gives no extra seeds. To get more plants, [breed](breeding.md) them.

If JEI or EMI is installed, look up the recipe of a harvest item, such as a potato. It shows the seed, its soil, what one
harvest gives, the nutrient demand and how long a new seed takes to ripen.

Use a <ItemLink id="spade" /> to take a plant out, or break the sticks. You always get its seed back, and the harvest too if it is ripe. You cannot lose a
bred plant.

## Seeds

A plant with the normal genes of its crop gives back the normal seed. A plant with other genes gives a special seed that
keeps its genome. You can plant these seeds only in <ItemLink id="crop_sticks" />. The tooltip of a seed shows its genes.
Seeds with the same genes stack.
