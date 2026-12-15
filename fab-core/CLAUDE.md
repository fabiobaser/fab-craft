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

## Code

All code is in `src/main/java/dev/fabmods/core`:

- `FabCore`: the mod class
- `ModContent`: all registrations (blocks, items, creative tabs)
- `gametest`: game tests, left out of the released jar
