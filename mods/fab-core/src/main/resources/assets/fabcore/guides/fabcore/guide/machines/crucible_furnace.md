---
navigation:
  parent: machine_groups/smelting.md
  title: Crucible Furnace
  icon: fabcore:crucible_furnace
  position: 2
item_ids:
  - fabcore:crucible_furnace
since: "0.9.0"
since_sections:
  Crafting: "0.18.0"
---

# Crucible Furnace

The Crucible Furnace mixes molten copper and molten tin into molten bronze.
An entire age was named after this mixture.

## How it works

Bronze is an alloy: copper with tin dissolved in it. Pure copper is soft. A few parts of tin in the copper make it much
harder and let it melt at a lower temperature, so it casts well. Bronze gave the Bronze Age its name and was used for
tools, weapons and bells.

Alloying is done in a crucible that sits in the furnace, above a firebox. The copper is melted first, then the tin is
stirred in. The fire must keep the melt hot enough while the metals mix, and blown air helps with that. The furnace mixes
three parts copper with one part tin.

The furnace burns <ItemLink id="minecraft:charcoal" />, <ItemLink id="minecraft:coal" /> or
<ItemLink id="ftbmaterials:coal_coke_gem" />. Compressed Air makes it work faster, but it also
works without. While it works, the fire in the firebox flickers and the melt in the crucible glows.

## Crafting

<RecipeFor id="crucible_furnace" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/crucible_furnace_structure.snbt" />
</GameScene>

The Crucible Furnace is 3 × 3 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:fire_bricks" />. The block
in the centre and the middle block of the top layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:crucible_furnace" />, in the middle of the front bottom row. It forms by
itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/crucible_furnace_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="3" z="3" />
</GameScene>

A square furnace with a crucible sunk into its top, a firebox with its mouth in front and a chimney at the back. While
working, the fire burns and the melt glows.

## Inputs and outputs

- 2 input tanks of 4000 mB each, for molten copper and molten tin
- 1 Compressed Air tank of 2000 mB (optional)
- 1 output tank of 4000 mB
- 1 fuel slot for <ItemLink id="minecraft:charcoal" /> or <ItemLink id="minecraft:coal" /> (40 s each) or
  <ItemLink id="ftbmaterials:coal_coke_gem" /> (80 s)

## Recipes

| Input | Output | Time |
|---|---|---|
| 108 mB Molten Copper + 36 mB Molten Tin | 144 mB Molten Bronze | 5 s, with 25 mB Compressed Air 3 s |

Before: [Smelting Pit](smelting_pit.md). Next: [Foundry](foundry.md)

Production lines: [Bronze](../lines/bronze.md)
