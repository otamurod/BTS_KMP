package uz.otamurod.bts.orders.ui.format

import kotlin.test.Test
import kotlin.test.assertEquals

class OrderDistanceFormatterTest {
    @Test
    fun formatsTwoDecimalsAndCarriesAtTheNextKilometer() {
        assertEquals("0.00", OrderDistanceFormatter.kilometers(4))
        assertEquals("0.01", OrderDistanceFormatter.kilometers(5))
        assertEquals("12.40", OrderDistanceFormatter.kilometers(12_400))
        assertEquals("10.00", OrderDistanceFormatter.kilometers(9_995))
    }
}
