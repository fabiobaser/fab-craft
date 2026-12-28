---
navigation:
  parent: machine_groups/kilns.md
  title: Clay Kiln
  icon: fabcore:clay_kiln
  position: 1
item_ids:
  - fabcore:clay_kiln
since: "0.8.3"
since_sections:
  Crafting: "0.18.0"
---

# Clay Kiln

The Clay Kiln smelts copper and zinc and fires Fire Bricks, the building block of the furnaces
of stage 2.
It is the first fire on this
planet that does what it is told.

## How it works

The Clay Kiln is a bottle kiln, the kind of kiln potteries used for centuries. The fire burns in a firebox at the bottom.
The hot gases rise through the round chamber, where the goods stand, and leave through the narrow chimney neck at the
top. The bottle shape makes a strong draught, so the fire gets enough air to reach about 1000 °C without bellows.

That heat is enough for two things. Clay that is fired turns into hard, heat-proof ceramic: the water is driven out and
the clay minerals fuse. And copper, which melts at 1085 °C, can be won from a rich, clean ore concentrate with charcoal,
which takes the oxygen out of the copper ore.

Zinc is harder to catch, because it boils at 907 °C: over an open fire it leaves through the chimney as smoke. So the ore
is sealed into clay retorts together with charcoal. The zinc vapour can only escape through a narrow neck, where it cools
and drips out as metal. Furnaces full of such retorts stood in Zawar, in India, long before Europe could make zinc.

The kiln burns <ItemLink id="minecraft:charcoal" />, <ItemLink id="minecraft:coal" /> or
<ItemLink id="ftbmaterials:coal_coke_gem" />. While it works, flames flicker in the fire mouth, the
spy holes and the chimney throat glow, and smoke rises from the chimney.

## Crafting

<RecipeFor id="clay_kiln" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/clay_kiln_structure.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

The Clay Kiln is 3 × 3 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:fire_bricks" />. The block in the
centre and the middle block of the top layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:clay_kiln" />, in the middle of the front bottom row. The kiln forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/clay_kiln_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="3" z="3" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

A bottle kiln of tan fire bricks on a darker plinth, with two iron hoops, a spy hole on each side and a hollow chimney
neck. The controller is the fire mouth with an iron door. While working, the fire burns and the openings glow.

## Inputs and outputs

- 1 input slot
- 1 output slot
- 1 fuel slot for <ItemLink id="minecraft:charcoal" /> or <ItemLink id="minecraft:coal" /> (40 s each) or
  <ItemLink id="ftbmaterials:coal_coke_gem" /> (80 s)

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="ftbmaterials:copper_cluster" /> | <ItemLink id="minecraft:copper_ingot" /> | 8 s |
| <ItemLink id="ftbmaterials:zinc_cluster" /> | <ItemLink id="ftbmaterials:zinc_ingot" /> | 8 s |
| <ItemLink id="fabcore:unfired_fire_brick" /> | <ItemLink id="fabcore:fire_brick" /> | 10 s |
| <ItemLink id="fabcore:unfired_ingot_mould" /> | <ItemLink id="fabcore:ingot_mould" /> | 10 s |
| <ItemLink id="fabcore:unfired_plate_mould" /> | <ItemLink id="fabcore:plate_mould" /> | 10 s |
| <ItemLink id="fabcore:unfired_rod_mould" /> | <ItemLink id="fabcore:rod_mould" /> | 10 s |
| <ItemLink id="fabcore:unfired_gear_mould" /> | <ItemLink id="fabcore:gear_mould" /> | 10 s |
| <ItemLink id="fabcore:unfired_blade_mould" /> | <ItemLink id="fabcore:blade_mould" /> | 10 s |
| <ItemLink id="ftbmaterials:copper_dust" /> | <ItemLink id="minecraft:copper_ingot" /> | 8 s |
| <ItemLink id="ftbmaterials:copper_clump" /> | <ItemLink id="minecraft:copper_ingot" /> | 8 s |
| <ItemLink id="ftbmaterials:zinc_dust" /> | <ItemLink id="ftbmaterials:zinc_ingot" /> | 8 s |
| <ItemLink id="ftbmaterials:zinc_clump" /> | <ItemLink id="ftbmaterials:zinc_ingot" /> | 8 s |
| <ItemLink id="ftbmaterials:gold_dust" /> | <ItemLink id="minecraft:gold_ingot" /> | 8 s |
| <ItemLink id="ftbmaterials:gold_clump" /> | <ItemLink id="minecraft:gold_ingot" /> | 8 s |

Before: [Stamp Mill](stamp_mill.md), [Wooden Sluice](wooden_sluice.md); for zinc: [Jig Table](jig_table.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Copper and Fire Bricks](../lines/copper.md),
[Zinc, Lead, Osmium and Uranium](../lines/other_metals.md)
