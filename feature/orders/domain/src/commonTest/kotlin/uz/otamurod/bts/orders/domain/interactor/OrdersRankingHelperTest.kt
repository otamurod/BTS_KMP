package uz.otamurod.bts.orders.domain.interactor

import io.kotest.matchers.shouldBe
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider

class OrdersRankingHelperTest {
    private lateinit var helper: OrdersRankingHelper

    @BeforeTest
    fun setup() {
        initHelper()
    }

    @AfterTest
    fun cleanup() = Unit

    private fun initHelper() {
        helper = OrdersRankingHelper
    }

    @Test
    fun `should rank the newer order first when pickup distances tie`() {
        val expected = listOf(newer, older)

        val actual = helper.rank(
            orders = listOf(older, newer),
            deviceCoordinates = order.pickup.coordinates,
        )

        actual shouldBe expected
    }

    @Test
    fun `should rank by id when distance and creation time tie`() {
        val expected = listOf(first, second)

        val actual = helper.rank(
            orders = listOf(second, first),
            deviceCoordinates = order.pickup.coordinates,
        )

        actual shouldBe expected
    }

    @Test
    fun `should return an empty list when there are no orders`() {
        val expected = emptyList<Order>()

        val actual = helper.rank(
            orders = emptyList(),
            deviceCoordinates = order.pickup.coordinates,
        )

        actual shouldBe expected
    }

    private companion object {
        val order: Order = SampleDataProvider().provide().first()
        val older: Order = order.copy(id = "older", createdAtMillis = 1)
        val newer: Order = order.copy(id = "newer", createdAtMillis = 2)
        val first: Order = order.copy(id = "a")
        val second: Order = order.copy(id = "b")
    }
}
