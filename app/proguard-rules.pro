# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses, Signature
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

# Google Cast OptionsProvider referenced by manifest meta-data
-keep class dev.adityacprtm.voco.cast.VocoCastOptionsProvider { *; }

# Retrofit API service interfaces
-keep,allowobfuscation,allowshrinking interface dev.adityacprtm.voco.data.remote.** { *; }

# Ktor CIO embedded server (optional JVM/SLF4J/JNA classes not present on Android)
-keep class io.ktor.server.cio.** { *; }
-keep class io.ktor.server.plugins.partialcontent.** { *; }
-dontwarn io.ktor.**
-dontwarn kotlinx.io.**
-dontwarn org.slf4j.**
-dontwarn java.lang.management.**

# OkHttp / Okio optional JVM security providers
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
