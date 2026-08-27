plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room)

    id("org.jetbrains.kotlin.plugin.serialization") version "2.2.10"
}

android {
    namespace = "com.example.fintrack"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.fintrack"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {

    // ---------------------------------------------------------
    // Compose
    // ---------------------------------------------------------

    implementation(
        platform(
            libs.androidx.compose.bom
        )
    )

    implementation(
        libs.androidx.activity.compose
    )

    implementation(
        libs.androidx.compose.material3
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
        "androidx.compose.material:material-icons-extended"
    )


    // ---------------------------------------------------------
    // Android Core
    // ---------------------------------------------------------

    implementation(
        libs.androidx.core.ktx
    )

    implementation(
        libs.androidx.lifecycle.runtime.ktx
    )


    // ---------------------------------------------------------
    // Biometric Authentication
    // ---------------------------------------------------------

    implementation(
        libs.androidx.biometric
    )

    implementation(
        libs.androidx.fragment.ktx
    )


    // ---------------------------------------------------------
    // Navigation
    // ---------------------------------------------------------

    implementation(
        libs.androidx.navigation.compose
    )


    // ---------------------------------------------------------
    // Lifecycle / ViewModel
    // ---------------------------------------------------------

    implementation(
        libs.androidx.lifecycle.viewmodel.compose
    )

    implementation(
        libs.androidx.lifecycle.runtime.compose
    )


    // ---------------------------------------------------------
    // Room Database
    // ---------------------------------------------------------

    implementation(
        libs.androidx.room.runtime
    )

    implementation(
        libs.androidx.room.ktx
    )

    ksp(
        libs.androidx.room.compiler
    )


    // ---------------------------------------------------------
    // Kotlin Serialization
    // ---------------------------------------------------------

    implementation(
        "org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0"
    )


    // ---------------------------------------------------------
    // Testing
    // ---------------------------------------------------------

    testImplementation(
        libs.junit
    )

    androidTestImplementation(
        platform(
            libs.androidx.compose.bom
        )
    )

    androidTestImplementation(
        libs.androidx.compose.ui.test.junit4
    )

    androidTestImplementation(
        libs.androidx.espresso.core
    )

    androidTestImplementation(
        libs.androidx.junit
    )


    // ---------------------------------------------------------
    // Debug
    // ---------------------------------------------------------

    debugImplementation(
        libs.androidx.compose.ui.test.manifest
    )

    debugImplementation(
        libs.androidx.compose.ui.tooling
    )
}