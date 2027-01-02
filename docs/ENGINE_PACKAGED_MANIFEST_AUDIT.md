# Engine packaged-manifest audit

## Why this gate exists
A successful upstream Gradle build or Android 13 process-start smoke test does not establish that the packaged engine is safe to embed in KRISHNA Dual Space. The APK's merged manifest can include permissions and exported components from library modules that are not visible in the app manifest alone.

## Automated audit added
The isolated API 33 workflow now inspects the built evaluation APK before emulator installation:

- Captures the packaged permission inventory with Android build tools.
- Extracts the final packaged/merged manifest using `apkanalyzer`.
- Lists broad/sensitive permissions for manual necessity review.
- Lists explicitly exported activities, aliases, services, receivers and providers.
- Fails the workflow if `.dev.CmdReceiver` is present and exported in the packaged APK.
- Uploads only manifest and log diagnostics; it does not upload the engine APK.

## Scope and limitations
This is a screening gate, not a complete security audit. It does not prove that every permission is justified, that every exported component is safe, that hidden/native hooks are secure, or that guest app data is isolated. The ISEKHON/VirtualApp source remains an evaluation-only candidate. Keep the production backend disabled until component-level license/provenance review, permission minimization, native dependency review and target-device app isolation tests pass.
