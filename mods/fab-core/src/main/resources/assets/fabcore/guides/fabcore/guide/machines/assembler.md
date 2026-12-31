---
navigation:
  parent: machine_groups/shaping.md
  title: Assembler
  icon: fabcore:assembler
  position: 8
item_ids:
  - fabcore:assembler
since: "0.24.0"
---

# Assembler

The Assembler puts components together: everything from a Conductor to the Quantum Circuit. It makes twice as much as the hand recipe of most parts; the Pump, the Conveyor Module, the Analog Circuit, the Electronic Circuit and the UV Emitter come out one at a time. The three digital circuits come only from it. It does the work of a bench full of people, which is convenient, as there is one of you.

## How it works

An assembly cell is a production line in a box. Parts arrive in trays or on a belt, robot arms pick them up, turn them and place them, and screwdrivers, presses and soldering heads join them. Because the arms always grip the same way, they waste nothing and never get tired, so a factory gets more good parts out of the same material than a worker at a bench.

The Assembler runs on FE. Put the ingredients of a component in its input slots, in any order: it finds the recipe by itself. Its arms swing over the belt while it works.

## Crafting

<RecipeFor id="assembler" />

## Building it

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/assembler_structure.snbt" />
</GameScene>

The Assembler is 5 × 4 × 4 blocks (width × height × depth):

- a cabin of <ItemLink id="fabcore:steel_casing" />
- windows of <ItemLink id="minecraft:glass" /> in the front, both sides and the roof
- the robot arm of <ItemLink id="create:industrial_iron_block" /> inside

The picture shows every block. Where it shows none, and in the hidden inside, any block may stand, also air.
Iron Blocks do instead of the Industrial Iron.
Any Steel Casing may be a hatch. The [Machine Projector](../mechanics/multiblocks.md) shows the machine in the world.

Place the controller, <ItemLink id="fabcore:assembler" />, in the middle of the front bottom row. It forms by itself.

## Formed

<GameScene zoom="1.8" interactive={true}>
  <ImportStructure src="scenes/assembler_formed.snbt" />
  <Entity id="minecraft:marker" x="0" y="0" z="0" />
  <Entity id="minecraft:marker" x="5" y="4" z="4" />
</GameScene>

Formed, the machine keeps its blocks. The casing blocks of each kind join into one frame: the bevelled edge stays only around the outside, and each block keeps its own pattern. The controller in front shows which machine it is.

## Inputs and outputs

- 6 input slots
- 1 output slot
- FE storage of 327 680 FE

## Recipes

| Input | Output | Time | Power |
|---|---|---|---|
| 4 copper wires + tin nugget | 4 <ItemLink id="fabcore:conductor" /> | 5 s | 64 FE/t |
| <ItemLink id="fabcore:carbon_black" /> + <ItemLink id="fabcore:fire_clay" /> + 2 <ItemLink id="fabcore:conductor" /> | 2 <ItemLink id="fabcore:resistor" /> | 5 s | 64 FE/t |
| aluminium plate + <ItemLink id="minecraft:paper" /> + 3 <ItemLink id="fabcore:conductor" /> | 2 <ItemLink id="fabcore:capacitor" /> | 5 s | 64 FE/t |
| 5 <ItemLink id="fabcore:conductor" /> + glass pane + 2 steel rods + redstone dust | 2 <ItemLink id="fabcore:vacuum_tube" /> | 5 s | 64 FE/t |
| 4 <ItemLink id="fabcore:resistor" /> + 2 <ItemLink id="fabcore:vacuum_tube" /> + 2 <ItemLink id="fabcore:capacitor" /> + <ItemLink id="fabcore:phenolic_board" /> | <ItemLink id="fabcore:analog_circuit" /> | 5 s | 64 FE/t |
| 8 copper wires + iron rod | 2 <ItemLink id="fabcore:copper_coil" /> | 5 s | 64 FE/t |
| steel rod + 4 redstone dusts | 2 <ItemLink id="fabcore:magnetic_steel_rod" /> | 5 s | 64 FE/t |
| 4 steel plates + <ItemLink id="fabcore:insulated_copper_wire" /> + 2 <ItemLink id="fabcore:copper_coil" /> + <ItemLink id="fabcore:magnetic_steel_rod" /> + <ItemLink id="fabcore:gearbox" /> | 2 <ItemLink id="fabcore:motor" /> | 5 s | 64 FE/t |
| 4 aluminium plates + <ItemLink id="fabcore:pressure_valve" /> + 2 <ItemLink id="fabcore:gasket" /> + aluminium blade + <ItemLink id="fabcore:motor" /> | <ItemLink id="fabcore:pump" /> | 5 s | 64 FE/t |
| 6 <ItemLink id="fabcore:vulcanized_rubber" /> + 2 <ItemLink id="fabcore:motor" /> + <ItemLink id="fabcore:insulated_copper_wire" /> | <ItemLink id="fabcore:conveyor_module" /> | 5 s | 64 FE/t |
| 3 <ItemLink id="fabcore:conductor" /> + 2 <ItemLink id="fabcore:n_doped_plate" /> + <ItemLink id="fabcore:p_doped_plate" /> | 4 <ItemLink id="fabcore:transistor" /> | 8 s | 1024 FE/t |
| 4 <ItemLink id="fabcore:transistor" /> + 2 <ItemLink id="fabcore:analog_circuit" /> + 2 <ItemLink id="fabcore:capacitor" /> + <ItemLink id="fabcore:ceramic_board" /> | <ItemLink id="fabcore:electronic_circuit" /> | 8 s | 1024 FE/t |
| 4 titanium plates + quartz + <ItemLink id="fabcore:transistor" /> + <ItemLink id="fabcore:analog_circuit" /> + <ItemLink id="fabcore:insulated_copper_wire" /> | 2 <ItemLink id="fabcore:sensor" /> | 8 s | 1024 FE/t |
| 4 titanium blades + titanium rod | 2 <ItemLink id="fabcore:turbine_blade" /> | 8 s | 1024 FE/t |
| 4 titanium plates + 2 <ItemLink id="fabcore:motor" /> + 2 <ItemLink id="fabcore:insulated_copper_wire" /> + <ItemLink id="fabcore:gearbox" /> | 2 <ItemLink id="fabcore:large_motor" /> | 8 s | 1024 FE/t |
| 4 titanium plates + 2 <ItemLink id="fabcore:pressure_valve" /> + 2 <ItemLink id="fabcore:turbine_blade" /> + <ItemLink id="fabcore:large_motor" /> | 2 <ItemLink id="fabcore:large_pump" /> | 8 s | 1024 FE/t |
| 4 titanium plates + <ItemLink id="fabcore:electronic_circuit" /> + 2 <ItemLink id="fabcore:copper_coil" /> + <ItemLink id="fabcore:motor" /> | 2 <ItemLink id="fabcore:advanced_motor" /> | 8 s | 1024 FE/t |
| 4 titanium plates + <ItemLink id="fabcore:electronic_circuit" /> + 2 <ItemLink id="fabcore:gasket" /> + <ItemLink id="fabcore:pump" /> + <ItemLink id="fabcore:sensor" /> | 2 <ItemLink id="fabcore:advanced_pump" /> | 8 s | 1024 FE/t |
| 2 titanium gears + <ItemLink id="fabcore:sensor" /> + 2 <ItemLink id="fabcore:motor" /> + <ItemLink id="fabcore:electronic_circuit" /> + 2 <ItemLink id="fabcore:small_piston" /> + <ItemLink id="fabcore:conveyor_module" /> | 2 <ItemLink id="fabcore:robot_arm" /> | 8 s | 1024 FE/t |
| 6 titanium plates + 2 <ItemLink id="fabcore:small_heat_exchanger" /> + <ItemLink id="fabcore:turbine_blade" /> | 2 <ItemLink id="fabcore:medium_heat_exchanger" /> | 8 s | 1024 FE/t |
| 4 <ItemLink id="fabcore:carbon_composite" /> + 4 titanium rods | 4 <ItemLink id="fabcore:lightweight_frame" /> | 12 s | 8192 FE/t |
| 3 <ItemLink id="fabcore:carbon_composite" /> + titanium rod | 2 <ItemLink id="fabcore:rotor_blade" /> | 12 s | 8192 FE/t |
| glass pane + 2 glowstone dusts + <ItemLink id="fabcore:electronic_circuit" /> + 2 <ItemLink id="fabcore:conductor" /> | <ItemLink id="fabcore:uv_emitter" /> | 12 s | 8192 FE/t |
| 6 titanium plates + 2 <ItemLink id="fabcore:medium_heat_exchanger" /> + <ItemLink id="fabcore:lightweight_frame" /> | 2 <ItemLink id="fabcore:large_heat_exchanger" /> | 12 s | 8192 FE/t |
| 3 titanium plates + <ItemLink id="fabcore:digital_circuit" /> + 2 <ItemLink id="fabcore:advanced_motor" /> + <ItemLink id="fabcore:lightweight_frame" /> + 2 <ItemLink id="fabcore:insulated_copper_wire" /> | 2 <ItemLink id="fabcore:large_advanced_motor" /> | 12 s | 8192 FE/t |
| 3 titanium plates + <ItemLink id="fabcore:digital_circuit" /> + 2 <ItemLink id="fabcore:advanced_pump" /> + <ItemLink id="fabcore:lightweight_frame" /> + 2 <ItemLink id="fabcore:rotor_blade" /> | 2 <ItemLink id="fabcore:large_advanced_pump" /> | 12 s | 8192 FE/t |
| 2 copper plates + tin nugget | 8 <ItemLink id="fabcore:lead_frame" /> | 12 s | 8192 FE/t |
| <ItemLink id="fabcore:epoxy_board" /> + 2 <ItemLink id="fabcore:logic_gates" /> + <ItemLink id="fabcore:memory_chip" /> + 2 <ItemLink id="fabcore:transistor" /> + 2 <ItemLink id="fabcore:capacitor" /> + <ItemLink id="fabcore:electronic_circuit" /> | <ItemLink id="fabcore:digital_circuit" /> | 20 s | 16384 FE/t |
| <ItemLink id="fabcore:epoxy_board" /> + 2 <ItemLink id="fabcore:digital_circuit" /> + <ItemLink id="fabcore:processing_unit" /> + 4 <ItemLink id="fabcore:memory_chip" /> | <ItemLink id="fabcore:advanced_digital_circuit" /> | 20 s | 16384 FE/t |
| <ItemLink id="fabcore:epoxy_board" /> + 2 <ItemLink id="fabcore:quantum_chip" /> + <ItemLink id="fabcore:processing_unit" /> + <ItemLink id="fabcore:uv_emitter" /> + 2 <ItemLink id="fabcore:advanced_digital_circuit" /> | <ItemLink id="fabcore:quantum_circuit" /> | 20 s | 16384 FE/t |
