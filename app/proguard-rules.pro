# ProGuard / R8 rules for Earned Clone

# Keep Hilt generated code
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp { *; }
-keep class * extends dagger.hilt.android.HiltViewModel { *; }
-keep class * extends dagger.hilt.android.HiltWorker { *; }

# Keep Room entities and DAOs
-keep class com.earnedclone.core.domain.model.** { *; }
-keep class com.earnedclone.core.data.dao.** { *; }
-keep class com.earnedclone.core.data.database.** { *; }

# Keep Kotlin serialization
-keep class kotlinx.serialization.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}

# Keep Firebase
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Keep Play Integrity
-keep class com.google.android.play.core.integrity.** { *; }

# Keep Stripe
-keep class com.stripe.** { *; }

# Keep Health Connect
-keep class androidx.health.connect.** { *; }

# Keep Coil
-keep class coil.** { *; }

# Keep WorkManager
-keep class androidx.work.** { *; }

# Keep Biometric
-keep class androidx.biometric.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep Navigation
-keep class androidx.navigation.** { *; }

# Keep Hilt Navigation
-keep class androidx.hilt.navigation.** { *; }

# Keep Coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep OkHttp
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

# Keep Gson (if used)
-keep class com.google.gson.** { *; }

# Keep Kotlinx datetime
-keep class kotlinx.datetime.** { *; }

# Keep AndroidX
-keep class androidx.** { *; }

# Keep our app classes
-keep class com.mainpintar.** { *; }

# Optimize
-optimizationpasses 5
-allowaccessmodification
-mergeinterfacesaggressively

# Don't warn about missing classes
-dontwarn kotlinx.coroutines.**
-dontwarn kotlinx.serialization.**
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn com.google.android.play.**
-dontwarn com.stripe.**
-dontwarn androidx.health.connect.**
-dontwarn coil.**
-dontwarn okhttp3.**
-dontwarn okio.**