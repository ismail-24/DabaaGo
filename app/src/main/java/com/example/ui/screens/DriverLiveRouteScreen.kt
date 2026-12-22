package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.DabaaSeedCatalog
import com.example.model.AppLanguage
import com.example.model.DeliveryOrder
import com.example.model.Merchant
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.CoastalTeal
import com.example.ui.theme.DarkCoastalContainer
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import com.example.ui.theme.Terracotta
import kotlin.math.roundToInt

private data class MapZoneCoord(
    val zoneId: String,
    val normX: Float,
    val normY: Float
)

private val dabaaMapCoordinates = mapOf(
    "dabaa_center" to MapZoneCoord("dabaa_center", 0.19f, 0.56f),
    "new_residential" to MapZoneCoord("new_residential", 0.46f, 0.45f),
    "npp_housing_gate" to MapZoneCoord("npp_housing_gate", 0.61f, 0.72f),
    "sidi_abdel_rahman" to MapZoneCoord("sidi_abdel_rahman", 0.85f, 0.36f)
)

@Composable
fun DriverLiveRouteScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    orders: List<DeliveryOrder>,
    merchants: List<Merchant>,
    selectedOrderId: String?,
    onSelectOrder: (String) -> Unit,
    onBack: () -> Unit,
    onAdvanceOrderStatus: (String, OrderStatus) -> Unit,
    onOpenStatusDialog: (DeliveryOrder) -> Unit
) {
    BackHandler(onBack = onBack)

    val activeOrRecentOrders = remember(orders) {
        orders.filter { it.statusEnum() != OrderStatus.CANCELLED }
            .sortedBy {
                when (it.statusEnum()) {
                    OrderStatus.PICKED_UP -> 0
                    OrderStatus.READY_FOR_PICKUP -> 1
                    OrderStatus.PREPARING, OrderStatus.ACCEPTED, OrderStatus.PENDING -> 2
                    OrderStatus.DELIVERED -> 3
                    OrderStatus.CANCELLED -> 4
                }
            }
    }

    val activeOrder = remember(activeOrRecentOrders, selectedOrderId) {
        selectedOrderId?.let { id -> activeOrRecentOrders.firstOrNull { it.id == id } }
            ?: activeOrRecentOrders.firstOrNull { it.statusEnum() != OrderStatus.DELIVERED }
            ?: activeOrRecentOrders.firstOrNull()
    }

    val pickupZoneId = remember(activeOrder, merchants) {
        if (activeOrder == null) "dabaa_center"
        else merchants.firstOrNull { it.id == activeOrder.merchantId }?.zoneId
            ?: if (activeOrder.merchantId == "m_fathalla_km136") "sidi_abdel_rahman" else "dabaa_center"
    }
    val dropoffZoneId = activeOrder?.zoneId?.ifBlank { "dabaa_center" } ?: "dabaa_center"

    var inspectedZoneId by remember(dropoffZoneId) { mutableStateOf(dropoffZoneId) }
    val inspectedZone = remember(inspectedZoneId) { DabaaSeedCatalog.zoneById(inspectedZoneId) }

    val targetProgress = when (activeOrder?.statusEnum()) {
        OrderStatus.PENDING -> 0.14f
        OrderStatus.ACCEPTED -> 0.22f
        OrderStatus.PREPARING -> 0.34f
        OrderStatus.READY_FOR_PICKUP -> 0.46f
        OrderStatus.PICKED_UP -> 0.78f
        OrderStatus.DELIVERED -> 1.0f
        OrderStatus.CANCELLED, null -> 0.0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 450),
        label = "driver_route_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("driver_live_route_screen")
    ) {
        // Top Header Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("driver_map_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backLabel
                        )
                    }
                    Column {
                        Text(
                            text = strings.driverLiveMapTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (activeOrder != null) {
                            Text(
                                text = "${strings.orderNumberLabel} #${activeOrder.id.takeLast(6).uppercase()} · ${activeOrder.merchantName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Surface(
                    color = StatusSuccessContainer,
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = null,
                            tint = StatusSuccess,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = strings.liveSyncBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusSuccess,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Active Orders Selector Strip if driver has multiple tasks
            if (activeOrRecentOrders.size > 1) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeOrRecentOrders.take(8).forEach { ord ->
                            val isSelected = activeOrder?.id == ord.id
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    onSelectOrder(ord.id)
                                    inspectedZoneId = ord.zoneId.ifBlank { "dabaa_center" }
                                },
                                label = {
                                    Text(
                                        text = "#${ord.id.takeLast(4).uppercase()} · ${ord.merchantName}",
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("driver_map_order_chip_${ord.id}")
                            )
                        }
                    }
                }
            }

            // Interactive El Dabaa Streets & Coastal Corridor Map
            item {
                DabaaInteractiveStreetMapCard(
                    lang = lang,
                    strings = strings,
                    activeOrder = activeOrder,
                    pickupZoneId = pickupZoneId,
                    dropoffZoneId = dropoffZoneId,
                    inspectedZoneId = inspectedZoneId,
                    onSelectZone = { zoneId -> inspectedZoneId = zoneId }
                )
            }

            // Inspected Zone Details Strip
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_map_zone_info_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(8.dp).size(20.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${inspectedZone.localizedName(lang)} · ${inspectedZone.distanceLabel}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = inspectedZone.localizedAccessNote(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${inspectedZone.driverPayoutEgp.roundToInt()} ${strings.egp}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (activeOrder == null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.driverNoActiveRouteTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.driverNoActiveRouteDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                val st = activeOrder.statusEnum()
                val etaText = when (st) {
                    OrderStatus.PENDING, OrderStatus.ACCEPTED, OrderStatus.PREPARING -> "15–25 ${strings.mins}"
                    OrderStatus.READY_FOR_PICKUP -> "12–18 ${strings.mins}"
                    OrderStatus.PICKED_UP -> "5–10 ${strings.mins}"
                    OrderStatus.DELIVERED -> strings.stageDeliveredTitle
                    OrderStatus.CANCELLED -> "—"
                }
                val isCash = activeOrder.paymentEnum() == PaymentMethod.CASH
                val pickupZone = DabaaSeedCatalog.zoneById(pickupZoneId)
                val dropoffZone = DabaaSeedCatalog.zoneById(dropoffZoneId)

                // Live Route Status & Financials Hero
                item {
                    val isDark = LocalIsDarkTheme.current
                    val gradient = when (st) {
                        OrderStatus.DELIVERED -> listOf(Color(0xFF1F6E43), Color(0xFF2D8A56))
                        OrderStatus.PICKED_UP -> listOf(Color(0xFFC8552D), Color(0xFFE06D43))
                        else -> if (isDark) listOf(DarkCoastalContainer, CoastalTeal) else listOf(CoastalTeal, Color(0xFF176C83))
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("driver_live_status_card"),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(gradient))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = Color(0x2EFFFFFF),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "${strings.estimatedArrivalLabel}: $etaText",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Text(
                                        text = "${strings.payoutLabel}: ${activeOrder.driverPayoutEgp.roundToInt()} ${strings.egp}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = strings.orderStatusLabel(st, lang),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )

                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    color = Color.White,
                                    trackColor = Color(0x44FFFFFF),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isCash) {
                                            "${strings.collectCashLabel}: ${activeOrder.totalCustomerEgp.roundToInt()} ${strings.egp}"
                                        } else {
                                            "${strings.prepaidLabel} (${strings.paymentLabel(activeOrder.paymentEnum(), lang)})"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFEAF7FA),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${activeOrder.itemCount} ${strings.itemsLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFEAF7FA)
                                    )
                                }
                            }
                        }
                    }
                }

                // 4-Stage El Dabaa Street Checkpoints & Status Indicators
                item {
                    val activeCheckpoint = when (st) {
                        OrderStatus.PENDING, OrderStatus.ACCEPTED, OrderStatus.PREPARING -> 0
                        OrderStatus.READY_FOR_PICKUP -> 1
                        OrderStatus.PICKED_UP -> 2
                        OrderStatus.DELIVERED -> 3
                        OrderStatus.CANCELLED -> -1
                    }
                    val checkpoints = listOf(
                        Triple(
                            strings.driverCheckpoint1Title,
                            "${activeOrder.merchantName} (${pickupZone.localizedName(lang)})",
                            Icons.Default.Storefront
                        ),
                        Triple(
                            strings.driverCheckpoint2Title,
                            "${strings.driverNasserStreetLabel} · ${strings.driverCoastalRoadLabel}",
                            Icons.Default.DirectionsBike
                        ),
                        Triple(
                            strings.driverCheckpoint3Title,
                            buildString {
                                append(dropoffZone.localizedName(lang))
                                append(" · ")
                                append(strings.handoffLabel(activeOrder.handoffEnum(), lang))
                                if (activeOrder.customerNotes.isNotBlank()) {
                                    append(" — ${activeOrder.customerNotes}")
                                }
                            },
                            Icons.Default.LocationOn
                        ),
                        Triple(
                            strings.driverCheckpoint4Title,
                            if (isCash) {
                                "${strings.collectCashLabel}: ${activeOrder.totalCustomerEgp.roundToInt()} ${strings.egp}"
                            } else {
                                strings.prepaidLabel
                            },
                            Icons.Default.Flag
                        )
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("driver_street_checkpoints_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Route,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = strings.driverRouteCheckpointsTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            checkpoints.forEachIndexed { index, (title, subtitle, icon) ->
                                val isCompleted = index < activeCheckpoint || st == OrderStatus.DELIVERED
                                val isCurrent = index == activeCheckpoint && st != OrderStatus.DELIVERED
                                val isLast = index == checkpoints.lastIndex

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("driver_checkpoint_$index"),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(36.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = when {
                                                isCompleted -> StatusSuccess
                                                isCurrent -> MaterialTheme.colorScheme.secondary
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (isCompleted) Icons.Default.Check else icon,
                                                    contentDescription = title,
                                                    tint = when {
                                                        isCompleted -> Color.White
                                                        isCurrent -> MaterialTheme.colorScheme.onSecondary
                                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                    },
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                        }
                                        if (!isLast) {
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .height(34.dp)
                                                    .background(
                                                        if (index < activeCheckpoint) StatusSuccess
                                                        else MaterialTheme.colorScheme.surfaceVariant
                                                    )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(bottom = if (isLast) 0.dp else 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isCurrent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Order Items & Direct Status Controls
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
                                text = strings.orderDetailsSection,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeOrder.itemsSummary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "${strings.paymentLabel(activeOrder.paymentEnum(), lang)} · ${activeOrder.totalCustomerEgp.roundToInt()} ${strings.egp}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (st != OrderStatus.DELIVERED) {
                                HorizontalDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenStatusDialog(activeOrder) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("driver_map_update_status_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.driverUpdateStatusBtn, maxLines = 1)
                                    }

                                    when (st) {
                                        OrderStatus.READY_FOR_PICKUP -> {
                                            Button(
                                                onClick = { onAdvanceOrderStatus(activeOrder.id, OrderStatus.PICKED_UP) },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1.3f)
                                                    .height(48.dp)
                                                    .testTag("driver_map_claim_btn")
                                            ) {
                                                Text(strings.claimPickup, maxLines = 1)
                                            }
                                        }
                                        OrderStatus.PICKED_UP -> {
                                            Button(
                                                onClick = { onAdvanceOrderStatus(activeOrder.id, OrderStatus.DELIVERED) },
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                                                modifier = Modifier
                                                    .weight(1.3f)
                                                    .height(48.dp)
                                                    .testTag("driver_map_deliver_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(strings.markDelivered, maxLines = 1)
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
        }
    }
}

@Composable
internal fun DabaaInteractiveStreetMapCard(
    lang: AppLanguage,
    strings: DabaaStrings,
    activeOrder: DeliveryOrder?,
    pickupZoneId: String,
    dropoffZoneId: String,
    inspectedZoneId: String,
    onSelectZone: (String) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val st = activeOrder?.statusEnum()
    val rawCourierFraction = when (st) {
        OrderStatus.PENDING, OrderStatus.ACCEPTED -> 0.08f
        OrderStatus.PREPARING -> 0.16f
        OrderStatus.READY_FOR_PICKUP -> 0.25f
        OrderStatus.PICKED_UP -> 0.72f
        OrderStatus.DELIVERED -> 1.0f
        else -> 0f
    }
    val courierFraction by animateFloatAsState(
        targetValue = rawCourierFraction,
        animationSpec = tween(durationMillis = 600),
        label = "courier_map_fraction"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "courier_pulse")
    val pulseRadiusFactor by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_radius"
    )

    val seaColor = if (isDark) Color(0xFF0A3D52) else Color(0xFF7ECAE2)
    val shoreColor = if (isDark) Color(0xFF28322E) else Color(0xFFF3E8CE)
    val landBg = if (isDark) Color(0xFF172024) else Color(0xFFECE9DF)
    val blockColor = if (isDark) Color(0xFF212D32) else Color(0xFFDCD8CC)
    val roadColor = if (isDark) Color(0xFF36474F) else Color(0xFFFFFFFF)
    val highwayColor = if (isDark) Color(0xFF4B626D) else Color(0xFFFFF4D2)
    val roadOutline = if (isDark) Color(0xFF546E7A) else Color(0xFFB5B0A3)
    val routeActiveColor = Terracotta
    val routeDoneColor = StatusSuccess

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("driver_interactive_map_card"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clipToBounds()
                    .background(landBg)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val maxPan = 140f * zoomScale
                            panOffset = Offset(
                                x = (panOffset.x + dragAmount.x).coerceIn(-maxPan, maxPan),
                                y = (panOffset.y + dragAmount.y).coerceIn(-maxPan, maxPan)
                            )
                        }
                    }
            ) {
                val density = LocalDensity.current
                val boxWidthPx = with(density) { maxWidth.toPx() }
                val boxHeightPx = with(density) { maxHeight.toPx() }

                fun transformPoint(normX: Float, normY: Float, w: Float, h: Float): Offset {
                    val cx = w / 2f
                    val cy = h / 2f
                    val rawX = normX * w
                    val rawY = normY * h
                    return Offset(
                        x = cx + (rawX - cx) * zoomScale + panOffset.x,
                        y = cy + (rawY - cy) * zoomScale + panOffset.y
                    )
                }

                val pickupCoord = dabaaMapCoordinates[pickupZoneId] ?: dabaaMapCoordinates.getValue("dabaa_center")
                val dropoffCoord = dabaaMapCoordinates[dropoffZoneId] ?: dabaaMapCoordinates.getValue("dabaa_center")

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // 1. Mediterranean Coastline Strip at North
                    val coastY = transformPoint(0f, 0.19f, w, h).y.coerceAtLeast(0f)
                    drawRect(
                        color = seaColor,
                        topLeft = Offset.Zero,
                        size = Size(w, coastY)
                    )
                    drawRect(
                        color = shoreColor,
                        topLeft = Offset(0f, coastY),
                        size = Size(w, 10f * zoomScale)
                    )

                    // 2. El Dabaa City Blocks & New Residential Blocks
                    val cityBlockTopLeft = transformPoint(0.08f, 0.42f, w, h)
                    drawRoundRect(
                        color = blockColor,
                        topLeft = cityBlockTopLeft,
                        size = Size(w * 0.24f * zoomScale, h * 0.30f * zoomScale),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    val newCityBlockTopLeft = transformPoint(0.37f, 0.36f, w, h)
                    drawRoundRect(
                        color = blockColor,
                        topLeft = newCityBlockTopLeft,
                        size = Size(w * 0.22f * zoomScale, h * 0.26f * zoomScale),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    val gatesBlockTopLeft = transformPoint(0.50f, 0.64f, w, h)
                    drawRoundRect(
                        color = blockColor,
                        topLeft = gatesBlockTopLeft,
                        size = Size(w * 0.24f * zoomScale, h * 0.20f * zoomScale),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // 3. Secondary Street Grid in El Dabaa
                    val streetCoords = listOf(0.49f, 0.63f)
                    streetCoords.forEach { sy ->
                        val pStart = transformPoint(0.06f, sy, w, h)
                        val pEnd = transformPoint(0.36f, sy, w, h)
                        drawLine(
                            color = roadColor.copy(alpha = 0.85f),
                            start = pStart,
                            end = pEnd,
                            strokeWidth = 5f * zoomScale,
                            cap = StrokeCap.Round
                        )
                    }
                    listOf(0.14f, 0.24f, 0.46f).forEach { sx ->
                        val pStart = transformPoint(sx, 0.34f, w, h)
                        val pEnd = transformPoint(sx, 0.78f, w, h)
                        drawLine(
                            color = roadColor.copy(alpha = 0.85f),
                            start = pStart,
                            end = pEnd,
                            strokeWidth = 5f * zoomScale,
                            cap = StrokeCap.Round
                        )
                    }

                    // 4. International Coastal Highway (East-West)
                    val hwStart = transformPoint(0.02f, 0.34f, w, h)
                    val hwMid = transformPoint(0.48f, 0.31f, w, h)
                    val hwEnd = transformPoint(0.98f, 0.30f, w, h)
                    val hwPath = Path().apply {
                        moveTo(hwStart.x, hwStart.y)
                        quadraticTo(hwMid.x, hwMid.y, hwEnd.x, hwEnd.y)
                    }
                    drawPath(
                        path = hwPath,
                        color = roadOutline,
                        style = Stroke(width = 16f * zoomScale, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = hwPath,
                        color = highwayColor,
                        style = Stroke(width = 12f * zoomScale, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = hwPath,
                        color = roadOutline.copy(alpha = 0.7f),
                        style = Stroke(
                            width = 2f * zoomScale,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
                        )
                    )

                    // 5. Gamal Abdel Nasser Main Avenue & Project Gates Spur
                    val nasserStart = transformPoint(0.12f, 0.56f, w, h)
                    val nasserMid = transformPoint(0.46f, 0.45f, w, h)
                    val nasserSpur = transformPoint(0.61f, 0.72f, w, h)
                    val nasserToHighway = transformPoint(0.85f, 0.36f, w, h)

                    val mainAvePath = Path().apply {
                        moveTo(nasserStart.x, nasserStart.y)
                        lineTo(nasserMid.x, nasserMid.y)
                        lineTo(nasserToHighway.x, nasserToHighway.y)
                        moveTo(nasserMid.x, nasserMid.y)
                        lineTo(nasserSpur.x, nasserSpur.y)
                    }
                    drawPath(
                        path = mainAvePath,
                        color = roadOutline,
                        style = Stroke(width = 12f * zoomScale, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = mainAvePath,
                        color = roadColor,
                        style = Stroke(width = 8f * zoomScale, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // 6. Active Delivery Order Route & Animated Courier
                    if (activeOrder != null) {
                        val pStart = transformPoint(pickupCoord.normX, pickupCoord.normY, w, h)
                        val pEndRaw = transformPoint(dropoffCoord.normX, dropoffCoord.normY, w, h)
                        val pEnd = if (pickupZoneId == dropoffZoneId) {
                            transformPoint((pickupCoord.normX + 0.11f).coerceAtMost(0.9f), pickupCoord.normY + 0.11f, w, h)
                        } else {
                            pEndRaw
                        }
                        val pControl = Offset(
                            x = (pStart.x + pEnd.x) / 2f,
                            y = minOf(pStart.y, pEnd.y) - 36f * zoomScale
                        )

                        val routePath = Path().apply {
                            moveTo(pStart.x, pStart.y)
                            quadraticTo(pControl.x, pControl.y, pEnd.x, pEnd.y)
                        }

                        drawPath(
                            path = routePath,
                            color = (if (st == OrderStatus.DELIVERED) routeDoneColor else routeActiveColor).copy(alpha = 0.28f),
                            style = Stroke(width = 14f * zoomScale, cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = routePath,
                            color = if (st == OrderStatus.DELIVERED) routeDoneColor else routeActiveColor,
                            style = Stroke(
                                width = 5.5f * zoomScale,
                                cap = StrokeCap.Round,
                                pathEffect = if (st == OrderStatus.PICKED_UP || st == OrderStatus.DELIVERED) {
                                    null
                                } else {
                                    PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                }
                            )
                        )

                        // Quadratic Bezier point for courier along active street corridor
                        val t = courierFraction.coerceIn(0f, 1f)
                        val oneMinusT = 1f - t
                        val courierPt = Offset(
                            x = oneMinusT * oneMinusT * pStart.x + 2f * oneMinusT * t * pControl.x + t * t * pEnd.x,
                            y = oneMinusT * oneMinusT * pStart.y + 2f * oneMinusT * t * pControl.y + t * t * pEnd.y
                        )

                        if (st != OrderStatus.DELIVERED) {
                            drawCircle(
                                color = routeActiveColor.copy(alpha = 0.24f),
                                radius = 22f * pulseRadiusFactor,
                                center = courierPt
                            )
                        }
                        drawCircle(
                            color = Color.White,
                            radius = 15f,
                            center = courierPt
                        )
                        drawCircle(
                            color = if (st == OrderStatus.DELIVERED) routeDoneColor else CoastalTeal,
                            radius = 11f,
                            center = courierPt
                        )
                    }
                }

                // Sea & Road Labels
                Surface(
                    color = Color(0xB3073444),
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = strings.driverSeaLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Zoom / Recenter Controls
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MapControlIconButton(
                        icon = Icons.Default.Add,
                        contentDescription = strings.driverMapZoomInDesc,
                        onClick = { zoomScale = (zoomScale + 0.25f).coerceAtMost(2.2f) },
                        testTag = "driver_map_zoom_in"
                    )
                    MapControlIconButton(
                        icon = Icons.Default.Remove,
                        contentDescription = strings.driverMapZoomOutDesc,
                        onClick = {
                            zoomScale = (zoomScale - 0.25f).coerceAtLeast(1.0f)
                            if (zoomScale <= 1.0f) panOffset = Offset.Zero
                        },
                        testTag = "driver_map_zoom_out"
                    )
                    MapControlIconButton(
                        icon = Icons.Default.MyLocation,
                        contentDescription = strings.driverMapRecenterDesc,
                        onClick = {
                            zoomScale = 1f
                            panOffset = Offset.Zero
                        },
                        testTag = "driver_map_recenter"
                    )
                }

                // Interactive Tappable El Dabaa Zone Markers (min 48dp target)
                DabaaSeedCatalog.zones.forEach { zone ->
                    val coord = dabaaMapCoordinates[zone.id] ?: return@forEach
                    val pt = transformPoint(coord.normX, coord.normY, boxWidthPx, boxHeightPx)
                    val isPickup = activeOrder != null && pickupZoneId == zone.id
                    val isDropoff = activeOrder != null && dropoffZoneId == zone.id
                    val isInspected = inspectedZoneId == zone.id

                    val halfPinPx = with(density) { 24.dp.toPx() }
                    if (pt.x in -halfPinPx..(boxWidthPx + halfPinPx) && pt.y in -halfPinPx..(boxHeightPx + halfPinPx)) {
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (pt.x - halfPinPx).roundToInt(),
                                        y = (pt.y - halfPinPx).roundToInt()
                                    )
                                }
                                .minimumInteractiveComponentSize()
                                .testTag("driver_map_zone_${zone.id}")
                                .clickable { onSelectZone(zone.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(
                                    shape = CircleShape,
                                    color = when {
                                        isDropoff -> Terracotta
                                        isPickup -> CoastalTeal
                                        isInspected -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        width = if (isInspected) 2.5.dp else 1.5.dp,
                                        color = if (isDropoff || isPickup) Color.White else MaterialTheme.colorScheme.primary
                                    ),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = when {
                                                isPickup && !isDropoff -> Icons.Default.Storefront
                                                isDropoff -> Icons.Default.LocationOn
                                                else -> Icons.Default.DirectionsBike
                                            },
                                            contentDescription = zone.localizedName(lang),
                                            tint = if (isDropoff || isPickup || isInspected) Color.White else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Surface(
                                    color = if (isInspected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    shape = RoundedCornerShape(6.dp),
                                    shadowElevation = 2.dp
                                ) {
                                    Text(
                                        text = zone.localizedName(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isInspected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isInspected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.driverMapTapZoneHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun MapControlIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shadowElevation = 3.dp
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
