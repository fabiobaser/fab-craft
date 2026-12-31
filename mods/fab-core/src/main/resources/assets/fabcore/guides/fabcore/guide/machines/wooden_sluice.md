---
navigation:
  parent: machine_groups/ore_processing.md
  title: Wooden Sluice
  icon: fabcore:wooden_sluice
  position: 2
item_ids:
  - fabcore:wooden_sluice
since: "0.8.3"
since_sections:
  Crafting: "0.18.0"
---

# Wooden Sluice

The Wooden Sluice washes ore with running water. It works next to the
[Stamp Mill](stamp_mill.md).
Gravity
does the sorting and has never asked for wages.

## How it works

A sluice is a sloped wooden chute with low cross bars, called riffles, on its floor. Crushed ore is shovelled in at the
top and water runs down the chute. Light sand and clay are carried away by the water. Heavy ore grains sink and get
caught behind the riffles, where they are collected. Gold panners and tin miners have used sluices for thousands of
years, because they need nothing but wood and a stream.

The sluice does not change the ore chemically. It only sorts by weight, so what is left is richer in metal.

The sluice takes ore chunks and water and gives ore clusters. It is driven by Create rotation: early on, a
<ItemLink id="create:hand_crank" /> that you turn by hand, later any Create rotation. While it works, water runs down the
chute, and a crank on the shaft rocks the chute from side to side, so the heavy grains settle behind the
riffles. You hear water and washed gravel. Right-click it to open its screen.

To fill in water, open the screen and click the tank with a <ItemLink id="minecraft:water_bucket" />. The tank holds one
bucket, so it must be empty for that. The [Fluid Ladle](../mechanics/fluid_ladle.md) fills in any
amount. You can also connect a fluid pipe to the controller.

## Crafting

<RecipeFor id="wooden_sluice" />

## Building it

<GameScene zoom="4.0" interactive={true}>
  <ImportStructure src="scenes/wooden_sluice_structure.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

The Wooden Sluice is 1 block wide, 1 high and 3 deep:

- the controller, <ItemLink id="fabcore:wooden_sluice" />, in front;
- a bottom <ItemLink id="minecraft:oak_slab" /> directly behind it;
- a <ItemLink id="create:shaft" /> behind the slab, lying north to south.

It forms by itself. When it is formed, the slab is hidden under the chute, you can open its screen from the slab too,
and the shaft becomes the sluice's rotation input; breaking the sluice turns it back into a shaft. Put a
<ItemLink id="create:hand_crank" /> on the back end of the shaft and turn it, or connect other Create rotation there.

## Formed

<GameScene zoom="4.0" interactive={true}>
  <ImportStructure src="scenes/wooden_sluice_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="1" y="1" z="3" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

A wooden chute with a hopper at its top end, reaching over both blocks. While working, water runs down the chute and
the chute shakes.

## Inputs and outputs

- 1 input slot for ore chunks
- 1 water tank of 1000 mB
- 1 output slot
- Create rotation through the shaft: at least 1 RPM, at most 64 RPM, 4 su per RPM (a Hand Crank is enough)

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="ftbmaterials:iron_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:iron_cluster" /> | 5 s |
| <ItemLink id="ftbmaterials:copper_chunk" /> + 100 mB Water | <ItemLink id="ftbmaterials:copper_cluster" /> | 5 s |

Before: [Stamp Mill](stamp_mill.md). Next: [Clay Kiln](clay_kiln.md)

Production lines: [Copper and Fire Bricks](../lines/copper.md), [Bronze](../lines/bronze.md), [Iron](../lines/iron.md)
