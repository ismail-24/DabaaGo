package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.DeliveryOrder
import com.example.model.HandoffMode
import com.example.model.OrderStatus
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
    onRateOrder: (String, Int) -> Unit
) {
    BackHandler(onBack = onBack)

    val st = order.statusEnum()
    val activeStepIndex = when (st) {
        OrderStatus.PENDING, OrderStatus.ACCEPTED -> 0
        OrderStatus.PREPARING, OrderStatus.READY_FOR_PICKUP -> 1
        OrderStatus.PICKED_UP -> 2
        OrderStatus.DELIVERED -> 3
        OrderStatus.CANCELLED -> -1
    }
    val progress = when (st) {
        OrderStatus.PENDING -> 0.16f
        OrderStatus.ACCEPTED -> 0.28f
        OrderStatus.PREPARING -> 0.50f
        OrderStatus.READY_FOR_PICKUP -> 0.68f
        OrderStatus.PICKED_UP -> 0.85f
        OrderStatus.DELIVERED -> 1.0f
        OrderStatus.CANCELLED -> 0.0f
    }

    val stages = listOf(
        TrackingStage(
            title = strings.stageReviewTitle,
            description = strings.stageReviewDesc,
            icon = Icons.Default.ReceiptLong
        ),
        TrackingStage(
            title = strings.stagePreparingTitle,
            description = strings.stagePreparingDesc,
            icon = Icons.Default.Inventory2
        ),
        TrackingStage(
            title = strings.stageOnTheWayTitle,
            description = strings.stageOnTheWayDesc,
            icon = if (order.handoffEnum() == HandoffMode.FATHALLA_BATCH) {
                Icons.Default.LocalShipping
            } else {
                Icons.Default.DirectionsBike
            }
        ),
        TrackingStage(
            title = strings.stageDeliveredTitle,
            description = strings.stageDeliveredDesc,
            icon = Icons.Default.CheckCircle
        )
    )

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
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    AppLanguage.entries.forEach { entry ->
                        val selected = entry == lang
                        Surface(
                            modifier = Modifier
                                .testTag("tracking_lang_${entry.code.lowercase()}")
                                .clickable { onLanguageChange(entry) },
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

                            if (st != OrderStatus.CANCELLED) {
                                LinearProgressIndicator(
                                    progress = { progress },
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

            // Cancelled Notice OR 4-Stage Live Stepper Timeline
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
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            stages.forEachIndexed { index, stage ->
                                val isCompleted = index < activeStepIndex || (index == 3 && st == OrderStatus.DELIVERED)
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
                                                    .height(42.dp)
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
                                            .padding(bottom = if (isLast) 0.dp else 18.dp),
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

            // Order & Delivery Details Card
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
                        if (order.batchRunId.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalShipping,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.batchTripLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        if (order.customerNotes.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = order.customerNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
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
