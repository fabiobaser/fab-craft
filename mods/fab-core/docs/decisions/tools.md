# Tools, guide, effects and sounds

## Metalworking Bench

Mockup: [design/metalworking-bench](../design/metalworking-bench/README.md). Recipes: `data/fabcore/recipe/metalworking/`.

- All our screens but the shop have the look of the [machine screens](multiblocks.md#machine-screen) (Fabio, 2026-12-31), so that they belong together.
- Makes metal parts by hand with no way to automate it (no block entity, no crafting recipes). A screen like the Stonecutter with a tool slot; one click per part, Shift-click for as many as possible.
- Hammer: plates, gears. File: rods, blades. Draw Plate: wires. One tier of copper tools with 128 uses, so the bench exists from stage 1.
- It gives less than the machines, so they stay worth building. All metals, steel, aluminium and titanium included; gear and blade only from ingots.
- **Open:** amounts per part, recipes of bench and tools.

## Fluid Ladle

- Liquids are carried by hand in stages 1 and 2 with an item of our own like Mekanism's Gauge Dropper (Fabio, 2026-12-31), because a bucket needs iron and only moves whole 1,000 mB, while an ingot is 144 mB. No early pipes of our own: these stages are hand work, and Create has pipes. Mekanism's dropper stays the bigger one for later.
- It exists from the end of stage 1 (fire bricks, copper plates and rod), and holds one full tank of the Smelting Pit.
- It carries Mekanism chemicals too, one content at a time (Fabio, 2026-12-31), and so also gases that are fluids, such as Compressed Air. Nothing radioactive, like Mekanism's own chemical tanks: emptying the ladle would make nuclear waste disappear.
- In a screen the left button takes up and the right one pours, on a block sneak + right-click does the one that fits (Fabio agreed). LDLib2's own click cannot: it always fills the held container first.
- The quests for molten copper, tin and bronze are advancements that count a ladle as well as a bucket.
- It can be emptied (Fabio, 2026-12-31): sneak + right-click anywhere but at a block with tanks, as with Mekanism's dropper. At a tank that is full nothing is lost, and for a moment after a click on a tank neither. Crafting the ladle alone empties it too.

## Machine Projector

Mockup: [design/machine-projector](../design/machine-projector/README.md).

- A list of all multiblocks with search, a 3D view by layer, and "Place Hologram". In creative mode a toggle "Creative Build" builds the machine, with the controller facing the player.
- No "Pin Materials" button for now (the blocks as a goal in EMI's recipe tree). EMI has no API for it; the way would be `dev.emi.emi.bom.BoM.setGoal` with a synthetic recipe, guarded in `compat/emi`. **Open:** whether it replaces the goal or adds favorites.
- **Open:** whether Creative Build respects the layer mode and can be undone; the hologram's position rules and when it goes; the recipe; the ghosts' look in JSON.

## Test command

- `/fabcore machines <stage>` builds all machines of a stage side by side on one level (Fabio, 2026-12-31), to test them in the game.
- Claude's choice, **Open**: it builds nothing if a block is in the way, so that a typing error destroys no base; the Orbital Anchor stands only in its first phase, in stage 4.

## World info overlay

- Our own overlay after the one of GregTech: New Horizons, instead of a mod (Fabio, 2027-01-02): Simple Text Overlay has six fixed rows and no chunk, so rows of our own would need code anyway. It is at the bottom right by default (Fabio).
- **Open:** which rows there are and which are on from the start is Claude's proposal. So is that the stages 1 to 3 count from the opening quest of their chapter, because only the stages 4 to 7 are stages of the quest book.
- The client settings are a `.toml` like those of Fab Ores, so that players can change them in the game; what the server tells and the list of stages are JSON.

## Guide book

- The guide answers "How does X work? How do I make Y?", the quest book "What do I have to do next?". So the guide explains mechanics and production lines and has no pages per stage; a stage is only named as a fact about a machine. Quests link to the page that explains their subject.
- Machines are grouped by what they do, the same in guide and wiki. The wiki's pages are made from the guide's at build time (Fabio, 2026-12-22), so there is one text. Every multiblock has a page: what it does and how the real process works, structure and formed machine in 3D, inputs, outputs, default recipes.
- The guide is the archive of the colony ship *Fabrica* (Fabio, 2026-12-22). "User Profile" and "Protocol 4718" (the rough way to the Orbital Anchor) stand above everything else; the exact progression stays in the quest book.
- The archive's voice is dry and exact: one or two sentences in a page's intro, never in instructions, tables or recipes. It addresses "you", calls itself "the archive", states only what is true of the real machine and knows nothing about magic. Rows on dragons, Ars Nouveau and Thaumaturge join "Entries not found" when the mods are in the pack.
- The scenes are generated by `guide_scenes.py` of the skill `new-multiblock`; run it again after a structure changes.
- **Open:** primitive machines have no formed renderer in the instance yet, so their formed scenes show only the controller.

## Effects

- Smoke and sparks are Photon effects, played by MBD2's Machine FX per state, named `fabcore:<machine>_<effect>`.

## Sounds

- A new sound needs only an entry in `sounds.json` and the `.ogg`; it goes into Fab Core right away, not into KubeJS assets. Names: `machine.<machine>`, subtitle `subtitles.fabcore.machine.<machine>`.
- Mono, about −20 LUFS, seamless loops. Made with ElevenLabs Sound Effects v3 by the user or Claude: `POST /v1/sound-generation`, `model_id` `eleven_text_to_sound_v3`, `loop` true, 30 s, `prompt_influence` 0.6; the key is in the user environment variable `ELEVENLABS_API_KEY`, on the Mac in the keychain under that name. Prompts: [sound-prompts.md](../sound-prompts.md). Raw clips: `Downloads/FabCraft Sounds`. The loops go in untouched, only mono and with adjusted gain.
- Ear protection works for machine sounds as MDG's Ear Defenders do for MDG's machines (volume × 0.2; data map `fabcore:ear_protection`).
- `MachineSounds` works around an MBD2 bug ([Multiblocked2#257](https://github.com/Low-Drag-MC/Multiblocked2/issues/257), fix [Multiblocked2#258](https://github.com/Low-Drag-MC/Multiblocked2/pull/258)). After the fix it is still needed for machines already working when they come into view.
- **Open:** some fire sounds stay quiet because ember pops limit the gain (Lime Kiln, Roasting Kiln, Smelting Pit, Clay Kiln, Jig Table, Kroll Reactor); a limiter would raise them.

## Recipe dump

- `/recipedump` replaces the RecipeDump mod; the wiki README describes the import.
- The imported recipe dump of the wiki (`apps/wiki/static/recipes/`) is always committed, so that the published wiki has it.
- **Open:** whether EMI's view of the machines replaces the wiki's `## Recipes` tables; the old RecipeDump jar in the Viewer instance clashes with Fab Core's command.
