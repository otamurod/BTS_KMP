package uz.otamurod.bts.config

internal class MapKitConfig(val apiKey: String) {
    val isEnabled: Boolean
        get() = apiKey.isNotEmpty()
}
