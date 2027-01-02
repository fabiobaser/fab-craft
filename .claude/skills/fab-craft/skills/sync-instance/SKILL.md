---
name: sync-instance
description: Bring the changes the user made in the CurseForge instance of the modpack Fabrica into the repository - mods added, updated or removed in the CurseForge app, configs, quests, KubeJS scripts, machine definitions - checked, sorted into commits and pushed. Use it whenever the user changed something in the instance or in game and wants it in the repo, or says "Änderungen aus meiner Instanz ins Repo", "Instanz synchronisieren", "ich habe Mods hinzugefügt", "Quests im Spiel geändert, übernimm das". It releases nothing; for that there are publish-modpack and release-mods.
---

# Bring changes of the instance into the repository

The instance's `config`, `defaultconfigs`, `kubejs`, `ldlib2` and `journeymap/icon/theme` are copies of `modpack/overrides/`. The Fab Launcher shows what differs in
its Workbench, and the user can commit simple changes there with "Save to repo". This skill is for when they want the changes checked and
sorted: the work is to tell their changes from what the game wrote by itself, and from what the repository is only ahead in.
The instance is the parent folder of `playground_mods_dir` in `local.properties`. Only read there; never write into it.

Invoking this skill is the user's go-ahead to commit on `main` and push. Talk to the user in German; commit messages are in English.

## Steps

1. **Compare.** `fab status` lists the differences with the side that changed, and `fab diff <name>` shows the lines (see "`fab`" in `CLAUDE.md`).
   Candidates are under "Not in repo" and "Changed on both sides"; what is under "Missing in instance" stays out.
   Without `fab`, for each of these folders `git diff --no-index --stat --ignore-cr-at-eol modpack/overrides/<folder> "<instance>/<folder>"`.
   A difference has two possible reasons, and they need opposite answers:
   - The user or the game changed it in the instance: a candidate for the repository.
   - The repository changed and the instance was not updated yet: leave it, "Update instance" in the launcher brings it over. Look at
     `git log -p -- <file>`: if the instance has an older committed version, it is this one.

   Take over single files, only after step 4. Never copy a whole folder, and never delete a file here only because the instance does not
   have it. If a folder is still a link (`Get-Item "<instance>\config" | Select-Object LinkType, Target`), its changes are already in the working tree.

2. **State.** `git fetch` and `git status`. If `main` is behind, pull with `--ff-only`. If that fails because of local changes, commit first and then rebase; do not stash or discard anything.

3. **Mods.** Run `./gradlew syncModpack` and read the diff of `modpack/modlist.md`. Mods that are only tools for testing or known to
   crash must be off in the CurseForge app: WorldEdit, WE Assist, EntityStudio. If one of them is in the diff, or a mod is missing
   that the user did not mention, ask. For each new mod look at what `modpack/README.md` demands:
   - metals or ores: rebuild the unifier DB (`/ftbmaterials dev build-unifier-db`, in game, so the user does it)
   - generators, tools or armor: they may skip the power stages or Forgeweave. Tell the user, do not disable them on your own
   - a book on the first login, a new screen button or key conflicts: section "Starting book"
   - runs on a server? Client-only mods must be told to the user, because the pack is also played on a dedicated server

4. **Sort the changes** of step 1, copy what belongs into the repository to `modpack/overrides/`, and check it with `git diff`. Files that go in
   as they are can also be committed with `fab save <name ...> -m "Modpack: ..." --yes`, one call per topic: this skill is the user's yes to
   that, but not to a side of a conflict, and not to `fab update` or `fab undo`. If a file already
   has uncommitted changes there, they are from someone else: ask before you overwrite it.
   - **Meant by the user:** quests (`config/corerpg_quests/`), `kubejs/`, machines (`ldlib2/`), settings that match what they told you.
   - **Follows from a mod:** new or migrated config files of a mod that was added or updated. A migration can reset a value the
     pack sets on purpose, so check it against `modpack/README.md` and `git log -p` of the file and put the value back.
   - **Personal or noise:** window size, volume, key and shader settings, histories, caches, reordered lines, changed dates. Leave them
     uncommitted and name them. For a file that shows up every time, tell the user that they can ignore it in the Workbench, or propose a line for `.gitignore` and the same in `modpack/build.gradle`.
   - **Unclear:** ask, with the file and the values before and after.

5. **Generated files.** Files written by `modpack/loot_bags/generate.py`, `modpack/ore_veins/generate.py` or
   `modpack/forgeweave/generate_overrides.py` lose changes made by hand at the next run: move the change into the script and run it.

6. **Check.** Changed JSON must parse. Definitions in `ldlib2/assets` that are also in the jar of a mod (Vending Machine, Orbital
   Anchor, Managed Greenhouse) must not be committed. If an item was disabled or enabled, the guide page `disabled_items.md`
   changes too. If recipes changed, tell the user that the wiki needs a new `/recipedump`.

7. **Commit and push.** One commit per topic, `Modpack: <what changed for the players>`, staged by path (never `git add -A`: other threads
   share this checkout). `manifest.json` and `modlist.md` go together with the configs of the same mods. Then `git push origin main`.

8. **Report.** What is in now, what waits in the launcher under "Missing in instance", what stayed out and why, and what the user must still do in game. If this should reach the players,
   offer `/fab-craft:publish-modpack`.
