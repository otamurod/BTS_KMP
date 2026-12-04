import Shared
import UIKit
import YandexMapsMobile

final class NativeOrderMapFactory: NSObject, IosOrderMapFactory {
    func makeOrderMap(
        pickupIcon: UIImage,
        deliveryIcon: UIImage,
        liveIcon: UIImage,
        appearance: IosOrderMapAppearance
    ) -> any IosOrderMapApi {
        NativeOrderMap(pickupIcon: pickupIcon, deliveryIcon: deliveryIcon, liveIcon: liveIcon, appearance: appearance)
    }
}

private final class NativeOrderMap: UIView, IosOrderMapApi, YMKMapInputListener, YMKMapObjectDragListener {
    private let mapView = YMKMapView(frame: .zero)!
    private var map: YMKMap { mapView.mapWindow.map }
    private lazy var markers = map.mapObjects.add()
    private let pickupIcon: UIImage
    private let deliveryIcon: UIImage
    private let liveIcon: UIImage
    private let appearance: IosOrderMapAppearance
    private lazy var pickupMarker = makeMarker(icon: pickupIcon, in: markers)
    private lazy var deliveryMarker = makeMarker(icon: deliveryIcon, in: markers, isPin: true)
    private lazy var userMarker = makeMarker(icon: liveIcon, in: markers)
    private lazy var waypointMarkers = markers.add()
    private var routeLine: YMKPolylineMapObject?
    private var completedSegments = 0
    private var waypointPoints: [IosMapPoint] = []
    private var onStopMoved: ((OrderMapStop, IosMapPoint) -> Void)?
    private var onWaypointAdded: ((IosMapPoint) -> Void)?
    private var routePoints: [IosMapPoint] = []
    private var pickupPoint: IosMapPoint?
    private var deliveryPoint: IosMapPoint?
    private var userPoint: IosMapPoint?
    private var lastMapSize = CGSize.zero
    private var framedRoute = false

    var view: UIView { self }

    init(pickupIcon: UIImage, deliveryIcon: UIImage, liveIcon: UIImage, appearance: IosOrderMapAppearance) {
        self.pickupIcon = pickupIcon
        self.deliveryIcon = deliveryIcon
        self.liveIcon = liveIcon
        self.appearance = appearance
        super.init(frame: .zero)
        mapView.frame = bounds
        mapView.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        addSubview(mapView)
        map.setMapStyleWithStyle(appearance.baseStyle)
        map.addInputListener(with: self)
        markers.zIndex = 1
        userMarker.zIndex = 1
        pickupMarker.isVisible = false
        deliveryMarker.isVisible = false
        userMarker.isVisible = false
        pickupMarker.setDragListenerWith(self)
        deliveryMarker.setDragListenerWith(self)
    }

    required init?(coder: NSCoder) {
        nil
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        if mapView.bounds.size != lastMapSize {
            mapView.layoutIfNeeded()
            lastMapSize = mapView.bounds.size
            fitCamera()
        }
    }

    func onMapTap(with map: YMKMap, point: YMKPoint) {}

    func onMapLongTap(with map: YMKMap, point: YMKPoint) {
        onWaypointAdded?(IosMapPoint(latitude: point.latitude, longitude: point.longitude))
    }

    func onMapObjectDragStart(with mapObject: YMKMapObject) {}

    func onMapObjectDrag(with mapObject: YMKMapObject, point: YMKPoint) {}

    func onMapObjectDragEnd(with mapObject: YMKMapObject) {
        guard let marker = mapObject as? YMKPlacemarkMapObject else { return }
        let stop: OrderMapStop = marker == pickupMarker ? .pickup : .delivery
        let point = marker.geometry

        onStopMoved?(stop, IosMapPoint(latitude: point.latitude, longitude: point.longitude))
    }

    func render(
        pickup: IosMapPoint?,
        delivery: IosMapPoint?,
        user: IosMapPoint?,
        route: [IosMapPoint],
        completedSegments: Int32,
        waypoints: [IosMapPoint],
        onStopMoved: ((OrderMapStop, IosMapPoint) -> Void)?,
        onWaypointAdded: @escaping (IosMapPoint) -> Void
    ) {
        self.onWaypointAdded = onWaypointAdded
        self.onStopMoved = onStopMoved
        pickupMarker.isDraggable = onStopMoved != nil
        deliveryMarker.isDraggable = onStopMoved != nil
        let stopsChanged = pickup != pickupPoint || delivery != deliveryPoint

        if stopsChanged {
            pickupPoint = pickup
            deliveryPoint = delivery

            if let pickup {
                pickupMarker.geometry = pickup.yandexPoint
            }

            if let delivery {
                deliveryMarker.geometry = delivery.yandexPoint
            }
            pickupMarker.isVisible = pickup != nil
            deliveryMarker.isVisible = delivery != nil

            framedRoute = false
        }

        let userMoved = userPoint != nil && userPoint != user
        if userPoint != user {
            userPoint = user
            if let user {
                userMarker.geometry = user.yandexPoint
            }
            userMarker.isVisible = user != nil
        }

        if routePoints != route || self.completedSegments != Int(completedSegments) {
            routePoints = route
            self.completedSegments = Int(completedSegments)
            drawRoute()
        }

        if waypointPoints != waypoints {
            waypointPoints = waypoints
            waypointMarkers.clear()
            for point in waypoints {
                let marker = makeMarker(icon: deliveryIcon, in: waypointMarkers, isPin: true)
                marker.geometry = point.yandexPoint
            }
        }

        if stopsChanged || (!framedRoute && !route.isEmpty) {
            fitCamera()
        } else if userMoved, let user {
            keepUserInView(user.yandexPoint)
        }
    }

    private func keepUserInView(_ target: YMKPoint) {
        let window = mapView.mapWindow!
        let width = Float(window.width())
        let height = Float(window.height())
        guard width > 0, height > 0 else { return }
        let horizontalMargin = width * appearance.edgeMargin
        let verticalMargin = height * appearance.edgeMargin
        if let point = window.worldToScreen(withWorldPoint: target),
            (horizontalMargin...(width - horizontalMargin)).contains(point.x),
            (verticalMargin...(height - verticalMargin)).contains(point.y)
        {
            return
        }

        let camera = map.cameraPosition
        map.move(
            with: YMKCameraPosition(target: target, zoom: camera.zoom, azimuth: camera.azimuth, tilt: camera.tilt),
            animation: YMKAnimation(type: .smooth, duration: 0.45),
            cameraCallback: nil
        )
    }

    private func drawRoute() {
        guard routePoints.count >= 2 else {
            routeLine?.isVisible = false
            return
        }

        let geometry = YMKPolyline(points: routePoints.map(\.yandexPoint))
        let line: YMKPolylineMapObject
        if let routeLine {
            line = routeLine
            line.geometry = geometry
        } else {
            line = map.mapObjects.addPolyline(with: geometry)
            let style = line.style
            style.strokeWidth = appearance.strokeWidth
            style.outlineColor = .white
            style.outlineWidth = appearance.outlineWidth
            line.style = style
            line.setPaletteColorWithColorIndex(0, color: appearance.routeColor)
            line.setPaletteColorWithColorIndex(1, color: appearance.traveledColor)
            routeLine = line
        }
        line.setStrokeColorsWithColors(
            (0..<(routePoints.count - 1)).map {
                NSNumber(value: $0 < completedSegments ? 1 : 0)
            })
        line.isVisible = true
    }

    private func fitCamera() {
        let width = Float(mapView.mapWindow.width())
        let height = Float(mapView.mapWindow.height())
        let horizontalPadding = max(34, width * appearance.fitMargin)
        let verticalPadding = max(34, height * appearance.fitMargin)
        guard width > horizontalPadding * 2, height > verticalPadding * 2 else { return }

        let points = [pickupPoint, deliveryPoint, userPoint].compactMap { $0 } + routePoints + waypointPoints
        if points.count < 2 {
            let target = points.first?.yandexPoint ?? YMKPoint(latitude: 41.2995, longitude: 69.2401)
            map.move(with: YMKCameraPosition(target: target, zoom: points.isEmpty ? 12 : 16, azimuth: 0, tilt: 0))
            return
        }

        let focus = YMKScreenRect(
            topLeft: YMKScreenPoint(x: horizontalPadding, y: verticalPadding),
            bottomRight: YMKScreenPoint(x: width - horizontalPadding, y: height - verticalPadding)
        )

        let position = map.cameraPosition(
            with: YMKGeometry(polyline: YMKPolyline(points: points.map(\.yandexPoint))),
            focus: focus,
            azimuth: nil,
            tilt: nil
        )

        map.move(with: YMKCameraPosition(target: position.target, zoom: min(position.zoom, 16), azimuth: 0, tilt: 0))
        framedRoute = !routePoints.isEmpty
    }

    private func makeMarker(icon: UIImage, in collection: YMKMapObjectCollection, isPin: Bool = false) -> YMKPlacemarkMapObject {
        let marker = collection.addPlacemark()
        let style = YMKIconStyle()
        if isPin {
            style.anchor = NSValue(cgPoint: CGPoint(x: 0.5, y: 1))
        }

        marker.setIconWith(icon, style: style)

        return marker
    }
}

extension IosMapPoint {
    fileprivate var yandexPoint: YMKPoint {
        YMKPoint(latitude: latitude, longitude: longitude)
    }
}
