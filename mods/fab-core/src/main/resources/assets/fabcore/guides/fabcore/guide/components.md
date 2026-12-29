---
navigation:
  title: Components
  icon: fabcore:electronic_circuit
  position: 6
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
since: "0.23.0"
since_sections:
  "From the ship": "0.32.0"
  "Which machine needs which components?": "0.32.0"
---

# Components

Components are the parts that the later machines are built from: bolts and springs, motors and pumps, circuits and
chips. The tables say what each is made from and in which stage its materials are there.
None of them does anything on its
own.

## By hand or in the Assembler?

From stage 5 on almost every component has two recipes. By hand it is dear: the [Assembler](machines/assembler.md) makes
twice as many from the same parts. Only the Pump, the Conveyor Module, the Analog Circuit, the Electronic
Circuit and the UV Emitter come out one at a time there too. The amounts in the tables are those of the hand recipe. Some components are made only
in machines; the tables name the machine. The chips come only from the
[chip production](lines/chips.md).

## Mechanical parts

Bolts, seals and moving parts. The first of them are made by hand, on the <ItemLink id="fabcore:metalworking_bench" /> and the crafting table.

| | Item | Made from | Stage |
|---|---|---|---|
| <ItemImage id="fabcore:iron_bolts" /> | Iron Bolts | 1 iron rod gives 4, with a File on the Metalworking Bench | 3 |
| <ItemImage id="fabcore:spring" /> | Spring | 2 iron wires, with a Draw Plate on the Metalworking Bench | 3 |
| <ItemImage id="fabcore:gearbox" /> | Gearbox | steel gear, 2 steel rods, 2 Iron Bolts | 4 |
| <ItemImage id="fabcore:gasket" /> | Gasket | 1 Vulcanized Rubber gives 4 | 4 |
| <ItemImage id="fabcore:pressure_valve" /> | Pressure Valve | 2 bronze plates, Gasket, steel rod; gives 2 | 4 |
| <ItemImage id="fabcore:pressure_gauge" /> | Pressure Gauge | glass pane, Spring, 2 copper plates | 4 |
| <ItemImage id="fabcore:small_piston" /> | Small Piston | steel plate, steel rod, Spring, Gasket, 2 Iron Bolts; gives 2 | 4 |
| <ItemImage id="fabcore:turbine_blade" /> | Turbine Blade | 4 titanium blades, titanium rod | 6 |
| <ItemImage id="fabcore:lightweight_frame" /> | Lightweight Frame | 4 Carbon Composite, 4 titanium rods; gives 2 | 7 |
| <ItemImage id="fabcore:rotor_blade" /> | Rotor Blade | 3 Carbon Composite, titanium rod | 7 |

## Heat exchangers

| | Item | Made from | Stage |
|---|---|---|---|
| <ItemImage id="fabcore:small_heat_exchanger" /> | Small Heat Exchanger | 6 copper plates, Pressure Valve, 2 Gaskets | 4 |
| <ItemImage id="fabcore:medium_heat_exchanger" /> | Medium Heat Exchanger | 2 Small Heat Exchangers, Turbine Blade, 6 titanium plates | 6 |
| <ItemImage id="fabcore:large_heat_exchanger" /> | Large Heat Exchanger | 2 Medium Heat Exchangers, Lightweight Frame, 6 titanium plates | 7 |

## Motors, pumps and robots

A motor is a coil around a magnet; a pump is a motor with blades. The bigger ones are built from the smaller ones.

| | Item | Made from | Stage |
|---|---|---|---|
| <ItemImage id="fabcore:copper_coil" /> | Copper Coil | 8 copper wires around an iron rod | 4 |
| <ItemImage id="fabcore:magnetic_steel_rod" /> | Magnetic Steel Rod | steel rod, 4 redstone | 4 |
| <ItemImage id="fabcore:motor" /> | Motor | 2 Copper Coils, Magnetic Steel Rod, Gearbox, Insulated Copper Wire, 4 steel plates | 5 |
| <ItemImage id="fabcore:large_motor" /> | Large Motor | 2 Motors, Gearbox, 2 Insulated Copper Wire, 4 titanium plates | 6 |
| <ItemImage id="fabcore:advanced_motor" /> | Advanced Motor | Motor, Electronic Circuit, 2 Copper Coils, 4 titanium plates | 6 |
| <ItemImage id="fabcore:large_advanced_motor" /> | Large Advanced Motor | 2 Advanced Motors, Digital Circuit, Lightweight Frame, 2 Insulated Copper Wire, 3 titanium plates | 7 |
| <ItemImage id="fabcore:pump" /> | Pump | Motor, aluminium blade, Pressure Valve, 2 Gaskets, 4 aluminium plates | 5 |
| <ItemImage id="fabcore:large_pump" /> | Large Pump | Large Motor, 2 Turbine Blades, 2 Pressure Valves, 4 titanium plates | 6 |
| <ItemImage id="fabcore:advanced_pump" /> | Advanced Pump | Pump, Electronic Circuit, Sensor, 2 Gaskets, 4 titanium plates | 6 |
| <ItemImage id="fabcore:large_advanced_pump" /> | Large Advanced Pump | 2 Advanced Pumps, 2 Rotor Blades, Lightweight Frame, Digital Circuit, 3 titanium plates | 7 |
| <ItemImage id="fabcore:conveyor_module" /> | Conveyor Module | 2 Motors, 6 Vulcanized Rubber, Insulated Copper Wire | 5 |
| <ItemImage id="fabcore:robot_arm" /> | Robot Arm | 2 Motors, 2 Small Pistons, Electronic Circuit, Sensor, Conveyor Module, 2 titanium gears | 6 |

## Electronic parts

The small parts of the circuits. The Transistor needs silicon plates that are doped with Phosphorus and Boron.

| | Item | Made from | Stage |
|---|---|---|---|
| <ItemImage id="fabcore:conductor" /> | Conductor | 4 copper wires, tin nugget; gives 2 | 5 |
| <ItemImage id="fabcore:resistor" /> | Resistor | Carbon Black, Fire Clay, 2 Conductors | 5 |
| <ItemImage id="fabcore:capacitor" /> | Capacitor | aluminium plate, paper, 3 Conductors | 5 |
| <ItemImage id="fabcore:vacuum_tube" /> | Vacuum Tube | glass pane, 2 steel rods, redstone, 5 Conductors | 5 |
| <ItemImage id="fabcore:redstone_control_module" /> | Redstone Control Module | comparator, 2 redstone, Pressure Gauge, 3 iron plates | 4 |
| <ItemImage id="fabcore:boric_acid" /> | Boric Acid | Leaching Plant: brine and hydrogen chloride, without Quicklime | 5 |
| <ItemImage id="fabcore:phosphorus" /> | Phosphorus | Arc Furnace: bone meal, quartz, coal coke | 6 |
| <ItemImage id="fabcore:boron" /> | Boron | Arc Furnace: Boric Acid | 6 |
| <ItemImage id="fabcore:n_doped_plate" /> | N-Doped Plate | Calciner: Metallurgical Silicon, Phosphorus; gives 2 | 6 |
| <ItemImage id="fabcore:p_doped_plate" /> | P-Doped Plate | Calciner: Metallurgical Silicon, Boron; gives 2 | 6 |
| <ItemImage id="fabcore:transistor" /> | Transistor | 2 N-Doped Plates, 1 P-Doped Plate, 3 Conductors; gives 2 | 6 |
| <ItemImage id="fabcore:sensor" /> | Sensor | quartz, Analog Circuit, Transistor, Insulated Copper Wire, 4 titanium plates | 6 |
| <ItemImage id="fabcore:uv_emitter" /> | UV Emitter | glass pane, Electronic Circuit, 2 Conductors, 2 glowstone dust | 7 |

## Boards and circuits

Every circuit is a board with parts on it, and from the Electronic Circuit on each one also holds the circuit before it.
The digital circuits also need chips.

| | Item | Made from | Stage |
|---|---|---|---|
| <ItemImage id="fabcore:phenolic_board" /> | Phenolic Board | Vulcanizer: 3 copper plates, 2 paper, 250 mB Coal Tar, 500 mB steam; gives 2 | 5 |
| <ItemImage id="fabcore:analog_circuit" /> | Analog Circuit | Phenolic Board, 2 Vacuum Tubes, 4 Resistors, 2 Capacitors | 5 |
| <ItemImage id="fabcore:ceramic_board" /> | Ceramic Board | Calciner: 2 Alumina, copper plate; gives 2 | 6 |
| <ItemImage id="fabcore:electronic_circuit" /> | Electronic Circuit | Ceramic Board, 2 Analog Circuits, 4 Transistors, 2 Capacitors | 6 |
| <ItemImage id="fabcore:epoxy_board" /> | Epoxy Board | Autoclave: 2 Carbon Fibre, 4 copper plates, 100 mB Epoxy Resin; gives 2 | 7 |
| <ItemImage id="fabcore:digital_circuit" /> | Digital Circuit | Assembler: Epoxy Board, Electronic Circuit, 2 Logic Gates, Memory Chip, 2 Transistors, 2 Capacitors | 7 |
| <ItemImage id="fabcore:advanced_digital_circuit" /> | Advanced Digital Circuit | Assembler: Epoxy Board, 2 Digital Circuits, Processing Unit, 4 Memory Chips | 7 |
| <ItemImage id="fabcore:quantum_circuit" /> | Quantum Circuit | Assembler: Epoxy Board, 2 Quantum Chips, Processing Unit, UV Emitter, 2 Advanced Digital Circuits | 7 |

## From the ship

Some parts need a workshop that is still in orbit. The [Orbital Anchor](machines/orbital_anchor.md) calls them down, one
in each supply capsule. They have no recipe.

| | Item | Used in | Stage |
|---|---|---|---|
| <ItemImage id="fabcore:power_regulator" /> | Power Regulator | [Cable Coater](machines/cable_coater.md), [Electrolytic Cell](machines/electrolytic_cell.md) | 4 |
| <ItemImage id="fabcore:heat_regulator" /> | Heat Regulator | [Kroll Reactor](machines/kroll_reactor.md), [Arc Furnace](machines/arc_furnace.md) | 5 |
| <ItemImage id="fabcore:process_computer" /> | Process Computer | [Resin Reactor](machines/resin_reactor.md), [Lithography Stepper](machines/lithography_stepper.md) | 6 |

## Parts of the chip production

| | Item | Made from | Stage |
|---|---|---|---|
| <ItemImage id="fabcore:lead_frame" /> | Lead Frame | 2 copper plates, tin nugget; gives 4 | 7 |
| <ItemImage id="fabcore:logic_photomask" /> | Logic Photomask | 4 glass panes, 4 quartz, Electronic Circuit | 7 |
| <ItemImage id="fabcore:memory_photomask" /> | Memory Photomask | 4 glass panes, 4 quartz, Logic Gates | 7 |
| <ItemImage id="fabcore:processor_photomask" /> | Processor Photomask | 4 glass panes, 2 quartz, 2 Logic Gates, Memory Chip | 7 |
| <ItemImage id="fabcore:quantum_photomask" /> | Quantum Photomask | 4 glass panes, 3 quartz, UV Emitter, Processing Unit | 7 |

The photomasks are crafted once and not used up.

## Chips

The photomask in the [Lithography Stepper](machines/lithography_stepper.md) decides what a wafer becomes. A wafer's tooltip
shows its type and which of the nine steps it has reached, for example "Logic · Step 6 of 9". All steps are on the page
[Silicon and Chips](lines/chips.md).

| Type | Photomask | Chip |
|---|---|---|
| Logic | <ItemLink id="fabcore:logic_photomask" /> | <ItemLink id="fabcore:logic_gates" /> |
| Memory | <ItemLink id="fabcore:memory_photomask" /> | <ItemLink id="fabcore:memory_chip" /> |
| Processor | <ItemLink id="fabcore:processor_photomask" /> | <ItemLink id="fabcore:processing_unit" /> |
| Quantum | <ItemLink id="fabcore:quantum_photomask" /> | <ItemLink id="fabcore:quantum_chip" /> |

## Which machine needs which components?

The controllers of the machines from stage 4 on take these components. Each machine's page shows its recipe.

| Machines | Components in their controllers | Stage |
|---|---|---|
| Boiler, Blowing Engine, Jaw Crusher, Steam Hammer, Coking Oven, Sinter Plant, Rubber Mixing Mill, Vulcanizer | Iron Bolts, Spring, Pressure Gauge | 4 |
| Blast Furnace, Bessemer Converter | Redstone Control Module, Pressure Gauge | 4 |
| Jumbo Dynamo | Copper Coils, Magnetic Steel Rod, Gearbox, Pressure Gauge | 4 |
| Orbital Anchor | Redstone Control Module, 2 Copper Coils; more for each of its phases | 4 |
| Cable Coater | Power Regulator, Gearbox | 5 |
| Ball Mill, Leaching Plant, Calciner, Extrusion Press | Gearbox, Pressure Valve, Small Piston, Small Heat Exchanger, Redstone Control Module, Motor | 5 |
| Electrolytic Cell | Power Regulator, Vacuum Tubes as rectifiers | 5 |
| Assembler | 2 Analog Circuits, Motors, Conveyor Module | 5 |
| Magnet Separator, Slag Furnace, Chlorinator, Rolling Mill, Polymerization Reactor, Flotation Cell | 2 Analog Circuits, with Motors, Pumps, Pressure Valves, Small Heat Exchangers, Copper Coils or a Conveyor Module | 6 |
| Kroll Reactor | Heat Regulator, 2 Analog Circuits | 6 |
| Arc Furnace | Heat Regulator, 2 Analog Circuits, 2 Copper Coils | 6 |
| Air Separator | 2 Analog Circuits, Pump, 2 Small Heat Exchangers | 6 |
| Vacuum Remelter | 2 Analog Circuits, Pump | 6 |
| Matte Smelter, Peirce-Smith Converter | 2 Electronic Circuits | 6 |
| Pressure Leach Vessel | 2 Electronic Circuits, Advanced Motor, 2 Sensors | 6 |
| Carbon Oven, Autoclave, Siemens Reactor, Crystal Puller | 2 Electronic Circuits | 7 |
| Resin Reactor | Process Computer, 2 Electronic Circuits | 7 |
| Lithography Stepper | Process Computer, 2 Electronic Circuits, Robot Arm, UV Emitter | 7 |
| the other machines of the chip production | 3 or 4 Electronic Circuits, Robot Arms, Large and Advanced Motors and Pumps, Medium Heat Exchangers, UV Emitter | 7 |
