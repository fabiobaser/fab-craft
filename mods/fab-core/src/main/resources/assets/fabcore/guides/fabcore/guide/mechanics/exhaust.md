---
navigation:
  parent: mechanics.md
  title: Exhaust
  icon: fabcore:exhaust_port
  position: 8
item_ids:
  - fabcore:exhaust_port
since: "0.20.0"
---

# Exhaust

The burning machines from stage 4 on give off fumes while they work. They leave through the
<ItemLink id="fabcore:exhaust_port" />, a block in the top layer of the machine.
The archive has a long list of people who
thought a chimney could wait.

## Leading the fumes away

Use the exhaust system of Mekanism Diesel Generators: put an Exhaust Stack on the port, or Exhaust Pipes (with Silencers
and Wall Bulkheads, if you like) up to a stack in the open air. The stack then smokes while the machine works.

Without a stack, with a stack under a roof or with an open pipe, the fumes collect where they escape and make everyone
near them sick while the machine works. The machine itself keeps working.

| Machine | Reaches | Effects |
|---|---|---|
| [Boiler](../machines/boiler.md), [Sinter Plant](../machines/sinter_plant.md), [Arc Furnace](../machines/arc_furnace.md), [Steam Cracker](../machines/steam_cracker.md) | 5 blocks | Nausea, Weakness |
| [Bessemer Converter](../machines/bessemer_converter.md) | 6 blocks | Nausea, Weakness |
| [Coking Oven](../machines/coking_oven.md) | 6 blocks | Nausea, Weakness, Poison |
| [Peirce-Smith Converter](../machines/peirce_smith_converter.md) | 6 blocks | Nausea, Poison |
| [Blast Furnace](../machines/blast_furnace.md) | 8 blocks | Nausea, Weakness, Poison |

## Crafting

<RecipeFor id="exhaust_port" />
