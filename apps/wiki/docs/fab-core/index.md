---
title: Fab Core
sidebar_label: Overview
sidebar_position: 0
---
Fab Core adds the multiblock machines of an ore and metal production chain. The chain has seven stages. It starts with
wooden and stone machines that you drive by hand, with charcoal or with Create rotation, and ends with electric plants
for titanium, carbon fibre and silicon. Each stage makes the materials you need to build the machines of the next one.

| Stage | Theme | Gate machine |
|---|---|---|
| [1](./stage-1/index.md) | Stone & Copper | [Clay Kiln](./stage-1/clay-kiln.md) |
| [2](./stage-2/index.md) | Bronze | [Foundry](./stage-2/foundry.md) |
| [3](./stage-3/index.md) | Iron | [Hammer Mill](./stage-3/hammer-mill.md) |
| [4](./stage-4/index.md) | Steel | [Bessemer Converter](./stage-4/bessemer-converter.md) |
| [5](./stage-5/index.md) | Aluminium | [Electrolytic Cell](./stage-5/electrolytic-cell.md) |
| [6](./stage-6/index.md) | Titanium alloys | [Vacuum Remelter](./stage-6/vacuum-remelter.md) |
| [7](./stage-7/index.md) | Composites & Chips | none yet |

The gate machine of a stage makes the material that opens the next stage.

## How a Multiblock Works

1. Build the structure that the machine's page shows. Blocks marked as free may be anything, also air.
2. Place the controller (the machine item, for example <Item id="fabcore:jaw_crusher" />) where the page shows.
   Unless the page says otherwise, it is the middle block of the front bottom row, facing outwards.
3. The machine forms by itself. No tool or catalyst is needed. When it is formed, a machine of stages 1 to 3 shows its
   own model, which moves while the machine works; from stage 4 on the blocks stay as they are, and the casings join
   up so that a frame runs only round the whole machine.
4. Right-click the controller, or any block of the formed machine, to open its screen. The screen only opens when the
   machine is formed.

All items, fluids, gases and power go in and out through the controller. Pipes, cables and hoppers connect to it.

## The Machine Projector

<Since version="0.16.0" />

The <Item id="fabcore:machine_projector" /> shows a ghost of a machine in the world, so you do not have to look the
structure up while you build.

1. Right-click in the air with it. A screen opens with a list of every multiblock of Fab Core. Type in the search bar to
   find one by name or stage.
2. Choose a machine. You see its blocks in 3D (drag to turn, mouse wheel to zoom), its size and the blocks it needs.
3. The layers: **All** shows every layer, **Up to** the chosen layer and all below it, **Only** just that layer. Click a
   layer or use the arrows. The view and the list of blocks follow at once.
4. Press **Place Hologram**. The screen closes; right-click a block. The controller of the hologram goes to the block
   beside the face you clicked and faces you, with the lowest layer at that height. Right-click your own controller
   instead and the hologram takes its place and its direction.
5. Blocks that are still missing show as ghosts. Where a block of the wrong kind stands, it is outlined in red. A block
   that stands correctly disappears from the hologram, and a hatch may stand where the hologram shows a casing. When
   the machine is complete, the hologram vanishes by itself.

Hold **Shift** and turn the mouse wheel to move the layer of the placed hologram. **Shift + right-click** in the air, or
the **Clear** button, removes it. The hologram is only a picture: the projector places no blocks.

In creative mode the screen has a **Creative Build** switch. With it on, the button reads **Build Machine** and the
click on a block builds the whole machine at once, whatever layers are shown. The controller faces you. Blocks that
stand where the machine goes are replaced.

## The Machine Screen

<Since version="0.15.0" />

Every machine's screen is laid out the same way:

- **Top:** the machine's name, the power switch and a status lamp: Working (green), Idle (grey), Waiting (yellow;
  hover over it to see why), No power or Not formed (red), Off (the machine is switched off or held by redstone).
  The power switch turns the machine off and on by hand.
- **Left:** what drives the machine: the flame and fuel slot of a machine that burns fuel, its energy bar, heat or
  other bars. Hover over a bar to see its value.
- **Middle:** inputs on the left, the progress in percent and the time left, outputs on the right. Item slots come
  first, then the tanks for fluids and gases. Click the progress (0 % while the machine is idle) to see the machine's
  recipes in EMI. While a recipe runs, a lock button appears below the progress: click it and the machine runs only
  this recipe from then on; click it again to unlock.
- **Below:** facts such as parallel recipes and columns, only for machines that have them; then your inventory.
- **Right, top:** tabs beside the screen. The Hatches tab lists every hatch of the machine with its type, direction
  and contents; hover over a row to see where the hatch is. The Void tab has a switch each for items, fluids and
  chemicals: outputs of a checked kind that do not fit are destroyed, so they never stop the machine.
- **Right, bottom:** the Redstone tab sets how the machine reacts to a signal: Ignore (always works), High (works
  while it gets a signal), Low (works while it gets none) or Pulse (one recipe for each pulse).
- **Left, bottom:** for machines that use or make power, the energy tab. Hover over it to see how much FE per tick the
  machine uses or makes right now; click it for a graph of the use over the last 30 seconds, 2 or 10 minutes.
- **Left, above the energy tab:** for machines that run on Create rotation, the rotation tab: the speed in RPM and
  the stress of the network in su, each against its maximum, and a graph of the speed.

## Hatches

<Since version="0.14.0" />

From stage 4 on, a machine also takes and gives through hatches. A hatch may replace any casing block of the machine,
as many as you like, of every kind. Each kind of hatch is a block of its own, and every hatch fits every
machine of stages 4 to 7: its material only shows how advanced it is. Each is crafted from a casing and a part:

| Hatch | Recipe | Holds |
|---|---|---|
| <Item id="fabcore:item_input_hatch" /> | <Item id="fabcore:steel_casing" /> + <Item id="mekanism:basic_logistical_transporter" /> | 1 slot |
| <Item id="fabcore:fluid_input_hatch" /> | <Item id="fabcore:steel_casing" /> + <Item id="mekanism:basic_mechanical_pipe" /> | 4,000 mB |
| <Item id="fabcore:chemical_input_hatch" /> | <Item id="fabcore:steel_casing" /> + <Item id="mekanism:basic_pressurized_tube" /> | 4,000 mB |
| <Item id="fabcore:heat_input_hatch" /> | <Item id="fabcore:steel_casing" /> + <Item id="mekanism:basic_thermodynamic_conductor" /> | Mekanism's default |
| <Item id="fabcore:energy_input_hatch" /> | <Item id="fabcore:steel_casing" /> + <Item id="mekanism:basic_universal_cable" /> | 100,000 FE |
| <Item id="fabcore:crude_fluid_input_hatch" /> | <Item id="fabcore:riveted_iron_casing" /> + <Item id="minecraft:bucket" /> | 1,000 mB |
| <Item id="fabcore:crude_chemical_input_hatch" /> | <Item id="fabcore:riveted_iron_casing" /> + <Item id="minecraft:glass" /> | 1,000 mB |
| <Item id="fabcore:me_interface_hatch" /> | <Item id="fabcore:aluminium_casing" /> + <Item id="ae2:interface" /> | AE2 |
| <Item id="fabcore:me_pattern_provider_hatch" /> | <Item id="fabcore:aluminium_casing" /> + <Item id="ae2:pattern_provider" /> | AE2 |
| <Item id="fabcore:me_output_hatch" /> | <Item id="fabcore:aluminium_casing" /> + <Item id="ae2:export_bus" /> + <Item id="ae2:chest" /> | 1 storage cell |
| <Item id="fabcore:me_stocking_input_hatch" /> | <Item id="fabcore:aluminium_casing" /> + <Item id="ae2:import_bus" /> + <Item id="ae2:chest" /> | 9 slots kept in stock |

The plain hatches are of steel and need Mekanism. Before the first steel you move items into and out of the
controller by hand; water, Compressed Air and steam go through the crude hatches of riveted iron, which need no
steel. Chemical, heat and crude chemical hatches need Mekanism.

A crafted hatch is an input; its screen switches it to output and back, and so does a right-click with any wrench.
Its contents stay when it changes direction. The coloured ring shows the type, the arrows the
direction: pointing in for an input, out for an output. The AE2 hatches serve inputs and outputs at once. The ME Pattern Provider hatch takes nothing
from pipes or neighbouring blocks: AE2 brings the ingredients, and the products go back to the network by themselves. A machine puts its products into its AE2 hatches first (so a Pattern
Provider hands them back to the network), then into its output hatches, and keeps them in its own slots only while
the hatches are full; it moves them over as soon as there is room again. It takes the
energy of its energy hatches into its own storage, which its screen shows. If the items for a recipe are there but
the energy is not, the machine shows Waiting: Not enough energy.

A hatch may belong to two machines that share a wall; it is then an input or an output for both.

### ME Output Hatch

<Since version="0.17.1" />

The <Item id="fabcore:me_output_hatch" /> (aluminium casing, Export Bus and ME Chest) has one slot for an AE2 storage cell. The machine puts its
products into the cell, items into an item cell, fluids into a fluid cell and chemicals into a chemical cell of
Applied Mekanistics; a cell's partition is honoured. Every
tick the hatch moves what the cell holds into the ME network it is connected to; it needs a channel. While the network
is off or full, the cell keeps the products. When the cell is full, or there is no cell, the products do not fit and
the machine shows Waiting: ME Output Hatch full. The screen shows the cell's fill, what is in it and whether the hatch
is online. When the hatch is broken, also in creative mode, the cell drops with what it holds.

### ME Stocking Input Hatch

<Since version="0.17.1" />

The <Item id="fabcore:me_stocking_input_hatch" /> keeps ingredients in stock from the ME network it is connected
to; it needs a channel. Its top row has 9 slots, each for an item, fluid or chemical and the amount to keep: drag an
ingredient from EMI onto a slot, or click it with a stack, a bucket or a tank. A new slot keeps 64 items or 1,000 mB. Click a
set slot with an empty hand to type the amount, or turn the mouse wheel over it (±1, with Shift ±64 or ±1,000 mB),
up to 4,096 items or 64,000 mB. A right-click clears it. The row below shows what the hatch holds. Every tick it
fills each slot up to its amount and gives back what is over or no longer set, and the machine takes its inputs from
it. Only the network fills it. While the network is off, the hatch keeps what it holds and the machine uses it up.
When the hatch is broken, what it holds goes back to the network; without a network the items drop, and fluids
and chemicals are lost.

### Auto IO

<Since version="0.16.3" />

A hatch moves its contents to and from the blocks next to it by itself, once a second: an input hatch pulls from
them, an output hatch pushes into them. This works for items, fluids, chemicals, energy and heat, so two machines can
pass steam on when an output hatch of one touches an input hatch of the other, without a pipe (before steel, a
crude chemical output hatch next to a crude chemical input hatch). The **IO** tab beside
the hatch's screen shows its six sides as seen from where you stood when you placed it; click a side to switch it on
or off, or use All on and All off. An active side shows the hatch's own port and arrows. Sides that touch the machine
the hatch belongs to are locked: they never move anything. The AE2 hatches have no auto IO.

## Power, Fluids and Gases

- Stages 1 to 3 need no electricity. Their furnaces burn <Item id="minecraft:charcoal" />, <Item id="minecraft:coal" /> or
  <Item id="ftbmaterials:coal_coke_gem" />, and their mills turn with Create rotation through a rotation input block.
- Stage 4 runs on steam, Compressed Air and the machines' own heat. From stage 5 on, every machine runs on Forge
  Energy (FE). The first power comes from the [Jumbo Dynamo](./stage-4/jumbo-dynamo.md), which runs on steam, then from the diesel engines of Mekanism Diesel Generators and, in
  the endgame, from the reactors of Mekanism Generators. Mekanism cables carry it. See [Power](./power.md).
- Liquids such as molten metals are normal fluids. Gases such as oxygen, chlorine, steam or argon are Mekanism
  chemicals: fill them with Mekanism pressurized tubes.

## Machine Sounds

<Since version="0.19.4" />

Machines that have a working sound play it while they work. Wear ear protection on your head to hear them quieter:
the Ear Defenders of Mekanism Diesel Generators make machine sounds 0.2 as loud (about 14 dB quieter), as they do for
that mod's own machines. A playing sound changes at once when you put them on or take them off. A modpack can add more
items as ear protection.

The numbers in this wiki (times, amounts, power) are the defaults of the mod. A modpack can change them.
