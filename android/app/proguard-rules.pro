# Flutter Wrapper
-keep class io.flutter.app.** { *; }
-keep class io.flutter.plugin.**  { *; }
-keep class io.flutter.util.**  { *; }
-keep class io.flutter.view.**  { *; }
-keep class io.flutter.**  { *; }
-keep class io.flutter.plugins.**  { *; }
-dontwarn io.flutter.embedding.**

# Keep pigeon generated classes and our API implementations
-keep class dev.masum.parcel.pigeon.** { *; }
-keep class dev.masum.parcel.api.** { *; }

# Shizuku Provider (this is referenced in AndroidManifest.xml, but keeping explicitly)
-keep class rikka.shizuku.ShizukuProvider { *; }
