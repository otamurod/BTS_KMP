package uz.otamurod.bts.core.ui.map

import androidx.compose.runtime.Stable
import uz.otamurod.bts.core.domain.model.Coordinates

/** Geographic content rendered by the host's native order map. */
@Stable
data class OrderMapState(
    val pickup: Coordinates?,
    val delivery: Coordinates?,
    val user: Coordinates?,
    val route: List<Coordinates>,
    val completedSegments: Int = 0,
    val waypoints: List<Coordinates> = emptyList(),
)

/** Identifies the endpoint being edited on an order map. */
enum class OrderMapStop {
    PICKUP,
    DELIVERY,
}
