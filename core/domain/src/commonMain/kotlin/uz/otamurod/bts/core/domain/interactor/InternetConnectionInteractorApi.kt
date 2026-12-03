package uz.otamurod.bts.core.domain.interactor

import kotlinx.coroutines.flow.Flow

/**
 * Reports whether the platform has an internet connection available to the app.
 */
fun interface InternetConnectionInteractorApi {
    /**
     * Emits the current connection state and subsequent changes.
     */
    fun observe(): Flow<Boolean>
}
