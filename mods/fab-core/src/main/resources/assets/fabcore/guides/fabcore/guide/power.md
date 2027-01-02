---
navigation:
  title: Power
  icon: mekanismdieselgenerators:cylinder_block
  position: 2
since: "0.27.0"
since_sections:
  Electricity from steam: "0.28.0"
  How much power the machines need: "0.31.0"
  Components in the power machines: "0.27.0"
---

# Power

On board, power came out of the wall. Here there are three ways to make electricity (FE): from steam, with engines that burn fuel you pump and refine yourself, and
with reactors. Mekanism Universal Cables carry the power to the <ItemLink id="fabcore:energy_input_hatch" /> of each
machine, and a <ItemLink id="mekanism:basic_energy_cube" /> stores it.

The engines belong to **Mekanism Diesel Generators**; its Engine Room Handbook explains every engine, port and machine in
detail. The reactors belong to **Mekanism Generators**.

## Which source gives how much?

| Power source | FE/t at full load | Fuel at full load | Stage |
|---|---|---|---|
| [Jumbo Dynamo](machines/jumbo_dynamo.md) | 1,024 | 40 mB/t steam: one coal lasts 20 s | 4 |
| Inline-6 diesel genset | 8,192 | 4.0 mB/t diesel | 5 |
| V8 diesel genset | 16,384 | 7.2 mB/t diesel | 6 |
| V12 two-stroke genset | 32,768 | 12.8 mB/t diesel | 6 |
| V16 two-stroke genset | 65,536 | 24 mB/t diesel | 7 |
| Gas turbine | 131,072 | 74 mB/t kerosene, or methane | 6 |
| Marine two-stroke | 262,144 | heavy fuel oil | 7 |
| Wärtsilä 18V50DF | 524,288 | methane or heavy fuel oil | 7 |
| Fission Reactor and Industrial Turbine | far more | uranium | after 7 |
| Fusion Reactor | the most | deuterium and tritium | after 7 |

The small generators of Mekanism Generators (solar, wind, heat, bio, gas-burning) are fine for start-up power and
outposts, but never the main power of a base.

## How much power the machines need

The machines take more power with every stage. A recipe that needs materials of a later stage takes the power of that
stage, even in an older machine.

| Stage | One machine | One machine of each kind | Power it with |
|---|---|---|---|
| 5 | 64 to 512 FE/t | about 1,200 FE/t | Jumbo Dynamos, then the Inline-6 |
| 6 | 512 to 8,192 FE/t | about 36,000 FE/t | V8 for the titanium line, V12 for more |
| 7 | 3,072 to 65,536 FE/t | about 200,000 FE/t | V16, gas turbine, marine two-stroke |

With too little power a machine works more slowly, but it loses nothing and finishes. So a machine of the next stage
already runs on the generators you have.

A <ItemLink id="mekanism:basic_universal_cable" /> carries 3,200 FE per tick, an
<ItemLink id="mekanism:advanced_universal_cable" /> 51,200. The plain energy hatch takes 10,000 FE per tick; the machines
of stage 7 want the [High-Current Energy Hatch](mechanics/hatches.md). An [overclocked](mechanics/overclocking.md) machine
takes up to 81 times its normal power.

## Electricity from steam

The [Boiler](machines/boiler.md) makes steam and the [Jumbo Dynamo](machines/jumbo_dynamo.md) turns it into power and back
into water, which returns to the Boiler. A Boiler with 2 middle layers runs one Jumbo Dynamo at full load; the largest one,
with 4, runs two: 2,048 FE/t.

Mekanism can make the same steam from electricity: a <ItemLink id="mekanism:resistive_heater" /> on a Thermoelectric Boiler.
That takes more power than the Jumbo Dynamo gives back, so use it for the steam machines and not to make power.

## Diesel from crude oil

The <ItemLink id="mekanismdieselgenerators:oil_pumpjack" /> pumps crude oil with 400 FE/t. Oil lies
where it did at home: everywhere under deserts, in fields under badlands, seas, swamps, plains,
savannas, tundra and taiga, never under mountains. A pumpjack gives 150 mB per second at a full deposit.

The <ItemLink id="mekanismdieselgenerators:refinery" /> splits 250 mB of crude oil per second into
diesel, gasoline, kerosene and heavy fuel oil, so two pumpjacks feed one refinery. It draws 5,000 FE/t, but
with 8 Mekanism <ItemLink id="mekanism:upgrade_energy" />s only a tenth of that: then two Jumbo Dynamos run it with both
pumpjacks. Without the upgrades, let the Energy Cube fill and run the refinery in bursts. Each product leaves through its own port; keep each on its own pipe.

### Starting the refinery

The refinery needs power before there is any diesel. It comes
from Jumbo Dynamos. <ItemLink id="mekanismgenerators:heat_generator" />s, which burn charcoal or
coal, and <ItemLink id="mekanismdieselgenerators:small_generator_1" />s, which turn Create rotation into power
(16k SU give 200 FE/t), can help. Collect it in a <ItemLink id="mekanism:basic_energy_cube" />.

### Making more than it burns

Once the engine runs, it powers its own pumpjacks and refinery. Keep the
Energy Upgrades in the refinery: without them the chain burns more diesel than it makes. Gasoline, kerosene and heavy fuel oil pile up; the later engines burn them.

## Building an engine

Every engine is a multiblock. Craft its construction blocks
(<ItemLink id="mekanismdieselgenerators:cylinder_block" />, engine casings, generator windings, a radiator core,
ports and a control panel), place them in its pattern and right-click one with the
<ItemLink id="mekanismdieselgenerators:genset_wrench" />. The
<ItemLink id="mekanismdieselgenerators:machine_blueprint" /> shows the pattern and builds it from your inventory.

Bigger engines are built from the same construction blocks, only more of them.

## Running an engine

- **Load:** an engine burns fuel for the power the cable takes, but never less than 15 % of its full-load use, even at
  idle.
- **Oil:** Engines use oil while they run. Without oil, or above 100 °C, a part breaks and the engine stops until it
  gets a new one. Top it up with <ItemLink id="mekanismdieselgenerators:engine_oil" /> cans, or blend engine oil
  from heavy fuel oil in the <ItemLink id="mekanismdieselgenerators:oil_blender" />.
- **Starting air:** the Wärtsilä and the marine two-stroke start on compressed air from the
  <ItemLink id="mekanismdieselgenerators:air_compressor" /> (2,000 mB per start of the Wärtsilä).
- **Noise:** <ItemLink id="mekanismdieselgenerators:ear_defenders" /> make the engines and the machines of Fab Core about
  14 dB quieter.

## The special engines

- The **V16 two-stroke** (7 × 7 × 15 blocks, with a turbocharger) is the largest diesel genset.
- The **gas turbine** with its heat recovery boiler burns kerosene, or methane from the **anaerobic digester**, which
  digests compostable items such as crop harvests with water and 40 FE/t.
- The **Wärtsilä 18V50DF** is a power plant on its own. It runs on diesel for a minute and then on methane or the gas of
  the refinery line, or on heavy fuel oil. Its oil goes round an outside loop through a lube oil separator, and it needs
  cooling water.
- The **marine two-stroke** burns heavy fuel oil.

## The oil refinery line

The <ItemLink id="mekanismdieselgenerators:refinery" /> is a refinery of one block. A full oil refinery
is a line of fifteen process units. Each is a multiblock built from construction blocks like the engines, with a
control panel as its controller: the <ItemLink id="mekanismdieselgenerators:controller_process" /> for the process
units, the <ItemLink id="mekanismdieselgenerators:controller_utilities" /> for pumps, the compressor, the flare and the
air cooler, the <ItemLink id="mekanismdieselgenerators:controller_storage" /> for the storage tank. Units with a moving
part are turned by a Create shaft on their drive end (the three-phase motors of Mekanism Diesel Generators turn power
into rotation); the others take energy in a port. JEI or EMI shows the recipe of each unit.

| Unit | In | Out |
|---|---|---|
| Desalter (centrifugal separator, shaft from below) | crude oil | desalted crude, a little sludge |
| Crude Furnace | desalted crude, fuel gas | hot crude |
| Distillation Column (5 × 24 × 5, energy) | hot crude | gas, naphtha, kerosene, diesel, gas oil, heavy fuel, residue |
| Vacuum Column (energy), drawn by the Vacuum Pump | residue | gas oil, vacuum gas oil, heavy fuel, vacuum residue |
| Delayed Coker (two shafts on top) | residue, sludge | gas oil, <ItemLink id="mekanismdieselgenerators:petroleum_coke" /> |
| Catalytic Cracker (air blower on a shaft) | vacuum gas oil | gasoline, gas |
| Catalytic Reformer (energy) | naphtha | reformate, hydrogen |
| Blending Unit (small motor on top) | reformate, naphtha | gasoline |
| Recycle Compressor (large motor) | hydrogen | compressed hydrogen |
| Hydrotreater (energy) | gas oil, compressed hydrogen | clean diesel, sour gas |
| Claus Unit | sour gas | <ItemLink id="mekanismdieselgenerators:sulfur" />, tail gas |
| Flare | gases you do not use | – |
| Air Cooler | hot water | cold water |
| Storage Tank (7 × 5 × 7) | 256 buckets of any fluid | the same |

The clean diesel of the Hydrotreater feeds the big engines.

## Reactors

- The **Fission Reactor** (<ItemLink id="mekanismgenerators:fission_reactor_casing" />) burns fissile fuel made from
  uranium and heats its coolant: water into steam, or sodium for a Thermoelectric Boiler. A reactor that overheats
  melts down.
- The **Industrial Turbine** (<ItemLink id="mekanismgenerators:turbine_rotor" />) turns the steam into power.
- The **Fusion Reactor** (<ItemLink id="mekanismgenerators:fusion_reactor_controller" />) fuses deuterium and
  tritium, ignited by a Mekanism laser.

## Components in the power machines

In this pack the bigger machines take components of Fab Core:

| Block | Machines | Takes in this pack |
|---|---|---|
| <ItemLink id="mekanismdieselgenerators:turbo_casing" /> | V16, gas turbine, Wärtsilä, marine two-stroke | <ItemLink id="fabcore:turbine_blade" />s (stage 6) |
| <ItemLink id="mekanismdieselgenerators:controller_process" /> | the units of the oil refinery line | an <ItemLink id="fabcore:electronic_circuit" /> (stage 6) |
| <ItemLink id="mekanismdieselgenerators:air_compressor" /> | starts the Wärtsilä and the marine two-stroke | <ItemLink id="fabcore:lightweight_frame" />s (stage 7) |
| <ItemLink id="mekanismgenerators:fission_reactor_casing" /> | Fission Reactor | <ItemLink id="fabcore:titanium_casing" /> |
| <ItemLink id="mekanismgenerators:fusion_reactor_controller" /> | Fusion Reactor | <ItemLink id="fabcore:quantum_circuit" />s |
