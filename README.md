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
The leading candidate is VirtuAndroid, a maintained VirtualXposed/VirtualApp-derived project. Its upstream README documents Android 5–17 support and requires Git submodules, CMake 3.31.6, and NDK 29.0.14206865. It is GPL-3.0 and warns that the underlying VirtualApp code prohibits commercial use. This project is being evaluated only for a free, non-commercial personal build unless the upstream rights holders provide different written permission.

Candidate repository: https://github.com/virtuandroid/VirtuAndroid

A smaller MIT-labelled VirtualSpace repository was also inspected, but its current implementation contains placeholder methods and does not yet provide a reliable end-to-end arbitrary APK install/launch path. It is not being used as the runtime.

## Honest status
The current branch contains the new host shell, a backend interface, and this rebuild plan. GitHub Actions successfully built and uploaded a debug APK for the host shell. A real virtualisation engine has **not** yet been integrated. Clone install/launch/data separation are not working features at this milestone.

## Build and test gates
1. Pin the selected engine and all submodules to reviewed commit SHAs.
2. Verify GPL and upstream VirtualApp licensing notices.
3. Build debug APK using the required JDK/NDK/CMake versions.
4. Test a harmless sample APK on Android 13 hardware.
5. Verify persistent isolated data, process restart, and host-app crash recovery.
6. Add app-specific compatibility reporting before adding notification forwarding and multi-instance UI.
7. Publish APK only after CI and real-device tests pass.

Do not use this app to bypass another app's security, anti-cheat, payment, DRM, or account restrictions. Some apps will not work in a virtual container.
