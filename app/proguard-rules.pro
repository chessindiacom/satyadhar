# Satyadhar Release Hardening & ProGuard Rules

# Keep all data models so JSON/serialization and reflection remain intact in minified builds
-keep class com.example.data.** { *; }
-keepclassmembers class com.example.data.** { *; }

# Respect @androidx.annotation.Keep across the project
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Preserve enums used in DataStore and JSON serialization
-keepclassmembers enum com.example.data.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Service & BroadcastReceiver entry points referenced in AndroidManifest.xml
-keep class com.example.service.FitnessForegroundService
-keep class com.example.service.CyclingTrackerService
-keep class com.example.service.BootCompletedReceiver
-keep class com.example.service.SleepSegmentReceiver
-keep class com.example.service.ActivityTransitionReceiver

# OkHttp & ML Kit warnings
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn com.google.mlkit.**

# Preserve stack trace line numbers
-keepattributes SourceFile,LineNumberTable
