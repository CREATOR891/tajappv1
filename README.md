# TAJ APP — Native Android

Kotlin + Jetpack Compose Android application. No WebView.

## Intro video
Place your own MP4 at `app/src/main/res/raw/intro.mp4`. The app plays it full-screen on launch with no Skip button, then opens the sign-in screen. If the file is absent, the app safely continues to sign-in.

## Build
GitHub Actions builds a debug APK on push to `main` or via **Actions → Build TAJ APP APK → Run workflow**. Download the `TAJ-APP-debug-apk` artifact.

## Maps
Set `MAPS_API_KEY` in GitHub Actions repository secrets (or `local.properties` for local builds). Do not commit private keys.
