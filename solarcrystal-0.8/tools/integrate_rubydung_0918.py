#!/usr/bin/env python3
"""Integrate the tested direct-buffer bridge for the GLES upload stage."""
from pathlib import Path

root = Path.cwd()
repo = Path(__file__).resolve().parent.parent
android = root / "terra-android"
source = repo / "src/main/java/com/universe/solarcrystal/RubyDungGLESBufferBridge.java"
renderer_source = repo / "android/RubyDungVoxelRenderer.java"
dest = android / "src/main/java/com/universe/solarcrystal/RubyDungGLESBufferBridge.java"
renderer_dest = android / "src/main/java/com/terra/android/RubyDungVoxelRenderer.java"
main = android / "src/main/java/com/terra/android/MainActivity.java"
changelog = android / "src/main/java/com/terra/android/ChangelogActivity.java"
gradle = android / "build.gradle"

if not source.is_file() or not renderer_source.is_file() or not main.is_file() or not gradle.is_file():
    raise SystemExit("SolarCrystal Android project or GLES buffer bridge source is missing")

dest.parent.mkdir(parents=True, exist_ok=True)
dest.write_text(source.read_text(encoding="utf-8"), encoding="utf-8")
renderer_dest.write_text(renderer_source.read_text(encoding="utf-8"), encoding="utf-8")

main_text = main.read_text(encoding="utf-8")
main_text = main_text.replace("VERSION 0.9.16", "VERSION 0.9.18")
main_text = main_text.replace("SOLARCRYSTAL 0.9.16", "SOLARCRYSTAL 0.9.18")
main.write_text(main_text, encoding="utf-8")

if changelog.is_file():
    changelog_text = changelog.read_text(encoding="utf-8")
    if 'addEntry("0.9.18"' not in changelog_text:
        anchor = '        addEntry("0.9.16"'
        entry = '''        addEntry("0.9.18", "Voxel renderer buffer-bridge integration",
            "Connected voxel mesh positions, normals, colors and 16-bit indices to the tested direct-buffer bridge before GLES buffer uploads in the preview renderer.",
            "GRAPHICS", "RENDERER");
'''
        if anchor not in changelog_text:
            raise SystemExit("Changelog 0.9.16 insertion point missing")
        changelog_text = changelog_text.replace(anchor, entry + anchor, 1)
        changelog.write_text(changelog_text, encoding="utf-8")

lines = gradle.read_text(encoding="utf-8").splitlines()
codes = names = 0
for i, line in enumerate(lines):
    indent = line[:len(line) - len(line.lstrip())]
    if line.strip().startswith("versionCode "):
        lines[i] = indent + "versionCode 39"
        codes += 1
    elif line.strip().startswith("versionName "):
        lines[i] = indent + "versionName '0.9.18'"
        names += 1
if not codes or not names:
    raise SystemExit("Could not update Android version to 0.9.18")
gradle.write_text("\n".join(lines) + "\n", encoding="utf-8")
print("SolarCrystal 0.9.18 GLES direct-buffer bridge integrated.")
