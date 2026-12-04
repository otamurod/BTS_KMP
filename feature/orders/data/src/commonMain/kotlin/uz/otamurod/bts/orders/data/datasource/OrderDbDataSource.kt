package uz.otamurod.bts.orders.data.datasource

import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import uz.otamurod.bts.database.OrderEntity
import uz.otamurod.bts.database.OrdersDao
import uz.otamurod.bts.orders.data.mapper.OrderDbMapper
import uz.otamurod.bts.orders.domain.model.Order
import uz.otamurod.bts.orders.domain.model.OrderStop
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider

internal class OrderDbDataSource(
    private val dao: OrdersDao,
    private val sampleDataProvider: SampleDataProvider,
) {
    private val samples: List<OrderEntity>
        get() = sampleDataProvider.provide().map {
            OrderDbMapper.Entity(it).invoke()
        }

    fun observeOrders() = dao.observeAll().onStart {
        dao.seedIfEmpty(samples)
    }.map { rows ->
        rows.map {
            OrderDbMapper.BusinessModel(it).invoke()
        }
    }

    fun observeOrder(id: String) = dao.observe(id).onStart {
        dao.seedIfEmpty(samples)
    }.map { row ->
        row?.let {
            OrderDbMapper.BusinessModel(it).invoke()
        }
    }

    suspend fun insert(order: Order) {
        dao.seedIfEmpty(samples)
        dao.insert(OrderDbMapper.Entity(order).invoke())
    }

    suspend fun create(
        pickup: OrderStop,
        delivery: OrderStop,
        distanceMeters: Int,
    ) {
        dao.seedIfEmpty(samples)

        dao.insertWithNextNumber { number ->
            val order = Order(
                id = Uuid.random().toString(),
                number = number,
                createdAtMillis = Clock.System.now().toEpochMilliseconds(),
                pickup = pickup,
                delivery = delivery,
                distanceMeters = distanceMeters,
            )

            OrderDbMapper.Entity(order).invoke()
        }
    }
}
