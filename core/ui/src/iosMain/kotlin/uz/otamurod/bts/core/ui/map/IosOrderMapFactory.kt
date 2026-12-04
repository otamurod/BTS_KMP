package uz.otamurod.bts.core.ui.map

import platform.UIKit.UIColor
import platform.UIKit.UIImage
import platform.UIKit.UIView

/** Creates the native map presenter implemented by the Swift host. */
fun interface IosOrderMapFactory {
    fun makeOrderMap(
        pickupIcon: UIImage,
        deliveryIcon: UIImage,
        liveIcon: UIImage,
        appearance: IosOrderMapAppearance,
    ): IosOrderMapApi
}

/** Shared display settings for the native base map and route line. */
data class IosOrderMapAppearance(
    val baseStyle: String,
    val routeColor: UIColor,
    val traveledColor: UIColor,
    val strokeWidth: Float,
    val outlineWidth: Float,
    val edgeMargin: Float,
    val fitMargin: Float,
)

/**
 * Presents order routes and markers in a native iOS map view.
 */
interface IosOrderMapApi {
    /**
     * The native map view mounted by Compose.
     */
    val view: UIView

    /**
     * Updates the map with the current stops and route.
     *
     * @param pickup Pickup coordinate, or null to hide its marker.
     * @param delivery Delivery coordinate, or null to hide its marker.
     * @param user Live GPS coordinate, or null to hide its marker.
     * @param route Route coordinates in travel order.
     * @param completedSegments Number of leading route segments to show as traveled.
     * @param waypoints Additional stops to mark on the map.
     * @param onStopMoved Handles endpoint drags. Null disables dragging.
     * @param onWaypointAdded Receives the coordinate of a long press on the map.
     */
    fun render(
        pickup: IosMapPoint?,
        delivery: IosMapPoint?,
        user: IosMapPoint?,
        route: List<IosMapPoint>,
        completedSegments: Int,
        waypoints: List<IosMapPoint>,
        onStopMoved: ((OrderMapStop, IosMapPoint) -> Unit)?,
        onWaypointAdded: (IosMapPoint) -> Unit,
    )
}

/** A point passed to the native renderer. */
data class IosMapPoint(
    val latitude: Double,
    val longitude: Double,
)
