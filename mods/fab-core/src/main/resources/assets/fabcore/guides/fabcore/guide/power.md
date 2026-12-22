---
navigation:
  parent: index.md
  title: Power
  icon: mekanismdieselgenerators:cylinder_block
  position: 9
---

# Power

The power of the pack grows in three steps. The first electricity comes from steam, with the
[Jumbo Dynamo](machines/jumbo_dynamo.md) of stage 4. From stage 5 to stage 7 it comes from the engines of
**Mekanism Diesel Generators**, burning fuel that you pump and refine yourself. In the endgame the reactors of
**Mekanism Generators** take over. Mekanism Universal Cables carry the power to the
<ItemLink id="fabcore:energy_input_hatch" /> of each machine.

The Engine Room Handbook of Mekanism Diesel Generators explains every engine, port and machine in detail. The chapter
Power of the quest book follows this page.

Mekanism Diesel Generators builds everything from steel. In this pack the bigger machines take the components of their
stage:

| Block | Machines | Takes in this pack |
|---|---|---|
| <ItemLink id="mekanismdieselgenerators:turbo_casing" /> | V16, gas turbine, Wärtsilä, marine two-stroke | <ItemLink id="fabcore:turbine_blade" />s (stage 6) |
| <ItemLink id="mekanismdieselgenerators:controller_process" /> | the units of the oil refinery line | an <ItemLink id="fabcore:electronic_circuit" /> (stage 6) |
| <ItemLink id="mekanismdieselgenerators:air_compressor" /> | starts the Wärtsilä and the marine two-stroke | <ItemLink id="fabcore:lightweight_frame" />s (stage 7) |
| <ItemLink id="mekanismgenerators:fission_reactor_casing" /> | Fission Reactor | <ItemLink id="fabcore:titanium_casing" /> |
| <ItemLink id="mekanismgenerators:fusion_reactor_controller" /> | Fusion Reactor | <ItemLink id="fabcore:quantum_circuit" />s |

| Stage | Power source | FE/t at full load | Fuel at full load |
|---|---|---|---|
| 1 to 3 | none: charcoal, coal and Create rotation | – | – |
| 4 | [Jumbo Dynamo](machines/jumbo_dynamo.md) | 1,024 | 40 mB/t steam: one coal lasts 20 s |
| 5 | Inline-6 diesel genset | 8,192 | 4.0 mB/t diesel |
| 6 | V8 diesel genset | 16,384 | 7.2 mB/t diesel |
| 6 | V12 two-stroke genset | 32,768 | 12.8 mB/t diesel, from the oil refinery line |
| 6 (optional) | Gas turbine | 131,072 | 74 mB/t kerosene, or methane |
| 7 | V16 two-stroke genset | 65,536 | 24 mB/t diesel |
| 7 | Wärtsilä 18V50DF | 524,288 | methane or heavy fuel oil |
| 7 (optional) | Marine two-stroke | 262,144 | heavy fuel oil |
| Endgame | Fission Reactor and Industrial Turbine | far more | uranium |
| Endgame | Fusion Reactor | the most | deuterium and tritium |

An engine burns fuel for the power the cable takes, but never less than 15 % of its full-load use, even at idle.

## Stage 4: electricity from steam

The [Boiler](machines/boiler.md) makes steam and the [Jumbo Dynamo](machines/jumbo_dynamo.md) turns it into power and back
into water, which returns to the Boiler. A Boiler with 2 middle layers runs one Jumbo Dynamo at full load; the largest one,
with 4, runs two: 2,048 FE/t.

Mekanism can make the same steam from electricity: a <ItemLink id="mekanism:resistive_heater" /> on a Thermoelectric Boiler.
That takes more power than the Jumbo Dynamo gives back, so use it for the steam machines and not to make power.

## Stage 5: the first diesel

1. **Start-up power.** The refinery needs power before there is any diesel. It comes
   from the Jumbo Dynamos of stage 4. <ItemLink id="mekanismgenerators:heat_generator" />s, which burn charcoal or
   coal, and <ItemLink id="mekanismdieselgenerators:small_generator_1" />s, which turn Create rotation into power
   (16k SU give 200 FE/t), can help. Collect it in a <ItemLink id="mekanism:basic_energy_cube" />.
2. **Crude oil.** The <ItemLink id="mekanismdieselgenerators:oil_pumpjack" /> pumps crude oil with 400 FE/t. Oil lies
   where it does in the real world: everywhere under deserts, in fields under badlands, seas, swamps, plains,
   savannas, tundra and taiga, never under mountains. A pumpjack gives 150 mB per second at a full deposit.
3. **Diesel.** The <ItemLink id="mekanismdieselgenerators:refinery" /> splits 250 mB of crude oil per second into
   diesel, gasoline, kerosene and heavy fuel oil, so two pumpjacks feed one refinery. It draws 5,000 FE/t, but
   with 8 Mekanism <ItemLink id="mekanism:upgrade_energy" />s only a tenth of that: then two Jumbo Dynamos run it with both
   pumpjacks. Without the upgrades, let the Energy Cube fill and run the refinery in bursts. Each product leaves through its own port; keep each on its own pipe.
4. **The Inline-6.** The Inline-6 diesel genset is the power plant of stage 5. Craft its construction blocks
   (<ItemLink id="mekanismdieselgenerators:cylinder_block" />, engine casings, generator windings, a radiator core,
   ports and a control panel), place them in its pattern and right-click one with the
   <ItemLink id="mekanismdieselgenerators:genset_wrench" />. The
   <ItemLink id="mekanismdieselgenerators:machine_blueprint" /> shows the pattern and builds it from your inventory.
5. **Make the chain pay.** Once the engine runs, it powers its own pumpjacks and refinery. Keep the
   Energy Upgrades in the refinery: without them the chain burns more diesel than it makes. Gasoline, kerosene and heavy fuel oil pile up; the later engines burn them.
6. **Oil.** Engines use oil while they run. Without oil, or above 100 °C, a part breaks and the engine stops until it
   gets a new one. Top it up with <ItemLink id="mekanismdieselgenerators:engine_oil" /> cans, or blend engine oil
   from heavy fuel oil in the <ItemLink id="mekanismdieselgenerators:oil_blender" />.

Engine rooms are loud: <ItemLink id="mekanismdieselgenerators:ear_defenders" /> make the engines and the machines of
Fab Core about 14 dB quieter.

## Stage 6: bigger engines

The titanium machines draw far more power. The **V8** and the **V12 two-stroke** are built from the same
construction blocks as the Inline-6, only more of them. More engines need more diesel: that is what the oil refinery
line is for.

The **gas turbine** with its heat recovery boiler is optional. It burns kerosene, or methane from the **anaerobic
digester**, which digests compostable items such as crop harvests with water and 40 FE/t.

## Stage 6: the oil refinery line

The <ItemLink id="mekanismdieselgenerators:refinery" /> of stage 5 is a refinery of one block. The real oil refinery
is a line of fifteen process units. Each is a multiblock built from construction blocks like the engines, with a
control panel as its controller: the <ItemLink id="mekanismdieselgenerators:controller_process" /> for the process
units, the <ItemLink id="mekanismdieselgenerators:controller_utilities" /> for pumps, the compressor, the flare and the
air cooler, the <ItemLink id="mekanismdieselgenerators:controller_storage" /> for the storage tank. Units with a moving
part are turned by a Create shaft on their drive end (the three-phase motors of Mekanism Diesel Generators turn power
into rotation); the others take energy in a port. EMI shows the recipe of each unit.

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

From the Hydrotreater on, the diesel of the big engines comes from this line.

## Stage 7: the power plant

The chip production runs many machines at once. The **V16 two-stroke** (7 × 7 × 15 blocks, with a turbocharger) is
the largest diesel genset; it burns the clean diesel of the Hydrotreater. The **Wärtsilä 18V50DF** is a power plant on its own: it starts on compressed air from the
<ItemLink id="mekanismdieselgenerators:air_compressor" /> (2,000 mB per start), runs on diesel for a minute and then
on methane or the gas of the refinery line, or on heavy fuel oil. Its oil goes round an outside loop through a lube oil separator, and it needs
cooling water. The **marine two-stroke** burns heavy fuel oil and is optional.

## Endgame: Mekanism Generators

After stage 7 the engines give way to the reactors of Mekanism Generators:

- The **Fission Reactor** (<ItemLink id="mekanismgenerators:fission_reactor_casing" />) burns fissile fuel made from
  uranium and heats its coolant: water into steam, or sodium for a Thermoelectric Boiler. A reactor that overheats
  melts down.
- The **Industrial Turbine** (<ItemLink id="mekanismgenerators:turbine_rotor" />) turns the steam into power.
- The **Fusion Reactor** (<ItemLink id="mekanismgenerators:fusion_reactor_controller" />) fuses deuterium and
  tritium, ignited by a Mekanism laser. It is the end of the line.

The small generators of Mekanism Generators (solar, wind, heat, bio, gas-burning) are fine for start-up power and
outposts, but never the main power of a base.
