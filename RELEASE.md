# FrameCraft — Build, Signing & Release Guide

## 1. Prerequisites

This project requires:
- **JDK 17** (bundled inside Android Studio Meerkat / 2024.3.1+ or Eclipse Temurin 17)
- **Android SDK** with `platforms;android-35` and `build-tools;35.0.0`
- **Gradle 8.11.1** (configured in `gradle/wrapper/gradle-wrapper.properties`)

> **Note:** Open `d:\CameraX` in Android Studio to let Android Studio automatically generate/sync `gradlew` and download the Gradle distribution + SDK components, or run `gradle wrapper` once Gradle is installed.

## 2. Building a Debug APK

```powershell
# Run unit tests
.\gradlew.bat testDebugUnitTest

# Build debug APK
.\gradlew.bat assembleDebug
```

Output path:
```
app\build\outputs\apk\debug\app-debug.apk
```

## 3. Generating a Release Keystore (One-Time)

Keep your upload keystore **outside version control** and back it up safely.

```powershell
keytool -genkeypair -v `
  -keystore C:\keys\framecraft-upload.jks `
  -alias framecraft_upload `
  -keyalg RSA -keysize 2048 -validity 10000
```

## 4. Configuring Signed Release Builds

`app/build.gradle.kts` reads signing credentials securely from environment variables so secrets are never committed:

```powershell
$env:FRAMECRAFT_KEYSTORE_PATH = "C:\keys\framecraft-upload.jks"
$env:FRAMECRAFT_KEYSTORE_PASSWORD = "YOUR_STORE_PASSWORD"
$env:FRAMECRAFT_KEY_ALIAS = "framecraft_upload"
$env:FRAMECRAFT_KEY_PASSWORD = "YOUR_KEY_PASSWORD"
```

## 5. Building Signed APK & Android App Bundle (AAB)

```powershell
# Build Play Store Android App Bundle (recommended for Play Console)
.\gradlew.bat bundleRelease

# Build standalone signed Release APK (for direct device testing)
.\gradlew.bat assembleRelease
```

Outputs:
- **AAB:** `app\build\outputs\bundle\release\app-release.aab`
- **APK:** `app\build\outputs\apk\release\app-release.apk`

R8 code shrinking and resource shrinking are enabled for `release` builds with CameraX, ML Kit, and ExifInterface keep rules defined in `app/proguard-rules.pro`.

## 6. Google Play Store Submission Checklist

- [ ] Test signed release APK on at least one physical Android device (rear camera, front camera, flash, tap-to-focus, pinch-to-zoom, horizon sensor, ML Kit toggles).
- [ ] Verify captured JPEGs saved under `Pictures/FrameCraft` contain **no** composition overlays and correct EXIF orientation.
- [ ] Verify DataStore persistence of overlay settings & custom presets across cold app restarts.
- [ ] Verify camera permission denial + "Open App Settings" recovery flow.
- [ ] Verify Android 10+/11+ photo delete confirmation dialog.
- [ ] Confirm Data Safety form: **No data collected, no data shared, 100% offline**.
- [ ] Upload high-res 512×512 app icon, feature graphic (1024×500), and phone screenshots.
- [ ] Upload `app-release.aab` to Play Console Internal Testing track first before rolling to Production.
