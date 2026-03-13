package com.inventario.religioso.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Inventory : Screen("inventory")
    object StockOutput : Screen("stock_output")
    object Reports : Screen("reports")
    object Settings : Screen("settings")
    object AddProduct : Screen("add_product")
    object EditProduct : Screen("edit_product/{productId}") {
        fun createRoute(id: Long) = "edit_product/$id"
    }
    object LowStockAlert : Screen("low_stock_alert")
}

data class BottomNavItem(
    val screen: Screen,
    val icon: ImageVector,
    val label: String
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, Icons.Filled.Home, "Inicio"),
    BottomNavItem(Screen.Inventory, Icons.Filled.Inventory, "Inventario"),
    BottomNavItem(Screen.StockOutput, Icons.Filled.Output, "Salidas"),
    BottomNavItem(Screen.Reports, Icons.Filled.Assessment, "Reportes"),
    BottomNavItem(Screen.Settings, Icons.Filled.Settings, "Ajustes")
)
