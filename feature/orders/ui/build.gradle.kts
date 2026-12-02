plugins {
    id("bts.kmp.compose.library")
}

kotlin {
    android {
        namespace = "uz.otamurod.bts.feature.orders.ui"
    }

    sourceSets.commonMain.dependencies {
        implementation(project(":feature:orders:domain"))

        implementation(libs.koin.compose.viewmodel)
        implementation(libs.compose.material3)
        implementation(libs.compose.components.resources)
        implementation(libs.compose.uiToolingPreview)
    }
}

compose.resources {
    packageOfResClass = "uz.otamurod.bts.orders.resources"
}
