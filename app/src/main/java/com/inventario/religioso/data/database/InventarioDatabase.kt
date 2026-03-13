package com.inventario.religioso.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.inventario.religioso.data.dao.CategoryDao
import com.inventario.religioso.data.dao.ProductDao
import com.inventario.religioso.data.dao.StockMovementDao
import com.inventario.religioso.data.entities.Category
import com.inventario.religioso.data.entities.Product
import com.inventario.religioso.data.entities.StockMovement

@Database(
    entities = [Product::class, StockMovement::class, Category::class],
    version = 2,
    exportSchema = false
)
abstract class InventarioDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun stockMovementDao(): StockMovementDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: InventarioDatabase? = null

        fun getDatabase(context: Context): InventarioDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    InventarioDatabase::class.java,
                    "inventario_religioso.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}