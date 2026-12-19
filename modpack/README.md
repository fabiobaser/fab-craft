# Fab Modpack

The modpack, described with [packwiz](https://packwiz.infra.link): one small `.pw.toml` file per mod from CurseForge,
plus the configuration that ships with the pack (`config/`, `defaultconfigs/`, `kubejs/`). No mod jars are in the repository.

| Path | Content |
|---|---|
| `pack.toml` | Name, version, Minecraft and NeoForge version |
| `index.toml` | Every file of the pack with its hash; `packwiz refresh` writes it |
| `mods/`, `shaderpacks/` | One `.pw.toml` per CurseForge file |
| `config/`, `defaultconfigs/`, `kubejs/` | Configuration of the pack |
| `scripts/` | Setup and pre-launch script of the development instance (not part of the pack) |

Our own mods (Fab Core, Fab Crops) are not in the pack yet. In the development instance they come from `gradlew :<mod>:deploy`.

## Tools

- packwiz: `go install github.com/packwiz/packwiz@latest` (needs Go 1.23 or newer; installs to `%USERPROFILE%\go\bin`)
- [Prism Launcher](https://prismlauncher.org)

## Adding a mod

Copy the link of the mod on curseforge.com and run in this folder:

```powershell
packwiz curseforge add https://www.curseforge.com/minecraft/mc-mods/<mod>
```

packwiz picks the newest file for Minecraft 1.21.1 and NeoForge and asks about missing dependencies. A specific file:
`packwiz curseforge add --addon-id <project id> --file-id <file id>`. Then start the development instance: the mod is installed
before the game starts. Commit the new `.pw.toml` and `index.toml`.

Other commands: `packwiz remove <name>`, `packwiz update <name>` (or `--all`), `packwiz list`.
Mods only for the client (shaders, Sodium, Iris, ...) get `side = "client"` in their `.pw.toml`.

### Mods that the CurseForge API does not hand out

Some authors forbid downloads outside the CurseForge app. packwiz-installer then stops with
"This mod is excluded from the CurseForge API" and the link to the file. Download it from there into the `mods` folder of the
instance; packwiz-installer accepts it if the hash matches. At the moment this applies to:

- Mekanism Diesel Generator
- Nordlogix Automation

## Development instance

`scripts/setup-dev-instance.ps1` creates the Prism instance "Fab Modpack Dev" (`%APPDATA%\PrismLauncher\instances\fab-modpack-dev`):

- Before every start, `scripts/prelaunch.ps1` serves this folder with `packwiz serve` and runs packwiz-installer, which brings the
  instance to the state of the repository: new mods are downloaded, removed ones deleted.
- `config/`, `defaultconfigs/` and `kubejs/` of the instance are junctions to this folder. Changes made in the game
  (FTB Quests editor, KubeJS, configs) land directly in the repository; `packwiz refresh` (or the next start) updates `index.toml`.
- `gradlew :<mod>:deploy` copies our own mods into its `mods` folder (`playground_mods_dir` in `local.properties`).
- `saves/`, `ldlib2/` and other state of the game stay only in the instance.

Create it once (from a PowerShell outside a sandboxed app, because it writes to `%APPDATA%`):

```powershell
.\scripts\setup-dev-instance.ps1 -CopyFrom "<game folder of an old instance>"
```

`-CopyFrom` copies saves, ldlib2, options and all mod jars from there, so the excluded mods are already in place.
To see the output of packwiz-installer in the console instead of its window:

```powershell
$env:INST_MC_DIR = "$env:APPDATA\PrismLauncher\instances\fab-modpack-dev\minecraft"; $env:INST_JAVA = (Get-Command java).Source; .\scripts\prelaunch.ps1 -NoGui
```
