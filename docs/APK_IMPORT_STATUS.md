# APK Import implementation status

## Implemented in the host app

- The Import APK button opens the Android Storage Access Framework document picker for APK files.
- The selected file is copied into the selected account profile's app-private directory (`files/virtual_accounts/<profile-id>/staged_apks/`).
- Import checks the APK ZIP archive for `AndroidManifest.xml`, asks Android PackageManager to parse the package metadata, records the app label/package name, and calculates a SHA-256 digest.
- Each profile is limited to 20 staged APKs, 200 MB per APK, and 500 MB total staged APK storage.
- Imported APKs are listed per selected profile and can be removed. No broad storage permission is requested; the picker grants access to the selected document.

## Important limitation

This is **APK file import/staging**, not virtual installation. The app currently does not install the imported package into an isolated runtime, launch it in a virtual instance, or provide cloned app data. `NotConfiguredVirtualSpaceBackend` intentionally returns `Unsupported` until a real, licensed, security-reviewed virtualization runtime is integrated and tested.

## CI verification

The host workflow runs `gradle test assembleDebug` and checks that `app/build/outputs/apk/debug/app-debug.apk` exists. It does not upload or publish this intermediate APK. The separate Android 13 engine smoke workflow validates only that the upstream engine APK can be installed and started in an API 33 emulator; it does not prove host-to-engine integration.

## Device acceptance checks still required

1. Import a valid APK from Downloads and verify the label, package name, size and SHA-256 record.
2. Reject a non-APK file and a corrupt APK without leaving a partial staged file.
3. Confirm each account profile sees only its own staged APK list.
4. Remove an imported APK and verify its private file is deleted.
5. Repeat on the Samsung Galaxy A03 / Android 13 before claiming device support.
