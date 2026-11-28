import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp") version "2.3.7"
    kotlin("plugin.serialization") version "2.3.21"
}

android {
    namespace = "com.ozon.notes"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ozon.notes"
        minSdk = 30
        targetSdk = 36
        versionCode = 60
        versionName = "1.14.6"

        val localProperties = Properties()
        val localPropertiesFile = rootProject.file("local.properties")
        if (localPropertiesFile.exists()) {
            localProperties.load(localPropertiesFile.inputStream())
        }
        val tmdbApiKey = localProperties.getProperty("TMDB_API_KEY") ?: "YOUR_API_KEY_HERE"
        buildConfigField("String", "TMDB_API_KEY", "\"$tmdbApiKey\"")

        val dropboxAppKey = localProperties.getProperty("DROPBOX_APP_KEY")
            ?: localProperties.getProperty("DROPBOX_API_KEY")
            ?: ""
        buildConfigField("String", "DROPBOX_APP_KEY", "\"$dropboxAppKey\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("debug")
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
    implementation(enforcedPlatform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation("androidx.graphics:graphics-shapes:1.1.0")
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.google.fonts)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.androidx.navigation.compose)
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation(libs.richeditor.compose)
    implementation(libs.androidx.adaptive)
    implementation(libs.androidx.adaptive.layout)
    implementation(libs.androidx.adaptive.navigation)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.0")
    implementation("androidx.documentfile:documentfile:1.1.0")
    val roomVersion = "2.8.4"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion") // For Coroutines/Flow support
    ksp("androidx.room:room-compiler:$roomVersion")
    
    val workVersion = "2.11.2"
    implementation("androidx.work:work-runtime-ktx:$workVersion")

    implementation(libs.coil.compose)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.serialization)
    implementation(libs.okhttp.logging)
    
    val hazeVersion = "2.0.1"
    implementation("dev.chrisbanes.haze:haze:$hazeVersion")
    implementation("dev.chrisbanes.haze:haze-blur:$hazeVersion")
    // Provides the opt-in annotation for Haze's source-to-layer renderer hook.
    implementation("dev.chrisbanes.haze:haze-utils:$hazeVersion")
}
