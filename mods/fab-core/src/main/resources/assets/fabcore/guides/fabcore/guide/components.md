---
navigation:
  parent: index.md
  title: Components
  icon: fabcore:electronic_circuit
  position: 11
item_ids:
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

# Components

Components are the parts that the later machines are built from: bolts and springs, motors and pumps, circuits and
chips. Each stage has its own, and each needs parts of the stages before it.

Stages 3 and 4 make their parts by hand, on the <ItemLink id="fabcore:metalworking_bench" /> and the crafting table.
From stage 5 on every component also has a hand recipe, but it is dear: the [Assembler](machines/assembler.md), a machine of stage 5, makes
twice as many from the same parts. The chips of stage 7 have no hand recipe; they come only from the chip production.
Some components are made only in machines; the tables name the machine. The photomasks of the Lithography Stepper are
crafted once and not used up.

## In the machines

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
| <ItemImage id="fabcore:iron_bolts" /> | Iron Bolts | 1 iron rod gives 4, with a File on the Metalworking Bench |
| <ItemImage id="fabcore:spring" /> | Spring | 2 iron wires, with a Draw Plate on the Metalworking Bench |

## Stage 4: Steam

| | Item | Made from |
|---|---|---|
| <ItemImage id="fabcore:gearbox" /> | Gearbox | steel gear, 2 steel rods, 2 Iron Bolts |
| <ItemImage id="fabcore:gasket" /> | Gasket | 1 Vulcanized Rubber gives 4 |
| <ItemImage id="fabcore:pressure_valve" /> | Pressure Valve | 2 bronze plates, Gasket, steel rod; gives 2 |
| <ItemImage id="fabcore:pressure_gauge" /> | Pressure Gauge | glass pane, Spring, 2 copper plates |
| <ItemImage id="fabcore:small_piston" /> | Small Piston | steel plate, steel rod, Spring, Gasket, 2 Iron Bolts; gives 2 |
| <ItemImage id="fabcore:small_heat_exchanger" /> | Small Heat Exchanger | 6 copper plates, Pressure Valve, 2 Gaskets |
| <ItemImage id="fabcore:redstone_control_module" /> | Redstone Control Module | comparator, 2 redstone, Pressure Gauge, 3 iron plates |

## Stage 5: Aluminium

| | Item | Made from |
|---|---|---|
| <ItemImage id="fabcore:conductor" /> | Conductor | 2 copper wires, tin nugget; gives 4 |
| <ItemImage id="fabcore:resistor" /> | Resistor | Carbon Black, Fire Clay, 2 Conductors; gives 4 |
| <ItemImage id="fabcore:capacitor" /> | Capacitor | aluminium plate, paper, 2 Conductors; gives 4 |
| <ItemImage id="fabcore:vacuum_tube" /> | Vacuum Tube | glass pane, iron wire, 2 Conductors; gives 2 |
| <ItemImage id="fabcore:phenolic_board" /> | Phenolic Board | Vulcanizer: 2 paper, 250 mB Coal Tar, 500 mB steam; gives 2 |
| <ItemImage id="fabcore:analog_circuit" /> | Analog Circuit | Phenolic Board, 2 Vacuum Tubes, 4 Resistors, 2 Capacitors |
| <ItemImage id="fabcore:copper_coil" /> | Copper Coil | 8 copper wires around an iron rod |
| <ItemImage id="fabcore:magnetic_steel_rod" /> | Magnetic Steel Rod | steel rod, 4 redstone |
| <ItemImage id="fabcore:motor" /> | Motor | 2 Copper Coils, Magnetic Steel Rod, Gearbox, Insulated Copper Wire, 4 steel plates |
| <ItemImage id="fabcore:pump" /> | Pump | Motor, aluminium blade, Pressure Valve, 2 Gaskets, 4 aluminium plates |
| <ItemImage id="fabcore:conveyor_module" /> | Conveyor Module | 2 Motors, 6 Vulcanized Rubber, Insulated Copper Wire |
| <ItemImage id="fabcore:boric_acid" /> | Boric Acid | Leaching Plant: brine and hydrogen chloride, without Quicklime |

## Stage 6: Titanium

Silicon starts here: the Arc Furnace makes Metallurgical Silicon, and also Phosphorus (from bone meal, quartz and coke)
and Boron (from Boric Acid). Doped with them, silicon becomes the plates that transistors are made of.

| | Item | Made from |
|---|---|---|
| <ItemImage id="fabcore:phosphorus" /> | Phosphorus | Arc Furnace: bone meal, quartz, coal coke |
| <ItemImage id="fabcore:boron" /> | Boron | Arc Furnace: Boric Acid |
| <ItemImage id="fabcore:n_doped_plate" /> | N-Doped Plate | Calciner: Metallurgical Silicon, Phosphorus; gives 2 |
| <ItemImage id="fabcore:p_doped_plate" /> | P-Doped Plate | Calciner: Metallurgical Silicon, Boron; gives 2 |
| <ItemImage id="fabcore:transistor" /> | Transistor | 2 N-Doped Plates, 1 P-Doped Plate, 3 Conductors; gives 4 |
| <ItemImage id="fabcore:ceramic_board" /> | Ceramic Board | Calciner: 2 Alumina, copper plate; gives 2 |
| <ItemImage id="fabcore:electronic_circuit" /> | Electronic Circuit | Ceramic Board, 4 Transistors, 2 Resistors, 2 Capacitors |
| <ItemImage id="fabcore:sensor" /> | Sensor | quartz, Transistor, Insulated Copper Wire, 2 titanium plates |
| <ItemImage id="fabcore:turbine_blade" /> | Turbine Blade | 4 titanium blades, titanium rod |
| <ItemImage id="fabcore:large_motor" /> | Large Motor | 2 Motors, Gearbox, 2 Insulated Copper Wire, 4 titanium plates |
| <ItemImage id="fabcore:large_pump" /> | Large Pump | Large Motor, 2 Turbine Blades, 2 Pressure Valves, 4 titanium plates |
| <ItemImage id="fabcore:advanced_motor" /> | Advanced Motor | Motor, Electronic Circuit, 2 Copper Coils, 4 titanium plates |
| <ItemImage id="fabcore:advanced_pump" /> | Advanced Pump | Pump, Electronic Circuit, Sensor, 2 Gaskets, 4 titanium plates |
| <ItemImage id="fabcore:robot_arm" /> | Robot Arm | 2 Motors, 2 Small Pistons, Electronic Circuit, Sensor, Conveyor Module, 2 titanium rods |
| <ItemImage id="fabcore:medium_heat_exchanger" /> | Medium Heat Exchanger | 2 Small Heat Exchangers, Turbine Blade, 6 titanium plates |

## Stage 7: Composites and chips

| | Item | Made from |
|---|---|---|
| <ItemImage id="fabcore:lightweight_frame" /> | Lightweight Frame | 4 Carbon Composite, 4 titanium rods; gives 2 |
| <ItemImage id="fabcore:rotor_blade" /> | Rotor Blade | 3 Carbon Composite, titanium rod |
| <ItemImage id="fabcore:uv_emitter" /> | UV Emitter | glass pane, Electronic Circuit, 2 Conductors, 2 glowstone dust |
| <ItemImage id="fabcore:large_heat_exchanger" /> | Large Heat Exchanger | 2 Medium Heat Exchangers, Lightweight Frame, 6 titanium plates |
| <ItemImage id="fabcore:large_advanced_motor" /> | Large Advanced Motor | 2 Advanced Motors, Digital Circuit, Lightweight Frame, 2 Insulated Copper Wire, 3 titanium plates |
| <ItemImage id="fabcore:large_advanced_pump" /> | Large Advanced Pump | 2 Advanced Pumps, 2 Rotor Blades, Lightweight Frame, Digital Circuit, 3 titanium plates |
| <ItemImage id="fabcore:epoxy_board" /> | Epoxy Board | Autoclave: 2 Carbon Fibre, copper plate, 100 mB Epoxy Resin; gives 2 |
| <ItemImage id="fabcore:lead_frame" /> | Lead Frame | copper plate, tin nugget; gives 4 |
| <ItemImage id="fabcore:logic_photomask" /> | Logic Photomask | 4 glass panes, 4 quartz, Electronic Circuit |
| <ItemImage id="fabcore:memory_photomask" /> | Memory Photomask | 4 glass panes, 4 quartz, Logic Gates |
| <ItemImage id="fabcore:processor_photomask" /> | Processor Photomask | 4 glass panes, 2 quartz, 2 Logic Gates, Memory Chip |
| <ItemImage id="fabcore:quantum_photomask" /> | Quantum Photomask | 4 glass panes, 3 quartz, UV Emitter, Processing Unit |
| <ItemImage id="fabcore:digital_circuit" /> | Digital Circuit | Assembler: Epoxy Board, 2 Logic Gates, Memory Chip, 2 Transistors, 2 Capacitors |
| <ItemImage id="fabcore:advanced_digital_circuit" /> | Advanced Digital Circuit | Assembler: Epoxy Board, 2 Digital Circuits, Processing Unit, 4 Memory Chips |
| <ItemImage id="fabcore:quantum_circuit" /> | Quantum Circuit | Assembler: Epoxy Board, 2 Quantum Chips, Processing Unit, UV Emitter, 2 Advanced Digital Circuits |

## Chip production

Chips are made from the Silicon Boule in nine steps, each in its own machine. A wafer's tooltip shows which step it has
reached. The photomask of the Lithography Stepper decides what the wafer becomes: Logic, Memory, Processor or Quantum.
From that step on the tooltip shows the type too, for example "Logic · Step 6 of 9". The mask is not used up.

| Step | Machine | Result |
|---|---|---|
| 1 | Wafer Saw | <ItemLink id="fabcore:silicon_wafer" />: 8 from a Silicon Boule |
| 2 | Lapping Machine | <ItemLink id="fabcore:polished_wafer" />: with Alumina and water |
| 3 | Oxidation Furnace | <ItemLink id="fabcore:oxidized_wafer" />: with oxygen |
| 4 | Spin Coater | <ItemLink id="fabcore:coated_wafer" />: with Photoresist |
| 5 | Lithography Stepper | <ItemLink id="fabcore:exposed_wafer" />: with a photomask |
| 6 | Wet Bench | <ItemLink id="fabcore:etched_wafer" />: with hydrofluoric acid |
| 7 | Ion Implanter | <ItemLink id="fabcore:doped_wafer" />: with Phosphorus and Boron (Quantum: also platinum) |
| 8 | Sputter Chamber | <ItemLink id="fabcore:metallized_wafer" />: with aluminium and argon |
| 9 | Wafer Saw, Packaging Line | <ItemLink id="fabcore:die" />: 8 from a wafer; a die, a <ItemLink id="fabcore:lead_frame" /> and Epoxy Resin make the chip |

| Type | Photomask | Chip |
|---|---|---|
| Logic | <ItemLink id="fabcore:logic_photomask" /> | <ItemLink id="fabcore:logic_gates" /> |
| Memory | <ItemLink id="fabcore:memory_photomask" /> | <ItemLink id="fabcore:memory_chip" /> |
| Processor | <ItemLink id="fabcore:processor_photomask" /> | <ItemLink id="fabcore:processing_unit" /> |
| Quantum | <ItemLink id="fabcore:quantum_photomask" /> | <ItemLink id="fabcore:quantum_chip" /> |
