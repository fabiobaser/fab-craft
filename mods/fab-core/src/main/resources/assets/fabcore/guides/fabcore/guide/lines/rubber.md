---
navigation:
  parent: production_lines.md
  title: Rubber
  icon: fabcore:vulcanized_rubber
  position: 4
since: "0.26.0"
---

# Rubber

Rubber starts as the latex of the Rubber Dandelion, a crop of Fab Crops, and later also comes from ethene. Its main
product is <ItemLink id="fabcore:insulated_copper_wire" />: the controllers of the machines of stages 5 to 7 need it.

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Coagulation Vat](../machines/coagulation_vat.md) (2) | 4 <ItemLink id="fabcore:latex" /> | <ItemLink id="fabcore:raw_rubber" /> |
| 1 | or [Polymerization Reactor](../machines/polymerization_reactor.md) (6) | 500 mB Ethene | 2 <ItemLink id="fabcore:raw_rubber" /> |
| 2 | [Jaw Crusher](../machines/jaw_crusher.md) (4) | <ItemLink id="ftbmaterials:sulfur_gem" /> + 50 mB Steam | 2 <ItemLink id="ftbmaterials:sulfur_dust" /> |
| 3 | [Coking Oven](../machines/coking_oven.md) (4) | <ItemLink id="minecraft:coal" /> | <ItemLink id="ftbmaterials:coal_coke_gem" />, 25 % <ItemLink id="fabcore:carbon_black" />, 100 mB Coal Tar |
| 4 | [Rubber Mixing Mill](../machines/rubber_mixing_mill.md) (4) | 2 <ItemLink id="fabcore:raw_rubber" /> + <ItemLink id="ftbmaterials:sulfur_dust" /> + <ItemLink id="fabcore:carbon_black" /> + 250 mB Steam | 2 <ItemLink id="fabcore:rubber_compound" /> |
| 5 | [Vulcanizer](../machines/vulcanizer.md) (4) | <ItemLink id="fabcore:rubber_compound" /> + 500 mB Steam | <ItemLink id="fabcore:vulcanized_rubber" /> |
| 6 | [Cable Coater](../machines/cable_coater.md) (5) | 4 <ItemLink id="ftbmaterials:copper_wire" /> + <ItemLink id="fabcore:vulcanized_rubber" /> | 4 <ItemLink id="fabcore:insulated_copper_wire" /> |

The number after the machine is its stage.

- **Per wire:** 4 insulated copper wires take one vulcanized rubber, which takes one raw rubber (4 latex), half a
  sulfur dust and half a carbon black.
- **Carbon black** comes at 25 %: the Coking Oven needs about 4 coal for each Rubber Mixing Mill recipe. The coke it
  makes is not wasted: the [Steel](steel.md) line needs it.
- **Sulfur:** any sulfur dust works, also that of Mekanism.
- **Power:** steps 2 to 5 run on the steam of the [Boiler](../machines/boiler.md). The Coagulation Vat needs neither fuel
  nor power, only time. The Cable Coater and the Polymerization Reactor use FE.
- **Synthetic rubber:** from stage 6 on, the Polymerization Reactor makes raw rubber from the ethene of the
  [Steam Cracker](../machines/steam_cracker.md), so you no longer depend on the Rubber Dandelion alone.

Vulcanized rubber also goes into the <ItemLink id="fabcore:conveyor_module" /> of the
[Assembler](../machines/assembler.md). Raw rubber also makes Create belts: six give two belts.
