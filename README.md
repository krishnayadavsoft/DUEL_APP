# DUEL APP

Android 12+ app for setting up an Android Managed Work Profile and installing separate app copies there.

## Features
- Minimal dark/light interface
- Installed launcher-app list with search
- Android Managed Work Profile provisioning
- Extracts selected app base APK and split APKs, then shares the bundle to Work Profile
- Uses Android PackageInstaller inside Work Profile; Android shows install approval
- Separate app data and a briefcase-badged launcher icon
- Work Profile pause/resume guidance and notification settings shortcut
- Free GitHub Actions debug APK build

## Important limits
- This installs a separate copy from APK files. It does not copy private app data, login sessions, or in-app files.
- Android must permit Work Profile creation and cross-profile file sharing.
- In Work Profile, Android may ask you to allow DUEL APP to install unknown apps, then approve each installation.
- Apps with incompatible signatures, device-bound licensing, unsupported splits, or enterprise restrictions may fail.
- Home-screen shortcut placement is controlled by the launcher. After installation, long-press the briefcase-badged app icon and choose Add to Home screen if available.
- Pause/resume is controlled by Android's Work Profile switch in Quick Settings.
- No force-lock or wipe-device admin policies are requested.

## Build
Run `gradle assembleDebug` with JDK 17 and Android SDK 35, or use **Actions → Android APK Build**. The debug APK is uploaded as a workflow artifact.
