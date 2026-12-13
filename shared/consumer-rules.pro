# Published to every app that uses :shared (Phase 2A-ter). Same rules as app/proguard-rules.pro:
# the routes keep their package app.kira.android.navigation.
# Navigation type-safe routes are @Serializable objects; keep their serializers.
-keepattributes *Annotation*, InnerClasses
-keep,includedescriptorclasses class app.kira.android.**$$serializer { *; }
-keepclassmembers class app.kira.android.** {
    *** Companion;
}
-keepclasseswithmembers class app.kira.android.** {
    kotlinx.serialization.KSerializer serializer(...);
}
