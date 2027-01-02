# fab-mods

Monorepo for the mods of the modpack Fabrica: Minecraft 1.21.1, NeoForge 21.1 and Java 21. One folder per mod in `mods/`; each has its own `CLAUDE.md`. Read it before you work on that mod.

| Folder | Mod |
|---|---|
| [fab-core](mods/fab-core) | Fab Core: shared items, blocks and systems (such as multiblocks) for the other mods |
| [fab-crops](mods/fab-crops) | Fab Crops: crop breeding with genomes |
| [fab-ores](mods/fab-ores) | Fab Ores: large ore veins and prospectors |

Apps that are not mods are in `apps/`:

| Folder | App |
|---|---|
| [wiki](apps/wiki) | The official wiki of all mods: Docusaurus (React), English only. Its [README](apps/wiki/README.md) says how to write pages |

## Modpack

The modpack is in [modpack](modpack): a CurseForge profile. `manifest.json` lists the CurseForge mods, `overrides/` holds `config/`, `defaultconfigs/`, `kubejs/`, `ldlib2/` (the machine definitions) and `journeymap/icon/theme/` (the theme of the map) of the pack. Its [README](modpack/README.md) says how to add mods and export a version. Only CurseForge: no packwiz, no Prism or other launcher; players import a new profile zip for each version.

- The **playground instance** (master instance) is the CurseForge instance that `playground_mods_dir` points to. Its `config`, `defaultconfigs`, `kubejs`, `ldlib2` and `journeymap/icon/theme` folders are copies of `modpack/overrides/`, not links: a change in the repository is not in the instance, and the other way round, until the **Fab Launcher** brings it over.
- **Repository to instance:** change `modpack/overrides/` or a mod, and commit. The user then clicks "Update instance" in the Workbench of the Fab Launcher; it compares with the last commit, so uncommitted work does not show there. It also builds and installs our mods. Do not copy files into the instance yourself; tell the user what is waiting for them.
- **Instance to repository:** what the user changed in the game or the CurseForge app shows in the Workbench under "Not in repo". "Save to repo" commits what they tick, "Push" sends it. So `main` can get commits from the launcher while you work: stage by path, and leave no half-done change in `modpack/overrides/` uncommitted, because the launcher refuses such files.
- Mods of the pack are added, updated and removed in the CurseForge app, in the playground instance. "Save to repo" then writes `modpack/manifest.json` and `modpack/modlist.md`. Without the launcher, `./gradlew syncModpack` writes the same; commit both.
- `./gradlew exportModpack` builds our mods and the profile zip with them in `overrides/mods/`. A tag `modpack-v<version>` (matching `modpack_version` in `modpack/gradle.properties`) makes the GitHub Action `.github/workflows/modpack.yml` build it and attach it to a GitHub Release. The skill `publish-modpack` does the whole release: sync, raise the version, commit, push, tag, watch the Action.
- To have the changes of the instance checked and sorted into commits instead, use the skill `sync-instance`.

### `fab`: the launcher for agents

`fab.exe` is the Workbench without a window. It comes with the installed launcher: `%LOCALAPPDATA%\FabLauncher\current\fab.exe`. If that is missing, take `../fab-launcher/publish/fab.exe`, an own build in the checkout of `fab-launcher` next to this one. It knows the instance and the repository from the launcher. If both are missing, the user has no launcher on this computer: go on without it.

| Command | Purpose |
|---|---|
| `fab status` | What differs and which side changed it, the versions of our mods, whether Minecraft runs |
| `fab diff [name or folder ...]` | The changed lines |
| `fab mods [text]`, `fab releases`, `fab backups` | The mods of the instance, what is not released, the updates so far |
| `fab logs --errors`, `fab crash` | Errors of the last start; the newest crash report with the suspected mods |
| `fab update [name ...]`, `fab undo` | Bring the last commit into the instance with a backup, or take the last update back |
| `fab save <name ...> -m "Modpack: ..."` | Commit changes of the instance, and nothing else |
| `fab export` | Build the CurseForge zip of the last commit |

- Look as often as you like, for example `fab crash` before you ask the user what happened. `--json` gives stable fields. Exit codes: 0 done, 1 error, 2 wrong command line, 3 `status` or `diff` found differences (no failure), 4 refused and nothing written.
- `update`, `undo`, `save` and `export` only say what they would do, until `--yes` is there. **Use `--yes` with `update`, `undo` or `save` only if the user asked for it in this task.** Otherwise show the preview and leave the click to them. A yes in an earlier task does not count.
- A conflict needs its exact name and the side (`--take-repo`, `--take-instance`). The side is the user's decision.
- When it refuses (exit code 4), someone protects something: the game runs, another one writes, or the checkout has other changes. Tell the user; do not copy the files yourself instead.
- `update` builds our mods, which can take minutes: run it in the background.
- Push and release are not in `fab`: the user does them in the launcher, or invokes the skill for it.

## Releases of the mods

A mod is released on CurseForge only when the user says so, with the skill `release-mods`. Raising `mod_version` for the playground releases nothing.

- `mods/<mod>/CHANGELOG.md` is the text players read on CurseForge. When a change is something players or pack authors notice, add a line under `## Unreleased` in the same commit. No docs, tests or refactoring.
- A section `## <version>` in it is the signal for the GitHub Action `.github/workflows/mods.yml`: on a push to `main` it builds and uploads every mod whose `mod_version` has a section but no tag `<mod>-v<version>`, and sets the tag. So never add such a section outside a release.
- The upload is set up in `fabmods.neoforge-mod.gradle`; the relations (required and optional mods) are at the end of each mod's `build.gradle`. Change them together with `neoforge.mods.toml`.

## Claude Code plugin

The skills for releases are the plugin `fab-craft` in `.claude/skills/fab-craft`. Claude Code loads it by itself in a session started in the repository root: `/fab-craft:sync-instance`, `/fab-craft:release-mods`, `/fab-craft:publish-modpack`.

## Wiki

The wiki makes one guide from the guide books of all mods when it starts or builds: Fab Core's book is the top level, each other mod a chapter in it. It has no guide pages of its own. The wiki also reads mod names, versions, item names and icons from the mods themselves.

- Write only the guide book page (GuideME, in `mods/<mod>/src/main/resources/assets/<mod id>/guides/`, or in `modpack/overrides/kubejs/assets/` for what only the modpack has); never copy it into the wiki. The wiki README says what the wiki makes of GuideME's tags. Text must fit both: no "this book".
- When you build or change something players see, update its guide book page in the same change.
- A page about something new gets `since: "<version>"` in the front matter of its guide page; a new section of an existing page gets a line `<heading>: "<version>"` under `since_sections`. The game ignores both. Use the `mod_version` that will release it. The wiki's badge then shows "Coming in version ..." until that version is in `gradle.properties`.
- Every item gets a generated item page with **Made by** and **Used in**. Machine recipes for it come from the `## Recipes` tables of the machine pages, so keep those tables in the format the wiki README describes.
- The Recipe Viewer (`/recipes`) and the item pages read a recipe dump of the playground instance, which `npm run import-recipes` copies into `apps/wiki/static/recipes/`. That folder is always committed, because the published wiki needs it: after every new dump, import it and commit the folder. Fab Core's `/recipedump` writes it; its format is in `apps/wiki/src/lib/recipe-viewer/dump.ts`.
- Run `npm run build` in `apps/wiki` to check the pages; it fails on broken links.

## Build

All mods share one Gradle build:

- `settings.gradle`: lists the mods (`include '<folder>'`) and points each to `mods/<folder>`
- `gradle.properties`: Gradle settings and the versions all mods share (Minecraft, NeoForge, Parchment, other mods of the modpack)
- `build-logic/src/main/groovy/fabmods.neoforge-mod.gradle`: the shared setup (ModDevGradle, runs, `neoforge.mods.toml` template, game tests left out of the jar, `deploy`). Change things that apply to every mod here, not in a mod's `build.gradle`.
- `build-logic/src/main/java/dev/fabmods/build`: Java code for build tasks, such as the import of Multiblocked2 machines. Its unit tests run with `./gradlew -p build-logic test`.
- `mods/<mod>/gradle.properties`: `mod_id`, `mod_name`, `mod_version`, `mod_group_id`, and the CurseForge project
- `mods/<mod>/build.gradle`: applies `fabmods.neoforge-mod` and adds the mod's own dependencies

### Adding a mod

1. Create `mods/<folder>/` with `build.gradle` (`plugins { id 'fabmods.neoforge-mod' }`), `gradle.properties`, `CHANGELOG.md` and `src/main/templates/META-INF/neoforge.mods.toml`.
2. Put game tests in the package `<mod_group_id>.gametest`.
3. Add `include '<folder>'` to `settings.gradle` and a row to the table above.

### Using Fab Core in a mod

Something that more than one mod could use belongs in Fab Core, not in the mod. A mod that uses it adds to its `build.gradle`:

```groovy
dependencies {
    implementation project(':fab-core')
}
```

and a `required` dependency on `fabcore` to its `neoforge.mods.toml`. The development runs then load the Fab Core jar as a mod, so run `:<mod>:runClient` after changes to Fab Core as usual; Gradle rebuilds it first.

## Commands

Run them in the repository root; `<mod>` is the folder name in `mods/`, for example `fab-crops`.

| Command | Purpose |
|---|---|
| `./gradlew :<mod>:deploy` | Build the mod and replace the old version in the playground instance, also with uncommitted changes. Close Minecraft first. For committed changes the Fab Launcher does it. |
| `./gradlew :<mod>:runGameTestServer` | Run the game tests of the mod without a window |
| `./gradlew :<mod>:runClient` | Start a development client with the mod |
| `npm start --prefix apps/wiki` | Start the wiki on http://localhost:3000 (run `npm install --prefix apps/wiki` once) |
| `npm run build --prefix apps/wiki` | Build the wiki and check its links |
| `npm run import-recipes --prefix apps/wiki` | Import the playground's recipe dump (Fab Core's `/recipedump`) for the wiki's Recipe Viewer and item pages |
| `./gradlew syncModpack` | Write the mods of the playground instance to `modpack/manifest.json` and `modpack/modlist.md` |
| `./gradlew exportModpack` | Build the CurseForge profile zip of the modpack in `modpack/build/modpack/` |
| `./gradlew build` | Build all mods |
| `./gradlew :<mod>:publishCurseforge -Pdry_run` | Print what a release of the mod would upload to CurseForge; without `-Pdry_run` only the GitHub Action runs it |

`deploy` needs the file `local.properties` in the repository root, which is not in version control:

```properties
playground_mods_dir=C:/path/to/curseforge/Instances/<instance>/mods
```

On macOS the path is `/Users/<user>/Documents/curseforge/minecraft/Instances/<instance>/mods`. Spaces in it need no escaping.

Raise `mod_version` in `mods/<mod>/gradle.properties` for each version that goes to the playground.

## Rules for all mods

- Make every mechanic configurable through JSON from the start. The mods must work well with KubeJS in a modpack.
- Code, configuration, in-game text and documentation are in English.
- Optional mods are `compileOnly` plus `localRuntime`, and their classes are used only in the mod's `compat/<mod>` packages.
- Add a game test for new behaviour and run `runGameTestServer`.
