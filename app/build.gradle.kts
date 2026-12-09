plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.compraclique.autovideo"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.compraclique.autovideo"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }
}
