package uz.otamurod.bts.core.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import uz.otamurod.bts.core.domain.model.Coordinates

private val LocalIosOrderMapFactory = staticCompositionLocalOf<IosOrderMapFactory> {
    error("The iOS host must provide an order map factory")
}

/** Supplies the native renderer for maps in this composition. */
@Composable
fun ProvideIosOrderMapFactory(
    factory: IosOrderMapFactory,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        value = LocalIosOrderMapFactory provides factory,
        content = content,
    )
}

@Composable
internal actual fun NativeOrderMap(
    state: OrderMapState,
    modifier: Modifier,
    onWaypointAdded: (Coordinates) -> Unit,
) {
    @Suppress("ExplicitDependencies")
    val factory = LocalIosOrderMapFactory.current
    val map = remember(factory) {
        factory.makeOrderMap()
    }

    UIKitView(
        factory = { map.view },
        modifier = modifier,
        properties = UIKitInteropProperties(
            interactionMode = UIKitInteropInteractionMode.NonCooperative,
        ),
        update = {
            map.render(
                pickup = state.pickup.toIosPoint(),
                delivery = state.delivery.toIosPoint(),
                user = state.user?.toIosPoint(),
                route = state.route.map(Coordinates::toIosPoint),
                completedSegments = state.completedSegments,
                waypoints = state.waypoints.map(Coordinates::toIosPoint),
                onWaypointAdded = { onWaypointAdded(Coordinates(it.latitude, it.longitude)) },
            )
        },
    )
}

private fun Coordinates.toIosPoint() = IosMapPoint(latitude, longitude)
