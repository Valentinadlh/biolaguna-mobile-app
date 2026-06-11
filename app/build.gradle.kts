import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    // Serialization
    alias(libs.plugins.kotlin.serialization)
}

/**
 * Lee variables desde local.properties
 */
val localProperties = Properties().apply {

    val localFile =
        rootProject.file(
            "local.properties"
        )

    if (localFile.exists()) {
        load(
            localFile.inputStream()
        )
    }
}

val supabaseUrl =
    localProperties.getProperty(
        "SUPABASE_URL"
    ) ?: ""

val supabaseAnonKey =
    localProperties.getProperty(
        "SUPABASE_ANON_KEY"
    ) ?: ""

android {

    namespace =
        "com.biolagoon.monitor"

    compileSdk = 34

    defaultConfig {

        applicationId =
            "com.biolagoon.monitor"

        minSdk = 24
        targetSdk = 34

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"

        vectorDrawables {
            useSupportLibrary = true
        }

        // BuildConfig ENV
        buildConfigField(
            "String",
            "SUPABASE_URL",
            "\"$supabaseUrl\""
        )

        buildConfigField(
            "String",
            "SUPABASE_ANON_KEY",
            "\"$supabaseAnonKey\""
        )
    }

    buildTypes {

        release {

            isMinifyEnabled =
                false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {

        sourceCompatibility =
            JavaVersion.VERSION_11

        targetCompatibility =
            JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {

        compose = true

        // NECESARIO para BuildConfig
        buildConfig = true
    }

    packaging {
        resources {
            excludes +=
                "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {

    implementation(
        libs.androidx.core.ktx
    )

    implementation(
        libs.androidx.activity.compose
    )

    implementation(
        libs.androidx.lifecycle.runtime.ktx
    )

    implementation(
        libs.androidx.lifecycle.viewmodel.compose
    )

    implementation(
        libs.androidx.lifecycle.runtime.compose
    )

    // Compose BOM
    implementation(
        platform(
            libs.androidx.compose.bom
        )
    )

    implementation(
        libs.androidx.compose.ui
    )

    implementation(
        libs.androidx.compose.ui.graphics
    )

    implementation(
        libs.androidx.compose.ui.tooling.preview
    )

    implementation(
        libs.androidx.compose.material3
    )

    implementation(
        libs.androidx.compose.material.icons.extended
    )

    implementation(
        libs.androidx.compose.ui.text.google.fonts
    )

    debugImplementation(
        libs.androidx.compose.ui.tooling
    )

    // Navigation
    implementation(
        libs.androidx.navigation.compose
    )

    // OSMDroid
    implementation(
        libs.osmdroid
    )

    // CameraX + ML Kit
    implementation(
        libs.androidx.camera.core
    )

    implementation(
        libs.androidx.camera.camera2
    )

    implementation(
        libs.androidx.camera.lifecycle
    )

    implementation(
        libs.androidx.camera.view
    )

    implementation(
        libs.mlkit.barcode.scanning
    )

    // Coroutines
    implementation(
        libs.kotlinx.coroutines.android
    )

    implementation(
        libs.kotlinx.datetime
    )

    // Supabase
    implementation(
        libs.supabase.postgrest
    )

    implementation(
        libs.supabase.auth
    )

    // Ktor
    implementation(
        libs.ktor.client.core
    )

    implementation(
        libs.ktor.client.okhttp
    )

    implementation(
        libs.ktor.client.content.negotiation
    )

    implementation(
        libs.ktor.serialization.kotlinx.json
    )

    // JSON Serialization
    implementation(
        libs.kotlinx.serialization.json
    )
}