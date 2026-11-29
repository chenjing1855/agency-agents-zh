plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "cn.agencyagents.zh"
    compileSdk = 35

    defaultConfig {
        applicationId = "cn.agencyagents.zh"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    sourceSets {
        getByName("main") {
            assets.srcDir(rootProject.layout.projectDirectory.dir("scripts/generated_android_assets"))
        }
    }
}

dependencies {
    implementation("androidx.core:core:1.15.0")
}
