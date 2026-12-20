plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Repositorio de GitHub donde se publican las Releases (cambiar si renombras el repo)
val githubRepo = "joannauzet/pila-perfecta"

android {
    namespace = "com.pilaperfecta.game"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.pilaperfecta.game"
        minSdk = 24
        targetSdk = 35
        // En CI se pasan desde el tag: -PversionName=1.2.0 -PversionCode=<n>
        versionCode = (project.findProperty("versionCode") as String?)?.toInt() ?: 1
        versionName = (project.findProperty("versionName") as String?) ?: "1.0.0"
        buildConfigField("String", "GITHUB_REPO", "\"$githubRepo\"")
    }

    buildFeatures { buildConfig = true }

    signingConfigs {
        create("release") {
            val path = System.getenv("KEYSTORE_FILE")
            if (path != null) {
                storeFile = file(path)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (System.getenv("KEYSTORE_FILE") != null)
                signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
}
