# ---------------------------------------------------------------------------------
# App-specific R8 rules. Most libraries (Retrofit, OkHttp, Room, Hilt, Firebase,
# kotlinx.serialization) ship their own consumer rules; only add what's missing.
# ---------------------------------------------------------------------------------

# Keep file/line info for readable crash reports (mapping is uploaded to Crashlytics).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# kotlinx.serialization: keep generated serializers for @Serializable classes
# (network DTOs and type-safe navigation routes).
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers @kotlinx.serialization.Serializable class ** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1>$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class **$$serializer { *; }
-keep,includedescriptorclasses class com.example.template.**$$serializer { *; }

# Strip verbose/debug android.util.Log calls from release builds.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
