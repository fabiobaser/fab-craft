---
title: Silicon and Chips
sidebar_position: 8
since: "0.26.0"
---
The longest line of Fab Core turns quartz into chips. It starts in [stage 6](../stage-6/index.md) with silicon, grows a single
crystal and then takes the wafers through the nine steps of the chip production of [stage 7](../stage-7/index.md).

## Silicon

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Arc Furnace](../stage-6/arc-furnace.md) (6) | 2 <Item id="minecraft:quartz" /> + <Item id="ftbmaterials:coal_coke_gem" /> | <Item id="fabcore:metallurgical_silicon" /> |
| 2 | [Siemens Reactor](../stage-7/siemens-reactor.md) (7) | <Item id="fabcore:metallurgical_silicon" /> + 300 mB Hydrogen Chloride + 200 mB Hydrogen | <Item id="fabcore:polysilicon" /> |
| 3 | [Crystal Puller](../stage-7/crystal-puller.md) (7) | 4 <Item id="fabcore:polysilicon" /> + 100 mB Argon | <Item id="fabcore:silicon_boule" /> |

## Wafers

Every step works on 4 wafers at once.

| Step | Machine | Input | Output |
|---|---|---|---|
| 4 | [Wafer Saw](../stage-7/wafer-saw.md) | <Item id="fabcore:silicon_boule" /> + 250 mB Water | 8 <Item id="fabcore:silicon_wafer" /> |
| 5 | [Lapping Machine](../stage-7/lapping-machine.md) | 4 <Item id="fabcore:silicon_wafer" /> + <Item id="fabcore:alumina" /> + 200 mB Water | 4 <Item id="fabcore:polished_wafer" /> |
| 6 | [Oxidation Furnace](../stage-7/oxidation-furnace.md) | 4 <Item id="fabcore:polished_wafer" /> + 100 mB Oxygen | 4 <Item id="fabcore:oxidized_wafer" /> |
| 7 | [Spin Coater](../stage-7/spin-coater.md) | 4 <Item id="fabcore:oxidized_wafer" /> + 50 mB Photoresist | 4 <Item id="fabcore:coated_wafer" /> |
| 8 | [Lithography Stepper](../stage-7/lithography-stepper.md) | 4 <Item id="fabcore:coated_wafer" /> + a photomask (not used up) | 4 <Item id="fabcore:exposed_wafer" /> of the photomask's type |
| 9 | [Wet Bench](../stage-7/wet-bench.md) | 4 <Item id="fabcore:exposed_wafer" /> + 50 mB Hydrofluoric Acid | 4 <Item id="fabcore:etched_wafer" /> |
| 10 | [Ion Implanter](../stage-7/ion-implanter.md) | 4 <Item id="fabcore:etched_wafer" /> + <Item id="fabcore:phosphorus" /> + <Item id="fabcore:boron" /> (Quantum: + 2 platinum nuggets) | 4 <Item id="fabcore:doped_wafer" /> |
| 11 | [Sputter Chamber](../stage-7/sputter-chamber.md) | 4 <Item id="fabcore:doped_wafer" /> + aluminium nugget + 10 mB Argon | 4 <Item id="fabcore:metallized_wafer" /> |
| 12 | [Wafer Saw](../stage-7/wafer-saw.md) | <Item id="fabcore:metallized_wafer" /> + 100 mB Water | 8 <Item id="fabcore:die" /> |
| 13 | [Packaging Line](../stage-7/packaging-line.md) | <Item id="fabcore:die" /> + <Item id="fabcore:lead_frame" /> + 50 mB Epoxy Resin | a chip of the die's type |

From step 8 on, the wafers keep the type of the photomask: Logic, Memory, Processor or Quantum. The Packaging Line
turns the dies into <Item id="fabcore:logic_gates" />, <Item id="fabcore:memory_chip" />,
<Item id="fabcore:processing_unit" /> or <Item id="fabcore:quantum_chip" />, and the
[Assembler](../stage-5/assembler.md) puts them into the digital circuits.

## Notes

- **Yield:** one boule gives 8 wafers, each wafer 8 dies: 64 chips from 4 polysilicon, which is 8 quartz.
- **Photomasks** are crafted (see [components](../components.md)), and each needs a chip of the type before it. Make
  Logic chips first: the Logic Photomask needs an Electronic Circuit, the Memory Photomask Logic Gates, the Processor
  Photomask Logic Gates and a Memory Chip, the Quantum Photomask a Processing Unit and a UV Emitter.
- **Phosphorus and Boron** come from the Arc Furnace: 4 bone meal, quartz and coke give 2 Phosphorus; 2
  <Item id="fabcore:boric_acid" /> and coke give Boron. Boric Acid comes from brine and hydrogen chloride in the
  [Leaching Plant](../stage-5/leaching-plant.md).
- **Photoresist and Epoxy Resin** come from the [Resin Reactor](../stage-7/resin-reactor.md): ethene and oxygen give
  epoxy resin, epoxy resin and glowstone dust give photoresist.
- **Lead Frames** come from the Assembler: a copper plate and a tin nugget give 8.
- **Alumina** comes from the [Aluminium](./aluminium.md) line, **platinum** for the Quantum wafers from the
  [Platinum](./platinum.md) line.
- **Gases:** hydrogen, hydrogen chloride, oxygen and hydrofluoric acid come from Mekanism; argon is a gas that Fab Core
  adds to Mekanism.

The silicon of step 1 also goes the other way: in the [Calciner](../stage-5/calciner.md), with Phosphorus or Boron, it
becomes the doped plates of the Transistor.
