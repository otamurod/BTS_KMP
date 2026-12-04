package uz.otamurod.bts.orders.data.interactor

import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.resetCalls
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import io.kotest.assertions.throwables.shouldThrow
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.test.runTest
import uz.otamurod.bts.orders.domain.repository.OrdersRepositoryApi
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider

class CreateOrderInteractorTest {
    private lateinit var repository: OrdersRepositoryApi
    private lateinit var interactor: CreateOrderInteractor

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
        interactor = CreateOrderInteractor(repository)
    }

    @Test
    fun `should forward stops and distance when the order is valid`() = runTest {
        everySuspend {
            repository.create(
                pickup = sample.pickup,
                delivery = sample.delivery,
                distanceMeters = sample.distanceMeters,
            )
        } returns Unit

        interactor.create(
            pickup = sample.pickup,
            delivery = sample.delivery,
            distanceMeters = sample.distanceMeters,
        )

        verifySuspend(VerifyMode.exactly(1)) {
            repository.create(
                pickup = sample.pickup,
                delivery = sample.delivery,
                distanceMeters = sample.distanceMeters,
            )
        }
    }

    @Test
    fun `should reject an order when pickup street is blank`() = runTest {
        shouldThrow<IllegalArgumentException> {
            interactor.create(
                pickup = blankPickup,
                delivery = sample.delivery,
                distanceMeters = sample.distanceMeters,
            )
        }

        verifySuspend(VerifyMode.exactly(0)) {
            repository.create(
                pickup = any(),
                delivery = any(),
                distanceMeters = any(),
            )
        }
    }

    @Test
    fun `should reject an order when delivery street is blank`() = runTest {
        shouldThrow<IllegalArgumentException> {
            interactor.create(
                pickup = sample.pickup,
                delivery = blankDelivery,
                distanceMeters = sample.distanceMeters,
            )
        }

        verifySuspend(VerifyMode.exactly(0)) {
            repository.create(
                pickup = any(),
                delivery = any(),
                distanceMeters = any(),
            )
        }
    }

    @Test
    fun `should reject an order when the stops share coordinates`() = runTest {
        shouldThrow<IllegalArgumentException> {
            interactor.create(
                pickup = sample.pickup,
                delivery = sameCoordinateDelivery,
                distanceMeters = sample.distanceMeters,
            )
        }

        verifySuspend(VerifyMode.exactly(0)) {
            repository.create(
                pickup = any(),
                delivery = any(),
                distanceMeters = any(),
            )
        }
    }

    @Test
    fun `should reject an order when the route has no distance`() = runTest {
        shouldThrow<IllegalArgumentException> {
            interactor.create(
                pickup = sample.pickup,
                delivery = sample.delivery,
                distanceMeters = 0,
            )
        }

        verifySuspend(VerifyMode.exactly(0)) {
            repository.create(
                pickup = any(),
                delivery = any(),
                distanceMeters = any(),
            )
        }
    }

    private companion object {
        val sample = SampleDataProvider().provide().first()
        val blankPickup = sample.pickup.copy(street = " ")
        val blankDelivery = sample.delivery.copy(street = "")
        val sameCoordinateDelivery = sample.delivery.copy(coordinates = sample.pickup.coordinates)
    }
}
