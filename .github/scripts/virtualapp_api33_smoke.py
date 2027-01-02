#!/usr/bin/env python3
"""Android 13 emulator smoke test for the isolated VirtualApp evaluation APK."""
from pathlib import Path
import re
import subprocess
import sys
import time

PACKAGE = "io.va.exposed64"


def adb(*args, timeout=180):
    proc = subprocess.run(
        ["adb", *args],
        text=True,
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        timeout=timeout,
        check=False,
    )
    return proc.returncode, proc.stdout


def save(name, value):
    Path(name).write_text(value, encoding="utf-8")


def main():
    apk = Path(sys.argv[1] if len(sys.argv) > 1 else "")
    if not apk.is_file():
        raise SystemExit(f"Engine APK not found: {apk}")

    rc, output = adb("wait-for-device")
    if rc:
        raise SystemExit(output)
    rc, output = adb("shell", "getprop", "sys.boot_completed")
    if rc or output.strip() != "1":
        raise SystemExit(f"Emulator is not fully booted: {output}")

    rc, output = adb("install", "-r", str(apk), timeout=240)
    save("engine-install-output.txt", output)
    print(output)
    if rc or "Success" not in output:
        raise SystemExit("Engine APK installation failed")

    rc, output = adb("shell", "pm", "path", PACKAGE)
    save("engine-package-path.txt", output)
    if rc or f"package:" not in output:
        raise SystemExit(f"Package was not installed: {output}")

    rc, resolution = adb("shell", "cmd", "package", "resolve-activity", "--brief", PACKAGE)
    save("engine-launcher-resolution.txt", resolution)
    print("=== Launcher resolution ===")
    print(resolution)
    components = re.findall(
        r"^([A-Za-z0-9_.]+)/([A-Za-z0-9_.$]+)\\s*$",
        resolution,
        flags=re.MULTILINE,
    )
    if not components:
        raise SystemExit(f"No launchable activity resolved for {PACKAGE}: {resolution}")
    launcher = f"{components[-1][0]}/{components[-1][1]}"

    adb("shell", "am", "force-stop", PACKAGE)
    rc, launch_output = adb("shell", "am", "start", "-W", "-n", launcher, timeout=90)
    save("engine-launch-output.txt", launch_output)
    print("=== Explicit launch ===")
    print(launch_output)
    if rc or "Error:" in launch_output:
        raise SystemExit(f"Activity launch failed: {launch_output}")

    pid_output = ""
    for attempt in range(30):
        _, pid_output = adb("shell", "pidof", PACKAGE)
        if pid_output.strip():
            break
        time.sleep(2)
    save("engine-process-pid.txt", pid_output)

    _, package_dump = adb("shell", "dumpsys", "package", PACKAGE)
    save("engine-package-dump.txt", package_dump)
    _, activity_dump = adb("shell", "dumpsys", "activity", "activities")
    save("engine-activity-dump.txt", activity_dump)
    _, logcat = adb("logcat", "-d", "-t", "12000", timeout=90)
    save("engine-smoke-logcat.txt", logcat)

    fatal_lines = [
        line for line in logcat.splitlines()
        if "FATAL EXCEPTION" in line or f"Process: {PACKAGE}" in line
    ]
    print("=== Process PID ===")
    print(pid_output or "No live process PID found")
    print("=== Fatal markers ===")
    print("\\n".join(fatal_lines[-30:]) if fatal_lines else "No fatal markers detected")

    if not pid_output.strip():
        raise SystemExit("Launcher returned but no live engine process was found")
    if fatal_lines:
        raise SystemExit("Fatal crash marker detected in emulator logcat")
    print("PASS: package installed, launcher started, process is alive, no fatal marker found")


if __name__ == "__main__":
    main()
