plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.proyectotec"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.proyectotec"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }
}


dependencies {

    // Jetpack Compose
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation(platform("androidx.compose:compose-bom:2024.05.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")

    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Firebase BOM
    implementation(platform("com.google.firebase:firebase-bom:33.1.0"))
    //Estorage
    implementation("com.google.firebase:firebase-storage-ktx")


    // Firebase SDKs
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-analytics")

    //Realtime Database
    implementation("com.google.firebase:firebase-database-ktx")
    implementation(libs.androidx.foundation)

    //Media
    implementation("androidx.media3:media3-exoplayer:1.1.1")
    implementation("io.coil-kt:coil-compose:2.5.0")
    implementation(libs.material3)

        // Librería oficial de Maps para Compose
        implementation("com.google.maps.android:maps-compose:6.2.1")
        // Servicios de Google Play para mapas
        implementation("com.google.android.gms:play-services-maps:19.0.0")
    implementation("androidx.compose.material:material-icons-extended")

    //  NUEVO: ubicación (GPS)
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation(libs.androidx.foundation.layout)

    // Debug
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Tests
    testImplementation("junit:junit:4.13.2")



}
