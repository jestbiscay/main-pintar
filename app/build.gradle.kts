plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.dagger.hilt.android")
    id("com.google.gms.google-services")
    id("com.google.firebase.firebase-crashlytics")
}

android {
    namespace = "com.mainpintar"
    compileSdk = rootProject.ext.get("android.compileSdk") as Int
    defaultConfig {
        applicationId = "com.mainpintar"
        minSdk = rootProject.ext.get("android.minSdk") as Int
        targetSdk = rootProject.ext.get("android.targetSdk") as Int
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = rootProject.ext.get("compose.compiler.version") as String
    }
    packagingOptions {
        resources.excludes += "META-INF/*.kotlin_module"
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("KEYSTORE_PATH") ?: "")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS")
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }
}

dependencies {
    // Core modules
    implementation(project(":core:domain"))
    implementation(project(":core:data"))
    implementation(project(":core:engine"))
    implementation(project(":core:integrity"))
    implementation(project(":core:dpc"))

    // AndroidX & Compose
    implementation(platform("androidx.compose:compose-bom:${rootProject.ext.get("compose.bom.version")}"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material3:material3-window-size-class")
    implementation("androidx.activity:activity-compose:${rootProject.ext.get("activity.version")}")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:${rootProject.ext.get("lifecycle.version")}")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:${rootProject.ext.get("lifecycle.version")}")
    implementation("androidx.navigation:navigation-compose:${rootProject.ext.get("navigation.version")}")
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.core:core-splashscreen:1.0.1")

    // Hilt
    implementation("com.google.dagger:hilt-android:${rootProject.ext.get("hilt.version")}")
    ksp("com.google.dagger:hilt-compiler:${rootProject.ext.get("hilt.version")}")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    implementation("androidx.hilt:hilt-work:1.2.0")

    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:${rootProject.ext.get("firebase.bom.version")}"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-functions-ktx")
    implementation("com.google.firebase:firebase-messaging-ktx")
    implementation("com.google.firebase:firebase-appcheck-playintegrity")
    implementation("com.google.firebase:firebase-crashlytics-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")
    implementation("com.google.firebase:firebase-config-ktx")
    implementation("com.google.firebase:firebase-installations-ktx")

    // Play Integrity & Billing
    implementation("com.google.android.play:integrity:${rootProject.ext.get("play.integrity.version")}")
    implementation("com.android.billingclient:billing-ktx:${rootProject.ext.get("play.billing.version")}")


    // Health Connect
    implementation("androidx.health.connect:connect-client:${rootProject.ext.get("health.connect.version")}")

    // Coil
    implementation("io.coil-kt:coil-compose:${rootProject.ext.get("coil.version")}")

    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:${rootProject.ext.get("kotlinx.serialization.version")}")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:${rootProject.ext.get("kotlinx.coroutines.version")}")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:${rootProject.ext.get("datastore.version")}")

    // WorkManager
    implementation("androidx.work:work-runtime-ktx:${rootProject.ext.get("work.version")}")

    // Biometric
    implementation("androidx.biometric:biometric:${rootProject.ext.get("biometric.version")}")

    // Profile Installer
    implementation("androidx.profileinstaller:profileinstaller:${rootProject.ext.get("profileinstaller.version")}")

    // Testing
    testImplementation("junit:junit:${rootProject.ext.get("junit.version")}")
    testImplementation("org.mockito:mockito-core:5.11.0")
    testImplementation("io.mockk:mockk:${rootProject.ext.get("mockk.version")}")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:${rootProject.ext.get("espresso.version")}")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.compose.ui:ui-test-manifest")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-tooling-data")
}
