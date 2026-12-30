#!/usr/bin/env python3
"""Lists the mods whose current version is to be released, one folder name per line.

A version is released if CHANGELOG.md of the mod has a section "## <mod_version>" and there is no tag "<folder>-v<mod_version>" yet.
Versions without a section are only for the playground. Fab Core comes first, because the other mods need it.
With --all: every mod, for a dry run.
"""
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]


def properties(path):
    lines = (line.strip() for line in path.read_text(encoding="utf-8").splitlines())
    return dict(line.split("=", 1) for line in lines if "=" in line and not line.startswith("#"))


def main():
    tags = set(subprocess.run(["git", "tag", "--list"], cwd=ROOT, check=True, capture_output=True, text=True).stdout.split())
    mods = sorted((path.parent for path in ROOT.glob("mods/*/gradle.properties")), key=lambda mod: (mod.name != "fab-core", mod.name))
    failed = False
    for mod in mods:
        if "--all" in sys.argv[1:]:
            print(mod.name)
            continue
        values = properties(mod / "gradle.properties")
        version = values["mod_version"]
        changelog = (mod / "CHANGELOG.md").read_text(encoding="utf-8")
        if not re.search(rf"^## {re.escape(version)}(\s|$)", changelog, re.MULTILINE):
            print(f"{mod.name} {version}: no section in the changelog, not released", file=sys.stderr)
        elif f"{mod.name}-v{version}" in tags:
            print(f"{mod.name} {version}: already released", file=sys.stderr)
        elif not values.get("curseforge_project_id"):
            print(f"::error::Set curseforge_project_id in mods/{mod.name}/gradle.properties", file=sys.stderr)
            failed = True
        else:
            print(mod.name)
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
