---
navigation:
  parent: machine_groups/chemistry.md
  title: Chemical Reactor
  icon: fabcore:chemical_reactor
  position: 2
item_ids:
  - fabcore:chemical_reactor
since: "0.42.0"
---

# Chemical Reactor

The Chemical Reactor makes the acids of the factory: hydrogen chloride, sulfuric acid and hydrofluoric acid. From stage 6
on it also makes fertilizer.
Read the label, then the other label. The archive has a long list of people who read only one.

## How it works

Most chemistry happens in a stirred vessel: the right substances in the right amounts, a stirrer that brings them
together, and a jacket that takes the heat away.

**Hydrogen chloride.** Hydrogen burns in chlorine, and the gas that is left is hydrogen chloride. Dissolved in water it is
hydrochloric acid.

**Sulfuric acid.** Burning sulfur gives sulfur dioxide. With more oxygen it becomes sulfur trioxide, which takes up water
and turns into sulfuric acid. No other acid is made in such amounts. The Chemical Reactor does the last two steps at once.

**Hydrofluoric acid.** Sulfuric acid drives it out of fluorite. It etches glass and silicon.

**Fertilizer.** Plants need nitrogen, phosphorus and potassium: N, P and K. Ammonia and sulfuric acid make ammonium
sulfate, which brings the nitrogen. Phosphorus and niter, which is potassium nitrate, add the other two.

## Crafting

<RecipeFor id="chemical_reactor" />

## Building it

<GameScene zoom="1.5" interactive={true}>
  <ImportStructure src="scenes/chemical_reactor_structure.snbt" />
</GameScene>

The Chemical Reactor is 3 × 6 × 3 blocks (width × height × depth):

- a base of <ItemLink id="fabcore:steel_casing" />
- the vessel of <ItemLink id="fabcore:steel_casing" /> on four posts of <ItemLink id="create:metal_girder" />, with a window of <ItemLink id="minecraft:glass" /> in the front and both sides
- on top the motor of the stirrer, an <ItemLink id="create:industrial_iron_block" />

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron. Iron Bars do instead of the Metal Girders.
Any Steel Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:chemical_reactor" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.5" interactive={true}>
  <ImportStructure src="scenes/chemical_reactor_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="3" y="6" z="3" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the
outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 3 input slots
- 1 input tank of 8000 mB for water
- 2 input gas tanks of 16 000 mB each
- 1 output slot
- 1 output gas tank of 16 000 mB
- FE storage of 51 200 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 500 mB Hydrogen + 500 mB Chlorine | 500 mB Hydrogen Chloride | 5 s | 128 FE/t |
| 5 <ItemLink id="ftbmaterials:sulfur_dust" /> + 500 mB Oxygen | 500 mB Sulfur Dioxide | 5 s | 128 FE/t |
| 500 mB Sulfur Dioxide + 250 mB Oxygen + 500 mB Water | 500 mB Sulfuric Acid | 10 s | 256 FE/t |
| <ItemLink id="ftbmaterials:fluorite_gem" /> + 100 mB Sulfuric Acid | 1000 mB Hydrofluoric Acid | 10 s | 256 FE/t |
| 500 mB Ammonia + 250 mB Sulfuric Acid | 4 <ItemLink id="fabcore:ammonium_sulfate" /> | 10 s | 1024 FE/t |
| 4 <ItemLink id="fabcore:ammonium_sulfate" /> + <ItemLink id="fabcore:phosphorus" /> + 2 <ItemLink id="ftbmaterials:niter_dust" /> | 4 <ItemLink id="fabcore:npk_fertilizer" /> | 10 s | 1024 FE/t |

Hydrogen, oxygen and chlorine come from the [Electrolyzer](electrolyzer.md). The sulfur dioxide of the
[Peirce-Smith Converter](peirce_smith_converter.md) can go straight into this machine.

Give sulfur dioxide and sulfuric acid a machine each, or the gas of one recipe fills the tank the other one needs.

**The fertilizers** go on crop sticks and into the Managed Greenhouse of Fab Crops: <ItemLink id="fabcore:ammonium_sulfate" /> gives 50
Nutrients, <ItemLink id="fabcore:npk_fertilizer" /> 100. <ItemLink id="minecraft:bone_meal" /> gives 25. The ammonia comes from the
[Haber-Bosch Converter](haber_bosch_converter.md), the phosphorus from the [Arc Furnace](arc_furnace.md). Niter lies in
veins under deserts and badlands; the [Jaw Crusher](jaw_crusher.md) grinds it.

Before: [Electrolyzer](electrolyzer.md). Next: [Leaching Plant](leaching_plant.md), [Siemens Reactor](siemens_reactor.md)

Production lines: [Titanium](../lines/titanium.md), [Platinum](../lines/platinum.md),
[Zinc, Lead, Osmium and Uranium](../lines/other_metals.md)
