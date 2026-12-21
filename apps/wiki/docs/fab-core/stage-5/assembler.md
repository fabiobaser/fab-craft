---
title: Assembler
sidebar_position: 20
since: "0.24.0"
items:
  - fabcore:assembler
---

The Assembler puts components together: everything from a Conductor to the Quantum Circuit. It makes twice as much as the hand recipe of the same part, and the three digital circuits come only from it.

## How it works

An assembly cell is a production line in a box. Parts arrive in trays or on a belt, robot arms pick them up, turn them and place them, and screwdrivers, presses and soldering heads join them. Because the arms always grip the same way, they waste nothing and never get tired, so a factory gets more good parts out of the same material than a worker at a bench.

In the game, the Assembler runs on FE. Put the ingredients of a component in its input slots, in any order: it finds the recipe by itself. Its arms swing over the belt while it works.

## Crafting

<RecipeFor id="fabcore:assembler" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="./scenes/assembler_structure.snbt" />
</GameScene>

The Assembler is 5 × 3 × 4 blocks (width × height × depth) of <Item id="fabcore:steel_casing" />. The 6 blocks inside may be anything, also air.

Place the controller, <Item id="fabcore:assembler" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="./scenes/assembler_formed.snbt" />
</GameScene>

Formed, the machine keeps its blocks. The Steel Casing blocks join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 6 input slots
- 1 output slot
- FE storage of 102 400 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 2 copper wires + tin nugget | 8 <Item id="fabcore:conductor" /> | 5 s | 64 FE/t |
| <Item id="fabcore:carbon_black" /> + <Item id="fabcore:fire_clay" /> + 2 <Item id="fabcore:conductor" /> | 8 <Item id="fabcore:resistor" /> | 5 s | 64 FE/t |
| aluminium plate + <Item id="minecraft:paper" /> + 2 <Item id="fabcore:conductor" /> | 8 <Item id="fabcore:capacitor" /> | 5 s | 64 FE/t |
| glass pane + 2 <Item id="fabcore:conductor" /> + iron wire | 4 <Item id="fabcore:vacuum_tube" /> | 5 s | 64 FE/t |
| 4 <Item id="fabcore:resistor" /> + 2 <Item id="fabcore:vacuum_tube" /> + 2 <Item id="fabcore:capacitor" /> + <Item id="fabcore:phenolic_board" /> | 2 <Item id="fabcore:analog_circuit" /> | 5 s | 64 FE/t |
| 8 copper wires + iron rod | 2 <Item id="fabcore:copper_coil" /> | 5 s | 64 FE/t |
| steel rod + 4 redstone dusts | 2 <Item id="fabcore:magnetic_steel_rod" /> | 5 s | 64 FE/t |
| 4 steel plates + <Item id="fabcore:insulated_copper_wire" /> + 2 <Item id="fabcore:copper_coil" /> + <Item id="fabcore:magnetic_steel_rod" /> + <Item id="fabcore:gearbox" /> | 2 <Item id="fabcore:motor" /> | 5 s | 64 FE/t |
| 4 aluminium plates + <Item id="fabcore:pressure_valve" /> + 2 <Item id="fabcore:gasket" /> + aluminium blade + <Item id="fabcore:motor" /> | 2 <Item id="fabcore:pump" /> | 5 s | 64 FE/t |
| 6 <Item id="fabcore:vulcanized_rubber" /> + 2 <Item id="fabcore:motor" /> + <Item id="fabcore:insulated_copper_wire" /> | 2 <Item id="fabcore:conveyor_module" /> | 5 s | 64 FE/t |
| 3 <Item id="fabcore:conductor" /> + 2 <Item id="fabcore:n_doped_plate" /> + <Item id="fabcore:p_doped_plate" /> | 8 <Item id="fabcore:transistor" /> | 8 s | 128 FE/t |
| 4 <Item id="fabcore:transistor" /> + 2 <Item id="fabcore:resistor" /> + 2 <Item id="fabcore:capacitor" /> + <Item id="fabcore:ceramic_board" /> | 2 <Item id="fabcore:electronic_circuit" /> | 8 s | 128 FE/t |
| quartz + 2 titanium plates + <Item id="fabcore:transistor" /> + <Item id="fabcore:insulated_copper_wire" /> | 2 <Item id="fabcore:sensor" /> | 8 s | 128 FE/t |
| 4 titanium blades + titanium rod | 2 <Item id="fabcore:turbine_blade" /> | 8 s | 128 FE/t |
| 4 titanium plates + 2 <Item id="fabcore:motor" /> + 2 <Item id="fabcore:insulated_copper_wire" /> + <Item id="fabcore:gearbox" /> | 2 <Item id="fabcore:large_motor" /> | 8 s | 128 FE/t |
| 4 titanium plates + 2 <Item id="fabcore:pressure_valve" /> + 2 <Item id="fabcore:turbine_blade" /> + <Item id="fabcore:large_motor" /> | 2 <Item id="fabcore:large_pump" /> | 8 s | 128 FE/t |
| 4 titanium plates + <Item id="fabcore:electronic_circuit" /> + 2 <Item id="fabcore:copper_coil" /> + <Item id="fabcore:motor" /> | 2 <Item id="fabcore:advanced_motor" /> | 8 s | 128 FE/t |
| 4 titanium plates + <Item id="fabcore:electronic_circuit" /> + 2 <Item id="fabcore:gasket" /> + <Item id="fabcore:pump" /> + <Item id="fabcore:sensor" /> | 2 <Item id="fabcore:advanced_pump" /> | 8 s | 128 FE/t |
| 2 titanium rods + <Item id="fabcore:sensor" /> + 2 <Item id="fabcore:motor" /> + <Item id="fabcore:electronic_circuit" /> + 2 <Item id="fabcore:small_piston" /> + <Item id="fabcore:conveyor_module" /> | 2 <Item id="fabcore:robot_arm" /> | 8 s | 128 FE/t |
| 6 titanium plates + 2 <Item id="fabcore:small_heat_exchanger" /> + <Item id="fabcore:turbine_blade" /> | 2 <Item id="fabcore:medium_heat_exchanger" /> | 8 s | 128 FE/t |
| 4 <Item id="fabcore:carbon_composite" /> + 4 titanium rods | 4 <Item id="fabcore:lightweight_frame" /> | 12 s | 256 FE/t |
| 3 <Item id="fabcore:carbon_composite" /> + titanium rod | 2 <Item id="fabcore:rotor_blade" /> | 12 s | 256 FE/t |
| glass pane + 2 glowstone dusts + <Item id="fabcore:electronic_circuit" /> + 2 <Item id="fabcore:conductor" /> | 2 <Item id="fabcore:uv_emitter" /> | 12 s | 256 FE/t |
| 6 titanium plates + 2 <Item id="fabcore:medium_heat_exchanger" /> + <Item id="fabcore:lightweight_frame" /> | 2 <Item id="fabcore:large_heat_exchanger" /> | 12 s | 256 FE/t |
| 3 titanium plates + <Item id="fabcore:digital_circuit" /> + 2 <Item id="fabcore:advanced_motor" /> + <Item id="fabcore:lightweight_frame" /> + 2 <Item id="fabcore:insulated_copper_wire" /> | 2 <Item id="fabcore:large_advanced_motor" /> | 12 s | 256 FE/t |
| 3 titanium plates + <Item id="fabcore:digital_circuit" /> + 2 <Item id="fabcore:advanced_pump" /> + <Item id="fabcore:lightweight_frame" /> + 2 <Item id="fabcore:rotor_blade" /> | 2 <Item id="fabcore:large_advanced_pump" /> | 12 s | 256 FE/t |
| copper plate + tin nugget | 8 <Item id="fabcore:lead_frame" /> | 12 s | 256 FE/t |
| <Item id="fabcore:epoxy_board" /> + 2 <Item id="fabcore:logic_gates" /> + <Item id="fabcore:memory_chip" /> + 2 <Item id="fabcore:transistor" /> + 2 <Item id="fabcore:capacitor" /> | <Item id="fabcore:digital_circuit" /> | 20 s | 512 FE/t |
| <Item id="fabcore:epoxy_board" /> + 2 <Item id="fabcore:digital_circuit" /> + <Item id="fabcore:processing_unit" /> + 4 <Item id="fabcore:memory_chip" /> | <Item id="fabcore:advanced_digital_circuit" /> | 20 s | 512 FE/t |
| <Item id="fabcore:epoxy_board" /> + 2 <Item id="fabcore:quantum_chip" /> + <Item id="fabcore:processing_unit" /> + <Item id="fabcore:uv_emitter" /> + 2 <Item id="fabcore:advanced_digital_circuit" /> | <Item id="fabcore:quantum_circuit" /> | 20 s | 512 FE/t |
