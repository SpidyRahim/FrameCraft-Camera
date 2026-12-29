# FrameCraft

**Master the Art of Composition.**

FrameCraft is a native Android camera and real-time photography composition assistant built with Kotlin, Jetpack Compose, Material 3, CameraX, DataStore, MediaStore, and bundled offline ML Kit vision detectors.

## Key Features

- **Real CameraX Live Preview & Clean Capture:** Overlays render on an independent transparent Compose `Canvas` and are **never** burned into saved JPEG photographs.
- **15 Mathematically Distinct Composition Guides:**
  Rule of Thirds, Center Composition, Symmetry, Golden Ratio (Phi Grid + 7-step Fibonacci Spiral with 4 orientations), Golden Triangle, Diagonal Composition, Leading Lines, Vanishing Point (1/2/3-point perspective with draggable VP), Negative Space, Frame Within a Frame, Rule of Odds (3/5 markers), Rule of Space (flippable lead room), Foreground/Middleground/Background depth bands, Headroom Guide, and Horizon Guide.
- **Multi-Overlay Layering & Live Customization:** Combine up to 4 compatible guides simultaneously. Customize opacity, color, thickness, intersection dots, secondary guides, labels, rotation, spiral orientation, and vanishing point position — persisted across restarts with DataStore Preferences.
- **6 Built-In + Custom Photography Presets:** Street, Portrait, Landscape, Architecture, Travel, and Minimal presets, plus full create/duplicate/edit/delete support for custom presets.
- **Hardware-Aware Camera Controls:** Front/rear switching, Flash (OFF/AUTO/ON), pinch-to-zoom + quick zoom stops, tap-to-focus with AF/AE metering indicator, exposure compensation (EV), capture timer (0/3/5/10s), aspect ratios (4:3, 16:9, 1:1), and supported JPEG capture resolutions.
- **Optional Offline Smart Assistance:** Smooth hardware Horizon Level indicator (Rotation Vector / Accelerometer), bundled ML Kit Face Detection alignment markers, and bundled ML Kit Object Detection markers.
- **Real MediaStore Gallery & Learning Center:** Browse, zoom/pan, inspect EXIF metadata, share via Android Sharesheet, safely delete with Android 10+/11+ confirmation support, and learn offline across 8 photography disciplines.
- **100% Offline & Privacy-First:** Zero internet permission, zero accounts, zero analytics, zero cloud uploads.

## Architecture

Clean modular MVVM under `com.framecraft.app`:
- `core/` — design tokens, navigation, permissions, utilities (haptics, shutter sound, formatting, geometry)
- `domain/` — immutable models, repository interfaces, use cases
- `data/` — DataStore settings & presets, MediaStore + EXIF gallery, offline learning library
- `camera/` — CameraX controller, capability detector, MediaStore photo saver, `PreviewView` surface
- `composition/` — `CompositionOverlayEngine`, 15 distinct renderers, customization bottom sheet
- `smart/` — horizon sensor manager, throttled ML Kit face & object analyzers
- `ui/` — dark photography Material 3 theme & shared optical components
- `feature/` — splash, home, camera, library, presets, learning, gallery, settings

## Tech Stack & Compatibility

- Android Gradle Plugin `8.9.1` · Gradle `8.11.1` · Kotlin `2.1.0` · JDK `17`
- `minSdk = 24` · `compileSdk = 35` · `targetSdk = 35`
- Jetpack Compose BOM `2025.05.00` · Material 3 · Navigation Compose `2.8.9`
- CameraX `1.4.2` · DataStore `1.1.4` · Coil `2.7.0` · ExifInterface `1.4.0`
- Bundled ML Kit Face Detection `16.1.7` & Object Detection `17.0.2`

See [RELEASE.md](RELEASE.md) for signed APK / AAB build instructions and Google Play release preparation.
