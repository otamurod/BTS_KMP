package uz.otamurod.bts

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import uz.otamurod.bts.orders.ui.OrdersScreen

@Composable
fun App() {
    MaterialTheme {
        OrdersScreen()
    }
}
