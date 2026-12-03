package uz.otamurod.bts.core.ui.map

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import androidx.core.graphics.createBitmap
import com.yandex.mapkit.Animation
import com.yandex.mapkit.ScreenPoint
import com.yandex.mapkit.ScreenRect
import com.yandex.mapkit.geometry.Geometry
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.geometry.Polyline
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.IconStyle
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.map.LineStyle
import com.yandex.mapkit.map.PlacemarkMapObject
import com.yandex.mapkit.map.PolylineMapObject
import com.yandex.mapkit.mapview.MapView
import com.yandex.runtime.image.ImageProvider
import java.lang.ref.WeakReference
import uz.otamurod.bts.core.domain.model.Coordinates
import com.yandex.mapkit.map.Map as YandexMap

internal class AndroidOrderMapView(context: Context) : MapView(context) {
    private val yandexMap = mapWindow.map
    private val markers = yandexMap.mapObjects.addCollection()

    private val pickupMarker = markers.addPlacemark().apply {
        setIcon(
            markerImage(context, MarkerKind.PICKUP),
        )
    }

    private val deliveryMarker = markers.addPlacemark().apply {
        setIcon(
            markerImage(context, MarkerKind.DELIVERY),
            IconStyle().setAnchor(PointF(0.5f, 1f)),
        )
    }

    private val userMarker = markers.addPlacemark().apply {
        setIcon(markerImage(context, MarkerKind.USER))
        zIndex = 1f
        isVisible = false
    }

    private val waypointMarkers = markers.addCollection()
    private var routeLine: PolylineMapObject? = null
    var onWaypointAdded: (Coordinates) -> Unit = {}
    private val inputListener = object : InputListener {
        override fun onMapTap(map: YandexMap, point: Point) = Unit
        override fun onMapLongTap(map: YandexMap, point: Point) {
            onWaypointAdded(Coordinates(point.latitude, point.longitude))
        }
    }
    private val weakInputListener = WeakReference<InputListener>(inputListener)
    private var previous: OrderMapState? = null
    private var framedRoute = false

    init {
        markers.zIndex = 1f
        yandexMap.addInputListener(weakInputListener)
        addOnLayoutChangeListener { _, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
            if (right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop) {
                previous?.let(::fitCamera)
            }
        }
    }

    fun releaseInput() {
        yandexMap.removeInputListener(weakInputListener)
    }

    fun render(state: OrderMapState) {
        val old = previous
        previous = state

        if (old?.pickup != state.pickup) {
            pickupMarker.geometry = state.pickup.toPoint()
        }

        if (old?.delivery != state.delivery) {
            deliveryMarker.geometry = state.delivery.toPoint()
        }

        userMarker.showAt(state.user)

        if (old?.route != state.route || old.completedSegments != state.completedSegments) {
            drawRoute(state.route, state.completedSegments)
        }

        if (old?.waypoints != state.waypoints) {
            waypointMarkers.clear()
            for (point in state.waypoints) {
                waypointMarkers.addPlacemark().apply {
                    geometry = point.toPoint()
                    setIcon(markerImage(context, MarkerKind.DELIVERY), IconStyle().setAnchor(PointF(0.5f, 1f)))
                }
            }
        }

        val stopsChanged = old == null || old.pickup != state.pickup || old.delivery != state.delivery

        if (stopsChanged) {
            framedRoute = false
        }

        if (stopsChanged || (!framedRoute && state.route.isNotEmpty())) {
            fitCamera(state)
        } else if (old?.user != null && old.user != state.user) {
            state.user?.let(::keepUserInView)
        }
    }

    private fun keepUserInView(coordinates: Coordinates) {
        val width = mapWindow.width().toFloat()
        val height = mapWindow.height().toFloat()
        if (width <= 0f || height <= 0f) return

        val target = coordinates.toPoint()
        val point = mapWindow.worldToScreen(target)
        val horizontalMargin = width * EDGE_MARGIN
        val verticalMargin = height * EDGE_MARGIN
        if (point != null &&
            point.x in horizontalMargin..(width - horizontalMargin) &&
            point.y in verticalMargin..(height - verticalMargin)
        ) {
            return
        }

        val camera = yandexMap.cameraPosition
        yandexMap.move(
            CameraPosition(target, camera.zoom, camera.azimuth, camera.tilt),
            Animation(Animation.Type.SMOOTH, 0.45f),
        )
    }

    private fun drawRoute(coordinates: List<Coordinates>, completedSegments: Int) {
        if (coordinates.size < 2) {
            routeLine?.isVisible = false
            return
        }

        val geometry = Polyline(coordinates.map(Coordinates::toPoint))
        val line = routeLine ?: yandexMap.mapObjects.addPolyline(geometry).apply {
            style = LineStyle()
                .setStrokeWidth(5f)
                .setOutlineColor(Color.WHITE)
                .setOutlineWidth(1f)
            setPaletteColor(0, ROUTE_GREEN)
            setPaletteColor(1, TRAVELED_ROUTE_COLOR)
            routeLine = this
        }
        line.geometry = geometry
        line.setStrokeColors(List(coordinates.lastIndex) { if (it < completedSegments) 1 else 0 })
        line.isVisible = true
    }

    private fun fitCamera(state: OrderMapState) {
        val width = mapWindow.width().toFloat()
        val height = mapWindow.height().toFloat()
        val padding = 34f * resources.displayMetrics.density

        if (width <= 2 * padding || height <= 2 * padding) {
            return
        }

        val points = buildList {
            add(state.pickup.toPoint())
            add(state.delivery.toPoint())
            addAll(state.route.map(Coordinates::toPoint))
            addAll(state.waypoints.map(Coordinates::toPoint))
        }

        val focus = ScreenRect(
            ScreenPoint(padding, padding),
            ScreenPoint(
                width - padding,
                height - padding,
            ),
        )

        val position = yandexMap.cameraPosition(
            Geometry.fromPolyline(Polyline(points)),
            focus,
        )

        yandexMap.move(
            CameraPosition(
                position.target,
                position.zoom.coerceAtMost(16f),
                0f,
                0f,
            ),
        )

        framedRoute = state.route.isNotEmpty()
    }

    private fun PlacemarkMapObject.showAt(coordinates: Coordinates?) {
        coordinates?.let { geometry = it.toPoint() }
        isVisible = coordinates != null
    }
}

private fun Coordinates.toPoint() = Point(latitude, longitude)

private enum class MarkerKind {
    PICKUP,
    DELIVERY,
    USER,
}

private fun markerImage(
    context: Context,
    kind: MarkerKind,
): ImageProvider {
    val scale = context.resources.displayMetrics.density
    val size = (30 * scale).toInt()
    val bitmap = createBitmap(size, size)
    val canvas = Canvas(bitmap)

    canvas.scale(scale, scale)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    when (kind) {
        MarkerKind.PICKUP -> {
            paint.color = Color.LTGRAY
            canvas.drawCircle(15f, 15f, 9f, paint)
            paint.color = Color.WHITE
            canvas.drawCircle(15f, 15f, 7f, paint)
            paint.color = ROUTE_GREEN
            canvas.drawCircle(15f, 15f, 3f, paint)
        }

        MarkerKind.DELIVERY -> {
            val pin = Path().apply {
                moveTo(15f, 29f)
                cubicTo(12f, 26f, 4f, 19f, 4f, 12f)
                cubicTo(4f, -2f, 26f, -2f, 26f, 12f)
                cubicTo(26f, 19f, 18f, 26f, 15f, 29f)
                close()
            }

            paint.color = ROUTE_GREEN
            canvas.drawPath(pin, paint)
            paint.color = Color.WHITE
            canvas.drawCircle(15f, 12f, 5f, paint)
        }

        MarkerKind.USER -> {
            paint.color = 0x44366DE8
            canvas.drawCircle(15f, 15f, 15f, paint)
            paint.color = Color.WHITE
            canvas.drawCircle(15f, 15f, 8f, paint)
            paint.color = 0xFF366DE8.toInt()
            canvas.drawCircle(15f, 15f, 6f, paint)
        }
    }

    return ImageProvider.fromBitmap(bitmap)
}

private const val EDGE_MARGIN = 0.12f
private const val TRAVELED_ROUTE_COLOR = 0xFF687D99.toInt()
private const val ROUTE_GREEN = 0xFF48AA50.toInt()
