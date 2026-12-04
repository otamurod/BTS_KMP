plugins {
    id("bts.kmp.library")
}

kotlin {
    android {
        namespace = "uz.otamurod.bts.core.domain"
    }

    sourceSets.commonMain.dependencies {
        api(libs.coroutines.core)
    }
}
