# Redemption Overlay (Android)

Native Android app for managing redemption codes and displaying a movable floating guide above other apps.

- Add and remove redemption codes
- Codes persist locally on the device
- Floating overlay with one-tap copy buttons
- Drag by the title bar; close with ×
- Android Display over other apps permission

## Build
Open the repository root in Android Studio, sync Gradle, then choose Build > Build APK(s). Or use the GitHub Actions workflow. Debug APK output: app/build/outputs/apk/debug/app-debug.apk.

Minimum Android 8.0 (API 26). Debug builds are not Play Store release-signed.