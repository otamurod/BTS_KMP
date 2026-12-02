package uz.otamurod.bts.core.domain.interactor

import kotlinx.coroutines.flow.Flow
import uz.otamurod.bts.core.domain.model.LocationStatus

/** Provides foreground location updates while the returned flow is collected. */
interface LocationInteractorApi {
    fun observe(): Flow<LocationStatus>
    fun openSettings(status: LocationStatus)
}
