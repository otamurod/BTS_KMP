package uz.otamurod.bts.orders.ui.model

import uz.otamurod.bts.core.domain.model.DrivingRoute
import uz.otamurod.bts.core.domain.model.LocationStatus

data class NewOrderState(
    val pickup: NewOrderAddress = NewOrderAddress(),
    val delivery: NewOrderAddress = NewOrderAddress(),
    val location: LocationStatus = LocationStatus.WaitingForFix,
    val awaitingPickupFix: Boolean = true,
    val isOffline: Boolean = false,
    val route: DrivingRoute? = null,
    val submitError: NewOrderError? = null,
    val saving: Boolean = false,
    val saved: Boolean = false,
)
