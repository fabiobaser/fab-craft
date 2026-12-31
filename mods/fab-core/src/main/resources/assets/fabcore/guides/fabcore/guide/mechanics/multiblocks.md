---
navigation:
  parent: mechanics.md
  title: Building Multiblocks
  icon: fabcore:machine_projector
  position: 1
since_sections:
  The Machine Projector: "0.16.0"
  All Machines of a Stage: "0.49.0"
---

# Building Multiblocks

The archive holds a plan of every machine. A machine is nothing but its blocks in the right places.

1. Build the structure that the machine's page shows. Blocks marked as free may be anything, also air.
2. Place the controller (the machine item, for example <ItemLink id="fabcore:jaw_crusher" />) where the page shows.
   Unless the page says otherwise, it is the middle block of the front bottom row, facing outwards.
3. The machine forms by itself. No tool or catalyst is needed. When it is formed, a machine of stages 1 to 3 shows its
   own model, which moves while the machine works; from stage 4 on the blocks stay as they are, and the casings join
   up so that a frame runs only round the whole machine.
4. Right-click the controller, or any block of the formed machine, to open its screen. The screen only opens when the
   machine is formed.

You can put items into the controller by hand. Pipes, cables and hoppers connect to it too, and from stage 4 on to
[hatches](hatches.md), which may replace any casing block of the machine. The machine's page shows its structure in 3D.

## The Machine Projector

The <ItemLink id="fabcore:machine_projector" /> shows a ghost of a machine in the world, so you do not have to look the
structure up while you build.

1. Right-click in the air with it. A screen opens with a list of every multiblock of Fab Core. Type in the search bar to
   find one by name or stage.
2. Choose a machine. You see its blocks in 3D (drag to turn, mouse wheel to zoom), its size and the blocks it needs.
3. The layers: **All** shows every layer, **Up to** the chosen layer and all below it, **Only** just that layer. Click a
   layer or use the arrows. The view and the list of blocks follow at once.
4. Press **Place Hologram**. The screen closes; right-click a block. The controller of the hologram goes to the block
   beside the face you clicked and faces you, with the lowest layer at that height. Right-click your own controller
   instead and the hologram takes its place and its direction.
5. Blocks that are still missing show as ghosts. Where a block of the wrong kind stands, it is outlined in red. A block
   that stands correctly disappears from the hologram, and a hatch may stand where the hologram shows a casing. When
   the machine is complete, the hologram vanishes by itself.

Hold **Shift** and turn the mouse wheel to move the layer of the placed hologram. **Shift + right-click** in the air, or
the **Clear** button, removes it. The hologram is only a picture: the projector places no blocks.

In creative mode the screen has a **Creative Build** switch. With it on, the button reads **Build Machine** and the
click on a block builds the whole machine at once, whatever layers are shown. The controller faces you. Blocks that
stand where the machine goes are replaced.

## All Machines of a Stage

For testing, operators can type `/fabcore machines 4`. It builds every machine of stage 4 side by side in front of you, whole,
on the height you stand on and facing you. The area must be free: if a block is in the way, the command names it and
builds nothing. The block tags `fabcore:machines/stage_1` to `stage_7` say which machines a stage has.
