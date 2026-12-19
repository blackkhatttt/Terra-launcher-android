#!/usr/bin/env python3
"""Integrate tested EGL surface lifecycle tracking for the voxel preview."""
from pathlib import Path

root = Path.cwd()
repo = Path(__file__).resolve().parent.parent
android = root / "terra-android"
sources = {
    repo / "src/main/java/com/universe/solarcrystal/RubyDungGLESBufferBridge.java":
        android / "src/main/java/com/universe/solarcrystal/RubyDungGLESBufferBridge.java",
    repo / "src/main/java/com/universe/solarcrystal/RubyDungSurfaceLifecycle.java":
        android / "src/main/java/com/universe/solarcrystal/RubyDungSurfaceLifecycle.java",
    repo / "android/RubyDungVoxelRenderer.java":
        android / "src/main/java/com/terra/android/RubyDungVoxelRenderer.java",
    repo / "android/MinecraftPreviewActivity.java":
        android / "src/main/java/com/terra/android/MinecraftPreviewActivity.java",
}
main = android / "src/main/java/com/terra/android/MainActivity.java"
changelog = android / "src/main/java/com/terra/android/ChangelogActivity.java"
gradle = android / "build.gradle"

if not main.is_file() or not gradle.is_file():
    raise SystemExit("SolarCrystal Android project is missing")
for source, destination in sources.items():
    if not source.is_file():
        raise SystemExit("Required lifecycle integration source missing: " + str(source))
    destination.parent.mkdir(parents=True, exist_ok=True)
    destination.write_text(source.read_text(encoding="utf-8"), encoding="utf-8")

main_text = main.read_text(encoding="utf-8")
main_text = main_text.replace("VERSION 0.9.16", "VERSION 0.9.19")
main_text = main_text.replace("SOLARCRYSTAL 0.9.16", "SOLARCRYSTAL 0.9.19")
main.write_text(main_text, encoding="utf-8")

if changelog.is_file():
    content = changelog.read_text(encoding="utf-8")
    if 'addEntry("0.9.19"' not in content:
        anchor = '        addEntry("0.9.18"'
        entry = '''        addEntry("0.9.19", "Android surface lifecycle tracking",
            "Tracks EGL context generations, viewport readiness and Activity pause/resume state; the preview renderer waits for a valid resumed surface before drawing.",
            "GRAPHICS", "LIFECYCLE");
'''
        if anchor not in content:
            raise SystemExit("Changelog 0.9.18 insertion point missing")
        content = content.replace(anchor, entry + anchor, 1)
        changelog.write_text(content, encoding="utf-8")

lines = gradle.read_text(encoding="utf-8").splitlines()
codes = names = 0
for i, line in enumerate(lines):
    indent = line[:len(line) - len(line.lstrip())]
    if line.strip().startswith("versionCode "):
        lines[i] = indent + "versionCode 40"
        codes += 1
    elif line.strip().startswith("versionName "):
        lines[i] = indent + "versionName '0.9.19'"
        names += 1
if not codes or not names:
    raise SystemExit("Could not update Android version to 0.9.19")
gradle.write_text("\n".join(lines) + "\n", encoding="utf-8")
print("SolarCrystal 0.9.19 surface lifecycle integration complete.")
