---
navigation:
  parent: mechanics.md
  title: The Machine Screen
  icon: minecraft:redstone_torch
  position: 2
since: "0.15.0"
since_sections:
  Machine Sounds: "0.19.4"
---

# The Machine Screen

A machine that stands still has a reason, and its screen tells you which.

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
- **Below:** facts such as [recipes at once](parallel_recipes.md), columns and [overclocking](overclocking.md), only for machines that have
  them; then your inventory.
- **Right, top:** tabs beside the screen. The Hatches tab lists every hatch of the machine with its type, direction
  and contents; hover over a row to see where the hatch is. The Void tab has a switch each for items, fluids and
  chemicals: outputs of a checked kind that do not fit are destroyed, so they never stop the machine.
- **Right, bottom:** the Redstone tab sets how the machine reacts to a signal: Ignore (always works), High (works
  while it gets a signal), Low (works while it gets none) or Pulse (one run for each pulse, with as many recipes at once as the machine can).
- **Left, bottom:** for machines that use or make power, the energy tab. Hover over it to see how much FE per tick the
  machine uses or makes right now; click it for a graph of the use over the last 30 seconds, 2 or 10 minutes.
- **Left, above the energy tab:** for machines that run on Create rotation, the rotation tab: the speed in RPM and
  the stress of the network in su, each against its maximum, and a graph of the speed.

## Machine Sounds

Machines that have a working sound play it while they work. Wear ear protection on your head to hear them quieter:
the Ear Defenders of Mekanism Diesel Generators make machine sounds 0.2 as loud (about 14 dB quieter), as they do for
that mod's own machines. A playing sound changes at once when you put them on or take them off. A modpack can add more
items as ear protection.
