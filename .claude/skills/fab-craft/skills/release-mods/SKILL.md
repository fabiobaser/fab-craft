---
name: release-mods
description: Release our own mods (Fab Core, Fab Crops, Fab Ores) on CurseForge. Finishes the changelog, sets the version, commits, pushes and watches the GitHub Action that builds and uploads the jars. Use it whenever the user wants to release, ship, publish or upload a mod, or says "Release Fab Core", "Mods releasen", "neue Version auf CurseForge", "Mod veröffentlichen". Not for the modpack itself (publish-modpack). Optional arguments - mods and versions, such as "fab-core 0.46.0" or "all".
---

# Release the mods

The user's word is the only thing that starts a release: `mod_version` goes up for every build in the playground, and most of
those versions never reach CurseForge. What makes a version a release is its section in `mods/<mod>/CHANGELOG.md`: on a push to
`main`, the Action `.github/workflows/mods.yml` uploads every mod whose `mod_version` has a section there but no tag
`<mod>-v<version>`, then sets the tag.

Invoking this skill is the user's go-ahead to commit on `main` and push. An uploaded file is public, so ask before step 5 if
something in steps 1 to 4 is doubtful. Talk to the user in German; changelog and commit messages are in English.

## Steps

1. **State.** `git fetch --tags` and `git status`. `main` must not be behind `origin/main`. Uncommitted changes below `mods/`
   of a mod to release: ask whether they belong in. Other threads share this checkout, so leave their files alone.

2. **Which mods.** Those the user named; without a name, those with text under "Unreleased". If Fab Crops or Fab Ores uses
   something new from Fab Core, release Fab Core too, and raise the lower bound of `fabcore` in their `neoforge.mods.toml`.
   `curseforge_project_id` in `mods/<mod>/gradle.properties` must be set.

3. **Version.** If the current `mod_version` has no tag, it is the version to release; if it has one, raise it: patch for fixes,
   minor for new content. The user's own number wins.

4. **Changelog.** Compare "Unreleased" with `git log <last tag of the mod>..HEAD --oneline -- mods/<mod>` and add what players
   or pack authors notice and what is missing; leave out docs, tests and refactoring. Then put `## <version> (<YYYY-MM-DD>)` below
   the heading `## Unreleased`, so that "Unreleased" is empty again. Say it in the user's terms: what changed, not which class.
   Name what breaks existing worlds or packs first.
   Then check with `./gradlew :<mod>:build :<mod>:runGameTestServer` and `./gradlew :<mod>:publishCurseforge -Pdry_run`, which
   prints the changelog and the relations. A failing test that is not known already stops the release.

5. **Commit and push.** Only `CHANGELOG.md`, `gradle.properties` and what belongs to the release, as `Release Fab Core 0.46.0` (all
   mods in one commit). Push at once: the Action reads only the newest commit, so a later raise of `mod_version` in the same
   push would skip this release.

6. **Watch.** `gh run list --repo fabiobaser/fab-craft --workflow mods.yml --limit 1`, then `gh run watch <id> --exit-status` in the
   background. If it fails, show the log (`gh run view <id> --log-failed`) and fix the cause. Running it again is safe, because
   uploaded mods are tagged. The one exception: if the upload went through and only the tag failed, push the tag by hand first.

7. **Report.** Mod, version and the changelog in short. CurseForge still has to approve each file; the modpack can only use it after that.
