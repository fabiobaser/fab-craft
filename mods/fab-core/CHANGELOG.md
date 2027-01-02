# Changelog of Fab Core

## Unreleased

- All machines from stage 4 on have shapes of their own instead of plain boxes. Machines that already stand in a world must be rebuilt, except the Flotation Cell, Matte Smelter, Peirce-Smith Converter and Pressure Leach Vessel
- The Fab Core Guide has its own icon
- Machine screens have a new look: a dark metal frame with lights for the status, and a ring with pipes that shows the process
- Hatch screens have the same look, with lights in the colour of the hatch, what it holds in words, and Auto IO as a tab
- Hatches, Void, Redstone, Rotation and Energy are now tabs that change the whole machine screen; the hatch cards show what is inside, and the Energy tab explains overclocking
- The Metalworking Bench and the Machine Projector have the new look too
- Recipe pages in EMI look like the machine screens and show everything a recipe needs: fuel, energy, rotation, chances and tools that are kept
- With JEI instead of EMI, the recipes of the Metalworking Bench, the click on the progress of a machine, the recipe keys in the quest book and `/recipedump` work too
- Fixed: with JEI instead of EMI, recipe pages of machines stuck out of their frame
- The Hatches tab is only there on machines that take hatches, and the Void tab lists only what the machine makes
- Every machine that takes rotation has the Rotation tab, not only the Stamp Mill
- Fixed: a machine that was switched off ran again after its structure broke and formed again
- Fixed: on a server, the screens of machines driven by rotation showed wrong or no values
- Fixed: on a server, the screens of the ME hatches could not be opened, and Multiblocked2 kept a server with EMI from starting
- New: the Fluid Ladle carries up to 4,000 mB of a fluid or a Mekanism chemical between machines by hand, from the end of stage 1 on; sneak + right-click away from machines empties it
- New: an overlay in the bottom right corner shows position, chunk, biome, dimension, light and time. Claim, stage, FPS, TPS, ping, weather, moon, slime chunk and time played can be turned on, and corner, size and order changed, in the mod's settings
- For pack authors: `data/fabcore/world_info/settings.json` says which values of the server the overlay may show, and the stages of the modpack
- For pack authors: a phase of the Orbital Anchor can ask for up to nine different items instead of six
- For pack authors: the item predicate `fabcore:fluid` checks in advancements what a bucket, ladle or tank item holds
- For pack authors: `/fabcore machines <stage>` builds all machines of a stage side by side for testing; the block tags `fabcore:machines/stage_1` to `stage_7` say which
- Calculator Cirrus knows the machines with their time, energy, chemicals and chances, and that moulds and photomasks are kept
- For pack authors: Calculator Cirrus does not plan the items of the tag `fabcore:cirrus/not_made_with/<mod id>` with the recipes of that mod

## 0.45.2 (2026-12-30)

- First release on CurseForge
- Materials, casings, components, circuits and wafers for technical recipes
- Metalworking Bench, Machine Projector, Vending Machine and Orbital Anchor
- For pack authors: machine screen, overclocking, exhaust and Applied Energistics 2 support for Multiblocked2 machines
- Fixes for other mods: leaving a world no longer hangs at "Saving worlds", and FTB Ultimine Addition works on dedicated servers
