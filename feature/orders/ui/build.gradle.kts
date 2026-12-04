plugins {
    id("bts.kmp.compose.library")
    alias(libs.plugins.mokkery)
}

kotlin {
    android {
        namespace = "uz.otamurod.bts.feature.orders.ui"
    }

    sourceSets.commonMain.dependencies {
        implementation(project(":feature:orders:domain"))
        implementation(project(":core:ui"))

        implementation(libs.koin.compose.viewmodel)
        implementation(libs.compose.material3)
        implementation(libs.compose.components.resources)
        implementation(libs.compose.uiToolingPreview)
        implementation(libs.moko.permissions.core)
        implementation(libs.moko.permissions.compose)
        implementation(libs.moko.permissions.location)
        implementation(libs.androidx.lifecycle.runtimeCompose)
    }

    sourceSets.commonTest.dependencies {
        implementation(libs.coroutines.test)
        implementation(libs.kotlin.test)
        implementation(libs.kotest.assertions)
    }
}

compose.resources {
    packageOfResClass = "uz.otamurod.bts.orders.resources"
}
