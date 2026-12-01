#!/usr/bin/env python3
"""Integrate the host-tested legacy GL immediate-mode capture layer."""
from pathlib import Path

root = Path.cwd()
repo = Path(__file__).resolve().parent.parent
android = root / "terra-android"
source = repo / "src/main/java/com/universe/solarcrystal/RubyDungGLCompat.java"
main = android / "src/main/java/com/terra/android/MainActivity.java"
changelog = android / "src/main/java/com/terra/android/ChangelogActivity.java"
dest = android / "src/main/java/com/universe/solarcrystal/RubyDungGLCompat.java"
gradle = android / "build.gradle"

if not source.is_file() or not main.is_file() or not gradle.is_file():
    raise SystemExit("SolarCrystal Android project or GL compatibility source is missing")

dest.parent.mkdir(parents=True, exist_ok=True)
dest.write_text(source.read_text(encoding="utf-8"), encoding="utf-8")

main_text = main.read_text(encoding="utf-8")
main_text = main_text.replace("VERSION 0.9.15", "VERSION 0.9.16")
main_text = main_text.replace("SOLARCRYSTAL 0.9.15", "SOLARCRYSTAL 0.9.16")
main.write_text(main_text, encoding="utf-8")

if changelog.is_file():
    changelog_text = changelog.read_text(encoding="utf-8")
    if 'addEntry("0.9.16"' not in changelog_text:
        anchor = '        addEntry("0.9.15"'
        entry = '''        addEntry("0.9.16", "Legacy GL command capture",
            "Added a tested CPU-side converter for legacy immediate-mode vertices, colors, texture coordinates and primitive triangulation. GLES upload is not connected yet.",
            "GRAPHICS", "FOUNDATION");
'''
        if anchor not in changelog_text:
            raise SystemExit("Changelog 0.9.15 insertion point missing")
        changelog_text = changelog_text.replace(anchor, entry + anchor, 1)
        changelog.write_text(changelog_text, encoding="utf-8")

lines = gradle.read_text(encoding="utf-8").splitlines()
codes = names = 0
for i, line in enumerate(lines):
    indent = line[:len(line) - len(line.lstrip())]
    if line.strip().startswith("versionCode "):
        lines[i] = indent + "versionCode 37"
        codes += 1
    elif line.strip().startswith("versionName "):
        lines[i] = indent + "versionName '0.9.16'"
        names += 1
if not codes or not names:
    raise SystemExit("Could not update Android version to 0.9.16")
gradle.write_text("\n".join(lines) + "\n", encoding="utf-8")
print("SolarCrystal 0.9.16 legacy GL capture layer integrated.")
