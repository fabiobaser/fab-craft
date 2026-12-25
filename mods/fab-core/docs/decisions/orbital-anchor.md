# Orbital Anchor

The large multiblock that is the gate between the tech stages and, in the end, the goal of the modpack. Concept with all phases and amounts: [artifact](https://claude.ai/artifact/3yUQkm2V9AHKbPFh4wFQXS), [mockup](https://claude.ai/artifact/1JWyrGwibWNQMtKBGRLskn). Built so far: phase 1, *Signal*. Code: package `anchor`; numbers: `data/fabcore/orbital_anchor/settings.json`; structure: `orbital_anchor.py` of the skill `new-multiblock`.

## Decided (Fabio)

- It is built after stage 4 and extended after stages 5, 6 and 7. Each time it takes items and energy and opens the next stage. Only blocks are added, nothing is torn down.
- The gate is a component that exists only in a **supply capsule** from the ship. Each capsule also holds some loot. It really lands in the world and has to be found, more precisely with each extension.
- A capsule can be called again, to build more machines out of its component.
- About 20 × 20 blocks from phase 1, and mostly not casings. Look and size of the mockup are approved.
- All phases together take 1T FE, the last one with at least 1 MFE/t. Fusion helps, but is not required.
- Phase 1 opens the **Cable Coater**, not the Electrolytic Cell, because every other electric machine needs its wire. Each component is used in two machines: the Power Regulator in the Cable Coater, then in the Electrolytic Cell.
- Loot is supplies and keepsakes, only ordinary seeds, never metals, circuits or parts of the next stage.
- The finale needs at least 5 MFE/t; phases 2 and 3 take 1G and 25G FE (**Planned**).

## How it is built

- **Charge without a recipe.** An MBD2 recipe loses progress without power, and an FE storage holds an `int`. So the Anchor counts for itself with `long`s and keeps the charge below the minimum; it only waits.
- **The minimum is what the hatches give**, so energy stores between generator and Anchor count.
- **No dead end.** A further capsule costs energy alone (5M FE), so a lost component can always be replaced. An unopened capsule never vanishes, is blast proof, and its place is on the Anchor's screen. Without dry natural ground in 16 chunks it comes down beside the Anchor.
- The controller item keeps phase, parts and charge.
- The target chunk loads in the background, so generating new land does not stop the server.
- The Power Regulator replaces the Redstone Control Module (Cable Coater) and the block of copper (Electrolytic Cell) in the controller recipes.
- The mast takes Create's Metal Girder or iron bars; the bars are for a game without Create.
- A structure check takes about 1 ms on the development Mac (game test `theAnchorForms`).

## Open

- Machines built before 0.30.0 keep working: an old world is past the gate without the Anchor.
- With more than two unopened capsules the screen lists only the two latest.
- Not yet seen in game: the smoke column from afar, the way to the capsule, whether 40 minutes with one Jumbo Dynamo feel right.
- Phases 2 to 4: components, blocks, how the structure check picks the plan of a phase.
