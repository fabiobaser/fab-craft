# Crop Analyzer: screen mockups

**Since 0.32.0 the screen has the dark frame of Fab Core's machine screens** ([mockup](mockup_dark_frame.png)):

![In game](ingame.png)

The tabs are at the left of the frame, and the switch "Fertilizer" is in the header. `dev.fabmods.core.gui` draws the look.

Before that it was version D (from 0.12.0) with the tabs described below. A, B and C are the earlier proposals. They are kept for later ideas.

What the screen does is described in the guide book (page `crop-analyzer.md`), the decisions are in [DESIGN.md](../../DESIGN.md#crop-analyzer). The code is in `client/AnalyzerScreen`,
`client/GeneRow` and `client/AnalyzerText`.

## Version D

The layout of A in the colors of B.

| Two plants | With fertilizer |
| --- | --- |
| ![Two plants](D-two.png) | ![With fertilizer](D-fertilizer.png) |

| Nothing selected | One plant | Tooltip |
| --- | --- | --- |
| ![Nothing selected](D-empty.png) | ![One plant](D-one.png) | ![Tooltip](D-tooltip.png) |

The game differs from the mockup in a few points:

- The alleles of a parent have their own tooltip, which shows them in full.
- Names that are too long are shortened. "Temperate" is written out where it fits.
- If two different alleles act together (`[8 | 10]` gives 9), both are bright. Two different traits do nothing, so both are
  dark.

| Part | Color |
| --- | --- |
| Copper case, light edge, dark edge, border | `#CF7A56`, `#EBA583`, `#8F4A33`, `#3A170C` |
| Screen, its shadow, panel, lines | `#12241D`, `#0A1511`, `#1A3329`, `#2F5A48` |
| Text: bright, normal, dim | `#F0FFF1`, `#8FF09A`, `#5AA868` |
| Bar: better, same, worse, other | `#62C45C`, `#9FB3A8`, `#D98A4B`, `#C9B458` |
| Inventory slot, shadow, light edge | `#A4553A`, `#54271A`, `#E69A78` |
| Button, light edge, dark edge, border | `#A82A22`, `#DD5A4C`, `#74150F`, `#3A0F0B` |

## Child list and soil

Two crops can give many children, for example 11 with the families of Mystical Agriculture, and then the percentages
below the icons run into each other. The forecast also expects every crop to grow on the soil, which is wrong for
crops that need a special farmland. Two proposals were made, and **A was chosen and is built since 0.25.0**:

- **A: tabs.** The screen has two tabs, Genes and Crops. The Crops tab lists every child with its seed, name, a bar and
  its chance. Boards: `Main` (soil known), `A-unknown` (soil not known, with the soil each child needs and a scroll bar)
  and `A-genes` (the Genes tab with the table as today).
- **B: top 4 and a tooltip.** The icon row keeps the 4 most likely children, and a box "+1" shows all of them in a
  tooltip. Board: `B-tooltip`.

Both take the soil from crossed sticks between the selected plants. Crops that cannot grow there are named but have no
chance. Without known soil, each child shows the soil it needs.

The game differs from A in a few points: the names have no "Seeds"; the "Needs" column shortens long soils to their first
word, for example "Prudentium"; the crops that need another soil are lines of the list and scroll with it.

| Soil known | Soil unknown | Genes tab |
| --- | --- | --- |
| ![Soil known](child-list/game-crops-known.png) | ![Soil unknown](child-list/game-crops-unknown.png) | ![Genes tab](child-list/game-genes.png) |

`child-list/` is the source of the design canvas on claude.ai: https://claude.ai/artifact/5dQ2GqDCi3natsdVwyB3c3
(private). The pictures are screenshots of the game.

## Earlier proposals

| A: Vanilla table | B: Device | C: Punnett square |
| --- | --- | --- |
| ![A](A-two.png) | ![B](B-device.png) | ![C](C-punnett.png) |

Other states of A:

| Nothing selected | One plant | Tooltip |
| --- | --- | --- |
| ![Nothing selected](A-empty.png) | ![One plant](A-one.png) | ![Tooltip](A-tooltip.png) |

## Files

- One pixel of the game is 3 pixels in the mockups. A screen should not be larger than 248 × 230 pixels of the game.
- The font is VT323, which only looks similar to the one of Minecraft.
- `canvas/` is the source of the design canvas on claude.ai:
  https://claude.ai/artifact/Eu4LxmWQre1WpNsZKVcirS (private, only its owner can open it). `Main.dc.html` is version A with
  two plants. The canvas can be newer than this copy.
- `textures/` has the seed pictures of the mockups. In `canvas/` they are linked as `/_blob/97a3…` (wheat), `/_blob/281e…`
  (potato) and `/_blob/3391…` (ferrowheat).
