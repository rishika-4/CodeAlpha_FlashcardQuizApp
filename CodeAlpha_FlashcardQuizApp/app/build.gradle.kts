plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.flashcardquizapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.flashcardquizapp"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
}
