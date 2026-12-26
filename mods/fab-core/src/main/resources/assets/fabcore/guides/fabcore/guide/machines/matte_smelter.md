---
navigation:
  parent: machine_groups/smelting.md
  title: Matte Smelter
  icon: fabcore:matte_smelter
  position: 8
item_ids:
  - fabcore:matte_smelter
since: "0.25.0"
---

# Matte Smelter

The Matte Smelter is the fourth step of the platinum route. It melts the PGM Concentrate of the
[Flotation Cell](flotation_cell.md) down to Furnace Matte, a heavy melt of metal sulfides that carries the platinum metals.

## How it works

Platinum concentrates are smelted in long, low electric furnaces. Graphite electrodes reach through the roof into a
bath of slag; the current through the slag heats it to about 1500 °C. The concentrate melts, the rock and the added
lime form a light slag on top, and the heavy sulfides of iron, nickel and copper sink below it as matte. The platinum
metals go with the matte, almost all of them. Matte and slag are tapped from the furnace at different heights.

The Matte Smelter takes PGM Concentrate and <ItemLink id="fabcore:quicklime" /> and runs on a lot of FE. Slag is a
by-product.

## Crafting

<RecipeFor id="matte_smelter" />

## Building it

<GameScene zoom="1.0" interactive={true}>
  <ImportStructure src="scenes/matte_smelter_structure.snbt" />
</GameScene>

The Matte Smelter is 9 × 6 × 5 blocks (width × height × depth): two layers of <ItemLink id="fabcore:refractory_bricks" /> (the second
hollow), a roof of <ItemLink id="fabcore:aluminium_casing" /> and three electrodes of <ItemLink id="ftbmaterials:graphite_block" />, each three
blocks high, standing on the middle row of the roof. The hollow inside may be anything, also air. Any Aluminium Casing
and any Refractory Bricks may be a hatch.

Place the controller, <ItemLink id="fabcore:matte_smelter" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.0" interactive={true}>
  <ImportStructure src="scenes/matte_smelter_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="9" y="6" z="5" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge
stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 2 output slots
- FE storage of 1 228 800 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 <ItemLink id="fabcore:pgm_concentrate" /> + <ItemLink id="fabcore:quicklime" /> | <ItemLink id="fabcore:furnace_matte" /> + <ItemLink id="fabcore:slag" /> | 15 s | 6144 FE/t |

Before: [Flotation Cell](flotation_cell.md). Next: [Peirce-Smith Converter](peirce_smith_converter.md)

Production lines: [Platinum](../lines/platinum.md)
