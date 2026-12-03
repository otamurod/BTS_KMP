package uz.otamurod.bts.core.ui.map

import platform.UIKit.UIView

/** Creates the native map presenter implemented by the Swift host. */
fun interface IosOrderMapFactory {
    fun makeOrderMap(): IosOrderMapApi
}

/** Renders map presentation state in a native view. */
interface IosOrderMapApi {
    val view: UIView
    fun render(
        pickup: IosMapPoint,
        delivery: IosMapPoint,
        user: IosMapPoint?,
        route: List<IosMapPoint>,
        completedSegments: Int,
        waypoints: List<IosMapPoint>,
        onWaypointAdded: (IosMapPoint) -> Unit,
    )
}

/** A point passed to the native renderer. */
data class IosMapPoint(
    val latitude: Double,
    val longitude: Double,
)
