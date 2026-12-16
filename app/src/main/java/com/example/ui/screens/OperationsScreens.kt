package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DabaaSeedCatalog
import com.example.model.AppLanguage
import com.example.model.DeliveryOrder
import com.example.model.MenuItem
import com.example.model.Merchant
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import kotlin.math.roundToInt

private enum class MerchantOrderFilter {
    ALL,
    PENDING,
    ACTIVE,
    HISTORY
}

@Composable
fun MerchantDashboardScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    subTab: Int,
    merchants: List<Merchant>,
    menuItems: List<MenuItem>,
    orders: List<DeliveryOrder>,
    onToggleMerchantOpen: (String, Boolean) -> Unit,
    onAdvanceOrderStatus: (String, OrderStatus) -> Unit,
    onAddMenuItem: (String, String, String, String, Double, String) -> Unit,
    onUpdateMenuItem: (String, String, String, String, Double, String, Boolean) -> Unit,
    onToggleMenuItemAvailable: (String, Boolean) -> Unit,
    onDeleteMenuItem: (String) -> Unit
) {
    var selectedOrderMerchantId by rememberSaveable { mutableStateOf<String?>(null) }
    var orderFilter by rememberSaveable { mutableStateOf(MerchantOrderFilter.ALL) }
    var rejectConfirmOrder by remember { mutableStateOf<DeliveryOrder?>(null) }

    var catalogMerchantId by rememberSaveable(merchants) {
        mutableStateOf(merchants.firstOrNull()?.id ?: "")
    }
    var productSearchQuery by rememberSaveable { mutableStateOf("") }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<MenuItem?>(null) }
    var deletingProduct by remember { mutableStateOf<MenuItem?>(null) }

    val activeCatalogMerchant = remember(merchants, catalogMerchantId) {
        merchants.firstOrNull { it.id == catalogMerchantId } ?: merchants.firstOrNull()
    }

    val pendingCount = remember(orders, selectedOrderMerchantId) {
        orders.count {
            (selectedOrderMerchantId == null || it.merchantId == selectedOrderMerchantId) &&
                it.statusEnum() == OrderStatus.PENDING
        }
    }
    val prepCount = remember(orders, selectedOrderMerchantId) {
        orders.count {
            (selectedOrderMerchantId == null || it.merchantId == selectedOrderMerchantId) &&
                it.statusEnum() in listOf(OrderStatus.ACCEPTED, OrderStatus.PREPARING, OrderStatus.READY_FOR_PICKUP)
        }
    }
    val completedSales = remember(orders, selectedOrderMerchantId) {
        orders.filter {
            (selectedOrderMerchantId == null || it.merchantId == selectedOrderMerchantId) &&
                it.statusEnum() == OrderStatus.DELIVERED
        }.sumOf { it.subtotalEgp }
    }

    val filteredOrders = remember(orders, selectedOrderMerchantId, orderFilter) {
        orders.filter { order ->
            val matchesStore = selectedOrderMerchantId == null || order.merchantId == selectedOrderMerchantId
            val st = order.statusEnum()
            val matchesFilter = when (orderFilter) {
                MerchantOrderFilter.ALL -> st != OrderStatus.CANCELLED && st != OrderStatus.DELIVERED
                MerchantOrderFilter.PENDING -> st == OrderStatus.PENDING
                MerchantOrderFilter.ACTIVE -> st in listOf(
                    OrderStatus.ACCEPTED,
                    OrderStatus.PREPARING,
                    OrderStatus.READY_FOR_PICKUP,
                    OrderStatus.PICKED_UP
                )
                MerchantOrderFilter.HISTORY -> st in listOf(OrderStatus.DELIVERED, OrderStatus.CANCELLED)
            }
            matchesStore && matchesFilter
        }.sortedBy { order ->
            when (order.statusEnum()) {
                OrderStatus.PENDING -> 0
                OrderStatus.ACCEPTED -> 1
                OrderStatus.PREPARING -> 2
                OrderStatus.READY_FOR_PICKUP -> 3
                OrderStatus.PICKED_UP -> 4
                OrderStatus.DELIVERED -> 5
                OrderStatus.CANCELLED -> 6
            }
        }
    }

    val storeProducts = remember(menuItems, activeCatalogMerchant, productSearchQuery) {
        val targetId = activeCatalogMerchant?.id ?: ""
        val q = productSearchQuery.trim()
        menuItems.filter { item ->
            item.merchantId == targetId && (
                q.isEmpty() ||
                    item.nameAr.contains(q, ignoreCase = true) ||
                    item.nameEn.contains(q, ignoreCase = true) ||
                    item.nameRu.contains(q, ignoreCase = true)
                )
        }
    }

    if (subTab == 0) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("merchant_orders_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = strings.merchantQueueTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // KPI Summary Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MerchantKpiCard(
                        title = strings.merchantPendingKpi,
                        value = "$pendingCount",
                        icon = Icons.Default.PendingActions,
                        modifier = Modifier.weight(1f)
                    )
                    MerchantKpiCard(
                        title = strings.merchantPrepKpi,
                        value = "$prepCount",
                        icon = Icons.Default.ReceiptLong,
                        modifier = Modifier.weight(1f)
                    )
                    MerchantKpiCard(
                        title = strings.merchantSalesKpi,
                        value = "${completedSales.roundToInt()} ${strings.egp}",
                        icon = Icons.Default.ShoppingBag,
                        modifier = Modifier.weight(1.1f)
                    )
                }
            }

            // Store Filter Chips
            if (merchants.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedOrderMerchantId == null,
                            onClick = { selectedOrderMerchantId = null },
                            label = { Text(strings.allStoresFilter) },
                            modifier = Modifier.testTag("merchant_filter_all")
                        )
                        merchants.forEach { merchant ->
                            FilterChip(
                                selected = selectedOrderMerchantId == merchant.id,
                                onClick = { selectedOrderMerchantId = merchant.id },
                                label = { Text(merchant.localizedName(lang)) },
                                modifier = Modifier.testTag("merchant_filter_${merchant.id}")
                            )
                        }
                    }
                }
            }

            // Order Status Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = orderFilter == MerchantOrderFilter.ALL,
                        onClick = { orderFilter = MerchantOrderFilter.ALL },
                        label = { Text(strings.allCategories) },
                        modifier = Modifier.testTag("merchant_order_filter_all")
                    )
                    FilterChip(
                        selected = orderFilter == MerchantOrderFilter.PENDING,
                        onClick = { orderFilter = MerchantOrderFilter.PENDING },
                        label = { Text("${strings.merchantOrderFilterPending} ($pendingCount)") },
                        modifier = Modifier.testTag("merchant_order_filter_pending")
                    )
                    FilterChip(
                        selected = orderFilter == MerchantOrderFilter.ACTIVE,
                        onClick = { orderFilter = MerchantOrderFilter.ACTIVE },
                        label = { Text(strings.merchantOrderFilterActive) },
                        modifier = Modifier.testTag("merchant_order_filter_active")
                    )
                    FilterChip(
                        selected = orderFilter == MerchantOrderFilter.HISTORY,
                        onClick = { orderFilter = MerchantOrderFilter.HISTORY },
                        label = { Text(strings.merchantOrderFilterHistory) },
                        modifier = Modifier.testTag("merchant_order_filter_history")
                    )
                }
            }

            if (filteredOrders.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = strings.noOrdersYet,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(filteredOrders, key = { it.id }) { order ->
                    MerchantOrderCard(
                        order = order,
                        lang = lang,
                        strings = strings,
                        onAccept = { onAdvanceOrderStatus(order.id, OrderStatus.ACCEPTED) },
                        onReject = { rejectConfirmOrder = order },
                        onStartPrep = { onAdvanceOrderStatus(order.id, OrderStatus.PREPARING) },
                        onMarkReady = { onAdvanceOrderStatus(order.id, OrderStatus.READY_FOR_PICKUP) }
                    )
                }
            }
        }
    } else {
        // Tab 1: Store Status, Products Catalog & Price Editor
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("merchant_catalog_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = strings.merchantTabCatalog,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // Store Selector Chips
            if (merchants.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.activeStoreLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            merchants.forEach { merchant ->
                                val isSelected = activeCatalogMerchant?.id == merchant.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { catalogMerchantId = merchant.id },
                                    label = { Text(merchant.localizedName(lang)) },
                                    modifier = Modifier.testTag("merchant_catalog_store_${merchant.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Selected Store Open / Close Control Card
            activeCatalogMerchant?.let { store ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Storefront,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = store.localizedName(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "${strings.storeOpenToggle} · ${store.prepMinutes} ${strings.mins}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (store.openForOrders) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = store.openForOrders,
                                onCheckedChange = { onToggleMerchantOpen(store.id, it) },
                                modifier = Modifier.testTag("merchant_store_open_switch")
                            )
                        }
                    }
                }
            }

            // Products Section Header + Add Product CTA
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.merchantProductsTitle} (${storeProducts.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { showAddProductDialog = true },
                        enabled = activeCatalogMerchant != null,
                        modifier = Modifier.testTag("merchant_add_product_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.addProductTitle)
                    }
                }
            }

            // Search inside Store Catalog
            item {
                OutlinedTextField(
                    value = productSearchQuery,
                    onValueChange = { productSearchQuery = it },
                    placeholder = { Text(strings.searchInStoreHint) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (productSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { productSearchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = strings.clearFilter)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("merchant_product_search")
                )
            }

            if (storeProducts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = strings.noProductsYetMerchant,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(storeProducts, key = { it.id }) { item ->
                    MerchantProductCard(
                        item = item,
                        lang = lang,
                        strings = strings,
                        onToggleAvailable = { avail -> onToggleMenuItemAvailable(item.id, avail) },
                        onEdit = { editingProduct = item },
                        onDelete = { deletingProduct = item }
                    )
                }
            }
        }
    }

    // Reject Order Confirmation Dialog
    rejectConfirmOrder?.let { order ->
        AlertDialog(
            onDismissRequest = { rejectConfirmOrder = null },
            title = { Text(strings.rejectOrderConfirmTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.rejectOrderConfirmBody)
                    Text(
                        text = "${order.merchantName} · ${order.itemsSummary}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAdvanceOrderStatus(order.id, OrderStatus.CANCELLED)
                        rejectConfirmOrder = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    modifier = Modifier.testTag("confirm_reject_order_button")
                ) {
                    Text(strings.rejectOrder)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectConfirmOrder = null }) {
                    Text(strings.backLabel)
                }
            }
        )
    }

    // Add New Product Dialog
    if (showAddProductDialog && activeCatalogMerchant != null) {
        ProductEditorDialog(
            title = strings.addProductTitle,
            strings = strings,
            initialItem = null,
            onSave = { nameAr, nameEn, nameRu, price, unit, _ ->
                onAddMenuItem(activeCatalogMerchant.id, nameAr, nameEn, nameRu, price, unit)
                showAddProductDialog = false
            },
            onDismiss = { showAddProductDialog = false }
        )
    }

    // Edit Existing Product & Price Dialog
    editingProduct?.let { item ->
        ProductEditorDialog(
            title = strings.editProductTitle,
            strings = strings,
            initialItem = item,
            onSave = { nameAr, nameEn, nameRu, price, unit, available ->
                onUpdateMenuItem(item.id, nameAr, nameEn, nameRu, price, unit, available)
                editingProduct = null
            },
            onDismiss = { editingProduct = null }
        )
    }

    // Delete Product Confirmation Dialog
    deletingProduct?.let { item ->
        AlertDialog(
            onDismissRequest = { deletingProduct = null },
            title = { Text(strings.deleteProductTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.deleteProductConfirm)
                    Text(
                        text = "${item.localizedName(lang)} · ${item.priceEgp.roundToInt()} ${strings.egp}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMenuItem(item.id)
                        deletingProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    modifier = Modifier.testTag("confirm_delete_product_button")
                ) {
                    Text(strings.confirmBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingProduct = null }) {
                    Text(strings.backLabel)
                }
            }
        )
    }
}

@Composable
private fun MerchantOrderCard(
    order: DeliveryOrder,
    lang: AppLanguage,
    strings: DabaaStrings,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onStartPrep: () -> Unit,
    onMarkReady: () -> Unit
) {
    val st = order.statusEnum()
    val isCash = order.paymentEnum() == PaymentMethod.CASH
    val zone = DabaaSeedCatalog.zoneById(order.zoneId)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("merchant_order_card_${order.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.merchantName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(
                    text = strings.orderStatusLabel(st, lang),
                    bgColor = when (st) {
                        OrderStatus.PENDING -> StatusWarningContainer
                        OrderStatus.DELIVERED -> StatusSuccessContainer
                        OrderStatus.CANCELLED -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.primaryContainer
                    },
                    fgColor = when (st) {
                        OrderStatus.PENDING -> StatusWarning
                        OrderStatus.DELIVERED -> StatusSuccess
                        OrderStatus.CANCELLED -> StatusError
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${zone.localizedName(lang)} · ${strings.handoffLabel(order.handoffEnum(), lang)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium)

            if (order.customerNotes.isNotBlank()) {
                Text(
                    text = order.customerNotes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.subtotalLabel}: ${order.subtotalEgp.roundToInt()} ${strings.egp}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                StatusPill(
                    text = if (isCash) strings.paymentLabel + ": " + strings.paymentLabel(PaymentMethod.CASH, lang) else strings.prepaidLabel,
                    bgColor = MaterialTheme.colorScheme.surfaceVariant,
                    fgColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (st in listOf(OrderStatus.PENDING, OrderStatus.ACCEPTED, OrderStatus.PREPARING)) {
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (st) {
                        OrderStatus.PENDING -> {
                            Button(
                                onClick = onAccept,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("accept_order_${order.id}")
                            ) {
                                Text(strings.acceptOrder)
                            }
                            OutlinedButton(
                                onClick = onReject,
                                border = BorderStroke(1.dp, StatusError.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reject_order_${order.id}")
                            ) {
                                Text(strings.rejectOrder)
                            }
                        }
                        OrderStatus.ACCEPTED -> {
                            Button(
                                onClick = onStartPrep,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.startPreparing)
                            }
                            OutlinedButton(
                                onClick = onReject,
                                border = BorderStroke(1.dp, StatusError.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError)
                            ) {
                                Text(strings.rejectOrder)
                            }
                        }
                        OrderStatus.PREPARING -> {
                            Button(
                                onClick = onMarkReady,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(strings.markReady)
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}

@Composable
private fun MerchantProductCard(
    item: MenuItem,
    lang: AppLanguage,
    strings: DabaaStrings,
    onToggleAvailable: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("merchant_product_card_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = item.localizedName(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.unitLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "${item.priceEgp.roundToInt()} ${strings.egp}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Switch(
                        checked = item.available,
                        onCheckedChange = onToggleAvailable,
                        modifier = Modifier.testTag("merchant_product_avail_${item.id}")
                    )
                    Text(
                        text = if (item.available) strings.productAvailableLabel else strings.productOutOfStockLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (item.available) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("merchant_edit_product_${item.id}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.editPriceBtn)
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("merchant_delete_product_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = strings.deleteProductTitle,
                            tint = StatusError
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductEditorDialog(
    title: String,
    strings: DabaaStrings,
    initialItem: MenuItem?,
    onSave: (String, String, String, Double, String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var nameAr by remember(initialItem) { mutableStateOf(initialItem?.nameAr ?: "") }
    var nameEn by remember(initialItem) { mutableStateOf(initialItem?.nameEn ?: "") }
    var nameRu by remember(initialItem) { mutableStateOf(initialItem?.nameRu ?: "") }
    var priceText by remember(initialItem) {
        mutableStateOf(
            if (initialItem != null) initialItem.priceEgp.roundToInt().toString() else ""
        )
    }
    var unitText by remember(initialItem) { mutableStateOf(initialItem?.unitLabel ?: "unit") }
    var available by remember(initialItem) { mutableStateOf(initialItem?.available ?: true) }

    val parsedPrice = priceText.toDoubleOrNull()
    val isValid = nameAr.isNotBlank() && parsedPrice != null && parsedPrice >= 1.0 && unitText.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nameAr,
                    onValueChange = { nameAr = it },
                    label = { Text(strings.productNameAr) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_dialog_name_ar")
                )
                OutlinedTextField(
                    value = nameEn,
                    onValueChange = { nameEn = it },
                    label = { Text(strings.productNameEn) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_dialog_name_en")
                )
                OutlinedTextField(
                    value = nameRu,
                    onValueChange = { nameRu = it },
                    label = { Text(strings.productNameRu) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_dialog_name_ru")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text(strings.productPriceEgp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_dialog_price")
                    )
                    OutlinedTextField(
                        value = unitText,
                        onValueChange = { unitText = it },
                        label = { Text(strings.productUnit) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_dialog_unit")
                    )
                }

                // Quick Price Adjustment Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-10, -5, 5, 10, 25).forEach { delta ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                val current = priceText.toDoubleOrNull() ?: 0.0
                                val next = (current + delta).coerceAtLeast(1.0)
                                priceText = next.roundToInt().toString()
                            },
                            label = { Text(if (delta > 0) "+$delta ${strings.egp}" else "$delta ${strings.egp}") }
                        )
                    }
                }

                if (initialItem != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.productAvailableLabel, style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = available,
                            onCheckedChange = { available = it }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = parsedPrice ?: return@Button
                    onSave(nameAr, nameEn, nameRu, price, unitText, available)
                },
                enabled = isValid,
                modifier = Modifier.testTag("product_dialog_save_button")
            ) {
                Text(strings.saveProduct)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.backLabel)
            }
        }
    )
}

@Composable
private fun MerchantKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
