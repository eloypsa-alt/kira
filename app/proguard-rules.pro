# Navigation type-safe routes are @Serializable objects; keep their serializers.
-keepattributes *Annotation*, InnerClasses
-keep,includedescriptorclasses class app.kira.android.**$$serializer { *; }
-keepclassmembers class app.kira.android.** {
    *** Companion;
}
-keepclasseswithmembers class app.kira.android.** {
    kotlinx.serialization.KSerializer serializer(...);
}
