# =============================================================================
# SoilIt v2.2 ProGuard / R8 Full-Mode Rules
# Engineered for maximum DEX compaction with zero runtime reflection crashes
# across TFLite, Room, DataStore, WorkManager, CameraX, OkHttp, Coil, and Gson.
# =============================================================================

# --- Aggressive Class & Package Compaction ---
-repackageclasses 's'
-allowaccessmodification
-optimizationpasses 5

# --- Strip Verbose / Debug / Info Android Logging in Release ---
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# --- TensorFlow Lite (Native JNI Bindings & Interpreter) ---
-keep class org.tensorflow.lite.** { *; }
-dontwarn org.tensorflow.lite.**

# --- SoilIt Data Models, Remote DTOs & Local Persistence ---
-keep class com.github.user.soilitouraplication.data.model.** { *; }
-keep class com.github.user.soilitouraplication.data.remote.** { *; }
-keep class com.github.user.soilitouraplication.data.local.** { *; }

# --- Gson & Generic TypeToken Safety (R8 Full Mode Critical) ---
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# --- Room Database & Entities (Package-Stable for Generated *_Impl Lookups) ---
-keep class * extends androidx.room.RoomDatabase {
    public <init>();
}
-keep @androidx.room.Entity class * { *; }

# --- DataStore Preferences Protobuf (R8 Full Mode Field Reflection Safety) ---
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# --- WorkManager Workers (Reflective Instantiation by WorkerFactory) ---
-keep class com.github.user.soilitouraplication.ai.ModelSyncWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keepclassmembers class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# --- AndroidViewModel (Reflective Instantiation by ViewModelProvider) ---
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}

# --- Suppress Benign Warnings for Optional JVM / TLS / Annotation Classes ---
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
