---
name: publish-modpack
description: Publish a new version of the Fabrica modpack for the players. Syncs the mod list from the playground instance, raises modpack_version, commits, pushes, tags modpack-v<version> and watches the GitHub Action that builds the CurseForge profile zip and attaches it to a GitHub Release. Use it whenever the user wants to publish, release or ship the modpack, give friends a new version, or says "Modpack veröffentlichen", "neue Modpack-Version", "Update für meine Freunde" or "/publish-modpack". Optional argument - patch, minor, major or an exact version such as 0.3.0.
---

# Publish the modpack

The modpack is a CurseForge profile (see `modpack/README.md`). A version is published by a tag `modpack-v<version>`:
the GitHub Action `.github/workflows/modpack.yml` then runs `gradlew exportModpack` and creates a GitHub Release with the zip.
Players import that zip in the CurseForge app as a new profile.

Invoking this skill is the user's go-ahead to commit on `main`, push, and push the tag. Work in the repository root. Talk to the user in German; commit messages and files stay in English.

## Steps

1. **Check the state.** `git status` and `git fetch`. `main` must not be behind `origin/main`. If there are uncommitted
   changes, show them in short and ask whether they belong into this version (then commit them first, with a message that says
   what they are) or should stay out (then stop: a tag must not miss or include work by accident). Changes of the
   instance that are not in the repository do not show here: ask the user whether "Not in repo" in the Workbench of the Fab Launcher is
   empty. For changes under `modpack/overrides/` look at the diff before you say what they are,
   and leave out files that only a client setting changed (window size, sodium options) unless the user wants them.
   The skill `sync-instance` says how to sort them.

2. **Sync the mod list.** Run `./gradlew syncModpack`. If `modpack/manifest.json` or `modpack/modlist.md` changed, tell the user
   which mods were added, removed or updated (from the diff of `modlist.md`).

3. **Choose the version.** Read `modpack_version` from `modpack/gradle.properties` and the last tags
   (`git tag -l "modpack-v*" --sort=-v:refname`). Use the argument if there is one (patch, minor, major or an exact version).
   Without one, propose a patch raise; minor if mods were added or removed. If the version already exists as a tag, raise it
   anyway (the tag would be rejected). Ask only if the choice is unclear.

4. **Check our mods.** `exportModpack` builds all mods in `mods/` from the current source. For each mod, look at
   `git log <last tag>..HEAD --oneline -- mods/<mod>` and `git diff <last tag> -- mods/<mod>/gradle.properties`. If a mod changed
   since the last modpack version but its `mod_version` did not, tell the user; it is their call to raise it. This does not release the mods
   on CurseForge; that is the skill `release-mods`.

5. **Commit and push.** Set `modpack_version` in `modpack/gradle.properties`, commit it together with the synced files as
   `Modpack <version>` (with a short list of what changed in the body, and the Co-Authored-By line), then `git push origin main`.

6. **Tag.** `git tag modpack-v<version>` and `git push origin modpack-v<version>`.

7. **Watch the Action.** Find the run: `gh run list --repo fabiobaser/fab-craft --workflow modpack.yml --limit 1`. Wait for it with
   `gh run watch <id> --repo fabiobaser/fab-craft --exit-status` in the background. If it fails, show the failing step and its log
   (`gh run view <id> --log-failed`), fix the cause, and if needed delete and recreate the tag on the fixed commit only after
   asking the user (a deleted tag is visible to anyone who fetched it).

8. **Report.** The release URL (`gh release view modpack-v<version> --repo fabiobaser/fab-craft --json url -q .url`), the version,
   what changed, and the reminder for the players: download the zip, CurseForge app > Create Custom Profile > Import, copy worlds
   from `saves/` of the old profile.
