package com.inventario.religioso.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.inventario.religioso.data.entities.Category
import com.inventario.religioso.ui.theme.*
import com.inventario.religioso.viewmodel.InventarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: InventarioViewModel) {
    val categories by viewModel.allCategories.collectAsState()
    val threshold by viewModel.lowStockThreshold.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState(initial = null)
    val snackbarHostState = remember { SnackbarHostState() }

    var newCategoryName by remember { mutableStateOf("") }
    var thresholdInput by remember { mutableStateOf(threshold.toString()) }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }

    // Sync input when threshold changes externally
    LaunchedEffect(threshold) { thresholdInput = threshold.toString() }

    LaunchedEffect(uiMessage) {
        uiMessage?.let { snackbarHostState.showSnackbar(it.message) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LavenderSurface, titleContentColor = TextPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            // ── Low stock threshold ───────────────────────────────────────────
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = LavenderSurface)
                ) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = OrangeWarning)
                            Text(
                                "Umbral de bajo stock",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        Text(
                            "Se mostrará alerta cuando el stock sea menor a este número.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = thresholdInput,
                                onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 3) thresholdInput = it },
                                label = { Text("Unidades mínimas") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PurpleMedium,
                                    focusedLabelColor = PurpleMedium
                                )
                            )
                            Button(
                                onClick = {
                                    val v = thresholdInput.toIntOrNull() ?: return@Button
                                    viewModel.updateLowStockThreshold(v)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = OrangeWarning)
                            ) {
                                Text("Guardar")
                            }
                        }
                        // Current value chip
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = OrangeWarning.copy(alpha = 0.15f)
                        ) {
                            Text(
                                "Umbral actual: $threshold unidades",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = OrangeWarning,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ── Categories admin ──────────────────────────────────────────────
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = LavenderSurface)
                ) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Category, contentDescription = null, tint = PurpleMedium)
                            Text(
                                "Gestión de Categorías",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        Text(
                            "Agrega o elimina categorías para clasificar los productos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        // Add new category
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newCategoryName,
                                onValueChange = { newCategoryName = it },
                                label = { Text("Nueva categoría") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PurpleMedium,
                                    focusedLabelColor = PurpleMedium
                                )
                            )
                            FilledIconButton(
                                onClick = {
                                    if (newCategoryName.isNotBlank()) {
                                        viewModel.addCategory(newCategoryName.trim())
                                        newCategoryName = ""
                                    }
                                },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = PurpleMedium
                                )
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Agregar",
                                    tint = androidx.compose.ui.graphics.Color.White)
                            }
                        }

                        HorizontalDivider(color = DividerColor)

                        // Category count chip
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PurpleMedium.copy(alpha = 0.12f)
                        ) {
                            Text(
                                "${categories.size} categorías registradas",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = PurpleMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // ── Category list ─────────────────────────────────────────────────
            items(categories, key = { it.id }) { category ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Label,
                                contentDescription = null,
                                tint = PurpleLight,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                category.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                        IconButton(
                            onClick = { categoryToDelete = category },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = "Eliminar",
                                tint = RedAlert,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // ── App info ──────────────────────────────────────────────────────
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBackground)
                ) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = PurpleMedium)
                            Text("Acerca de la app",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        Text("Inventario Religioso v1.0",
                            style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.WifiOff, contentDescription = null,
                                tint = GreenSuccess, modifier = Modifier.size(16.dp))
                            Text("100% Offline — sin internet requerido",
                                style = MaterialTheme.typography.bodySmall, color = GreenSuccess,
                                fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    // ── Delete category confirm dialog ────────────────────────────────────────
    categoryToDelete?.let { cat ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Eliminar categoría") },
            text = { Text("¿Eliminar \"${cat.name}\"? Los productos con esta categoría no se eliminarán.") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.deleteCategory(cat); categoryToDelete = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = RedAlert)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) { Text("Cancelar") }
            }
        )
    }
}