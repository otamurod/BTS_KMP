package uz.otamurod.bts.orders.data.interactor

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.model.OrderStop
import uz.otamurod.bts.orders.domain.repository.OrdersRepositoryApi

class OrdersInteractorTest {
    @Test
    fun ranksPickupDistancesAscendingRegardlessOfTripLengthOrCreationTime() = runBlocking {
        val near = order("near", 10, Coordinates(41.30, 69.25), 90_000)
        val middle = order("middle", 20, Coordinates(41.00, 69.00), 50_000)
        val far = order("far", 30, Coordinates(39.65, 66.96), 1_000)
        val interactor = OrdersInteractor(FakeRepository(listOf(far, middle, near)))

        val ranked = interactor.observeOrdersRanked(flowOf(Coordinates(41.31, 69.26))).first()

        assertEquals(listOf("near", "middle", "far"), ranked.map { it.id })
        assertEquals(listOf(90_000, 50_000, 1_000), ranked.map { it.distanceMeters })
    }

    @Test
    fun newestOrderRanksFirstWithoutLocation() = runBlocking {
        val older = order("older", 10, Coordinates(41.30, 69.25), 1_000)
        val newer = order("newer", 20, Coordinates(39.65, 66.96), 90_000)
        val interactor = OrdersInteractor(FakeRepository(listOf(older, newer)))

        val ranked = interactor.observeOrdersRanked(flowOf(null)).first()

        assertEquals(listOf("newer", "older"), ranked.map { it.id })
    }

    private fun order(id: String, createdAt: Long, pickupCoordinates: Coordinates, tripMeters: Int) =
        Order(
            id = id,
            number = id,
            createdAtMillis = createdAt,
            pickup = OrderStop("Manzil", "Shahar", pickupCoordinates),
            delivery = OrderStop("Manzil", "Shahar", Coordinates(40.0, 68.0)),
            distanceMeters = tripMeters,
        )

    private class FakeRepository(private val orders: List<Order>) : OrdersRepositoryApi {
        override fun observeOrders(): Flow<List<Order>> = flowOf(orders)

        override fun observeOrder(id: String): Flow<Order?> = flowOf(orders.firstOrNull { it.id == id })

        override suspend fun insert(order: Order) = Unit

        override suspend fun create(
            pickup: OrderStop,
            delivery: OrderStop,
            distanceMeters: Int,
        ) = error("Unexpected order creation")
    }
}
