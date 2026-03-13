package com.inventario.religioso.data.dao

import androidx.room.*
import com.inventario.religioso.data.entities.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Long): Product?

    @Query("SELECT * FROM products WHERE quantity < :threshold ORDER BY quantity ASC")
    fun getLowStockProducts(threshold: Int = 5): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE quantity < :threshold ORDER BY quantity ASC")
    suspend fun getLowStockProductsOnce(threshold: Int = 5): List<Product>

    @Query("SELECT COUNT(*) FROM products")
    fun getTotalProductCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM products WHERE quantity < :threshold")
    fun getLowStockCount(threshold: Int = 5): Flow<Int>

    @Query("SELECT SUM(quantity) FROM products")
    fun getTotalStock(): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product): Long

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("UPDATE products SET quantity = quantity + :amount, updatedAt = :timestamp WHERE id = :productId")
    suspend fun increaseStock(productId: Long, amount: Int, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE products SET quantity = quantity - :amount, updatedAt = :timestamp WHERE id = :productId")
    suspend fun decreaseStock(productId: Long, amount: Int, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    fun searchProducts(query: String): Flow<List<Product>>
}
