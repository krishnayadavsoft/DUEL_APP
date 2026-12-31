# KRISHNA APPS (DUEL_APP)

Android 12+ Kotlin starter for app discovery and Android Managed Work Profile setup.

## Current implementation
- Minimal dark/light interface
- Installed launcher-app list with search and launch
- Work Profile provisioning entry point using Android DevicePolicyManager
- Notification settings shortcut
- Free GitHub Actions debug APK workflow

## Important Android limitation
Android does not allow an ordinary app to silently duplicate another app or access its private data. A real clone runs as a separately installed app inside an Android Managed Work Profile, with separate app data. Provisioning is controlled by Android and device/OEM policy. Pause/resume is exposed through Android's work-profile controls. Some devices or manufacturers may restrict provisioning.

## Build
Run `gradle assembleDebug` with JDK 17 and Android SDK 35, or trigger **Actions → Android APK Build → Run workflow**. The debug APK is uploaded as a workflow artifact.

## Roadmap
- Validate managed-profile provisioning across Android 12–15+
- Add work-profile app inventory and install-existing flow after profile-owner setup
- Add clone launcher, per-app pause controls, and notification management
- Add signed release APK after a user-controlled signing key is configured
