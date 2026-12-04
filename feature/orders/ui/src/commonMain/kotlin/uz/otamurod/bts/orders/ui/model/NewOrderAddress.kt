package uz.otamurod.bts.orders.ui.model

import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.orders.domain.model.OrderStop

data class NewOrderAddress(
    val text: String = "",
    val pin: Coordinates? = null,
    val address: OrderStop? = null,
    val reversePoint: Coordinates? = null,
    val loading: Boolean = false,
    val error: AddressError? = null,
)
