# BTS Orders

An Android and iOS app for a courier in Tashkent. Find a nearby pickup, follow its driving route, or create an order by typing addresses or moving pins. Room stores the orders on the device and seeds 20 examples on first use. The list ranks by distance **from the driver to pickup**. The kilometres on each card describe **the order’s pickup-to-delivery trip**.

[GitHub repository](https://github.com/otamurod/BTS_KMP)

## See BTS Orders in action

|  | Android · Pixel 4 · Android 15 | iOS · iPhone 17 · iOS 26.5 |
| --- | :---: | :---: |
| **Walkthrough** | [▶ Watch Android demo](docs/visuals/recording/android-walkthrough.mp4?raw=true) | [▶ Watch iOS demo](docs/visuals/recording/ios-walkthrough.mp4?raw=true) |
| **Find an order** | <img src="docs/visuals/image/android-orders.png" width="225" alt="Android order list with pickup and delivery cards"> | <img src="docs/visuals/image/ios-orders.png" width="225" alt="iOS order list with pickup and delivery cards"> |
| **Follow a route** | <img src="docs/visuals/image/android-route.png" width="225" alt="Android live route for order F15002"> | <img src="docs/visuals/image/ios-route.png" width="225" alt="iOS live route for order F15002"> |
| **Create an order** | <img src="docs/visuals/image/android-new-order.png" width="225" alt="Android new order with resolved addresses and route preview"> | <img src="docs/visuals/image/ios-new-order.png" width="225" alt="iOS new order with resolved addresses and route preview"> |

The recordings start at the location permission prompt and show opening **F15002**, simulated driving and a detour, empty-field validation, typing an address, dragging the delivery pin, and reopening the saved **F15021** after relaunch. Tap indicators mark the interactions. The live marker moves at the simulator's location update cadence. [Manual walkthrough and QA results](docs/verification.md#current-device-verification)

## Run locally

Use JDK 21 and Android Studio with Android SDK API 37. The minimum Android version is API 26. Use a device or emulator image with Google Play services for location. For iOS, use an Apple Silicon Mac with Xcode and an installed iOS Simulator runtime. The Xcode project targets iOS 18.2 and later.

### MapKit key

Add a Yandex MapKit Mobile SDK key to the Git-ignored `local.properties` file in the repository root and rebuild both apps.

```properties
YANDEX_MAPKIT_API_KEY=
```

Both builds use this setting. The local order list and saved order details are available without configuring MapKit.

### Android

Run `androidApp` from Android Studio or install it on a connected device or emulator.

```sh
./gradlew :androidApp:installDebug
```

### iOS

Open `iosApp/iosApp.xcodeproj`, select the `iosApp` scheme, and run on an iPhone simulator. Xcode resolves Yandex MapKit Full through Swift Package Manager. If Xcode reports a missing package product, inspect package resolution from the repository root.

```sh
xcodebuild -resolvePackageDependencies -project iosApp/iosApp.xcodeproj -scheme iosApp
```

The SDK archive and extracted framework can temporarily coexist during package resolution. Check available disk space if extraction fails.

## Architecture

| Shared Kotlin | Platform implementations |
| --- | --- |
| Compose screens, navigation and ViewModels drive the same three flows on both platforms. | Android hosts Compose in an Activity. SwiftUI hosts the shared Compose controller on iOS. |
| Domain contracts expose coordinates, location status, geocoding and road routes. Shared logic ranks orders, validates addresses, tracks progress and requests reroutes. | Android implements location with the fused location provider and iOS with Core Location. Each platform uses its native Yandex MapKit Full SDK for rendering, routing and geocoding. Moko handles the permission prompt. |
| Room KMP stores order IDs, numbers, addresses, coordinates and distances. The list and detail observe the database with Flow. Number allocation and insertion share a transaction. | Each platform chooses its database path and binds the native services through Koin. |

This split keeps order rules and storage behaviour consistent while giving each host control over system permissions, GPS callbacks and native map views. Coroutines and Flow carry asynchronous results. Routing and address lookup go through MapKit, so the app needs no separate HTTP client. [Modules and dependency direction](docs/architecture/modules.md)

## Assignment checklist

The three assignment screens are implemented. The main workflows passed on a clean Android emulator installation and a fresh iOS simulator installation.

- [x] **Android and iOS.** Kotlin Multiplatform shares the Compose screens, navigation, ViewModels, order logic, and Room data layer. Each platform integrates native location and Yandex MapKit.
- [x] **Order list.** Browse Room-backed cards with order numbers, trip distances, and pickup and delivery addresses. Search by order number and open an order. With location available, the list ranks the nearest pickup first.
- [x] **Order detail and live route.** Display the pickup, delivery, and driver markers on a native Yandex map. Follow the driving route as GPS updates arrive, distinguish the travelled segment, and reroute after a detour.
- [x] **Create an order.** Fill pickup from GPS, type an address to move its pin, drag a pin to update its address, and preview the driving route. Validate both fields before confirming.
- [x] **Local persistence.** Confirm an order, return to the list, and reopen the saved order after relaunch. The walkthroughs show this with **F15021** on both platforms.
- [x] **Foreground GPS and permission recovery.** Stop list tracking when the app backgrounds, resume in the foreground, and recover after location permission is restored. Verified on both platforms.
- [x] **Loading, error, and empty states.** The list handles loading, retry, and empty results. The map and form provide route, lookup, validation, and connectivity feedback.
- [x] **Submission materials.** Repository link, build and MapKit key setup, architecture, six screenshots, and two walkthroughs are included on this page.

Additional QA cases are documented in the [verification notes](docs/verification.md#review-findings-and-implementation-plan), including stale first fixes, iOS device-wide Location Services recovery, delayed reroute responses, and native memory profiling.

## Verification

Android debug assembly, shared iOS Simulator compilation, the native Xcode Simulator build, shared Kotlin unit tests on the iOS simulator, and Spotless passed locally. [Device results and reproduction steps](docs/verification.md#current-device-verification)

Build the Android APK and compile the shared iOS Simulator code from the repository root.

```sh
./gradlew :androidApp:assembleDebug :shared:compileKotlinIosSimulatorArm64
```

Build the native iOS host, including the Swift MapKit adapters, with Xcode or from the command line.

```sh
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
  -destination 'generic/platform=iOS Simulator' build
```

For more info [visit documentation](docs/)
