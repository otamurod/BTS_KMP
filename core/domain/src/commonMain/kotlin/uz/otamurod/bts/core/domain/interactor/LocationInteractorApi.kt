package uz.otamurod.bts.core.domain.interactor

import kotlinx.coroutines.flow.Flow
import uz.otamurod.bts.core.domain.model.LocationStatus

/**
 * Provides foreground location and access to platform settings.
 */
interface LocationInteractorApi {
    /**
     * Emits permission, service, and GPS fix updates while collected.
     */
    fun observe(): Flow<LocationStatus>

    /**
     * Opens the platform settings relevant to the current location [status].
     */
    fun openSettings(status: LocationStatus)
}
