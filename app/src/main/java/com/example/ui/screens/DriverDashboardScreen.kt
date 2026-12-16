package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DabaaSeedCatalog
import com.example.model.AppLanguage
import com.example.model.DeliveryOrder
import com.example.model.Merchant
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import kotlin.math.roundToInt

private enum class DriverRegionFilter {
    ALL,
    EL_DABAA,
    SIDI_ABDEL_RAHMAN
}

private enum class DriverTaskFilter {
    ALL,
    READY,
    IN_PROGRESS,
    PREPARING,
    COMPLETED
}

private fun isSidiAbdelRahmanOrder(order: DeliveryOrder): Boolean =
    order.zoneId == "sidi_abdel_rahman" ||
        order.merchantId == "m_fathalla_km136" ||
        order.merchantName.contains("فتح الله", ignoreCase = true) ||
        order.merchantName.contains("Fathalla", ignoreCase = true)

@Composable
fun DriverDashboardScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    orders: List<DeliveryOrder>,
    merchants: List<Merchant> = emptyList(),
    subTab: Int = 0,
    onSwitchToTasksTab: () -> Unit = {},
    onAdvanceOrderStatus: (String, OrderStatus) -> Unit
) {
    var isOnline by rememberSaveable { mutableStateOf(true) }
    var regionFilter by rememberSaveable { mutableStateOf(DriverRegionFilter.ALL) }
    var taskFilter by rememberSaveable { mutableStateOf(DriverTaskFilter.ALL) }
    var statusDialogOrder by remember { mutableStateOf<DeliveryOrder?>(null) }
    var liveMapOrderId by rememberSaveable { mutableStateOf<String?>(null) }
    var showMapOverlay by rememberSaveable { mutableStateOf(false) }

    if (subTab == 1 || showMapOverlay) {
        DriverLiveRouteScreen(
            lang = lang,
            strings = strings,
            orders = orders,
            merchants = merchants,
            selectedOrderId = liveMapOrderId,
            onSelectOrder = { liveMapOrderId = it },
            onBack = {
                showMapOverlay = false
                if (subTab == 1) {
                    onSwitchToTasksTab()
                }
            },
            onAdvanceOrderStatus = onAdvanceOrderStatus,
            onOpenStatusDialog = { statusDialogOrder = it }
        )

        statusDialogOrder?.let { order ->
            DriverStatusUpdateDialog(
                order = order,
                lang = lang,
                strings = strings,
                onSelectStatus = { nextStatus ->
                    onAdvanceOrderStatus(order.id, nextStatus)
                    statusDialogOrder = null
                },
                onDismiss = { statusDialogOrder = null }
            )
        }
        return
    }

    val nonCancelledOrders = remember(orders) {
        orders.filter { it.statusEnum() != OrderStatus.CANCELLED }
    }
    val deliveredOrders = remember(nonCancelledOrders) {
        nonCancelledOrders.filter { it.statusEnum() == OrderStatus.DELIVERED }
    }
    val driverEarnings = remember(deliveredOrders) {
        deliveredOrders.sumOf { it.driverPayoutEgp }
    }
    val cashToSettle = remember(deliveredOrders) {
        deliveredOrders.filter { it.paymentEnum() == PaymentMethod.CASH }.sumOf { it.totalCustomerEgp }
    }

    val activeDabaaCount = remember(nonCancelledOrders) {
        nonCancelledOrders.count { !isSidiAbdelRahmanOrder(it) && it.statusEnum() != OrderStatus.DELIVERED }
    }
    val activeSidiCount = remember(nonCancelledOrders) {
        nonCancelledOrders.count { isSidiAbdelRahmanOrder(it) && it.statusEnum() != OrderStatus.DELIVERED }
    }

    val filteredOrders = remember(nonCancelledOrders, regionFilter, taskFilter) {
        nonCancelledOrders.filter { order ->
            val matchesRegion = when (regionFilter) {
                DriverRegionFilter.ALL -> true
                DriverRegionFilter.EL_DABAA -> !isSidiAbdelRahmanOrder(order)
                DriverRegionFilter.SIDI_ABDEL_RAHMAN -> isSidiAbdelRahmanOrder(order)
            }
            val st = order.statusEnum()
            val matchesStatus = when (taskFilter) {
                DriverTaskFilter.ALL -> st != OrderStatus.DELIVERED
                DriverTaskFilter.READY -> st == OrderStatus.READY_FOR_PICKUP
                DriverTaskFilter.IN_PROGRESS -> st == OrderStatus.PICKED_UP
                DriverTaskFilter.PREPARING -> st in listOf(
                    OrderStatus.PENDING,
                    OrderStatus.ACCEPTED,
                    OrderStatus.PREPARING
                )
                DriverTaskFilter.COMPLETED -> st == OrderStatus.DELIVERED
            }
            matchesRegion && matchesStatus
        }.sortedBy { order ->
            when (order.statusEnum()) {
                OrderStatus.PICKED_UP -> 0
                OrderStatus.READY_FOR_PICKUP -> 1
                OrderStatus.PREPARING, OrderStatus.ACCEPTED, OrderStatus.PENDING -> 2
                OrderStatus.DELIVERED -> 3
                OrderStatus.CANCELLED -> 4
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("driver_tasks_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Online Shift Header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOnline) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    shape = RoundedCornerShape(18.dp),
                    border = if (isOnline) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)) else null
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape),
                                color = if (isOnline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsBike,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isOnline) strings.driverOnlineLabel else strings.driverOfflineLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${strings.driverRegionDabaa} · ${strings.driverRegionSidi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isOnline,
                            onCheckedChange = { isOnline = it },
                            modifier = Modifier.testTag("driver_online_switch")
                        )
                    }
                }
            }

            // Earnings & Cash KPIs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DriverKpiCard(
                        title = strings.driverEarningsLabel,
                        value = "${driverEarnings.roundToInt()} ${strings.egp}",
                        icon = Icons.Default.DirectionsBike,
                        modifier = Modifier.weight(1f)
                    )
                    DriverKpiCard(
                        title = strings.driverCashOnHandLabel,
                        value = "${cashToSettle.roundToInt()} ${strings.egp}",
                        icon = Icons.Default.AttachMoney,
                        modifier = Modifier.weight(1f)
                    )
                    DriverKpiCard(
                        title = strings.driverTripsCompleted,
                        value = "${deliveredOrders.size}",
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(0.85f)
                    )
                }
            }

            // Live El Dabaa Street Map Banner
            item {
                Card(
                    onClick = {
                        liveMapOrderId = filteredOrders.firstOrNull()?.id
                        showMapOverlay = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_open_live_map_btn"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondary,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.padding(9.dp).size(22.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = strings.driverLiveMapTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.driverMapTapZoneHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = strings.driverTrackRouteBtn,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Region Filter: El Dabaa City vs Sidi Abdel Rahman
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.driverHeader,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = regionFilter == DriverRegionFilter.ALL,
                            onClick = { regionFilter = DriverRegionFilter.ALL },
                            label = { Text("${strings.driverRegionAll} (${activeDabaaCount + activeSidiCount})") },
                            modifier = Modifier.testTag("driver_region_all")
                        )
                        FilterChip(
                            selected = regionFilter == DriverRegionFilter.EL_DABAA,
                            onClick = { regionFilter = DriverRegionFilter.EL_DABAA },
                            label = { Text("${strings.driverRegionDabaa} ($activeDabaaCount)") },
                            modifier = Modifier.testTag("driver_region_dabaa")
                        )
                        FilterChip(
                            selected = regionFilter == DriverRegionFilter.SIDI_ABDEL_RAHMAN,
                            onClick = { regionFilter = DriverRegionFilter.SIDI_ABDEL_RAHMAN },
                            label = { Text("${strings.driverRegionSidi} ($activeSidiCount)") },
                            modifier = Modifier.testTag("driver_region_sidi")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = taskFilter == DriverTaskFilter.ALL,
                            onClick = { taskFilter = DriverTaskFilter.ALL },
                            label = { Text(strings.allCategories) },
                            modifier = Modifier.testTag("driver_status_all")
                        )
                        FilterChip(
                            selected = taskFilter == DriverTaskFilter.READY,
                            onClick = { taskFilter = DriverTaskFilter.READY },
                            label = { Text(strings.driverStatusAvailable) },
                            modifier = Modifier.testTag("driver_status_ready")
                        )
                        FilterChip(
                            selected = taskFilter == DriverTaskFilter.IN_PROGRESS,
                            onClick = { taskFilter = DriverTaskFilter.IN_PROGRESS },
                            label = { Text(strings.driverStatusInProgress) },
                            modifier = Modifier.testTag("driver_status_in_progress")
                        )
                        FilterChip(
                            selected = taskFilter == DriverTaskFilter.PREPARING,
                            onClick = { taskFilter = DriverTaskFilter.PREPARING },
                            label = { Text(strings.driverStatusPreparing) },
                            modifier = Modifier.testTag("driver_status_preparing")
                        )
                        FilterChip(
                            selected = taskFilter == DriverTaskFilter.COMPLETED,
                            onClick = { taskFilter = DriverTaskFilter.COMPLETED },
                            label = { Text(strings.driverStatusCompleted) },
                            modifier = Modifier.testTag("driver_status_completed")
                        )
                    }
                }
            }

            if (filteredOrders.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalShipping,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = strings.driverNoTasksInRegion,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = strings.driverNoTasksHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredOrders, key = { it.id }) { order ->
                    DriverTaskCard(
                        order = order,
                        lang = lang,
                        strings = strings,
                        onAdvanceStatus = { nextStatus ->
                            onAdvanceOrderStatus(order.id, nextStatus)
                        },
                        onOpenStatusDialog = { statusDialogOrder = order },
                        onOpenLiveMap = {
                            liveMapOrderId = order.id
                            showMapOverlay = true
                        }
                    )
                }
            }

            // El Dabaa & Sidi Abdel Rahman Coverage Reference Card
            item {
                DriverCoverageZonesCard(lang = lang, strings = strings)
            }
        }

    statusDialogOrder?.let { order ->
        DriverStatusUpdateDialog(
            order = order,
            lang = lang,
            strings = strings,
            onSelectStatus = { nextStatus ->
                onAdvanceOrderStatus(order.id, nextStatus)
                statusDialogOrder = null
            },
            onDismiss = { statusDialogOrder = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DriverTaskCard(
    order: DeliveryOrder,
    lang: AppLanguage,
    strings: DabaaStrings,
    onAdvanceStatus: (OrderStatus) -> Unit,
    onOpenStatusDialog: () -> Unit,
    onOpenLiveMap: () -> Unit
) {
    val st = order.statusEnum()
    val isCash = order.paymentEnum() == PaymentMethod.CASH
    val isSidi = isSidiAbdelRahmanOrder(order)
    val zone = DabaaSeedCatalog.zoneById(order.zoneId)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("driver_task_card_${order.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = if (isSidi) strings.driverRegionSidi else strings.driverRegionDabaa,
                    bgColor = MaterialTheme.colorScheme.secondaryContainer,
                    fgColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                StatusPill(
                    text = if (isCash) {
                        "${strings.collectCashLabel}: ${order.totalCustomerEgp.roundToInt()} ${strings.egp}"
                    } else {
                        strings.prepaidLabel
                    },
                    bgColor = if (isCash) StatusWarningContainer else StatusSuccessContainer,
                    fgColor = if (isCash) StatusWarning else StatusSuccess
                )
            }

            // Route Details Card (Pickup -> Dropoff + Zone Access Note)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${strings.driverPickupFromLabel}: ${order.merchantName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${strings.driverDeliverToLabel}: ${zone.localizedName(lang)} (${zone.distanceLabel}) · ${strings.handoffLabel(order.handoffEnum(), lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = zone.localizedAccessNote(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = order.itemsSummary,
                style = MaterialTheme.typography.bodyMedium
            )
            if (order.customerNotes.isNotBlank()) {
                Text(
                    text = order.customerNotes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Current Status Pill + Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = strings.orderStatusLabel(st, lang),
                    bgColor = when (st) {
                        OrderStatus.DELIVERED -> StatusSuccessContainer
                        OrderStatus.PICKED_UP -> MaterialTheme.colorScheme.primaryContainer
                        OrderStatus.READY_FOR_PICKUP -> StatusWarningContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    fgColor = when (st) {
                        OrderStatus.DELIVERED -> StatusSuccess
                        OrderStatus.PICKED_UP -> MaterialTheme.colorScheme.primary
                        OrderStatus.READY_FOR_PICKUP -> StatusWarning
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Text(
                    text = "${strings.payoutLabel}: ${order.driverPayoutEgp.roundToInt()} ${strings.egp}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider()
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenLiveMap,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("driver_track_map_${order.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.driverTrackRouteBtn)
                }

                if (st != OrderStatus.DELIVERED) {
                    OutlinedButton(
                        onClick = onOpenStatusDialog,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("driver_update_status_${order.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.driverUpdateStatusBtn)
                    }

                    when (st) {
                        OrderStatus.READY_FOR_PICKUP -> {
                            Button(
                                onClick = { onAdvanceStatus(OrderStatus.PICKED_UP) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("driver_claim_${order.id}")
                            ) {
                                Text(strings.claimPickup)
                            }
                        }
                        OrderStatus.PICKED_UP -> {
                            Button(
                                onClick = { onAdvanceStatus(OrderStatus.DELIVERED) },
                                colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("driver_deliver_${order.id}")
                            ) {
                                Text(strings.markDelivered)
                            }
                        }
                        else -> {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                Text(
                                    text = strings.driverAwaitingMerchantMsg,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DriverCoverageZonesCard(
    lang: AppLanguage,
    strings: DabaaStrings
) {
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
                Icon(Icons.Default.Route, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = strings.driverZonesCoverageTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            DabaaSeedCatalog.zones.forEachIndexed { idx, zone ->
                if (idx > 0) HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${zone.localizedName(lang)} · ${zone.distanceLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = zone.localizedAccessNote(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${zone.driverPayoutEgp.roundToInt()} ${strings.egp}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DriverStatusUpdateDialog(
    order: DeliveryOrder,
    lang: AppLanguage,
    strings: DabaaStrings,
    onSelectStatus: (OrderStatus) -> Unit,
    onDismiss: () -> Unit
) {
    val currentStatus = order.statusEnum()
    val selectableStages = listOf(
        Triple(OrderStatus.READY_FOR_PICKUP, Icons.Default.Schedule, strings.orderStatusLabel(OrderStatus.READY_FOR_PICKUP, lang)),
        Triple(OrderStatus.PICKED_UP, Icons.Default.DirectionsBike, strings.orderStatusLabel(OrderStatus.PICKED_UP, lang)),
        Triple(OrderStatus.DELIVERED, Icons.Default.CheckCircle, strings.orderStatusLabel(OrderStatus.DELIVERED, lang))
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.driverUpdateStatusTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${order.merchantName} · ${order.zoneName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                selectableStages.forEach { (stage, icon, label) ->
                    val isCurrent = currentStatus == stage
                    Surface(
                        onClick = { onSelectStatus(stage) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = if (isCurrent) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("driver_dialog_status_${stage.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.backLabel)
            }
        }
    )
}

@Composable
private fun DriverKpiCard(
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
