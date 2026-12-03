plugins {
    id("bts.kmp.library")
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

    sourceSets.iosTest.dependencies {
        implementation(libs.sqlite.bundled)
    }

    sourceSets.commonTest.dependencies {
        implementation(libs.kotlin.test)
    }
}
