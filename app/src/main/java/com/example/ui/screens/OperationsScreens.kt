package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.model.AppLanguage
import com.example.model.DeliveryOrder
import com.example.model.Merchant
import com.example.model.OrderStatus
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.StatusSuccess
import kotlin.math.roundToInt

@Composable
fun MerchantDashboardScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    subTab: Int,
    merchants: List<Merchant>,
    orders: List<DeliveryOrder>,
    onToggleMerchantOpen: (String, Boolean) -> Unit,
    onAdvanceOrderStatus: (String, OrderStatus) -> Unit,
    onAddMenuItem: (String, String, String, String, Double, String) -> Unit
) {
    var selectedMerchantId by remember(merchants) {
        mutableStateOf<String?>(null)
    }
    var targetCatalogMerchantId by remember(merchants) {
        mutableStateOf(merchants.firstOrNull()?.id ?: "")
    }
    var newNameAr by remember { mutableStateOf("") }
    var newNameEn by remember { mutableStateOf("") }
    var newNameRu by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("") }
    var newUnit by remember { mutableStateOf("unit") }

    val activeOrders = remember(orders, selectedMerchantId) {
        orders.filter { order ->
            val inActiveStage = order.statusEnum() in listOf(
                OrderStatus.PENDING,
                OrderStatus.ACCEPTED,
                OrderStatus.PREPARING,
                OrderStatus.READY_FOR_PICKUP
            )
            val matchesStore = selectedMerchantId == null || order.merchantId == selectedMerchantId
            inActiveStage && matchesStore
        }
    }

    if (subTab == 0) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(strings.merchantQueueTitle, style = MaterialTheme.typography.headlineSmall)
            }

            if (merchants.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedMerchantId == null,
                            onClick = { selectedMerchantId = null },
                            label = { Text(strings.allStoresFilter) },
                            modifier = Modifier.testTag("merchant_filter_all")
                        )
                        merchants.forEach { merchant ->
                            FilterChip(
                                selected = selectedMerchantId == merchant.id,
                                onClick = { selectedMerchantId = merchant.id },
                                label = { Text(merchant.localizedName(lang)) },
                                modifier = Modifier.testTag("merchant_filter_${merchant.id}")
                            )
                        }
                    }
                }
            }

            if (activeOrders.isEmpty()) {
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
                items(activeOrders, key = { it.id }) { order ->
                    val st = order.statusEnum()
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(order.merchantName, style = MaterialTheme.typography.titleMedium)
                                StatusPill(
                                    text = strings.orderStatusLabel(st, lang),
                                    bgColor = MaterialTheme.colorScheme.primaryContainer,
                                    fgColor = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${strings.subtotalLabel}: ${order.subtotalEgp.roundToInt()} ${strings.egp} · ${order.zoneName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                when (st) {
                                    OrderStatus.PENDING -> {
                                        Button(
                                            onClick = { onAdvanceOrderStatus(order.id, OrderStatus.ACCEPTED) },
                                            modifier = Modifier.testTag("accept_order_${order.id}")
                                        ) {
                                            Text(strings.acceptOrder)
                                        }
                                        OutlinedButton(
                                            onClick = { onAdvanceOrderStatus(order.id, OrderStatus.CANCELLED) }
                                        ) {
                                            Text(strings.cancelOrder)
                                        }
                                    }
                                    OrderStatus.ACCEPTED -> {
                                        Button(onClick = { onAdvanceOrderStatus(order.id, OrderStatus.PREPARING) }) {
                                            Text(strings.startPreparing)
                                        }
                                    }
                                    OrderStatus.PREPARING -> {
                                        Button(onClick = { onAdvanceOrderStatus(order.id, OrderStatus.READY_FOR_PICKUP) }) {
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
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(strings.merchantTabCatalog, style = MaterialTheme.typography.headlineSmall)
            }

            items(merchants, key = { it.id }) { merchant ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(merchant.localizedName(lang), style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${if (merchant.openForOrders) strings.openLabel else strings.closedLabel} · ${merchant.prepMinutes} ${strings.mins}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (merchant.openForOrders) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = merchant.openForOrders,
                            onCheckedChange = { onToggleMerchantOpen(merchant.id, it) }
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(strings.addProductTitle, style = MaterialTheme.typography.titleMedium)
                        }

                        if (merchants.isNotEmpty()) {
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
                                    val activeId = targetCatalogMerchantId.ifBlank { merchants.first().id }
                                    FilterChip(
                                        selected = activeId == merchant.id,
                                        onClick = { targetCatalogMerchantId = merchant.id },
                                        label = { Text(merchant.localizedName(lang)) }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = newNameAr,
                            onValueChange = { newNameAr = it },
                            label = { Text(strings.productNameAr) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newNameEn,
                            onValueChange = { newNameEn = it },
                            label = { Text(strings.productNameEn) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newNameRu,
                            onValueChange = { newNameRu = it },
                            label = { Text(strings.productNameRu) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newPrice,
                                onValueChange = { newPrice = it },
                                label = { Text(strings.productPriceEgp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newUnit,
                                onValueChange = { newUnit = it },
                                label = { Text(strings.productUnit) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = {
                                val parsedPrice = newPrice.toDoubleOrNull()
                                val targetMerchant = targetCatalogMerchantId.ifBlank { merchants.firstOrNull()?.id ?: "" }
                                if (newNameAr.isNotBlank() && parsedPrice != null && parsedPrice >= 1.0 && targetMerchant.isNotBlank()) {
                                    onAddMenuItem(targetMerchant, newNameAr, newNameEn, newNameRu, parsedPrice, newUnit)
                                    newNameAr = ""
                                    newNameEn = ""
                                    newNameRu = ""
                                    newPrice = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("merchant_save_product_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text(strings.saveProduct)
                        }
                    }
                }
            }
        }
    }
}
