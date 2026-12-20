plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.example.gamifiedroadsafetyawareness"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.gamifiedroadsafetyawareness"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "1.2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // R8 code shrinking/optimization + unused-resource removal.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }
    testOptions {
        unitTests {
            // Robolectric needs the app's resources (strings, themes) for screen tests.
            isIncludeAndroidResources = true
        }
    }
    buildFeatures {
        compose = true
    }
    androidResources {
        noCompress += listOf("mp4", "webm")
    }
    // Demonstration videos ship in the install-time asset pack (Play Asset Delivery) for app bundles.
    assetPacks += listOf(":demo_videos")
    // Plain debug APKs (Android Studio "Run", assembleDebug) cannot carry asset packs, so debug builds
    // also bundle the videos directly to keep local testing working. Release builds rely on the pack.
    sourceSets {
        getByName("debug") {
            assets.srcDir("../demo_videos/src/main/assets")
        }
    }
    packaging {
        resources {
            // License/metadata files from dependencies that are never read at runtime.
            excludes += listOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "/META-INF/LICENSE*",
                "/META-INF/NOTICE*",
                "/META-INF/*.kotlin_module",
                "DebugProbesKt.bin",
                "kotlin-tooling-metadata.json"
            )
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Firebase (BaaS & Cloud Sync)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.storage)
    implementation(libs.firebase.functions)
    implementation(libs.firebase.messaging)

    // ID verification: Google Play services document scanner (edge detection, crop, retake, gallery
    // import) and on-device text recognition. Both use models delivered by Play services, not the APK.
    implementation(libs.mlkit.document.scanner)
    implementation(libs.mlkit.text.recognition)

    // AndroidX Media3 ExoPlayer (3D Instructional Demonstration Video Engine)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)

    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.4")
    testImplementation(libs.junit)
    // Offline screen-layout tests (simulated devices, no network, no production Firebase)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}