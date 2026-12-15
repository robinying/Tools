# Add project specific ProGuard rules here.

# Fix R8 error: Library class android.content.res.XmlResourceParser implements program class org.xmlpull.v1.XmlPullParser
-dontwarn org.xmlpull.v1.**
-keep class org.xmlpull.** { *; }

# pdfbox-android optionally uses JP2 decoder and BouncyCastle encryption
-dontwarn com.gemalto.jp2.JP2Decoder
-dontwarn com.gemalto.jp2.JP2Encoder
-dontwarn org.bouncycastle.**

# SLF4J — used by epublib and pdfbox for logging
-keep class org.slf4j.** { *; }

# Kotlin Serialization — keep @Serializable Navigation routes and serializers
-keepattributes *Annotation*, InnerClasses, Signature
-dontnote kotlinx.serialization.AnnotationsKt

-keep class kotlinx.serialization.** { *; }
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class androidx.navigation.serialization.** { *; }

-keep,includedescriptorclasses class com.robin.tools.navigation.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}

# Keep JNI / native bridges
-keep class org.opencv.** { *; }
-keep class com.arthenica.ffmpegkit.** { *; }
-dontwarn com.arthenica.ffmpegkit.**

# Keep Room entities & DAOs
-keep class com.robin.tools.**Entity { *; }
-keep class com.robin.tools.**Dao { *; }
-keep class com.robin.tools.**Database* { *; }

# Keep ViewModels instantiated via reflection
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    <init>(...);
}
