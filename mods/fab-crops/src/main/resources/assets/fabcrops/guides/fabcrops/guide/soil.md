---
navigation:
  title: Soil
  parent: index.md
  icon: minecraft:farmland
  position: 25
since: "0.13.0"
---

# Soil

<ItemLink id="crop_sticks" /> store **Moisture** and **Nutrients**, both from 0% to 100%. New sticks start at 0%. The values stay
in the sticks when you harvest or change the plant. They are lost only when you break the sticks, so use a
<ItemLink id="spade" /> to take a plant out.

Plants never die. If something is missing, they only grow slower.

## Moisture

A growing plant uses 5% per minute. Wet farmland and rain fill the sticks by themselves, so a plant near water always has
enough. You can also use these items on the sticks:

| Item | Moisture |
| --- | --- |
| <ItemLink id="minecraft:water_bucket" /> | 100% |
| Water Bottle | 35% |

A plant without Moisture is **Dry** and grows at half speed. Each point of Resilience gives back 5% of the speed. With
Resilience 10, a plant does not need water.

## Nutrients

Better plants need more. The demand of a plant is its Growth plus its Yield. The Trait Frugal lowers it by 4.

Farmland covers a demand of 6 for free. That is enough for all normal seeds. Everything above needs Nutrients from the
sticks: 0.15% per minute for each point. A plant with Growth 10 and Yield 10 uses about 5% until it is ripe.

Use <ItemLink id="minecraft:bone_meal" /> on the sticks to add 25%. It does not make the plant grow at once.
<ItemLink id="plant_fiber" /> from [weeds](weeds.md) adds 5%. With Fab Core, two fertilizers from its Chemical Reactor are
stronger: Ammonium Sulfate adds 50% and NPK Fertilizer 100%.

A plant that needs Nutrients but has none is **Underfed** and grows at half speed. Weeds also grow more often next to
it.

Fertilized parents also have better children, see [Breeding](breeding.md).
