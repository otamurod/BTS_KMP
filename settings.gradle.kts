rootProject.name = "BTS_KMP"

pluginManagement {
    includeBuild("buildlogic")

    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":androidApp")
include(":shared")

include(
    ":core:domain",
    ":core:data",
    ":core:ui",
    ":data:database",
    ":feature:orders:domain",
    ":feature:orders:data",
    ":feature:orders:ui",
)
