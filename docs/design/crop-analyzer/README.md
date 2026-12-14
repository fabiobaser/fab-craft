# Crop Analyzer: screen mockups

**Version D was chosen and is built since 0.12.0.** A, B and C are the earlier proposals. They are kept for later ideas.

What the screen does is described in [DESIGN.md](../../DESIGN.md#crop-analyzer). The code is in `client/AnalyzerScreen`,
`client/GeneRow`, `client/FertilizerButton` and `client/AnalyzerText`.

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
