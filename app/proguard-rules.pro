# Keep Kotlinx Serialization generated classes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class dev.adityacprtm.voco.data.remote.dto.**$$serializer { *; }
-keepclassmembers class dev.adityacprtm.voco.data.remote.dto.** {
    *** Companion;
}

# Keep Google Cast OptionsProvider referenced by manifest meta-data
-keep class dev.adityacprtm.voco.cast.VocoCastOptionsProvider { *; }
