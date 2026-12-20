# Fab Crops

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
- Fab Core, Multiblocked2 and LDLib2 are required (for the Managed Greenhouse, in `greenhouse`). Jade, EMI, GuideME and Mystical Agriculture are optional. Use their classes only in `compat/jade`, `compat/emi`, `compat/guideme` and `compat/mysticalagriculture`.
- When you build or change a mechanic, update the guide book pages in `assets/fabcrops/guides/fabcrops/guide` and the wiki pages in `apps/wiki/docs/fab-crops` in the same change. Both must always say the same (see the root `CLAUDE.md`).

## Commands

The build is shared with the other mods of this repository; see [../CLAUDE.md](../CLAUDE.md). Run these in the repository root:

| Command | Purpose |
|---|---|
| `./gradlew :fab-crops:deploy` | Build the mod and replace the old version in the playground instance. Close Minecraft first. |
| `./gradlew :fab-crops:runGameTestServer` | Run the game tests without a window |
| `./gradlew :fab-crops:runGameTestServer -Pwithout_optional_mods` | The same without Jade, EMI, Farmer's Delight and Mystical Agriculture, to test that the mod runs without its optional mods (GuideME stays: AE2, which Fab Core requires, needs it) |
| `./gradlew :fab-crops:runClient` | Start a development client with Fab Core, Jade, EMI, GuideME, Farmer's Delight and Mystical Agriculture |

Raise `mod_version` in `mods/fab-crops/gradle.properties` for each version that goes to the playground.

## Code

All code is in `src/main/java/dev/fabmods/crops`:

- `ModContent`: all registrations
- `genetics`: genes, alleles and how values are expressed; no Minecraft world access
- `crop`: the crop JSON format and registry, and the seed item
- `breeding`: what grows in crossed crop sticks, the forecast of it for the Crop Analyzer, and the crossbreeding recipe JSON format
- `analyzer`: the Crop Analyzer item and its menu; the screen is in `client` (`AnalyzerScreen`, with `GeneRow` for the table)
- `soil`: the soil values, and what items add to them
- `Settings`: the JSON settings that apply to all crops
- `block`: the crop sticks; the block entity stores the planted crop, its genome and progress and the soil values, and handles growth, breeding attempts and drops
- `greenhouse`: the Managed Greenhouse, a Multiblocked2 machine (`src/main/mbd2/managed_greenhouse`) that supplies the crop sticks in it; its screen part, and the supply logic without MBD2 (`GreenhouseService`)
- `client`: draws the plant with the model of the crop's `plant` block, and gives the seed item its look per crop
- `compat/jade`: the plant tooltip
- `compat/emi`: how EMI compares seeds, the Crop view (recipe of the harvest items) and the Crossbreeding view, which shows the 3D scene of `client/CrossbreedingScene` if LDLib2 provides one
- `compat/guideme`: the guide book item
- `compat/ldlib2`: `SetupScene`, the 3D scene of the crossbreeding setup for EMI; and an experiment, the Crossbreeding view built with the UI of LDLib2 (client command `/fabcropsui crossbreeding <recipe>`). The layout is `assets/fabcrops/ui/crossbreeding.xml`, which the LDLib2 editor can open; a copy in `<game dir>/ldlib2/assets/fabcrops/ui/` takes precedence, so editor changes show without a rebuild. The editor shows hierarchy and inspector only for UI templates, not for XML; a template `<game dir>/ldlib2/assets/ldlib2/resources/global/fabcrops_crossbreeding.ui.nbt` takes precedence over both XML files. It is made from the XML with `UITemplate.of(root, mc.lss)` plus the `<style>` text as built-in styles. LDLib2 2.2.51 reads translations as `<lang key="..."/>`, not `<translate>` as its docs say
- `compat/mysticalagriculture`: adds the built-in data pack with the crops of Mystical Agriculture when it is installed, and lists MA's crops for the game tests
- `gametest`: game tests, left out of the released jar

Data files are in `src/main/resources/data/fabcrops`. Crop files for other mods are in the namespace of that mod, for example `data/farmersdelight`.

The crops of Mystical Agriculture are not written by hand. The table `src/generator/mystical_agriculture.json` names the tier and families of each; the build task `generateMysticalAgriculture` (code in build-logic, `MysticalAgricultureGenerator`) makes the built-in data pack from it into `build/generated/mysticalAgriculture`. Change the table, not the generated files.

## Checking a change

Add a game test for new behaviour and run `:fab-crops:runGameTestServer`. For visual changes, also look at the result in the development client. To do that without manual input, add a temporary client tick handler in `gametest` that creates a world, performs the actions and saves a screenshot to `mods/fab-crops/run/screenshots`. Remove it afterwards.
