---
navigation:
  parent: machine_groups/chemistry.md
  title: Pressure Leach Vessel
  icon: fabcore:pressure_leach_vessel
  position: 10
item_ids:
  - fabcore:pressure_leach_vessel
since: "0.25.0"
---

# Pressure Leach Vessel

The Pressure Leach Vessel is the sixth step of the platinum route. It dissolves the copper out of the Converter Matte
and leaves the platinum metals behind as PGM Residue.

From stage 7 on it also opens clumps: acid and oxygen reach the metal that no furnace gets out of them, and 2 clumps
give 5 shards.

## How it works

The converter matte is ground and pumped into a lying pressure vessel with several stirred compartments. Under heat and
pressure, with sulfuric acid and oxygen, the sulfides of nickel and copper dissolve; the platinum metals do not and stay
in the solid residue, now rich enough for the chemistry that follows. The vessels are lined or clad with titanium,
which the hot acid cannot attack.

The Pressure Leach Vessel takes Converter Matte, sulfuric acid, oxygen and steam (all Mekanism gases) and
runs on FE. The Copper Sulfate solution it gives off goes back to copper in the
[Electrolytic Cell](electrolytic_cell.md), which also returns the acid.

## Crafting

<RecipeFor id="pressure_leach_vessel" />

## Building it

<GameScene zoom="1.0" interactive={true}>
  <ImportStructure src="scenes/pressure_leach_vessel_structure.snbt" />
</GameScene>

The Pressure Leach Vessel is 9 × 7 × 5 blocks (width × height × depth): a base of <ItemLink id="fabcore:aluminium_casing" />, a lying
vessel of <ItemLink id="fabcore:titanium_casing" /> with smaller ends on six Aluminium Casing saddles, and three
<ItemLink id="fabcore:steel_casing" /> on top as the agitator drives. Nine wide, so neighbours can share a wall. The inside of the
vessel may be anything, also air. Any Aluminium Casing and any Titanium Casing may be a hatch.

Place the controller, <ItemLink id="fabcore:pressure_leach_vessel" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.0" interactive={true}>
  <ImportStructure src="scenes/pressure_leach_vessel_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="9" y="7" z="5" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge
stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 1 input slot
- 3 input gas tanks of 16 000 mB (sulfuric acid, oxygen, steam)
- 1 output slot
- 1 output tank of 8000 mB for Copper Sulfate
- FE storage of 409 600 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| <ItemLink id="fabcore:converter_matte" /> + 250 mB Sulfuric Acid + 100 mB Oxygen + 250 mB Steam | <ItemLink id="fabcore:pgm_residue" /> + 250 mB Copper Sulfate | 20 s | 2048 FE/t |
| 2 <ItemLink id="ftbmaterials:iron_clump" /> + 250 mB Sulfuric Acid + 100 mB Oxygen + 250 mB Steam | 5 <ItemLink id="ftbmaterials:iron_shard" /> | 10 s | 8192 FE/t |
| 2 <ItemLink id="ftbmaterials:copper_clump" /> + 250 mB Sulfuric Acid + 100 mB Oxygen + 250 mB Steam | 5 <ItemLink id="ftbmaterials:copper_shard" /> | 10 s | 8192 FE/t |
| 2 <ItemLink id="ftbmaterials:gold_clump" /> + 250 mB Sulfuric Acid + 100 mB Oxygen + 250 mB Steam | 5 <ItemLink id="ftbmaterials:gold_shard" /> | 10 s | 8192 FE/t |
| 2 <ItemLink id="ftbmaterials:tin_clump" /> + 250 mB Sulfuric Acid + 100 mB Oxygen + 250 mB Steam | 5 <ItemLink id="ftbmaterials:tin_shard" /> | 10 s | 8192 FE/t |
| 2 <ItemLink id="ftbmaterials:zinc_clump" /> + 250 mB Sulfuric Acid + 100 mB Oxygen + 250 mB Steam | 5 <ItemLink id="ftbmaterials:zinc_shard" /> | 10 s | 8192 FE/t |
| 2 <ItemLink id="ftbmaterials:lead_clump" /> + 250 mB Sulfuric Acid + 100 mB Oxygen + 250 mB Steam | 5 <ItemLink id="ftbmaterials:lead_shard" /> | 10 s | 8192 FE/t |
| 2 <ItemLink id="ftbmaterials:osmium_clump" /> + 250 mB Sulfuric Acid + 100 mB Oxygen + 250 mB Steam | 5 <ItemLink id="ftbmaterials:osmium_shard" /> | 10 s | 8192 FE/t |
| 2 <ItemLink id="ftbmaterials:uranium_clump" /> + 250 mB Sulfuric Acid + 100 mB Oxygen + 250 mB Steam | 5 <ItemLink id="ftbmaterials:uranium_shard" /> | 10 s | 8192 FE/t |

Before: [Peirce-Smith Converter](peirce_smith_converter.md). Next: [Chlorinator](chlorinator.md); for shards: [Leaching Plant](leaching_plant.md)

Production lines: [Ore Multiplication](../lines/ore_multiplication.md), [Platinum](../lines/platinum.md)
