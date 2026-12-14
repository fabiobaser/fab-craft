# Extreme Crops

Crop breeding mod for Minecraft 1.21.1, NeoForge 21.1 and Java 21.

Read [docs/DESIGN.md](docs/DESIGN.md) before you change or add a mechanic. It holds all decisions about genomes, crop sticks, breeding and weeds, and marks what is built, planned and open. Update it in the same change when a decision or the state changes.

## Rules

- Make every mechanic configurable through JSON from the start. The mod must work well with KubeJS in a modpack.
- Code, configuration, in-game text and documentation are in English. Use the terms from the design document (Growth, Yield, Allele, ...) in German conversation too.
- Do not copy code or textures from CropsNH.
- Jade is optional. Use its classes only in `compat/jade`.

## Commands

| Command | Purpose |
|---|---|
| `./gradlew deploy` | Build the mod and replace the old version in the playground instance. Close Minecraft first. |
| `./gradlew runGameTestServer` | Run the game tests without a window |
| `./gradlew runClient` | Start a development client with Jade |

`deploy` needs the file `local.properties`, which is not in version control:

```properties
playground_mods_dir=C:/path/to/instance/mods
```

Raise `mod_version` in `gradle.properties` for each version that goes to the playground.

## Code

All code is in `src/main/java/dev/extremecrops`:

- `ModContent`: all registrations
- `genetics`: genes, alleles and how values are expressed; no Minecraft world access
- `crop/Crop`: the crop JSON format and registry
- `block`: the crop sticks; the block entity stores the planted crop and its genome
- `client`: draws the plant with the model of the crop's `plant` block
- `compat/jade`: the genome tooltip
- `gametest`: game tests, left out of the released jar

Data files are in `src/main/resources/data/extremecrops`.

## Checking a change

Add a game test for new behaviour and run `runGameTestServer`. For visual changes, also look at the result in the development client. To do that without manual input, add a temporary client tick handler in `gametest` that creates a world, performs the actions and saves a screenshot to `run/screenshots`. Remove it afterwards.
