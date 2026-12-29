---
navigation:
  parent: production_lines.md
  title: Silicon and Chips
  icon: fabcore:processing_unit
  position: 8
since: "0.26.0"
---

# Silicon and Chips

The longest line of Fab Core turns quartz into chips. It starts with silicon, grows a single
crystal and then takes the wafers through the nine steps of the chip production.
No other line asks for as much.

## Silicon

| Step | Machine | Input | Output |
|---|---|---|---|
| 1 | [Arc Furnace](../machines/arc_furnace.md) (6) | 2 <ItemLink id="minecraft:quartz" /> + <ItemLink id="ftbmaterials:coal_coke_gem" /> | <ItemLink id="fabcore:metallurgical_silicon" /> |
| 2 | [Siemens Reactor](../machines/siemens_reactor.md) (7) | <ItemLink id="fabcore:metallurgical_silicon" /> + 300 mB Hydrogen Chloride + 200 mB Hydrogen | <ItemLink id="fabcore:polysilicon" /> |
| 3 | [Crystal Puller](../machines/crystal_puller.md) (7) | 4 <ItemLink id="fabcore:polysilicon" /> + 100 mB Argon | <ItemLink id="fabcore:silicon_boule" /> |

## Wafers

Every step works on 4 wafers at once.

| Step | Machine | Input | Output |
|---|---|---|---|
| 4 | [Wafer Saw](../machines/wafer_saw.md) | <ItemLink id="fabcore:silicon_boule" /> + 250 mB Water | 8 <ItemLink id="fabcore:silicon_wafer" /> |
| 5 | [Lapping Machine](../machines/lapping_machine.md) | 4 <ItemLink id="fabcore:silicon_wafer" /> + <ItemLink id="fabcore:alumina" /> + 200 mB Water | 4 <ItemLink id="fabcore:polished_wafer" /> |
| 6 | [Oxidation Furnace](../machines/oxidation_furnace.md) | 4 <ItemLink id="fabcore:polished_wafer" /> + 100 mB Oxygen | 4 <ItemLink id="fabcore:oxidized_wafer" /> |
| 7 | [Spin Coater](../machines/spin_coater.md) | 4 <ItemLink id="fabcore:oxidized_wafer" /> + 50 mB Photoresist | 4 <ItemLink id="fabcore:coated_wafer" /> |
| 8 | [Lithography Stepper](../machines/lithography_stepper.md) | 4 <ItemLink id="fabcore:coated_wafer" /> + a photomask (not used up) | 4 <ItemLink id="fabcore:exposed_wafer" /> of the photomask's type |
| 9 | [Wet Bench](../machines/wet_bench.md) | 4 <ItemLink id="fabcore:exposed_wafer" /> + 50 mB Hydrofluoric Acid | 4 <ItemLink id="fabcore:etched_wafer" /> |
| 10 | [Ion Implanter](../machines/ion_implanter.md) | 4 <ItemLink id="fabcore:etched_wafer" /> + <ItemLink id="fabcore:phosphorus" /> + <ItemLink id="fabcore:boron" /> (Quantum: + 2 platinum nuggets) | 4 <ItemLink id="fabcore:doped_wafer" /> |
| 11 | [Sputter Chamber](../machines/sputter_chamber.md) | 4 <ItemLink id="fabcore:doped_wafer" /> + aluminium nugget + 10 mB Argon | 4 <ItemLink id="fabcore:metallized_wafer" /> |
| 12 | [Wafer Saw](../machines/wafer_saw.md) | <ItemLink id="fabcore:metallized_wafer" /> + 100 mB Water | 8 <ItemLink id="fabcore:die" /> |
| 13 | [Packaging Line](../machines/packaging_line.md) | <ItemLink id="fabcore:die" /> + <ItemLink id="fabcore:lead_frame" /> + 50 mB Epoxy Resin | a chip of the die's type |

From step 8 on, the wafers keep the type of the photomask: Logic, Memory, Processor or Quantum. The Packaging Line
turns the dies into <ItemLink id="fabcore:logic_gates" />, <ItemLink id="fabcore:memory_chip" />,
<ItemLink id="fabcore:processing_unit" /> or <ItemLink id="fabcore:quantum_chip" />, and the
[Assembler](../machines/assembler.md) puts them into the digital circuits.

## Notes

- **Yield:** one boule gives 8 wafers, each wafer 8 dies: 64 chips from 4 polysilicon, which is 8 quartz.
- **Photomasks** are crafted (see [components](../components.md)), and each needs a chip of the type before it. Make
  Logic chips first: the Logic Photomask needs an Electronic Circuit, the Memory Photomask Logic Gates, the Processor
  Photomask Logic Gates and a Memory Chip, the Quantum Photomask a Processing Unit and a UV Emitter.
- **Phosphorus and Boron** come from the Arc Furnace: 4 bone meal, quartz and coke give 2 Phosphorus; 2
  <ItemLink id="fabcore:boric_acid" /> and coke give Boron. Boric Acid comes from brine and hydrogen chloride in the
  [Leaching Plant](../machines/leaching_plant.md).
- **Photoresist and Epoxy Resin** come from the [Resin Reactor](../machines/resin_reactor.md): ethene and oxygen give
  epoxy resin, epoxy resin and glowstone dust give photoresist.
- **Lead Frames** come from the Assembler: a copper plate and a tin nugget give 8.
- **Alumina** comes from the [Aluminium](aluminium.md) line, **platinum** for the Quantum wafers from the
  [Platinum](platinum.md) line.
- **Gases:** hydrogen comes from the [Electrolyzer](../machines/electrolyzer.md), hydrogen chloride and hydrofluoric acid
  from the [Chemical Reactor](../machines/chemical_reactor.md); argon and oxygen come from the
  [Air Separator](../machines/air_separator.md).

The silicon of step 1 also goes the other way: in the [Calciner](../machines/calciner.md), with Phosphorus or Boron, it
becomes the doped plates of the Transistor.
