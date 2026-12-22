---
title: Components
sidebar_position: 11
since: "0.23.0"
items:
  - fabcore:iron_bolts
  - fabcore:spring
  - fabcore:gearbox
  - fabcore:gasket
  - fabcore:pressure_valve
  - fabcore:pressure_gauge
  - fabcore:small_piston
  - fabcore:small_heat_exchanger
  - fabcore:redstone_control_module
  - fabcore:conductor
  - fabcore:resistor
  - fabcore:capacitor
  - fabcore:vacuum_tube
  - fabcore:phenolic_board
  - fabcore:analog_circuit
  - fabcore:copper_coil
  - fabcore:magnetic_steel_rod
  - fabcore:motor
  - fabcore:pump
  - fabcore:conveyor_module
  - fabcore:boric_acid
  - fabcore:phosphorus
  - fabcore:boron
  - fabcore:n_doped_plate
  - fabcore:p_doped_plate
  - fabcore:transistor
  - fabcore:ceramic_board
  - fabcore:electronic_circuit
  - fabcore:sensor
  - fabcore:turbine_blade
  - fabcore:large_motor
  - fabcore:large_pump
  - fabcore:advanced_motor
  - fabcore:advanced_pump
  - fabcore:robot_arm
  - fabcore:medium_heat_exchanger
  - fabcore:lightweight_frame
  - fabcore:rotor_blade
  - fabcore:uv_emitter
  - fabcore:large_heat_exchanger
  - fabcore:large_advanced_motor
  - fabcore:large_advanced_pump
  - fabcore:epoxy_board
  - fabcore:lead_frame
  - fabcore:logic_photomask
  - fabcore:memory_photomask
  - fabcore:processor_photomask
  - fabcore:quantum_photomask
  - fabcore:silicon_wafer
  - fabcore:polished_wafer
  - fabcore:oxidized_wafer
  - fabcore:coated_wafer
  - fabcore:exposed_wafer
  - fabcore:etched_wafer
  - fabcore:doped_wafer
  - fabcore:metallized_wafer
  - fabcore:die
  - fabcore:logic_gates
  - fabcore:memory_chip
  - fabcore:processing_unit
  - fabcore:quantum_chip
  - fabcore:digital_circuit
  - fabcore:advanced_digital_circuit
  - fabcore:quantum_circuit
---
Components are the parts that the later machines are built from: bolts and springs, motors and pumps, circuits and
chips. Each stage has its own, and each needs parts of the stages before it.

Stages 3 and 4 make their parts by hand, on the <Item id="fabcore:metalworking_bench" /> and the crafting table.
From stage 5 on every component also has a hand recipe, but it is dear: the [Assembler](./stage-5/assembler.md), a machine of stage 5, makes
twice as many from the same parts. The chips of stage 7 have no hand recipe; they come only from the chip production.
Some components are made only in machines; the tables name the machine. The photomasks of the Lithography Stepper are
crafted once and not used up.

## In the machines

<Since version="0.27.0" />

From stage 4 on, the controllers of the machines need the components of their stage, so each stage builds on the
parts of the one before. Only parts that exist before a machine is needed go into it: the steam machines that come
before the first steel take Iron Bolts, Springs, Pressure Gauges and Redstone Control Modules, the parts of steel
(Gearbox, Pressure Valve, Small Piston, Small Heat Exchanger) go into the machines of stage 5, and
some of them already into the Jumbo Dynamo.

| Stage | Machines | Components in their controllers |
|---|---|---|
| 4 | Boiler, Blowing Engine, Jaw Crusher, Steam Hammer, Coking Oven, Sinter Plant, Rubber Mixing Mill, Vulcanizer | Iron Bolts, Spring, Pressure Gauge |
| 4 | Blast Furnace, Bessemer Converter | Redstone Control Module, Pressure Gauge |
| 4 | Jumbo Dynamo | Copper Coils, Magnetic Steel Rod, Gearbox, Pressure Gauge |
| 5 | Cable Coater, Ball Mill, Leaching Plant, Calciner, Extrusion Press | Gearbox, Pressure Valve, Small Piston, Small Heat Exchanger, Redstone Control Module, Motor |
| 5 | Electrolytic Cell | Vacuum Tubes as rectifiers |
| 5 | Assembler | Analog Circuit, Motors, Conveyor Module |
| 6 | Magnet Separator, Slag Furnace, Chlorinator, Kroll Reactor, Rolling Mill, Polymerization Reactor, Arc Furnace, Flotation Cell | Analog Circuit, with Motors, Pumps, Pressure Valves, Small Heat Exchangers, Copper Coils or a Conveyor Module |
| 6 | Vacuum Remelter | Analog Circuit, 2 Pumps |
| 6 | Matte Smelter, Peirce-Smith Converter | Electronic Circuit |
| 6 | Pressure Leach Vessel | Advanced Motor, 2 Sensors |
| 7 | the machines of the chip production | Electronic Circuits, Robot Arms, Large and Advanced Motors and Pumps, Medium Heat Exchangers, UV Emitter |

Each machine's page shows its recipe.

## Stage 3: Iron

| | Item | Made from |
|---|---|---|
| <Item id="fabcore:iron_bolts" iconOnly /> | Iron Bolts | 1 iron rod gives 4, with a File on the Metalworking Bench |
| <Item id="fabcore:spring" iconOnly /> | Spring | 2 iron wires, with a Draw Plate on the Metalworking Bench |

## Stage 4: Steam

| | Item | Made from |
|---|---|---|
| <Item id="fabcore:gearbox" iconOnly /> | Gearbox | steel gear, 2 steel rods, 2 Iron Bolts |
| <Item id="fabcore:gasket" iconOnly /> | Gasket | 1 Vulcanized Rubber gives 4 |
| <Item id="fabcore:pressure_valve" iconOnly /> | Pressure Valve | 2 bronze plates, Gasket, steel rod; gives 2 |
| <Item id="fabcore:pressure_gauge" iconOnly /> | Pressure Gauge | glass pane, Spring, 2 copper plates |
| <Item id="fabcore:small_piston" iconOnly /> | Small Piston | steel plate, steel rod, Spring, Gasket, 2 Iron Bolts; gives 2 |
| <Item id="fabcore:small_heat_exchanger" iconOnly /> | Small Heat Exchanger | 6 copper plates, Pressure Valve, 2 Gaskets |
| <Item id="fabcore:redstone_control_module" iconOnly /> | Redstone Control Module | comparator, 2 redstone, Pressure Gauge, 3 iron plates |

## Stage 5: Aluminium

| | Item | Made from |
|---|---|---|
| <Item id="fabcore:conductor" iconOnly /> | Conductor | 2 copper wires, tin nugget; gives 4 |
| <Item id="fabcore:resistor" iconOnly /> | Resistor | Carbon Black, Fire Clay, 2 Conductors; gives 4 |
| <Item id="fabcore:capacitor" iconOnly /> | Capacitor | aluminium plate, paper, 2 Conductors; gives 4 |
| <Item id="fabcore:vacuum_tube" iconOnly /> | Vacuum Tube | glass pane, iron wire, 2 Conductors; gives 2 |
| <Item id="fabcore:phenolic_board" iconOnly /> | Phenolic Board | Vulcanizer: 2 paper, 250 mB Coal Tar, 500 mB steam; gives 2 |
| <Item id="fabcore:analog_circuit" iconOnly /> | Analog Circuit | Phenolic Board, 2 Vacuum Tubes, 4 Resistors, 2 Capacitors |
| <Item id="fabcore:copper_coil" iconOnly /> | Copper Coil | 8 copper wires around an iron rod |
| <Item id="fabcore:magnetic_steel_rod" iconOnly /> | Magnetic Steel Rod | steel rod, 4 redstone |
| <Item id="fabcore:motor" iconOnly /> | Motor | 2 Copper Coils, Magnetic Steel Rod, Gearbox, Insulated Copper Wire, 4 steel plates |
| <Item id="fabcore:pump" iconOnly /> | Pump | Motor, aluminium blade, Pressure Valve, 2 Gaskets, 4 aluminium plates |
| <Item id="fabcore:conveyor_module" iconOnly /> | Conveyor Module | 2 Motors, 6 Vulcanized Rubber, Insulated Copper Wire |
| <Item id="fabcore:boric_acid" iconOnly /> | Boric Acid | Leaching Plant: brine and hydrogen chloride, without Quicklime |

## Stage 6: Titanium

Silicon starts here: the Arc Furnace makes Metallurgical Silicon, and also Phosphorus (from bone meal, quartz and coke)
and Boron (from Boric Acid). Doped with them, silicon becomes the plates that transistors are made of.

| | Item | Made from |
|---|---|---|
| <Item id="fabcore:phosphorus" iconOnly /> | Phosphorus | Arc Furnace: bone meal, quartz, coal coke |
| <Item id="fabcore:boron" iconOnly /> | Boron | Arc Furnace: Boric Acid |
| <Item id="fabcore:n_doped_plate" iconOnly /> | N-Doped Plate | Calciner: Metallurgical Silicon, Phosphorus; gives 2 |
| <Item id="fabcore:p_doped_plate" iconOnly /> | P-Doped Plate | Calciner: Metallurgical Silicon, Boron; gives 2 |
| <Item id="fabcore:transistor" iconOnly /> | Transistor | 2 N-Doped Plates, 1 P-Doped Plate, 3 Conductors; gives 4 |
| <Item id="fabcore:ceramic_board" iconOnly /> | Ceramic Board | Calciner: 2 Alumina, copper plate; gives 2 |
| <Item id="fabcore:electronic_circuit" iconOnly /> | Electronic Circuit | Ceramic Board, 4 Transistors, 2 Resistors, 2 Capacitors |
| <Item id="fabcore:sensor" iconOnly /> | Sensor | quartz, Transistor, Insulated Copper Wire, 2 titanium plates |
| <Item id="fabcore:turbine_blade" iconOnly /> | Turbine Blade | 4 titanium blades, titanium rod |
| <Item id="fabcore:large_motor" iconOnly /> | Large Motor | 2 Motors, Gearbox, 2 Insulated Copper Wire, 4 titanium plates |
| <Item id="fabcore:large_pump" iconOnly /> | Large Pump | Large Motor, 2 Turbine Blades, 2 Pressure Valves, 4 titanium plates |
| <Item id="fabcore:advanced_motor" iconOnly /> | Advanced Motor | Motor, Electronic Circuit, 2 Copper Coils, 4 titanium plates |
| <Item id="fabcore:advanced_pump" iconOnly /> | Advanced Pump | Pump, Electronic Circuit, Sensor, 2 Gaskets, 4 titanium plates |
| <Item id="fabcore:robot_arm" iconOnly /> | Robot Arm | 2 Motors, 2 Small Pistons, Electronic Circuit, Sensor, Conveyor Module, 2 titanium rods |
| <Item id="fabcore:medium_heat_exchanger" iconOnly /> | Medium Heat Exchanger | 2 Small Heat Exchangers, Turbine Blade, 6 titanium plates |

## Stage 7: Composites and chips

| | Item | Made from |
|---|---|---|
| <Item id="fabcore:lightweight_frame" iconOnly /> | Lightweight Frame | 4 Carbon Composite, 4 titanium rods; gives 2 |
| <Item id="fabcore:rotor_blade" iconOnly /> | Rotor Blade | 3 Carbon Composite, titanium rod |
| <Item id="fabcore:uv_emitter" iconOnly /> | UV Emitter | glass pane, Electronic Circuit, 2 Conductors, 2 glowstone dust |
| <Item id="fabcore:large_heat_exchanger" iconOnly /> | Large Heat Exchanger | 2 Medium Heat Exchangers, Lightweight Frame, 6 titanium plates |
| <Item id="fabcore:large_advanced_motor" iconOnly /> | Large Advanced Motor | 2 Advanced Motors, Digital Circuit, Lightweight Frame, 2 Insulated Copper Wire, 3 titanium plates |
| <Item id="fabcore:large_advanced_pump" iconOnly /> | Large Advanced Pump | 2 Advanced Pumps, 2 Rotor Blades, Lightweight Frame, Digital Circuit, 3 titanium plates |
| <Item id="fabcore:epoxy_board" iconOnly /> | Epoxy Board | Autoclave: 2 Carbon Fibre, copper plate, 100 mB Epoxy Resin; gives 2 |
| <Item id="fabcore:lead_frame" iconOnly /> | Lead Frame | copper plate, tin nugget; gives 4 |
| <Item id="fabcore:logic_photomask" iconOnly /> | Logic Photomask | 4 glass panes, 4 quartz, Electronic Circuit |
| <Item id="fabcore:memory_photomask" iconOnly /> | Memory Photomask | 4 glass panes, 4 quartz, Logic Gates |
| <Item id="fabcore:processor_photomask" iconOnly /> | Processor Photomask | 4 glass panes, 2 quartz, 2 Logic Gates, Memory Chip |
| <Item id="fabcore:quantum_photomask" iconOnly /> | Quantum Photomask | 4 glass panes, 3 quartz, UV Emitter, Processing Unit |
| <Item id="fabcore:digital_circuit" iconOnly /> | Digital Circuit | Assembler: Epoxy Board, 2 Logic Gates, Memory Chip, 2 Transistors, 2 Capacitors |
| <Item id="fabcore:advanced_digital_circuit" iconOnly /> | Advanced Digital Circuit | Assembler: Epoxy Board, 2 Digital Circuits, Processing Unit, 4 Memory Chips |
| <Item id="fabcore:quantum_circuit" iconOnly /> | Quantum Circuit | Assembler: Epoxy Board, 2 Quantum Chips, Processing Unit, UV Emitter, 2 Advanced Digital Circuits |

## Chip production

Chips are made from the Silicon Boule in nine steps, each in its own machine. A wafer's tooltip shows which step it has
reached. The photomask of the Lithography Stepper decides what the wafer becomes: Logic, Memory, Processor or Quantum.
From that step on the tooltip shows the type too, for example "Logic · Step 6 of 9". The mask is not used up.

| Step | Machine | Result |
|---|---|---|
| 1 | Wafer Saw | <Item id="fabcore:silicon_wafer" />: 8 from a Silicon Boule |
| 2 | Lapping Machine | <Item id="fabcore:polished_wafer" />: with Alumina and water |
| 3 | Oxidation Furnace | <Item id="fabcore:oxidized_wafer" />: with oxygen |
| 4 | Spin Coater | <Item id="fabcore:coated_wafer" />: with Photoresist |
| 5 | Lithography Stepper | <Item id="fabcore:exposed_wafer" />: with a photomask |
| 6 | Wet Bench | <Item id="fabcore:etched_wafer" />: with hydrofluoric acid |
| 7 | Ion Implanter | <Item id="fabcore:doped_wafer" />: with Phosphorus and Boron (Quantum: also platinum) |
| 8 | Sputter Chamber | <Item id="fabcore:metallized_wafer" />: with aluminium and argon |
| 9 | Wafer Saw, Packaging Line | <Item id="fabcore:die" />: 8 from a wafer; a die, a <Item id="fabcore:lead_frame" /> and Epoxy Resin make the chip |

| Type | Photomask | Chip |
|---|---|---|
| Logic | <Item id="fabcore:logic_photomask" /> | <Item id="fabcore:logic_gates" /> |
| Memory | <Item id="fabcore:memory_photomask" /> | <Item id="fabcore:memory_chip" /> |
| Processor | <Item id="fabcore:processor_photomask" /> | <Item id="fabcore:processing_unit" /> |
| Quantum | <Item id="fabcore:quantum_photomask" /> | <Item id="fabcore:quantum_chip" /> |
