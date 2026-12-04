import Shared
import YandexMapsMobile

final class NativeGeocoder: NSObject, IosGeocodingProvider {
    private lazy var manager = YMKSearchFactory.instance().createSearchManager(with: .combined)

    func search(
        query: String,
        near: DomainCoordinates,
        onResult: @escaping (DomainGeocodedAddress?) -> Void,
    ) -> any IosGeocodingRequest {
        let session = manager.submit(
            withText: query,
            geometry: YMKGeometry(point: near.searchPoint),
            searchOptions: options(),
            responseHandler: receive(onResult)
        )

        return NativeGeocodingRequest(session)
    }

    func reverse(
        point: DomainCoordinates,
        onResult: @escaping (DomainGeocodedAddress?) -> Void,
    ) -> any IosGeocodingRequest {
        let session = manager.submit(
            with: point.searchPoint,
            zoom: 17,
            searchOptions: options(),
            responseHandler: receive(onResult),
        )

        return NativeGeocodingRequest(session)
    }

    private func options() -> YMKSearchOptions {
        let options = YMKSearchOptions()
        options.searchTypes = .geo

        return options
    }

    private func receive(_ onResult: @escaping (DomainGeocodedAddress?) -> Void) -> YMKSearchSessionResponseHandler {
        { response, _ in
            let address = response?.collection.children.lazy.compactMap { item -> DomainGeocodedAddress? in
                guard let object = item.obj,
                    let point = object.geometry.lazy.compactMap({ $0.point }).first,
                    let metadata = object.metadataContainer.getItemOf(YMKSearchToponymObjectMetadata.self) as? YMKSearchToponymObjectMetadata
                else {
                    return nil
                }

                let address = metadata.address
                let localityKind = NSNumber(value: YMKSearchComponentKind.locality.rawValue)
                let locality = address.components.first { $0.kinds.contains(localityKind) }?.name ?? ""

                return DomainGeocodedAddress(
                    coordinates: DomainCoordinates(latitude: point.latitude, longitude: point.longitude),
                    street: object.name ?? address.formattedAddress,
                    locality: locality,
                    formattedAddress: address.formattedAddress
                )
            }.first

            onResult(address)
        }
    }
}

private final class NativeGeocodingRequest: NSObject, IosGeocodingRequest {
    private let session: YMKSearchSession

    init(_ session: YMKSearchSession) {
        self.session = session
    }

    func cancel() {
        session.cancel()
    }
}

extension DomainCoordinates {
    fileprivate var searchPoint: YMKPoint {
        YMKPoint(latitude: latitude, longitude: longitude)
    }
}
