plugins {
    id("bts.kmp.library")
    alias(libs.plugins.ksp)
}

kotlin {
    android {
        namespace = "uz.otamurod.bts.data.database"
    }

    sourceSets.commonMain.dependencies {
        api(libs.room.runtime)
        implementation(libs.koin.core)
        implementation(libs.coroutines.core)
    }

    sourceSets.androidMain.dependencies {
        implementation(libs.koin.android)
    }

    sourceSets.iosMain.dependencies {
        implementation(libs.sqlite.bundled)
    }
}

dependencies {
    listOf(
        "kspAndroid",
        "kspIosArm64",
        "kspIosSimulatorArm64"
    ).forEach {
        add(it, libs.room.compiler)
    }
}

ksp {
    arg(
        "room.schemaLocation",
        layout.projectDirectory.dir("schemas").asFile.absolutePath
    )
}
