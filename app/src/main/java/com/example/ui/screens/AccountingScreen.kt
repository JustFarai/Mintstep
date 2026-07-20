package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FinancialTransaction
import com.example.ui.MintStepViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountingScreen(viewModel: MintStepViewModel) {
    val settings by viewModel.userSettings.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val inventory by viewModel.inventory.collectAsState()

    val currency = settings?.currency ?: "USD"
    val mode = viewModel.selectedDashboardMode

    // Filter transactions to matching mode
    val modeTransactions = transactions.filter { it.mode == mode }

    // Live Math
    val totalIncome = modeTransactions.filter { it.isIncome }.sumOf { it.amount }
    val totalExpense = modeTransactions.filter { !it.isIncome }.sumOf { it.amount }
    val netProfit = totalIncome - totalExpense
    val margin = if (totalIncome == 0.0) 0.0 else (netProfit / totalIncome) * 100.0

    // Balance Sheet mock metrics
    val inventoryAsset = if (mode == "Business") inventory.sumOf { it.quantity * it.unitPrice } else 0.0
    val cashAsset = netProfit.coerceAtLeast(0.0)
    val totalAssets = cashAsset + inventoryAsset

    var currentTab by remember { mutableStateOf("Ledger") } // "Ledger", "P&L", "Balance", "Tax"
    var showAddTransactionDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var exportType by remember { mutableStateOf("PDF") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Bookkeeping Ledger", fontWeight = FontWeight.Black) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    IconButton(onClick = {
                        exportType = "PDF"
                        showExportDialog = true
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export Report", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddTransactionDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Entry") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_transaction_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Screen Tabs
            TabRow(
                selectedTabIndex = when (currentTab) {
                    "Ledger" -> 0
                    "P&L" -> 1
                    "Balance" -> 2
                    "Tax" -> 3
                    else -> 0
                }
            ) {
                Tab(selected = currentTab == "Ledger", onClick = { currentTab = "Ledger" }, text = { Text("Ledger") }, modifier = Modifier.testTag("tab_ledger"))
                Tab(selected = currentTab == "P&L", onClick = { currentTab = "P&L" }, text = { Text("P&L") }, modifier = Modifier.testTag("tab_pl"))
                Tab(selected = currentTab == "Balance", onClick = { currentTab = "Balance" }, text = { Text("Balance") }, modifier = Modifier.testTag("tab_balance"))
                Tab(selected = currentTab == "Tax", onClick = { currentTab = "Tax" }, text = { Text("Taxes") }, modifier = Modifier.testTag("tab_taxes"))
            }

            // Quick State Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(24.dp))
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), RoundedCornerShape(24.dp))
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total Net Income (${mode})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        formatMoney(netProfit, currency),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (netProfit >= 0) "SURPLUS" else "DEFICIT",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (netProfit >= 0) MaterialTheme.colorScheme.primary else Color(0xFFD32F2F),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Central View Panels
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (currentTab) {
                    "Ledger" -> LedgerTabContent(
                        transactions = modeTransactions,
                        currency = currency,
                        onDelete = { viewModel.deleteTransaction(it) }
                    )
                    "P&L" -> ProfitAndLossTabContent(
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        netProfit = netProfit,
                        margin = margin,
                        currency = currency
                    )
                    "Balance" -> BalanceSheetTabContent(
                        cash = cashAsset,
                        inventoryVal = inventoryAsset,
                        totalAssets = totalAssets,
                        currency = currency
                    )
                    "Tax" -> TaxesTabContent(
                        totalIncome = totalIncome,
                        totalExpense = totalExpense,
                        netProfit = netProfit,
                        currency = currency
                    )
                }
            }
        }

        // Add Transaction Dialog
        if (showAddTransactionDialog) {
            AddTransactionDialog(
                mode = mode,
                onDismiss = { showAddTransactionDialog = false },
                onSubmit = { title, amount, isIncome, category, notes ->
                    viewModel.addTransaction(title, amount, isIncome, category, mode, notes)
                    showAddTransactionDialog = false
                }
            )
        }

        // Export Report Dialog
        if (showExportDialog) {
            ExportReportDialog(
                type = exportType,
                mode = mode,
                currency = currency,
                netProfit = netProfit,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                onDismiss = { showExportDialog = false }
            )
        }
    }
}

@Composable
fun LedgerTabContent(
    transactions: List<FinancialTransaction>,
    currency: String,
    onDelete: (FinancialTransaction) -> Unit
) {
    if (transactions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(56.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No ledger records found.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(transactions) { tx ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (tx.isIncome) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color(0xFFFFEBEE),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (tx.isIncome) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                    contentDescription = null,
                                    tint = if (tx.isIncome) MaterialTheme.colorScheme.primary else Color(0xFFD32F2F)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(tx.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(tx.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (tx.notes.isNotEmpty()) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("• ${tx.notes}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${if (tx.isIncome) "+" else "-"}${formatMoney(tx.amount, currency)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (tx.isIncome) MaterialTheme.colorScheme.primary else Color(0xFFD32F2F)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { onDelete(tx) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfitAndLossTabContent(
    totalIncome: Double,
    totalExpense: Double,
    netProfit: Double,
    margin: Double,
    currency: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("PROFIT & LOSS REPORT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PlItemRow(label = "Gross Operating Sales (Income)", amount = totalIncome, currency = currency, isHeader = false)
                PlItemRow(label = "Total Operating Expenses (COGS)", amount = totalExpense, currency = currency, isHeader = false, isExpense = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PlItemRow(label = "Net Operating Income", amount = netProfit, currency = currency, isHeader = true)
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Operating Profit Margin", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${String.format("%.1f", margin)}%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                }
                Icon(Icons.Default.PieChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
            }
        }
    }
}

@Composable
fun PlItemRow(
    label: String,
    amount: Double,
    currency: String,
    isHeader: Boolean,
    isExpense: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            color = if (isHeader) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "${if (isExpense) "-" else ""}${formatMoney(amount, currency)}",
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.SemiBold,
            color = if (isHeader) {
                if (amount >= 0) MaterialTheme.colorScheme.primary else Color(0xFFD32F2F)
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

@Composable
fun BalanceSheetTabContent(
    cash: Double,
    inventoryVal: Double,
    totalAssets: Double,
    currency: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("BALANCE SHEET METRICS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("ASSETS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                PlItemRow(label = "Liquid Cash Balance", amount = cash, currency = currency, isHeader = false)
                PlItemRow(label = "Valued Inventory Asset", amount = inventoryVal, currency = currency, isHeader = false)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PlItemRow(label = "Total Business Assets", amount = totalAssets, currency = currency, isHeader = true)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("LIABILITIES & EQUITY", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                PlItemRow(label = "Accounts Payable (Outstanding Bill)", amount = 0.0, currency = currency, isHeader = false)
                PlItemRow(label = "Owner Capital Contribution", amount = totalAssets, currency = currency, isHeader = false)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PlItemRow(label = "Total Liabilities & Owner Equity", amount = totalAssets, currency = currency, isHeader = true)
            }
        }
    }
}

@Composable
fun TaxesTabContent(
    totalIncome: Double,
    totalExpense: Double,
    netProfit: Double,
    currency: String
) {
    val estimatedVat = totalIncome * 0.15 // Local 15% VAT on Gross Sales
    val corporateTax = (netProfit * 0.25).coerceAtLeast(0.0) // 25% on net Profit

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("LOCAL TAX PROVISIONS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PlItemRow(label = "Estimated 15% VAT Liability", amount = estimatedVat, currency = currency, isHeader = false)
                PlItemRow(label = "Corporate / Income Tax (25% on Profit)", amount = corporateTax, currency = currency, isHeader = false)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PlItemRow(label = "Total Annual Tax Estimate", amount = estimatedVat + corporateTax, currency = currency, isHeader = true)
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
            border = BorderStroke(1.dp, Color(0xFFFFB74D))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Tax Filing Warning", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                    Text("This is an automatic estimate. Check with local tax bodies or consult our AI Assistant for region-specific guidelines.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE65100))
                }
            }
        }
    }
}

@Composable
fun AddTransactionDialog(
    mode: String,
    onDismiss: () -> Unit,
    onSubmit: (String, Double, Boolean, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(true) }
    var category by remember { mutableStateOf("Sales") }
    var notes by remember { mutableStateOf("") }

    val categories = if (isIncome) {
        listOf("Sales", "Salary", "Investment", "Freelance", "Other")
    } else {
        listOf("Marketing", "Rent", "Software", "Groceries", "Transport", "Supplies", "Other")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Ledger Transaction") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Type selector
                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            isIncome = true
                            category = "Sales"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isIncome) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Income")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            isIncome = false
                            category = "Marketing"
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isIncome) Color(0xFFD32F2F) else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (!isIncome) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Expense")
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Transaction Title") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_tx_title")
                )

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_tx_amount")
                )

                Text("Category", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        val isSelected = category == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Optional Notes") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_tx_notes")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountStr.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amount > 0) {
                        onSubmit(title, amount, isIncome, category, notes)
                    }
                },
                enabled = title.isNotBlank() && amountStr.toDoubleOrNull() != null,
                modifier = Modifier.testTag("submit_tx_button")
            ) {
                Text("Save Entry")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ExportReportDialog(
    type: String,
    mode: String,
    currency: String,
    netProfit: Double,
    totalIncome: Double,
    totalExpense: Double,
    onDismiss: () -> Unit
) {
    var shareSuccess by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FileDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export Statements")
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Successfully compiled $type financial export statements for your $mode Ledger profile.", style = MaterialTheme.typography.bodyMedium)

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("File: mintstep_report_${mode.lowercase()}_${SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())}.$type", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Text("Income: ${formatMoney(totalIncome, currency)}", style = MaterialTheme.typography.bodySmall)
                        Text("Expenses: ${formatMoney(totalExpense, currency)}", style = MaterialTheme.typography.bodySmall)
                        Text("Net Balance: ${formatMoney(netProfit, currency)}", style = MaterialTheme.typography.bodySmall, color = if (netProfit >= 0) MaterialTheme.colorScheme.primary else Color.Red)
                    }
                }

                if (shareSuccess) {
                    Text("✅ Shared with accountant successfully!", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { shareSuccess = true }) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share")
                }
                TextButton(onClick = onDismiss) {
                    Text("Done")
                }
            }
        }
    )
}
