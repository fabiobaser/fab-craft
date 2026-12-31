---
navigation:
  parent: machine_groups/kilns.md
  title: Calciner
  icon: fabcore:calciner
  position: 6
item_ids:
  - fabcore:calciner
since: "0.10.0"
since_sections:
  Crafting: "0.22.0"
---

# Calciner

The Calciner burns alumina hydrate into alumina, the white powder that the
[Electrolytic Cell](electrolytic_cell.md) turns into aluminium. It also burns Platinum Salt to Platinum Sponge, the ninth
step of the [Platinum](../lines/platinum.md) line, bakes coke into graphite, and makes Quicklime and coke faster than the
kilns before it.
From the alumina the fire removes nothing but water. That is the whole task.

## How it works

Alumina hydrate is aluminium oxide with water bound in its crystals. To drive the water out it is heated to about
1000 °C, a step called calcination, like burning lime. What is left is alumina, pure aluminium oxide, a dry white powder
that does not take up water again.

Modern plants do this in a gas suspension calciner: the fine powder is blown upwards through a hot furnace shell by the
burner gases and is calcined within seconds. A cyclone then spins the hot powder out of the gas stream, and a large fan
at the end of the line pulls the gas through the whole plant.

Platinum Salt falls apart in the heat: ammonia and chlorine leave as gas, and the metal stays behind as a grey, porous
sponge. The chlorine can go back to the [Chlorinator](chlorinator.md).

Graphite is carbon like coke, only in better order. In a strong electric furnace, far hotter than for alumina, the carbon
atoms of the coke settle into flat sheets that conduct electricity well.

The Calciner runs on FE. While it works, the refractory lining glows behind the inspection window, the fan
turns and the status lamp blinks.

## Crafting

<RecipeFor id="calciner" />

## Building it

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/calciner_structure.snbt" />
</GameScene>

The Calciner is 7 × 5 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:steel_casing" />, with a support for the high end
- the kiln of <ItemLink id="fabcore:refractory_bricks" />, whose left half as seen from the front is one block higher
- three riding rings of <ItemLink id="create:industrial_iron_block" /> around the kiln
- the burner of <ItemLink id="minecraft:magma_block" /> in the low end

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Steel Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:calciner" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.3" interactive={true}>
  <ImportStructure src="scenes/calciner_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="7" y="5" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around
the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 2 input slots
- 1 output slot
- 1 output gas tank of 16 000 mB for chlorine
- FE storage of 50 000 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="fabcore:alumina_hydrate" /> | <ItemLink id="fabcore:alumina" /> | 8 s | 128 FE/t |
| 2 <ItemLink id="ftbmaterials:coal_coke_dust" /> | <ItemLink id="ftbmaterials:graphite_ingot" /> | 10 s | 192 FE/t |
| <ItemLink id="minecraft:calcite" /> | 2 <ItemLink id="fabcore:quicklime" /> | 5 s | 128 FE/t |
| <ItemLink id="minecraft:coal" /> | <ItemLink id="ftbmaterials:coal_coke_gem" /> | 7.5 s | 192 FE/t |
| <ItemLink id="fabcore:metallurgical_silicon" /> + <ItemLink id="fabcore:phosphorus" /> | 2 <ItemLink id="fabcore:n_doped_plate" /> | 10 s | 1536 FE/t |
| <ItemLink id="fabcore:metallurgical_silicon" /> + <ItemLink id="fabcore:boron" /> | 2 <ItemLink id="fabcore:p_doped_plate" /> | 10 s | 1536 FE/t |
| 2 <ItemLink id="fabcore:alumina" /> + copper plate | 2 <ItemLink id="fabcore:ceramic_board" /> | 10 s | 1536 FE/t |
| <ItemLink id="fabcore:platinum_salt" /> | <ItemLink id="fabcore:platinum_sponge" /> + 100 mB Chlorine | 10 s | 1024 FE/t |

Quicklime takes half as long as in the [Lime Kiln](lime_kiln.md), and coke half as long as in the
[Coking Oven](coking_oven.md). The Calciner gives no Coal Tar and no Carbon Black, so keep a Coking Oven for those.

The coke dust comes from the [Jaw Crusher](jaw_crusher.md). The graphite is the anode of the Electrolytic Cell and part of
its controller.

The doped plates and the Ceramic Board are the parts of the Transistor and the Electronic Circuit. Phosphorus and Boron
come from the [Arc Furnace](arc_furnace.md).

Before: [Leaching Plant](leaching_plant.md). Next: [Electrolytic Cell](electrolytic_cell.md); for platinum: [Vacuum Remelter](vacuum_remelter.md)

Production lines: [Aluminium](../lines/aluminium.md), [Platinum](../lines/platinum.md)
