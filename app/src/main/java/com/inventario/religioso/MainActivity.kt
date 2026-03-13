package com.inventario.religioso

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.inventario.religioso.notifications.NotificationHelper
import com.inventario.religioso.ui.navigation.*
import com.inventario.religioso.ui.screens.dashboard.DashboardScreen
import com.inventario.religioso.ui.screens.dashboard.LowStockAlertScreen
import com.inventario.religioso.ui.screens.inventory.AddEditProductScreen
import com.inventario.religioso.ui.screens.inventory.InventoryScreen
import com.inventario.religioso.ui.screens.output.StockOutputScreen
import com.inventario.religioso.ui.screens.reports.ReportsScreen
import com.inventario.religioso.ui.screens.settings.SettingsScreen
import com.inventario.religioso.ui.theme.InventarioReligiosoTheme
import com.inventario.religioso.viewmodel.InventarioViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermission()

        setContent {
            InventarioReligiosoTheme {
                InventarioAppContent()
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
fun InventarioAppContent() {
    val navController = rememberNavController()
    val viewModel: InventarioViewModel = hiltViewModel()
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    // Check low stock on startup and show notification
    LaunchedEffect(Unit) {
        scope.launch {
            val lowStockItems = viewModel.getLowStockProductsOnce()
            if (lowStockItems.isNotEmpty()) {
                NotificationHelper.showLowStockNotification(context, lowStockItems)
                // Auto-navigate to low stock alert if there are items
                if (lowStockItems.isNotEmpty()) {
                    navController.navigate(Screen.LowStockAlert.route)
                }
            }
        }
    }

    val bottomNavRoutes = bottomNavItems.map { it.screen.route }
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomNavRoutes) {
                NavigationBar {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = androidx.compose.ui.graphics.Color.White,
                                indicatorColor = com.inventario.religioso.ui.theme.PurpleMedium
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
            composable(Screen.Inventory.route) {
                InventoryScreen(
                    viewModel = viewModel,
                    onNavigateToAdd = { navController.navigate(Screen.AddProduct.route) },
                    onNavigateToEdit = { id -> navController.navigate(Screen.EditProduct.createRoute(id)) }
                )
            }
            composable(Screen.AddProduct.route) {
                AddEditProductScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.EditProduct.route) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId")?.toLongOrNull()
                var product by remember { mutableStateOf<com.inventario.religioso.data.entities.Product?>(null) }
                LaunchedEffect(productId) {
                    productId?.let { product = viewModel.getProductById(it) }
                }
                product?.let {
                    AddEditProductScreen(viewModel = viewModel, existingProduct = it, onBack = { navController.popBackStack() })
                }
            }
            composable(Screen.StockOutput.route) {
                StockOutputScreen(viewModel = viewModel)
            }
            composable(Screen.Reports.route) {
                ReportsScreen(viewModel = viewModel)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = viewModel)
            }
            composable(Screen.LowStockAlert.route) {
                LowStockAlertScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
