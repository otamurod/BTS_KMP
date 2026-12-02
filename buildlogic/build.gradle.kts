import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    implementation(libs.android.gradlePlugin)
    implementation(libs.kotlin.gradlePlugin)
    implementation(libs.compose.gradlePlugin)
    implementation(libs.compose.compilerGradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "bts.android.application"
            implementationClass = "uz.otamurod.bts.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("kmpLibrary") {
            id = "bts.kmp.library"
            implementationClass = "uz.otamurod.bts.buildlogic.KmpLibraryConventionPlugin"
        }
        register("kmpComposeLibrary") {
            id = "bts.kmp.compose.library"
            implementationClass = "uz.otamurod.bts.buildlogic.ComposeMultiplatformLibraryConventionPlugin"
        }
    }
}
