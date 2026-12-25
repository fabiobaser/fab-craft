---
navigation:
  parent: machine_groups/ore_processing.md
  title: Stamp Mill
  icon: fabcore:stamp_mill
  position: 1
item_ids:
  - fabcore:stamp_mill
  - fabcore:stamp_mill_input
since: "0.8.3"
since_sections:
  Crafting: "0.18.0"
---

# Stamp Mill

The Stamp Mill crushes raw ore into chunks. It is the first ore machine of the chain and the only one that you can make
longer: it has 1 to 5 stamps.
It lifts a
weight and lets it fall, all day. Ore has never found an answer to that.

## How it works

A stamp mill is a row of heavy wooden beams, the stamps, each with an iron head. They stand upright in a frame over a
stone trough, the mortar, which holds the ore. A horizontal cam shaft runs along the frame. On the shaft sits one cam per
stamp: as the shaft turns, the cam catches a collar on the stamp, lifts it and lets it go. The stamp falls on the ore
under its own weight and crushes it. Mills like this were driven by water wheels and ran day and night in the mining
towns of the 16th to 19th century.

The cams are set around the shaft at equal angles, so the stamps do not fall together but one after another. This keeps
the load on the shaft even.

The cam shaft is driven by Create rotation. Each stamp works on its own recipe, so 5 stamps crush 5 ores at
once. While it works, you see the shaft turn and the stamps rise and fall in turn, as fast as the shaft turns.

## Crafting

<RecipeFor id="stamp_mill" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/stamp_mill_structure.snbt" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

The Stamp Mill is 1 block deep and 5 blocks high. It is 3 to 7 blocks wide: two frame columns and 1 to 5 stamp columns
between them. Seen from the front, from bottom to top:

| Layer | Right frame | Each stamp column | Left frame |
|---|---|---|---|
| 5 (roof) | stripped log (upright) | planks | stripped log (upright) |
| 4 (cam shaft) | stripped log (upright) | <ItemLink id="create:shaft" /> | <ItemLink id="create:shaft" /> (the rotation input) |
| 3 (stamp) | stripped log (upright) | <ItemLink id="minecraft:oak_fence" /> | stripped log (upright) |
| 2 (stamp head) | <ItemLink id="fabcore:stamp_mill" /> (controller) | <ItemLink id="minecraft:cobblestone_wall" /> | stripped log (upright) |
| 1 (trough) | <ItemLink id="minecraft:stone_bricks" /> | <ItemLink id="minecraft:stone_bricks" /> | <ItemLink id="minecraft:stone_bricks" /> |

The frame takes any kind of stripped log, for example <ItemLink id="minecraft:stripped_oak_log" />, and the roof any kind of planks, for example
<ItemLink id="minecraft:oak_planks" />. Kinds may be mixed.

The controller is in the right frame column, one block above the ground. The rotation input is at the top of the
left frame column, at the height of the cam shaft: place a plain shaft there, along the mill. When the mill forms, the
shaft turns into the rotation input,
<ItemLink id="fabcore:stamp_mill_input" />, and turns back into a shaft when the mill breaks.
Connect a Create shaft to it from the outside, along the mill.

It forms by itself. Each stamp column you add between the frames is one more stamp.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/stamp_mill_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="5" z="1" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

A wooden frame with a stone trough at the bottom, upright stamps with iron heads, and the cam shaft across the top. While
working, the shaft turns and the stamps fall one after another.

## Rotation, speed and stress

- The mill only works while the input turns. Without rotation it stands still.
- At most 64 RPM. A faster shaft destroys the rotation input.
- A recipe takes a number of stamp strokes, not a fixed time. Each stamp falls once per turn of the shaft, so at 60 RPM
  a stamp makes 60 strokes per minute, at 30 RPM half as many. Jade and the recipe viewer show the time at 60 RPM.
- Each stamp puts 4 su per RPM on the Create network. A mill with 5 stamps at 64 RPM needs 5 × 4 × 64 = 1280 su. The
  stress applies whenever the shaft turns, also when the mill has nothing to do.
- Each stamp runs one recipe at a time, so the mill runs as many recipes at once as it has stamps. The screen shows the
  number of stamps (Columns) and recipes at once (Parallel).

## Inputs and outputs

- 1 input slot
- 1 output slot
- Create rotation through the rotation input

## Recipes

| Input | Output | Duration |
|---|---|---|
| <ItemLink id="minecraft:raw_iron" /> | <ItemLink id="ftbmaterials:iron_chunk" /> | 8 strokes (8 s at 60 RPM) |
| <ItemLink id="minecraft:raw_copper" /> | <ItemLink id="ftbmaterials:copper_chunk" /> | 8 strokes (8 s at 60 RPM) |
| <ItemLink id="ftbmaterials:tin_raw_ore" /> | <ItemLink id="ftbmaterials:tin_chunk" /> | 8 strokes (8 s at 60 RPM) |
| <ItemLink id="ftbmaterials:zinc_raw_ore" /> | <ItemLink id="ftbmaterials:zinc_chunk" /> | 8 strokes (8 s at 60 RPM) |
| <ItemLink id="ftbmaterials:lead_raw_ore" /> | <ItemLink id="ftbmaterials:lead_chunk" /> | 8 strokes (8 s at 60 RPM) |

Next: [Wooden Sluice](wooden_sluice.md) for iron and copper, [Jig Table](jig_table.md) for tin, zinc and lead

Production lines: [Copper and Fire Bricks](../lines/copper.md), [Bronze](../lines/bronze.md), [Iron](../lines/iron.md),
[Zinc, Lead, Osmium and Uranium](../lines/other_metals.md)
