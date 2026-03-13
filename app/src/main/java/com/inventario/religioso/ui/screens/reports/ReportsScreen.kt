package com.inventario.religioso.ui.screens.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
fun ReportsScreen(viewModel: InventarioViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Field toggles
    var includeName by remember { mutableStateOf(true) }
    var includeQuantity by remember { mutableStateOf(true) }
    var includeCategory by remember { mutableStateOf(true) }
    var includeSize by remember { mutableStateOf(true) }
    var includeHistory by remember { mutableStateOf(false) }
    var includeLowStock by remember { mutableStateOf(false) }
    var isGenerating by remember { mutableStateOf(false) }

    // Category filter
    val categories by viewModel.allCategories.collectAsState()
    val selectedCategories = remember { mutableStateListOf<String>() }
    var showCategoryFilter by remember { mutableStateOf(false) }

    val products by viewModel.allProducts.collectAsState()
    val lowStockProducts by viewModel.lowStockProducts.collectAsState()

    // Products filtered by selected categories (empty = all)
    val filteredProducts = remember(products, selectedCategories.toList()) {
        if (selectedCategories.isEmpty()) products
        else products.filter { it.category in selectedCategories }
    }
    val filteredLowStock = remember(lowStockProducts, selectedCategories.toList()) {
        if (selectedCategories.isEmpty()) lowStockProducts
        else lowStockProducts.filter { it.category in selectedCategories }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reportes") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LavenderSurface, titleContentColor = TextPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Category filter card ──────────────────────────────────────────
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedCategories.isEmpty())
                        LavenderSurface else PurpleMedium.copy(alpha = 0.1f)
                )
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.FilterList, contentDescription = null,
                                tint = PurpleMedium)
                            Text(
                                "Filtrar por categoría",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (selectedCategories.isNotEmpty()) {
                                TextButton(onClick = { selectedCategories.clear() }) {
                                    Text("Limpiar", color = TextSecondary,
                                        style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            TextButton(onClick = { showCategoryFilter = !showCategoryFilter }) {
                                Text(
                                    if (showCategoryFilter) "Ocultar" else "Seleccionar",
                                    color = PurpleMedium
                                )
                            }
                        }
                    }

                    // Selected chips
                    if (selectedCategories.isNotEmpty()) {
                        Text(
                            "Categorías incluidas:",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        @OptIn(ExperimentalLayoutApi::class)
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            selectedCategories.forEach { cat ->
                                InputChip(
                                    selected = true,
                                    onClick = { selectedCategories.remove(cat) },
                                    label = { Text(cat, style = MaterialTheme.typography.bodySmall) },
                                    trailingIcon = {
                                        Icon(Icons.Filled.Close, contentDescription = "Quitar",
                                            modifier = Modifier.size(14.dp))
                                    },
                                    colors = InputChipDefaults.inputChipColors(
                                        selectedContainerColor = PurpleMedium.copy(alpha = 0.2f),
                                        selectedLabelColor = PurpleMedium
                                    )
                                )
                            }
                        }
                    } else if (!showCategoryFilter) {
                        Text(
                            "Sin filtro — el reporte incluirá todas las categorías",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    // Category checkboxes
                    if (showCategoryFilter) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBackground)
                        ) {
                            Column(Modifier.padding(8.dp)) {
                                // Select all / none
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TextButton(
                                        onClick = {
                                            selectedCategories.clear()
                                            selectedCategories.addAll(categories.map { it.name })
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Todas", color = PurpleMedium) }
                                    TextButton(
                                        onClick = { selectedCategories.clear() },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Ninguna", color = TextSecondary) }
                                }
                                HorizontalDivider(color = DividerColor)
                                categories.forEach { category ->
                                    val isSelected = category.name in selectedCategories
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            category.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = { checked ->
                                                if (checked) selectedCategories.add(category.name)
                                                else selectedCategories.remove(category.name)
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = PurpleMedium
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── Fields config card ────────────────────────────────────────────
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LavenderSurface)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Campos a incluir",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Selecciona qué información mostrar en el reporte",
                        style = MaterialTheme.typography.bodySmall, color = TextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    ReportSwitchRow("Nombre del producto", includeName) { includeName = it }
                    ReportSwitchRow("Cantidad / Stock", includeQuantity) { includeQuantity = it }
                    ReportSwitchRow("Categoría", includeCategory) { includeCategory = it }
                    ReportSwitchRow("Tamaño", includeSize) { includeSize = it }
                    HorizontalDivider(color = DividerColor, modifier = Modifier.padding(vertical = 6.dp))
                    ReportSwitchRow("Historial de salidas", includeHistory) { includeHistory = it }
                    ReportSwitchRow("Productos con bajo stock", includeLowStock) { includeLowStock = it }
                }
            }

            // ── Stats preview card ────────────────────────────────────────────
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${filteredProducts.size}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PurpleMedium, fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (selectedCategories.isEmpty()) "Todos los productos"
                            else "Productos filtrados",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    VerticalDivider(color = DividerColor, modifier = Modifier.height(40.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${filteredLowStock.size}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = RedAlert, fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Bajo stock",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    if (selectedCategories.isNotEmpty()) {
                        VerticalDivider(color = DividerColor, modifier = Modifier.height(40.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${selectedCategories.size}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PurpleMedium, fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Categorías",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // ── Generate button ───────────────────────────────────────────────
            val anySelected = includeName || includeQuantity || includeCategory ||
                    includeSize || includeHistory || includeLowStock

            Button(
                onClick = {
                    scope.launch {
                        isGenerating = true
                        try {
                            val movements = if (includeHistory) viewModel.getAllMovementsOnce()
                                .let { all ->
                                    if (selectedCategories.isEmpty()) all
                                    else all.filter { it.category in selectedCategories }
                                }
                            else emptyList()

                            val options = PdfGenerator.ReportOptions(
                                includeName = includeName,
                                includeQuantity = includeQuantity,
                                includeCategory = includeCategory,
                                includeSize = includeSize,
                                includeHistory = includeHistory,
                                includeLowStock = includeLowStock,
                                categoryFilter = selectedCategories.toList()
                            )
                            val file = PdfGenerator.generateInventoryReport(
                                context = context,
                                products = filteredProducts,
                                movements = movements,
                                options = options,
                                lowStockProducts = filteredLowStock
                            )
                            PdfGenerator.sharePdf(context, file)
                        } finally {
                            isGenerating = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurpleMedium),
                enabled = anySelected && filteredProducts.isNotEmpty() && !isGenerating
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        Modifier.size(24.dp),
                        color = androidx.compose.ui.graphics.Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Generando PDF...")
                } else {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    val label = if (selectedCategories.isEmpty()) "Generar Reporte PDF"
                    else "Generar PDF — ${selectedCategories.size} categoría(s)"
                    Text(label, fontWeight = FontWeight.SemiBold)
                }
            }

            if (!anySelected) {
                Text(
                    "Selecciona al menos un campo",
                    style = MaterialTheme.typography.bodySmall,
                    color = RedAlert
                )
            }
            if (filteredProducts.isEmpty() && selectedCategories.isNotEmpty()) {
                Text(
                    "Las categorías seleccionadas no tienen productos",
                    style = MaterialTheme.typography.bodySmall,
                    color = OrangeWarning
                )
            }
        }
    }
}

@Composable
private fun ReportSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PurpleMedium,
                checkedTrackColor = LavenderLight
            )
        )
    }
}