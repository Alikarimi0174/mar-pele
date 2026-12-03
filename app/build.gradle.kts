plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.buffy.boardgames"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.buffy.boardgames"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    // All drawing and UI uses the Android platform APIs, so the app has no third-party dependencies.
    // The pure rule engine is tested on the JVM with JUnit; that dependency is not in the app.
    testImplementation("junit:junit:4.13.2")
}
