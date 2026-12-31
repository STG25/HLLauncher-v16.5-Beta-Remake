plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.stg.hllauncher"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.stg.hllauncher"
        minSdk = 23
        targetSdk = 35
        versionCode = 165
        versionName = "16.5 BETA"
    }
}
