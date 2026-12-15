# EMI views: mockups

**Both views are built.** What they show is described in [DESIGN.md](../../DESIGN.md#new-crops-through-crossbreeding).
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

## Files

- One pixel of the game is 3 pixels in the mockups. The font is VT323, which only looks similar to the one of Minecraft.
- `canvas/` is the source of the design canvas on claude.ai: https://claude.ai/artifact/XJDwYFx2i8yMFrEcJYwzp3 (private,
  only its owner can open it). The canvas can be newer than this copy. Its pictures are the seeds in
  `../crop-analyzer/textures`.
- `crop.png`, `crossbreeding.png` and `crossbreeding-scene.png` (with LDLib2) are screenshots of the game.
