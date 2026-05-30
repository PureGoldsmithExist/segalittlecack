plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.appvault"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.appvault"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.2.0-virtualization"

        // The virtualization engine ships native ART-hooking libraries (Pine).
        // Restrict to the ABIs the engine provides prebuilt/CMake support for.
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
    }

    // The engine bundles multiple .so; keep first to avoid merge conflicts.
    packaging {
        jniLibs.pickFirsts += listOf("**/*.so")
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // ===================================================================
    // BlackBox virtualization engine (vendored in /engine/blackbox-2.1.0).
    // This is what makes the host code below compile and run.
    //
    // It is COMMENTED OUT because the engine targets the 2021 toolchain
    // (AGP 4.0.1, jcenter, NDK + CMake) and must be wired in / ported first.
    // See INTEGRATION.md for the exact steps. Once the engine modules are
    // included in settings.gradle.kts, uncomment:
    //
    // implementation(project(":Bcore"))
    // ===================================================================
}
