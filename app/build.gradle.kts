plugins {
    id("com.android.application")
}

android {
    namespace = "net.zorglub.prem"
    compileSdk = 37

    defaultConfig {
        applicationId = "net.zorglub.prem"
        minSdk = 28
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"
    }

    // Plain Java and no libraries, which keeps the APK tiny.
    enableKotlin = false

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // Sideloaded for personal use, so the debug key of this PC is enough.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
