package com.inventario.religioso.data.repository

import com.inventario.religioso.data.dao.CategoryDao
import com.inventario.religioso.data.dao.ProductDao
import com.inventario.religioso.data.dao.StockMovementDao
import com.inventario.religioso.data.entities.Category
import com.inventario.religioso.data.entities.Product
import com.inventario.religioso.data.entities.StockMovement
import com.inventario.religioso.utils.AppPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InventarioRepository @Inject constructor(
    private val productDao: ProductDao,
    private val movementDao: StockMovementDao,
    private val categoryDao: CategoryDao,
    private val prefs: AppPreferences
) {
    // ─── Products ─────────────────────────────────────────────────────────────
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val totalProductCount: Flow<Int> = productDao.getTotalProductCount()
    val totalStock: Flow<Int?> = productDao.getTotalStock()

    fun getLowStockProducts(threshold: Int = prefs.lowStockThreshold) =
        productDao.getLowStockProducts(threshold)

    fun getLowStockCount(threshold: Int = prefs.lowStockThreshold) =
        productDao.getLowStockCount(threshold)
    fun searchProducts(query: String) = productDao.searchProducts(query)

    suspend fun getLowStockProductsOnce() =
        productDao.getLowStockProductsOnce(prefs.lowStockThreshold)

    suspend fun getProductById(id: Long) = productDao.getProductById(id)

    suspend fun insertProduct(product: Product): Long = productDao.insertProduct(product)

    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)

    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
        movementDao.deleteMovementsByProduct(product.id)
    }

    // ─── Stock Movements ──────────────────────────────────────────────────────
    val allMovements: Flow<List<StockMovement>> = movementDao.getAllMovements()

    suspend fun getAllMovementsOnce() = movementDao.getAllMovementsOnce()

    suspend fun registerOutput(productId: Long, quantity: Int, notes: String = ""): String? {
        val product = productDao.getProductById(productId) ?: return "Producto no encontrado"
        if (quantity <= 0) return "La cantidad debe ser mayor a cero"
        if (product.quantity < quantity) return "Stock insuficiente. Disponible: ${product.quantity}"
        productDao.decreaseStock(productId, quantity)
        movementDao.insertMovement(
            StockMovement(productId = productId, productName = product.name,
                category = product.category, size = product.size,
                quantity = quantity, movementType = "SALIDA", notes = notes)
        )
        return null
    }

    suspend fun registerEntry(productId: Long, quantity: Int, notes: String = ""): String? {
        if (quantity <= 0) return "La cantidad debe ser mayor a cero"
        val product = productDao.getProductById(productId) ?: return "Producto no encontrado"
        productDao.increaseStock(productId, quantity)
        movementDao.insertMovement(
            StockMovement(productId = productId, productName = product.name,
                category = product.category, size = product.size,
                quantity = quantity, movementType = "ENTRADA", notes = notes)
        )
        return null
    }

    // ─── Categories ───────────────────────────────────────────────────────────
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()

    suspend fun getAllCategoriesOnce(): List<Category> = categoryDao.getAllCategoriesOnce()

    suspend fun addCategory(name: String): String? {
        if (name.isBlank()) return "El nombre no puede estar vacío"
        categoryDao.insertCategory(Category(name = name.trim()))
        return null
    }

    suspend fun deleteCategory(category: Category) = categoryDao.deleteCategory(category)

    // ─── Preferences ──────────────────────────────────────────────────────────
    var lowStockThreshold: Int
        get() = prefs.lowStockThreshold
        set(value) { prefs.lowStockThreshold = value }
}