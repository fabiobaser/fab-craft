---
navigation:
  parent: machine_groups/steam.md
  title: Jumbo Dynamo
  icon: fabcore:jumbo_dynamo
  position: 3
item_ids:
  - fabcore:jumbo_dynamo
since: "0.28.0"
---

# Jumbo Dynamo

The Jumbo Dynamo turns steam from the [Boiler](boiler.md) into electricity: the first power you get, before there is
any diesel. All of the steam comes back as water.
Its ancestors of the same name lit the first streets of a great city in 1882.

## How it works

In 1881 Edison built steam dynamos for the first power stations, far larger than any before, and named them Jumbo after
the famous circus elephant. A steam engine and the dynamo sat on one iron bed: the engine turned the armature between the
poles of long field magnets, wound with copper wire, and the current went out to light the lamps.

The Jumbo Dynamo takes up to 40 mB of steam per tick and makes 1,024 FE/t from it. With less steam it makes
less power, in steps of 5 mB and 128 FE/t. Its condenser turns all of the steam back into water.

## Crafting

<RecipeFor id="jumbo_dynamo" />

It needs steel for the <ItemLink id="fabcore:gearbox" /> and the <ItemLink id="fabcore:magnetic_steel_rod" />, but no
<ItemLink id="fabcore:insulated_copper_wire" />: the [Cable Coater](cable_coater.md), which makes that wire, runs on electricity.

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/jumbo_dynamo_structure.snbt" />
</GameScene>

The Jumbo Dynamo is 7 × 3 × 3 blocks (width × height × depth) of <ItemLink id="fabcore:riveted_iron_casing" />. In the two upper
layers, the second to fourth block from the left as seen from the front are <ItemLink id="minecraft:copper_block" />s, the field
magnets: 15 blocks, weathered and waxed ones too. The inside can be any block.

Place the controller, <ItemLink id="fabcore:jumbo_dynamo" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/jumbo_dynamo_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="3" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The Riveted Iron Casing blocks join into one frame, and the controller in front
shows which machine it is.

## A closed loop

The water goes back into the Boiler, so the two need no fresh water once the loop is full:

1. Lead the steam from a chemical output hatch of the Boiler into a chemical input hatch of the Jumbo Dynamo.
2. Lead the water from a fluid output hatch of the Jumbo Dynamo into a fluid input hatch of the Boiler.
3. Take the power out with an <ItemLink id="fabcore:energy_input_hatch" />, switched to output, and Mekanism cables.

Without a way back for the water, the Jumbo Dynamo keeps running and the water is lost. The settings of the machine
change that: with Fluids off in the Void tab, it stops when its water tank is full.

| Boiler | Jumbo Dynamos | Power | One coal lasts |
|---|---|---|---|
| 1 middle layer | 1 at half load | 512 FE/t | 40 s |
| 2 middle layers | 1 | 1,024 FE/t | 20 s |
| 4 middle layers | 2 | 2,048 FE/t | 10 s |

Coke lasts twice as long as coal.

## Inputs and outputs

- 1 gas tank of 16 000 mB for steam (Mekanism gas)
- 1 fluid tank of 8 000 mB for water
- Energy storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 5 mB Steam | 5 mB Water | 0.05 s (1 tick) | makes 128 FE/t |

It runs the recipe up to 8 times at once.

Before: [Boiler](boiler.md). Next: [Power](../power.md)
