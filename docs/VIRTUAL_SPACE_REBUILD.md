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
4. **Multi-instance management:** profile shell is now implemented (up to five named profiles with separate app-private directories); actual per-app install/data/process isolation remains blocked until the virtualization proof of concept passes.
5. **User features:** clone launcher, pause/resume, uninstall, notifications, app lock, backups, and resource controls, each tested separately.
6. **Release:** build signed debug/release APKs and test on Android 13 (Galaxy A03) before calling any feature working.

## Acceptance criteria
- Personal app data is not modified by a virtual instance.
- Each instance has a distinct, persistent data directory.
- A failed app launch does not crash the host app.
- App installation, launch, pause/resume, removal, and notification behavior are reported truthfully.
- No feature is marked Working until tested on Android 13 hardware.
- Unsupported apps show a clear reason rather than silently failing.

## Current milestone (2027-01-01)
- **Implemented in host app:** APK document picker, validation of selected APK metadata, copy into app-private `files/staged_apks/` (200 MB limit), persistent local APK list with size display, removal of staged APK files, SHA-256 integrity metadata, malformed-index handling, and import quotas (20 files / 500 MB total; 200 MB per APK).
- **Implemented profile shell:** up to five named account profiles; create, select, rename, and delete; each profile receives its own app-private directory under `files/virtual_accounts/<uuid>`; deleting a profile removes only that profile directory; one profile must always remain.
- **Not implemented:** installing staged APKs into those profiles, running cloned apps, isolating third-party app databases/preferences, multiple live app instances, pause/resume of virtual processes, virtual launcher entries, or virtual uninstall.
- **Truthful feature boundary:** profile management is working host-side account metadata/storage scaffolding, not a functional Multiple Accounts clone. The app runtime engine is still not integrated.
- **Integrity note:** SHA-256 is recorded for each staged APK; this is metadata for integrity checks, not a signature/trust verdict.
- **Build check:** GitHub Actions run #52 (`53101880890`) passed on commit `1bfe86f8f917b2982f6dfe8a8bbb31197321e5bb` and uploaded a debug APK artifact (2,110,817 bytes). This verifies compilation/package assembly, not Android-device behavior or virtual cloning.
- **Release warning:** APK staging is a file-management feature only. This artifact must not be advertised as a working app cloner.
