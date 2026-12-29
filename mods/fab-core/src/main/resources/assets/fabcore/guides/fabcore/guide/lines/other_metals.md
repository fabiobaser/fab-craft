---
navigation:
  parent: production_lines.md
  title: Zinc, Lead, Osmium and Uranium
  icon: ftbmaterials:osmium_ingot
  position: 10
since: "0.28.4"
---

# Zinc, Lead, Osmium and Uranium

These four metals are not part of the way from stage to stage, but the machines of other mods ask for them. A furnace
cannot smelt their raw ores. Each has a short line through machines you already build.
None of them is difficult. Each of them has one bad habit.

The number after the machine is its stage. Every line gives one ingot for each raw ore. From stage 5 on,
[Ore Multiplication](ore_multiplication.md) gets more out of it.

## Zinc

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Stamp Mill](../machines/stamp_mill.md) (1) | <ItemLink id="ftbmaterials:zinc_raw_ore" /> | <ItemLink id="ftbmaterials:zinc_chunk" /> |
| 2 | [Jig Table](../machines/jig_table.md) (2) | <ItemLink id="ftbmaterials:zinc_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:zinc_cluster" />, 20 % <ItemLink id="minecraft:gravel" /> |
| 3 | [Clay Kiln](../machines/clay_kiln.md) (1) | <ItemLink id="ftbmaterials:zinc_cluster" /> | <ItemLink id="ftbmaterials:zinc_ingot" /> |

Zinc boils before it can be tapped, so it is made in closed clay vessels. You can make it from stage 2 on, with the Jig
Table. Create's zinc ore gives the raw zinc.

## Lead

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Stamp Mill](../machines/stamp_mill.md) (1) | <ItemLink id="ftbmaterials:lead_raw_ore" /> | <ItemLink id="ftbmaterials:lead_chunk" /> |
| 2 | [Jig Table](../machines/jig_table.md) (2) | <ItemLink id="ftbmaterials:lead_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:lead_cluster" />, 20 % <ItemLink id="minecraft:gravel" /> |
| 3 | [Roasting Kiln](../machines/roasting_kiln.md) (3) | <ItemLink id="ftbmaterials:lead_cluster" /> | <ItemLink id="ftbmaterials:lead_ingot" /> |

Lead stops radiation: Mekanism's hazmat suit and its fission reactor are made with it.

## Osmium

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Jaw Crusher](../machines/jaw_crusher.md) (4) | <ItemLink id="ftbmaterials:osmium_raw_ore" /> + 50 mB Steam | <ItemLink id="ftbmaterials:osmium_chunk" /> |
| 2 | [Sinter Plant](../machines/sinter_plant.md) (4) | 2 <ItemLink id="ftbmaterials:osmium_chunk" /> + <ItemLink id="fabcore:quicklime" /> + <ItemLink id="ftbmaterials:coal_coke_dust" /> + 200 mB Compressed Air | 2 <ItemLink id="ftbmaterials:osmium_ingot" /> |

Osmium opens Mekanism: the Metallurgic Infuser, the basic control circuit and the steel casing need it. In this modpack
each control circuit also takes a circuit of Fab Core: a <ItemLink id="fabcore:vacuum_tube" />, then an Analog, an
Electronic and a Digital Circuit. The osmium chunks
that the [Platinum](platinum.md) line gives now and then go into step 2.

## Uranium

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Leaching Plant](../machines/leaching_plant.md) (5) | <ItemLink id="ftbmaterials:uranium_raw_ore" /> + 250 mB Sulfuric Acid | <ItemLink id="mekanism:yellow_cake_uranium" /> |
| 2 | [Kroll Reactor](../machines/kroll_reactor.md) (6) | <ItemLink id="mekanism:yellow_cake_uranium" /> + 2 <ItemLink id="fabcore:magnesium_ingot" /> | <ItemLink id="ftbmaterials:uranium_ingot" /> |

Mekanism's nuclear fuel starts from the yellowcake, so for the reactor step 1 is enough. Sulfuric acid comes from
the [Chemical Reactor](../machines/chemical_reactor.md), magnesium from the [Electrolytic Cell](../machines/electrolytic_cell.md).

## Metals without an ore

Nickel, silver, antimony, tungsten and iridium have no ore in the world. All but antimony are by-products of the
[Flotation Cell](../machines/flotation_cell.md), see [Ore Multiplication](ore_multiplication.md). If essences, bees or a meteor bring you their raw
ore, the [Arc Furnace](../machines/arc_furnace.md) of stage 6 smelts it with coal coke:

| Input | Output |
|---|---|
| <ItemLink id="ftbmaterials:nickel_raw_ore" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:nickel_ingot" /> |
| <ItemLink id="ftbmaterials:silver_raw_ore" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:silver_ingot" /> |
| <ItemLink id="ftbmaterials:antimony_raw_ore" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:antimony_ingot" /> |
| <ItemLink id="ftbmaterials:tungsten_raw_ore" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:tungsten_ingot" /> |
| <ItemLink id="ftbmaterials:iridium_raw_ore" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:iridium_ingot" /> |

Raw aluminium goes into the [Jaw Crusher](../machines/jaw_crusher.md) and becomes bauxite dust for the
[Aluminium](aluminium.md) line.
