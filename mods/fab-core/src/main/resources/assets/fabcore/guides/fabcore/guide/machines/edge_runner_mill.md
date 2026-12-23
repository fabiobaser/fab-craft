---
navigation:
  parent: machine_groups/ore_processing.md
  title: Edge Runner Mill
  icon: fabcore:edge_runner_mill
  position: 5
item_ids:
  - fabcore:edge_runner_mill
  - fabcore:edge_runner_mill_input
since: "0.9.0"
since_sections:
  Crafting: "0.18.0"
---

# Edge Runner Mill

The Edge Runner Mill grinds iron ore clusters into ground iron ore. It is the first machine of the iron chain.
Stones
rolling in a circle have crushed olives since antiquity. Ore is only harder.

## How it works

An edge runner is a pair of heavy millstones that stand on their edge in a round stone pan. A vertical shaft in the
middle carries an arm, and the arm drags the stones round the pan. The stones roll over the ore and crush and grind it
under their weight, and because each stone also slides a little as it turns, the ore is rubbed fine. Edge runners were
used for ore, oil seeds and gunpowder, driven by horses or water wheels.

Ground ore has a much larger surface than lumps. This matters for the next step: in the
[Roasting Kiln](roasting_kiln.md) the heat and air reach every grain.

The shaft is driven by Create rotation from above. While it works, the arm turns and the two stones roll
round the pan.

## Crafting

<RecipeFor id="edge_runner_mill" />

## Building it

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/edge_runner_mill_structure.snbt" />
</GameScene>

The Edge Runner Mill is 3 × 2 × 3 blocks (width × height × depth):

- Bottom layer: 9 <ItemLink id="minecraft:stone_bricks" />, with the controller,
  <ItemLink id="fabcore:edge_runner_mill" />, in the middle of the front row.
- Top layer: the rotation input, <ItemLink id="fabcore:edge_runner_mill_input" />, in the centre. The other eight blocks
  may be anything, also air.

The rotation input takes rotation from any side, also from above. It forms by itself.

## Formed

<GameScene zoom="3.0" interactive={true}>
  <ImportStructure src="scenes/edge_runner_mill_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="2" z="3" />
</GameScene>

A round stone pan with two millstones on an arm and the drive shaft in the middle. While working, the arm turns and the
stones roll.

## Inputs and outputs

- 1 input slot
- 2 output slots
- Create rotation through the rotation input: at least 1 RPM, at most 64 RPM, 8 su per RPM

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="ftbmaterials:iron_cluster" /> | <ItemLink id="fabcore:ground_iron_ore" />, 25 % a second <ItemLink id="fabcore:ground_iron_ore" /> | 5 s |

Next: [Roasting Kiln](roasting_kiln.md)

Production lines: [Iron](../lines/iron.md)
