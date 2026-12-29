---
navigation:
  parent: machine_groups/ore_processing.md
  title: Flotation Cell
  icon: fabcore:flotation_cell
  position: 9
item_ids:
  - fabcore:flotation_cell
since: "0.25.0"
---

# Flotation Cell

The Flotation Cell is the third step of the platinum route. It separates the few grains of platinum minerals in ground
ore from the worthless rock, so that the furnaces after it melt a concentrate instead of a heap of sand.

It cleans the dirty dust of other metals as well. What clings to other bubbles is kept too: a second metal and now and
then a mineral or a gem. The metal in essences and honeycombs comes out of it as raw ore, see
[Ore Veins](../ore_veins.md).

## How it works

Platinum ore holds only a few grams of platinum metals per tonne. They sit in sulfide minerals, and those can be made
to float: ground ore is stirred into water with a frother, and air is beaten into it by fast agitators. The sulfide
grains repel water and cling to the air bubbles, which carry them up into a thick froth on top of the cell. The froth
runs over the lip of the cell into a launder and is collected as the concentrate; the rock stays in the water and leaves
as tailings.

The Flotation Cell takes dirty dust, water, Frother and Compressed Air, and runs on FE.
Compressed Air comes from the [Blowing Engine](blowing_engine.md). The Frother comes from the
[Leaching Plant](leaching_plant.md), which washes it out of Coal Tar with sodium. The dirty dust comes from the
[Ball Mill](ball_mill.md).

## Crafting

<RecipeFor id="flotation_cell" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/flotation_cell_structure.snbt" />
</GameScene>

The Flotation Cell is 7 × 4 × 5 blocks (width × height × depth): a base of <ItemLink id="fabcore:aluminium_casing" />, three open cells
side by side filled with <ItemLink id="minecraft:snow_block" /> as froth, a launder of <ItemLink id="minecraft:waxed_cut_copper_slab" /> along the
front and a <ItemLink id="fabcore:steel_casing" /> for the agitator drive above each cell. The blocks under the froth may be
anything, also air. Any Aluminium Casing may be a hatch.

Place the controller, <ItemLink id="fabcore:flotation_cell" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/flotation_cell_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="4" z="5" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge
stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 3 input tanks of 8000 mB (water, Frother, Compressed Air)
- 3 output slots
- FE storage of 204 800 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 <ItemLink id="ftbmaterials:platinum_dirty_dust" /> + 1000 mB Water + 50 mB Frother + 200 mB Compressed Air | <ItemLink id="fabcore:pgm_concentrate" /> + 2 <ItemLink id="minecraft:sand" /> | 10 s | 1024 FE/t |
| 2 <ItemLink id="ftbmaterials:iron_dirty_dust" /> + 500 mB Water + 25 mB Frother + 100 mB Compressed Air | 2 <ItemLink id="ftbmaterials:iron_clump" />, 20 % <ItemLink id="ftbmaterials:nickel_dirty_dust" />, 10 % <ItemLink id="minecraft:quartz" /> | 5 s | 1024 FE/t |
| 2 <ItemLink id="ftbmaterials:copper_dirty_dust" /> + 500 mB Water + 25 mB Frother + 100 mB Compressed Air | 2 <ItemLink id="ftbmaterials:copper_clump" />, 10 % <ItemLink id="ftbmaterials:gold_dirty_dust" />, 10 % <ItemLink id="minecraft:lapis_lazuli" /> | 5 s | 1024 FE/t |
| 2 <ItemLink id="ftbmaterials:gold_dirty_dust" /> + 500 mB Water + 25 mB Frother + 100 mB Compressed Air | 2 <ItemLink id="ftbmaterials:gold_clump" />, 20 % <ItemLink id="ftbmaterials:silver_dirty_dust" />, 20 % <ItemLink id="minecraft:quartz" /> | 5 s | 1024 FE/t |
| 2 <ItemLink id="ftbmaterials:tin_dirty_dust" /> + 500 mB Water + 25 mB Frother + 100 mB Compressed Air | 2 <ItemLink id="ftbmaterials:tin_clump" />, 10 % <ItemLink id="ftbmaterials:tungsten_dirty_dust" />, 3 % <ItemLink id="minecraft:emerald" /> | 5 s | 1024 FE/t |
| 2 <ItemLink id="ftbmaterials:zinc_dirty_dust" /> + 500 mB Water + 25 mB Frother + 100 mB Compressed Air | 2 <ItemLink id="ftbmaterials:zinc_clump" />, 20 % <ItemLink id="ftbmaterials:lead_dirty_dust" />, 20 % <ItemLink id="ftbmaterials:sulfur_gem" /> | 5 s | 1024 FE/t |
| 2 <ItemLink id="ftbmaterials:lead_dirty_dust" /> + 500 mB Water + 25 mB Frother + 100 mB Compressed Air | 2 <ItemLink id="ftbmaterials:lead_clump" />, 20 % <ItemLink id="ftbmaterials:silver_dirty_dust" />, 10 % <ItemLink id="ftbmaterials:fluorite_gem" /> | 5 s | 1024 FE/t |
| 2 <ItemLink id="ftbmaterials:osmium_dirty_dust" /> + 500 mB Water + 25 mB Frother + 100 mB Compressed Air | 2 <ItemLink id="ftbmaterials:osmium_clump" />, 5 % <ItemLink id="ftbmaterials:iridium_dirty_dust" />, 3 % <ItemLink id="minecraft:diamond" /> | 5 s | 1024 FE/t |
| 2 <ItemLink id="ftbmaterials:uranium_dirty_dust" /> + 500 mB Water + 25 mB Frother + 100 mB Compressed Air | 2 <ItemLink id="ftbmaterials:uranium_clump" />, 20 % <ItemLink id="ftbmaterials:fluorite_gem" /> | 5 s | 1024 FE/t |

Before: [Ball Mill](ball_mill.md). Next: for platinum the [Matte Smelter](matte_smelter.md), for clumps the furnace of the
metal or the [Pressure Leach Vessel](pressure_leach_vessel.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Platinum](../lines/platinum.md)
