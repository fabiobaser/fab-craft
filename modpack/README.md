# Fabrica

The modpack is a CurseForge profile. Players import a new profile zip for each version.

| Path | Content |
|---|---|
| `manifest.json` | Minecraft and NeoForge version and every CurseForge mod (project and file ID); written by `gradlew syncModpack` |
| `modlist.md` | The same mods with names and links, to read in the Git diff |
| `overrides/` | `config/`, `defaultconfigs/`, `kubejs/`, `ldlib2/` and `journeymap/icon/theme/` of the pack |
| `journeymap_theme/` | Draws the theme of the map, see [Map](#map) |
| `gradle.properties` | Name, author and version of the pack |
| `logo/` | The pack icon `fabrica.jpeg` (2048×2048), made by Fabio. The other files belong to the earlier icon with the grass block: `fabrica-logo.html` draws it (the render command is at the top of the file), `fabrica.bbmodel` is its 3D scene for Blockbench with the plugin Minecraft Title Generator; `fabrica_bbmodel.py` generates it |
| `curseforge/` | The page of the CurseForge project, which is called "Fabrica: Protocol 4718" because "Fabrica" was taken: `overview.md` is the text for the Description tab, `fabrica-logo.png` the logo. The export also puts it into the zip as the picture of the profile. In the game and in the zip the pack is still "Fabrica" |
| `build.gradle` | The tasks `syncModpack` and `exportModpack` |

The playground instance is the CurseForge instance that `playground_mods_dir` in `local.properties` points to.
Its `config`, `defaultconfigs`, `kubejs`, `ldlib2` and `journeymap/icon/theme` folders are copies of `overrides/`. The Fab Launcher (Dev Mode, page Workbench) compares
them with the last commit and brings changes over, in both directions:

- **Missing in instance:** committed here, but not in the instance yet. "Update instance" writes it there and installs our own mods.
- **Not in repo:** changed in the game (quest book editor, KubeJS, configs, machine editor) or in the CurseForge app. "Save to repo"
  commits what is ticked, "Push" sends the commits to GitHub.
- **Changed on both sides:** choose for each file which version both sides get.

What belongs only to this computer, such as window sizes, can be ignored in the Workbench.

## Adding, updating or removing a mod

1. Do it in the CurseForge app, in the playground instance.
2. Tick it in the Workbench of the Fab Launcher and click "Save to repo". It writes and commits `manifest.json` and `modlist.md`.

Without the launcher, `./gradlew syncModpack` in the repository root reads `minecraftinstance.json` of the instance and writes both files;
commit them. In Claude Code, `/fab-craft:sync-instance` checks and sorts all changes of the instance before it commits them.

## Voxy

Voxy draws the land you have explored far beyond the render distance. It is only on the client; a server needs nothing. It is a Fabric
mod for newer versions of Minecraft, and the mod Roxy loads it on NeoForge 1.21.1. Roxy is an ordinary CurseForge mod of the pack.

Voxy itself is only on Modrinth. `exportModpack` downloads it, checks its SHA-512 and puts it into `overrides/mods/`, but only if Roxy
is in `manifest.json`. The version is fixed in `build.gradle`, because each version of Roxy works with one version of Voxy only: check
Roxy's page before you update either. In the playground instance the jar is put into `mods/` by hand:
[voxy-0.2.16-beta+1.21.11.jar](https://modrinth.com/mod/voxy/version/H3w2nVdU).

Voxy's author allows it in modpacks if the pack links to [its page on Modrinth](https://modrinth.com/mod/voxy) and uses a file from
there, no unofficial port. The link is in the credits of `curseforge/overview.md`; keep it there.

## Loaded chunks

FTB Chunks lets players claim chunks and keep them loaded. `overrides/config/ftbchunks-world.snbt` differs from the defaults of the
mod in three values: `force_load_mode: "always"`, because by default the chunks unload when nobody of the team is online,
`max_force_loaded_chunks: 100` for each player (default 25), and `require_game_stage: true`. Nobody gets that stage, so the map and the
minimap of FTB Chunks stay off and M opens JourneyMap; the claim window still works. A changed limit reaches a player at the next
login. A party gets the highest limit of one member, not the sum. `ftbchunks-client.snbt` switches off the death waypoints, because
JourneyMap sets its own.

JourneyMap Integration draws the claims on the fullscreen map of JourneyMap. Its claiming mode (the grid button on the right) hatches
the loaded chunks up to 7 chunks around the player: left click claims, right click unclaims, with Shift they load and unload. The mod
is only for the client, so it is in `server/client-only.txt`.

## Machines

`overrides/ldlib2/assets` holds the Multiblocked2 definitions of Fab Core's machines: multiblocks (`.mb`), hatches (`.sm`), Create
inputs (`.cm`), recipe types (`.rt`) and the predicates and renderers they use. Without this folder the game knows neither the
machines nor their recipes, and a world opened without it loses the machines placed in it. The Vending Machine and the Orbital Anchor
are in the jar of Fab Core and the Managed Greenhouse in the jar of Fab Crops. They must not be here too, because a definition in this
folder wins over the one in a jar.

WorldEdit and WE Assist are only tools for testing: switch them off in the CurseForge app before `syncModpack`.

## Main menu, loading screens and pause menu

FancyMenu draws the main menu: the layout is `overrides/config/fancymenu/customization/fabrica_title_screen.txt`, its pictures and
the lines of the ship's archive (`archive_lines.txt`, one is shown at random) are in `overrides/config/fancymenu/assets/fabrica/`.
Ctrl+Alt+C in the game shows FancyMenu's editor bar, which is off for players. The settings buttons of other mods stand in a column
to the right of the menu: Create, Gadgets & Gizmos and Dungeon Config in the main menu; Create, Gadgets & Gizmos and Profet's Settings
in the pause menu. Dungeon Config draws its button itself, so its pictures in the look of the menu are in
`overrides/kubejs/assets/dungeonconfig/`.

The other `fabrica_*.txt` layouts in the same folder give these screens the same picture and column: the loading screen at the start
of the game (`game_loading`, drawn by Drippy Loading Screen), entering a world or server (`level_loading`, `receiving_level`,
`message`, `progress`, `connect`), a lost connection (`disconnected`) and the pause menu (`pause_screen`). The pause menu leaves out
Mojang's feedback and bug report buttons. FancyMenu knows some buttons only by numbers that come from their original position:

| Button | Main menu | Pause menu |
|---|---|---|
| Create | `376306` | `374300` |
| Gadgets & Gizmos | `352306` | `350300` |
| Profet's Settings | | `606324` |
| "Mods" | | `398348` |

If a mod update moves one, or `ButtonRow` or `ButtonOffsetX` in `create-client.toml` changes, the button leaves the column: look up its
new number in the editor. A screen only uses its layout if its
class is listed in `overrides/config/fancymenu/customizablemenus.txt`.

## Map

JourneyMap has the theme "Fabrica" in the look of our machine screens: `overrides/journeymap/icon/theme/fabrica/`. It covers the minimap
and the buttons of the big map, also those of JourneyMap Integration for claims; JourneyMap's options and waypoint screens cannot have
a theme. `journeymap_theme/make_theme.py` draws all pictures and writes the JSON, with the icons from `icons.txt`. Change these two and run

```powershell
python modpack/journeymap_theme/make_theme.py modpack/overrides/journeymap/icon/theme
```

`default.theme.config` next to it makes it the theme of new players. Whoever has played before keeps the theme in their
`journeymap/config`, and changes it with "UI Theme" at the bottom left of the big map. The rest of the folder `journeymap` are
the maps and settings of the player: never add it to `overrides/`. JourneyMap writes its own themes next to ours; `.gitignore` leaves them out.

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
- **Hiding the duplicates:** `kubejs/client_scripts/unification.js` hides every item of the DB from JEI, and
  `kubejs/startup_scripts/unification.js` removes them from the creative tabs listed in `UNIFIED_TABS`. Restart the
  game after rebuilding the DB.
- **No shortcuts:** metals and ores are processed in machines. `kubejs/server_scripts/unification.js` removes every
  recipe of FTB Materials except the storage recipes (nugget, ingot and block; raw ore and raw block), so no furnace
  recipes and no crafting of other forms (tiny dust, cluster). It also removes the furnace and blast furnace recipes of
  other mods whose input is a unified material, such as Mekanism's raw tin to tin ingot.
  Create's crushed ores of the unified metals (`create:crushed_raw_osmium`, `_zinc`, ...) are gone from every recipe:
  no crushing or milling into them, no smelting, blasting or washing out of them.
- **Iron, copper and gold:** `kubejs/server_scripts/metal_shortcuts.js` removes vanilla's furnace recipes of their ores,
  the metal out of Create's crushing and washing (also from gravel, sand and tuff), and the furnace recipes of Neo
  Vitae's dusts and Thaumaturge's clusters, which melt in Fab Core's machines instead. A furnace still makes one iron
  nugget out of a raw iron, because the first shafts need Andesite Alloy, and gold gets a way through the machines of
  stage 1.
- **Metal from crops and bees:** metal essences of Mystical Agriculture and metal combs of Productive Bees become raw ore
  only in the Flotation Cell of stage 6 (aluminium: bauxite ore; alloys: the raw materials of their metals).
  `kubejs/server_scripts/bees_and_essences.js` has the amounts, removes the crafting recipes to ingots and leaves only
  the wax in the centrifuge. What is not a metal stays free.
- **Ore multiplication:** only Fab Core's machines get more than one ingot out of a raw ore (up to 5).
  `kubejs/server_scripts/ore_processing.js` removes Mekanism's ore processing of the same metals, lowers Neo Vitae's
  Athanor to 1.5 fragments per ore or raw ore, and closes Neo Vitae for aluminium, platinum, titanium and uranium.
- **Bauxite ore:** FTB Materials has a bauxite ore but generates none. `kubejs/data/fabcraft/` adds small clumps to every
  Overworld biome (`neoforge/biome_modifier/ore_bauxite.json`, with the vein size and height of Mekanism Diesel
  Generators' aluminium ore). That aluminium ore is switched off (`generate_aluminum = false` in
  `config/mekanismdieselgenerators-server.toml`): aluminium comes from bauxite. Most of it is in veins, see below.

## Ore veins

Ores come in large veins of real ore blocks, made by our mod [Fab Ores](../mods/fab-ores). What is left of the scattered
ores is about a tenth, for the first tools. Both apply only to new chunks.

- **The veins** are the table `VEINS` in `ore_veins/generate.py`: layer, size, height, weight, density, four ores and
  biomes where the vein is more likely. The script writes them to `kubejs/data/fabcraft/fabores/vein/` and their names to
  `kubejs/assets/fabcraft/lang/`. Run it after a change:
  ```
  python modpack/ore_veins/generate.py
  ```
- **How often:** Fab Ores lays a grid with cells of 5×5 chunks over each layer (stone, deepslate, netherrack, end stone),
  and each cell gets one vein, picked by weight. To change a layer, put a copy of its file into
  `kubejs/data/fabores/fabores/layer/`.
- **Minecraft's own large veins** of copper and iron are off in `kubejs/data/fabores/fabores/settings/default.json`.
- **Scattered ores:** the same script writes the ore features of Minecraft, Create and Mekanism Diesel Generators
  (platinum) with a tenth of their clumps to `kubejs/data/<mod>/worldgen/placed_feature/`. Mekanism's ores are lowered
  in `config/Mekanism/world.toml`, cobalt and ardite in `config/forgeweave/worldgen-server.toml`, bauxite in
  `kubejs/data/fabcraft/worldgen/placed_feature/ore_bauxite.json`.
- **Unchanged** are ores without a vein: ancient debris, salt, Forgeweave's other ores, and the ores of Mystical
  Agriculture, Malum, Powah, Draconic Evolution and the Twilight Forest.
- **Deposits of Create: Rock & Stone** are listed in `kubejs/startup_scripts/rock_and_stone.js`. Platinum is left out,
  because a deposit never runs out and the platinum veins are in the End. An ore missing from the list has no deposit.
- **Testing:** `/fabores place fabcraft:<name>` places a vein, `/fabores locate fabcraft:<name>` finds the nearest one.

## Forgeweave

Forgeweave (modular tools with smeltery, casting and alloying) is only for tools. Its tool materials are the vanilla
materials, the FTB Materials metals (through their `c:` tags) and its own metals (cobalt, ardite, manyullyn, the
"Track B" ores and alloys, ...). Its own ores generate and its smeltery may process them.

- **Pack metals come from machines.** The smeltery melts only ingots, nuggets, blocks and finished items of pack
  metals, never ores, raw ores, raw blocks, dusts, clumps, shards, crystals or crushed ores. It does not alloy bronze,
  brass, electrum, constantan, invar or steel. Casting gives the FTB Materials item instead of Mekanism's or Create's.
  These recipes are in Forgeweave's own data folders, which KubeJS recipe events cannot change, so
  `forgeweave/generate_overrides.py` reads the Forgeweave jar of the playground instance and the unifier DB and writes
  datapack overrides to `kubejs/data/forgeweave/`. Forgeweave loads these folders as datapack registries, so changes
  apply when a world is loaded, not on `/reload`. Run the script again after updating Forgeweave or rebuilding the DB:
  ```
  python modpack/forgeweave/generate_overrides.py
  ```
  Without a recipe the smeltery derives one from the item's tags (raw iron melts like an iron ingot because of
  `c:raw_materials/iron`). `kubejs/server_scripts/forgeweave.js` puts the pre-ingot forms of pack metals
  (`PACK_METALS`) into the item tag `forgeweave:smeltery/no_form_melting`, which switches that off. Add new pack
  metals to `PACK_METALS`.
- **Calculator Cirrus does not plan pack metals with the smeltery.** It would melt finished things without a recipe
  (blocks, lanterns) and cast ingots from them. `forgeweave.js` puts the ingots, nuggets, blocks, plates, gears, rods and
  wires of `PACK_METALS` into the item tag `fabcore:cirrus/not_made_with/forgeweave`, which Fab Core reads for Cirrus.
  Tool parts, casts and Forgeweave's own metals are still planned with it.
- **No ore doubling:** `oreToIngotRatio = 1.0` in `config/forgeweave/general-server.toml`.
- **Gear only from Forgeweave.** Tools, weapons and armor of vanilla, AE2, Create (cardboard armor), Mystical
  Agriculture (all gear, soulium daggers) and Mekanism (Atomic Disassembler, Meka-Tool, Electric Bow) cannot be
  crafted and are hidden in JEI. The list is `kubejs/startup_scripts/forgeweave_gear.js`, which also names what stays
  on purpose (Farmer's Delight knives, diving gear, MekaSuit, shears, ...). `kubejs/server_scripts/forgeweave.js`
  removes the recipes, plus Mystical Agriculture's augments and souls. Recipes that use removed vanilla gear as an
  ingredient (dispenser, cooking pot, Mekanism modules, MekaSuit, ...) get one item of its material instead.
- **Steel:** Forgeweave's steel is a duplicate that FTB Materials unifies; its tabs are in `UNIFIED_TABS`.
  `kubejs/server_scripts/forgeweave.js` removes its hand crafting of steel plates, gears, rods, wires and dusts.

## Structures

Moog's structure mods add villages, mineshafts, temples, ships and fortresses, and Loot Integrations fills their chests
like those of the vanilla structures, with the finds that other mods add there. Rolled on a server (346 tables, 80 times
each; 79 tables with treasure maps were only read), they hold no disabled item, nothing a gate asks for and no metal of a
later stage. Two things differ from vanilla:

- The Dragon Arena in the Nether gives finished netherite gear, like the mines of Neo Vitae.
  `kubejs/server_scripts/structure_loot.js` turns it into netherite scrap.
- There are more chests with diamonds, netherite scrap, enchanted golden apples and totems.

**Gear in chests:** in the chests, vaults and suspicious blocks of all structures, vanilla ones too, finished iron gear
becomes the matching iron part of Forgeweave and diamond gear a diamond. Mobs keep their gear. To switch it off, set
`REPLACE_IRON_AND_DIAMOND_GEAR` in `structure_loot.js` to `false` and run `/reload`.

Mekanism Diesel Generators 1.5.0 builds no high voltage lines in the world (`worldgen` under `highVoltage` in
`config/mekanismdieselgenerators-server.toml`). They are decoration, and planning their routes can stop a server for
more than two minutes when a player reaches new land: long enough for the server's watchdog to end it. The lines that
players build are not affected. Before turning them on again, try `/forceload add 20000 20000` and similar places on a
dedicated server.

## Applied Energistics 2

`kubejs/server_scripts/ae2.js` ties the key devices of AE2 and its addons to the components of stages 5 to 7. The guide
book page is `kubejs/assets/fabcore/guides/fabcore/guide/applied_energistics.md` (in the pack, because it names items of
the addons). Change them together.

## Disabled items

Items of the AE2 addons (Advanced AE, AE2 Lightning Tech, ExtendedAE) that are too strong cannot be made and are hidden
in JEI: Quantum Armor, Celestweave armor, the Electromagnetic Railgun, the infinite cells and the Overloaded
Controllers, with the parts that serve only them. The same goes for all generators (Furnator, Magmator, Thermo
Generator, Solar Panel, Reactor) and energy storage (Energy Cell, Ender Cell, Battery) of Powah, which would skip the
pack's three power stages. For the same reason the Generator and Reactor of Draconic Evolution and the Honey Generator of
Productive Bees are off (the Energy Core stays), and so are the quarry cards of RFTools Builder, because the Builder is
only for building, and the Digital Miner of Mekanism, which would skip the ore veins.

Productive Bees is free from the start, but metal combs need the Flotation Cell, see "Duplicate materials".

- The list is `kubejs/startup_scripts/disabled_items.js`; `kubejs/server_scripts/disabled_items.js` removes the recipes
  and `kubejs/client_scripts/disabled_items.js` hides the items.
- Two sources are not recipes: Overload TNT made Mysterious Cells (`easterEgg.enabled = false` in
  `config/ae2lt-common.toml`), and End City chests held Inactive Firmament Spirit Cores (switched off in
  `kubejs/data/ae2lt/loot_modifiers/`).
- **The page for the players:** the guide book page Disabled Items lists every disabled item, also the gear that
  Forgeweave replaces. It is in `kubejs/assets/fabcore/guides/fabcore/guide/disabled_items.md` and not in Fab Core,
  because it belongs to the pack and names items of mods that Fab Core does not need. Change it with every item that is
  disabled or enabled again.

## Starting book

A new player starts with one book, the guide of Fab Core (the ship's archive). `kubejs/startup_scripts/starting_book.js`
gives it on the first login. The books that other mods hand out are off and stay craftable:

| Book | Switched off in |
|---|---|
| Alex's Mobs: Animal Dictionary | `giveBookOnStartup` in `config/alexsmobs-common.toml` |
| Ars Nouveau: Worn Notebook | `spawnBook` in `config/ars_nouveau-common.toml` |
| Forgeweave: Materials and You | `spawnWithBook` in `config/forgeweave/general-server.toml` |
| Starcatcher: Starcatcher's Guide | `give_guide` under `[first_join]` in `config/starcatcher-server.toml` |
| Remnants: Roguelite Dungeons: Archivist's Journal | no setting: `starting_book.js`; its recipe is in `kubejs/server_scripts/starting_book.js` |

After adding a mod, check the inventory in a new world.

## Food variety

Spice of Life: Onion rewards a varied diet; hunger itself stays vanilla. `config/solonion.json` holds the settings:

- **Points:** each different food among the last 32 eaten counts once: simple food 1 point, a cooked dish 3, raw or
  spoiled food 0. The older the meal, the less it counts. The mod's own formula is off, because it multiplies nutrition
  and saturation: one Noodle Soup would give almost 10 points, bread 1.
- **Which food is what:** the item tags `fabcraft:diet/dishes` and `fabcraft:diet/worthless` in `kubejs/data/fabcraft/`.
  Add the dishes of new mods there; everything else is simple food.
- **Rewards:** a heart at 5, 15 and 32 points, 10% mining speed at 10, 5% movement speed at 20, 10% attack damage at 26.
  No Regeneration, which would refill the health that Neo Vitae takes as a resource. Death does not reset the diet.

## Coins, loot bags and the shop

- **Coins:** every quest has a reward of type `fabcore:coins`, paid into the player's account of FTB Economy (Fab Core makes the
  connection).
- **Loot bags:** quests and the shop give them, see below.
- **Shop:** `kubejs/data/fabcraft/vending_machine/*.json` is what the Vending Machine sells, one file per stage. The fields
  are in Fab Core's `VendingOffers`. `/reload` applies a change. Do not edit the shop in the game: the files overwrite it.
- **Stages:** the opening quests of the chapters 4 to 7 give the team the stage `fabrica_stage_<n>`. Fab Core makes it a game stage of every member, which the offers ask for.

### Loot bags

The bags are items of Mob Lootbags. The mod has six tiers and no way to add more, so a themed bag is a bag of a tier with a
theme (`minecraft:custom_data`), a name and a model number; the theme picks its loot table `bags/<tier>/<theme>`.

- **Contents** are the tables in `loot_bags/bags.py`. After a change, and after an update of the mod, run
  ```bash
  python modpack/loot_bags/generate.py
  ```
  It writes the loot tables, the 4 to 1 recipes, names, models, textures (drawn on the bag of the mod, Apache License 2.0,
  read from its jar in the playground instance), the list for the Shift tooltip and the boss drops. It stops at an item
  that a gate asks for (`GATE_ITEMS`).
- **A bag in a quest or in the shop** is the item that `python modpack/loot_bags/generate.py --item magic_adept` prints. The
  components must be the same everywhere, or the bags do not stack and do not craft.
- **Tiers:** Common is stages 1 and 2, then one tier for each stage. Stage chapters give the stage bag, side chapters their
  themed bag, goal quests a gem bag too, and the quests of the gates a Relic Collector Bag.
  A themed bag may lie in any chapter where the quest fits its theme (a trophy gives a Monster Hunter Bag, a casing a
  Builder Bag), but only on a quest that gives no stage bag.
- **Drops** are in `config/mob_loot_bags/drops.json`: 4%, only Common and Uncommon, none from spawners. The mod's own boss
  bags, pity and special bags are off, because they would give high tiers early.
- **Bosses** (`BOSSES`) also drop Abominable Energy for Fargo's Talismans (`BOSS_ENERGY`).
- **Trash Bag:** junk for fun, with a 6% chance of something good. Common night creatures drop it at 6% when a player kills
  them, through a loot modifier, because the mod can only drop its tiers. No recipe uses it.
- **Loot Recycler:** 64 points of mob drops make a Common bag (`config/mob_loot_bags/machines.json`). Wheat seeds count
  nothing, so that it takes creatures and not a field.
- **Recipes:** `kubejs/server_scripts/loot_bags.js` removes those of the mod, except the two machines. The same
  script sends the tooltip list to the players, since the mod only knows its own tables.

## Level rewards

Remnants | RPG Stats, Skills & Progression gives an item at each level. `config/ras/levelup_rewards.json` gives only
potions, food and arrows (Fabio, 2026-12-26). The mod's own list had iron tools, diamond armor, metals and netherite,
but gear comes from Forgeweave and metals from the machines.

Tools and ores need no level: the lists in `config/ras/items_lock.json` and `config/ras/blocks_lock.json` are empty
(Fabio, 2026-12-31). The mod locked diamond and netherite tools, diamond ore (level 12) and ancient debris (level 30).
What a pickaxe can mine depends only on its Forgeweave mining level.

## A version for the players

In Claude Code, `/fab-craft:publish-modpack` (optionally `patch`, `minor`, `major` or a version) does all of this.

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

`./gradlew exportModpack` builds the same zip locally in `build/modpack/Fabrica-<version>.zip`: `manifest.json`,
`overrides/` and our mod jars in `overrides/mods/`.

The CurseForge app downloads every mod of the manifest itself, also those that other launchers may not download
(Mekanism Diesel Generator, Nordlogix Automation).

## Setting up a new playground instance

Import the profile zip in the CurseForge app, set `playground_mods_dir` in `local.properties`, and choose the instance and this repository
in the Workbench of the Fab Launcher. Folders that are links to `overrides/` from earlier must become copies first: the launcher
compares a linked folder, but writes nothing through the link.
