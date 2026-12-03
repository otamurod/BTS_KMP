package uz.otamurod.bts.core.domain.model

data class GeocodedAddress(
    val coordinates: Coordinates,
    val street: String,
    val locality: String,
    val formattedAddress: String,
)
