---
navigation:
  title: Ore Veins
  icon: minecraft:raw_iron
  position: 7
since_sections:
  Prospecting: "0.38.0"
  Searching for one ore: "0.41.0"
  The veins on the map: "0.38.0"
  Metal from crops and bees: "0.44.0"
item_ids:
  - fabores:prospector_hammer
  - fabores:electric_prospector
  - fabores:deep_scanner
  - minecraft:coal_ore
  - minecraft:copper_ore
  - minecraft:iron_ore
  - minecraft:gold_ore
  - minecraft:deepslate_redstone_ore
  - minecraft:deepslate_lapis_ore
  - minecraft:deepslate_diamond_ore
  - minecraft:nether_quartz_ore
  - ftbmaterials:tin_stone_ore
  - ftbmaterials:lead_stone_ore
  - ftbmaterials:zinc_stone_ore
  - ftbmaterials:bauxite_stone_ore
  - ftbmaterials:niter_stone_ore
  - ftbmaterials:osmium_deepslate_ore
  - ftbmaterials:uranium_deepslate_ore
  - ftbmaterials:titanium_nether_ore
  - ftbmaterials:platinum_end_ore
  - forgeweave:cobalt_ore
  - forgeweave:ardite_ore
---

# Ore Veins

Ore lies in large veins: hundreds to thousands of ore blocks in one place. The small clumps elsewhere are rare. They are
enough for the first tools, not for a factory.

## Finding one

- **Distance:** there is a vein about every 80 blocks in each direction, and in the Overworld one in the stone and
  another one below it in the deepslate. Which one it is, is chance.
- **Caves** cut through veins. A wall full of ore is the edge of one, so dig in.
- **Without a cave,** dig a straight tunnel at the height of the vein that is needed.

## Prospecting

Three tools tell which veins are near. Hold one and right-click.

| Tool | Range | Shows | Each use takes |
|---|---|---|---|
| <ItemLink id="fabores:prospector_hammer" /> | 5×5 chunks | the veins and how far away they are, in the chat | 1 durability of 64 |
| <ItemLink id="fabores:electric_prospector" /> | 11×11 chunks | the veins on the world map | 2,000 FE of 100,000 FE |
| <ItemLink id="fabores:deep_scanner" /> | 33×33 chunks | the veins with one ore, or all veins, on the world map | 1,000,000 FE of 10,000,000 FE |

- **The hammer** gives no direction and rounds the distance to 16 blocks. Walk a little and use it again: if the number
  falls, the direction is right. The distance is measured to the middle of the vein, and its depth does not count.
- **The electric one** marks the veins on JourneyMap, on the large map and the minimap. The marks stay. Any item charger
  fills it, such as an energy cube.
- These two find only veins in land that has been explored before. The land around you always counts.

<RecipeFor id="fabores:prospector_hammer" />

<RecipeFor id="fabores:electric_prospector" />

## Searching for one ore

The <ItemLink id="fabores:deep_scanner" /> looks for a single ore or for all, up to about 260 blocks away in each direction, and also
in land that nobody has explored.

1. **Sneak and right-click** to choose the ore. The list has all ores of the veins in this dimension. Hold the mouse over
   one to see which veins the scan will mark. **All ores** marks every vein in range, for the same energy.
2. **Right-click** to scan. The veins appear on JourneyMap and stay there.

For a single ore it marks only veins that are worth the way. Osmium veins, for example, hold a little copper, and a scan for copper leaves
them out.

In the caves of the Nether it misses a few veins that nobody has seen yet.

<RecipeFor id="fabores:deep_scanner" />

## The veins on the map

The colored area is the vein from above, and the icon shows its main ore. Hold the mouse over it on the large map for its
height and ores. **Right-click** it for a menu:

- **Add waypoint to the vein** puts one in its middle, at the right height.
- **Show the page of the vein** opens it in JEI, with the share of each ore, a cut through the vein and its heights.
- **Mark the vein as mined out** makes it gray and takes it off the minimap. The same menu brings it back.

The button with the hammer at the right edge of the large map hides all veins. The settings of the mod Fab Ores change the
size of the icons on the minimap, where 0 turns them off, and can hide the veins that are mined out.

## What is in a vein

Every vein has four ores: the main ore in its upper part, the second one at the bottom, one where the two meet, and
single blocks of a rare one. The height is that of the middle of a vein.

### Overworld, stone

| Vein | Main | Second | Between | Rare | Height | Size |
|---|---|---|---|---|---|---|
| Copper | copper | iron | zinc | gold | 25 to 70 | medium |
| Tin | tin | copper | zinc | tungsten | 20 to 60 | medium |
| Coal | coal | coal | iron | sulfur | 15 to 50 | large |
| Iron | iron | iron | coal | nickel | 15 to 60 | large |
| Lead and Zinc | lead | zinc | fluorite | silver | 15 to 50 | medium |
| Gold | gold | copper | silver | antimony | 15 to 60 | small |
| Bauxite | bauxite | bauxite | iron | iron | 35 to 75 | large |
| Niter | niter | niter | sulfur | sulfur | 35 to 70 | medium |

Gold is more common in badlands and mountains, bauxite in jungles and savannas. Niter lies only in deserts and
badlands.

### Overworld, deepslate

| Vein | Main | Second | Between | Rare | Height | Size |
|---|---|---|---|---|---|---|
| Redstone | redstone | lapis lazuli | cinnabar | gold | -48 to -15 | medium |
| Osmium | osmium | nickel | copper | platinum | -40 to -12 | medium |
| Diamond | coal | diamond | coal | emerald | -54 to -42 | small |
| Uranium | uranium | lead | fluorite | fluorite | -54 to -36 | small |

### Nether and End

| Vein | Main | Second | Between | Rare | Height | Size |
|---|---|---|---|---|---|---|
| Quartz | quartz | sulfur | quartz | gold | 35 to 105 | medium |
| Titanium | titanium | iron | iron | tungsten | 40 to 100 | large |
| Cobalt and Ardite | cobalt | ardite | cobalt | brimspar | 15 to 60 | small |
| Platinum (End) | platinum | nickel | copper | iridium | 25 to 55 | small |

A small vein is about 25 blocks wide, a medium one 35 and a large one 50.

## What to do with the ore

The page [Ore Processing](machine_groups/ore_processing.md) has the machines, and
[Ore Multiplication](lines/ore_multiplication.md) says how to get more out of each raw ore. Raw titanium goes into the
[Slag Furnace](machines/slag_furnace.md) of stage 6.

## Metal from crops and bees

Mystical Agriculture grows essences of metals, and the bees of Productive Bees make combs of them. Both can be started
early, but the metal comes out only in the [Flotation Cell](machines/flotation_cell.md) of stage 6. Until then, store the
essences and combs.

| Into the Flotation Cell | Out of it |
|---|---|
| 8 essences of a metal | 2 to 8 raw ore, for iron and copper 6 |
| 13 essences of an alloy | 4 raw materials of its metals |
| 5 combs of a metal | 2 raw ore, for uranium 1 |
| 20 iridium combs | 3 raw iridium |
| 7 combs of an alloy, of steel 4 | 4 raw materials of its metals |

Each batch also takes 500 mB Water, 25 mB Frother, 100 mB Compressed Air and 5 seconds. The centrifuge gives only the wax of
these combs. Coal, redstone, gems and everything else that is not a metal come from crops and bees as usual.
