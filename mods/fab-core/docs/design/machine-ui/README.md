# Machine screens: mockup

[maximal-layout.html](maximal-layout.html) is the layout with every panel (open it in a browser): all panels closed, and the Rotation panel open. The icons in it are placeholders.

One layout for the screen of every machine, agreed with the user. The mockup is a Design canvas on claude.ai
("Machine UI layout", private to the user): an annotated anatomy, the same layout for three machines (Crucible Furnace,
Stamp Mill, Leaching Plant) and the status lamp with the Hatches tab.

1. **Title and status**: name left, status lamp right (Working, Idle, Waiting, No power, Not formed, Off).
2. **Resources**, always far left: fuel (flame and fuel slot), energy (green), heat (orange), other bars.
3. **Inputs**: item slots, then tanks for fluids and chemicals.
4. **Progress**: percent and time left as text (the arrow of the mockup was dropped later). A click shows the recipes.
5. **Outputs**, like the inputs.
6. **Info strip**: one chip per fact (parallel, columns, RPM).
7. **Player inventory**, in the vanilla position.
8. **Side tabs**, folding out beside their handle:
   - right, top: Hatches, Void (items, fluids, chemicals)
   - right, bottom: Redstone (Ignore, High, Low, Pulse)
   - left, bottom: Rotation (speed and stress against their maximum, graph of the speed) above Energy (FE use graph); each only on machines that take Create rotation or FE
   - Auto IO and Structure are open, see DESIGN.md
9. **Controls in the screen**: the power switch in the header beside the status lamp, and the lock button below the progress text (shown while a recipe runs or the machine is locked).

Colours follow the hatch rings: item purple, fluid cyan, chemical yellow, energy green, heat orange.

## Built

`multiblock/MachineScreens` builds it; the look is `assets/fabcore/lss/machine.lss` (see "Multiblocks" in
[DESIGN.md](../../DESIGN.md)). Not built yet: the type band on the tanks. In the development client,
a working Jaw Crusher, a Crucible Furnace (fuel, three tanks) and a Leaching Plant (fluid and gas tanks):

![Jaw Crusher](ingame_jaw_crusher.png)

![Crucible Furnace](ingame_crucible_furnace.png)

![Leaching Plant](ingame_leaching_plant.png)

The Hatches tab, opened, on a Jaw Crusher with many hatches (GUI scale 1; more than six rows scroll):

![Hatches tab](ingame_hatches_tab.png)

The energy tab at the bottom left (machines that take FE), opened, on the 2 min range of a Jaw Crusher that has worked for about 45 seconds:

![Energy tab](ingame_energy_tab.png)

The Void and Hatches tabs, and the Redstone and Energy tabs, opened on a Jaw Crusher (small window, so the panels are cut off at the edge; the lock button shows only while a recipe runs):

![Void and Hatches tabs](ingame_void_hatches.png)

![Redstone and Energy tabs](ingame_redstone_energy.png)
