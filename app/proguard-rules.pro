# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Preserve line numbers for crash debugging
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep our app classes (critical for MVVM and Database)
-keep class com.securedocs.app.** { *; }
-keep interface com.securedocs.app.** { *; }

# Room Database - preserve all entities, DAOs and databases
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.DatabaseView class *
-keepclassmembers class * {
  @androidx.room.* <fields>;
}
-keepclassmembers @androidx.room.Dao interface * {
    <methods>;
}

# LiveData and ViewModel
-keep class * extends androidx.lifecycle.ViewModel {
    <init>();
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    <init>(android.app.Application);
}

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Serialization (for Gson and JSON parsing)
-keepattributes Signature
-keepattributes *Annotation*
-keep class sun.misc.Unsafe { *; }
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Security & Encryption classes
-keep class org.bouncycastle.** { *; }
-keep class androidx.security.crypto.** { *; }
-keepclassmembers class * {
    *** decrypt(...);
    *** encrypt(...);
}

# Glide image loading
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
  <init>();
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}

# Retrofit & OkHttp (for future cloud support)
-keepattributes Signature, InnerClasses
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Preserve Java reflection needed by security and crypto
-keepclasseswithmembernames class * {
    native <methods>;
}

# Don't optimize to prevent potential issues with reflection
-dontoptimize

# Verbose logging
-verbose

# Output mapping for debugging
-printmapping build/outputs/mapping/release/mapping.txt

# Exception handling
-keepattributes Exception
