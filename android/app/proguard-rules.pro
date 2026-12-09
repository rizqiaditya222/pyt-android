# Aturan ProGuard/R8 proyek Pyt (build release, minify menyala).

# Rive: pustaka native memanggil kelas Java lewat JNI.
-keep class app.rive.** { *; }
-keep class app.rive.runtime.kotlin.** { *; }
-dontwarn app.rive.**

# kotlinx.serialization: pertahankan serializer yang dihasilkan plugin.
-keepattributes *Annotation*, InnerClasses, Signature, RuntimeVisibleAnnotations
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class **.*$Companion { kotlinx.serialization.KSerializer serializer(...); }
-if @kotlinx.serialization.Serializable class ** { static **$* *; }
-keepclassmembers class <2>$<3> { kotlinx.serialization.KSerializer serializer(...); }
-if @kotlinx.serialization.Serializable class ** { public static ** INSTANCE; }
-keepclassmembers class <1> { public static <1> INSTANCE; kotlinx.serialization.KSerializer serializer(...); }

# Retrofit: antarmuka API dibaca lewat refleksi, termasuk tipe generik suspend.
-keepattributes Exceptions
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**

# Google Sign-In (Credential Manager).
-keep class com.google.android.libraries.identity.googleid.** { *; }
