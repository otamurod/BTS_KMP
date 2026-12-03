package uz.otamurod.bts.core.data.location

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusDenied
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLAuthorizationStatusRestricted
import platform.CoreLocation.kCLLocationAccuracyBest
import platform.Foundation.NSError
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import uz.otamurod.bts.core.domain.interactor.LocationInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.LocationStatus

@OptIn(ExperimentalForeignApi::class)
internal class IosLocationInteractor : LocationInteractorApi {
    override fun openSettings(status: LocationStatus) {
        dispatch_async(dispatch_get_main_queue()) {
            NSURL.URLWithString(UIApplicationOpenSettingsURLString)?.let {
                UIApplication.sharedApplication.openURL(it)
            }
        }
    }

    override fun observe(): Flow<LocationStatus> = callbackFlow {
        val manager = CLLocationManager()
        val delegate = object : NSObject(), CLLocationManagerDelegateProtocol {
            override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
                when (manager.authorizationStatus) {
                    kCLAuthorizationStatusAuthorizedAlways,
                    kCLAuthorizationStatusAuthorizedWhenInUse,
                    -> {
                        if (CLLocationManager.locationServicesEnabled()) {
                            trySend(LocationStatus.WaitingForFix)
                            manager.startUpdatingLocation()
                            manager.requestLocation()
                        } else {
                            trySend(LocationStatus.ServicesDisabled)
                        }
                    }

                    kCLAuthorizationStatusDenied, kCLAuthorizationStatusRestricted ->
                        trySend(LocationStatus.PermissionDenied)

                    kCLAuthorizationStatusNotDetermined ->
                        trySend(LocationStatus.PermissionRequired)
                }
            }

            override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
                (didUpdateLocations.lastOrNull() as? CLLocation)?.let { location ->
                    val (latitude, longitude) = location.coordinate.useContents {
                        latitude to longitude
                    }

                    if (latitude in -90.0..90.0 && longitude in -180.0..180.0) {
                        trySend(
                            LocationStatus.Available(
                                coordinates = Coordinates(latitude, longitude),
                            ),
                        )
                    }
                }
            }

            override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
                if (manager.authorizationStatus == kCLAuthorizationStatusDenied ||
                    manager.authorizationStatus == kCLAuthorizationStatusRestricted
                ) {
                    trySend(LocationStatus.PermissionDenied)
                } else {
                    trySend(LocationStatus.WaitingForFix)
                }
            }

            fun stopUpdates(manager: CLLocationManager) {
                manager.stopUpdatingLocation()
                manager.delegate = null
            }
        }

        dispatch_async(dispatch_get_main_queue()) {
            manager.delegate = delegate
            manager.desiredAccuracy = kCLLocationAccuracyBest
            manager.pausesLocationUpdatesAutomatically = false
            delegate.locationManagerDidChangeAuthorization(manager)
        }

        awaitClose {
            dispatch_async(dispatch_get_main_queue()) {
                // Core Location keeps a weak reference to its delegate.
                delegate.stopUpdates(manager)
            }
        }
    }
}
