---
navigation:
  parent: machine_groups/ore_processing.md
  title: Ball Mill
  icon: fabcore:ball_mill
  position: 7
item_ids:
  - fabcore:ball_mill
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Ball Mill

The Ball Mill grinds bauxite with water into bauxite slurry. It is the first step of the Bayer process, which makes
alumina for aluminium. It also grinds the chunks of other metals to dirty dust, two for each chunk. That
is the step that gets [more ingots out of raw ore](../lines/ore_multiplication.md); for platinum it is the second step of
the [Platinum](../lines/platinum.md) line.
The principle is simple: tumble the ore with something harder, and wait.

## How it works

A ball mill is a large steel drum that lies on its side and turns slowly. It is partly filled with hard steel balls.
As the drum turns, the balls are carried up the wall and then tumble and roll down onto the ore, crushing and rubbing it
into a fine powder. The drum is driven by a big ring gear around it, the girth gear, and a small pinion from the motor.

Bauxite is milled wet: water, or in a real plant the caustic soda liquor, is fed in with the ore, and a thick mud, the
slurry, runs out at the other end. A fine grind gives the liquor a large surface to attack in the
[Leaching Plant](leaching_plant.md).

Platinum ore has to be ground fine as well: its few platinum minerals are tiny grains locked in the rock, and only a
grain that is free of it can float in the [Flotation Cell](flotation_cell.md).

The Ball Mill runs on FE. While it works, the drum and the pinion turn and the status lamp blinks.

## Crafting

<RecipeFor id="ball_mill" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/ball_mill_structure.snbt" />
</GameScene>

The Ball Mill is 5 × 3 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:steel_casing" />. The three blocks in
the middle of the middle layer (in the centre row, from left to right) may be anything, also air.

Place the controller, <ItemLink id="fabcore:ball_mill" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/ball_mill_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Steel Casing blocks join into one frame: the bevelled edge stays only around
the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 input tank of 8000 mB for water
- 1 output tank of 8000 mB for slurry
- 1 output slot for dirty dust
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <ItemLink id="ftbmaterials:bauxite_dust" /> + 1000 mB Water | 1000 mB Bauxite Slurry | 10 s | 96 FE/t |
| <ItemLink id="ftbmaterials:platinum_chunk" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:platinum_dirty_dust" /> | 8 s | 768 FE/t |
| <ItemLink id="ftbmaterials:iron_chunk" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:iron_dirty_dust" /> | 8 s | 96 FE/t |
| <ItemLink id="ftbmaterials:copper_chunk" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:copper_dirty_dust" /> | 8 s | 96 FE/t |
| <ItemLink id="ftbmaterials:gold_chunk" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:gold_dirty_dust" /> | 8 s | 96 FE/t |
| <ItemLink id="ftbmaterials:tin_chunk" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:tin_dirty_dust" /> | 8 s | 96 FE/t |
| <ItemLink id="ftbmaterials:zinc_chunk" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:zinc_dirty_dust" /> | 8 s | 96 FE/t |
| <ItemLink id="ftbmaterials:lead_chunk" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:lead_dirty_dust" /> | 8 s | 96 FE/t |
| <ItemLink id="ftbmaterials:osmium_chunk" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:osmium_dirty_dust" /> | 8 s | 96 FE/t |
| <ItemLink id="ftbmaterials:uranium_chunk" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:uranium_dirty_dust" /> | 8 s | 96 FE/t |
| <ItemLink id="minecraft:raw_iron" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:iron_dirty_dust" /> | 12 s | 96 FE/t |
| <ItemLink id="minecraft:raw_copper" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:copper_dirty_dust" /> | 12 s | 96 FE/t |
| <ItemLink id="minecraft:raw_gold" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:gold_dirty_dust" /> | 12 s | 96 FE/t |
| <ItemLink id="ftbmaterials:tin_raw_ore" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:tin_dirty_dust" /> | 12 s | 96 FE/t |
| <ItemLink id="ftbmaterials:zinc_raw_ore" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:zinc_dirty_dust" /> | 12 s | 96 FE/t |
| <ItemLink id="ftbmaterials:lead_raw_ore" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:lead_dirty_dust" /> | 12 s | 96 FE/t |
| <ItemLink id="ftbmaterials:osmium_raw_ore" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:osmium_dirty_dust" /> | 12 s | 96 FE/t |
| <ItemLink id="ftbmaterials:uranium_raw_ore" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:uranium_dirty_dust" /> | 12 s | 96 FE/t |
| <ItemLink id="ftbmaterials:platinum_raw_ore" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:platinum_dirty_dust" /> | 12 s | 768 FE/t |

Raw ore can skip the [Jaw Crusher](jaw_crusher.md): it takes half as long again and gives the same dust. For iron the Jaw
Crusher stays worth it, because only there you get the Iron Ore Fines.

Next: [Leaching Plant](leaching_plant.md); for dirty dust: [Washing Trommel](washing_trommel.md) or [Flotation Cell](flotation_cell.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Aluminium](../lines/aluminium.md), [Platinum](../lines/platinum.md)
