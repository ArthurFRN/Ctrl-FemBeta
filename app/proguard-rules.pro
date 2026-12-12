# ==============================================================================
# Ctrl+Fem - ProGuard / R8 Rules for Release & Minification
# ==============================================================================

# ------------------------------------------------------------------------------
# 1. Annotations & Data Models (JSON Serialization & Backup Export/Import)
# ------------------------------------------------------------------------------
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}

-keep class com.example.ctrlfem.data.** { *; }
-keepclassmembers class com.example.ctrlfem.data.** { *; }

# ------------------------------------------------------------------------------
# 2. WorkManager, Room Database & Startup Initialization
# Fixes crash: Failed to create an instance of androidx.work.impl.WorkDatabase
# ------------------------------------------------------------------------------
-dontwarn androidx.room.**
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class androidx.work.impl.WorkDatabase { *; }
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
-keep class androidx.work.impl.** { *; }

-keep class * extends androidx.work.Worker { *; }
-keep class * extends androidx.work.ListenableWorker { *; }
-keep class * extends androidx.work.RxWorker { *; }
-keep class * extends androidx.work.CoroutineWorker { *; }

-keep class androidx.startup.InitializationProvider { *; }
-keep class androidx.startup.** { *; }

-dontwarn androidx.work.impl.**

# ------------------------------------------------------------------------------
# 3. Jetpack Glance Widget
# ------------------------------------------------------------------------------
-keep class androidx.glance.** { *; }
-keep class com.example.ctrlfem.widget.** { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }

# ------------------------------------------------------------------------------
# 4. CryptoManager, Security & Android KeyStore
# ------------------------------------------------------------------------------
-keep class com.example.ctrlfem.data.CryptoManager { *; }
-keep class java.security.KeyStore { *; }
-keep class javax.crypto.** { *; }
-keep class android.security.keystore.** { *; }

# ------------------------------------------------------------------------------
# 5. Firebase Auth, Cloud Firestore & Google Play Services
# ------------------------------------------------------------------------------
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# ------------------------------------------------------------------------------
# 6. Kotlin Coroutines & Attributes
# ------------------------------------------------------------------------------
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, SourceFile, LineNumberTable
-keepclassmembers class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**
