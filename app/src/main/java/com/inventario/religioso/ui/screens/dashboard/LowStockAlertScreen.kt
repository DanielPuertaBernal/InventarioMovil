package com.inventario.religioso.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.inventario.religioso.ui.theme.*
import com.inventario.religioso.utils.PdfGenerator
import com.inventario.religioso.viewmodel.InventarioViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LowStockAlertScreen(
    viewModel: InventarioViewModel,
    onBack: () -> Unit
) {
    val lowStock by viewModel.lowStockProducts.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isGenerating by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bajo Stock") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RedAlert.copy(alpha = 0.1f),
                    titleContentColor = RedAlert
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = RedAlert.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = RedAlert, modifier = Modifier.size(32.dp))
                        Column {
                            Text(
                                "${lowStock.size} producto(s) con bajo stock",
                                style = MaterialTheme.typography.titleMedium,
                                color = RedAlert,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Menos de 5 unidades disponibles", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }

            // Export button
            item {
                Button(
                    onClick = {
                        scope.launch {
                            isGenerating = true
                            try {
                                val file = PdfGenerator.generateLowStockReport(context, lowStock)
                                PdfGenerator.sharePdf(context, file)
                            } finally {
                                isGenerating = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RedAlert),
                    enabled = lowStock.isNotEmpty() && !isGenerating
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = androidx.compose.ui.graphics.Color.White)
                    } else {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Exportar reporte de bajo stock a PDF")
                    }
                }
            }

            // Header row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Producto", "Categoría", "Tamaño", "Cant.").forEach { header ->
                        Text(
                            header,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                HorizontalDivider(color = DividerColor)
            }

            items(lowStock) { product ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (product.quantity == 0) RedAlert.copy(0.15f) else CardBackground
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(product.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text(product.category, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text(product.size, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text(
                            "${product.quantity}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (product.quantity == 0) RedAlert else OrangeWarning,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (lowStock.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null,
                                tint = GreenSuccess, modifier = Modifier.size(64.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("¡Todo el stock está en buen nivel!", color = GreenSuccess)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}
