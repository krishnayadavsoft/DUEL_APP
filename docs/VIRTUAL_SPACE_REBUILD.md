# KRISHNA Dual Space — Virtual Space rebuild

## Selected direction
- Architecture: Virtual Space (not Android Work Profile as the cloning mechanism).
- Priority: stability on Android 13, especially Samsung Galaxy A03.
- New application ID: `com.krishna.dualspace` (version `2.0.0`).
- The existing `main` branch is preserved. Work happens on `rebuild/virtual-space-stability`; the pre-rebuild snapshot is `backup/pre-virtual-rebuild-20270101`.

## Important platform constraint
Android does not expose a public SDK API that lets an ordinary app transparently host arbitrary third-party APKs inside its own process with full app isolation. A true virtual container needs a compatible virtualization framework and careful handling of package loading, native libraries, providers, services, activities, permissions, storage, notifications, and Android 13 behavior. Some apps will remain incompatible (for example, apps relying on Play Integrity, DRM, anti-tamper, or unsupported native components).

Do not represent a launcher shortcut, Work Profile installation, or app list as a true virtual clone.

## Stability-first implementation sequence
1. **Capability spike:** select and validate a maintainable, legally usable virtualization engine against Android 13 and target-device constraints. Do not import unknown binaries or copy proprietary implementation.
2. **Engine boundary:** keep the UI independent from the engine behind `VirtualSpaceBackend`; expose explicit capability and error states.
3. **Single-app proof of concept:** install/launch one harmless test APK in an isolated virtual container; verify data separation, process lifecycle, and crash recovery.
4. **Multi-instance management:** only after the proof of concept passes, add multiple instances and per-instance storage.
5. **User features:** clone launcher, pause/resume, uninstall, notifications, app lock, backups, and resource controls, each tested separately.
6. **Release:** build signed debug/release APKs and test on Android 13 (Galaxy A03) before calling any feature working.

## Acceptance criteria
- Personal app data is not modified by a virtual instance.
- Each instance has a distinct, persistent data directory.
- A failed app launch does not crash the host app.
- App installation, launch, pause/resume, removal, and notification behavior are reported truthfully.
- No feature is marked Working until tested on Android 13 hardware.
- Unsupported apps show a clear reason rather than silently failing.

## Current milestone
**Host shell builds successfully; virtualization remains unimplemented.** GitHub Actions produced a debug APK, but the artifact is not a functional app-cloning release. No true third-party app cloning is implemented by this commit.
