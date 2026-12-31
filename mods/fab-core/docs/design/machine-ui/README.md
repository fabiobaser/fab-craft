# Machine screens

One layout and one look for the screen of every machine, agreed with the user on mockups. The decisions are in
[multiblocks.md](../../decisions/multiblocks.md#machine-screen) and, for the hatch screens, in [hatches.md](../../decisions/hatches.md).

`multiblock/MachineScreens` builds the screens; the look is `assets/fabcore/lss/machine.lss`, and
[make_textures.py](make_textures.py) draws its sprites.

## In game

A Leaching Plant in the development client: at work, its hatches, and its energy use with circuits in the Overclocking Hatch.

![Leaching Plant](ingame_leaching_plant.png)

![Hatches view](ingame_leaching_plant_hatches.png)

![Energy view](ingame_leaching_plant_energy.png)

The hatches (`multiblock/HatchScreens`): a hatch, its Auto IO view, the Overclocking Hatch and an AE2 hatch.

![Hatch screens](ingame_hatches.png)

## Other screens

Every screen but the shop has this look: the Machine Projector uses `machine.lss` too, and screens without LDLib2 draw it with
the package `gui` of Fab Core ([bench](../metalworking-bench/README.md), and the Crop Analyzer and Seed Cabinet of Fab Crops).
The Deep Scanner of Fab Ores draws it itself, because Fab Ores needs no other mod.

## Mockups

- Built: [frame](mockup_dark_frame.png), [Hatches and Void](mockup_views.png), [Hatches with contents](mockup_hatches.png),
  [Redstone](mockup_redstone.png), [Energy and Rotation](mockup_energy_rotation.png), [Energy with overclocking](mockup_energy_overclocking.png)
- Built: [hatch screens](mockup_hatch_screens.png)
