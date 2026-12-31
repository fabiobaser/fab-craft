# Seed Cabinet: screen mockups

**Since 0.32.0 the screen has the dark frame of Fab Core's machine screens** ([mockup](mockup_dark_frame.png)):

![In game](ingame.png)

Layout and functions are those of version A below. "Cheat" is a tab at the left, only in creative mode, and high values are
green. The screen is 270 × 238 pixels, more than the old limit: at 1080p with GUI scale 4, EMI's search field covers the
lowest edge of the frame, but no control.

Before that: version A (0.26.0); [game-screen.png](game-screen.png) is a screenshot of it. What the block does is described in the guide book (page `seed-cabinet.md`), the decisions are in [DESIGN.md](../../DESIGN.md#seed-cabinet).

## Version A: families and table

- **Top:** the name and a search field for crop names. The number of stored seeds is above the table (in the game, not next to the name: it did not fit).
- **Left:** the families. The open family lists its crops below it. "All seeds" shows every stored seed. Each family
  shows how many seeds of it are stored.
- **Right:** one row per genome of the selected crop or family: the seed, the amount and the expressed values of
  Growth, Yield, Fertility and Resilience, the Climate and the Trait. Values of 8 or more are bright. A click on a column
  head sorts by it, a second click turns the order around. The arrow marks the column. A scroll bar shows that more rows
  follow.
- **Tooltip** of a row: the full genome with both alleles, like the seed tooltip.
- **Deposit:** a slot to drop seeds in and the button "Store all" (all seeds from the player inventory).
- **Extract:** a click on a row selects the genome; its seed shows in the Extract slot. The amount is set with -, + and
  the buttons 1, 64 and All (everything stored of that genome). "Extract 64" puts the seeds into the player inventory,
  in stacks of 64, as far as there is room. Shift-click on a row extracts one stack at once. Without a selection the
  button says "Select a seed".
- **Bottom right:** the player inventory.
- **Look:** the theme of the Crop Analyzer, so that the screens of the mod look alike.

The families Grain, Metal, Root and Flower and all amounts are examples. Copper Wheat and Gold Wheat are drawn as seed
bags with an ingot only for the mockup.

`front-reference.webp` is the photo the user gave for the look of the block's front: a wooden cabinet with many drawers,
each with a seed packet label and a handle.

## Cheat (creative mode only)

**Chosen and built** (0.27.0; board "Cheat (creative only)" on the canvas), without the button "Into cabinet": seeds go only into the inventory. [game-cheat.png](game-cheat.png) is a screenshot of the game. Unlike the board, the Deposit slot stays, and the cheat controls take the place of Extract.

- **Top:** a red **Cheat** button left of the search field, only in creative mode. Pressed, it swaps the two panels and the bottom left; pressed again, it goes back.
- **Left:** every crop of the game, also those not stored, filtered by the search field.
- **Right:** the genome of the seed to cheat. Growth, Yield, Fertility and Resilience have two alleles, each with - and +; Climate and Trait cycle with arrows. "Is" shows the expressed value. **Both alleles** (on by default) makes - and + set both at once, so the seed is purebred. **Reset** gives the crop's own genome.
- **Bottom left:** the seed, the amount (-, +, 1, 16, 64), and **Give**, which puts the seeds into the inventory.
- The server gives seeds only to players in creative mode.

## Files

- One pixel of the game is 3 pixels in the mockups. A screen should not be larger than 248 × 230 pixels of the game.
- The font is VT323, which only looks similar to the one of Minecraft.
- Colors: the same as the Crop Analyzer (version D, see [its README](../crop-analyzer/README.md)): copper case, dark
  green screens, copper inventory slots and the red button. Values of 8 or more are bright, values of 1 and 2 dim. Climate
  Cold `#7FB8E8`, Hot `#D98A4B`; traits `#C9B458`; selected or hovered row `#24473A`, every second row `#162C23`.
- `canvas/` is the source of the design canvas on claude.ai: https://claude.ai/artifact/MQBUpXkLxsVCmPXo6QrPcF
  (private, only its owner can open it). The board is interactive: play it to sort, pick families and hover rows. The
  canvas can be newer than this copy. Its seed pictures are vanilla item textures and `seed_bag.png` of the mod.
