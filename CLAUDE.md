# Extreme Crops

Crop breeding mod for Minecraft 1.21.1, NeoForge 21.1 and Java 21.

## Design document: the memory of the mod logic

[docs/DESIGN.md](docs/DESIGN.md) is the single source of truth for how the mod works. It holds all decisions about genomes, crop sticks, breeding and weeds, and marks what is built, planned and open.

- Read it before you discuss, change or add a mechanic.
- When the user makes or changes a decision about the mod logic, update it in the same turn, even if no code changes yet. Do not wait for a reminder.
- When you build something, update its state (**Built**, **Planned**, **Open**) and the roadmap in the same change.
- Replace outdated statements instead of adding a second version next to them.
- Record only what the user agreed to. Mark your own assumptions and unanswered questions as **Open**.
- If the code and the document disagree, tell the user and ask which one is right.

## Screen mockups

Screens are designed together with the user before they are built. The mockups are in [docs/design](docs/design), one folder
per screen with a README. Read it before you change a screen or design a new one, and add new mockups there.

## Rules

- Make every mechanic configurable through JSON from the start. The mod must work well with KubeJS in a modpack.
- Code, configuration, in-game text and documentation are in English. Use the terms from the design document (Growth, Yield, Allele, ...) in German conversation too.
- Do not copy code or textures from CropsNH.
- Jade, EMI and GuideME are optional. Use their classes only in `compat/jade`, `compat/emi` and `compat/guideme`.
- When you build or change a mechanic, update the guide book pages in `assets/extremecrops/guides/extremecrops/guide` in the same change.

## Commands

| Command | Purpose |
|---|---|
| `./gradlew deploy` | Build the mod and replace the old version in the playground instance. Close Minecraft first. |
| `./gradlew runGameTestServer` | Run the game tests without a window |
| `./gradlew runGameTestServer -Pwithout_optional_mods` | The same without Jade, EMI, GuideME and Farmer's Delight, to test that the mod runs alone |
| `./gradlew runClient` | Start a development client with Jade, EMI, GuideME and Farmer's Delight |

`deploy` needs the file `local.properties`, which is not in version control:

```properties
playground_mods_dir=C:/path/to/instance/mods
```

Raise `mod_version` in `gradle.properties` for each version that goes to the playground.

## Code

All code is in `src/main/java/dev/extremecrops`:

- `ModContent`: all registrations
- `genetics`: genes, alleles and how values are expressed; no Minecraft world access
- `crop`: the crop JSON format and registry, and the seed item
- `breeding`: what grows in crossed crop sticks, the forecast of it for the Crop Analyzer, and the crossbreeding recipe JSON format
- `analyzer`: the Crop Analyzer item and its menu; the screen is in `client` (`AnalyzerScreen`, with `GeneRow` for the table)
- `soil`: the soil values, and what items add to them
- `Settings`: the JSON settings that apply to all crops
- `block`: the crop sticks; the block entity stores the planted crop, its genome and progress and the soil values, and handles growth, breeding attempts and drops
- `client`: draws the plant with the model of the crop's `plant` block, and gives the seed item its look per crop
- `compat/jade`: the plant tooltip
- `compat/emi`: how EMI compares seeds, and the crossbreeding view
- `compat/guideme`: the guide book item
- `gametest`: game tests, left out of the released jar

Data files are in `src/main/resources/data/extremecrops`. Crop files for other mods are in the namespace of that mod, for example `data/farmersdelight`.

## Checking a change

Add a game test for new behaviour and run `runGameTestServer`. For visual changes, also look at the result in the development client. To do that without manual input, add a temporary client tick handler in `gametest` that creates a world, performs the actions and saves a screenshot to `run/screenshots`. Remove it afterwards.
