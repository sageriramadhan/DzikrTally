plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "id.my.sageri.dzikrtally"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        // Tidak bisa diganti setelah aplikasi terbit di Play Store.
        applicationId = "id.my.sageri.dzikrtally"
        minSdk = 30
        targetSdk = 37
        versionCode = 3
        versionName = "1.2.0-beta"
    }

    buildTypes {
        debug {
            // Versi uji terpasang berdampingan, jadi data versi rilis di jam tidak tersentuh.
            applicationIdSuffix = ".uji"
        }
        release {
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    useLibrary("wear-sdk")
    bundle {
        // Bahasa diganti di dalam aplikasi, jadi semua bahasa harus ikut terpasang dari Play Store.
        language { enableSplit = false }
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.wear.compose.foundation)
    implementation(libs.androidx.wear.compose.material3)
    implementation(libs.androidx.wear.compose.navigation)
    implementation(libs.androidx.wear.compose.ui.tooling)
    implementation(libs.androidx.wear.remote.interactions)
    // Kartu (tile) bulat, library stabil.
    implementation(libs.androidx.wear.tiles)
    implementation(libs.androidx.wear.protolayout)
    implementation(libs.androidx.wear.protolayout.material3)
    // Widget kecil Wear OS 7. Semuanya masih alpha.
    implementation(libs.androidx.glance.wear)
    implementation(libs.androidx.compose.remote.creation)
    implementation(libs.androidx.wear.compose.remote.material3)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
