---
navigation:
  parent: machine_groups/ore_processing.md
  title: Jaw Crusher
  icon: fabcore:jaw_crusher
  position: 6
item_ids:
  - fabcore:jaw_crusher
since: "0.10.0"
since_sections:
  Crafting: "0.18.0"
---

# Jaw Crusher

The Jaw Crusher breaks raw iron into chunks and fines. It is the first machine of the steel chain: the chunks can go
straight into the [Blast Furnace](blast_furnace.md), the fines go to the [Sinter Plant](sinter_plant.md). It also breaks
the raw ore of every other metal, bauxite ore and the coke for the Sinter Plant.
It chews. The archive has found no better word.

## How it works

A jaw crusher has two heavy steel plates, the jaws, that form a V-shaped gap, wide at the top and narrow at the bottom.
One jaw is fixed. The other, the swing jaw, hangs from an eccentric shaft: as the shaft turns, the swing jaw moves
towards the fixed jaw and away again a few times a second. Rock falls into the gap from the hopper above. Each time the
jaws close, they squeeze the rock until it breaks; when they open, the pieces drop a little lower into the narrower gap.
They are broken again and again until they are small enough to fall out at the bottom. Two big flywheels on the shaft
store energy, so the crusher does not stall on a hard stone.

Crushing always makes some fine dust besides the lumps. A blast furnace cannot use the fines directly, because they
would choke the flow of gas through the furnace, so they are sintered first.

The crusher runs on steam, a Mekanism gas from the [Boiler](boiler.md): a small steam engine drives its
flywheels. It needs no electricity. While it works, the eccentric shaft and the flywheels turn, the swing jaw rocks and
crushed ore pours down the chute.

## Crafting

<RecipeFor id="jaw_crusher" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/jaw_crusher_structure.snbt" />
</GameScene>

The Jaw Crusher is 5 × 4 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:riveted_iron_casing" />
- the crusher of <ItemLink id="fabcore:riveted_iron_casing" />, open at the top
- a flywheel of <ItemLink id="create:industrial_iron_block" /> on each side

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Riveted Iron Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:jaw_crusher" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/jaw_crusher_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="4" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only
around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 1 gas tank of 16 000 mB for steam
- 2 output slots

## Recipes

| Input | Output | Time |
|---|---|---|
| <ItemLink id="minecraft:raw_iron" /> + 50 mB Steam | <ItemLink id="ftbmaterials:iron_chunk" />, <ItemLink id="fabcore:iron_ore_fines" /> | 5 s |
| <ItemLink id="ftbmaterials:sulfur_gem" /> + 50 mB Steam | 2 <ItemLink id="ftbmaterials:sulfur_dust" /> | 4 s |
| <ItemLink id="ftbmaterials:niter_gem" /> + 50 mB Steam | 2 <ItemLink id="ftbmaterials:niter_dust" /> | 4 s |
| <ItemLink id="ftbmaterials:coal_coke_gem" /> + 50 mB Steam | <ItemLink id="ftbmaterials:coal_coke_dust" /> | 4 s |
| <ItemLink id="ftbmaterials:platinum_raw_ore" /> + 50 mB Steam | <ItemLink id="ftbmaterials:platinum_chunk" /> | 5 s |
| <ItemLink id="ftbmaterials:osmium_raw_ore" /> + 50 mB Steam | <ItemLink id="ftbmaterials:osmium_chunk" /> | 5 s |
| <ItemLink id="ftbmaterials:bauxite_stone_ore" /> + 50 mB Steam | <ItemLink id="ftbmaterials:bauxite_dust" /> | 5 s |
| <ItemLink id="ftbmaterials:aluminum_raw_ore" /> + 50 mB Steam | <ItemLink id="ftbmaterials:bauxite_dust" /> | 5 s |
| <ItemLink id="minecraft:raw_copper" /> + 50 mB Steam | <ItemLink id="ftbmaterials:copper_chunk" /> | 5 s |
| <ItemLink id="minecraft:raw_gold" /> + 50 mB Steam | <ItemLink id="ftbmaterials:gold_chunk" /> | 5 s |
| <ItemLink id="ftbmaterials:tin_raw_ore" /> + 50 mB Steam | <ItemLink id="ftbmaterials:tin_chunk" /> | 5 s |
| <ItemLink id="ftbmaterials:zinc_raw_ore" /> + 50 mB Steam | <ItemLink id="ftbmaterials:zinc_chunk" /> | 5 s |
| <ItemLink id="ftbmaterials:lead_raw_ore" /> + 50 mB Steam | <ItemLink id="ftbmaterials:lead_chunk" /> | 5 s |
| <ItemLink id="ftbmaterials:uranium_raw_ore" /> + 50 mB Steam | <ItemLink id="ftbmaterials:uranium_chunk" /> | 5 s |

Bauxite ore from deepslate, the Nether and the End works too.

Next: [Sinter Plant](sinter_plant.md), [Blast Furnace](blast_furnace.md); for more ingots per raw ore, platinum and bauxite: [Ball Mill](ball_mill.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Steel](../lines/steel.md), [Rubber](../lines/rubber.md), [Aluminium](../lines/aluminium.md),
[Platinum](../lines/platinum.md), [Zinc, Lead, Osmium and Uranium](../lines/other_metals.md)
