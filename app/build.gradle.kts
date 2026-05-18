plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.runtracker"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.runtracker"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        // Isi dengan nilai dari project Appwrite kamu
        buildConfigField("String", "APPWRITE_ENDPOINT", "\"https://cloud.appwrite.io/v1\"")
        buildConfigField("String", "APPWRITE_PROJECT_ID", "\"YOUR_PROJECT_ID\"")
        buildConfigField("String", "APPWRITE_DATABASE_ID", "\"YOUR_DATABASE_ID\"")
        buildConfigField("String", "APPWRITE_RUN_COLLECTION_ID", "\"runs\"")
        buildConfigField("String", "APPWRITE_PROFILE_BUCKET_ID", "\"profile-photos\"")
        // Daftarkan API Key Google Maps di google_maps_api.xml
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons)
    implementation(libs.androidx.navigation.compose)

    // Hilt DI
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // Appwrite
    implementation(libs.appwrite)

    // Room (cache lokal)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Google Maps + GPS
    implementation(libs.maps.compose)
    implementation(libs.play.services.location)

    // Coil (load gambar)
    implementation(libs.coil.compose)

    // DataStore (simpan preferences)
    implementation(libs.datastore.preferences)

    debugImplementation(libs.androidx.ui.tooling)
}
