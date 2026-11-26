# ===== KeyPulse ProGuard / R8 Rules =====
# Keep Kotlin serialization classes and serializers
-keep class com.ridmark.keypulse.model.** { *; }
-keep class com.ridmark.keypulse.data.local.** { *; }
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
    *** INSTANCE;
}
-keep class kotlinx.serialization.json.Json { *; }
-keepattributes *Annotation*

# Ktor client
-keep class io.ktor.** { *; }
-keep class io.ktor.client.** { *; }
-keep class io.ktor.server.** { *; }
-dontwarn io.ktor.**

# OkHttp + Okio
-keep class okhttp3.** { *; }
-dontwarn okhttp3.**
-keep class okio.** { *; }
-dontwarn okio.**

# Room database
-keep class androidx.room.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keepclassmembers class * {
    @androidx.room.* <fields>;
    @androidx.room.* <methods>;
}
-dontwarn androidx.room.**

# Kotlin coroutines
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# Timber (no logging in release)
-keep class timber.log.Timber { *; }
-dontwarn timber.log.Timber

# Application entry point & DI
-keep class com.ridmark.keypulse.di.KeyPulseApplication { *; }

# Keep generic signatures for serialization
-keepattributes Signature
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault