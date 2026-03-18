# Retrofit + OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keepattributes Signature
-keepattributes *Annotation*
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Gson — keep DTO classes used for serialization
-keep class com.aakhalid.nfal.app.data.remote.dto.** { *; }
-keepclassmembers class com.aakhalid.nfal.app.data.remote.dto.** { *; }

# Room — generated classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

# Hilt
-keep class dagger.hilt.** { *; }
-keepclasseswithmembers class * { @dagger.hilt.* <methods>; }

# Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
