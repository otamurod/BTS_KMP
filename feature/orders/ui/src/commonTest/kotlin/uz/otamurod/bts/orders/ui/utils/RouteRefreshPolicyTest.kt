package uz.otamurod.bts.orders.ui.utils

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import uz.otamurod.bts.core.domain.model.Coordinates

class RouteRefreshPolicyTest {
    private val pickup = Coordinates(41.3111, 69.2797)

    @Test
    fun refreshesWhenDeviceFixAppearsOrDisappears() {
        assertTrue(RouteRefreshPolicy.shouldRefresh(null, pickup))
        assertTrue(RouteRefreshPolicy.shouldRefresh(pickup, null))
        assertFalse(RouteRefreshPolicy.shouldRefresh(null, null))
    }

    @Test
    fun ignoresGpsDriftButRefreshesAfterMovement() {
        assertFalse(RouteRefreshPolicy.shouldRefresh(pickup, Coordinates(41.311105, 69.2797)))
        assertTrue(RouteRefreshPolicy.shouldRefresh(pickup, Coordinates(41.311110, 69.2797)))
    }
}
