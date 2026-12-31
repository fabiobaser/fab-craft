# Multiblocks

Multiblocks are made with Multiblocked2 (MBD2): structure and logic in its in-game editor or by the generator scripts, assets in Fab Core. The workflow is the skill `new-multiblock`.

## Principles

- They complement MDG: fill gaps in its chains instead of repeating its machines, and look like MDG and Mekanism (grey casings, colour only for function, the same port colours). Models and textures are our own.
- A new multiblock is first finished in the playground instance and only then moved into Fab Core. A definition in the instance wins over the one in the jar. Most definitions are in the instance's `ldlib2` folder, which is a link to `modpack/overrides/ldlib2`, so they are in the repository and in the exported pack.
- **From stage 4 on** formed machines keep their blocks visible, with no formed model: machines should be able to share walls and take hatches freely, which one model per controller cannot show. The look comes from the structure, the controller's front and effects.
- **Stages 1–3** keep GeckoLib models, share no walls and get no hatches.
- So that machines do not look alike, each has a shape of its own and mixes casings with other blocks, also of other mods, from the block palette below. There are no functional building blocks for now.
- Each controller has its own block model: one feature that names the machine, not the machine made smaller.
- Controllers have no auto IO; machines take and give through their hatches.
- Machine screen, settings and hatches work for every ID namespace in `data/<namespace>/fabcore/machine_namespaces.json`, so other mods can have machines (Fab Crops does).

## Block palette

Agreed with Fabio (2026-12-31): plain boxes of casing look alike, so every machine from stage 4 on gets a recognisable shape, and each block has one meaning in all machines. The shapes are in `machine_shapes.py` of the skill `new-multiblock`.

| Meaning | Block |
|---|---|
| Shell, shows the stage | casing of the stage |
| Heat; visible glow | Refractory Bricks; Magma Block |
| Electricity | copper blocks, Cut Copper Slabs |
| Electrodes | Graphite Block |
| Motors, gears, compressors | Industrial Iron (Create) |
| Drums, pressure vessels | Steel Block |
| Cold | Blue Ice |
| Windows | Glass; yellow only for the lithography |
| Posts | Metal Girder (Create) |
| Fumes | Exhaust Port |

- A machine is its casing and at most three further materials (the Exhaust Port does not count), and all of them can be made in its stage.
- No Magma Block before stage 5 (Fabio, 2026-12-31). Machines of stage 4 show heat with Refractory Bricks, openings and doors of casing.
- Existing blocks first. Blocks of our own (a glowing furnace window, an insulated cold panel) may replace Magma Block and Blue Ice later.
- Changing a shape breaks machines that stand in a world until they are rebuilt; that is accepted for this rework.
- **Open (Claude's choices):** Create's blocks have a vanilla block beside them (Iron Block, Iron Bars), because Create is optional; MDG's Radiator Core for waste heat is left out, because the recipe dump has no recipe for it; Smooth Quartz as the crystal of the Crystal Puller; a lying or second vessel may be Steel Casing.
- **Planned:** the machines from stage 4 on that are still boxes, once Fabio has seen the first seven in game.

## Machine screen

Mockup: [design/machine-ui](../design/machine-ui/README.md). One layout and one stylesheet (`lss/machine.lss`) for all machines.

- A look of its own instead of the vanilla one: a dark metal frame, light strips at the top and bottom, and the progress as a ring that pipes from the inputs lead into and pipes to the outputs leave. The ring makes the process clearer; percent and time left stand in it, and a click opens the recipes in EMI. It shows 0 % while idle, so there is always something to click.
- Nothing folds out: Machine, Hatches, Void, Redstone, Rotation and Energy are tabs at the top left with their name as text instead of an icon, and each changes the whole view of the screen. Each hatch in the Hatches view shows the items, fluids or chemicals in it in a middle row.
- The sprites come from a script ([make_textures.py](../design/machine-ui/make_textures.py)); change them there, not in the image.
- Void mode per kind (items, fluids, chemicals), recipe lock, power switch.
- Inputs stay in the hatches; the controller does not pull them in. A shared hatch then keeps feeding every machine, the controller's slots cannot fill with items no recipe wants, and each hatch adds capacity. Only energy is pulled in, for the energy bar.
- **Open (Claude's choices):** Rotation is such a tab too; a machine shows only the tabs it has a use for; the Energy view explains the use of an overclocked machine (circuits, speed, power, parallel recipes); the light strips show the status; one pipe for each kind of input; a line in the type colour on slots and tanks; one width for all machines.
- **Open (Claude's choices):** the four redstone modes of Mekanism; power switch and redstone must both allow work; Void destroys only what does not fit; a pulse allows one recipe; "max" in the Rotation view is Create's maximum speed and the network's capacity; the lock needs a running recipe.
- **Open:** a Structure tab ("missing blocks") would never show anything, since the screen opens only while formed; highlighting a hatch in the world from its row; JSON defaults for the settings.
- Every machine that takes rotation has the Rotation tab (Fabio, 2026-12-31). Fab Core sees it in the recipes, so a new machine needs no setting.

## Stamp Mill

- 1 deep, 5 high, 3 to 7 wide: 1 to 5 stamps as a repeated aisle. Each stamp runs one recipe and adds stress (4 su per RPM), always while the shaft turns, as with Create machines. At most 64 RPM.
- It works as fast as its Create input turns: a recipe is a number of strokes, not a time. The stamps fall one after another, like on a real cam shaft.
- Items go through the controller only. The rotation input has no recipe: the player places a plain Create shaft, which Fab Core swaps on forming. The input is hidden from creative tabs and EMI.

## Wooden Sluice

- Driven by Create rotation (early with a Hand Crank), no longer by holding right-click, because every click also opened its screen. Its output does not drop into the world.
- **Open:** whether to remove the hand-worked mechanic (`HandWorked`), which no Fab Core machine uses now.

## Clay Kiln

- 3 × 3 × 3 of Fire Bricks, forms without a catalyst, charcoal only. The smoke is a Photon effect, not part of the model. The Fire Brick recipe of the vanilla furnace stays.

## Screens and recipe pages

- A machine screen is built on the server and on the client, and its values are matched by their order. So whatever decides which tabs or labels a screen has must be the same on both sides. A client of a server has no data packs: send it the settings, as `RepeatedColumns` does.
- EMI pages are drawn like the machine screens (`RecipePages`) and show all a recipe takes: fuel, energy, rotation, chances, kept tools.
- The Hatches tab is there only if the pattern has room for a hatch; the Void tab has only the kinds of output the machine has.
- **Open (Claude's choice):** fuel is shown with one example fuel in the slot, all fuels are on the machine's own fuel page.

## Open

- MBD2 21.1.3 does not start on a dedicated server with EMI installed (`AEInterfaceSlot` loads a client class). `mixin/mbd2/LDLib2Mixin` works around it: on a dedicated server LDLib2 says that no recipe viewer is there. Game tests run with EMI since then. Not reported to MBD2 yet.
- **Not yet seen in game:** many generated machines have not been formed by the user; ask before you rely on one.
