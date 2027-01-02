# Third-party engine imports

## BlackBox virtual engine

- Upstream: https://github.com/ALEX5402/NewBlackbox
- Pinned upstream commit: 89b59836c66f173756a4ae258cf379a957649820
- License: Apache License 2.0 (retain the upstream LICENSE and notices; mark modified files)
- Imported path: `engine/blackbox` (Git submodule)

The upstream repository contains the BlackBox app and the `Bcore` Android library module, including Java/Kotlin framework shims, AIDL interfaces, native C/C++ hooks, and build configuration. This is an upstream source import, not yet a claim that the engine is integrated or working in KRISHNA Dual Space.

### Compatibility/build notes

- Upstream README claims Android 5.0–14.0+ and ARM64/ARMv7/x86.
- Its current Gradle version catalog specifies AGP 8.13.2; wrapper Gradle 8.14.5; Java 21; NDK 29.0.13846066; compile SDK 35.
- DUEL_APP currently uses Java 17 and Gradle 8.9, so build-toolchain compatibility must be tested separately before wiring `Bcore` into the app.
- Android 13 / Samsung Galaxy A03 runtime behavior still requires device testing. No virtual-app feature is marked complete merely because source was imported.

## APK / XAPK package handling

Candidate Kotlin-first installer library: https://github.com/solrudev/Ackpine (Apache-2.0). It supports APK and split-APK installation sessions. XAPK is a ZIP container and still needs manifest/OBB extraction and validation before passing APK splits to an installer. Evaluate API compatibility before adding the dependency.
