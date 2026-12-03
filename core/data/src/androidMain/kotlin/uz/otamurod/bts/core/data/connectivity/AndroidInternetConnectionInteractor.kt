package uz.otamurod.bts.core.data.connectivity

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import uz.otamurod.bts.core.domain.interactor.InternetConnectionInteractorApi

internal class AndroidInternetConnectionInteractor(
    context: Context,
) : InternetConnectionInteractorApi {
    private val manager = context.getSystemService(ConnectivityManager::class.java)

    @SuppressLint("MissingPermission")
    override fun observe(): Flow<Boolean> = callbackFlow {
        val lock = Any()
        var defaultNetwork: Network? = null
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                synchronized(lock) {
                    defaultNetwork = network
                }
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                synchronized(lock) {
                    if (network == defaultNetwork) {
                        trySend(capabilities.hasInternet())
                    }
                }
            }

            override fun onLost(network: Network) {
                synchronized(lock) {
                    if (network == defaultNetwork) {
                        defaultNetwork = null
                        trySend(false)
                    }
                }
            }
        }

        // Serialize the initial snapshot with the callback updates during registration.
        synchronized(lock) {
            manager.registerDefaultNetworkCallback(callback)
            defaultNetwork = manager.activeNetwork

            trySend(
                defaultNetwork?.let(manager::getNetworkCapabilities).hasInternet(),
            )
        }

        awaitClose {
            manager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()

    private fun NetworkCapabilities?.hasInternet(): Boolean =
        this != null && hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
