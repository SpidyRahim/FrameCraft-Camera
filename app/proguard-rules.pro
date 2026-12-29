# FrameCraft ProGuard / R8 Rules

# Keep CameraX camera2 internals
-keep class androidx.camera.camera2.Camera2Config$DefaultProvider { *; }

# Keep ML Kit bundled vision detectors
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_** { *; }
-dontwarn com.google.mlkit.**

# Preserve ExifInterface metadata reading
-keep class androidx.exifinterface.media.ExifInterface { *; }

# Keep Kotlin coroutines metadata
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
