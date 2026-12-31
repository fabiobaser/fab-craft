# Fab Ores: design decisions

## Why a mod of its own

- It replaces GTMOGS (GregTech Modern Ore Generation: Standalone), which seems unmaintained and has problems (Fabio, 2026-12-29).
- It is a mod of its own, not a part of Fab Core (Fabio, 2026-12-29). So it needs no other mod, and the prospectors moved here from Fab Core.

## Veins

- Veins are large and full of real ore blocks, for mining by hand (Fabio, 2026-12-28).
- They do not get larger with the distance to the spawn (Fabio, 2026-12-28).
- Each layer (kind of rock) has a grid, and each cell of it one vein, picked by weight. So the distance between veins is even, and only the ore is chance.
- A vein is computed from the world seed. Each chunk places only its own part, so no order of generation can cut a vein or reach into other chunks.
- The biome of a vein is looked up at height 64, so that cave biomes do not count.
- The mod brings layers but no veins, because the ores are those of the pack.

## Prospectors

- They grow with the stages (Fabio, 2026-12-28): a hammer from stage 2, an electric one from stage 5, the Deep Scanner from stage 7. The recipes of the last two need Fab Core.
- The hammer names the veins and a rough distance, but no direction, so the player has to walk. The electric one marks them on JourneyMap, on the large map and the minimap.
- Hammer and Electric Prospector ask a list of the veins that were really generated, not the grid. The grid would be wrong in chunks that are older than the mod or than a change of the veins. The list is saved with every save of the world, also with the chunks that a stopping server still finishes. Land that a mod only draws from the seed (Voxy SeedGen) does not count.
- The server saves the marks with the player, so they are the same on every computer.
- The Deep Scanner looks for one chosen ore in 33×33 chunks for a lot of FE. For land that does not exist yet it asks the grid, elsewhere the list. It reads from the disk whether a chunk exists, so it loads and generates none.
- Its screen also offers "All ores" (Fabio, 2026-12-31), which marks every vein in range, also the poor ones. It costs as much as one ore; `all_energy` in the data map changes that.
- The screen has the look of Fab Core's machine screens ([design/deep-scanner](design/deep-scanner/README.md)), but draws it itself, so that Fab Ores still needs no other mod.
- It leaves out veins that will lie in the void of the End or in a cave. It looks for rock at up to nine places around the middle, so it rather misses a vein than shows one that is not there: in a test world none was wrong, 5 of 34 were missing in the Nether and 2 of 20 in the End.
- Ores are the same if they share a tag `c:ores/<name>`. It marks only veins with at least a quarter (`min_share`) of the share that the best vein for this ore has. Without that, a search for copper would mark almost every vein.
- **Open:** ranges, costs and recipes are Claude's proposals.
- The player marks a vein as mined out by hand. The mod does not count the ore, because a vein is rarely emptied to the last block. Such a vein is gray on the large map and not on the minimap.
- The large map shows the true area of a vein, so that the player sees how large it is. Worlds save the shape since 0.2.0; an older vein gets a circle of its mean size.
- A right-click has all actions for a vein: waypoint, EMI page, mined out. They are entries in JourneyMap's own menu, so its entries stay.
- The EMI page measures the shares and the heights on sample veins instead of computing them from the settings, so it is right after every change of the shape.
- JourneyMap and not Ember's Atlas (2026-12-29): Fabio wants a button on the map that hides the veins, and only JourneyMap has one in its API.
