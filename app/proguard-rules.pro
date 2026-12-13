# DroidHub R8 / ProGuard Configuration for Play-Protect Compliant Release Builds

# Keep Room entities & generated database implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# Keep Moshi / Retrofit / OkHttp networking models
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# Keep Compose & Kotlin metadata cleanly
-keep class kotlin.Metadata { *; }
-dontwarn kotlinx.coroutines.**

# Keep Google Mobile Ads / AdMob SDK classes for R8 release builds
-keep public class com.google.android.gms.ads.** { public *; }
-keep public class com.google.ads.** { public *; }
-dontwarn com.google.android.gms.ads.**

# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
}
