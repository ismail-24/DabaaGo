package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DabaaSeedCatalog
import com.example.model.AppLanguage
import com.example.model.BatchRunStatus
import com.example.model.CartItem
import com.example.model.FathallaBatchRun
import com.example.model.HandoffMode
import com.example.model.Merchant
import com.example.model.MerchantCategory
import com.example.model.PaymentMethod
import com.example.ui.i18n.DabaaStrings
import kotlin.math.roundToInt

@Composable
fun CartScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    selectedZoneId: String,
    cartMerchant: Merchant?,
    cartItems: List<CartItem>,
    batchRuns: List<FathallaBatchRun>,
    selectedBatchRun: FathallaBatchRun?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onZoneChange: (String) -> Unit,
    onSelectBatchRun: (FathallaBatchRun) -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onClearCart: () -> Unit,
    onPlaceOrder: (HandoffMode, PaymentMethod, String) -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("cart_screen")
    ) {
        // Top Header Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("cart_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backLabel
                        )
                    }
                    Column {
                        Text(
                            text = strings.cartScreenTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (cartMerchant != null && cartItems.isNotEmpty()) {
                            Text(
                                text = cartMerchant.localizedName(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (cartItems.isNotEmpty()) {
                    TextButton(
                        onClick = onClearCart,
                        modifier = Modifier.testTag("cart_clear_button")
                    ) {
                        Text(strings.clearCart, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        if (cartMerchant == null || cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(20.dp).size(48.dp)
                        )
                    }
                    Text(
                        text = strings.cartEmptyTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.cartEmptyHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("cart_browse_stores_button")
                    ) {
                        Text(strings.browseStoresBtn)
                    }
                }
            }
            return
        }

        val isFathalla = cartMerchant.categoryEnum() == MerchantCategory.FATHALLA_BATCH
        val activeZone = remember(selectedZoneId) { DabaaSeedCatalog.zoneById(selectedZoneId) }
        val openBatchRuns = remember(batchRuns) {
            batchRuns.filter { it.statusEnum() == BatchRunStatus.OPEN && it.remainingSlots() > 0L }
        }
        val effectiveBatchRun = selectedBatchRun ?: openBatchRuns.firstOrNull()

        var handoffMode by remember(cartMerchant.id, isFathalla, selectedZoneId) {
            mutableStateOf(
                if (isFathalla) HandoffMode.FATHALLA_BATCH else activeZone.defaultHandoffMode
            )
        }
        var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH) }
        var notes by remember { mutableStateOf("") }

        val subtotal = cartItems.sumOf { it.menuItem.priceEgp * it.quantity }
        val deliveryFee = if (isFathalla) (effectiveBatchRun?.deliveryFeePerOrderEgp ?: 55.0) else activeZone.deliveryFeeEgp
        val serviceFee = if (isFathalla) (subtotal * 0.05).coerceAtLeast(10.0) else 5.0
        val total = subtotal + deliveryFee + serviceFee
        val totalQty = cartItems.sumOf { it.quantity }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Store Summary Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isFathalla) Icons.Default.LocalShipping else Icons.Default.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cartMerchant.localizedName(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${strings.categoryLabel(cartMerchant.categoryEnum(), lang)} · ${cartMerchant.prepMinutes} ${strings.mins}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "$totalQty ${strings.itemsLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Selected Items Header
                item {
                    Text(
                        text = strings.cartItemsSection,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Cart Items List
                items(cartItems, key = { it.menuItem.id }) { ci ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cart_item_${ci.menuItem.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = ci.menuItem.localizedName(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${ci.menuItem.priceEgp.roundToInt()} ${strings.egp} · ${ci.menuItem.unitLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${(ci.menuItem.priceEgp * ci.quantity).roundToInt()} ${strings.egp}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onUpdateCartQty(ci.menuItem.id, -1) },
                                    modifier = Modifier.testTag("cart_dec_${ci.menuItem.id}")
                                ) {
                                    Icon(
                                        imageVector = if (ci.quantity == 1) Icons.Default.DeleteOutline else Icons.Default.Remove,
                                        contentDescription = if (ci.quantity == 1) strings.removeItemDesc else "Decrease",
                                        tint = if (ci.quantity == 1) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "${ci.quantity}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { onUpdateCartQty(ci.menuItem.id, 1) },
                                    modifier = Modifier.testTag("cart_inc_${ci.menuItem.id}")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase")
                                }
                            }
                        }
                    }
                }

                // Delivery Options in El Dabaa & Sidi Abdel Rahman
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = strings.deliveryOptionsSection,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (isFathalla) {
                                Text(
                                    text = strings.fathallaOriginNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Choose El Dabaa Drop-off Zone for Fathalla Batch
                                Text(
                                    text = strings.dropOffZoneLabel,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DabaaSeedCatalog.zones
                                        .filter { it.id != "sidi_abdel_rahman" }
                                        .forEach { zone ->
                                            FilterChip(
                                                selected = zone.id == selectedZoneId,
                                                onClick = { onZoneChange(zone.id) },
                                                label = { Text(zone.localizedName(lang)) }
                                            )
                                        }
                                }

                                if (openBatchRuns.isNotEmpty()) {
                                    Text(
                                        text = strings.selectBatchRunLabel,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        openBatchRuns.forEach { run ->
                                            val selected = effectiveBatchRun?.id == run.id
                                            Surface(
                                                modifier = Modifier
                                                    .clickable { onSelectBatchRun(run) }
                                                    .testTag("cart_batch_${run.id}"),
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                                border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Schedule,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = "${run.departureWindow} (${run.remainingSlots()} ${strings.slotsLeftSuffix})",
                                                        style = MaterialTheme.typography.labelMedium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                // Select any delivery zone across El Dabaa & Sidi Abdel Rahman
                                Text(
                                    text = strings.selectZone,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DabaaSeedCatalog.zones.forEach { zone ->
                                        FilterChip(
                                            selected = zone.id == selectedZoneId,
                                            onClick = { onZoneChange(zone.id) },
                                            label = {
                                                Text("${zone.localizedName(lang)} · ${zone.deliveryFeeEgp.roundToInt()} ${strings.egp}")
                                            },
                                            modifier = Modifier.testTag("cart_zone_${zone.id}")
                                        )
                                    }
                                }
                                Text(
                                    text = "${activeZone.distanceLabel} · ${activeZone.localizedAccessNote(lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = strings.handoffLabel,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(HandoffMode.DOORSTEP, HandoffMode.GATE_HANDOFF).forEach { mode ->
                                        FilterChip(
                                            selected = handoffMode == mode,
                                            onClick = { handoffMode = mode },
                                            label = { Text(strings.handoffLabel(mode, lang)) },
                                            modifier = Modifier.testTag("cart_handoff_${mode.name.lowercase()}")
                                        )
                                    }
                                }
                            }

                            HorizontalDivider()

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.paymentLabel,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PaymentMethod.entries.forEach { method ->
                                    FilterChip(
                                        selected = paymentMethod == method,
                                        onClick = { paymentMethod = method },
                                        label = { Text(strings.paymentLabel(method, lang)) },
                                        modifier = Modifier.testTag("cart_pay_${method.name.lowercase()}")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                placeholder = { Text(strings.notesPlaceholder) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cart_notes_input"),
                                maxLines = 2,
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }
                }

                // Cost Breakdown Summary Card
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
                            Text(
                                text = strings.costSummarySection,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            SummaryRow(strings.subtotalLabel, "${subtotal.roundToInt()} ${strings.egp}")
                            SummaryRow(strings.deliveryFeeLabel, "${deliveryFee.roundToInt()} ${strings.egp}")
                            SummaryRow(strings.serviceFeeLabel, "${serviceFee.roundToInt()} ${strings.egp}")
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.totalLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${total.roundToInt()} ${strings.egp}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Sticky Confirm Order CTA Bar
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = {
                        val finalNotes = if (isFathalla) {
                            val dropZone = activeZone.localizedName(lang)
                            if (notes.isBlank()) dropZone else "$dropZone — $notes"
                        } else notes
                        onPlaceOrder(handoffMode, paymentMethod, finalNotes)
                    },
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(54.dp)
                        .testTag("confirm_order_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "${strings.placeOrder} · ${total.roundToInt()} ${strings.egp}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
