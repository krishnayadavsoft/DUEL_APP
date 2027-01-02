# Engine import status

The BlackBox source is pinned as a Git submodule at `engine/blackbox`.

Current stage: source import complete; isolated core AAR build and host-app integration pending.

The initial isolated workflow run failed before compilation because the Android SDK setup action attempted to install the obsolete SDK package named `tools`. The evaluation workflow was updated to use the runner's preinstalled SDK manager directly and install NDK 29.0.13846066. This follow-up needs a fresh run to verify the fix.

Do not mark virtual install, multi-account, data isolation, pause/resume, or launcher integration complete until the core AAR builds and runtime tests pass on Android 13.

The SDK-manager path was then corrected to discover the preinstalled command-line tools under ANDROID_HOME; a fresh run is required to confirm the NDK install and AAR compile.
