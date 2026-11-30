#!/usr/bin/env python3
"""Integrate the SolarCrystal 0.9.14 launcher dashboard and changelog screen."""
from pathlib import Path

root = Path.cwd()
repo = Path(__file__).resolve().parent.parent
android = root / "terra-android"
main_dir = android / "src/main"
java_dir = main_dir / "java/com/terra/android"
java_dir.mkdir(parents=True, exist_ok=True)

activity = java_dir / "ChangelogActivity.java"
activity.write_text((repo / "android/ChangelogActivity.java").read_text(encoding="utf-8"), encoding="utf-8")

main = java_dir / "MainActivity.java"
source = main.read_text(encoding="utf-8")
anchor = "        status = new TextView(this);"
button = """        LinearLayout changelogTab = new LinearLayout(this);
        changelogTab.setOrientation(LinearLayout.VERTICAL);
        changelogTab.setPadding(dp(16), dp(12), dp(16), dp(12));
        changelogTab.setBackgroundColor(Color.rgb(24, 34, 52));
        LinearLayout.LayoutParams changelogParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        changelogParams.topMargin = dp(12);
        page.addView(changelogTab, changelogParams);

        TextView changelogTitle = new TextView(this);
        changelogTitle.setText("UNIVERSE LAUNCHER  /  SOLARCRYSTAL");
        changelogTitle.setTextColor(Color.WHITE);
        changelogTitle.setTextSize(17);
        changelogTitle.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        changelogTab.addView(changelogTitle);

        TextView changelogSubtitle = new TextView(this);
        changelogSubtitle.setText("A cleaner launcher dashboard. Track every update in one place.");
        changelogSubtitle.setTextColor(Color.rgb(174, 190, 210));
        changelogSubtitle.setTextSize(12);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(5);
        changelogTab.addView(changelogSubtitle, subtitleParams);

        Button openChangelog = makeButton("CHANGELOGS  →", Color.rgb(76, 125, 210), Color.WHITE);
        LinearLayout.LayoutParams changelogButtonParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(50));
        changelogButtonParams.topMargin = dp(12);
        changelogTab.addView(openChangelog, changelogButtonParams);
        openChangelog.setOnClickListener(v -> startActivity(
            new android.content.Intent(this, ChangelogActivity.class)));

"""
if "new android.content.Intent(this, ChangelogActivity.class)" not in source:
    if anchor not in source:
        raise SystemExit("MainActivity status insertion point not found")
    source = source.replace(anchor, button + anchor, 1)
main.write_text(source, encoding="utf-8")

manifest = main_dir / "AndroidManifest.xml"
xml = manifest.read_text(encoding="utf-8")
if "android:name=\".ChangelogActivity\"" not in xml:
    marker = '        <activity\n            android:name=".MainActivity"'
    entry = '''        <activity
            android:name=".ChangelogActivity"
            android:exported="false" />
'''
    if marker not in xml:
        raise SystemExit("Manifest MainActivity declaration not found")
    xml = xml.replace(marker, entry + marker, 1)
manifest.write_text(xml, encoding="utf-8")

gradle = android / "build.gradle"
lines = gradle.read_text(encoding="utf-8").splitlines()
codes = names = 0
for index, line in enumerate(lines):
    indent = line[:len(line) - len(line.lstrip())]
    if line.strip().startswith("versionCode "):
        lines[index] = indent + "versionCode 35"
        codes += 1
    elif line.strip().startswith("versionName "):
        lines[index] = indent + "versionName '0.9.14'"
        names += 1
if not codes or not names:
    raise SystemExit(f"Could not set 0.9.14 ({codes} versionCode, {names} versionName)")
gradle.write_text("\n".join(lines) + "\n", encoding="utf-8")
print("SolarCrystal 0.9.14 launcher dashboard and changelog screen integrated.")
