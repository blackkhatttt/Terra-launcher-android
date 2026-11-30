from pathlib import Path

root = Path(__file__).resolve().parents[1]
source = (root / "src/main/java/com/universe/solarcrystal/RubyDungTextureBridge.java").read_text()
required = [
    "argbToRgba", "ByteBuffer.allocateDirect", "rgba.flip()",
    "width <= 0", "height <= 0", "argb.length",
    "ARGB to RGBA channel order", "Pixel count does not match",
]
missing = [item for item in required if item not in source]
if missing:
    raise SystemExit("Missing texture bridge behavior: " + ", ".join(missing))
for forbidden in ("Class.forName", "defineClass", "Runtime.getRuntime"):
    if forbidden in source:
        raise SystemExit("Texture bridge must not load or execute client classes")
print("RubyDung texture bridge source checks passed.")
