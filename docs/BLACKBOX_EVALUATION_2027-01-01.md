# BlackBox engine evaluation — 2027-01-01

## Build result

- Workflow: https://github.com/krishnayadavsoft/DUEL_APP/actions/runs/53128024758
- Pinned upstream: TeguFy/blackbox-android at `bf1623b7d45157bbc87be46a29352dd6bbbde9fa`
- Sanitized evaluation APK compiled and uploaded successfully.
- Artifact: `KRISHNA-Dual-Space-BlackBox-engine-evaluation`
- APK archive size: 9,150,685 bytes (about 8.73 MiB).
- The artifact ZIP was downloaded and inspected: it contains one APK; the APK contains a DEX set and an ARM64 native library.
- This proves compilation and packaging only. It does not prove installation, startup, cloning, profile separation, pause/resume, or compatibility with Samsung Galaxy A03 / Android 13.

## Stop-ship findings

1. **Manifest permission surface is excessive.** The pinned upstream Bcore manifest contains 323 `uses-permission` declarations before any merge/deduplication analysis. The list includes location, camera, microphone, contacts, SMS, call-log, phone-state, account, storage-management, package-installation, overlay, and numerous OEM/launcher-specific permissions. Many are unrelated to a minimal multi-account feature and some are privileged or unavailable to ordinary third-party apps. The final merged manifest must be decoded and reviewed, and permissions must be removed at source wherever possible.
2. **Third-party provenance is incomplete.** The root repository states Apache-2.0 and credits VirtualApp, VirtualAPK, Dobby, xDL, BlackReflection, and FreeReflection. The tree also contains bundled AARs/JARs and Maven dependencies. The root LICENSE does not independently prove that every copied component, native library, bundled binary, and dependency is redistributable under Apache-2.0. Component-level notices and licenses are still required.
3. **No target-device evidence.** CI has no emulator/device test proving install or runtime behavior. Samsung Galaxy A03 / Android 13 has not been tested.
4. **No production integration.** The evaluation APK is a separate test package. It has not been added to the host app, and `NotConfiguredVirtualSpaceBackend` remains intentionally fail-closed. APK import in the host app is file staging/validation only.

## Required next work

1. Decode the built APK's merged manifest and enumerate effective permissions, exported components, providers, services, receivers, and native ABIs.
2. Trace every bundled AAR/JAR/native library and dependency to its exact source and license; add compliant NOTICE/attribution material.
3. Remove unneeded permissions and features, then rebuild and re-run manifest/security checks.
4. Add automated tests for benign test APK install/launch/uninstall, multiple profiles, storage separation, crash recovery, and pause/resume.
5. Run the resulting test build on an Android 13 emulator and then the actual Samsung Galaxy A03.
6. Only after all gates pass, implement the engine adapter behind `VirtualSpaceBackend`.

## Decision

**STOP before production integration.** Do not distribute this evaluation APK as a working app cloner and do not enable install/launch UI success states. The next milestone is manifest/dependency security and licensing audit, not feature claims.
