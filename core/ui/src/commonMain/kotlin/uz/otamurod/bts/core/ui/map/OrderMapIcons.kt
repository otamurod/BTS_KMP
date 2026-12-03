package uz.otamurod.bts.core.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.vectorResource
import uz.otamurod.bts.core.ui.resources.Res
import uz.otamurod.bts.core.ui.resources.map_marker_delivery
import uz.otamurod.bts.core.ui.resources.map_marker_live
import uz.otamurod.bts.core.ui.resources.map_marker_pickup

internal class OrderMapIcons(
    val pickup: ImageBitmap,
    val delivery: ImageBitmap,
    val live: ImageBitmap,
)

@Composable
internal fun rememberOrderMapIcons(): OrderMapIcons? {
    val pickupVector = vectorResource(Res.drawable.map_marker_pickup)
    val deliveryVector = vectorResource(Res.drawable.map_marker_delivery)
    val liveVector = vectorResource(Res.drawable.map_marker_live)

    /*
     * Compose uses a 1 dp placeholder while a vector resource loads.
     */
    if (pickupVector.defaultWidth <= 1.dp || deliveryVector.defaultWidth <= 1.dp || liveVector.defaultWidth <= 1.dp) {
        return null
    }

    val pickup = rememberVectorPainter(pickupVector)
    val delivery = rememberVectorPainter(deliveryVector)
    val live = rememberVectorPainter(liveVector)
    val density = LocalDensity.current

    return remember(pickup, delivery, live, density) {
        OrderMapIcons(
            pickup = pickup.rasterize(density),
            delivery = delivery.rasterize(density),
            live = live.rasterize(density),
        )
    }
}

// MapKit placemarks take raster images; keep the source vectors shared.
private fun Painter.rasterize(density: Density): ImageBitmap {
    val width = intrinsicSize.width.toInt().coerceAtLeast(1)
    val height = intrinsicSize.height.toInt().coerceAtLeast(1)
    val bitmap = ImageBitmap(width, height)
    val size = Size(width.toFloat(), height.toFloat())

    CanvasDrawScope().draw(
        density = density,
        layoutDirection = LayoutDirection.Ltr,
        canvas = Canvas(bitmap),
        size = size,
    ) {
        with(this@rasterize) {
            draw(size)
        }
    }

    return bitmap
}
