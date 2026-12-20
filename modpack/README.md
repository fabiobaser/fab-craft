# FabCraft

The modpack is a CurseForge profile. Players import a new profile zip for each version.

| Path | Content |
|---|---|
| `manifest.json` | Minecraft and NeoForge version and every CurseForge mod (project and file ID); written by `gradlew syncModpack` |
| `modlist.md` | The same mods with names and links, to read in the Git diff |
| `overrides/` | `config/`, `defaultconfigs/` and `kubejs/` of the pack |
| `gradle.properties` | Name, author and version of the pack |
| `logo/` | The pack icon `fabcraft.png` (1024×1024) and `fabcraft-logo.html`, which draws it (render it with headless Edge, the command is at the top of the file). `fabcraft.bbmodel` is the 3D scene of the icon for Blockbench with the plugin Minecraft Title Generator; `fabcraft_bbmodel.py` generates it |
| `build.gradle` | The tasks `syncModpack` and `exportModpack` |

The playground instance is the CurseForge instance that `playground_mods_dir` in `local.properties` points to.
Its `config`, `defaultconfigs` and `kubejs` folders are junctions to `overrides/`, so changes made in the game
(FTB Quests editor, KubeJS, configs) land directly in the repository.

## Adding, updating or removing a mod

1. Do it in the CurseForge app, in the playground instance.
2. Run `./gradlew syncModpack` in the repository root. It reads `minecraftinstance.json` of the instance and writes
   `manifest.json` and `modlist.md`.
3. Commit both files.

## Duplicate materials

Several mods add the same metals and ores (Mekanism and Mekanism Diesel Generators: tin, aluminum, platinum, osmium,
lead, uranium, fluorite; Create: zinc, brass and sheets; AE2: silicon). FTB Materials replaces them with its own items:

- **World generation, drops and recipes:** its unifier (switches in `config/ftbmaterials-startup.snbt`) places the
  FTB Materials ore where another mod generates its ore, and swaps the items in loot and recipe outputs. It has no
  ore generation of its own, so the other mods' ore generation stays switched on.
- **The unifier DB** `config/ftbmaterials/unifier-db.json` says which item becomes which. FTB Materials does not build
  it on its own: without the file nothing is unified. After adding, updating or removing a mod with metals or ores,
  rebuild it in the playground instance (in a world with cheats) and commit it:
  ```
  /ftbmaterials dev build-unifier-db
  ```
- **Hiding the duplicates:** `kubejs/client_scripts/unification.js` hides every item of the DB from EMI, and
  `kubejs/startup_scripts/unification.js` removes them from the creative tabs listed in `UNIFIED_TABS`. Restart the
  game after rebuilding the DB.
- **No shortcuts:** metals and ores are processed in machines. `kubejs/server_scripts/unification.js` removes every
  recipe of FTB Materials except the storage recipes (nugget, ingot and block; raw ore and raw block), so no furnace
  recipes and no crafting of other forms (tiny dust, cluster). It also removes the furnace and blast furnace recipes of
  other mods whose input is a unified material, such as Mekanism's raw tin to tin ingot. Vanilla recipes stay.

## A version for the players

In Claude Code, `/publish-modpack` (optionally `patch`, `minor`, `major` or a version) does all of this.

1. Raise `modpack_version` in `gradle.properties`, commit and push.
2. Tag the commit `modpack-v<version>` and push the tag:
   ```powershell
   git tag modpack-v0.2.0; git push origin modpack-v0.2.0
   ```
   The GitHub Action `.github/workflows/modpack.yml` runs `gradlew exportModpack` and creates a GitHub Release with the zip.
   It fails if the tag does not match `modpack_version`. Without a tag, run it by hand (Actions > Modpack > Run workflow):
   the zip is then an artifact of the run.
3. Players download the zip from the release and import it in the CurseForge app: **Create Custom Profile > Import**.
   Each version is a new profile; they copy their worlds from `saves/` of the old profile.

`./gradlew exportModpack` builds the same zip locally in `build/modpack/FabCraft-<version>.zip`: `manifest.json`,
`overrides/` and our mod jars in `overrides/mods/`.

The CurseForge app downloads every mod of the manifest itself, also those that other launchers may not download
(Mekanism Diesel Generator, Nordlogix Automation).

## Setting up the junctions

Once per instance, in PowerShell, with the game closed (rename the old folders first so nothing is lost):

```powershell
$cf = 'C:\path\to\curseforge\Instances\<instance>'
foreach ($d in 'config','defaultconfigs','kubejs') { Rename-Item "$cf\$d" "$d.bak"; New-Item -ItemType Junction -Path "$cf\$d" -Target "$PWD\modpack\overrides\$d" }
```
