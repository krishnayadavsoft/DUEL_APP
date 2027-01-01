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

## Build verification

- **Host app build:** the Android workflow builds the actual KRISHNA Dual Space host app from this branch. A successful CI build confirms APK assembly only, not virtual cloning or physical-device compatibility.
- **Engine evaluation build #9:** the separate BlackBox evaluation workflow completed successfully and uploaded a 9.1 MB experimental APK. This is a standalone upstream-engine evaluation package with the application ID `com.krishna.dualspace.engine`; it is **not** the host app, is not integrated behind `VirtualSpaceBackend`, and is not approved for daily use or release. BlackBox's documented Android support and source provenance remain unresolved for the Android 13 target.
- The engine evaluation build success does not change the feature status below. Do not claim APK import, multi-account isolation, clone launcher, pause/resume, or virtual uninstall as working.

GitHub Actions run [#75](https://github.com/krishnayadavsoft/DUEL_APP/actions/runs/53102755832) passed on commit `be327e742eaa3251be6fe74f8aaec109af44b2fd` and uploaded `KRISHNA-Dual-Space-debug-apk`. This confirms Gradle compilation/package assembly only; it does not prove runtime cloning or Galaxy A03 behavior.

## Release gate
Do not advertise or publish this debug APK as a working app cloner until:
1. Engine source provenance and redistribution rights are cleared.
2. Permission model, native code and sandbox defaults are audited and hardened.
3. Engine is integrated behind `VirtualSpaceBackend`.
4. A harmless test APK passes isolated install, launch, persistent data separation, multiple instances, pause/resume, removal and crash recovery.
5. The above is tested on a physical Android 13 Galaxy A03.

Do not use this app to bypass another app's security, anti-cheat, payment, DRM, or account restrictions. Some apps will not be compatible with virtualization.
