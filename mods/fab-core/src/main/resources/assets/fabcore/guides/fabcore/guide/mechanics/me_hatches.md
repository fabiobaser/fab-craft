---
navigation:
  parent: mechanics.md
  title: ME Hatches
  icon: fabcore:me_pattern_provider_hatch
  position: 6
since_sections:
  ME Output Hatch: "0.17.1"
  ME Stocking Input Hatch: "0.17.1"
---

# ME Hatches

These hatches connect a machine to a network of Applied Energistics 2. Like the other [hatches](hatches.md), they replace a
casing block of the machine.

| Hatch | Recipe | Holds |
|---|---|---|
| <ItemLink id="fabcore:me_interface_hatch" /> | <ItemLink id="fabcore:aluminium_casing" /> + <ItemLink id="ae2:interface" /> | AE2 |
| <ItemLink id="fabcore:me_pattern_provider_hatch" /> | <ItemLink id="fabcore:aluminium_casing" /> + <ItemLink id="ae2:pattern_provider" /> | AE2 |
| <ItemLink id="fabcore:me_output_hatch" /> | <ItemLink id="fabcore:aluminium_casing" /> + <ItemLink id="ae2:export_bus" /> + <ItemLink id="ae2:chest" /> | 1 storage cell |
| <ItemLink id="fabcore:me_stocking_input_hatch" /> | <ItemLink id="fabcore:aluminium_casing" /> + <ItemLink id="ae2:import_bus" /> + <ItemLink id="ae2:chest" /> | 9 slots kept in stock |

| I want to ... | Hatch |
|---|---|
| let the network craft with the machine | <ItemLink id="fabcore:me_pattern_provider_hatch" /> |
| store everything the machine makes | <ItemLink id="fabcore:me_output_hatch" /> |
| keep the machine supplied from the network | <ItemLink id="fabcore:me_stocking_input_hatch" /> |

The ME Interface Hatch and the ME Pattern Provider Hatch serve inputs and outputs at once. A machine puts its products
into its ME hatches first, then into its output hatches. ME hatches have no Auto IO.

## ME Pattern Provider Hatch

The <ItemLink id="fabcore:me_pattern_provider_hatch" /> takes nothing from pipes or neighbouring blocks: AE2 brings the
ingredients, and the products go back to the network by themselves.

## ME Output Hatch

The <ItemLink id="fabcore:me_output_hatch" /> (aluminium casing, Export Bus and ME Chest) has one slot for an AE2 storage cell. The machine puts its
products into the cell, items into an item cell, fluids into a fluid cell and chemicals into a chemical cell of
Applied Mekanistics; a cell's partition is honoured. Every
tick the hatch moves what the cell holds into the ME network it is connected to; it needs a channel. While the network
is off or full, the cell keeps the products. When the cell is full, or there is no cell, the products do not fit and
the machine shows Waiting: ME Output Hatch full. The screen shows the cell's fill, what is in it and whether the hatch
is online. When the hatch is broken, also in creative mode, the cell drops with what it holds.

## ME Stocking Input Hatch

The <ItemLink id="fabcore:me_stocking_input_hatch" /> keeps ingredients in stock from the ME network it is connected
to; it needs a channel. Its top row has 9 slots, each for an item, fluid or chemical and the amount to keep: drag an
ingredient from JEI or EMI onto a slot, or click it with a stack, a bucket or a tank. A new slot keeps 64 items or 1,000 mB. Click a
set slot with an empty hand to type the amount, or turn the mouse wheel over it (±1, with Shift ±64 or ±1,000 mB),
up to 4,096 items or 64,000 mB. A right-click clears it. The row below shows what the hatch holds. Every tick it
fills each slot up to its amount and gives back what is over or no longer set, and the machine takes its inputs from
it. Only the network fills it. While the network is off, the hatch keeps what it holds and the machine uses it up.
When the hatch is broken, what it holds goes back to the network; without a network the items drop, and fluids
and chemicals are lost.
