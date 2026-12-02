package uz.otamurod.bts.navigation

import androidx.compose.runtime.Immutable
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Immutable
internal sealed interface OrdersRoute : NavKey {
    @Serializable
    data object Main : OrdersRoute

    @Serializable
    data object New : OrdersRoute

    @Serializable
    data class Detail(val orderId: String) : OrdersRoute
}
