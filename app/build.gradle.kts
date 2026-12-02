import java.util.Properties

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) load(file.inputStream())
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.gms.google.services)
    //room db
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.gramaarogya"
    //36 -> 37
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.gramaarogya"
        minSdk = 24
        //36 -> 37
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["MAPS_API_KEY"] = localProperties.getProperty("MAPS_API_KEY", "")
        manifestPlaceholders["GEMINI_API_KEY"] = localProperties.getProperty("GEMINI_API_KEY", "")
        buildConfigField("String", "MAPS_API_KEY", "\"${localProperties.getProperty("MAPS_API_KEY", "")}\"")
        buildConfigField("String", "GEMINI_API_KEY", "\"${localProperties.getProperty("GEMINI_API_KEY", "")}\"")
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
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.generativeai)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.stream.webrtc.android)
    //implementation(libs.play.services.cast.framework)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    // Google Maps API
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    implementation("com.google.maps.android:maps-compose:4.3.0")

    //Places API
    implementation("com.google.android.libraries.places:places:4.1.0")

    // Location Services
    implementation("com.google.android.gms:play-services-location:21.3.0")

    //gemini api

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.3")
    implementation("androidx.compose.ui:ui-tooling:1.9.1")

    //navigation
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    //icons
    implementation("androidx.compose.material:material-icons-extended")

    //room db
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
//// Import the Firebase BoM
//    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
//
//// AppCheck
//    implementation("com.google.firebase:firebase-appcheck")
//    implementation("com.google.firebase:firebase-appcheck-play-integrity")
//
//// Firebase Auth (if you need it)
//    implementation("com.google.firebase:firebase-auth")

    //Authentication
    implementation("com.google.android.gms:play-services-auth:21.4.0")
    implementation("com.google.android.gms:play-services-auth-api-phone:18.2.0")
    implementation("com.google.firebase:firebase-appcheck-playintegrity:19.0.1")

}