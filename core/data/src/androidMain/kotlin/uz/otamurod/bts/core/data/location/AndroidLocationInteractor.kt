package uz.otamurod.bts.core.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Looper
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import uz.otamurod.bts.core.domain.interactor.LocationInteractorApi
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.core.domain.model.LocationStatus

internal class AndroidLocationInteractor(
    private val context: Context,
) : LocationInteractorApi {
    private val client by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    private val locationManager by lazy {
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    private val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5_000L)
        .setMinUpdateIntervalMillis(2_000L)
        .build()

    override fun openSettings(status: LocationStatus) {
        val intent = if (status == LocationStatus.ServicesDisabled) {
            Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
        }

        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    override fun observe(): Flow<LocationStatus> = callbackFlow {
        val observation = LocationObservation(this)
        observation.start()
        awaitClose(observation::close)
    }

    private inner class LocationObservation(
        private val scope: ProducerScope<LocationStatus>,
    ) {
        private var listening = false

        private val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let(::reportLocation)
            }
        }

        private val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                checkAvailability()
            }
        }

        fun start() {
            ContextCompat.registerReceiver(
                context,
                receiver,
                IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION),
                ContextCompat.RECEIVER_EXPORTED,
            )

            checkAvailability()
        }

        fun close() {
            stopUpdates()
            context.unregisterReceiver(receiver)
        }

        /**
         * Rechecks permission and providers so location updates can resume after settings change.
         */
        private fun checkAvailability() {
            when {
                !hasPermission() -> {
                    stopUpdates()
                    scope.trySend(LocationStatus.PermissionRequired)
                }

                !servicesEnabled() -> {
                    stopUpdates()
                    scope.trySend(LocationStatus.ServicesDisabled)
                }

                !listening -> startUpdates()
            }
        }

        private fun hasPermission(): Boolean = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ).any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

        private fun servicesEnabled(): Boolean =
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        @SuppressLint("MissingPermission")
        private fun startUpdates() {
            listening = true
            scope.trySend(LocationStatus.WaitingForFix)

            client.requestLocationUpdates(
                request,
                callback,
                Looper.getMainLooper(),
            )
                .addOnFailureListener {
                    stopUpdates()
                    scope.trySend(LocationStatus.PermissionRequired)
                }

            client.lastLocation.addOnSuccessListener { last ->
                last?.let(::reportLocation)
            }
        }

        private fun stopUpdates() {
            if (listening) {
                client.removeLocationUpdates(callback)
                listening = false
            }
        }

        private fun reportLocation(location: Location) {
            if (location.latitude in -90.0..90.0 && location.longitude in -180.0..180.0) {
                scope.trySend(
                    LocationStatus.Available(
                        coordinates = Coordinates(location.latitude, location.longitude),
                    ),
                )
            }
        }
    }
}
