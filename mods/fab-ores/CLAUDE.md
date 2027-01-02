# Fab Ores

Large ore veins and prospectors for Minecraft 1.21.1, NeoForge 21.1 and Java 21.

## Design decisions

[docs/DESIGN.md](docs/DESIGN.md) holds the decisions, with what is planned and open. The rules for it are those of Fab Crops (see its [CLAUDE.md](../fab-crops/CLAUDE.md), "Design decisions"): read it first, write decisions down in the same turn, mark assumptions as **Open** and unbuilt things as **Planned**, and keep out what the code already says.

## Rules

- The mod needs no other mod. EMI, JEI, JourneyMap and Calculator Cirrus are optional; use their classes only in `compat/emi`, `compat/jei`, `compat/journeymap` and `compat/cirrus`.
- The mod has layers but no veins. The veins of the pack are in `modpack/overrides/kubejs/data/fabcraft/fabores/vein` and come from `modpack/ore_veins/generate.py`.
- A vein must follow from the world seed and the data files alone. Never read or write another chunk while a chunk generates.
- The guide page is `ore_veins.md` in Fab Core's book, in `modpack/overrides/kubejs/assets/fabcore/guides`, because its tables are the pack's veins. Change it together with what players see.

## Data files

| File | Content |
|---|---|
| `data/<namespace>/fabores/layer/<name>.json` | a kind of rock with a grid of its own: dimension, blocks to replace, size of a grid cell (`Layer`) |
| `data/<namespace>/fabores/vein/<name>.json` | a vein: layer, weight, height, size, density, ores, color on maps (`Vein`) |
| `data/fabores/fabores/settings/default.json` | whether Minecraft's own large veins generate (`Settings`) |
| `data/<namespace>/data_maps/item/prospector.json` | range, display and costs of the prospectors, data map `fabores:prospector` (`Prospector`) |

A vein's name is the translation `ore_vein.<namespace>.<name>`, a layer's `fabores.layer.<namespace>.<name>`. KubeJS can hold all of these files in `kubejs/data`. Layers, veins and settings are read when a world is loaded and only apply to new chunks.

`/fabores place <vein>` puts a vein around the player, `/fabores locate <vein>` finds the nearest one.

## Commands

Run these in the repository root:

| Command | Purpose |
|---|---|
| `./gradlew :fab-ores:deploy` | Build the mod and replace the old version in the playground instance. Close Minecraft first. |
| `./gradlew :fab-ores:runGameTestServer` | Run the game tests without a window |
| `./gradlew :fab-ores:runGameTestServer -Pwithout_optional_mods` | The same without EMI and JourneyMap |
| `./gradlew :fab-ores:runClient` | Start a development client with EMI and JourneyMap |

## Code

All code is in `src/main/java/dev/fabmods/ores`; the Javadoc of each class says what it does and why.

| Package | Content |
|---|---|
| `vein` | the JSON formats, the grid that picks the veins (`VeinGrid`), their shape (`Shape`, `PlacedVein`), what a kind of vein is like (`VeinSample`), which ores are the same (`OreTypes`), the search in unexplored land (`VeinSearch`), the world generation feature, the list of generated veins |
| `prospecting` | the prospectors, and the veins a player knows |
| `client` | the screen of the Deep Scanner |
| `command` | `/fabores` |
| `mixin` | switches off Minecraft's own large veins |
| `compat/<mod>` | classes of optional mods are used only here |
| `compat/page` | the page of a vein; `compat/emi` and `compat/jei` only draw it (with both mods, only EMI does) |
| `gametest` | game tests, left out of the released jar |
