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

    // Older app builds used an F prefix followed by 12 hexadecimal characters.
    @Query(
        """
        SELECT MAX(CAST(SUBSTR(number, 2) AS INTEGER)) FROM orders
        WHERE LENGTH(number) BETWEEN 6 AND 12
          AND number GLOB 'F[1-9]*'
          AND SUBSTR(number, 2) NOT GLOB '*[^0-9]*'
        """,
    )
    suspend fun highestSequentialNumber(): Long?

    @Insert
    suspend fun insert(order: OrderEntity)

    /**
     * Allocates the next number and inserts the entity returned by [createOrder] in one transaction.
     */
    @Transaction
    suspend fun insertWithNextNumber(createOrder: (String) -> OrderEntity) {
        val previous = highestSequentialNumber() ?: 15_000L
        insert(createOrder("F${previous + 1}"))
    }

    @Transaction
    suspend fun seedIfEmpty(samples: List<OrderEntity>) {
        if (!hasOrders()) {
            samples.forEach {
                insert(it)
            }
        }
    }
}
