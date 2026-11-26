// App module build configuration for KeyPulse
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.ridmark.keypulse"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.ridmark.keypulse"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        // Enable Jetpack Compose
        buildFeatures {
            compose true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    // Room schema export via KSP (must match Kotlin version exactly)
    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

dependencies {
    // Compose BOM managed via libs.versions.toml
    implementation(libs["androidx-core-ktx"])
    implementation(libs["androidx-lifecycle-viewmodel-compose"])
    implementation(libs["androidx-lifecycle-runtime-compose"])
    implementation(libs["androidx-activity-compose"])
    implementation(libs["androidx-fragment-ktx"])
    implementation(libs["androidx-navigation-compose"])
    implementation(libs["androidx-compose-ui"])
    implementation(libs["androidx-compose-ui-tooling-preview"])
    implementation(libs["androidx-compose-material3"])
    implementation(libs["androidx-compose-material-icons-extended"])

    // Room + KSP
    implementation(libs["androidx-room-runtime"])
    implementation(libs["androidx-room-ktx"])
    ksp(libs["androidx-room-compiler"])

    // DataStore Preferences
    implementation(libs["androidx-datastore-preferences"])

    // Ktor client
    implementation(libs["ktor-client-core"])
    implementation(libs["ktor-client-okhttp"])
    implementation(libs["ktor-client-content-negotiation"])
    implementation(libs["ktor-serialization-kotlinx-json"])

    // Timber logging
    implementation(libs["timber"])

    // Lifecycle runtime
    implementation(libs["androidx-lifecycle-runtime-ktx"])
}