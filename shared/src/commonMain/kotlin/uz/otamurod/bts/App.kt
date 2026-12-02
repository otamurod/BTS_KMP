package uz.otamurod.bts

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import uz.otamurod.bts.navigation.OrdersNavigation

@Composable
fun App() {
    MaterialTheme {
        OrdersNavigation()
    }
}
