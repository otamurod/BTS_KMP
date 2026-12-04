package uz.otamurod.bts.navigation

import androidx.compose.runtime.Immutable
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Immutable
internal sealed interface OrdersRoute : NavKey {
    sealed interface Tab : OrdersRoute

    @Serializable
    data object Main : Tab

    @Serializable
    data object New : Tab

    @Serializable
    data class Detail(val orderId: String) : OrdersRoute
}
