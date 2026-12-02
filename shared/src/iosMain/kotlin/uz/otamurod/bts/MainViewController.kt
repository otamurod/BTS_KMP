package uz.otamurod.bts

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController
import uz.otamurod.bts.di.initKoin

@Suppress("ktlint:standard:function-naming")
fun MainViewController(): UIViewController {
    initKoin()

    return ComposeUIViewController {
        App()
    }
}
