package uz.otamurod.bts.database

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import uz.otamurod.bts.database.OrderEntity.Companion.COLUMN_NUMBER
import uz.otamurod.bts.database.OrderEntity.Companion.TABLE_NAME

@Entity(
    tableName = TABLE_NAME,
    indices = [
        Index(
            value = [COLUMN_NUMBER],
            unique = true,
        ),
    ],
)
data class OrderEntity(
    @PrimaryKey
    @ColumnInfo(name = COLUMN_ID)
    val id: String,
    @ColumnInfo(name = COLUMN_NUMBER)
    val number: String,
    @ColumnInfo(name = COLUMN_CREATED_AT_MILLIS)
    val createdAtMillis: Long,
    @Embedded(prefix = PICKUP_PREFIX)
    val pickup: StopEntity,
    @Embedded(prefix = DELIVERY_PREFIX)
    val delivery: StopEntity,
    @ColumnInfo(name = COLUMN_DISTANCE_METERS)
    val distanceMeters: Int,
) {
    companion object {
        const val TABLE_NAME = "orders"
        const val COLUMN_ID = "id"
        const val COLUMN_NUMBER = "number"
        const val COLUMN_CREATED_AT_MILLIS = "created_at_millis"
        const val COLUMN_DISTANCE_METERS = "distance_meters"
        const val PICKUP_PREFIX = "pickup_"
        const val DELIVERY_PREFIX = "delivery_"
    }
}

data class StopEntity(
    val street: String,
    val locality: String,
    val latitude: Double,
    val longitude: Double,
)
