package uz.otamurod.bts.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<OrdersDatabase> = Room
    .databaseBuilder(
        context = context,
        klass = OrdersDatabase::class.java,
        name = OrdersDatabase.DATABASE_NAME,
    ).fallbackToDestructiveMigration(false)
