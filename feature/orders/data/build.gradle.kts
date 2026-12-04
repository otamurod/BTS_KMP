plugins {
    id("bts.kmp.library")
    alias(libs.plugins.mokkery)
}

kotlin {
    android {
        namespace = "uz.otamurod.bts.feature.orders.data"
    }

    sourceSets.commonMain.dependencies {
        implementation(project(":feature:orders:domain"))
        implementation(project(":data:database"))

        implementation(libs.koin.core)
    }

    sourceSets.commonTest.dependencies {
        implementation(libs.kotest.assertions)
        implementation(libs.coroutines.test)
    }
}
