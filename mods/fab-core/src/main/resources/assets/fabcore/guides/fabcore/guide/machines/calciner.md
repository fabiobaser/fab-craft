---
navigation:
  parent: stage-5.md
  title: Calciner
  icon: fabcore:calciner
  position: 3
item_ids:
  - fabcore:calciner
---

# Calciner

The Calciner burns alumina hydrate into alumina, the white powder that the
[Electrolytic Cell](electrolytic_cell.md) turns into aluminium.

## How it works

Alumina hydrate is aluminium oxide with water bound in its crystals. To drive the water out it is heated to about
1000 °C, a step called calcination, like burning lime. What is left is alumina, pure aluminium oxide, a dry white powder
that does not take up water again.

Modern plants do this in a gas suspension calciner: the fine powder is blown upwards through a hot furnace shell by the
burner gases and is calcined within seconds. A cyclone then spins the hot powder out of the gas stream, and a large fan
at the end of the line pulls the gas through the whole plant.

In the game, the Calciner runs on FE. While it works, the refractory lining glows behind the inspection window, the fan
turns and the status lamp blinks.

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/calciner_structure.snbt" />
</GameScene>

The Calciner is 3 × 5 × 3 blocks (width × height × depth):

- The bottom two layers are <ItemLink id="fabcore:refractory_bricks" />.
- The top three layers are <ItemLink id="fabcore:steel_casing" />.
- The centre blocks of the second, third and fourth layer may be anything, also air.

Place the controller, <ItemLink id="fabcore:calciner" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/calciner_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="5" z="3" />
</GameScene>

A vertical steel furnace shell on a column frame with an inspection window onto the glowing lining, the burner in the
west, a cyclone on the east side, the fan at the back and a control cabinet. While working, the lining glows and the fan
turns.

## Inputs and outputs

- 1 input slot
- 1 output slot
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="fabcore:alumina_hydrate" /> | <ItemLink id="fabcore:alumina" /> | 8 s | 128 FE/t |

Before: [Leaching Plant](leaching_plant.md). Next: [Electrolytic Cell](electrolytic_cell.md)
