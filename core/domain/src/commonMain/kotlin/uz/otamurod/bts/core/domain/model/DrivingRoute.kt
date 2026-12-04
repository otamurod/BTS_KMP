package uz.otamurod.bts.core.domain.model

/** A road route with its geometry in travel order and total distance in meters. */
data class DrivingRoute(
    val geometry: List<Coordinates>,
    val distanceMeters: Int,
)
