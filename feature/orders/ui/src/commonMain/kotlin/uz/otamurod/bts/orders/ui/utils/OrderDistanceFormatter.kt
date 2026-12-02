package uz.otamurod.bts.orders.ui.utils

internal object OrderDistanceFormatter {
    fun kilometers(distanceMeters: Int): String {
        val hundredths = (distanceMeters.toLong() + 5) / 10
        val fractional = (hundredths % 100).toString().padStart(2, '0')
        return "${hundredths / 100}.$fractional"
    }
}
