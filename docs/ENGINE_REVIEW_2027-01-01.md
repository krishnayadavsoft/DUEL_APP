# Engine review — 2027-01-01

## Decision: do not ship VirtuAndroid in this release yet

VirtuAndroid is the closest match to the requested in-process Virtual Space design. The reviewed upstream revision is pinned at `06ca38b925d3d038cdfabee25cce7196ca03e00d`.

Before integration, the following blockers must be resolved:

1. **License:** VirtuAndroid identifies itself as GPL-3.0, but explicitly says its VirtualApp base is owned by Jining Luohe Network Technology Co., LTD. and that commercial use is forbidden. The upstream VirtualApp repository separately says a business license must be purchased for use. This is not safe to treat as a clean, unrestricted dependency.
2. **Build/toolchain:** upstream currently requires Gradle 9.5.0, Android Gradle Plugin 9.3.1, Java 21, compile SDK 37, NDK 29.0.14206865, CMake 3.31.6, and recursive submodules. This is materially different from the current host-shell build.
3. **Security review:** the virtual-core manifest declares a very broad set of permissions (including contacts, location, SMS/call, account, media, and system-level permissions). Its build config currently sets `enableStrongIOSandbox=false`. These defaults need a permission-by-permission review and hardening before distributing an app to a personal phone.
4. **Device validation:** upstream's Android 5–17 claim is not proof of successful operation on this specific Samsung Galaxy A03 / Android 13. A real device test is mandatory for install, launch, persistent data separation, multi-instance, crash recovery, and battery/memory behavior.

## Candidate alternative (requires changing the architecture)

TwinnDroid is a more maintainable user-facing starting point for the *multi-account outcome*, but it is **not** a virtual container. It creates separately signed/renamed APK copies that Android installs as real apps; its optional sandbox uses Android Work Profile. Its repository is GPLv3 with additional attribution / rebranding terms. It supports Android 8+ and documents limitations for anti-tamper and Play Integrity apps.

This alternative must not be silently substituted for the selected Virtual Space architecture. It requires an explicit product decision.

## Current repository milestone

- The new KRISHNA Dual Space host shell builds in GitHub Actions.
- The backend interface is intentionally non-functional until an engine is legally and technically cleared.
- No app-cloning feature is marked working.
- Keep `main` and `backup/pre-virtual-rebuild-20270101` intact until a tested release candidate exists.

## Release gate

Do not publish a KRISHNA Dual Space APK as a working app cloner until licensing, source notices, permission hardening, reproducible CI build, and real-device Android 13 tests all pass.


## Additional candidate review — BlackBox (2027-01-01)

BlackBox was reviewed as a possible alternative to VirtuAndroid.

- The upstream README describes APK-path installation, per-user IDs, launch APIs, and multiple app instances.
- The upstream project explicitly says its supported range is Android 5–12, stability has not been extensively tested, and the project is for learning/communication.
- A fork claims Android 14 support but also documents known lifecycle, ContentProvider, and broadcast failures. That is not sufficient evidence for a stable Android 13 release.
- The README lists VirtualApp among its credits. The provenance and licensing of all imported/derived VirtualApp code and submodules must be checked file-by-file; the top-level Apache-2.0 notice alone is not enough to assume every component is Apache-2.0.

### Decision
BlackBox is a candidate for a controlled proof-of-concept only, not approved for production integration. Do not add its binaries or code to the app until provenance, component licenses, API-33 compatibility, and security behavior are audited. The current host shell remains honest and non-functional as a cloner until then.


## Additional candidate review — New-Blackbox fork (2027-01-01)

The FCMIKI/New-Blackbox fork was inspected as a possible Android 13 engine source.

- Its README claims Android 5–14 and documents APK-path install, launch, and user-ID APIs.
- The same README explicitly says stability has not been extensively tested and labels the project for learning/communication.
- It lists VirtualApp as a credited dependency. The fork's top-level MIT license does not, by itself, establish that every inherited VirtualApp-derived source file and submodule can be redistributed under MIT. Component-level provenance and permission are still required.
- The project build uses an older target SDK (28) and an older Gradle/AGP baseline than this app. Integration would require a separate build/toolchain and Android 13 compatibility spike.
- Its public build file contains embedded signing configuration values. Do not copy that configuration or any signing material; use only project-owned signing credentials stored in GitHub Actions secrets.

### Decision
Do not import this fork into the production branch yet. It is a proof-of-concept candidate only until code provenance/licensing is cleared, signing material is removed, the engine is isolated behind the backend interface, and Android 13 hardware tests pass. No engine has yet passed all gates.


## Additional candidate review — ISEKHON/VirtualApp (2027-01-01)

Repository: https://github.com/ISEKHON/VirtualApp

- The README advertises Android 5–14 and lists Android 14 patches, including framework transaction handling, UID and package parsing fixes.
- The README explicitly labels the project highly unstable, under active development, and not recommended for production use.
- The top-level repository declares Apache-2.0 and credits VirtualApp, Xposed components, native hooks and JNI helpers. A repository-level license does not automatically establish the license/provenance of every inherited or vendored file and submodule; a component-level audit is still required.
- Its documented test device is a Xiaomi Redmi with Snapdragon 695 on Android 14. This does not validate Samsung Galaxy A03 on Android 13.
- The README's list of tested apps includes examples marked only as installed, not necessarily fully functional.

### Decision
Do not integrate this fork into the release branch yet. It is a possible isolated proof-of-concept candidate, not a stability-cleared engine. Before adoption: pin a commit, audit all source and submodule licenses, inspect native hooks and permission behavior, build in a separate spike, and run the harmless test-app matrix on the target Android 13 device. Keep the backend disabled until those gates pass.

## Current repository verification — build run #75

- Commit: `be327e742eaa3251be6fe74f8aaec109af44b2fd`.
- GitHub Actions push and pull-request builds both passed.
- Debug APK artifact uploaded successfully (about 2.12 MB).
- This is a compile/package verification only; no emulator or physical-device test result is available from CI.
- The profile manager is host-side profile metadata/storage only. It does not yet create virtual Android users, guest package records, guest processes, or per-app isolated databases.


## ISEKHON VirtualApp isolated build evaluation — 2027-01-01

- Pinned upstream source commit: `b3c634ad7941765df3da84a207aca94b7861afae`.
- Added `.github/workflows/virtualapp-engine-evaluation.yml` to build the upstream project in a separate GitHub Actions job. The source is checked out into a temporary CI workspace; it is not copied into the KRISHNA app and no upstream APK is merged into the host APK.
- The upstream app uses application ID `io.va.exposed64`, legacy Android Support libraries, AGP 7.4.2 / Gradle 7.5, compile SDK 34 and NDK 21.4.7075529. This is a separate toolchain from the host app's Kotlin / AGP 8.7.3 build.
- The engine library manifest requests a very broad permission set, including contacts, SMS, call logs, location, camera, microphone, account management, overlay, and system-level permissions. These must be removed or justified individually before any KRISHNA distribution.
- The app manifest also includes broad package visibility and external-storage access declarations. The manifest merge result must be inspected before integration.
- Upstream claims Android 13+ compatibility fixes, but its documented primary hardware test is Android 14 on a Xiaomi device. Android 13 Samsung compatibility is still unverified.
- The upstream README itself labels the project highly unstable and not recommended for production.

### Current result / next gate

The isolated workflow is only a reproducible compile experiment. A successful upstream APK build would not mean the engine is safe, legally cleared, integrated, or verified on the target device. Do not enable it in the production backend until source/dependency provenance is cleared, permissions are minimized, and the runtime test matrix passes on physical Android 13 hardware.


## Isolated build result and APK manifest audit — 2027-01-01

### CI result

- The corrected isolated engine workflow passed on commit `95c039e9569feb89f305e6d4b38b34797748af48` (run #3, run ID `53153507625`). All six job steps passed, including Android SDK installation, upstream debug build, and artifact upload.
- The host-shell Android APK build also passed on the same commit (run #102, run ID `53153507586`). This is still the host shell, not an integrated cloner.
- Isolated engine artifact: `ISEKHON-VirtualApp-upstream-evaluation-only`, 29,761,497 bytes ZIP, SHA-256 `799b5720abd8a5424088fd7b576a150610f077ab58f8691f448a841f278a6e2a`. It contains arm64-v8a, armeabi-v7a, x86_64 and universal APK outputs. Artifact retention expires 2027-01-15.
- Host APK artifact: `KRISHNA-Dual-Space-debug-apk`, 2,124,729 bytes, SHA-256 `cd2c74a85d86d9ac0f0625706429586f032413e236bd4f8291119c1c8f2f7e15`. Artifact retention expires 2027-04-01.

### Source and manifest findings

- The pinned upstream root `LICENSE` is Apache License 2.0. This is a positive initial signal, but it does not replace a component-level check of vendored/native code and submodules, plus retention of required notices.
- Upstream app module uses application ID `io.va.exposed64`, min SDK 21 and target SDK 33, and includes arm64-v8a, armeabi-v7a and x86_64 outputs. The built artifacts are therefore evaluation APKs, not KRISHNA-branded integration packages.
- The app manifest declares `QUERY_ALL_PACKAGES` and `MANAGE_EXTERNAL_STORAGE`, allows app backup, and exposes a command broadcast receiver. These are privacy/security review items; they must not be carried into KRISHNA without a narrowly justified design and hardening.
- The source app manifest also has an exported APK installer alias and an exported share bridge. Intent filters and validation must be reviewed before any integration.
- The engine's library manifest and native components still require full merged-manifest and permission audit. Do not infer that the app manifest excerpt is the complete permission surface.

### Decision

The compile blocker is fixed and the isolated upstream project now builds successfully. Integration remains blocked: build success does not demonstrate runtime compatibility, safe permission scope, process isolation, account data isolation, or stability on Samsung Galaxy A03 / Android 13. Keep the backend disabled and keep the engine artifact separate. Next engineering gate is a source/dependency and merged-manifest audit, followed by a minimal test harness and physical-device validation; no working-cloner claim is allowed before those pass.


## Deeper library-manifest and exported-component audit — 2027-01-01

A follow-up source inspection found additional blockers that are more serious than the app-manifest declarations alone:

- The engine library manifest contains a very large legacy permission list, including contacts, calendar, SMS, call logs, phone state, microphone, camera, location, account management, usage stats, overlay, external storage, package install/delete, app-data clearing, protected system permissions, and many vendor-specific Samsung / Google permissions. Most are not appropriate for a general-purpose app-cloning container and many are unavailable to ordinary third-party apps. The manifest must be reduced and each retained permission justified; simply compiling the project does not make these permissions usable.
- The upstream app manifest exports `io.virtualapp.dev.CmdReceiver` without an explicit permission. Its source accepts commands such as clone, launch, update, uninstall, clear, kill and GMS install through broadcast extras. This is a high-priority exported attack surface: a third-party app may be able to send commands to the receiver. It must be removed from a production build or made non-exported / strictly permission-gated, with input validation and tests.
- The library manifest also exports several stub / chooser components and declares privileged permissions that a normal app cannot obtain. The complete merged manifest must be generated and reviewed, not inferred from one source manifest.
- The library depends on native hooking / hidden API components (`exposed-core`, `epic`, `free_reflection`, `exposed-xposedapi`, `hiddenapibypass`). Each dependency's exact licence, source provenance, Android 13 behavior and native ABI compatibility must be checked before bundling.

### Updated decision

ISEKHON/VirtualApp is **not safe to integrate as-is**. The successful isolated build is retained only as a research artifact. Before any integration experiment, create a KRISHNA-owned hardened fork/patch set that removes the exported command receiver and unnecessary permissions, validates every exported component, records all third-party licences, and builds a merged-manifest report. If the engine cannot operate after those reductions, reject it rather than requesting broad permissions from the user.


## CI smoke-test correction — 2027-01-02

The pinned ISEKHON/VirtualApp source compiled successfully in the isolated engine job. The first API 33 emulator attempt booted successfully, but the test action executed each script line independently; a multi-line shell loop was therefore parsed as an incomplete command and the smoke test stopped before APK installation. This was a CI script error, not evidence of an engine startup crash.

The smoke-test script now uses single-command checks compatible with the action runner. Intermediate engine APKs are no longer included in uploaded diagnostics; only logcat diagnostics are retained. The host APK workflow no longer runs on every rebuild-branch push and no longer uploads intermediate APK artifacts. The corrected API 33 smoke test must pass before any engine integration decision.


## Run #22 Android 13 emulator result — 2027-01-02

- Workflow run: [53249800639](https://github.com/krishnayadavsoft/DUEL_APP/actions/runs/53249800639), commit `afca4ba8cb1c34683d72b9eb4e3c4163a401aa13`.
- All 13 job steps completed successfully. The isolated evaluation APK installed on an API 33 x86_64 emulator, package path resolution succeeded, launcher invocation completed, process ID was observed, and the captured logcat contained no `FATAL EXCEPTION` / matching process fatal-exception marker.
- The packaged merged-manifest audit completed and reported **199 permissions, 16 sensitive/broad permissions requiring justification, and 9 explicitly exported components**. The `.dev.CmdReceiver` receiver was changed to non-exported in this isolated evaluation checkout and the packaged-manifest security gate passed.
- Diagnostics artifact: [virtualapp-api33-smoke-logs](https://github.com/krishnayadavsoft/DUEL_APP/actions/runs/53249800639/artifacts/18445879559). It contains manifest/permission/log diagnostics only, not an installable engine APK.
- Host compile/test workflow run #142 ([53249805141](https://github.com/krishnayadavsoft/DUEL_APP/actions/runs/53249805141)) also passed on the same commit, including unit tests and host APK packaging; the workflow intentionally does not publish the intermediate host APK.

### What this proves — and what it does not

This is an isolated engine startup smoke test on a generic API 33 x86_64 emulator. It does **not** prove the engine is integrated into KRISHNA Dual Space, that guest APK installation or execution works, that per-instance app data is isolated, or that the app is compatible with the physical Samsung Galaxy A03. It also does not clear the engine for distribution: 199 permissions and 9 exported components remain a substantial review surface, and 16 broad/sensitive permissions still require justification/minimization. Component-level licensing/native provenance and physical-device security/stability testing remain release blockers. Keep the production backend disabled.


## Dependency provenance checkpoint — 2027-01-02

A recursive tree audit of pinned upstream commit `b3c634ad7941765df3da84a207aca94b7861afae` returned 1,314 paths. The only root-level license file found was `LICENSE` (Apache-2.0); no additional `LICENSE`, `NOTICE`, or `COPYING` files were present in the scanned tree. This is not sufficient to conclude that all vendored code is Apache-2.0.

The engine build declares or vendors the following additional components that require independent provenance and licence verification before redistribution:

- Maven dependencies: `me.weishu.exposed:exposed-core:0.8.1`, `me.weishu:free_reflection:3.0.1`, `me.weishu:epic:0.11.1`, `me.weishu.exposed:exposed-xposedapi:0.4.6`, `org.lsposed.hiddenapibypass:hiddenapibypass:6.1`.
- App dependencies: Android Support 28.0.0, Glide 4.8.0, OkHttp 3.12.13, JDeferred 1.2.4, Once 1.0.3, SwitchButton 1.4.6, plus local JARs.
- Native / vendored code includes And64InlineHook, Substrate hook code, fbjni, and JNI / IO redirection components. Their exact source revisions and notices must be traced; the root Apache license is not a substitute for that inventory.

The source also builds as a standalone host app with its own application ID, launcher activities, exported share/install components, and native runtime. It is not a drop-in Android library. Embedding the whole app module into KRISHNA would risk duplicate application components and carrying its broad manifest surface. A proper integration requires extracting/isolating the engine core as a library, adapting its process/bootstrap and package-manager hooks to the host app, removing nonessential app UI/components, minimizing merged permissions, and proving guest install/launch/data isolation. This work has not been done.

### Latest host CI

- Host compile/test workflow run #144 (run ID `53260264908`) on commit `399f0ea0bc7a64756cc312b319750bb00643f699` completed successfully, including `gradle --no-daemon test assembleDebug` and the non-empty APK check.
- The workflow intentionally did not upload or publish this intermediate host APK.
- This is host build validation only; it does not change the virtualization backend status.

### Integration decision

Do not copy the upstream app module or enable `VirtualSpaceBackend` yet. The current pinned engine is an evaluation candidate, not a production-ready embeddable library. Continue with a separate engine-core extraction spike only after dependency provenance is resolved; if the core cannot be isolated without retaining unsafe permissions/components or breaking Android 13 runtime behavior, reject this candidate rather than ship a misleading or unsafe cloner.


## Additional candidate review — MultiApp and Android Virtualization Framework (2027-01-02)

### WaxMoon/MultiApp

- The upstream README advertises Android 6–13 support and multi-open app functionality, but explicitly states that the repository will no longer be maintained.
- The README identifies both the project and its `opensdk` submodule as AGPL-3.0 and asks users to contact the maintainer before publishing software. This is not an automatically cleared dependency for this product.
- Its advertised support and old changelog are not evidence of stability on the Samsung Galaxy A03 / Android 13.
- Decision: do not integrate. Maintenance status, AGPL obligations, submodule review, and physical-device validation remain unresolved.

### Android Virtualization Framework (AVF)

- Android's official framework virtualization APIs are available from API 34 (Android 14), are marked `@SystemApi`, and require the restricted `MANAGE_VIRTUAL_MACHINE` permission.
- This product targets Android 13 / API 33 on a Samsung Galaxy A03. AVF is therefore not a viable ordinary third-party-app solution for the required target.
- Decision: do not use AVF as the Android 13 cloning backend.

### Result

No reviewed candidate currently clears all of the following gates for this release: compatible license and complete source/dependency provenance, Android 13 compatibility, acceptable security/permission scope, stable guest APK install/launch, per-instance data isolation, lifecycle handling, and target-device validation.

Keep `NotConfiguredVirtualSpaceBackend` fail-closed. Do not claim APK staging or host-side profile folders are virtual cloning. Continue candidate evaluation and implementation of independently testable host-side features, but do not merge an unqualified engine or ship an intermediate APK.


### Fiki-io/Vmers — additional screening (2027-01-02)

- The README describes a full Android 15 guest OS running in an ARM64 container, not the selected in-process guest-app virtualization engine. It therefore changes the architecture and adds a full guest OS/ROM footprint.
- The repository README claims Apache-2.0, but a root `LICENSE` file could not be retrieved from the default branch during this review. Treat the license as unverified until a valid license file and third-party notices are present.
- Its CI workflow builds binaries and then uploads APK/engine outputs to an external GoFile service. This external upload step is unnecessary for our build and is a supply-chain/data-handling concern; it must not be copied into our workflows.
- The README's "production-grade" wording is a project claim, not independent validation. No target-device evidence for the Galaxy A03 / Android 13 was established in this review.
- Decision: not approved for integration. Reconsider only after license verification, source/native code audit, removal of external upload behavior, reproducible build review, resource/performance assessment, and a target-device proof of concept.


## Run #29 API 33 smoke-test result — 2027-01-02

- Workflow run: [53267680733](https://github.com/krishnayadavsoft/DUEL_APP/actions/runs/53267680733), commit `95468fa5c23d762823a7021a71affe03f29f1d02`.
- Result: **PASS**. The pinned upstream engine APK built, installed on the API 33 x86_64 emulator, resolved its launcher activity (`io.virtualapp.splash.SplashActivity`), launched through Android's monkey runner, and remained alive with process PID `2777` after the 20-second wait.
- Captured logcat contained no `FATAL EXCEPTION` or matching process fatal-exception marker.
- Diagnostics artifact: [virtualapp-api33-smoke-logs](https://github.com/krishnayadavsoft/DUEL_APP/actions/runs/53267680733/artifacts/18452964658). This contains logs and manifest diagnostics only; it is not an installable release APK.
- This closes the earlier shell-assertion syntax issue. It proves standalone engine startup on a generic API 33 emulator only. It does **not** prove guest APK install/launch, multi-account isolation, pause/resume, safe permission scope, engine embedding, or Galaxy A03 hardware compatibility.
- The smoke test still reports 199 packaged permissions and 9 explicitly exported components; 16 permissions are classified by the current audit as broad/sensitive and require justification. The workflow only hardens `.dev.CmdReceiver` in its temporary evaluation checkout; it does not resolve the remaining exported-component and permission review.
- Decision: keep the production backend fail-closed. Do not merge the upstream app APK or mark cloning features complete based on this result.
