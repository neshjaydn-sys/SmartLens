# SmartLens ProGuard/R8 Rules

# Hilt / Dagger
-keep class dagger.hilt.** { *; }
-keep class com.smartlens.di.** { *; }

# Room
-keep class androidx.room.** { *; }
-keep class com.smartlens.data.local.** { *; }

# Retrofit / OkHttp / GSON
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep class com.google.gson.** { *; }
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes *Annotation*

# Data Models (DTOs and Entities)
# Ensure they aren't obfuscated so GSON and Room can map them
-keep class com.smartlens.data.remote.dto.** { *; }
-keep class com.smartlens.data.local.entities.** { *; }
-keep class com.smartlens.domain.models.** { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.coroutines.android.HandlerContext$HandlerPost {
    private <init>(...);
}
