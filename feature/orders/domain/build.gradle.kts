plugins {
    id("bts.kmp.library")
}

kotlin {
    android {
        namespace = "uz.otamurod.bts.feature.orders.domain"
    }

    sourceSets.commonMain.dependencies {
        api(project(":core:domain"))

        api(libs.coroutines.core)
    }

    sourceSets.commonTest.dependencies {
        implementation(libs.kotest.assertions)
    }
}
