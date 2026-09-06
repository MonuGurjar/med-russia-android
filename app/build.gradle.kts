import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// 1. Read Supabase credentials from local.properties
val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}

val supabaseUrl = localProperties.getProperty("SUPABASE_URL") 
    ?: System.getenv("SUPABASE_URL") 
    ?: ""
val supabaseAnonKey = localProperties.getProperty("SUPABASE_ANON_KEY") 
    ?: System.getenv("SUPABASE_ANON_KEY") 
    ?: ""
val platformApiUrl = localProperties.getProperty("PLATFORM_API_URL") 
    ?: System.getenv("PLATFORM_API_URL") 
    ?: "https://medrussia-platform.onrender.com"

// 2. Read Keystore credentials from keystore.properties
val keystoreProperties = Properties().apply {
    val keystorePropertiesFile = rootProject.file("keystore.properties")
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.medrussia.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.medrussia.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "1.1.5"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Expose credentials to BuildConfig safely
        buildConfigField("String", "SUPABASE_URL", "\"$supabaseUrl\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"$supabaseAnonKey\"")
        buildConfigField("String", "PLATFORM_API_URL", "\"$platformApiUrl\"")
    }

    signingConfigs {
        create("release") {
            val keyStoreFilePath = keystoreProperties.getProperty("storeFile") ?: "../medrussia-release.jks"
            val keyStoreFile = rootProject.file(keyStoreFilePath)
            if (keyStoreFile.exists()) {
                storeFile = keyStoreFile
                storePassword = keystoreProperties.getProperty("storePassword") ?: "MedRussia2026SecureKey"
                keyAlias = keystoreProperties.getProperty("keyAlias") ?: "medrussia_release_key"
                keyPassword = keystoreProperties.getProperty("keyPassword") ?: "MedRussia2026SecureKey"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            signingConfig = signingConfigs.getByName("release")
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    // Java 21 Configuration
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlin {
        jvmToolchain(21)
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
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
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.coil.compose)

    // Supabase Kotlin SDK (Auth, PostgREST DB, Realtime WebSocket, Storage)
    implementation(platform(libs.supabase.bom))
    implementation(libs.supabase.auth)
    implementation(libs.supabase.postgrest)
    implementation(libs.supabase.realtime)
    implementation(libs.supabase.storage)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.androidx.ui.tooling)

    // Unit Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.1")
}
