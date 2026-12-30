# Multiblocks

Multiblocks are made with Multiblocked2 (MBD2): structure and logic in its in-game editor or by the generator scripts, assets in Fab Core. The workflow is the skill `new-multiblock`.

## Principles

- They complement MDG: fill gaps in its chains instead of repeating its machines, and look like MDG and Mekanism (grey casings, colour only for function, the same port colours). Models and textures are our own.
- A new multiblock is first finished in the playground instance and only then moved into Fab Core. A definition in the instance wins over the one in the jar. Most definitions are in the instance's `ldlib2` folder, which is a link to `modpack/overrides/ldlib2`, so they are in the repository and in the exported pack.
- **From stage 4 on** formed machines keep their blocks visible, with no formed model: machines should be able to share walls and take hatches freely, which one model per controller cannot show. The look comes from the structure, the controller's front and effects.
- **Stages 1–3** keep GeckoLib models, share no walls and get no hatches.
- So that machines do not look alike, patterns mix casings with other blocks, also of other mods. There are no functional building blocks for now; which blocks is chosen per machine.
- Each controller has its own block model: one feature that names the machine, not the machine made smaller.
- Controllers have no auto IO; machines take and give through their hatches.
- Machine screen, settings and hatches work for every ID namespace in `data/<namespace>/fabcore/machine_namespaces.json`, so other mods can have machines (Fab Crops does).

## Machine screen

Mockup: [design/machine-ui](../design/machine-ui/README.md). One layout and one stylesheet (`lss/machine.lss`) for all machines.

- No progress arrow, only text (percent and time left), which opens the recipes in EMI. It shows 0 % while idle, so there is always something to click.
- Side panels: Hatches, Void, Redstone on the right; Rotation above Energy on the left.
- Void mode per kind (items, fluids, chemicals), recipe lock, power switch.
- Inputs stay in the hatches; the controller does not pull them in. A shared hatch then keeps feeding every machine, the controller's slots cannot fill with items no recipe wants, and each hatch adds capacity. Only energy is pulled in, for the energy bar.
- **Planned:** a look of its own instead of the vanilla one ([mockup](../design/machine-ui/mockup_dark_frame.png), still being refined): a dark metal frame, light strips at the top and bottom, and the progress as a ring that lines from the inputs lead into and lines to the outputs leave. The ring makes the process clearer; it takes the place of the text without an arrow.
- **Planned:** nothing folds out any more: Hatches, Void, Redstone and Energy are tabs at the top left with their name as text instead of an icon, and each changes the whole view of the screen (mockups: [Hatches and Void](../design/machine-ui/mockup_views.png), [Redstone](../design/machine-ui/mockup_redstone.png), [Energy](../design/machine-ui/mockup_energy_rotation.png)). Each hatch in the Hatches view shows the items, fluids or chemicals in it in a middle row ([mockup](../design/machine-ui/mockup_hatches.png)).
- **Open (Claude's choices in the mockup):** the tabs stand on the left edge of the frame; Rotation is such a tab too; a machine shows only the tabs it has a use for (no Hatches without hatches); the Energy view explains the use of an overclocked machine: circuits, speed, power and parallel recipes ([mockup](../design/machine-ui/mockup_energy_overclocking.png)).
- **Open (Claude's choices in the mockup):** the light strips show the status (orange works, red no power, dark idle), one line for each kind of input, a line in the type colour on slots and tanks, one width for all machines.
- **Open (Claude's choices):** the four redstone modes of Mekanism; power switch and redstone must both allow work; Void destroys only what does not fit; a pulse allows one recipe; "max" in the Rotation panel is Create's maximum speed and the network's capacity; the lock needs a running recipe.
- **Open:** a Structure tab ("missing blocks") would never show anything, since the screen opens only while formed; highlighting a hatch in the world from its row; JSON defaults for the settings; whether hatch screens use the stylesheet.
- **Not tried in game:** the effects of void, redstone and lock on a running machine; the Rotation tab and its su values.

## Stamp Mill

- 1 deep, 5 high, 3 to 7 wide: 1 to 5 stamps as a repeated aisle. Each stamp runs one recipe and adds stress (4 su per RPM), always while the shaft turns, as with Create machines. At most 64 RPM.
- It works as fast as its Create input turns: a recipe is a number of strokes, not a time. The stamps fall one after another, like on a real cam shaft.
- Items go through the controller only. The rotation input has no recipe: the player places a plain Create shaft, which Fab Core swaps on forming. The input is hidden from creative tabs and EMI.

## Wooden Sluice

- Driven by Create rotation (early with a Hand Crank), no longer by holding right-click, because every click also opened its screen. Its output does not drop into the world.
- **Open:** whether to remove the hand-worked mechanic (`HandWorked`), which no Fab Core machine uses now.

## Clay Kiln

- 3 × 3 × 3 of Fire Bricks, forms without a catalyst, charcoal only. The smoke is a Photon effect, not part of the model. The Fire Brick recipe of the vanilla furnace stays.

## Open

- MBD2 21.1.3 does not start on a dedicated server with EMI installed (`AEInterfaceSlot` loads a client class), so a modpack server would fail too, and game tests run without EMI. Not reported to MBD2 yet.
- **Not yet seen in game:** many generated machines have not been formed by the user; ask before you rely on one.
