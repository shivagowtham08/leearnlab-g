plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.learnlab.g"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.learnlab.g"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // The experiment perf overlay (FPS, load/flip timings) only ships in debug.
            buildConfigField("Boolean", "ENABLE_DEBUG_OVERLAY", "true")
        }
        release {
            // R8 full-mode: strips/optimizes code and resources. This is the single
            // biggest runtime speedup vs a debug build. Keep rules live in
            // proguard-rules.pro (Hilt is handled automatically; serialization +
            // the @Serializable models are kept explicitly).
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("Boolean", "ENABLE_DEBUG_OVERLAY", "false")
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
        compose = true
        // BuildConfig.DEBUG / BuildConfig.ENABLE_DEBUG_OVERLAY are read by the
        // experiment host to gate remote-debugging and the perf overlay.
        buildConfig = true
    }

    // .glb 3D models are already compressed — don't let aapt re-compress them
    // (SceneView/Filament memory-maps the asset, which needs it stored uncompressed).
    androidResources {
        noCompress += "glb"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    // SceneView = Jetpack Compose wrapper around Google's Filament PBR renderer.
    // Renders the Electric Lamp experiment, AND transitively provides the raw Google Filament
    // artifacts (filament-android, gltfio-android, filament-utils-android, all 1.52.0) on the
    // compile classpath — which the Battery Lab (com.learnlab.g.ui.lesson.battery) uses directly
    // via com.google.android.filament.*. No separate Filament dependency is declared, so there is
    // a single Filament version (whatever SceneView resolves) and no duplicate/conflicting pins.
    implementation(libs.sceneview)

    // Installs the baseline profile (src/main/baseline-prof.txt) at app install so
    // hot startup + scroll paths are AOT-compiled on first run. See BASELINE_PROFILE.md.
    implementation("androidx.profileinstaller:profileinstaller:1.3.1")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
