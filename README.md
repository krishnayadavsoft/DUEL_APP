# KRISHNA Dual Space

A free, stability-first Android multi-account / virtual-space project.

## Project direction
- Architecture: in-process Virtual Space; not Android Work Profile.
- Priority: stability on Android 13, first target Samsung Galaxy A03.
- Application ID: `com.krishna.dualspace`; min SDK 31, target SDK 35.
- Work is isolated on `rebuild/virtual-space-stability`. The original `main` branch and pre-rebuild backup are preserved.

## Planned capabilities
- Import APKs into isolated virtual instances.
- Multiple instances of supported apps with separate data.
- Clone launcher, search, launch, pause/resume and remove.
- Notification forwarding where technically supported.
- Dark mode and truthful compatibility status.

## Current implemented host features
- APK picker, metadata validation, private APK staging, persistent APK list and staged-file removal.
- Per-import cap 200 MB; up to 20 staged APKs / 500 MB total.
- Up to five named host-side account profiles: create, select, rename and delete.
- Each profile has a separate app-private directory; selected profile persists.
- Profile metadata is validated and deletion has rollback protection.

**Important:** these are host-side file/profile management features only. Staged APKs are not installed or executed in virtual accounts. The profile folders are not Android user accounts and do not isolate third-party app processes or data.

## Virtualization engine decision
No engine is approved for production integration yet.

- [VirtuAndroid](https://github.com/virtuandroid/VirtuAndroid) is based on VirtualApp and declares GPL-3.0, while its README says the underlying VirtualApp is owned by Jining Luohe Network Technology Co., LTD. and commercial use is forbidden. Its native/toolchain requirements and broad permissions also need review.
- [ISEKHON/VirtualApp](https://github.com/ISEKHON/VirtualApp) advertises Android 14 fixes and an Apache-2.0 top-level license, but its own README explicitly warns that it is highly unstable and not recommended for production. It credits VirtualApp and other components; all inherited source and dependency provenance still need component-level review. Its Android 14 test device is not the target Samsung Galaxy A03 / Android 13.
- [VirtualApp2022](https://github.com/bbajie/VirtualApp2022) claims Android 13 support but describes a professional source-code purchase / commercial cooperation model. It is not a cleared free redistribution dependency.

A top-level license or README compatibility claim is not sufficient proof of redistribution rights, security, or device compatibility. See [the engine review](docs/ENGINE_REVIEW_2027-01-01.md).

## Current feature status

| Feature | Status | Notes |
|---|---|---|
| APK import | Host-side staging only | APK is copied into private storage; not installed in a virtual guest. |
| Multiple profiles | Host-side folders only | Does not create isolated Android users or guest app data. |
| Virtual APK install / launch | Not implemented | Backend intentionally remains disabled. |
| Separate cloned-app data | Not implemented / unverified | No guest process or per-instance data isolation exists yet. |
| Clone launcher | Not implemented | Requires a working guest runtime. |
| Pause / resume | Not implemented | Requires a working guest runtime. |
| Virtual uninstall | Not implemented | Only staged APK file removal is available. |
| Android 13 compatibility | Not proven | CI emulator smoke test is being added; Galaxy A03 hardware validation is still required. |

## Build and engine evaluation

- The host Android workflow compiles the KRISHNA Dual Space shell and uploads a debug APK. A successful build proves packaging only.
- The pinned ISEKHON/VirtualApp source has built successfully in a separate evaluation workflow. Its APK is not integrated into KRISHNA Dual Space.
- A new GitHub Actions workflow, `.github/workflows/virtualapp-android13-smoke.yml`, builds the pinned engine and attempts installation / startup on an Android API 33 emulator. This is an engine-startup smoke test only; it does not prove that third-party APKs can be cloned or that guest data is isolated.
- The engine source currently has an excessive legacy permission surface and an exported command receiver capable of invoking clone / uninstall / clear operations. It is not safe to ship as-is. See [the engine review](docs/ENGINE_REVIEW_2027-01-01.md).
- Keep the production backend disabled until the exported receiver is removed or securely gated, permissions and dependencies are audited, and a real guest-app test matrix passes.

## Release gate
Do not advertise or publish this debug APK as a working app cloner until:
1. Engine source provenance and redistribution rights are cleared.
2. Permission model, native code and sandbox defaults are audited and hardened.
3. Engine is integrated behind `VirtualSpaceBackend`.
4. A harmless test APK passes isolated install, launch, persistent data separation, multiple instances, pause/resume, removal and crash recovery.
5. The above is tested on a physical Android 13 Galaxy A03.

Do not use this app to bypass another app's security, anti-cheat, payment, DRM, or account restrictions. Some apps will not be compatible with virtualization.
