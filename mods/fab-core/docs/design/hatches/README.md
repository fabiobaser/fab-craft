# Hatches: mockup

Draft of the hatch textures from stage 4 on (see "Multiblocks" in [DESIGN.md](../../DESIGN.md)), 16 × 16 like every block of the machines. Drawn in code by `.claude/skills/new-multiblock/scripts/examples/hatch_textures.py`:

```
python -I .claude/skills/new-multiblock/scripts/examples/hatch_textures.py mods/fab-core/docs/design/hatches [<AE2 jar>]
```

- Base: the casing texture of the stage (Riveted Iron, Steel, Aluminium, Titanium). Its surface keeps only the details that fit in the corners (rivets, bolts, screws), so that the port and the arrows cut none of them.
- Middle: a 6 × 6 port: a seat in the casing's colour, a little darker, a ring coloured by type and a 2 × 2 opening. The types follow the MBD2 traits: item purple, fluid cyan, chemical yellow, energy green, heat orange (the opening glows).
- Four arrows, three pixels deep, between the casing's bevel and the port: they point to the middle for an input and outwards for an output.
- AE2 ME Interface and ME Pattern Provider: no direction, no ring, no arrows. The middle of AE2's own block texture (without its three pixel frame) is set into the casing. These mockups contain AE2's pixels, so they are made only when the AE2 jar is given, into `ae2/`, which `.gitignore` leaves out.

| File | Shows |
|---|---|
| [sheet.png](sheet.png) | The 40 textures of the five types with a direction at 8 ×: one row per stage, input left of output |
| [walls.png](walls.png) | A wall of casing with hatches per stage at 4 × |
| [large/](large) | Per stage at 24 ×: `<stage>.png` (inputs on top, outputs below; item, fluid, chemical, energy, heat), `<stage>_wall.png` at 12 ×, and `casings.png`, the four casings alone |
| `ae2/` (local only) | All seven types per stage with the AE2 hatches in the last column, walls, and the AE2 textures |
| [textures/](textures) | The single textures, `<stage>_<type>_<input\|output>_hatch.png` |

![sheet](sheet.png)

![walls](walls.png)

## Built

The hatches are built (see "Multiblocks" in [DESIGN.md](../../DESIGN.md)); `.claude/skills/new-multiblock/scripts/examples/hatches.py` writes the textures into the mod from `hatch_textures.py`, including the neutral hatch (a ring in the casing's colour, no arrows) and the casing under the AE2 hatches. In the development client, a Jaw Crusher with an item input hatch (left), a fluid output hatch (top right) and a neutral hatch turned into an energy input hatch (beside it):

![in game](ingame.png)

The screen of the item hatch after the wrench made it an output: its 9 slots kept the raw iron; the buttons below choose the type (the current one is greyed out) and the direction. Without AE2 the ME types are not offered.

![screen](ingame_ui.png)
