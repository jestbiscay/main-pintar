plugins {
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("androidx.room")
}

android {
    namespace = "com.mainpintar.core.data"
    compileSdk = rootProject.ext.get("android.compileSdk") as Int
    defaultConfig {
        minSdk = rootProject.ext.get("android.minSdk") as Int
        targetSdk = rootProject.ext.get("android.targetSdk") as Int
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = false
    }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:engine"))

    // Room
    implementation("androidx.room:room-runtime:${rootProject.ext.get("room.version")}")
    implementation("androidx.room:room-ktx:${rootProject.ext.get("room.version")}")
    ksp("androidx.room:room-compiler:${rootProject.ext.get("room.version")}")

    // Coroutines & Flow
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:${rootProject.ext.get("kotlinx.coroutines.version")}")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:${rootProject.ext.get("kotlinx.coroutines.version")}")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:${rootProject.ext.get("datastore.version")}")
    implementation("androidx.datastore:datastore-core:${rootProject.ext.get("datastore.version")}")

    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:${rootProject.ext.get("kotlinx.serialization.version")}")

    // WorkManager
    implementation("androidx.work:work-runtime-ktx:${rootProject.ext.get("work.version")}")

    // AndroidX
    implementation("androidx.annotation:annotation:1.7.0")
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:${rootProject.ext.get("lifecycle.version")}")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:${rootProject.ext.get("lifecycle.version")}")
}
