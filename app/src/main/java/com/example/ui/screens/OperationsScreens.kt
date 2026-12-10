package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.BatchRunStatus
import com.example.model.DeliveryOrder
import com.example.model.FathallaBatchRun
import com.example.model.FinanceModelConfig
import com.example.model.Merchant
import com.example.model.OrderStatus
import com.example.model.OwnershipType
import com.example.model.PaymentMethod
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun MerchantDashboardScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    merchants: List<Merchant>,
    orders: List<DeliveryOrder>,
    onToggleMerchantOpen: (String, Boolean) -> Unit,
    onToggleMerchantApproval: (String, Boolean) -> Unit,
    onAdvanceOrderStatus: (String, OrderStatus) -> Unit,
    onAddMenuItem: (String, String, String, String, Double, String) -> Unit
) {
    var selectedMerchantId by remember(merchants) {
        mutableStateOf(merchants.firstOrNull()?.id ?: "")
    }
    var newNameAr by remember { mutableStateOf("") }
    var newNameEn by remember { mutableStateOf("") }
    var newNameRu by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("") }
    var newUnit by remember { mutableStateOf("unit") }

    val activeOrders = remember(orders) {
        orders.filter {
            it.statusEnum() in listOf(
                OrderStatus.PENDING,
                OrderStatus.ACCEPTED,
                OrderStatus.PREPARING,
                OrderStatus.READY_FOR_PICKUP
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(strings.merchantQueueTitle, style = MaterialTheme.typography.headlineSmall)
        }

        if (activeOrders.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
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

        // Store Availability & Governance Controls
        items(merchants, key = { it.id }) { merchant ->
            val isPendingApproval = merchant.ownershipEnum() == OwnershipType.REQUIRES_APPROVAL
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(merchant.localizedName(lang), style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${(merchant.commissionRate * 100).roundToInt()}% · ${merchant.prepMinutes} ${strings.mins}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = merchant.openForOrders,
                            onCheckedChange = { onToggleMerchantOpen(merchant.id, it) }
                        )
                    }
                    if (merchant.id == "m_atom_garden_pilot" || isPendingApproval) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = if (isPendingApproval) StatusWarning else StatusSuccess
                                )
                                Text(strings.approvalToggleLabel, style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = !isPendingApproval,
                                onCheckedChange = { onToggleMerchantApproval(merchant.id, it) }
                            )
                        }
                    }
                }
            }
        }

        // Quick Add Trilingual Product Card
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
                    Text(strings.addProductTitle, style = MaterialTheme.typography.titleMedium)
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
                            val targetMerchant = selectedMerchantId.ifBlank { merchants.firstOrNull()?.id ?: "" }
                            if (newNameAr.isNotBlank() && parsedPrice != null && parsedPrice >= 1.0 && targetMerchant.isNotBlank()) {
                                onAddMenuItem(targetMerchant, newNameAr, newNameEn, newNameRu, parsedPrice, newUnit)
                                newNameAr = ""
                                newNameEn = ""
                                newNameRu = ""
                                newPrice = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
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

@Composable
fun DriverDashboardScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    orders: List<DeliveryOrder>,
    onAdvanceOrderStatus: (String, OrderStatus) -> Unit
) {
    val deliveredOrders = remember(orders) { orders.filter { it.statusEnum() == OrderStatus.DELIVERED } }
    val driverEarnings = remember(deliveredOrders) { deliveredOrders.sumOf { it.driverPayoutEgp } }
    val cashToSettle = remember(deliveredOrders) {
        deliveredOrders.filter { it.paymentEnum() == PaymentMethod.CASH }.sumOf { it.totalCustomerEgp }
    }
    val driverQueue = remember(orders) {
        orders.filter { it.statusEnum() in listOf(OrderStatus.READY_FOR_PICKUP, OrderStatus.PICKED_UP) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.driverHeader, style = MaterialTheme.typography.headlineSmall)
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    title = strings.driverEarningsLabel,
                    value = "${driverEarnings.roundToInt()} ${strings.egp}",
                    icon = Icons.Default.DirectionsBike,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = strings.driverCashOnHandLabel,
                    value = "${cashToSettle.roundToInt()} ${strings.egp}",
                    icon = Icons.Default.AttachMoney,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${strings.driverTripsCompleted}: ${deliveredOrders.size}",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (driverQueue.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(strings.noOrdersYet, modifier = Modifier.padding(16.dp))
                }
            }
        } else {
            items(driverQueue, key = { it.id }) { order ->
                val st = order.statusEnum()
                val isCash = order.paymentEnum() == PaymentMethod.CASH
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
                                text = if (isCash) "${strings.collectCashLabel}: ${order.totalCustomerEgp.roundToInt()}" else strings.prepaidLabel,
                                bgColor = if (isCash) StatusWarningContainer else StatusSuccessContainer,
                                fgColor = if (isCash) StatusWarning else StatusSuccess
                            )
                        }
                        Text("${order.zoneName} · ${strings.handoffLabel(order.handoffEnum(), lang)}", style = MaterialTheme.typography.bodySmall)
                        Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium)
                        if (order.customerNotes.isNotBlank()) {
                            Text(order.customerNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${strings.payoutLabel}: ${order.driverPayoutEgp.roundToInt()} ${strings.egp}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            if (st == OrderStatus.READY_FOR_PICKUP) {
                                Button(onClick = { onAdvanceOrderStatus(order.id, OrderStatus.PICKED_UP) }) {
                                    Text(strings.claimPickup)
                                }
                            } else if (st == OrderStatus.PICKED_UP) {
                                Button(
                                    onClick = { onAdvanceOrderStatus(order.id, OrderStatus.DELIVERED) },
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess)
                                ) {
                                    Text(strings.markDelivered)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminFinanceScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    orders: List<DeliveryOrder>,
    batchRuns: List<FathallaBatchRun>,
    financeConfig: FinanceModelConfig,
    onUpdateBatchStatus: (String, BatchRunStatus) -> Unit,
    onSaveFinanceConfig: (String, Double, Double, Double, Double, Double, Double, Double) -> Unit
) {
    val activeOrders = remember(orders) { orders.filter { it.statusEnum() != OrderStatus.CANCELLED } }
    val gmv = remember(activeOrders) { activeOrders.sumOf { it.totalCustomerEgp } }
    val platformRev = remember(activeOrders) { activeOrders.sumOf { it.platformRevenueEgp() } }
    val actualContribution = remember(activeOrders) { activeOrders.sumOf { it.estimatedContributionEgp() } }

    // Interactive Simulator State initialized from Firestore config
    var aov by remember(financeConfig.avgOrderValueEgp) { mutableDoubleStateOf(financeConfig.avgOrderValueEgp) }
    var commPct by remember(financeConfig.commissionRate) { mutableDoubleStateOf(financeConfig.commissionRate * 100.0) }
    var deliveryFee by remember(financeConfig.deliveryFeeEgp) { mutableDoubleStateOf(financeConfig.deliveryFeeEgp) }
    var driverPay by remember(financeConfig.driverPayoutEgp) { mutableDoubleStateOf(financeConfig.driverPayoutEgp) }
    var fixedCost by remember(financeConfig.fixedMonthlyCostEgp) { mutableDoubleStateOf(financeConfig.fixedMonthlyCostEgp) }

    val simRevPerOrder = (aov * (commPct / 100.0)) + deliveryFee + financeConfig.serviceFeeEgp
    val simDirectCost = driverPay + financeConfig.variableOverheadEgp
    val simContrib = simRevPerOrder - simDirectCost
    val simBreakEven = if (simContrib <= 0.0) 9999 else ceil(fixedCost / simContrib).toInt()
    val breakEvenRatio = (activeOrders.size.toFloat() / simBreakEven.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(strings.adminLiveKpis, style = MaterialTheme.typography.headlineSmall)
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(strings.gmvLabel, "${gmv.roundToInt()} ${strings.egp}", Icons.Default.AttachMoney, Modifier.weight(1f))
                KpiCard(strings.platformRevLabel, "${platformRev.roundToInt()} ${strings.egp}", Icons.Default.LocalShipping, Modifier.weight(1f))
            }
        }
        item {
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
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.contributionLabel, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${actualContribution.roundToInt()} ${strings.egp}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (actualContribution >= 0) StatusSuccess else StatusError,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        "${strings.breakEvenProgress}: ${activeOrders.size} / $simBreakEven",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { breakEvenRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        // Interactive Unit Economics Simulator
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
                    Text(strings.unitEconSimulator, style = MaterialTheme.typography.titleLarge)

                    SliderField("${strings.aovLabel}: ${aov.roundToInt()} ${strings.egp}", aov.toFloat(), 100f..800f) {
                        aov = it.toDouble()
                    }
                    SliderField("${strings.commissionLabel}: ${commPct.roundToInt()}%", commPct.toFloat(), 0f..25f) {
                        commPct = it.toDouble()
                    }
                    SliderField("${strings.deliveryFeeLabel}: ${deliveryFee.roundToInt()} ${strings.egp}", deliveryFee.toFloat(), 15f..80f) {
                        deliveryFee = it.toDouble()
                    }
                    SliderField("${strings.driverPayInputLabel}: ${driverPay.roundToInt()} ${strings.egp}", driverPay.toFloat(), 15f..70f) {
                        driverPay = it.toDouble()
                    }
                    SliderField("${strings.fixedMonthlyLabel}: ${fixedCost.roundToInt()} ${strings.egp}", fixedCost.toFloat(), 5000f..45000f) {
                        fixedCost = it.toDouble()
                    }

                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricSmall(strings.revPerOrderLabel, "${simRevPerOrder.roundToInt()} ${strings.egp}")
                        MetricSmall(
                            strings.contribPerOrderLabel,
                            "${simContrib.roundToInt()} ${strings.egp}",
                            highlight = if (simContrib > 0) StatusSuccess else StatusError
                        )
                        MetricSmall(strings.breakEvenMonthlyLabel, "$simBreakEven")
                    }

                    Button(
                        onClick = {
                            onSaveFinanceConfig(
                                "Custom",
                                aov,
                                commPct / 100.0,
                                deliveryFee,
                                financeConfig.serviceFeeEgp,
                                driverPay,
                                financeConfig.variableOverheadEgp,
                                fixedCost
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_finance_button")
                    ) {
                        Text(strings.saveScenario)
                    }
                }
            }
        }

        // Fathalla Batch Operations Control
        item {
            Text(strings.batchControlTitle, style = MaterialTheme.typography.titleLarge)
        }
        items(batchRuns, key = { it.id }) { run ->
            val st = run.statusEnum()
            val estBatchRev = run.bookedSlots * (run.deliveryFeePerOrderEgp + 30.0)
            val estBatchProfit = estBatchRev - run.tripCostEgp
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
                        Text(run.title, style = MaterialTheme.typography.titleMedium)
                        StatusPill(
                            text = strings.batchStatusLabel(st, lang),
                            bgColor = MaterialTheme.colorScheme.primaryContainer,
                            fgColor = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        "${strings.slotsLabel}: ${run.bookedSlots}/${run.maxSlots} · Est Net: ${estBatchProfit.roundToInt()} ${strings.egp}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (estBatchProfit >= 0) StatusSuccess else StatusWarning
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (st == BatchRunStatus.OPEN) {
                            Button(onClick = { onUpdateBatchStatus(run.id, BatchRunStatus.DEPARTED) }) {
                                Text(strings.dispatchBatch)
                            }
                        } else if (st == BatchRunStatus.DEPARTED) {
                            Button(onClick = { onUpdateBatchStatus(run.id, BatchRunStatus.COMPLETED) }) {
                                Text(strings.completeBatch)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SliderField(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun MetricSmall(
    label: String,
    value: String,
    highlight: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, color = highlight, fontWeight = FontWeight.Bold)
    }
}
