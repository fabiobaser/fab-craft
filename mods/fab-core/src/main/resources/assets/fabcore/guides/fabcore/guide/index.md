---
navigation:
  title: Fab Core
  icon: fabcore:riveted_iron_casing
  position: 0
---

# Fab Core

Fab Core adds the multiblock machines of an ore and metal production chain. The chain has seven stages. It starts with
wooden and stone machines that you drive by hand, with charcoal or with Create rotation, and ends with electric plants
for titanium, carbon fibre and silicon. Each stage makes the materials you need to build the machines of the next one.

| Stage | Theme | Gate machine |
|---|---|---|
| [1](stage-1.md) | Stone & Copper | [Clay Kiln](machines/clay_kiln.md) |
| [2](stage-2.md) | Bronze | [Foundry](machines/foundry.md) |
| [3](stage-3.md) | Iron | [Hammer Mill](machines/hammer_mill.md) |
| [4](stage-4.md) | Steel | [Converter](machines/converter.md) |
| [5](stage-5.md) | Aluminium | [Electrolytic Cell](machines/electrolytic_cell.md) |
| [6](stage-6.md) | Titanium alloys | [Vacuum Remelter](machines/vacuum_remelter.md) |
| [7](stage-7.md) | Composites & Chips | none yet |

The gate machine of a stage makes the material that opens the next stage.

## How a Multiblock Works

1. Build the structure that the machine's page shows. Blocks marked as free may be anything, also air.
2. Place the controller (the machine item, for example <ItemLink id="fabcore:jaw_crusher" />) where the page shows.
   Unless the page says otherwise, it is the middle block of the front bottom row, facing outwards.
3. The machine forms by itself. No tool or catalyst is needed. When it is formed, the machine shows its own model,
   which moves while the machine works.
4. Right-click the controller, or any block of the formed machine, to open its screen. The screen only opens when the
   machine is formed.

All items, fluids, gases and power go in and out through the controller. Pipes, cables and hoppers connect to it.

## Power, Fluids and Gases

- Stages 1 to 3 need no electricity. Their furnaces burn <ItemLink id="minecraft:charcoal" />, and their mills turn
  with Create rotation through a rotation input block.
- From stage 4 on, every machine runs on Forge Energy (FE). Fab Core makes no power itself. Use generators of other
  mods, for example the generators of Mekanism or Mekanism Diesel Generators, and connect them with cables.
- Liquids such as molten metals are normal fluids. Gases such as oxygen, chlorine, steam or argon are Mekanism
  chemicals: fill them with Mekanism pressurized tubes.

## Pages

<SubPages />

The numbers in this guide (times, amounts, power) are the defaults of the mod. A modpack can change them.
