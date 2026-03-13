package com.inventario.religioso.data.dao

import androidx.room.*
import com.inventario.religioso.data.entities.StockMovement
import kotlinx.coroutines.flow.Flow

@Dao
interface StockMovementDao {

    @Query("SELECT * FROM stock_movements ORDER BY createdAt DESC")
    fun getAllMovements(): Flow<List<StockMovement>>

    @Query("SELECT * FROM stock_movements WHERE productId = :productId ORDER BY createdAt DESC")
    fun getMovementsByProduct(productId: Long): Flow<List<StockMovement>>

    @Query("SELECT * FROM stock_movements WHERE movementType = 'SALIDA' ORDER BY createdAt DESC")
    fun getAllOutputs(): Flow<List<StockMovement>>

    @Query("SELECT * FROM stock_movements ORDER BY createdAt DESC")
    suspend fun getAllMovementsOnce(): List<StockMovement>

    @Insert
    suspend fun insertMovement(movement: StockMovement): Long

    @Query("DELETE FROM stock_movements WHERE productId = :productId")
    suspend fun deleteMovementsByProduct(productId: Long)
}
