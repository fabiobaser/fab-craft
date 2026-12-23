---
navigation:
  parent: machine_groups/shaping.md
  title: Steam Hammer
  icon: fabcore:steam_hammer
  position: 4
item_ids:
  - fabcore:steam_hammer
since: "0.10.0"
since_sections:
  Crafting: "0.18.0"
---

# Steam Hammer

The Steam Hammer forges iron and steel ingots into plates, and steel plates into steel beams.
Good operators
used to crack an egg in a wine glass with one, to show that they could. This is not required.

## How it works

James Nasmyth built the first steam hammer in 1839, to forge the huge paddle shaft of a steamship. A steam cylinder sits
on top of a heavy frame, and its piston rod carries the hammer block, the tup. Steam let in under the piston lifts the
tup; when the steam is let out, the tup falls on the work on the anvil. Because the operator controls the steam, the
hammer can strike with full force or so gently that it cracks an egg in a glass without breaking the glass. That made it
possible to forge pieces far larger than any water-driven hammer could.

The Steam Hammer runs on steam alone, a Mekanism gas from the [Boiler](boiler.md); it needs no
electricity. While it works, the tup rises slowly, falls hard on the anvil, and the exhaust puffs.

## Crafting

<RecipeFor id="steam_hammer" />

## Building it

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/steam_hammer_structure.snbt" />
</GameScene>

The Steam Hammer is 3 × 4 × 2 blocks (width × height × depth), all <ItemLink id="fabcore:riveted_iron_casing" />.

Place the controller, <ItemLink id="fabcore:steam_hammer" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="2.2" interactive={true}>
  <ImportStructure src="scenes/steam_hammer_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Riveted Iron Casing blocks join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 gas tank of 16 000 mB for steam
- 1 output slot

Steam comes from the [Boiler](boiler.md), or later from Mekanism and Mekanism Diesel Generators.

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="ftbmaterials:steel_ingot" /> + 250 mB Steam | <ItemLink id="ftbmaterials:steel_plate" /> | 5 s |
| <ItemLink id="minecraft:iron_ingot" /> + 250 mB Steam | <ItemLink id="ftbmaterials:iron_plate" /> | 4 s |
| <ItemLink id="ftbmaterials:aluminum_ingot" /> + 250 mB Steam | <ItemLink id="ftbmaterials:aluminum_plate" /> | 6 s |
| 2 <ItemLink id="ftbmaterials:steel_plate" /> + 500 mB Steam | <ItemLink id="fabcore:steel_beam" /> | 8 s |

Before: [Bessemer Converter](bessemer_converter.md)

Production lines: [Steel](../lines/steel.md), [Aluminium](../lines/aluminium.md)
