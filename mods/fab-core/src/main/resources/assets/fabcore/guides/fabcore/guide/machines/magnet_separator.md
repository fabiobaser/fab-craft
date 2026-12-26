---
navigation:
  parent: machine_groups/ore_processing.md
  title: Magnet Separator
  icon: fabcore:magnet_separator
  position: 8
item_ids:
  - fabcore:magnet_separator
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Magnet Separator

The Magnet Separator pulls ilmenite, the most common titanium ore, out of sand. It is the first machine of the titanium
chain.
The ore is barely magnetic, so the magnet has to make up for it.

## How it works

Much of the world's titanium comes from heavy mineral sands on beaches, where waves have collected dark, heavy grains
among the quartz sand. One of them is ilmenite, an oxide of iron and titanium. Because of its iron, ilmenite is weakly
magnetic, while quartz is not.

In a drum magnet separator the sand runs down a chute onto a turning drum with strong magnets inside. Magnetic grains
cling to the drum and are carried round past a splitter before they drop off; the rest falls straight off the drum. So
the sand is split into two bins, one with the ilmenite concentrate and one with clean sand.

Most sand holds no ilmenite. While it works, the drum turns and the magnet light pulses.

## Crafting

<RecipeFor id="magnet_separator" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/magnet_separator_structure.snbt" />
</GameScene>

The Magnet Separator is 3 × 3 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:aluminium_casing" />. The
block in the centre may be anything, also air.

Place the controller, <ItemLink id="fabcore:magnet_separator" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/magnet_separator_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Aluminium Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 output slot
- FE storage of 102 400 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="minecraft:sand" /> | 25 % <ItemLink id="fabcore:ilmenite_sand" /> | 4 s | 512 FE/t |

Next: [Slag Furnace](slag_furnace.md)

Production lines: [Titanium](../lines/titanium.md)
