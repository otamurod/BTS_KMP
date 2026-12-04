package uz.otamurod.bts.core.domain.model

sealed interface LocationStatus {
    data object PermissionRequired : LocationStatus
    data object PermissionDenied : LocationStatus
    data object ServicesDisabled : LocationStatus
    data object WaitingForFix : LocationStatus
    data class Available(val coordinates: Coordinates) : LocationStatus
}
