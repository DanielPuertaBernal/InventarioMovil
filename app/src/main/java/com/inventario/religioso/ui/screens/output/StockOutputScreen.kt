package com.inventario.religioso.ui.screens.output

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inventario.religioso.data.entities.Product
import com.inventario.religioso.ui.theme.*
import com.inventario.religioso.viewmodel.InventarioViewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable

// Represents one line in the multi-product output cart
data class OutputLine(
    val product: Product,
    val quantity: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockOutputScreen(viewModel: InventarioViewModel) {
    val products by viewModel.allProducts.collectAsState()
    val movements by viewModel.allMovements.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uiMessage by viewModel.uiMessage.collectAsState(initial = null)

    // Cart: list of OutputLine items pending confirmation
    var cart by remember { mutableStateOf<List<OutputLine>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }

    LaunchedEffect(uiMessage) {
        uiMessage?.let { snackbarHostState.showSnackbar(it.message) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registrar Salidas") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LavenderSurface, titleContentColor = TextPrimary
                ),
                actions = {
                    if (cart.isNotEmpty()) {
                        BadgedBox(
                            badge = {
                                Badge { Text("${cart.size}") }
                            },
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = "Carrito",
                                tint = PurpleMedium)
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (cart.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showConfirmDialog = true },
                    containerColor = RoseAccent,
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    icon = { Icon(Icons.Filled.Output, contentDescription = null) },
                    text = { Text("Registrar ${cart.size} salida(s)") }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            // ── Cart section ──────────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Productos a retirar",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    FilledTonalButton(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = PurpleMedium.copy(alpha = 0.15f),
                            contentColor = PurpleMedium
                        )
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null,
                            modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Agregar producto")
                    }
                }
            }

            // Empty cart state
            if (cart.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = LavenderSurface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.ShoppingCartCheckout, contentDescription = null,
                                modifier = Modifier.size(56.dp), tint = TextSecondary)
                            Text("Sin productos en el listado",
                                style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text("Presiona \"Agregar producto\" para incluir\nartículos en esta salida.",
                                style = MaterialTheme.typography.bodySmall, color = TextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }
            }

            // Cart items
            items(cart, key = { it.product.id }) { line ->
                CartLineCard(
                    line = line,
                    onRemove = { cart = cart.filter { it.product.id != line.product.id } },
                    onQtyChange = { newQty ->
                        cart = cart.map {
                            if (it.product.id == line.product.id) it.copy(quantity = newQty) else it
                        }
                    }
                )
            }

            // Summary
            if (cart.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = RoseAccent.copy(alpha = 0.1f)
                        )
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Resumen de salida",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tipos de producto:", style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary)
                                Text("${cart.size}", style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total de unidades:", style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary)
                                Text("${cart.sumOf { it.quantity }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoseAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Notes field
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas generales (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurpleMedium,
                            focusedLabelColor = PurpleMedium
                        )
                    )
                }
            }

            // ── Divider ───────────────────────────────────────────────────────
            item {
                HorizontalDivider(
                    color = DividerColor,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Text(
                    "Historial reciente",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary, fontWeight = FontWeight.SemiBold
                )
            }

            // ── Recent outputs ────────────────────────────────────────────────
            val recentOutputs = movements.filter { it.movementType == "SALIDA" }.take(30)
            if (recentOutputs.isEmpty()) {
                item {
                    Text("Sin movimientos registrados aún.",
                        style = MaterialTheme.typography.bodySmall, color = TextSecondary,
                        modifier = Modifier.padding(vertical = 8.dp))
                }
            } else {
                items(recentOutputs, key = { "mov_${it.id}" }) { mov ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CardBackground)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(mov.productName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium, color = TextPrimary)
                                Text("${mov.category} • ${mov.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary)
                                if (mov.notes.isNotBlank()) {
                                    Text(mov.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = RedAlert.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    "-${mov.quantity}",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    color = RedAlert, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(100.dp)) }
        }
    }

    // ── Add product to cart dialog ────────────────────────────────────────────
    if (showAddDialog) {
        AddProductToCartDialog(
            products = products,
            alreadyInCart = cart.map { it.product.id },
            onConfirm = { product, qty ->
                // If product already in cart update qty, else add new line
                val existing = cart.find { it.product.id == product.id }
                cart = if (existing != null) {
                    cart.map {
                        if (it.product.id == product.id)
                            it.copy(quantity = (it.quantity + qty).coerceAtMost(product.quantity))
                        else it
                    }
                } else {
                    cart + OutputLine(product, qty)
                }
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    // ── Confirm all outputs dialog ────────────────────────────────────────────
    if (showConfirmDialog) {
        ConfirmOutputDialog(
            cart = cart,
            onConfirm = {
                scope.launch {
                    var allOk = true
                    cart.forEach { line ->
                        val error = viewModel.registerOutputDirect(
                            productId = line.product.id,
                            quantity = line.quantity,
                            notes = notes
                        )
                        if (error != null) {
                            snackbarHostState.showSnackbar("Error: $error")
                            allOk = false
                        }
                    }
                    if (allOk) {
                        cart = emptyList()
                        notes = ""
                        snackbarHostState.showSnackbar("✓ ${cart.size} salidas registradas correctamente")
                    }
                }
                showConfirmDialog = false
            },
            onDismiss = { showConfirmDialog = false }
        )
    }
}

// ─── Cart line card ────────────────────────────────────────────────────────────
@Composable
private fun CartLineCard(
    line: OutputLine,
    onRemove: () -> Unit,
    onQtyChange: (Int) -> Unit
) {
    val stockColor = when {
        line.quantity > line.product.quantity -> RedAlert
        line.quantity >= line.product.quantity * 0.8f -> OrangeWarning
        else -> GreenSuccess
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    Text(line.product.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("${line.product.category} • ${line.product.size}",
                        style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("Stock disponible: ${line.product.quantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (line.product.quantity < 5) RedAlert else TextSecondary)
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Quitar",
                        tint = RedAlert, modifier = Modifier.size(18.dp))
                }
            }

            // Quantity stepper
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Cantidad:", style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary)

                // Minus button
                FilledIconButton(
                    onClick = { if (line.quantity > 1) onQtyChange(line.quantity - 1) },
                    modifier = Modifier.size(32.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = PurpleMedium.copy(alpha = 0.15f),
                        contentColor = PurpleMedium
                    )
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Menos",
                        modifier = Modifier.size(16.dp))
                }

                // Quantity display
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(stockColor.copy(alpha = 0.12f))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${line.quantity}",
                        style = MaterialTheme.typography.titleMedium,
                        color = stockColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Plus button
                FilledIconButton(
                    onClick = {
                        if (line.quantity < line.product.quantity)
                            onQtyChange(line.quantity + 1)
                    },
                    modifier = Modifier.size(32.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = PurpleMedium.copy(alpha = 0.15f),
                        contentColor = PurpleMedium
                    )
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Más",
                        modifier = Modifier.size(16.dp))
                }

                Spacer(Modifier.weight(1f))

                // Warning if exceeds stock
                if (line.quantity > line.product.quantity) {
                    Icon(Icons.Filled.Warning, contentDescription = null,
                        tint = RedAlert, modifier = Modifier.size(18.dp))
                    Text("Excede stock", fontSize = 11.sp, color = RedAlert)
                }
            }
        }
    }
}

// ─── Add product dialog ────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddProductToCartDialog(
    products: List<Product>,
    alreadyInCart: List<Long>,
    onConfirm: (Product, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var quantity by remember { mutableStateOf("1") }
    var qtyError by remember { mutableStateOf<String?>(null) }
    var searchText by remember { mutableStateOf("") }

    val availableProducts = products
        .filter { it.quantity > 0 }
        .filter {
            searchText.isBlank() ||
                    it.name.contains(searchText, ignoreCase = true) ||
                    it.size.contains(searchText, ignoreCase = true)
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar producto a la salida") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
            ) {
                // Search field
                OutlinedTextField(
                    value = searchText,
                    onValueChange = {
                        searchText = it
                        selectedProduct = null   // reset selection when typing
                        quantity = "1"
                    },
                    label = { Text("Buscar por nombre o tamaño") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = PurpleMedium)
                    },
                    trailingIcon = {
                        if (searchText.isNotBlank()) {
                            IconButton(onClick = { searchText = ""; selectedProduct = null }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurpleMedium,
                        focusedLabelColor = PurpleMedium
                    )
                )

                // Product list
                if (selectedProduct == null) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = LavenderSurface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                    ) {
                        if (availableProducts.isEmpty()) {
                            Box(
                                Modifier.fillMaxWidth().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Sin resultados",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            androidx.compose.foundation.lazy.LazyColumn {
                                items(availableProducts, key = { it.id }) { product ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedProduct = product
                                                quantity = "1"
                                                qtyError = null
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                product.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = TextPrimary
                                            )
                                            Text(
                                                product.size,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = if (product.quantity < 5)
                                                RedAlert.copy(alpha = 0.15f)
                                            else GreenSuccess.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                "${product.quantity}",
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (product.quantity < 5) RedAlert else GreenSuccess
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
                                }
                            }
                        }
                    }
                }

                // Selected product info + quantity
                selectedProduct?.let { p ->
                    // Chip to re-select
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PurpleMedium.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    p.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Text(
                                    "${p.category} • ${p.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            TextButton(onClick = { selectedProduct = null }) {
                                Text("Cambiar", color = PurpleMedium, fontSize = 12.sp)
                            }
                        }
                    }

                    // Quantity stepper
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Cantidad:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        FilledIconButton(
                            onClick = {
                                val q = quantity.toIntOrNull() ?: 1
                                if (q > 1) { quantity = (q - 1).toString(); qtyError = null }
                            },
                            modifier = Modifier.size(36.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = PurpleMedium.copy(alpha = 0.15f),
                                contentColor = PurpleMedium
                            )
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Menos",
                                modifier = Modifier.size(18.dp))
                        }
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = {
                                if (it.all { c -> c.isDigit() } && it.length <= 4) {
                                    quantity = it; qtyError = null
                                }
                            },
                            modifier = Modifier.width(80.dp),
                            singleLine = true,
                            isError = qtyError != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PurpleMedium,
                                focusedLabelColor = PurpleMedium
                            )
                        )
                        FilledIconButton(
                            onClick = {
                                val q = quantity.toIntOrNull() ?: 1
                                if (q < p.quantity) { quantity = (q + 1).toString(); qtyError = null }
                            },
                            modifier = Modifier.size(36.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = PurpleMedium.copy(alpha = 0.15f),
                                contentColor = PurpleMedium
                            )
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Más",
                                modifier = Modifier.size(18.dp))
                        }
                        Text(
                            "/ ${p.quantity}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    qtyError?.let {
                        Text(it, color = RedAlert, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = selectedProduct
                    val qty = quantity.toIntOrNull()
                    when {
                        p == null -> qtyError = "Selecciona un producto de la lista"
                        qty == null || qty <= 0 -> qtyError = "Cantidad inválida"
                        qty > p.quantity -> qtyError = "Máximo disponible: ${p.quantity}"
                        else -> onConfirm(p, qty)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurpleMedium),
                enabled = selectedProduct != null
            ) {
                Text("Agregar al listado")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
// ─── Confirm all outputs dialog ────────────────────────────────────────────────
@Composable
private fun ConfirmOutputDialog(
    cart: List<OutputLine>,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirmar salidas") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Se registrarán las siguientes salidas:",
                    style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                cart.forEach { line ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${line.product.name} (${line.product.size})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "× ${line.quantity}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RedAlert,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                HorizontalDivider(
                    color = DividerColor,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total unidades:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("${cart.sumOf { it.quantity }}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold, color = RedAlert)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = RoseAccent)
            ) {
                Icon(Icons.Filled.Output, contentDescription = null,
                    modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Confirmar todo")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Revisar") }
        }
    )
}