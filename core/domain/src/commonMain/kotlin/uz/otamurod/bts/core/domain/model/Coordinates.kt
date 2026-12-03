package uz.otamurod.bts.core.domain.model

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Geographic point in WGS84 degrees. */
data class Coordinates(
    val latitude: Double,
    val longitude: Double,
) {
    /** Great-circle distance to another WGS84 point, in meters. */
    fun distanceTo(other: Coordinates): Double {
        val latitudeDelta = (other.latitude - latitude).toRadians()
        val longitudeDelta = (other.longitude - longitude).toRadians()
        val arc = sin(latitudeDelta / 2).pow(2) +
            cos(latitude.toRadians()) * cos(other.latitude.toRadians()) * sin(longitudeDelta / 2).pow(2)

        return 2 * EARTH_RADIUS_METERS * asin(sqrt(arc.coerceIn(0.0, 1.0)))
    }

    private fun Double.toRadians(): Double = this * PI / 180.0

    private companion object {
        const val EARTH_RADIUS_METERS = 6_371_000
    }
}
