package uz.otamurod.bts.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface OrdersDao {
    @Query("SELECT * FROM ${OrderEntity.TABLE_NAME} ORDER BY ${OrderEntity.COLUMN_CREATED_AT_MILLIS} DESC, id")
    fun observeAll(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM ${OrderEntity.TABLE_NAME} WHERE ${OrderEntity.COLUMN_ID} = :id")
    fun observe(id: String): Flow<OrderEntity?>

    @Query("SELECT EXISTS(SELECT 1 FROM ${OrderEntity.TABLE_NAME})")
    suspend fun hasOrders(): Boolean

    @Insert
    suspend fun insert(order: OrderEntity)

    @Transaction
    suspend fun seedIfEmpty(samples: List<OrderEntity>) {
        if (!hasOrders()) {
            samples.forEach {
                insert(it)
            }
        }
    }
}
