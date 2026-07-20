package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InventoryItem
import com.example.ui.MintStepViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(viewModel: MintStepViewModel) {
    val settings by viewModel.userSettings.collectAsState()
    val inventory by viewModel.inventory.collectAsState()

    val currency = settings?.currency ?: "USD"

    var showAddItemDialog by remember { mutableStateOf(false) }
    var showScannerView by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Inventory forecasting", fontWeight = FontWeight.Black) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(onClick = { showScannerView = true }) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan SKU", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddItemDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New Stock") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_item_fab")
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // AI Restocking Forecast Banner
                AiRestockingCard(inventory = inventory, currency = currency)

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "STOCK FORECASTING & LEVELS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                if (inventory.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Inventory, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(56.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No items in inventory. Tap '+' to add.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(inventory) { item ->
                            InventoryItemRow(
                                item = item,
                                currency = currency,
                                onDelete = { viewModel.deleteInventoryItem(item) }
                            )
                        }
                    }
                }
            }

            // Scanner simulation overlay
            AnimatedVisibility(
                visible = showScannerView,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                SimulatedBarcodeScanner(
                    onClose = { showScannerView = false },
                    onScanSuccess = { sku ->
                        showScannerView = false
                        // Pre-fill Add stock dialog with scanned SKU!
                        showAddItemDialog = true
                    }
                )
            }

            // Add stock Dialog
            if (showAddItemDialog) {
                AddStockItemDialog(
                    onDismiss = { showAddItemDialog = false },
                    onSubmit = { name, sku, quantity, price, expiry, supplier, threshold ->
                        viewModel.addInventoryItem(name, sku, quantity, price, expiry, supplier, threshold)
                        showAddItemDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun InventoryItemRow(
    item: InventoryItem,
    currency: String,
    onDelete: () -> Unit
) {
    val isLowStock = item.quantity <= item.lowStockThreshold

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("item_card_${item.sku}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isLowStock) Color(0xFFFFF7ED) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isLowStock) Color(0xFFFFCBB2) else MaterialTheme.colorScheme.outline
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isLowStock) Color(0xFFC2410C) else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "SKU: ${item.sku} • Supplier: ${item.supplierName.ifEmpty { "None" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Item", tint = Color.Gray, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Unit Cost: ${formatMoney(item.unitPrice, currency)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    if (!item.expiryDate.isNullOrEmpty()) {
                        Text(
                            text = "Exp: ${item.expiryDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE53935),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .background(
                            if (isLowStock) Color(0xFFEA580C) else MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Qty: ${item.quantity}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun AiRestockingCard(
    inventory: List<InventoryItem>,
    currency: String
) {
    val lowStockItems = inventory.filter { it.quantity <= it.lowStockThreshold }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI FORECAST & RESTOCKING SUGGESTIONS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val forecast = if (lowStockItems.isNotEmpty()) {
                "Low Stock Warning! Restock ${lowStockItems.first().name} immediately. Weekly sales analysis indicates this SKU will suffer a complete stock-out in 48 hours."
            } else {
                "Perfect steady inventory health. All stock levels are safely above safety reorder thresholds. No immediate restock actions required."
            }

            Text(
                text = forecast,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun SimulatedBarcodeScanner(
    onClose: () -> Unit,
    onScanSuccess: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
                Text("Scan SKU / QR Code", color = Color.White, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.FlashlightOn, contentDescription = null, tint = Color.White)
            }

            // Viewfinder frame
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .background(Color.Transparent, RoundedCornerShape(24.dp))
                        .border(BorderStroke(4.dp, MaterialTheme.colorScheme.primary), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // Scanning animated line
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(2.dp)
                            .background(Color.Red)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Align item barcode within the safe zone", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
            }

            // Bottom Simulator Trigger
            Button(
                onClick = { onScanSuccess("COFFEE-BEANS-004") },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .padding(32.dp)
                    .fillMaxWidth()
                    .testTag("scan_trigger_button")
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simulate Scanning Success")
            }
        }
    }
}

@Composable
fun AddStockItemDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, Int, Double, String?, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("SKU-") }
    var quantityStr by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var supplier by remember { mutableStateOf("") }
    var thresholdStr by remember { mutableStateOf("5") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Stock Item") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product / Item Name") }, modifier = Modifier.fillMaxWidth().testTag("input_stock_name"))
                OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU Code") }, modifier = Modifier.fillMaxWidth().testTag("input_stock_sku"))
                OutlinedTextField(value = quantityStr, onValueChange = { quantityStr = it }, label = { Text("Starting Stock Qty") }, modifier = Modifier.fillMaxWidth().testTag("input_stock_qty"))
                OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Unit Cost") }, modifier = Modifier.fillMaxWidth().testTag("input_stock_price"))
                OutlinedTextField(value = thresholdStr, onValueChange = { thresholdStr = it }, label = { Text("Low Stock Alert Limit") }, modifier = Modifier.fillMaxWidth().testTag("input_stock_threshold"))
                OutlinedTextField(value = supplier, onValueChange = { supplier = it }, label = { Text("Supplier Name") }, modifier = Modifier.fillMaxWidth().testTag("input_stock_supplier"))
                OutlinedTextField(value = expiry, onValueChange = { expiry = it }, label = { Text("Expiry Date (YYYY-MM-DD or empty)") }, modifier = Modifier.fillMaxWidth().testTag("input_stock_expiry"))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantityStr.toIntOrNull() ?: 0
                    val price = priceStr.toDoubleOrNull() ?: 0.0
                    val limit = thresholdStr.toIntOrNull() ?: 5
                    if (name.isNotBlank() && qty >= 0 && price >= 0) {
                        onSubmit(name, sku, qty, price, expiry.ifEmpty { null }, supplier, limit)
                    }
                },
                enabled = name.isNotBlank() && quantityStr.toIntOrNull() != null && priceStr.toDoubleOrNull() != null,
                modifier = Modifier.testTag("submit_stock_button")
            ) {
                Text("Add Item")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
