# Keep data models annotated with @Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}

# Firebase & Firestore
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Glance Widget
-keep class androidx.glance.** { *; }
