# NEXTVM / SecondSpace engine assessment — 2027-01-01

## Decision

**Do not integrate the upstream engine into KRISHNA Dual Space yet.** The project is a plausible research candidate, not a validated runtime for the target device. No production-readiness or Android 13 Galaxy A03 compatibility claim is made.

Upstream reviewed: https://github.com/AdeelWajid/secondspace

## What was verified

- The upstream repository contains a root Apache License 2.0 file and credits NEXTVM as the underlying project.
- Its README explicitly labels the project **Alpha**.
- The architecture relies on Binder proxy interception, ActivityThread message hooking, a virtual Context, native GOT/PLT hooks, and a large set of manifest-declared stub components.
- The repository tree contains 16 Gradle modules and a native C++ hook source.
- A recursive repository-tree inspection found **no test or androidTest source files** (no paths matching conventional test source directories or *Test.kt).
- The README advertises identity spoofing and an anti-detection subsystem. These capabilities are outside the requested multi-account use case and must not be imported into this product.
- Root Apache licensing alone does not establish the licensing/provenance of every transitive dependency, copied source file, native component, or third-party asset.

## Required work before any adoption

1. Audit all source headers, dependency licenses, submodules, bundled binaries, and attribution obligations.
2. Produce a module-by-module dependency and permission inventory; remove identity spoofing, anti-detection, and any evasion-oriented code from the proposed integration scope.
3. Add automated unit/instrumentation tests for profile isolation, APK parsing, install/uninstall lifecycle, process death, crash recovery, and data-boundary enforcement.
4. Build against the exact supported toolchain and API levels; document Android 13 compatibility rather than inferring it from minSdk.
5. Run a physical-device test matrix, including the Samsung Galaxy A03 Android 13 target, with ordinary APKs that the user owns or is authorized to test.
6. Complete a security review of Binder and native hooks before enabling any guest APK execution.

## Integration rule

Do not copy this engine into the DUEL_APP branch, add a dependency, or expose an Install / Launch success state until the checks above are complete. Keep the existing backend fail-closed: unsupported operations must remain visibly unsupported rather than being simulated.

## Current product truth

The current DUEL_APP rebuild supports host-side account-profile metadata and private profile folders plus APK staging/validation. It does **not** currently provide in-process APK installation, execution, isolated guest data, pause/resume, or a virtual clone launcher.

## Deeper source and permission review

Further inspection of the upstream source found additional reasons not to integrate it as-is:

- The main VirtualEngine imports and initializes IdentitySpoofingEngine and AntiDetectionEngine as part of its startup sequence. The README and source describe root/emulator/virtual-environment detection bypass. These modules are explicitly excluded from the product scope.
- The native hook source includes `/proc/self` spoofing, filters hook-library entries from `/proc/self/maps`, and spoofs system properties. This is not merely filesystem redirection; it changes process-observable identity/runtime signals.
- The app manifest requests a broad permission set, including MANAGE_EXTERNAL_STORAGE, QUERY_ALL_PACKAGES, REQUEST_INSTALL_PACKAGES, SYSTEM_ALERT_WINDOW, foreground-service permissions, boot reception, and network access. Each permission would need a specific necessity review and removal where unnecessary.
- The native hook module pins NDK 27.1.12297006 and CMake; this adds native toolchain and ABI validation requirements on top of the 16-module Gradle migration.
- The engine source itself acknowledges that native GOT patching can SIGSEGV on some devices. That warning is material for the stability-first target.

These findings strengthen the decision to keep the current DUEL_APP backend disabled and not import the upstream code wholesale.