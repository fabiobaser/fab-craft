# Fab Core

Library mod for the other mods in this repository: items, blocks and systems that more than one mod could use, for example shared crafting items or a multiblock system. Minecraft 1.21.1, NeoForge 21.1 and Java 21. The build is shared; see [../CLAUDE.md](../CLAUDE.md).

## Design document

[docs/DESIGN.md](docs/DESIGN.md) holds the decisions about what Fab Core provides and marks what is built, planned and open. The rules for it are the same as for the design document of Extreme Crops:

- Read it before you discuss, change or add something.
- When the user makes or changes a decision, update it in the same turn, even if no code changes yet.
- When you build something, update its state (**Built**, **Planned**, **Open**) in the same change.
- Record only what the user agreed to. Mark your own assumptions and unanswered questions as **Open**.

## Rules

- Fab Core depends on no other mod of this repository. The other mods depend on it.
- Classes other mods use are an API: keep them stable, and when you change one, build and test every mod that uses it.
- Move something into Fab Core only when the user agrees that it is shared.

## Commands

| Command | Purpose |
|---|---|
| `./gradlew :fab-core:runGameTestServer` | Run the game tests without a window |
| `./gradlew :fab-core:runClient` | Start a development client with Fab Core alone |
| `./gradlew :fab-core:deploy` | Build the mod and replace the old version in the playground instance |
| `./gradlew :fab-core:importMultiblocks` | Copy the finished `fabcore:` recipe types and machines of Multiblocked2 from the playground instance into Fab Core |

## Code

All code is in `src/main/java/dev/fabmods/core`:

- `FabCore`: the mod class
- `ModContent`: all registrations (blocks, items, creative tabs)
- `multiblock`: `Mbd2Definitions` registers the Multiblocked2 recipe types and machines of `assets/fabcore/mbd2` with MBD2
- `gametest`: game tests, left out of the released jar

## Multiblocks

Multiblocked2 (MBD2) is a required dependency. Its recipe types (`.rt`), multiblocks (`.mb`) and single machines (`.sm`) are built in its in-game editor in the playground instance and then shipped in Fab Core; the design document says how.

1. Build or change it in the playground instance. Its ID (for a recipe type the registry name) must be `fabcore:<name>`. A copy in the instance wins over the one in Fab Core.
2. When it is finished, run `./gradlew :fab-core:importMultiblocks` (Minecraft may stay open). It copies every `fabcore:` definition and the resources it refers to into Fab Core and changes the references.
3. Run `./gradlew :fab-core:runGameTestServer`, then commit.

- Definitions: `assets/fabcore/mbd2/recipe_type/<name>.rt`, `assets/fabcore/mbd2/multiblock/<name>.mb` and `assets/fabcore/mbd2/machine/<name>.sm`. Every file there is registered.
- Block predicates and other LDLib2 resources they use: `assets/fabcore/mbd2/<kind>/`, referred to as `file(./ldlib2/assets/fabcore/mbd2/...)`. A reference to `ldlib2/resources/global` works only in the instance where it was made; the import fixes it.
- Models: `assets/fabcore/models/block/multiblock/<name>.json`, model location `fabcore:block/multiblock/<name>`, with the Blockbench file next to it. Textures: `assets/fabcore/textures/block/multiblock`.
- `MultiblockGameTests` checks that each machine is registered and that its shape loads.
