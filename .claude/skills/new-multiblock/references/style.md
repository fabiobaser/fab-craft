# Style guide: Mekanism Diesel Generators look

This is the look of the industrial machines. The very first machines (Crude Blast Furnace) are primitive on purpose: rough stone, bricks, wood and a little iron. They keep the plain pixel style and the 16 texels per block.

Measured from `mekanismdieselgenerators-1.5.0.jar` (MDG, MIT licence) in the playground instance. MDG itself follows Mekanism's look. Matching it matters for gameplay, not only looks: a player who knows MDG should read our ports and controllers at a glance.

## Overall look

- Industrial, realistic machines: steel housings, panels with seams and bolts, pipes, flanges, vents and grilles, doors and covers. Detail comes from many small model elements, not from busy textures.
- Mostly dark and mid greys. Colour is used sparingly, for function: port markings, warning stripes, a few painted parts (MDG engines are grey, some have red or blue covers), indicator lamps and screens.
- Plain pixel textures without noise. Edges are drawn with a lighter top-left and darker bottom-right line.

## Palette

| Use | Colours |
|---|---|
| Light casing (Mekanism steel) | `#ced5df` highlight, `#b3b9c1` / `#abb1b9` base, `#797d83` shadow |
| Dark machine body | about `#2a2c30` to `#3a3d42`, seams a step darker |
| Radiator / heat parts | `#555c64`, `#4c555d` |
| Control panel | `#ccc9c9` / `#cfcccc` face, `#a7a7a7` frame, `#343438` screen |
| Blue paint (Mekanism blue casing) | `#3e6eb4` highlight, `#335b95` base, `#244069` shadow |
| Warning stripes | yellow `#ffc440` on dark grey |

## Port colours

Every port is a casing block with a coloured marking. Use the same colour for the same thing:

| Port | Main colour | Dark |
|---|---|---|
| Energy out | `#cf443f` red | `#e8644d` |
| Energy in | `#18dd87` green | `#27ffa1` |
| Fluid (general) | `#6eebeb` cyan | `#148c96` |
| Fuel | `#ffc440` orange-yellow | `#c46812` |
| Gas out | `#ffe65a` yellow | `#be9614` |
| Cold water | `#78c4ff` light blue | `#1e5cc8` |
| Hot water | `#cf443f` red | `#e8644d` |
| Oil (lubrication) | `#96be2e` olive | `#405612` |
| Items | `#c88cff` violet | `#6e32aa` |
| Steam | grey, no colour | |

## Controllers

MDG controllers have an animated screen (a 16 × 96 strip, 6 frames, with `.png.mcmeta`). The screen's tint shows the category: motor violet-black, power green-black, process blue-black, storage brown-black, utilities teal-black, offshore olive-black. Give our controllers an animated screen too, and pick a tint by category that does not clash with these (or reuse the matching one for the same category).

## Texels and textures

- **16 texture pixels per block**, like vanilla. MDG keeps this on large machines too, with one big atlas per machine (512 × 512 for an engine, 1024 × 1024 for a big motor). Do not stretch pixels to cover large faces.
- One atlas per machine. Extra small textures only for animated parts (screen, fan blade) and for parts shared by several machines.
- Construction blocks (casing, ports, controller) are 16 × 16 per face, with `_side`, `_top`, `_bottom`.

## Model rules

- Java block model, elements with rotation only in 22.5° steps (a limit of the format).
- Only faces that can be seen. MDG removes faces hidden inside the machine; this keeps large models cheap to render.
- Leave 0.01 to 0.02 pixel gaps where a model face would lie exactly on another face, to avoid flickering.

### Model size

A Java block model allows coordinates from −16 to 32, so one model reaches at most one block beyond the controller in each direction: 3 × 3 × 3 with the controller in the middle. The vending machine (2 × 3 × 1) fits.

MDG builds larger machines from one model per block (`<machine>_<x>_<y>_<z>.json`, each cut to its cell, chosen per block through the blockstate). A GeckoLib model has no such limit (animated machines use GeckoLib, see DESIGN.md). For a static machine larger than 3 × 3 × 3 the way is still open: ask the user before modelling it.
