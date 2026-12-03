package uz.otamurod.bts.orders.ui.utils

import uz.otamurod.bts.core.domain.model.Coordinates

internal object RouteRefreshPolicy {
    // Ignore GPS drift when the driver is stationary.
    private const val MIN_MOVEMENT_METERS = 1.0

    fun shouldRefresh(
        previousFix: Coordinates?,
        currentFix: Coordinates?,
    ): Boolean = when {
        previousFix == currentFix -> false
        previousFix == null || currentFix == null -> true
        else -> previousFix.distanceTo(currentFix) >= MIN_MOVEMENT_METERS
    }
}
