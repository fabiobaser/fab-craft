# Orbital Anchor

The large multiblock that is the gate between the tech stages and, in the end, the goal of the modpack. Concept with all phases and amounts: [artifact](https://claude.ai/artifact/3yUQkm2V9AHKbPFh4wFQXS), [mockup](https://claude.ai/artifact/1JWyrGwibWNQMtKBGRLskn). All four phases are built. Code: package `anchor`; numbers: `data/fabcore/orbital_anchor/settings.json`; structure: `orbital_anchor.py` of the skill `new-multiblock`.

## Decided (Fabio)

- It is built after stage 4 and extended after stages 5, 6 and 7. Each time it takes items and energy and opens the next stage. Only blocks are added, nothing is torn down.
- The gate is a component that exists only in a **supply capsule** from the ship. Each capsule also holds some loot. It really lands in the world and has to be found, more precisely with each extension.
- A capsule can be called again, to build more machines out of its component.
- No capsule comes down by itself when a phase ends: the player calls it (after the play test of 2026-12-26).
- About 20 × 20 blocks from phase 1, and mostly not casings. Look and size of the mockup are approved.
- All phases together take 1T FE, the last one with at least 1 MFE/t. Fusion helps, but is not required.
- Phase 1 opens the **Cable Coater**, not the Electrolytic Cell, because every other electric machine needs its wire. Each component is used in two machines: the Power Regulator in the Cable Coater, then in the Electrolytic Cell.
- Loot is supplies and keepsakes, only ordinary seeds, never metals, circuits or parts of the next stage.
- The finale needs at least 5 MFE/t; phases 2 and 3 take 1G and 25G FE.
- The Heat Regulator is used in the Kroll Reactor, then in the Arc Furnace; the Process Computer in the Resin Reactor, then in the Lithography Stepper.
- The finale also takes 10,000 crops (wheat, carrots, potatoes, beetroot in any mix), one meal per settler.
- In the modpack each phase also takes a boss trophy and an item of a magic mod, see [stages.md](stages.md#expeditions-and-magic).

## How it is built

- **Charge without a recipe.** An MBD2 recipe loses progress without power, and an FE storage holds an `int`. So the Anchor counts for itself with `long`s and keeps the charge below the minimum; it only waits.
- **The minimum is what the hatches give**, so energy stores between generator and Anchor count.
- **No dead end.** A further capsule costs energy alone (5M FE), so a lost component can always be replaced. An unopened capsule never vanishes, is blast proof, and its place is on the Anchor's screen. Without dry natural ground in 16 chunks it comes down beside the Anchor.
- **The first capsule of a phase is free** (not decided by Fabio): the phase already paid for it. The Anchor keeps it as `free` until it is called, also in the controller item. Phases finished before 0.33.2 have none, their capsule already came down.
- **MBD2 forms a structure again on every state change** of one of its blocks, even if the block stays. The blinking lamp did that twice a second and took the texture off the extensions' casings. State changes of our own go through `FormedCasings.setQuietly`, and `FormedCasings.addPositions` names the blocks MBD2 does not know.
- A delivery with `"keep": true` only has to be seen: it counts and stays in the inventory or the hatch (0.45.0, for the last talisman of the modpack).
- The controller item keeps phase, parts and charge.
- **MBD2 checks only phase 1.** The blocks of phases 2 to 4 are checked by `AnchorExtensions`, once a second, from `assets/fabcore/orbital_anchor/extensions.json` (written by `orbital_anchor.py`). So a missing extension never breaks the machine: it only does not charge its phase, and still calls capsules. This replaces the idea of one MBD2 pattern per phase. Checking all three takes about 2 ms the first time (game test `theExtensionsTurnWithTheController`).
- The Machine Projector lists the Anchor once per phase. Creative Build of a later phase on a standing controller adds only the new blocks.
- Capsules come down as precisely as the last finished phase allows, also those of earlier phases: 150 to 300 blocks and roughly known, then 30 to 60 with the exact place, then on the landing pad. An emptied capsule on the pad gives way to the next; pipes and hoppers empty it.
- From phase 3 on the power goes through the High-Current Energy Hatch.
- **The ship** (`FabricaEntity`) is only drawn, 40 blocks of boxes with block textures. It is not saved; the Anchor keeps the time it began to come down and puts it back. It takes one minute and then hangs in the beam over the crown instead of standing on the ground, because nothing in a base has room for it.
- The Field Emitter (crown, 52 blocks) is new: 3 Carbon Composite, UV Emitter, Copper Coil and 4 titanium plates give 4.
- The target chunk loads in the background, so generating new land does not stop the server.
- The Power Regulator replaces the Redstone Control Module (Cable Coater) and the block of copper (Electrolytic Cell) in the controller recipes.
- The mast takes Create's Metal Girder or iron bars; the bars are for a game without Create.
- The lattice and the lamp have predicate files of their own names (since 0.33.1). Before, an old `blocks_create_metal_girder` from the MBD2 editor in the instance hid the one in the jar, and the mast took girders only.
- A structure check takes about 1 ms on the development Mac (game test `theAnchorForms`).

## Open

- Machines built before 0.30.0 (stage 5) and 0.32.0 (stages 6 and 7) keep working: an old world is past the gates without the Anchor.
- With more than two unopened capsules the screen lists only the two latest.
- Not yet seen in game: the smoke column from afar, the way to the capsule, whether 40 minutes with one Jumbo Dynamo feel right.
- Phases 2 to 4, the ship and the screen were only seen in the development client, not in the modpack: not with Create's girders, shaders or a real base.
- The capsule has no falling animation.
