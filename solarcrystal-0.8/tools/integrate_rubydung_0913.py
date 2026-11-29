#!/usr/bin/env python3
from pathlib import Path

root = Path.cwd()
repo = Path(__file__).resolve().parent.parent
android = root / "terra-android"
core = android / "src/main/java/com/universe/solarcrystal"
app = android / "src/main/java/com/terra/android"
core.mkdir(parents=True, exist_ok=True)
app.mkdir(parents=True, exist_ok=True)

(core / "RubyDungInputState.java").write_text(
    (repo / "src/main/java/com/universe/solarcrystal/RubyDungInputState.java").read_text(encoding="utf-8"),
    encoding="utf-8")
(app / "RubyDungVoxelRenderer.java").write_text(
    (repo / "android/RubyDungVoxelRenderer.java").read_text(encoding="utf-8"),
    encoding="utf-8")
(app / "MinecraftPreviewActivity.java").write_text(
    (repo / "android/MinecraftPreviewActivity.java").read_text(encoding="utf-8"),
    encoding="utf-8")

gradle = android / "build.gradle"
lines = gradle.read_text(encoding="utf-8").splitlines()
codes = names = 0
for i, line in enumerate(lines):
    indent = line[:len(line) - len(line.lstrip())]
    if line.strip().startswith("versionCode "):
        lines[i] = indent + "versionCode 34"
        codes += 1
    elif line.strip().startswith("versionName "):
        lines[i] = indent + "versionName '0.9.13'"
        names += 1
if codes < 1 or names < 1:
    raise SystemExit(f"Could not set Android version 0.9.13 ({codes} versionCode, {names} versionName)")
gradle.write_text("\n".join(lines) + "\n", encoding="utf-8")

activity = (app / "MinecraftPreviewActivity.java").read_text(encoding="utf-8")
renderer = (app / "RubyDungVoxelRenderer.java").read_text(encoding="utf-8")
for marker in ("dispatchKeyEvent(KeyEvent event)", "KEYCODE_W", "KEYCODE_DPAD_UP",
               "KEYCODE_SPACE", "renderer.setKeyState(key, event.getAction() == KeyEvent.ACTION_DOWN)"):
    if marker not in activity:
        raise SystemExit("Missing Android hardware-key mapping: " + marker)
for marker in ("RubyDungInputState inputState", "inputState.isKeyDown(RubyDungInputState.KEY_W)",
               "inputState.isKeyDown(RubyDungInputState.KEY_A)",
               "inputState.isKeyDown(RubyDungInputState.KEY_SPACE)"):
    if marker not in renderer:
        raise SystemExit("Missing renderer input-state integration: " + marker)
print("SolarCrystal 0.9.13 hardware keyboard input bridge integrated.")
