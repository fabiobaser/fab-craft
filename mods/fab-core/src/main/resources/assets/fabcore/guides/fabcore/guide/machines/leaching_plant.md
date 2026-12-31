---
navigation:
  parent: machine_groups/chemistry.md
  title: Leaching Plant
  icon: fabcore:leaching_plant
  position: 3
item_ids:
  - fabcore:leaching_plant
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Leaching Plant

The Leaching Plant dissolves the alumina out of bauxite slurry and leaves the red mud behind. It also makes magnesium
chloride from brine for the titanium chain, Frother and Ammonium Chloride from coal tar for the platinum line, and
yellowcake from raw uranium.
Red mud is the price of aluminium. Our ancestors never
found much use for it.

## How it works

**Bauxite.** Leaching means dissolving the wanted part of an ore and leaving the rest. In the Bayer process the bauxite
slurry is heated with caustic soda (sodium hydroxide) in tall, stirred tanks, the digesters. The aluminium hydroxide in
the bauxite dissolves; the iron oxides and sand do not. In settling tanks the undissolved rest sinks to the bottom as red
mud, coloured by its iron, and slow rakes push it out. The clear liquor is cooled and seeded with a few crystals, and
pure aluminium hydroxide, alumina hydrate, crystallises out of it.

**Brine.** Sea water and salt lakes hold a lot of magnesium. Adding lime makes it settle out as magnesium hydroxide, and
hydrochloric acid dissolves that into magnesium chloride. This is the old Dow process for magnesium.

**Coal tar.** Coal tar is a mixture of hundreds of substances, and lye and acid each take their own share out of it. Lye
binds the cresylic acid, an oil that froths strongly and was long the usual frother of the ore mills. The watery gas
liquor that comes over with the tar is full of ammonia, and hydrochloric acid turns that into ammonium chloride, sal
ammoniac.

**Platinum.** Ammonium chloride makes the platinum fall out of Chloroplatinic Acid as a yellow salt that hardly dissolves
in water. The other metals stay in the liquid, so this step also cleans the platinum.

**Uranium.** Sulfuric acid dissolves the uranium out of its ore. What is won back from the acid is a yellow powder, the
yellowcake.

Here, sodium (a Mekanism gas) stands for the caustic soda. While it works, the stirrer in the digester turns, the
rake in the settling tank goes round and the status lamp blinks.

## Crafting

<RecipeFor id="leaching_plant" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/leaching_plant_structure.snbt" />
</GameScene>

The Leaching Plant is 7 × 4 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:steel_casing" />
- two tanks of <ItemLink id="fabcore:steel_casing" />, each with a sight glass of <ItemLink id="minecraft:glass" /> at the front
- the stirrer motors of <ItemLink id="create:industrial_iron_block" /> on the tanks, with a bridge of <ItemLink id="fabcore:steel_casing" /> between them

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Steel Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:leaching_plant" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/leaching_plant_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="4" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around
the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 input tank of 8000 mB for Bauxite Slurry, Coal Tar, Chloroplatinic Acid or Epoxy Resin
- 2 gas tanks of 16 000 mB each
- 2 output slots
- 1 output tank of 8000 mB for Frother
- FE storage of 163 840 FE

Sodium comes from the [Electrolyzer](electrolyzer.md), hydrogen chloride and sulfuric acid from the
[Chemical Reactor](chemical_reactor.md). The brine comes from Mekanism's Thermal Evaporation Plant; this machine takes it
as a gas, which Mekanism's Rotary Condensentrator makes of the fluid.

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 1000 mB Bauxite Slurry + 200 mB Sodium | 2 <ItemLink id="fabcore:alumina_hydrate" />, <ItemLink id="fabcore:red_mud" /> | 10 s | 128 FE/t |
| 1000 mB Brine + 200 mB Hydrogen Chloride + <ItemLink id="fabcore:quicklime" /> | <ItemLink id="fabcore:magnesium_chloride" /> | 8 s | 96 FE/t |
| 1000 mB Brine + 200 mB Hydrogen Chloride | <ItemLink id="fabcore:boric_acid" /> | 8 s | 96 FE/t |
| 250 mB Coal Tar + 100 mB Sodium | 250 mB Frother | 8 s | 768 FE/t |
| 250 mB Coal Tar + 200 mB Hydrogen Chloride | <ItemLink id="fabcore:ammonium_chloride" /> | 8 s | 768 FE/t |
| 250 mB Chloroplatinic Acid + <ItemLink id="fabcore:ammonium_chloride" /> | <ItemLink id="fabcore:platinum_salt" /> | 10 s | 768 FE/t |
| <ItemLink id="ftbmaterials:uranium_raw_ore" /> + 250 mB Sulfuric Acid | <ItemLink id="mekanism:yellow_cake_uranium" /> | 10 s | 768 FE/t |
| 5 <ItemLink id="ftbmaterials:iron_shard" /> + 50 mB Epoxy Resin + 200 mB Hydrogen Chloride | 5 <ItemLink id="ftbmaterials:iron_crystal" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:copper_shard" /> + 50 mB Epoxy Resin + 200 mB Hydrogen Chloride | 5 <ItemLink id="ftbmaterials:copper_crystal" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:gold_shard" /> + 50 mB Epoxy Resin + 200 mB Hydrogen Chloride | 5 <ItemLink id="ftbmaterials:gold_crystal" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:tin_shard" /> + 50 mB Epoxy Resin + 200 mB Hydrogen Chloride | 5 <ItemLink id="ftbmaterials:tin_crystal" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:zinc_shard" /> + 50 mB Epoxy Resin + 200 mB Hydrogen Chloride | 5 <ItemLink id="ftbmaterials:zinc_crystal" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:lead_shard" /> + 50 mB Epoxy Resin + 200 mB Hydrogen Chloride | 5 <ItemLink id="ftbmaterials:lead_crystal" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:osmium_shard" /> + 50 mB Epoxy Resin + 200 mB Hydrogen Chloride | 5 <ItemLink id="ftbmaterials:osmium_crystal" /> | 10 s | 8192 FE/t |
| 5 <ItemLink id="ftbmaterials:uranium_shard" /> + 50 mB Epoxy Resin + 200 mB Hydrogen Chloride | 5 <ItemLink id="ftbmaterials:uranium_crystal" /> | 10 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:uranium_dust" /> + 250 mB Sulfuric Acid | <ItemLink id="mekanism:yellow_cake_uranium" /> | 10 s | 768 FE/t |
| <ItemLink id="ftbmaterials:uranium_clump" /> + 250 mB Sulfuric Acid | <ItemLink id="mekanism:yellow_cake_uranium" /> | 10 s | 768 FE/t |

Shards dissolve in Hydrogen Chloride, and the Epoxy Resin of the [Resin Reactor](resin_reactor.md) (stage 7) takes the
metal out of the solution again: it grows as crystals for the [Electrolytic Cell](electrolytic_cell.md).

With Quicklime the brine gives Magnesium Chloride, without it Boric Acid, which the [Arc Furnace](arc_furnace.md) turns into
Boron.

The gas decides what becomes of the Coal Tar from the [Coking Oven](coking_oven.md). Frother is for the
[Flotation Cell](flotation_cell.md); it leaves through a fluid output hatch. Ammonium Chloride
goes back into this machine with the Chloroplatinic Acid of the [Chlorinator](chlorinator.md); the Platinum Salt then goes
to the [Calciner](calciner.md).

Before: [Ball Mill](ball_mill.md), [Electrolyzer](electrolyzer.md). Next: [Calciner](calciner.md), [Electrolytic Cell](electrolytic_cell.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Aluminium](../lines/aluminium.md), [Titanium](../lines/titanium.md), [Platinum](../lines/platinum.md),
[Zinc, Lead, Osmium and Uranium](../lines/other_metals.md)
