package com.inventario.religioso.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inventario.religioso.ui.components.StatCard
import com.inventario.religioso.ui.navigation.Screen
import com.inventario.religioso.ui.theme.*
import com.inventario.religioso.viewmodel.InventarioViewModel

@Composable
fun DashboardScreen(
    viewModel: InventarioViewModel,
    onNavigate: (String) -> Unit
) {
    val stats by viewModel.dashboardStats.collectAsState()
    val lowStockProducts by viewModel.lowStockProducts.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ── Hero header ───────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(PurpleMedium, PurpleLight))
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    "✝ Inventario Religioso",
                    style = MaterialTheme.typography.headlineMedium,
                    color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Panel de Control",
                    style = MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

            // ── Stats ─────────────────────────────────────────────────────────
            Text("Resumen", style = MaterialTheme.typography.titleLarge, color = TextPrimary)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    title = "Productos",
                    value = stats.totalProducts.toString(),
                    icon = Icons.Filled.Inventory,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Bajo stock",
                    value = stats.lowStockCount.toString(),
                    icon = Icons.Filled.Warning,
                    containerColor = if (stats.lowStockCount > 0)
                        RedAlert.copy(alpha = 0.15f) else LavenderLight,
                    iconColor = if (stats.lowStockCount > 0) RedAlert else PurpleMedium,
                    modifier = Modifier.weight(1f)
                )
            }
            StatCard(
                title = "Unidades totales en almacén",
                value = stats.totalStock.toString(),
                icon = Icons.Filled.Warehouse,
                containerColor = LavenderSurface,
                modifier = Modifier.fillMaxWidth()
            )

            // ── Low stock warning ─────────────────────────────────────────────
            if (lowStockProducts.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = RedAlert.copy(alpha = 0.1f))
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = RedAlert)
                            Text("Productos con bajo stock", style = MaterialTheme.typography.titleMedium, color = RedAlert)
                        }
                        lowStockProducts.take(3).forEach { p ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${p.name} (${p.size})", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                Text("${p.quantity} uds.", style = MaterialTheme.typography.bodySmall,
                                    color = RedAlert, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (lowStockProducts.size > 3) {
                            Text("...y ${lowStockProducts.size - 3} más", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        TextButton(onClick = { onNavigate(Screen.LowStockAlert.route) }) {
                            Text("Ver todos →", color = RedAlert)
                        }
                    }
                }
            }

            // ── Quick actions ─────────────────────────────────────────────────
            Text("Accesos rápidos", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionCard(
                    title = "Nuevo Producto",
                    icon = Icons.Filled.AddCircle,
                    color = PurpleMedium,
                    onClick = { onNavigate(Screen.AddProduct.route) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    title = "Registrar Salida",
                    icon = Icons.Filled.Output,
                    color = RoseAccent,
                    onClick = { onNavigate(Screen.StockOutput.route) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionCard(
                    title = "Ver Inventario",
                    icon = Icons.Filled.List,
                    color = GreenSuccess,
                    onClick = { onNavigate(Screen.Inventory.route) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    title = "Reportes PDF",
                    icon = Icons.Filled.PictureAsPdf,
                    color = OrangeWarning,
                    onClick = { onNavigate(Screen.Reports.route) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Text(title, style = MaterialTheme.typography.bodySmall, color = color, fontWeight = FontWeight.SemiBold)
        }
    }
}
