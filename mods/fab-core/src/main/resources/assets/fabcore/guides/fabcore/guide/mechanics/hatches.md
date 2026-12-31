---
navigation:
  parent: mechanics.md
  title: Hatches
  icon: fabcore:fluid_input_hatch
  position: 3
since: "0.14.0"
since_sections:
  Auto IO: "0.16.3"
  The two bigger hatches: "0.31.0"
---

# Hatches

From stage 4 on, a machine also takes and gives through hatches. A hatch may replace any casing block of the machine,
as many as you like, of every kind. Every hatch fits every machine of stages 4 to 7: its material only shows how advanced
it is. In a machine with Refractory Bricks only the casing takes hatches, except in the Coking Oven and the Matte
Smelter. Each is crafted from a casing and a part:

| Hatch | Recipe | Holds |
|---|---|---|
| <ItemLink id="fabcore:item_input_hatch" /> | <ItemLink id="fabcore:steel_casing" /> + <ItemLink id="mekanism:basic_logistical_transporter" /> | 1 slot |
| <ItemLink id="fabcore:fluid_input_hatch" /> | <ItemLink id="fabcore:steel_casing" /> + <ItemLink id="mekanism:basic_mechanical_pipe" /> | 4,000 mB |
| <ItemLink id="fabcore:chemical_input_hatch" /> | <ItemLink id="fabcore:steel_casing" /> + <ItemLink id="mekanism:basic_pressurized_tube" /> | 4,000 mB |
| <ItemLink id="fabcore:heat_input_hatch" /> | <ItemLink id="fabcore:steel_casing" /> + <ItemLink id="mekanism:basic_thermodynamic_conductor" /> | Mekanism's default |
| <ItemLink id="fabcore:energy_input_hatch" /> | <ItemLink id="fabcore:steel_casing" /> + <ItemLink id="mekanism:basic_universal_cable" /> | 100,000 FE |
| <ItemLink id="fabcore:advanced_item_input_hatch" /> | <ItemLink id="fabcore:aluminium_casing" /> + <ItemLink id="mekanism:advanced_logistical_transporter" /> | 9 slots |
| <ItemLink id="fabcore:high_current_energy_input_hatch" /> | <ItemLink id="fabcore:titanium_casing" /> + <ItemLink id="mekanism:elite_universal_cable" /> | 50,000,000 FE |
| <ItemLink id="fabcore:crude_fluid_input_hatch" /> | <ItemLink id="fabcore:riveted_iron_casing" /> + <ItemLink id="minecraft:bucket" /> | 1,000 mB |
| <ItemLink id="fabcore:crude_chemical_input_hatch" /> | <ItemLink id="fabcore:riveted_iron_casing" /> + <ItemLink id="minecraft:glass" /> | 1,000 mB |

The plain hatches are of steel and need Mekanism. Before the first steel you move items into and out of the
controller by hand; water, Compressed Air and steam go through the crude hatches of riveted iron, which need no
steel. Chemical, heat and crude chemical hatches need Mekanism.

A modpack may add an ingredient to the bigger hatches; the recipe viewer shows it.

The hatches that connect a machine to Applied Energistics 2 are on the page [ME Hatches](me_hatches.md). The hatch that
makes a machine faster is on the page [Overclocking](overclocking.md).

## The two bigger hatches

- The <ItemLink id="fabcore:advanced_item_input_hatch" /> of stage 5 has nine slots, for machines with many ingredients
  such as the [Assembler](../machines/assembler.md). A pipe can fill all nine slots with one ingredient, so limit what it
  brings.
- The <ItemLink id="fabcore:high_current_energy_input_hatch" /> of stage 6 takes 5,000,000 FE per tick; the plain
  <ItemLink id="fabcore:energy_input_hatch" /> takes 10,000, less than the big machines of stage 7 draw. It fills its own store of
  50,000,000 FE first, so keep the plain hatch where 10,000 FE per tick are enough. One
  <ItemLink id="mekanism:ultimate_universal_cable" /> carries about 3,300,000 FE per tick: more needs a second cable.

Fluids, chemicals and heat have one hatch size. If one hatch is not enough, use several.

## Input or output

A crafted hatch is an input; its screen switches it to output and back, and so does a right-click with any wrench.
Its contents stay when it changes direction. The coloured ring shows the type, the arrows the
direction: pointing in for an input, out for an output.

A hatch may belong to two machines that share a wall; it is then an input or an output for both.

## What the machine does with them

A machine puts its products into its hatches first and keeps them in its own slots only while the hatches are full; it
moves them over as soon as there is room again. It takes the energy of its energy hatches into its own storage, which its
screen shows. If the items for a recipe are there but the energy is not, the machine shows Waiting: Not enough energy.

## Auto IO

A hatch moves its contents to and from the blocks next to it by itself, once a second: an input hatch pulls from
them, an output hatch pushes into them. This works for items, fluids, chemicals, energy and heat, so two machines can
pass steam on when an output hatch of one touches an input hatch of the other, without a pipe (before steel, a
crude chemical output hatch next to a crude chemical input hatch). The **Auto IO** tab of
the hatch's screen shows its six sides as seen from where you stood when you placed it; click a side to switch it on
or off, or use All on and All off. An active side shows the hatch's own port and arrows. Sides that touch the machine
the hatch belongs to are locked: they never move anything. The AE2 hatches have no auto IO.

Auto IO works once a second, so a crude hatch of 1,000 mB passes at most about 50 mB per tick. If a machine needs more,
give it a second hatch.
