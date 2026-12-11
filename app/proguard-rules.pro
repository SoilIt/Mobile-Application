# SoilIt v2.0 ProGuard / R8 Rules
-keep class org.tensorflow.lite.** { *; }
-dontwarn org.tensorflow.lite.**
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.github.user.soilitouraplication.data.model.** { *; }
-keep class com.github.user.soilitouraplication.data.remote.** { *; }
