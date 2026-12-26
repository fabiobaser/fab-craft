---
navigation:
  parent: machine_groups/kilns.md
  title: Roasting Kiln
  icon: fabcore:roasting_kiln
  position: 2
item_ids:
  - fabcore:roasting_kiln
since: "0.9.0"
since_sections:
  Crafting: "0.18.0"
---

# Roasting Kiln

The Roasting Kiln roasts ground iron ore, so the [Bloomery](bloomery.md) can reduce it more easily. It also smelts
lead.
Iron it only prepares. Lead does not need more than this.

## How it works

Roasting heats ore in plenty of air, well below its melting point. The heat drives out water and carbon dioxide that are
bound in the ore, and burns off sulfur, which would make the iron brittle. The ore loses weight, turns red-brown and
becomes porous and crumbly. In the furnace the reducing gases then get into the porous ore much more easily.

Lead ore is different. Its sulfur is the fuel: while one part of the ore roasts to lead oxide, the oxide reacts with the
ore that is still raw, the sulfur leaves as gas, and lead runs out at the bottom. It melts at 327 °C, so this small fire
is enough.

Early ironworkers roasted ore in a clamp: a low walled heap of ore and fuel that smoulders for days. Air comes in through
arches at the bottom.

The kiln burns <ItemLink id="minecraft:charcoal" />, <ItemLink id="minecraft:coal" /> or
<ItemLink id="ftbmaterials:coal_coke_gem" />. While it works, the two fires in the front arches
flicker and the heap of ore glows.

## Crafting

<RecipeFor id="roasting_kiln" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/roasting_kiln_structure.snbt" />
</GameScene>

The Roasting Kiln is 3 × 2 × 3 blocks (width × height × depth) of <ItemLink id="minecraft:stone_bricks" />. The middle
block of the top layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:roasting_kiln" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/roasting_kiln_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="2" z="3" />
</GameScene>

An open clamp: low stone walls with two fire arches in front around a smouldering heap of ore. While working, the fires
burn and the heap glows.

## Inputs and outputs

- 1 input slot
- 1 output slot
- 1 fuel slot for <ItemLink id="minecraft:charcoal" /> or <ItemLink id="minecraft:coal" /> (40 s each) or
  <ItemLink id="ftbmaterials:coal_coke_gem" /> (80 s)

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="fabcore:ground_iron_ore" /> | <ItemLink id="fabcore:roasted_iron_ore" /> | 8 s |
| <ItemLink id="ftbmaterials:lead_cluster" /> | <ItemLink id="ftbmaterials:lead_ingot" /> | 8 s |
| <ItemLink id="ftbmaterials:iron_dust" /> | <ItemLink id="fabcore:roasted_iron_ore" /> | 8 s |
| <ItemLink id="ftbmaterials:iron_clump" /> | <ItemLink id="fabcore:roasted_iron_ore" /> | 8 s |
| <ItemLink id="ftbmaterials:lead_dust" /> | <ItemLink id="ftbmaterials:lead_ingot" /> | 8 s |
| <ItemLink id="ftbmaterials:lead_clump" /> | <ItemLink id="ftbmaterials:lead_ingot" /> | 8 s |

Before: [Edge Runner Mill](edge_runner_mill.md); for lead: [Jig Table](jig_table.md). Next: [Bloomery](bloomery.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Iron](../lines/iron.md), [Zinc, Lead, Osmium and Uranium](../lines/other_metals.md)
