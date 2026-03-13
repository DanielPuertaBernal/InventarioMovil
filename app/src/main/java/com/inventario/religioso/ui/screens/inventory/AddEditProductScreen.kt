package com.inventario.religioso.ui.screens.inventory

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.inventario.religioso.data.entities.Product
import com.inventario.religioso.ui.components.DropdownField
import com.inventario.religioso.ui.theme.*
import com.inventario.religioso.utils.Constants
import com.inventario.religioso.viewmodel.InventarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    viewModel: InventarioViewModel,
    existingProduct: Product? = null,
    onBack: () -> Unit
) {
    val isEditing = existingProduct != null

    var name by remember { mutableStateOf(existingProduct?.name ?: "") }
    var quantity by remember { mutableStateOf(existingProduct?.quantity?.toString() ?: "0") }
    var category by remember { mutableStateOf(existingProduct?.category ?: "") }
    var size by remember { mutableStateOf(existingProduct?.size ?: "") }

    var customSize by remember {
        mutableStateOf(
            if (existingProduct?.size != null && existingProduct.size !in Constants.SIZES)
                existingProduct.size
            else ""
        )
    }
    var nameError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }
    var sizeError by remember { mutableStateOf<String?>(null) }

    val uiMessage by viewModel.uiMessage.collectAsState(initial = null)

    LaunchedEffect(uiMessage) {
        if (uiMessage?.isError == false) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Editar Producto" else "Nuevo Producto") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LavenderSurface,
                    titleContentColor = TextPrimary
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
            // Name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = null },
                label = { Text("Nombre del producto *") },
                modifier = Modifier.fillMaxWidth(),
                isError = nameError != null,
                supportingText = nameError?.let { { Text(it, color = RedAlert) } },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurpleMedium, focusedLabelColor = PurpleMedium
                )
            )

            // Category dropdown
            val categories by viewModel.allCategories.collectAsState()
            DropdownField(
                label = "Categoría *",
                options = categories.map {it.name},
                selectedOption = category,
                onOptionSelected = { category = it; categoryError = null }
            )
            categoryError?.let { Text(it, color = RedAlert, style = MaterialTheme.typography.bodySmall) }

            // Size dropdown
            var customSize by remember { mutableStateOf("") }

            DropdownField(
                label = "Tamaño *",
                options = Constants.SIZES,
                selectedOption = if (size in Constants.SIZES) size else if (size.isNotBlank()) "Otro (especificar)" else "",
                onOptionSelected = { selected ->
                    sizeError = null
                    if (selected == "Otro (especificar)") {
                        size = customSize  // keep whatever was typed
                    } else {
                        size = selected
                        customSize = ""
                    }
                }
            )
            // Campo libre si eligió "Otro (especificar)"
            if (size == "Otro (especificar)" || (size.isNotBlank() && size !in Constants.SIZES && size != "No aplica")) {
                OutlinedTextField(
                    value = customSize,
                    onValueChange = {
                        customSize = it
                        size = it  // size follows what user types
                        sizeError = null
                    },
                    label = { Text("Especificar medida *") },
                    placeholder = { Text("Ej: 24\", 36\", Resina 20cm...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleMedium,
                        focusedLabelColor = PurpleMedium
                    )
                )
            }

            sizeError?.let {
                Text(it, color = RedAlert, style = MaterialTheme.typography.bodySmall)
            }

            // Quantity
            OutlinedTextField(
                value = quantity,
                onValueChange = { if (it.all { c -> c.isDigit() }) quantity = it },
                label = { Text("Cantidad disponible") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurpleMedium, focusedLabelColor = PurpleMedium
                )
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    var valid = true
                    if (name.isBlank()) { nameError = "El nombre es obligatorio"; valid = false }
                    if (category.isBlank()) { categoryError = "Selecciona una categoría"; valid = false }
                    if (size.isBlank()) { sizeError = "Selecciona un tamaño"; valid = false }
                    if (!valid) return@Button

                    val qty = quantity.toIntOrNull() ?: 0
                    if (isEditing && existingProduct != null) {
                        viewModel.updateProduct(existingProduct, name, qty, category, size)
                    } else {
                        viewModel.addProduct(name, qty, category, size)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurpleMedium)
            ) {
                Text(if (isEditing) "Guardar cambios" else "Registrar producto")
            }
        }
    }
}
