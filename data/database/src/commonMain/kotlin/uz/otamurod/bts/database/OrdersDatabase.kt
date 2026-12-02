package uz.otamurod.bts.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(
    entities = [OrderEntity::class],
    version = 1,
)
@ConstructedBy(OrdersDatabaseConstructor::class)
abstract class OrdersDatabase : RoomDatabase() {
    abstract fun ordersDao(): OrdersDao

    companion object {
        const val DATABASE_NAME = "OrdersDatabase.db"
    }
}

// fun openOrdersDatabase(builder: RoomDatabase.Builder<OrdersDatabase>): OrdersDatabase = buildOrdersDatabase(builder)

@Suppress("KotlinNoActualForExpect")
internal expect object OrdersDatabaseConstructor : RoomDatabaseConstructor<OrdersDatabase> {
    override fun initialize(): OrdersDatabase
}
