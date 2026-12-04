package uz.otamurod.bts.orders.data.repository

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.resetCalls
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import io.kotest.matchers.shouldBe
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import uz.otamurod.bts.database.OrdersDao
import uz.otamurod.bts.orders.data.datasource.OrderDbDataSource
import uz.otamurod.bts.orders.data.mapper.OrderDbMapper
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider

class OrdersRepositoryTest {
    private lateinit var dao: OrdersDao
    private lateinit var repository: OrdersRepository

    @BeforeTest
    fun setup() {
        dao = mock()
        everySuspend { dao.seedIfEmpty(any()) } returns Unit
        initRepository()
    }

    @AfterTest
    fun cleanup() {
        resetCalls(dao)
    }

    private fun initRepository() {
        repository = OrdersRepository(OrderDbDataSource(dao, samples))
    }

    @Test
    fun `should seed storage and return mapped orders when orders are observed`() = runTest {
        every { dao.observeAll() } returns flowOf(sampleEntities)
        val expected = samples.provide().associateBy { it.id }

        val result = repository.observeOrders().first()
        val actual = result.associateBy { it.id }

        actual shouldBe expected
        verifySuspend(VerifyMode.exactly(1)) {
            dao.seedIfEmpty(sampleEntities)
        }
    }

    @Test
    fun `should preserve stored order fields when reopening an inserted order`() = runTest {
        everySuspend { dao.insert(savedEntity) } returns Unit
        every { dao.observe(savedOrder.id) } returns flowOf(savedEntity)
        val expected = savedOrder

        repository.insert(savedOrder)
        val result = repository.observeOrder(savedOrder.id).first()

        result shouldBe expected
        verifySuspend(VerifyMode.exactly(1)) {
            dao.insert(savedEntity)
        }
    }

    @Suppress("UnusedFlow")
    @Test
    fun `should return null when an order does not exist`() = runTest {
        every { dao.observe("unknown") } returns flowOf(null)
        val expected = null

        val result = repository.observeOrder("unknown").first()

        result shouldBe expected
        verify(VerifyMode.exactly(1)) {
            dao.observe("unknown")
        }
    }

    private companion object {
        val samples = SampleDataProvider()
        val sampleOrders = samples.provide()
        val sampleEntities = sampleOrders.map {
            OrderDbMapper.Entity(it).invoke()
        }
        val savedOrder = sampleOrders.first().copy(id = "local-order", number = "F15021")
        val savedEntity = OrderDbMapper.Entity(savedOrder).invoke()
    }
}
