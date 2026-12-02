package uz.otamurod.bts.buildlogic

/** Android SDK levels and app version used by the Gradle build. */
object Config {
    internal object Sdk {
        const val ANDROID_MIN_SDK = 24
        const val ANDROID_COMPILE_SDK = 37
        const val ANDROID_TARGET_SDK = 37
    }

    /** Version of the Android application. */
    object Build {
        const val VERSION_CODE = 1
        const val VERSION_NAME = "1.0.0"
    }
}
