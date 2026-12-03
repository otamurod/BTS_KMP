import UIKit
import SwiftUI
import Shared
import YandexMapsMobile

struct ComposeView: UIViewControllerRepresentable {
    private static let router = NativeDrivingRouter()
    private static let geocoder = NativeGeocoder()
    private static let mapFactory = NativeOrderMapFactory()

    func makeUIViewController(context: Self.Context) -> UIViewController {
        MainViewControllerKt.MainViewController(
            drivingRouteProvider: Self.router,
            geocodingProvider: Self.geocoder,
            mapFactory: Self.mapFactory
        ) { key in
            YMKMapKit.setApiKey(key)
            _ = YMKMapKit.sharedInstance()
        }
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
    }
}
