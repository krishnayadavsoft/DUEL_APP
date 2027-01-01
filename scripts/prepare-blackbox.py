#!/usr/bin/env python3
"""Prepare a pinned BlackBox source checkout for a restricted engine evaluation build.

This does not make the engine production-ready. It removes device identity spoofing
and anti-detection native hooks from the evaluation build before compilation.
"""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1]).resolve()

def edit(rel, fn):
    p = root / rel
    if not p.is_file():
        raise SystemExit(f"Required upstream file missing: {rel}")
    old = p.read_text(encoding="utf-8")
    new = fn(old)
    if new == old:
        raise SystemExit(f"Sanitization patch did not apply: {rel}")
    p.write_text(new, encoding="utf-8")

def replace_once(text, old, new, label):
    if old not in text:
        raise SystemExit(f"Expected upstream text not found ({label})")
    return text.replace(old, new, 1)

edit("app/build.gradle", lambda s: replace_once(
    replace_once(s, 'applicationId "com.tegufy.blackbox"',
                 'applicationId "com.krishna.dualspace.engine"', "applicationId"),
    'versionName rootProject.ext.versionName',
    'versionName "2.0.0-engine-evaluation"', "versionName"))

edit("app/src/main/res/values/strings.xml", lambda s: replace_once(
    s, '<string name="app_name">BlackBox</string>',
    '<string name="app_name">KRISHNA Dual Space (Engine Test)</string>', "app label"))

def native_makefile(s):
    for line in s.splitlines():
        if "Utils/AntiDetection.cpp" in line or "Utils/VirtualSpoof.cpp" in line:
            s = s.replace(line + "\n", "")
    if "Utils/AntiDetection.cpp" in s or "Utils/VirtualSpoof.cpp" in s:
        raise SystemExit("Could not remove identity/anti-detection native objects")
    return s
edit("Bcore/src/main/cpp/Android.mk", native_makefile)

def native_api(s):
    pattern = r"public static native void setSpoofedProps\(String\[\] keys, String\[\] values\);"
    new, count = re.subn(pattern,
        "public static void setSpoofedProps(String[] keys, String[] values) { /* identity spoofing disabled */ }",
        s, count=1)
    if count != 1:
        raise SystemExit("Could not disable native property-spoof API")
    return new
edit("Bcore/src/main/java/com/tegufy/blackbox/core/NativeCore.java", native_api)

def activity_thread(s):
    s = replace_once(s, "        applyProfileSpoofConfig(getAppConfig());\n", "", "spoof call")
    start = s.find("    /**\n     * Applies the per-profile device spoof config")
    if start < 0:
        raise SystemExit("Could not find profile spoof implementation")
    end = s.rfind("\n}")
    if end < start:
        raise SystemExit("Could not locate class end for spoof removal")
    return s[:start] + "    // Device identity spoofing code intentionally excluded from this build.\n" + s[end:]
edit("Bcore/src/main/java/com/tegufy/blackbox/app/BActivityThread.java", activity_thread)

def hide_unsafe_preferences(s):
    # Remove the complete unsafe preference elements. The upstream preference
    # library does not define app:visible, so hiding them via that attribute
    # causes Android resource linking to fail.
    for key in ("root_hide", "disable_flag_secure"):
        pattern = rf'<SwitchPreferenceCompat\\b(?:(?!>).)*?app:key="{key}"(?:(?!>).)*?(?:/>|>.*?</SwitchPreferenceCompat>)'
        s, count = re.subn(pattern, "", s, count=1, flags=re.DOTALL)
        if count != 1:
            raise SystemExit(f"Could not remove unsafe preference: {key}")
    return s

edit("app/src/main/res/xml/setting.xml", hide_unsafe_preferences)

# Per-profile device spoof and Xposed controls are removed from the UI.
edit("app/src/main/res/xml/profile_setting.xml", lambda s:
    '<?xml version="1.0" encoding="utf-8"?>\n'
    '<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android" '
    'xmlns:app="http://schemas.android.com/apk/res-auto" />\n'
)

print("BlackBox source sanitized: branding changed; anti-detection and identity spoofing hooks excluded.")
