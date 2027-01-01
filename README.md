# KRISHNA Dual Space

A free, stability-first Android multi-account / virtual-space project.

## Project direction
This is a full rebuild of the earlier DUEL_APP. The legacy Work Profile implementation is removed from the rebuild branch. The old `main` branch remains preserved until the new app passes build and device validation.

## Target device
- First validation target: Samsung Galaxy A03, Android 13.
- Minimum SDK: Android 12 (31), subject to the engine's tested compatibility.
- New application ID: `com.krishna.dualspace` so the rebuild installs separately from old DUEL_APP builds.

## Planned capabilities
- Import installed apps or APKs into isolated virtual instances.
- Multiple instances of a supported app.
- Per-instance app data and storage separation.
- Clone launcher with search.
- Launch, pause/resume, and remove virtual instances.
- Notification forwarding where supported by the virtualization engine.
- Dark/light theme, app lock, and clear per-feature compatibility status.

## Engine decision
VirtuAndroid is the closest technical candidate, but it is **not approved for integration or distribution yet**. Its upstream README identifies GPL-3.0 and says the underlying VirtualApp code prohibits commercial use. The reviewed source also has a broad virtual-core permission manifest and sets `enableStrongIOSandbox=false` by default. Its current build requires Gradle 9.5.0, AGP 9.3.1, Java 21, compile SDK 37, NDK 29.0.14206865, CMake 3.31.6, and recursive submodules. License, permissions, hardening, and Android 13 device tests must be resolved first.

Candidate repository: https://github.com/virtuandroid/VirtuAndroid

A separate outcome-focused candidate, TwinnDroid, creates renamed APK copies installed by Android and optionally uses Work Profile; it is **not** a virtual container and has GPLv3 plus additional attribution/rebranding terms. It is not being substituted without an explicit architecture decision.

See [the engine review](docs/ENGINE_REVIEW_2027-01-01.md) for the full decision.

## Honest status
The current branch contains the new host shell, a backend interface, private APK staging, a saved APK list, and removal of staged APK files. The APK importer validates package metadata, caps imports at 200 MB, and stores files in app-private storage. GitHub Actions run #47 successfully built and uploaded a debug APK for the earlier APK-staging milestone. A real virtualisation engine has **not** yet been integrated. Clone install/launch/data separation, multi-account instances, virtual pause/resume, clone launcher entries, and virtual uninstall are not working features at this milestone.

## Build and test gates
1. Pin the selected engine and all submodules to reviewed commit SHAs.
2. Verify GPL and upstream VirtualApp licensing notices.
3. Build debug APK using the required JDK/NDK/CMake versions.
4. Test a harmless sample APK on Android 13 hardware.
5. Verify persistent isolated data, process restart, and host-app crash recovery.
6. Add app-specific compatibility reporting before adding notification forwarding and multi-instance UI.
7. Publish APK only after CI and real-device tests pass.

Do not use this app to bypass another app's security, anti-cheat, payment, DRM, or account restrictions. Some apps will not work in a virtual container.
