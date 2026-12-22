---
navigation:
  parent: index.md
  title: "Stage 4: Steel"
  icon: fabcore:bessemer_converter
  position: 4
---

# Stage 4: Steel

Stage 4 is the steam era of heavy riveted iron. Nothing in it needs electricity: the
[Boiler](machines/boiler.md) burns coal or coke and makes steam, and the [Blowing Engine](machines/blowing_engine.md)
turns steam into Compressed Air. It makes steel the way steel works made it in the 19th century: crush the ore, bake
fine ore into sinter, make coke from coal, smelt pig iron in the blast furnace and blow its carbon out with air.

The chain: [Jaw Crusher](machines/jaw_crusher.md) and [Coking Oven](machines/coking_oven.md) feed the
[Sinter Plant](machines/sinter_plant.md); sinter, coke and quicklime go into the
[Blast Furnace](machines/blast_furnace.md); the [Bessemer Converter](machines/bessemer_converter.md), the gate machine of
this stage, turns pig iron into steel; and the [Steam Hammer](machines/steam_hammer.md) forges iron, steel and
aluminium into plates, and steel plates into beams.

The power of the stage:

| Machine | Runs on |
|---|---|
| Jaw Crusher, Steam Hammer, Blowing Engine, Rubber Mixing Mill, Vulcanizer, Jumbo Dynamo | steam (Mekanism gas) from the Boiler |
| Sinter Plant, Blast Furnace, Bessemer Converter | Compressed Air from the Blowing Engine |
| Coking Oven | nothing: the coal heats itself |
| Boiler | coal, charcoal or coke |

The smallest Boiler runs a Blowing Engine, a Steam Hammer and a Jaw Crusher; one Blowing Engine runs a Bessemer Converter, a
Blast Furnace and a Sinter Plant.

The machines are built from <ItemLink id="fabcore:riveted_iron_casing" />, the hot ones also from
<ItemLink id="fabcore:refractory_bricks" />.

Rubber is made with steam alone: the [Rubber Mixing Mill](machines/rubber_mixing_mill.md) works sulfur and carbon black into raw rubber, and the [Vulcanizer](machines/vulcanizer.md) cures it into <ItemLink id="fabcore:vulcanized_rubber" />.

With the first steel comes the first electricity: the [Jumbo Dynamo](machines/jumbo_dynamo.md) turns steam into 1,024 FE/t
and gives the water back to the Boiler. The largest Boiler runs two of them.

What this stage unlocks:

- <ItemLink id="ftbmaterials:steel_ingot" /> and steel plates for the <ItemLink id="fabcore:steel_casing" /> of
  stage 5.
- Electricity from steam, to start the machines of stage 5.

Step by step, with every input and by-product: [Steel](lines/steel.md) and [Rubber](lines/rubber.md) lines.

<SubPages />
