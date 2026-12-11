# Shuraim 1995 — Android app

A native Kotlin + Jetpack Compose Android Studio project for organizing Sheikh Shuraim's 1995 Taraweeh recitations by night. It includes a 30-night collection screen, per-night audio import, and playback using Android's built-in media player.

## Open in Android Studio

1. Open this repository as a project (the root directory containing `settings.gradle.kts`).
2. Allow Gradle sync to complete; Android Studio will download the Android Gradle Plugin and Compose dependencies.
3. Run the `app` configuration on an emulator or Android device (Android 6.0 / API 23 or later).

Use **Add audio** or the plus button on a night to choose an audio file on your device. The app uses Android's document picker, so it does not need broad storage access. Audio itself is not bundled: the recordings are copyrighted media and this project does not claim to have sourced or verified recordings. Import recordings you have permission to use. The current prototype keeps imported selections in memory; relaunching the app clears the playlist assignments.

## Project layout

- `app/src/main/java/org/shuraim/ramadan1995/MainActivity.kt` — Compose interface and playback.
- `app/src/main/AndroidManifest.xml` — app entry point.
