# EMI views: mockups

**All views are built.** The decisions about them are in [DESIGN.md](../../DESIGN.md#new-crops-through-crossbreeding).
The code is in `compat/emi`: `CropEmiRecipe`, `CrossbreedingEmiRecipe` and `CropWidgets`.

| Crop | Crossbreeding |
| --- | --- |
| ![Crop](crop.png) | ![Crossbreeding](crossbreeding.png) |

- **Crop** is the recipe of the harvest items: seed, soil and subsoil, the arrow and what one harvest gives. Below are
  the name, the biome, the nutrient demand and the time to ripe at the default Growth.
- **Crossbreeding** is about the seed: the parents on the left and right, the child with its soil and subsoil in the
  middle. The chance, the genes both parents need and the biome are to the right of them, the default genome below.
  With LDLib2 installed, a turning 3D scene of the setup is on the right (`SetupScene` in `compat/ldlib2`, shown by
  `SceneWidget`). It is not in the mockup; see `crossbreeding-scene.png`.

The game differs from the mockup in one point: in the Crossbreeding view the texts are beside the slots, not below
them. Below them the view was too tall for small screens.

Two earlier proposals for the Crossbreeding view (a compact one and one with a bar of all children) were dropped.

## Crop Family

The view of a [crop family](../../DESIGN.md#crop-families). **Version A was chosen and is built since 0.21.0**
(`compat/emi/FamilyEmiRecipe`). The family "Metal" and the crops Copper Wheat and Gold Wheat are examples; their seed
bags are drawn only for the mockup.

- **A: tier rows** (`Family-A.dc.html`, chosen): name, chance and tier rule at the top (since 0.25.0 the rule of even chances and the soil rule instead), then one row of seeds per tier. In the game: up to 9 seeds per row, and a family with more than 3 rows is split into pages of whole tiers ("Metal (1 of 2)").
  The tooltip of a seed shows its tier and the genes both parents need (the weight was removed in 0.25.0).
- **B: compact** (`Family-B.dc.html`, dropped): all seeds in one row, sorted by tier, with the tier as a number in the
  slot. In EMI that number looks like a stack count.
- **E: Crop with families** (`Crop-E.dc.html`): the Crop view with the line "Families: ..." below the time to ripe.

| Crop Family | Tooltip | Crop with families |
| --- | --- | --- |
| ![Crop Family](family.png) | ![Tooltip](family-tooltip.png) | ![Crop with families](crop-families.png) |

The game differs from mockup E in one point: the line "Families: ..." is beside the empty subsoil slot, not below the
time to ripe, so that the view is not higher on small screens. If it does not fit there, or the harvest needs more than
one row, it is the last line. The screenshots use a family "Metal" made only for the check.

## Files

- One pixel of the game is 3 pixels in the mockups. The font is VT323, which only looks similar to the one of Minecraft.
- `canvas/` is the source of the design canvas on claude.ai: https://claude.ai/artifact/XJDwYFx2i8yMFrEcJYwzp3 (private,
  only its owner can open it). The canvas can be newer than this copy. Its pictures are the seeds in
  `../crop-analyzer/textures`.
- `crop.png`, `crossbreeding.png`, `crossbreeding-scene.png` (with LDLib2), `family.png`, `family-tooltip.png` and
  `crop-families.png` are screenshots of the game.
