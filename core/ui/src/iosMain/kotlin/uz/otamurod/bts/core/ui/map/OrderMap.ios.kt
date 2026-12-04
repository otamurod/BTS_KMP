package uz.otamurod.bts.core.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.jetbrains.skia.impl.use
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIColor
import platform.UIKit.UIImage
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.ui.designsystem.BtsColors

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
    icons: OrderMapIcons,
    modifier: Modifier,
    onStopMoved: ((OrderMapStop, Coordinates) -> Unit)?,
    onWaypointAdded: (Coordinates) -> Unit,
) {
    @Suppress("ExplicitDependencies")
    val factory = LocalIosOrderMapFactory.current
    val scale = LocalDensity.current.density.toDouble()

    val map = remember(factory, icons, scale) {
        factory.makeOrderMap(
            pickupIcon = icons.pickup.toUIImage(scale),
            deliveryIcon = icons.delivery.toUIImage(scale),
            liveIcon = icons.live.toUIImage(scale),
            appearance = IosOrderMapAppearance(
                baseStyle = OrderMapStyle.BASE,
                routeColor = BtsColors.route.toUIColor(),
                traveledColor = BtsColors.traveledRoute.toUIColor(),
                strokeWidth = OrderMapStyle.STROKE_WIDTH,
                outlineWidth = OrderMapStyle.OUTLINE_WIDTH,
                edgeMargin = OrderMapStyle.EDGE_MARGIN,
                fitMargin = OrderMapStyle.FIT_MARGIN,
            ),
        )
    }

    UIKitView(
        factory = { map.view },
        modifier = modifier,
        properties = UIKitInteropProperties(
            interactionMode = UIKitInteropInteractionMode.NonCooperative,
        ),
        update = {
            map.render(
                pickup = state.pickup?.toIosPoint(),
                delivery = state.delivery?.toIosPoint(),
                user = state.user?.toIosPoint(),
                route = state.route.map(Coordinates::toIosPoint),
                completedSegments = state.completedSegments,
                waypoints = state.waypoints.map(Coordinates::toIosPoint),
                onStopMoved = onStopMoved?.let { move ->
                    { stop, point ->
                        move(
                            stop,
                            Coordinates(point.latitude, point.longitude),
                        )
                    }
                },
                onWaypointAdded = {
                    onWaypointAdded(Coordinates(it.latitude, it.longitude))
                },
            )
        },
    )
}

private fun Coordinates.toIosPoint() = IosMapPoint(latitude, longitude)

private fun Color.toUIColor() = UIColor(
    red = red.toDouble(),
    green = green.toDouble(),
    blue = blue.toDouble(),
    alpha = alpha.toDouble(),
)

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ImageBitmap.toUIImage(scale: Double): UIImage {
    val bytes = Image.makeFromBitmap(asSkiaBitmap()).use { image ->
        checkNotNull(image.encodeToData(EncodedImageFormat.PNG)).use { it.bytes }
    }

    val data = bytes.usePinned {
        NSData.create(
            bytes = it.addressOf(0),
            length = bytes.size.toULong(),
        )
    }

    return checkNotNull(UIImage.imageWithData(data, scale))
}
