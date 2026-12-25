---
navigation:
  parent: production_lines.md
  title: Platinum
  icon: fabcore:converter_matte
  position: 7
since: "0.26.0"
---

# Platinum

Platinum is needed for one thing only: the [Ion Implanter](../machines/ion_implanter.md) dopes Quantum wafers with it,
2 platinum nuggets for 4 wafers. Its line follows the real refining of the platinum metals in ten steps: the ore is
crushed, ground, floated, smelted to matte, converted, leached free of copper, dissolved, precipitated, calcined and
melted. Raw platinum comes from platinum ore, which Mekanism Diesel Generators generates.

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Jaw Crusher](../machines/jaw_crusher.md) (4) | <ItemLink id="ftbmaterials:platinum_raw_ore" /> + 50 mB Steam | <ItemLink id="ftbmaterials:platinum_chunk" /> |
| 2 | [Ball Mill](../machines/ball_mill.md) (5) | <ItemLink id="ftbmaterials:platinum_chunk" /> + 250 mB Water | 2 <ItemLink id="ftbmaterials:platinum_dirty_dust" /> |
| 3 | [Flotation Cell](../machines/flotation_cell.md) (6) | 4 <ItemLink id="ftbmaterials:platinum_dirty_dust" /> + 1000 mB Water + 50 mB Frother + 200 mB Compressed Air | <ItemLink id="fabcore:pgm_concentrate" />, 2 <ItemLink id="minecraft:sand" /> |
| 4 | [Matte Smelter](../machines/matte_smelter.md) (6) | 2 <ItemLink id="fabcore:pgm_concentrate" /> + <ItemLink id="fabcore:quicklime" /> | <ItemLink id="fabcore:furnace_matte" />, <ItemLink id="fabcore:slag" /> |
| 5 | [Peirce-Smith Converter](../machines/peirce_smith_converter.md) (6) | <ItemLink id="fabcore:furnace_matte" /> + 1000 mB Compressed Air | <ItemLink id="fabcore:converter_matte" />, 500 mB Sulfur Dioxide |
| 6 | [Pressure Leach Vessel](../machines/pressure_leach_vessel.md) (6) | <ItemLink id="fabcore:converter_matte" /> + 250 mB Sulfuric Acid + 100 mB Oxygen + 250 mB Steam | <ItemLink id="fabcore:pgm_residue" />, 250 mB Copper Sulfate |
| 7 | [Chlorinator](../machines/chlorinator.md) (6) | <ItemLink id="fabcore:pgm_residue" /> + 200 mB Hydrogen Chloride + 200 mB Chlorine | 250 mB Chloroplatinic Acid, 10 % <ItemLink id="ftbmaterials:osmium_chunk" /> |
| 8 | [Leaching Plant](../machines/leaching_plant.md) (5) | 250 mB Chloroplatinic Acid + <ItemLink id="fabcore:ammonium_chloride" /> | <ItemLink id="fabcore:platinum_salt" /> |
| 9 | [Calciner](../machines/calciner.md) (5) | <ItemLink id="fabcore:platinum_salt" /> | <ItemLink id="fabcore:platinum_sponge" />, 100 mB Chlorine |
| 10 | [Vacuum Remelter](../machines/vacuum_remelter.md) (6) | 2 <ItemLink id="fabcore:platinum_sponge" /> | <ItemLink id="ftbmaterials:platinum_ingot" /> |

The number after the machine is its stage. 8 raw platinum make one platinum ingot.

## What the steps need

- **Compressed Air** for steps 3 and 5 comes from the [Blowing Engine](../machines/blowing_engine.md) of stage 4, the
  steam for step 6 from the [Boiler](../machines/boiler.md).
- **Quicklime** for the Matte Smelter comes from the [Lime Kiln](../machines/lime_kiln.md) of stage 3.
- **Sulfur dioxide** from the Peirce-Smith Converter is a Mekanism gas. Mekanism's Chemical Infuser turns it with
  oxygen into sulfur trioxide, and that with water vapour into sulfuric acid: the acid that step 6 needs.
- **Frother** for the Flotation Cell and **Ammonium Chloride** for step 8 are made in the
  [Leaching Plant](../machines/leaching_plant.md) from Coal Tar of the [Coking Oven](../machines/coking_oven.md): with
  sodium the tar gives Frother, with hydrogen chloride Ammonium Chloride.
- **Chlorine and hydrogen chloride** for step 7 come from Mekanism, chlorine also from the
  [Electrolytic Cell](../machines/electrolytic_cell.md). Step 9 gives half of the chlorine back.
- **Copper Sulfate** from step 6 goes into the Electrolytic Cell: 1000 mB give a copper ingot and 250 mB of sulfuric acid.
  Lead it away, because a full tank stops the Pressure Leach Vessel.
- **By-products:** sand from the Flotation Cell and slag from the Matte Smelter are left over. The osmium
  chunks of step 7 go to the [Sinter Plant](../machines/sinter_plant.md), see
  [Zinc, Lead, Osmium and Uranium](other_metals.md).

The Peirce-Smith Converter blows its fumes through the Exhaust Port in its hood; lead them away with an exhaust
system, or they make anyone near it sick.
