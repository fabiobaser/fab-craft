---
navigation:
  parent: mechanics.md
  title: What Machines Run On
  icon: minecraft:coal
  position: 6
---

# What Machines Run On

Nothing works for nothing. This is what each machine asks for.

| Drive | Comes from | Machines |
|---|---|---|
| Fuel | coal, charcoal, coke | [Clay Kiln](../machines/clay_kiln.md), [Smelting Pit](../machines/smelting_pit.md), [Crucible Furnace](../machines/crucible_furnace.md), [Roasting Kiln](../machines/roasting_kiln.md), [Lime Kiln](../machines/lime_kiln.md), [Bloomery](../machines/bloomery.md), [Boiler](../machines/boiler.md) |
| Rotation | Create | [Stamp Mill](../machines/stamp_mill.md), [Wooden Sluice](../machines/wooden_sluice.md), [Washing Trommel](../machines/washing_trommel.md), [Jig Table](../machines/jig_table.md), [Edge Runner Mill](../machines/edge_runner_mill.md), [Hammer Mill](../machines/hammer_mill.md) |
| Steam | [Boiler](../machines/boiler.md) | [Jaw Crusher](../machines/jaw_crusher.md), [Steam Hammer](../machines/steam_hammer.md), [Rubber Mixing Mill](../machines/rubber_mixing_mill.md), [Vulcanizer](../machines/vulcanizer.md), [Blowing Engine](../machines/blowing_engine.md), [Jumbo Dynamo](../machines/jumbo_dynamo.md) |
| Compressed Air | [Blowing Engine](../machines/blowing_engine.md) | [Sinter Plant](../machines/sinter_plant.md), [Blast Furnace](../machines/blast_furnace.md), [Bessemer Converter](../machines/bessemer_converter.md) |
| Electricity (FE) | [Power](../power.md) | every machine of stages 5 to 7 |
| Nothing | – | [Foundry](../machines/foundry.md), [Coagulation Vat](../machines/coagulation_vat.md), [Coking Oven](../machines/coking_oven.md) (the coal heats itself) |

## Fuel

<ItemLink id="minecraft:coal" /> and <ItemLink id="minecraft:charcoal" /> burn for 40 seconds in a furnace,
<ItemLink id="ftbmaterials:coal_coke_gem" /> for 80. The [Boiler](../machines/boiler.md) burns them faster the bigger it is.

The Smelting Pit, the Crucible Furnace and the Bloomery also take Compressed Air. They work without it, but with it they
are up to 1.7 times as fast.

## Rotation

Connect a Create shaft to the rotation input of the machine; the machine's page shows which block that is. The machine
needs at least 1 RPM and takes at most 64: a faster shaft destroys the rotation input. A
<ItemLink id="create:hand_crank" /> is enough for the Wooden Sluice.

| Machine | Stress |
|---|---|
| Stamp Mill | 4 su per RPM for each stamp |
| Wooden Sluice, Jig Table | 4 su per RPM |
| Washing Trommel, Edge Runner Mill | 8 su per RPM |
| Hammer Mill | 16 su per RPM |

## Steam

Each middle layer of the Boiler makes 20 mB of steam per tick, and it can have 1 to 4 of them. At full work the machines
take:

| Machine | Steam per tick |
|---|---|
| Jaw Crusher | 0.5 mB |
| Rubber Mixing Mill | 1.25 mB |
| Vulcanizer | 1.7 mB |
| Steam Hammer | 2.5 mB |
| Blowing Engine | 5 mB |
| Jumbo Dynamo | 40 mB |

So the smallest Boiler runs one of each except the Jumbo Dynamo. Steam is a gas: it goes through chemical hatches and
Mekanism's pressurized tubes. Before you have tubes, put a crude chemical output hatch of the Boiler right next to a
crude chemical input hatch of the other machine: [Auto IO](hatches.md#auto-io) passes the steam on.

The Boiler takes as much water as it makes steam. The pumps for it are on the page [Water](water.md).

## Compressed Air

One Blowing Engine makes 10 mB of Compressed Air per tick. That is enough for a Bessemer Converter (5 mB), a Blast
Furnace (1.7 mB) and a Sinter Plant (1 mB) together. Compressed Air is a fluid, so it goes through fluid hatches and
fluid pipes.

The [Flotation Cell](../machines/flotation_cell.md), the
[Peirce-Smith Converter](../machines/peirce_smith_converter.md) and the
[Air Separator](../machines/air_separator.md) (5 mB per tick) use Compressed Air as an ingredient and run on electricity.
