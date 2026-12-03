# BTS Orders

BTS Orders is an Android and iOS app built with Kotlin Multiplatform and Compose Multiplatform. A local Room database holds every order and seeds 20 sample orders on first launch.

The list ranks orders by distance to pickup when location is available. Search by order number to open a driving route. The route goes through pickup first, colors completed road separately, and updates on detours. New Order resolves typed addresses and dragged pins, previews the route, and saves the order locally.

## Run locally

Use JDK 21 and Android Studio with Android SDK API 37. The minimum Android version is API 26. For iOS, use an Apple Silicon Mac with Xcode and an installed iOS Simulator runtime. The app was tested on an iPhone 17 running iOS 26.5.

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

Shared Kotlin owns the Compose screens, ViewModels, navigation, order ranking, route progress, validation, and persistence. Android and iOS provide their own location providers and native Yandex views, search, and routing. This keeps SDK types and native lifecycles outside shared order logic. Both platforms draw the same marker artwork from shared vector XML.

[Module boundaries and data flow](docs/architecture/modules.md)

## Verification

```sh
./gradlew :androidApp:assembleDebug :shared:testAndroidHostTest spotlessCheck
./gradlew :shared:compileKotlinIosSimulatorArm64 \
  :core:data:iosSimulatorArm64Test \
  :feature:orders:data:iosSimulatorArm64Test \
  :feature:orders:ui:iosSimulatorArm64Test
```

Simulator verification covers list search, live routes, detours, waypoints, GPS autofill, typed and dragged address selection, and order persistence after relaunch. The GitHub Actions workflow runs builds and tests without a MapKit key. Run the [walkthrough in the verification notes](docs/verification.md) to exercise live maps with a configured key.
