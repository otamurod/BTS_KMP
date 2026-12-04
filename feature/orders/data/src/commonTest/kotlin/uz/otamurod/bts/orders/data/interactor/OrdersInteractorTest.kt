package uz.otamurod.bts.orders.data.interactor

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.resetCalls
import io.kotest.matchers.shouldBe
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import uz.otamurod.bts.core.domain.model.Coordinates
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.model.OrderStop
import uz.otamurod.bts.orders.domain.repository.OrdersRepositoryApi

class OrdersInteractorTest {
    private lateinit var repository: OrdersRepositoryApi
    private lateinit var interactor: OrdersInteractor

    @BeforeTest
    fun setup() {
        repository = mock()
        initInteractor()
    }

    @AfterTest
    fun cleanup() {
        resetCalls(repository)
    }

    private fun initInteractor() {
        interactor = OrdersInteractor(repository)
    }

    @Test
    fun `should rank by pickup distance when trip lengths differ`() = runTest {
        every { repository.observeOrders() } returns flowOf(listOf(far, middle, near))
        val expected = listOf("near", "middle", "far")
        val expectedDistanceMeters = listOf(90_000, 50_000, 1_000)

        val ranked = interactor.observeOrdersRanked(flowOf(deviceCoordinates)).first()
        val actual = ranked.map { it.id }
        val actualDistanceMeters = ranked.map { it.distanceMeters }

        actual shouldBe expected
        actualDistanceMeters shouldBe expectedDistanceMeters
    }

    @Test
    fun `should rank the newest order first when location is unavailable`() = runTest {
        every { repository.observeOrders() } returns flowOf(listOf(older, newer))
        val expected = listOf("newer", "older")

        val ranked = interactor.observeOrdersRanked(flowOf(null)).first()
        val actual = ranked.map { it.id }

        actual shouldBe expected
    }

    private companion object {
        val deviceCoordinates = Coordinates(41.31, 69.26)
        val near = order("near", 10, Coordinates(41.30, 69.25), 90_000)
        val middle = order("middle", 20, Coordinates(41.00, 69.00), 50_000)
        val far = order("far", 30, Coordinates(39.65, 66.96), 1_000)
        val older = order("older", 10, Coordinates(41.30, 69.25), 1_000)
        val newer = order("newer", 20, Coordinates(39.65, 66.96), 90_000)

        private fun order(
            id: String,
            createdAt: Long,
            pickupCoordinates: Coordinates,
            tripMeters: Int,
        ) = Order(
            id = id,
            number = id,
            createdAtMillis = createdAt,
            pickup = OrderStop("Manzil", "Shahar", pickupCoordinates),
            delivery = OrderStop("Manzil", "Shahar", Coordinates(40.0, 68.0)),
            distanceMeters = tripMeters,
        )
    }
}
