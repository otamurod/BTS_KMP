plugins {
    id("bts.kmp.compose.library")
}

kotlin {
    android {
        namespace = "uz.otamurod.bts.core.ui"
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":core:domain"))
            api(libs.compose.ui)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }

        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.yandex.mapkit)
        }
    }
}

compose.resources {
    packageOfResClass = "uz.otamurod.bts.core.ui.resources"
}
