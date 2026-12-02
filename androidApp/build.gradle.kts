import uz.otamurod.bts.buildlogic.Config

plugins {
    id("bts.android.application")
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.koin.android)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

android {
    namespace = "uz.otamurod.bts"

    defaultConfig {
        applicationId = "uz.otamurod.bts"
        versionCode = Config.Build.VERSION_CODE
        versionName = Config.Build.VERSION_NAME
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}
