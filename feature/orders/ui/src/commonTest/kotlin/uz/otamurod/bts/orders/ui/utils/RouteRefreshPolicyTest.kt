package uz.otamurod.bts.orders.ui.utils

import io.kotest.matchers.shouldBe
import kotlin.test.BeforeTest
import kotlin.test.Test
import uz.otamurod.bts.core.domain.model.Coordinates

class RouteRefreshPolicyTest {
    private lateinit var policy: RouteRefreshPolicy

    @BeforeTest
    fun setup() {
        initHelper()
    }

    private fun initHelper() {
        policy = RouteRefreshPolicy
    }

    @Test
    fun `should refresh when the first fix arrives`() {
        val expected = true

        val actual = policy.shouldRefresh(null, pickup)

        actual shouldBe expected
    }

    @Test
    fun `should refresh when the fix disappears`() {
        val expected = true

        val actual = policy.shouldRefresh(pickup, null)

        actual shouldBe expected
    }

    @Test
    fun `should keep the route when location stays unavailable`() {
        val expected = false

        val actual = policy.shouldRefresh(null, null)

        actual shouldBe expected
    }

    @Test
    fun `should keep the route when GPS drift is below one meter`() {
        val expected = false

        val actual = policy.shouldRefresh(pickup, drift)

        actual shouldBe expected
    }

    @Test
    fun `should refresh when movement exceeds one meter`() {
        val expected = true

        val actual = policy.shouldRefresh(pickup, movement)

        actual shouldBe expected
    }

    private companion object {
        val drift = Coordinates(41.311105, 69.2797)
        val movement = Coordinates(41.311110, 69.2797)
        val pickup = Coordinates(41.3111, 69.2797)
    }
}
