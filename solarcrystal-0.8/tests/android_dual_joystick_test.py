#!/usr/bin/env python3
"""Static regression checks for independent Android dual-joystick input."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
activity = (root / "android/MinecraftPreviewActivity.java").read_text(encoding="utf-8")
renderer = (root / "android/RubyDungVoxelRenderer.java").read_text(encoding="utf-8")

checks = {
    "ViewGroup multitouch splitting enabled": "root.setMotionEventSplittingEnabled(true)" in activity,
    "independent movement joystick": "new JoystickView(false)" in activity,
    "independent camera joystick": "new JoystickView(true)" in activity,
    "movement and camera use separate branches": "if (cameraStick)" in activity,
    "camera deltas routed to renderer": "renderer.rotate(yaw, pitch)" in activity,
    "movement routed to renderer": "renderer.setMovement(forward, strafe)" in activity,
    "movement release resets velocity": "renderer.setMovement(0f, 0f)" in activity,
    "camera changes player yaw and pitch": "player.rotate(yawDelta, pitchDelta)" in renderer,
    "joystick and keyboard movement are combined": "forwardInput + keyboardForward" in renderer
        and "strafeInput + keyboardStrafe" in renderer,
    "combined movement advances player": "player.tick(forward, strafe, jump, dt)" in renderer,
    "jump input reaches player controller": "boolean jump = jumpRequested || inputState.isKeyDown" in renderer,
}
failed = [name for name, passed in checks.items() if not passed]
for name, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + name)
if failed:
    raise SystemExit("Dual joystick regression checks failed: " + ", ".join(failed))
print(f"PASS: {len(checks)} dual-joystick source regression checks.")
