---
navigation:
  parent: mechanics.md
  title: The Machine Screen
  icon: minecraft:redstone_torch
  position: 2
since: "0.15.0"
since_sections:
  Machine Sounds: "0.19.4"
  Tabs: "0.46.0"
---

# The Machine Screen

A machine that stands still has a reason, and its screen tells you which.

Every machine's screen is laid out the same way:

- **Frame:** the light strips at the top and bottom show from afar how the machine is doing: orange while it works,
  yellow while it waits, red without power or while it is not formed, dark while it is idle.
- **Top:** the machine's name, its status and the power switch. The status is Working, Idle, Waiting (hover over it to
  see why), No power, Not formed or Off (the machine is switched off or held by redstone). The power switch turns the
  machine off and on by hand.
- **Left:** what drives the machine: the flame and fuel slot of a machine that burns fuel, its energy bar, heat or
  other bars. Hover over a bar to see its value.
- **Middle:** pipes lead from the inputs into a ring and from the ring to the outputs. The ring fills while a recipe
  runs, with the percent and the time left inside. The pipes that the recipe uses are lit. Purple stands for items, cyan
  for fluids, yellow for chemicals and orange for fuel; slots and tanks have a line in the same colour. Click the ring
  to see the machine's recipes in JEI or EMI.
- **Below:** facts such as [recipes at once](parallel_recipes.md), columns and [overclocking](overclocking.md), only for
  machines that have them. While a recipe runs, a lock button appears on the right: click it and the machine runs only
  this recipe from then on; click it again to unlock. Then comes your inventory.

## Tabs

The tabs on the left edge change the whole view of the screen. **Machine** brings you back. A machine has only the tabs
it can use.

- **Hatches:** a card for every hatch of the machine, inputs on the left and outputs on the right, with what is in it
  and how full it is. Hover over a card to see where the hatch is.
- **Void:** a switch each for items, fluids and chemicals. Outputs of a kind that is switched on are destroyed if they
  do not fit, so they never stop the machine.
- **Redstone:** how the machine reacts to a signal: Ignore (always works), High (works while it gets a signal), Low
  (works while it gets none) or Pulse (one run for each pulse, with as many recipes at once as the machine can).
- **Rotation:** the speed in RPM and the stress of the network in su, each against its maximum, and a graph of the speed.
- **Energy:** how much FE per tick the machine uses or makes right now, the peak, how full its energy storage is, and a
  graph over the last 30 seconds, 2 or 10 minutes. With circuits in an [Overclocking Hatch](overclocking.md), it also
  shows how they change speed and power.

## Machine Sounds

Machines that have a working sound play it while they work. Wear ear protection on your head to hear them quieter:
the Ear Defenders of Mekanism Diesel Generators make machine sounds 0.2 as loud (about 14 dB quieter), as they do for
that mod's own machines. A playing sound changes at once when you put them on or take them off. A modpack can add more
items as ear protection.
