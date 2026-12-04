package uz.otamurod.bts.orders.ui.utils

import io.kotest.matchers.shouldBe
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class OrderDistanceFormatterTest {
    private lateinit var formatter: OrderDistanceFormatter

    @BeforeTest
    fun setup() {
        initHelper()
    }

    @AfterTest
    fun cleanup() = Unit

    private fun initHelper() {
        formatter = OrderDistanceFormatter
    }

    @Test
    fun `should round down when fewer than five meters remain`() {
        val expected = "0.00"

        val actual = formatter.kilometers(4)

        actual shouldBe expected
    }

    @Test
    fun `should round up when five meters remain`() {
        val expected = "0.01"

        val actual = formatter.kilometers(5)

        actual shouldBe expected
    }

    @Test
    fun `should keep two digits when the distance ends in zero`() {
        val expected = "12.40"

        val actual = formatter.kilometers(12_400)

        actual shouldBe expected
    }

    @Test
    fun `should carry to the next kilometer when the distance rounds up`() {
        val expected = "10.00"

        val actual = formatter.kilometers(9_995)

        actual shouldBe expected
    }
}
