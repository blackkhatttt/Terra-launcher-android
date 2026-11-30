#!/usr/bin/env python3
"""Static checks for the 0.9.14 launcher dashboard and changelog screen."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
script = (root / "tools/integrate_launcher_0914.py").read_text(encoding="utf-8")
activity = (root / "android/ChangelogActivity.java").read_text(encoding="utf-8")

checks = {
    "dashboard integration creates changelog entry point": "CHANGELOGS  →" in script,
    "dashboard opens dedicated changelog screen": "ChangelogActivity.class" in script,
    "manifest registers changelog screen": "android:name=\\".ChangelogActivity\\"" in script,
    "changelog page uses scrollable archive": "new ScrollView(this)" in activity,
    "latest release is documented": 'addEntry("0.9.14"' in activity,
    "previous releases are included": all(f'addEntry("{v}"' in activity for v in ("0.9.13", "0.9.12", "0.9.11", "0.9.10")),
    "version and category labels are visible": '"VERSION " + version' in activity and "categoryView" in activity,
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
if not all(checks.values()):
    raise SystemExit("Launcher UI/changelog regression checks failed")
print(f"PASS: {len(checks)} launcher UI/changelog checks.")
