import UIKit
import Shared
import YandexMapsMobile

final class NativeOrderMapFactory: NSObject, IosOrderMapFactory {
    func makeOrderMap() -> any IosOrderMapApi {
        NativeOrderMap()
    }
}

private final class NativeOrderMap: UIView, IosOrderMapApi, YMKMapInputListener {
    private static let green = UIColor(red: 72 / 255, green: 170 / 255, blue: 80 / 255, alpha: 1)

    private static let traveled = UIColor(red: 104 / 255, green: 125 / 255, blue: 153 / 255, alpha: 1)

    private let mapView = YMKMapView(frame: .zero)!
    private var map: YMKMap { mapView.mapWindow.map }
    private lazy var markers = map.mapObjects.add()
    private lazy var pickupMarker = makeMarker(symbol: "circle.circle.fill", tint: Self.green, in: markers)
    private lazy var deliveryMarker = makeMarker(symbol: "mappin.circle.fill", tint: Self.green, in: markers)
    private lazy var userMarker = makeMarker(symbol: "location.circle.fill", tint: .systemBlue, in: markers)
    private lazy var waypointMarkers = markers.add()
    private var routeLine: YMKPolylineMapObject?
    private var completedSegments = 0
    private var waypointPoints: [IosMapPoint] = []
    private var onWaypointAdded: ((IosMapPoint) -> Void)?
    private var routePoints: [IosMapPoint] = []
    private var pickupPoint: IosMapPoint?
    private var deliveryPoint: IosMapPoint?
    private var userPoint: IosMapPoint?
    private var lastMapSize = CGSize.zero
    private var framedRoute = false

    var view: UIView { self }

    init() {
        super.init(frame: .zero)
        mapView.frame = bounds
        mapView.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        addSubview(mapView)
        map.addInputListener(with: self)
        markers.zIndex = 1
        userMarker.zIndex = 1
        userMarker.isVisible = false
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

    func render(
        pickup: IosMapPoint,
        delivery: IosMapPoint,
        user: IosMapPoint?,
        route: [IosMapPoint],
        completedSegments: Int32,
        waypoints: [IosMapPoint],
        onWaypointAdded: @escaping (IosMapPoint) -> Void
    ) {
        self.onWaypointAdded = onWaypointAdded
        let stopsChanged = pickup != pickupPoint || delivery != deliveryPoint

        if stopsChanged {
            pickupPoint = pickup
            deliveryPoint = delivery
            pickupMarker.geometry = pickup.yandexPoint
            deliveryMarker.geometry = delivery.yandexPoint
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
                let marker = makeMarker(symbol: "mappin.circle.fill", tint: Self.green, in: waypointMarkers)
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
        let horizontalMargin = width * 0.12
        let verticalMargin = height * 0.12
        if let point = window.worldToScreen(withWorldPoint: target),
           (horizontalMargin...(width - horizontalMargin)).contains(point.x),
           (verticalMargin...(height - verticalMargin)).contains(point.y) {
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
            style.strokeWidth = 5
            style.outlineColor = .white
            style.outlineWidth = 1
            line.style = style
            line.setPaletteColorWithColorIndex(0, color: Self.green)
            line.setPaletteColorWithColorIndex(1, color: Self.traveled)
            routeLine = line
        }
        line.setStrokeColorsWithColors((0..<(routePoints.count - 1)).map {
            NSNumber(value: $0 < completedSegments ? 1 : 0)
        })
        line.isVisible = true
    }

    private func fitCamera() {
        guard let pickupPoint, let deliveryPoint else { return }

        let width = Float(mapView.mapWindow.width())
        let height = Float(mapView.mapWindow.height())
        let padding: Float = 34
        guard width > padding * 2, height > padding * 2 else { return }

        let points = [pickupPoint, deliveryPoint] + routePoints + waypointPoints

        let focus = YMKScreenRect(
            topLeft: YMKScreenPoint(x: padding, y: padding),
            bottomRight: YMKScreenPoint(x: width - padding, y: height - padding)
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

    private func makeMarker(symbol: String, tint: UIColor, in collection: YMKMapObjectCollection) -> YMKPlacemarkMapObject {
        let marker = collection.addPlacemark()
        let configuration = UIImage.SymbolConfiguration(pointSize: 25, weight: .semibold)

        if let image = UIImage(systemName: symbol, withConfiguration: configuration) {
            let tintedSymbol = image.withTintColor(tint, renderingMode: .alwaysOriginal)
            let icon = UIGraphicsImageRenderer(size: tintedSymbol.size).image { _ in
                tintedSymbol.draw(at: .zero)
            }
            marker.setIconWith(icon)
        }

        return marker
    }
}

private extension IosMapPoint {
    var yandexPoint: YMKPoint {
        YMKPoint(latitude: latitude, longitude: longitude)
    }
}
