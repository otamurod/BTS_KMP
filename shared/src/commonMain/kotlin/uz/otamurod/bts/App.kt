package uz.otamurod.bts

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import org.koin.compose.koinInject
import uz.otamurod.bts.config.MapKitConfig
import uz.otamurod.bts.navigation.OrdersNavigation

@Composable
fun App() {
    val mapEnabled = koinInject<MapKitConfig>().isEnabled

    MaterialTheme {
        OrdersNavigation(mapEnabled = mapEnabled)
    }
}
