pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "com.android.application" || requested.id.id == "com.android.library" || requested.id.id == "org.jetbrains.kotlin.android") {
                useModule("com.android.tools.build:gradle:8.5.0")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://maven.pkg.jetbrains.space/public/p/compose/dev") }
    }
}

rootProject.name = "MainPintar"

include(
    ":core:domain",
    ":core:data",
    ":core:engine",
    ":core:integrity",
    ":core:dpc",
    ":feature:auth",
    ":feature:parent",
    ":feature:child",
    ":feature:shop",
    ":feature:shared",
    ":feature:health",
    ":app"
)
