package uz.otamurod.bts.core.ui.map

import android.content.Context
import android.graphics.Color
import android.graphics.PointF
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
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
import com.yandex.mapkit.map.MapObject
import com.yandex.mapkit.map.MapObjectDragListener
import com.yandex.mapkit.map.PlacemarkMapObject
import com.yandex.mapkit.map.PolylineMapObject
import com.yandex.mapkit.mapview.MapView
import com.yandex.runtime.image.ImageProvider
import java.lang.ref.WeakReference
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.ui.designsystem.BtsColors
import com.yandex.mapkit.map.Map as YandexMap

internal class AndroidOrderMapView(
    context: Context,
    icons: OrderMapIcons,
) : MapView(context) {
    private val yandexMap = mapWindow.map
    private val markers = yandexMap.mapObjects.addCollection()
    private val deliveryIcon = ImageProvider.fromBitmap(icons.delivery.asAndroidBitmap())
    private val pinStyle = IconStyle().setAnchor(PointF(0.5f, 1f))

    private val pickupMarker = markers.addPlacemark().apply {
        setIcon(ImageProvider.fromBitmap(icons.pickup.asAndroidBitmap()))
    }

    private val deliveryMarker = markers.addPlacemark().apply {
        setIcon(deliveryIcon, pinStyle)
    }

    private val userMarker = markers.addPlacemark().apply {
        setIcon(ImageProvider.fromBitmap(icons.live.asAndroidBitmap()))
        zIndex = 1f
        isVisible = false
    }

    private val waypointMarkers = markers.addCollection()
    private var routeLine: PolylineMapObject? = null
    var onStopMoved: ((OrderMapStop, Coordinates) -> Unit)? = null
    private val pickupDragListener = stopDragListener(OrderMapStop.PICKUP)
    private val deliveryDragListener = stopDragListener(OrderMapStop.DELIVERY)

    private fun stopDragListener(stop: OrderMapStop) = object : MapObjectDragListener {
        override fun onMapObjectDragStart(mapObject: MapObject) = Unit

        override fun onMapObjectDrag(mapObject: MapObject, point: Point) = Unit

        override fun onMapObjectDragEnd(mapObject: MapObject) {
            val point = (mapObject as PlacemarkMapObject).geometry
            onStopMoved?.invoke(stop, Coordinates(point.latitude, point.longitude))
        }
    }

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
        yandexMap.setMapStyle(OrderMapStyle.BASE)
        markers.zIndex = 1f
        pickupMarker.setDragListener(WeakReference(pickupDragListener))
        deliveryMarker.setDragListener(WeakReference(deliveryDragListener))
        yandexMap.addInputListener(weakInputListener)
        addOnLayoutChangeListener { _, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
            if (right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop) {
                previous?.let(::fitCamera)
            }
        }
    }

    fun releaseInput() {
        yandexMap.removeInputListener(weakInputListener)
        pickupMarker.setDragListener(null)
        deliveryMarker.setDragListener(null)
    }

    fun render(state: OrderMapState) {
        val old = previous
        previous = state

        if (old == null || old.pickup != state.pickup) {
            pickupMarker.showAt(state.pickup)
        }

        if (old == null || old.delivery != state.delivery) {
            deliveryMarker.showAt(state.delivery)
        }

        pickupMarker.isDraggable = onStopMoved != null
        deliveryMarker.isDraggable = onStopMoved != null

        userMarker.showAt(state.user)

        if (old?.route != state.route || old.completedSegments != state.completedSegments) {
            drawRoute(state.route, state.completedSegments)
        }

        if (old?.waypoints != state.waypoints) {
            waypointMarkers.clear()
            for (point in state.waypoints) {
                waypointMarkers.addPlacemark().apply {
                    geometry = point.toPoint()
                    setIcon(deliveryIcon, pinStyle)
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
        val horizontalMargin = width * OrderMapStyle.EDGE_MARGIN
        val verticalMargin = height * OrderMapStyle.EDGE_MARGIN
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
                .setStrokeWidth(OrderMapStyle.STROKE_WIDTH)
                .setOutlineColor(Color.WHITE)
                .setOutlineWidth(OrderMapStyle.OUTLINE_WIDTH)
            setPaletteColor(0, BtsColors.route.toArgb())
            setPaletteColor(1, BtsColors.traveledRoute.toArgb())
            routeLine = this
        }
        line.geometry = geometry
        line.setStrokeColors(List(coordinates.lastIndex) { if (it < completedSegments) 1 else 0 })
        line.isVisible = true
    }

    private fun fitCamera(state: OrderMapState) {
        val width = mapWindow.width().toFloat()
        val height = mapWindow.height().toFloat()
        val minimumPadding = 34f * resources.displayMetrics.density
        val horizontalPadding = maxOf(minimumPadding, width * OrderMapStyle.FIT_MARGIN)
        val verticalPadding = maxOf(minimumPadding, height * OrderMapStyle.FIT_MARGIN)

        if (width <= 2 * horizontalPadding || height <= 2 * verticalPadding) {
            return
        }

        val points = buildList {
            state.pickup?.let {
                add(it.toPoint())
            }
            state.delivery?.let {
                add(it.toPoint())
            }
            state.user?.let {
                add(it.toPoint())
            }

            addAll(state.route.map(Coordinates::toPoint))
            addAll(state.waypoints.map(Coordinates::toPoint))
        }

        if (points.size < 2) {
            val target = points.firstOrNull() ?: Point(41.2995, 69.2401)
            val zoom = if (points.isEmpty()) 12f else 16f
            yandexMap.move(
                CameraPosition(
                    target,
                    zoom,
                    0f,
                    0f,
                ),
            )

            return
        }

        val focus = ScreenRect(
            ScreenPoint(horizontalPadding, verticalPadding),
            ScreenPoint(
                width - horizontalPadding,
                height - verticalPadding,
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
