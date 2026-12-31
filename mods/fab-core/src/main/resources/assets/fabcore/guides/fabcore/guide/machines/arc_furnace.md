---
navigation:
  parent: machine_groups/smelting.md
  title: Arc Furnace
  icon: fabcore:arc_furnace
  position: 7
item_ids:
  - fabcore:arc_furnace
since: "0.10.0"
since_sections:
  Crafting: "0.32.0"
  Exhaust: "0.20.0"
---

# Arc Furnace

The Arc Furnace reduces quartz with coke to metallurgical silicon. It is the first machine of the silicon chain,
and it smelts rare raw metals, steel, bronze and washed ores.
It is loud, bright and greedy for current. There is no gentler way.

## How it works

Quartz is silicon dioxide, and silicon holds its oxygen very tightly. Carbon can only take it at about 2000 °C, and
that heat is reached with electric arcs. In a submerged arc furnace, three huge graphite electrodes, each as thick as a
tree trunk, reach down into a charge of quartz and coke. The current flows through the charge and through arcs at the
electrode tips, deep inside it. The carbon takes the oxygen from the quartz and leaves as carbon monoxide, which burns
at the top under the fume hood:

SiO2 + 2 C → Si + 2 CO

Liquid silicon collects at the bottom and is tapped. It is about 98 % pure: good enough for alloys and chemistry, but
far too impure for chips. The [Siemens Reactor](siemens_reactor.md) purifies it.

The Arc Furnace needs more power than any other machine. While it works, the arcs flicker, the electrodes
twitch, the tap glows and the status light pulses.

## Crafting

<RecipeFor id="arc_furnace" />

The <ItemLink id="fabcore:heat_regulator" /> comes from the ship: call another capsule of the
[Orbital Anchor](orbital_anchor.md)'s phase *Anchor Field*.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/arc_furnace_structure.snbt" />
</GameScene>

The Arc Furnace is 5 × 5 × 5 blocks (width × height × depth):

- the round furnace of <ItemLink id="fabcore:refractory_bricks" />, with an <ItemLink id="minecraft:magma_block" /> at the front as the melt
- the round roof of <ItemLink id="fabcore:aluminium_casing" />
- on the roof an <ItemLink id="fabcore:exhaust_port" />, with three electrodes of <ItemLink id="ftbmaterials:graphite_block" /> around it

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Any Aluminium Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:arc_furnace" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/arc_furnace_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="5" z="5" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Exhaust

The Arc Furnace's fumes leave through the Exhaust Port. Lead them away with an Exhaust Stack of Mekanism Diesel Generators
in the open air, on the port or at the end of Exhaust Pipes, see [Exhaust](../mechanics/exhaust.md). Otherwise they collect where they
escape: everyone within 5 blocks gets Nausea and Weakness while the machine works.

## Inputs and outputs

- 3 input slots
- 1 output slot
- FE storage of 1 638 400 FE, filled with up to 163 840 FE per tick

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <ItemLink id="minecraft:quartz" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="fabcore:metallurgical_silicon" /> | 10 s | 8192 FE/t |
| 4 <ItemLink id="minecraft:bone_meal" /> + <ItemLink id="minecraft:quartz" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | 2 <ItemLink id="fabcore:phosphorus" /> | 10 s | 8192 FE/t |
| 2 <ItemLink id="fabcore:boric_acid" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="fabcore:boron" /> | 10 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:nickel_raw_ore" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:nickel_ingot" /> | 10 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:silver_raw_ore" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:silver_ingot" /> | 10 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:antimony_raw_ore" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:antimony_ingot" /> | 10 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:tungsten_raw_ore" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:tungsten_ingot" /> | 10 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:iridium_raw_ore" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:iridium_ingot" /> | 10 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:nickel_dirty_dust" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:nickel_ingot" /> | 10 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:silver_dirty_dust" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:silver_ingot" /> | 10 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:tungsten_dirty_dust" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:tungsten_ingot" /> | 10 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:iridium_dirty_dust" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="ftbmaterials:iridium_ingot" /> | 10 s | 8192 FE/t |
| 4 <ItemLink id="minecraft:iron_ingot" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | 4 <ItemLink id="ftbmaterials:steel_ingot" /> | 10 s | 8192 FE/t |
| 3 <ItemLink id="minecraft:copper_ingot" /> + <ItemLink id="ftbmaterials:tin_ingot" /> | 4 <ItemLink id="ftbmaterials:bronze_ingot" /> | 10 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:iron_dust" /> | <ItemLink id="minecraft:iron_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:iron_clump" /> | <ItemLink id="minecraft:iron_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:copper_dust" /> | <ItemLink id="minecraft:copper_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:copper_clump" /> | <ItemLink id="minecraft:copper_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:gold_dust" /> | <ItemLink id="minecraft:gold_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:gold_clump" /> | <ItemLink id="minecraft:gold_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:tin_dust" /> | <ItemLink id="ftbmaterials:tin_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:tin_clump" /> | <ItemLink id="ftbmaterials:tin_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:zinc_dust" /> | <ItemLink id="ftbmaterials:zinc_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:zinc_clump" /> | <ItemLink id="ftbmaterials:zinc_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:lead_dust" /> | <ItemLink id="ftbmaterials:lead_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:lead_clump" /> | <ItemLink id="ftbmaterials:lead_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:osmium_dust" /> | <ItemLink id="ftbmaterials:osmium_ingot" /> | 3 s | 8192 FE/t |
| <ItemLink id="ftbmaterials:osmium_clump" /> | <ItemLink id="ftbmaterials:osmium_ingot" /> | 3 s | 8192 FE/t |

Nickel, silver, antimony, tungsten and iridium have no ore in the world: the raw ones come from essences, bees and
meteors, the dirty dust is a by-product of the [Flotation Cell](flotation_cell.md).

It also takes over from the furnaces of the early stages: steel straight from iron ingots, bronze from its two metals, and
ingots from the washed dust and clumps of an ore. Only uranium needs its
[Leaching Plant](leaching_plant.md) first.

With bone meal in it the furnace makes Phosphorus, not silicon. Boric Acid comes from the
[Leaching Plant](leaching_plant.md); Phosphorus and Boron dope silicon in the [Calciner](calciner.md) and the
[Ion Implanter](ion_implanter.md).

Next: [Siemens Reactor](siemens_reactor.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Silicon and Chips](../lines/chips.md), [Zinc, Lead, Osmium and Uranium](../lines/other_metals.md)
