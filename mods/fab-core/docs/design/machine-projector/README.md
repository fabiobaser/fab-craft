# Machine Projector: mockup

Item that helps building multiblocks. Right-click in the air opens an LDLib2 screen with every valid Fab Core multiblock;
"Place Hologram" then puts a ghost of the chosen machine into the world. Open [index.html](index.html) in a browser
(interactive: search, choose a machine, layer modes, rotate by dragging; the second tab shows the placement in the world).

**Built** as proposed (see DESIGN.md for what differs: no "Missing only" or "Hatch spots" button, no Pin Materials).

Since 0.48.0 the screen has the look of the [machine screens](../machine-ui/README.md) ([mockup](mockup_dark_frame.png)); index.html
shows the old colours. "Creative Build" lies on the 3D view, because the toolbar has no room for it in a small window.

![In game](ingame.png)

## Screen

1. **Title**, same panel look as the [machine screens](../machine-ui/README.md).
2. **Machine list** (left) with a search bar: every multiblock of the namespace `fabcore`, sorted by stage, then name. The search matches name and stage. Row: icon, name, stage, size.
3. **Detail header**: name, size (W × H × D), stage, block count.
4. **3D view**: the real blocks of the machine; drag to rotate, two buttons for 90° steps, the mouse wheel zooms. The controller's front is marked.
5. **Layers**: one segment per layer, bottom up; modes *All*, *Up to* (this layer and below), *Only* (just this layer). The current layer is yellow. The view updates live.
6. **Blocks**: the blocks of what is shown, with counts.
7. **Toolbar**: **Place Hologram** (green), then the proposed *Clear*, *Missing only* and *Hatch spots* (dashed frame in the mockup).

## In the world

After a click on Place Hologram the screen closes and the player aims at a block; the hologram follows it. A right-click on a
block places it, Shift + right-click in the air removes the hologram, Shift + mouse wheel moves the shown layer. Blocks that already stand are solid, missing
ones are ghosts (if *Missing only* is on). Info and action bar as in the mockup.

## Open

- A "Pin Materials" button (blocks into EMI's recipe tree) was discussed and left out for now; see DESIGN.md.

- What happens after placing: the hologram stays until the machine forms, until the player removes it, or until the player leaves.
- How the controller's direction is chosen: the player's facing, or a button.
- The toolbar buttons beyond Place Hologram (Clear, Missing only, Hatch spots) are proposals.
- Whether the projector only shows blocks or also places them from the inventory (proposed: only shows).
