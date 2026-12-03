import Foundation
import Shared
import YandexMapsMobile

final class NativeDrivingRouter: NSObject, IosDrivingRouteProvider {
    private lazy var router = YMKDirectionsFactory.instance().createDrivingRouter(withType: .combined)

    func requestRoute(
        points: [IosRoutePoint],
        onResult: @escaping (IosDrivingRoute?) -> Void
    ) -> any IosRouteRequest {
        let options = YMKDrivingOptions()
        options.routesCount = 1

        let session = router.requestRoutes(
            with: points.map(\.requestPoint),
            drivingOptions: options,
            vehicleOptions: YMKDrivingVehicleOptions()
        ) { routes, _ in
            let route = routes?.first.map {
                IosDrivingRoute(
                    geometry: $0.geometry.points.map { point in
                        IosRoutePoint(latitude: point.latitude, longitude: point.longitude)
                    },
                    distanceMeters: Int32($0.metadata.weight.distance.value.rounded())
                )
            }

            onResult(route)
        }

        return NativeRouteRequest(session: session)
    }
}

private final class NativeRouteRequest: NSObject, IosRouteRequest {
    private let session: YMKDrivingSession

    init(session: YMKDrivingSession) {
        self.session = session
    }

    func cancel() {
        session.cancel()
    }
}

private extension IosRoutePoint {
    var requestPoint: YMKRequestPoint {
        YMKRequestPoint(
            point: YMKPoint(latitude: latitude, longitude: longitude),
            type: .waypoint,
            pointContext: nil,
            drivingArrivalPointId: nil,
            indoorLevelId: nil
        )
    }
}
