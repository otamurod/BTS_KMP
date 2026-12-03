package uz.otamurod.bts

import androidx.compose.runtime.Composable
import org.koin.compose.koinInject
import uz.otamurod.bts.config.MapKitConfig
import uz.otamurod.bts.core.ui.designsystem.BtsTheme
import uz.otamurod.bts.navigation.OrdersNavigation

@Composable
fun App() {
    val mapEnabled = koinInject<MapKitConfig>().isEnabled

    BtsTheme {
        OrdersNavigation(mapEnabled = mapEnabled)
    }
}
