# DUEL APP

Android 12+ app for setting up an Android Managed Work Profile and requesting separate app installs inside it.

## Features in this build
- Minimal dark/light UI
- Installed launcher-app list with search
- Android Managed Work Profile provisioning
- Clone request through Android's cross-profile share flow
- Profile-owner side calls `DevicePolicyManager.installExistingPackage`
- Work Profile app copies have separate app data and a briefcase badge
- Notification settings shortcut and basic Work Profile guidance
- Free GitHub Actions debug APK build

## Important limits
- This does not copy another app's private data. Android installs a separate instance in the Work Profile.
- Android/OEM policy can block Work Profile provisioning, cross-profile sharing, or particular apps.
- The clone request must be handled by the DUEL APP entry in the Work Profile (briefcase badge) in Android's share sheet. If the device does not show that destination, cross-profile sharing is restricted and cloning cannot be completed on that device using this flow.
- Android launchers control home-screen pinning. After a successful install, find the app's briefcase-badge icon in the app drawer and long-press it to add a home-screen shortcut if the launcher offers that option.
- Pause/resume is controlled by Android's Work Profile switch in Quick Settings; this app does not silently toggle it.
- No force-lock or wipe-device admin policies are requested.

## Build
Run `gradle assembleDebug` with JDK 17 and Android SDK 35, or use **Actions → Android APK Build**. The debug APK is uploaded as a workflow artifact.
