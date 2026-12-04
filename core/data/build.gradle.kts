plugins {
    id("bts.kmp.library")
    alias(libs.plugins.mokkery)
}

kotlin {
    android {
        namespace = "uz.otamurod.bts.core.data"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:domain"))
            implementation(libs.koin.core)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
            implementation(libs.androidx.core.ktx)
            implementation(libs.play.services.location)
            implementation(libs.yandex.mapkit)
        }
        iosTest.dependencies {
            implementation(libs.kotest.assertions)
            implementation(libs.coroutines.test)
        }
    }
}
