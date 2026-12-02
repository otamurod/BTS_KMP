package uz.otamurod.bts.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

internal val routeSerializers = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(OrdersRoute.Main::class, OrdersRoute.Main.serializer())
            subclass(OrdersRoute.New::class, OrdersRoute.New.serializer())
            subclass(OrdersRoute.Detail::class, OrdersRoute.Detail.serializer())
        }
    }
}
