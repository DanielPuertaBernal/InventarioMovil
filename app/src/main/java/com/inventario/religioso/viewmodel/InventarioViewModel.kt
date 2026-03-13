package com.inventario.religioso.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.inventario.religioso.data.entities.Category
import com.inventario.religioso.data.entities.Product
import com.inventario.religioso.data.entities.StockMovement
import com.inventario.religioso.data.repository.InventarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardStats(
    val totalProducts: Int = 0,
    val totalStock: Int = 0,
    val lowStockCount: Int = 0
)

data class UiMessage(val message: String, val isError: Boolean = false)

@HiltViewModel
class InventarioViewModel @Inject constructor(
    private val repository: InventarioRepository
) : ViewModel() {

    // ── 1. Threshold PRIMERO — otros flows dependen de este ───────────────────
    private val _lowStockThreshold = MutableStateFlow(repository.lowStockThreshold)
    val lowStockThreshold: StateFlow<Int> = _lowStockThreshold

    // ── 2. Flows que dependen de _lowStockThreshold ───────────────────────────
    val lowStockProducts: StateFlow<List<Product>> = _lowStockThreshold
        .flatMapLatest { threshold ->
            repository.getLowStockProducts(threshold)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardStats: StateFlow<DashboardStats> = combine(
        repository.totalProductCount,
        repository.totalStock,
        _lowStockThreshold.flatMapLatest { repository.getLowStockCount(it) }
    ) { count, stock, low ->
        DashboardStats(count, stock ?: 0, low)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    // ── 3. Resto de flows ─────────────────────────────────────────────────────
    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMovements: StateFlow<List<StockMovement>> = repository.allMovements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCategories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── 4. UI State ───────────────────────────────────────────────────────────
    private val _uiMessage = MutableSharedFlow<UiMessage>()
    val uiMessage: SharedFlow<UiMessage> = _uiMessage

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val filteredProducts: StateFlow<List<Product>> = _searchQuery
        .flatMapLatest { q ->
            if (q.isBlank()) repository.allProducts
            else repository.searchProducts(q)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Product CRUD ──────────────────────────────────────────────────────────
    fun addProduct(name: String, quantity: Int, category: String, size: String) {
        if (name.isBlank()) { sendError("El nombre es obligatorio"); return }
        if (category.isBlank()) { sendError("La categoría es obligatoria"); return }
        if (size.isBlank()) { sendError("El tamaño es obligatorio"); return }
        if (quantity < 0) { sendError("La cantidad no puede ser negativa"); return }
        viewModelScope.launch {
            repository.insertProduct(
                Product(name = name.trim(), quantity = quantity, category = category, size = size)
            )
            sendSuccess("Producto registrado correctamente")
        }
    }

    fun updateProduct(product: Product, name: String, quantity: Int, category: String, size: String) {
        if (name.isBlank()) { sendError("El nombre es obligatorio"); return }
        viewModelScope.launch {
            repository.updateProduct(
                product.copy(
                    name = name.trim(), quantity = quantity,
                    category = category, size = size,
                    updatedAt = System.currentTimeMillis()
                )
            )
            sendSuccess("Producto actualizado")
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            sendSuccess("Producto eliminado")
        }
    }

    fun increaseStock(product: Product, amount: Int) {
        viewModelScope.launch {
            val error = repository.registerEntry(product.id, amount)
            if (error != null) sendError(error) else sendSuccess("Stock aumentado: +$amount")
        }
    }

    suspend fun registerOutputDirect(productId: Long, quantity: Int, notes: String = ""): String? {
        return repository.registerOutput(productId, quantity, notes)
    }

    fun registerOutput(productId: Long, quantity: Int, notes: String = ""): Boolean {
        var success = false
        viewModelScope.launch {
            val error = repository.registerOutput(productId, quantity, notes)
            if (error != null) sendError(error)
            else { sendSuccess("Salida registrada correctamente"); success = true }
        }
        return success
    }

    // ── Categories ────────────────────────────────────────────────────────────
    fun addCategory(name: String) {
        viewModelScope.launch {
            val error = repository.addCategory(name)
            if (error != null) sendError(error) else sendSuccess("Categoría agregada")
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
            sendSuccess("Categoría eliminada")
        }
    }

    // ── Threshold ─────────────────────────────────────────────────────────────
    fun updateLowStockThreshold(value: Int) {
        if (value < 1) { sendError("El umbral debe ser al menos 1"); return }
        repository.lowStockThreshold = value
        _lowStockThreshold.value = value
        sendSuccess("Umbral actualizado a $value unidades")
    }

    // ── Search ────────────────────────────────────────────────────────────────
    fun updateSearch(query: String) { _searchQuery.value = query }

    // ── One-shot helpers ──────────────────────────────────────────────────────
    suspend fun getLowStockProductsOnce() = repository.getLowStockProductsOnce()
    suspend fun getAllMovementsOnce() = repository.getAllMovementsOnce()
    suspend fun getProductById(id: Long): Product? = repository.getProductById(id)

    // ── Private helpers ───────────────────────────────────────────────────────
    private fun sendError(msg: String) {
        viewModelScope.launch { _uiMessage.emit(UiMessage(msg, true)) }
    }

    private fun sendSuccess(msg: String) {
        viewModelScope.launch { _uiMessage.emit(UiMessage(msg, false)) }
    }
}