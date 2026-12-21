---
title: Rubber
sidebar_position: 4
since: "0.26.0"
---
Rubber starts as the latex of the Rubber Dandelion, a crop of Fab Crops, and later also comes from ethene. Its main
product is <Item id="fabcore:insulated_copper_wire" />: the controllers of the machines of stages 5 to 7 need it.

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Coagulation Vat](../stage-2/coagulation-vat.md) (2) | 4 <Item id="fabcore:latex" /> | <Item id="fabcore:raw_rubber" /> |
| 1 | or [Polymerization Reactor](../stage-6/polymerization-reactor.md) (6) | 500 mB Ethene | 2 <Item id="fabcore:raw_rubber" /> |
| 2 | [Jaw Crusher](../stage-4/jaw-crusher.md) (4) | <Item id="ftbmaterials:sulfur_gem" /> + 50 mB Steam | 2 <Item id="ftbmaterials:sulfur_dust" /> |
| 3 | [Coking Oven](../stage-4/coking-oven.md) (4) | <Item id="minecraft:coal" /> | <Item id="ftbmaterials:coal_coke_gem" />, 25 % <Item id="fabcore:carbon_black" />, 100 mB Coal Tar |
| 4 | [Rubber Mixing Mill](../stage-4/rubber-mixing-mill.md) (4) | 2 <Item id="fabcore:raw_rubber" /> + <Item id="ftbmaterials:sulfur_dust" /> + <Item id="fabcore:carbon_black" /> + 250 mB Steam | 2 <Item id="fabcore:rubber_compound" /> |
| 5 | [Vulcanizer](../stage-4/vulcanizer.md) (4) | <Item id="fabcore:rubber_compound" /> + 500 mB Steam | <Item id="fabcore:vulcanized_rubber" /> |
| 6 | [Cable Coater](../stage-5/cable-coater.md) (5) | 4 <Item id="ftbmaterials:copper_wire" /> + <Item id="fabcore:vulcanized_rubber" /> | 4 <Item id="fabcore:insulated_copper_wire" /> |

The number after the machine is its stage.

- **Per wire:** 4 insulated copper wires take one vulcanized rubber, which takes one raw rubber (4 latex), half a
  sulfur dust and half a carbon black.
- **Carbon black** comes at 25 %: the Coking Oven needs about 4 coal for each Rubber Mixing Mill recipe. The coke it
  makes is not wasted: the [Steel](./steel.md) line needs it.
- **Sulfur:** any sulfur dust works, also that of Mekanism.
- **Power:** steps 2 to 5 run on the steam of the [Boiler](../stage-4/boiler.md). The Coagulation Vat needs neither fuel
  nor power, only time. The Cable Coater and the Polymerization Reactor use FE.
- **Synthetic rubber:** from stage 6 on, the Polymerization Reactor makes raw rubber from ethene (Mekanism), so you no
  longer depend on the Rubber Dandelion alone.

Vulcanized rubber also goes into the <Item id="fabcore:conveyor_module" /> of the
[Assembler](../stage-5/assembler.md). Raw rubber also makes Create belts: six give two belts.
