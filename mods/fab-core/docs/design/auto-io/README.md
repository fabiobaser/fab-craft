# Auto IO panel of the hatches: mockup

[index.html](index.html) is the mockup (open it in a browser; the sides can be clicked, and hover shows the tooltip). Agreed with the user (2026-12-19) and built in 0.16.3 (`multiblock/HatchAutoIO`); see "Hatch rework" in [DESIGN.md](../../DESIGN.md).

Fab Core's own auto IO panel replaces MBD2's `auto_io_panel` blueprint on the hatches, which offers settings that make no sense (an output hatch could be set to pull inputs).

1. **Hatch screen** with the rework: no type buttons, only the direction. A side tab **IO** on the right, like the side tabs of the machine screen.
2. **The panel**: the six sides of the hatch as a cube net (Front in the middle, Left and Right beside it, Back far right, Top above, Bottom below). Front is the side the player faced when placing the hatch.
3. **Each side is on or off.** What it does follows the hatch: an output hatch pushes into the neighbour, an input hatch pulls from it. An active side shows the port with four arrows of the hatch texture (out for output, in for input) in the type colour.
4. **Locked sides** face a block of the same machine (hatched, with a lock). They cannot be switched on.
5. **Footer**: interval and amount, read only, from the JSON of the hatch type (default every 1 s; the game shows only the interval and moves as much as fits). Buttons All on / All off.
6. **In the world**: before steel, steam moves from a Boiler's crude chemical output hatch into the touching crude chemical input hatch of a Jaw Crusher.

Hatches without a direction (AE2 hatches, Debug Hatch) have no panel.

## Built

In the development client, a chemical output hatch with its Right side switched off (the hatch screen still has the type buttons, which the hatch rework will remove). Locked sides show only while the hatch belongs to a formed machine:

![in game](ingame.png)
