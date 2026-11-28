# Hilt
-keepattributes *Annotation*
-keepclassmembers,allowshrinking,allowobfuscation INTERFACE class * {
    @dagger.hilt.InstallIn *;
}
-keepclassmembers,allowshrinking,allowobfuscation @interface dagger.hilt.components.SingletonComponent {
    *;
}
-keepclassmembers @dagger.hilt.android.lifecycle.HiltViewModel class * {}
-keepclasseswithmembers,allowshrinking,allowobfuscation @dagger.hilt.android.lifecycle.HiltViewModel class * {
    <init>(...);
}
-keep class * extends android.app.Application {
    <init>();
}

# Room
-keepclassmembers,allowshrinking,allowobfuscation * extends androidx.room.RoomDatabase {}
-keepclassmembers @interface androidx.room.RoomDatabase {
    *;
}
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}

# Kotlin Coroutines
-keepclassmembers class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepclassmembers class kotlinx.coroutines.android.AndroidDispatcherFactory {}

# Serialization
-keep class kotlinx.serialization.** { *; }
-keep class kotlin.Metadata { *; }
