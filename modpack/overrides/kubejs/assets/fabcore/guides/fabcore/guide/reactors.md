---
navigation:
  title: Reactors
  icon: mekanismgenerators:fission_reactor_casing
  position: 15
---

# Reactors

After stage 7 the reactors of Mekanism Generators take over from the engines of the page [Power](power.md). The order is
Fission Reactor, Industrial Turbine, Fusion Reactor: the first makes the steam and the polonium, the second turns the
steam into power, the third needs both.

## What they give

| Source | FE/t | Steam |
|---|---|---|
| Fission Reactor, each mB/t of fuel | 80,000 through a full turbine | 20,000 mB/t |
| Fusion Reactor without water, each step of the injection rate | 200,000 | none |
| Fusion Reactor with water, each step of the injection rate | 50,000, and 600,000 through a full turbine | 150,000 mB/t |

A Fission Reactor needs about 6.6 mB/t of fuel to match a Wärtsilä 18V50DF. The injection rate of the Fusion Reactor is
an even number from 2 to 98.

## Fission Reactor

The smallest one is 3 × 4 × 3 blocks. Its edges are <ItemLink id="mekanismgenerators:fission_reactor_casing" />; its faces
may be Reactor Glass or ports. Inside stand columns of <ItemLink id="mekanismgenerators:fission_fuel_assembly" />, each with
a <ItemLink id="mekanismgenerators:control_rod_assembly" /> on top. Every assembly lets it burn 1 mB/t more.

It takes at least four of <ItemLink id="mekanismgenerators:fission_reactor_port" />: fuel and water in, steam and nuclear
waste out. A reactor without water or with a full steam tank overheats and melts down, and one with a full
waste tank leaks radiation. Start at a low burn rate and raise it only while the temperature stays low.

## Fissile fuel

1. The [Leaching Plant](machines/leaching_plant.md) makes <ItemLink id="mekanism:yellow_cake_uranium" /> from raw uranium.
2. A <ItemLink id="mekanism:chemical_oxidizer" /> turns one into 250 mB of uranium oxide.
3. The [Chemical Reactor](machines/chemical_reactor.md) makes hydrofluoric acid from fluorite.
4. A <ItemLink id="mekanism:chemical_infuser" /> joins 250 mB of each to 500 mB of uranium hexafluoride.
5. An <ItemLink id="mekanism:isotopic_centrifuge" /> makes 500 mB of fissile fuel from it.

So one yellowcake gives 500 mB of fuel, or 40 million FE through a full turbine.

## Industrial Turbine

The turbine has an odd, square floor from 5 × 5 to 17 × 17 and is up to 18 blocks high. From the bottom up:

- The shaft of <ItemLink id="mekanismgenerators:turbine_rotor" />s stands in the middle, with two
  <ItemLink id="mekanismgenerators:turbine_blade" />s on each rotor.
- The <ItemLink id="mekanismgenerators:rotational_complex" /> sits on top of the shaft. <ItemLink id="mekanism:pressure_disperser" />s
  fill the rest of its layer.
- <ItemLink id="mekanismgenerators:electromagnetic_coil" />s above it touch the complex or each other, one for every four blades.
  <ItemLink id="mekanismgenerators:saturating_condenser" />s beside them turn the steam back into water.
- <ItemLink id="mekanismgenerators:turbine_vent" />s go into the walls from the layer of the complex upwards, and into the roof.
- <ItemLink id="mekanismgenerators:turbine_valve" />s take steam in and give power and water out.

A mB of steam gives 4 FE with 28 blades and 7 coils, and less with fewer blades: 2 FE with 14. The shaft for 28 blades is
14 rotors high and needs a floor of at least 9 × 9. A vent passes 32,000 mB/t, a condenser 64,000 mB/t.

The Boiler of stage 4 is too small for it: its 80 mB/t give 320 FE/t here and 2,048 FE/t in two
[Jumbo Dynamos](machines/jumbo_dynamo.md).

### Before the reactor: waste heat

The gas turbine of the page [Power](power.md) makes steam from its waste heat when water flows into its cold port: about
1,970 mB/t at full load. A full Industrial Turbine makes about 7,900 FE/t of it, 6 % more power from the same fuel. Lead the
water from the condensers back into the cold port.

## Polonium from nuclear waste

The reactor makes as much nuclear waste as it burns fuel. A <ItemLink id="mekanism:solar_neutron_activator" /> under the open
sky turns 10 mB of it into 1 mB of polonium, and a <ItemLink id="mekanism:pressurized_reaction_chamber" /> makes a
<ItemLink id="mekanism:pellet_polonium" /> from 1,000 mB of polonium, fluorite dust and water. One pellet takes the waste
of 20 yellowcakes.

Waste is radioactive: a tank or pipe that breaks contaminates the place. A
<ItemLink id="mekanism:radioactive_waste_barrel" /> stores what you do not use and lets it decay slowly.

## Fusion Reactor

Each <ItemLink id="mekanismgenerators:fusion_reactor_frame" /> takes one polonium pellet. The
<ItemLink id="mekanismgenerators:fusion_reactor_controller" /> takes two <ItemLink id="fabcore:quantum_circuit" />s in this pack.

- **Deuterium:** an <ItemLink id="mekanism:electric_pump" /> with a <ItemLink id="mekanism:upgrade_filter" /> draws heavy water
  from water, and an <ItemLink id="mekanism:electrolytic_separator" /> splits it.
- **Tritium:** a Thermal Evaporation Plant thickens brine to lithium, a <ItemLink id="mekanism:rotary_condensentrator" />
  makes a gas of it, and a Solar Neutron Activator turns the gas into tritium.
- **Ignition:** fill a <ItemLink id="mekanismgenerators:hohlraum" /> with D-T fuel, which a Chemical Infuser mixes from both
  gases, and put it into the controller. Then a laser must hit the
  <ItemLink id="mekanismgenerators:laser_focus_matrix" /> with about 400 million FE at once. A
  <ItemLink id="mekanism:laser_amplifier" /> collects the shots of the lasers until there is enough.
