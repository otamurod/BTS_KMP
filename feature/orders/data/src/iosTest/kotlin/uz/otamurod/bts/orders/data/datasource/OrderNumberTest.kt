package uz.otamurod.bts.orders.data.datasource

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import uz.otamurod.bts.database.OrdersDatabase
import uz.otamurod.bts.orders.domain.sample.SampleDataProvider

class OrderNumberTest {
    @Test
    fun concurrentCreationAssignsUniqueSequentialNumbersAlongsideExistingOrders() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder<OrdersDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()

        try {
            val dataSource = OrderDbDataSource(database.ordersDao(), SampleDataProvider())
            val baseline = dataSource.observeOrders().first()
            val sample = baseline.first()
            val legacy = sample.copy(id = "legacy", number = "F999999999999")
            dataSource.insert(legacy)

            List(4) {
                async(Dispatchers.Default) {
                    dataSource.create(sample.pickup, sample.delivery, sample.distanceMeters)
                }
            }.awaitAll()

            val orders = dataSource.observeOrders().first()
            val existing = baseline.map { it.id }.toSet() + legacy.id
            val created = orders.filterNot { it.id in existing }
            assertEquals(listOf("F15021", "F15022", "F15023", "F15024"), created.map { it.number }.sorted())
            assertEquals(legacy, orders.single { it.id == legacy.id })
        } finally {
            database.close()
        }
    }
}
