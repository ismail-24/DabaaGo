package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DabaaSeedCatalog
import com.example.model.AppLanguage
import com.example.model.DeliveryOrder
import com.example.model.HandoffMode
import com.example.model.Merchant
import com.example.model.OrderStatus
import com.example.notifications.OrderStatusAlert
import com.example.notifications.OrderStatusNotifier
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.CoastalTeal
import com.example.ui.theme.DarkCoastalContainer
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import kotlin.math.roundToInt

@Composable
fun OrderTrackingScreen(
    order: DeliveryOrder,
    lang: AppLanguage,
    strings: DabaaStrings,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onRateOrder: (String, Int) -> Unit,
    onCancelOrder: ((String) -> Unit)? = null,
    onReorder: (() -> Unit)? = null,
    merchants: List<Merchant> = emptyList(),
    statusAlerts: List<OrderStatusAlert> = emptyList(),
    notificationsEnabled: Boolean = true,
    onToggleNotifications: (Boolean) -> Unit = {},
    onSendTestNotification: ((DeliveryOrder) -> Unit)? = null
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var hasOsPermission by remember(context) {
        mutableStateOf(OrderStatusNotifier.hasNotificationPermission(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasOsPermission = granted
        if (granted && !notificationsEnabled) {
            onToggleNotifications(true)
        }
    }
    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasOsPermission = true
        }
    }
    val pickupZoneId = remember(order, merchants) {
        merchants.firstOrNull { it.id == order.merchantId }?.zoneId
            ?: if (order.merchantId == "m_fathalla_km136") "sidi_abdel_rahman" else "dabaa_center"
    }
    val dropoffZoneId = order.zoneId.ifBlank { "dabaa_center" }
    val orderAlerts = remember(statusAlerts, order.id) {
        statusAlerts.filter { it.orderId == order.id }
    }
    val batchRun = remember(order.batchRunId) {
        if (order.batchRunId.isNotBlank()) DabaaSeedCatalog.batchRunById(order.batchRunId) else null
    }

    val st = order.statusEnum()
    val activeStepIndex = when (st) {
        OrderStatus.PENDING, OrderStatus.ACCEPTED -> 0
        OrderStatus.PREPARING -> 1
        OrderStatus.READY_FOR_PICKUP -> 2
        OrderStatus.PICKED_UP -> 3
        OrderStatus.DELIVERED -> 4
        OrderStatus.CANCELLED -> -1
    }
    val targetProgress = when (st) {
        OrderStatus.PENDING -> 0.14f
        OrderStatus.ACCEPTED -> 0.24f
        OrderStatus.PREPARING -> 0.45f
        OrderStatus.READY_FOR_PICKUP -> 0.65f
        OrderStatus.PICKED_UP -> 0.85f
        OrderStatus.DELIVERED -> 1.0f
        OrderStatus.CANCELLED -> 0.0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 400),
        label = "order_progress"
    )

    val stages = listOf(
        TrackingStage(
            title = strings.stageReviewTitle,
            description = strings.stageReviewDesc,
            icon = Icons.Default.ReceiptLong
        ),
        TrackingStage(
            title = strings.stagePreparingTitle,
            description = strings.stagePreparingDesc,
            icon = Icons.Default.Restaurant
        ),
        TrackingStage(
            title = strings.stageReadyForPickupTitle,
            description = strings.stageReadyForPickupDesc,
            icon = Icons.Default.Inventory2
        ),
        TrackingStage(
            title = strings.stageOnTheWayTitle,
            description = strings.stageOnTheWayDesc,
            icon = Icons.Default.DirectionsBike
        ),
        TrackingStage(
            title = strings.stageDeliveredTitle,
            description = strings.stageDeliveredDesc,
            icon = Icons.Default.CheckCircle
        )
    )

    val courierStatusMessage = when (st) {
        OrderStatus.PENDING, OrderStatus.ACCEPTED, OrderStatus.PREPARING -> strings.courierWaitingPrep
        OrderStatus.READY_FOR_PICKUP -> strings.courierReadyPickup
        OrderStatus.PICKED_UP -> strings.courierOnWay
        OrderStatus.DELIVERED -> strings.courierArrived
        OrderStatus.CANCELLED -> strings.orderCancelledDesc
    }
    val etaLabel = when (st) {
        OrderStatus.PENDING, OrderStatus.ACCEPTED -> "25–35 ${strings.mins}"
        OrderStatus.PREPARING -> "18–25 ${strings.mins}"
        OrderStatus.READY_FOR_PICKUP -> "12–18 ${strings.mins}"
        OrderStatus.PICKED_UP -> "5–12 ${strings.mins}"
        OrderStatus.DELIVERED -> strings.stageDeliveredTitle
        OrderStatus.CANCELLED -> "—"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("order_tracking_screen")
    ) {
        // Header Bar with Back & Language Pills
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
                        modifier = Modifier.testTag("tracking_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backLabel
                        )
                    }
                    Column {
                        Text(
                            text = strings.orderTrackingTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${strings.orderNumberLabel} #${order.id.takeLast(6).uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    AppLanguage.entries.forEach { entry ->
                        val selected = entry == lang
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tracking_lang_${entry.code.lowercase()}")
                                .clickable { onLanguageChange(entry) },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = entry.code,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Status Hero Card
            item {
                val isDark = LocalIsDarkTheme.current
                val heroGradient = when (st) {
                    OrderStatus.DELIVERED -> listOf(Color(0xFF1F6E43), Color(0xFF2D8A56))
                    OrderStatus.CANCELLED -> listOf(Color(0xFF8C2A24), Color(0xFFB33931))
                    OrderStatus.PICKED_UP -> listOf(Color(0xFFC8552D), Color(0xFFE06D43))
                    else -> if (isDark) listOf(DarkCoastalContainer, CoastalTeal) else listOf(CoastalTeal, Color(0xFF176C83))
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tracking_hero_card"),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(heroGradient))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color(0x33FFFFFF),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Sync,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = strings.liveSyncBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Text(
                                    text = "${order.totalCustomerEgp.roundToInt()} ${strings.egp}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = strings.orderStatusLabel(st, lang),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = order.merchantName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE8F6F9)
                            )

                            if (batchRun != null || order.handoffEnum() == HandoffMode.FATHALLA_BATCH) {
                                Surface(
                                    color = Color(0x33FFFFFF),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (batchRun != null) {
                                            "${strings.trackingBatchRunBadge} · ${batchRun.localizedTitle(lang)} (${batchRun.departureTimeLabel})"
                                        } else {
                                            strings.trackingBatchRunBadge
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (st != OrderStatus.CANCELLED) {
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    color = Color.White,
                                    trackColor = Color(0x44FFFFFF),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }

            // Live Status Notifications Toggle & Permission Prompt
            item {
                OrderNotificationsSettingsCard(
                    strings = strings,
                    notificationsEnabled = notificationsEnabled,
                    hasOsPermission = hasOsPermission,
                    onToggleNotifications = { enabled ->
                        onToggleNotifications(enabled)
                        if (enabled && !hasOsPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onRequestPermission = requestNotificationPermission,
                    onTestNotification = {
                        if (!hasOsPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        if (onSendTestNotification != null) {
                            onSendTestNotification(order)
                        } else {
                            val (title, body) = OrderStatusNotifier.buildStatusMessage(
                                status = st,
                                merchantName = order.merchantName,
                                zoneName = order.zoneName,
                                lang = lang,
                                strings = strings
                            )
                            OrderStatusNotifier.showStatusNotification(
                                context = context,
                                alert = OrderStatusAlert(
                                    id = "${order.id}_test_${System.currentTimeMillis()}",
                                    orderId = order.id,
                                    merchantName = order.merchantName,
                                    zoneName = order.zoneName,
                                    status = st,
                                    title = title,
                                    message = body,
                                    timestampMillis = System.currentTimeMillis()
                                ),
                                strings = strings
                            )
                        }
                    }
                )
            }

            // Live El Dabaa & New Residential City Delivery Map
            if (st != OrderStatus.CANCELLED) {
                item {
                    OrderLiveMapSectionCard(
                        order = order,
                        pickupZoneId = pickupZoneId,
                        dropoffZoneId = dropoffZoneId,
                        lang = lang,
                        strings = strings
                    )
                }
            }

            // Courier & El Dabaa Delivery Route Card
            if (st != OrderStatus.CANCELLED) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tracking_courier_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = if (st == OrderStatus.PICKED_UP) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (st == OrderStatus.PICKED_UP) Icons.Default.DirectionsBike else Icons.Default.LocalShipping,
                                            contentDescription = null,
                                            tint = if (st == OrderStatus.PICKED_UP) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .size(20.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = strings.courierSectionTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = courierStatusMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = etaLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${strings.driverPickupFromLabel}: ${order.merchantName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                val dropOffText = buildString {
                                    append("${strings.driverDeliverToLabel}: ${order.zoneName}")
                                    if (order.customerNotes.isNotBlank()) {
                                        append(" — ${order.customerNotes}")
                                    }
                                }
                                Text(
                                    text = dropOffText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Cancelled Notice OR 5-Stage Live Stepper Timeline
            item {
                if (st == OrderStatus.CANCELLED) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = strings.orderCancelledDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tracking_timeline_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            stages.forEachIndexed { index, stage ->
                                val isCompleted = index < activeStepIndex || (index == stages.lastIndex && st == OrderStatus.DELIVERED)
                                val isCurrent = index == activeStepIndex && st != OrderStatus.DELIVERED
                                val isLast = index == stages.lastIndex

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("tracking_stage_$index"),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    // Timeline Column (Circle + Line)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(38.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = when {
                                                isCompleted -> StatusSuccess
                                                isCurrent -> MaterialTheme.colorScheme.secondary
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            },
                                            border = if (isCurrent) {
                                                BorderStroke(3.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
                                            } else null,
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (isCompleted) Icons.Default.Check else stage.icon,
                                                    contentDescription = stage.title,
                                                    tint = when {
                                                        isCompleted -> Color.White
                                                        isCurrent -> MaterialTheme.colorScheme.onSecondary
                                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                    },
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        if (!isLast) {
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .height(40.dp)
                                                    .background(
                                                        if (index < activeStepIndex) StatusSuccess
                                                        else MaterialTheme.colorScheme.surfaceVariant
                                                    )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    // Stage Text Column
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(bottom = if (isLast) 0.dp else 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = stage.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Medium,
                                                color = when {
                                                    isCurrent -> MaterialTheme.colorScheme.secondary
                                                    isCompleted -> MaterialTheme.colorScheme.onSurface
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                            if (isCurrent) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = strings.liveSyncBadge,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.secondary,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = stage.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isCurrent || isCompleted) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live Order Status Notification Log
            item {
                OrderStatusAlertsLogCard(
                    order = order,
                    alerts = orderAlerts,
                    lang = lang,
                    strings = strings
                )
            }

            // Order & Delivery Details Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = order.itemsSummary,
                                style = MaterialTheme.typography.bodyMedium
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
                                text = "${order.zoneName} · ${strings.handoffLabel(order.handoffEnum(), lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.paymentLabel(order.paymentEnum(), lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider()

                        TrackingCostRow(strings.subtotalLabel, "${order.subtotalEgp.roundToInt()} ${strings.egp}")
                        TrackingCostRow(strings.deliveryFeeLabel, "${order.deliveryFeeEgp.roundToInt()} ${strings.egp}")
                        TrackingCostRow(strings.serviceFeeLabel, "${order.serviceFeeEgp.roundToInt()} ${strings.egp}")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(strings.totalLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${order.totalCustomerEgp.roundToInt()} ${strings.egp}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Allow cancelling only while PENDING before the merchant confirms
            if (st == OrderStatus.PENDING && onCancelOrder != null) {
                item {
                    OutlinedButton(
                        onClick = { onCancelOrder(order.id) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tracking_cancel_order_btn")
                    ) {
                        Text(
                            text = strings.cancelPendingOrderBtn,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Rating Card when Delivered
            if (st == OrderStatus.DELIVERED) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = StatusSuccessContainer),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (order.ratingStars > 0L) {
                                    "${strings.ratedLabel}: ${order.ratingStars}/5"
                                } else {
                                    strings.rateOrder
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = StatusSuccess,
                                fontWeight = FontWeight.Bold
                            )
                            Row {
                                (1..5).forEach { star ->
                                    IconButton(
                                        onClick = { onRateOrder(order.id, star) },
                                        modifier = Modifier.testTag("tracking_star_$star")
                                    ) {
                                        Icon(
                                            imageVector = if (star <= order.ratingStars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                            contentDescription = "Rate $star",
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if ((st == OrderStatus.DELIVERED || st == OrderStatus.CANCELLED) && onReorder != null) {
                item {
                    Button(
                        onClick = onReorder,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("tracking_reorder_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.reorderBtn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

private data class TrackingStage(
    val title: String,
    val description: String,
    val icon: ImageVector
)

@Composable
private fun TrackingCostRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}
