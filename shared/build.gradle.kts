import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    id("bts.kmp.compose.library")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.buildkonfig)
}

kotlin {
    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "Shared"
            isStatic = true
            export(project(":core:data"))
            export(project(":core:ui"))
        }
    }
    android {
        namespace = "uz.otamurod.bts.shared"
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.koin.android)
            implementation(libs.yandex.mapkit)
        }
        commonMain.dependencies {
            implementation(project(":data:database"))
            implementation(project(":feature:orders:data"))
            implementation(project(":feature:orders:ui"))
            implementation(project(":core:ui"))
            implementation(project(":core:data"))

            implementation(libs.koin.core)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.navigation3.ui)
            implementation(libs.navigation3.viewmodel)
        }
        iosMain.dependencies {
            api(project(":core:data"))
            api(project(":core:ui"))
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}

buildkonfig {
    packageName = "uz.otamurod.bts.config"

    val secrets = Properties()
    val contents = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    contents.asText.orNull?.reader()?.use {
        secrets.load(it)
    }

    defaultConfigs {
        buildConfigField(STRING, "YANDEX_MAPKIT_API_KEY", secrets.getProperty("YANDEX_MAPKIT_API_KEY").orEmpty().trim())
    }
}

compose.resources {
    packageOfResClass = "uz.otamurod.bts.resources"
}
