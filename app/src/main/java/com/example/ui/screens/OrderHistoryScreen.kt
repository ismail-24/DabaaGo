package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.StarOutline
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.DeliveryOrder
import com.example.model.OrderStatus
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.CoastalTeal
import com.example.ui.theme.DarkCoastalContainer
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

private enum class HistoryStatusFilter {
    ALL,
    DELIVERED,
    CANCELLED
}

@Composable
fun OrderHistoryScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    orders: List<DeliveryOrder>,
    trackedOrderId: String?,
    onSelectOrder: (String) -> Unit,
    onCloseTracking: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onRateOrder: (String, Int) -> Unit,
    onReorder: (DeliveryOrder) -> Unit,
    onBrowseStores: () -> Unit,
    merchants: List<com.example.model.Merchant> = emptyList(),
    statusAlerts: List<com.example.notifications.OrderStatusAlert> = emptyList(),
    notificationsEnabled: Boolean = true,
    onToggleNotifications: (Boolean) -> Unit = {},
    onSendTestNotification: ((DeliveryOrder) -> Unit)? = null
) {
    val trackedOrder = remember(orders, trackedOrderId) {
        trackedOrderId?.let { id -> orders.firstOrNull { it.id == id } }
    }

    if (trackedOrder != null) {
        OrderTrackingScreen(
            order = trackedOrder,
            lang = lang,
            strings = strings,
            onBack = onCloseTracking,
            onLanguageChange = onLanguageChange,
            onRateOrder = onRateOrder,
            onReorder = { onReorder(trackedOrder) },
            merchants = merchants,
            statusAlerts = statusAlerts,
            notificationsEnabled = notificationsEnabled,
            onToggleNotifications = onToggleNotifications,
            onSendTestNotification = onSendTestNotification
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf(HistoryStatusFilter.ALL) }

    val pastOrders = remember(orders) {
        orders.filter {
            val st = it.statusEnum()
            st == OrderStatus.DELIVERED || st == OrderStatus.CANCELLED
        }
    }

    val deliveredOrders = remember(pastOrders) {
        pastOrders.filter { it.statusEnum() == OrderStatus.DELIVERED }
    }
    val totalSpentEgp = remember(deliveredOrders) {
        deliveredOrders.sumOf { it.totalCustomerEgp }
    }
    val topStoreName = remember(deliveredOrders) {
        deliveredOrders
            .groupingBy { it.merchantName }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: "—"
    }

    val filteredHistory = remember(pastOrders, statusFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        pastOrders.filter { order ->
            val st = order.statusEnum()
            val matchesStatus = when (statusFilter) {
                HistoryStatusFilter.ALL -> true
                HistoryStatusFilter.DELIVERED -> st == OrderStatus.DELIVERED
                HistoryStatusFilter.CANCELLED -> st == OrderStatus.CANCELLED
            }
            val matchesSearch = q.isEmpty() ||
                order.merchantName.lowercase().contains(q) ||
                order.itemsSummary.lowercase().contains(q) ||
                order.zoneName.lowercase().contains(q)
            matchesStatus && matchesSearch
        }
    }

    val dateFormatter = remember(lang) {
        val locale = when (lang) {
            AppLanguage.AR -> Locale("ar", "EG")
            AppLanguage.EN -> Locale.ENGLISH
            AppLanguage.RU -> Locale("ru", "RU")
        }
        SimpleDateFormat("dd MMM · HH:mm", locale)
    }

    if (pastOrders.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .testTag("order_history_empty_state"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Text(
                    text = strings.historyEmptyTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.historyEmptyHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onBrowseStores,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("history_browse_stores_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.browseStoresBtn, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        return
    }

    val isDark = LocalIsDarkTheme.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("order_history_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Summary Hero Card
        item {
            val heroGradient = if (isDark) {
                listOf(DarkCoastalContainer, CoastalTeal)
            } else {
                listOf(CoastalTeal, Color(0xFF176C83))
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_hero_card"),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(heroGradient))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = Color(0x2EFFFFFF),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.padding(9.dp).size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.orderHistoryTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.orderHistorySubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFDFF3F8)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HistoryMetricChip(
                                label = strings.historyTotalOrdersLabel,
                                value = "${deliveredOrders.size}",
                                modifier = Modifier.weight(1f)
                            )
                            HistoryMetricChip(
                                label = strings.historyTotalSpentLabel,
                                value = "${totalSpentEgp.roundToInt()} ${strings.egp}",
                                modifier = Modifier.weight(1f)
                            )
                            HistoryMetricChip(
                                label = strings.historyFavoriteStoreLabel,
                                value = topStoreName,
                                modifier = Modifier.weight(1.25f)
                            )
                        }
                    }
                }
            }
        }

        // Search Bar & Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            strings.historySearchHint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = strings.clearFilter)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_search_input")
                )

                val deliveredCount = deliveredOrders.size
                val cancelledCount = pastOrders.count { it.statusEnum() == OrderStatus.CANCELLED }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = statusFilter == HistoryStatusFilter.ALL,
                        onClick = { statusFilter = HistoryStatusFilter.ALL },
                        label = { Text("${strings.historyFilterAll} (${pastOrders.size})") },
                        modifier = Modifier.testTag("history_filter_all")
                    )
                    FilterChip(
                        selected = statusFilter == HistoryStatusFilter.DELIVERED,
                        onClick = { statusFilter = HistoryStatusFilter.DELIVERED },
                        label = { Text("${strings.historyFilterDelivered} ($deliveredCount)") },
                        modifier = Modifier.testTag("history_filter_delivered")
                    )
                    FilterChip(
                        selected = statusFilter == HistoryStatusFilter.CANCELLED,
                        onClick = { statusFilter = HistoryStatusFilter.CANCELLED },
                        label = { Text("${strings.historyFilterCancelled} ($cancelledCount)") },
                        modifier = Modifier.testTag("history_filter_cancelled")
                    )
                }
            }
        }

        if (filteredHistory.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = strings.historyNoMatchesTitle,
                            style = MaterialTheme.typography.titleSmall
                        )
                        OutlinedButton(onClick = {
                            searchQuery = ""
                            statusFilter = HistoryStatusFilter.ALL
                        }) {
                            Text(strings.clearFilter)
                        }
                    }
                }
            }
        } else {
            items(filteredHistory, key = { it.id }) { order ->
                OrderHistoryCard(
                    order = order,
                    lang = lang,
                    strings = strings,
                    formattedDate = order.createdAt?.toDate()?.let { dateFormatter.format(it) },
                    onSelectDetails = { onSelectOrder(order.id) },
                    onRateOrder = { stars -> onRateOrder(order.id, stars) },
                    onReorder = { onReorder(order) }
                )
            }
        }
    }
}

@Composable
private fun HistoryMetricChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0x24FFFFFF),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD5EFF5),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderHistoryCard(
    order: DeliveryOrder,
    lang: AppLanguage,
    strings: DabaaStrings,
    formattedDate: String?,
    onSelectDetails: () -> Unit,
    onRateOrder: (Int) -> Unit,
    onReorder: () -> Unit
) {
    val st = order.statusEnum()
    val parsedItems = remember(order.itemsSummary) {
        val matches = Regex("""(\d+x\s+.+?)(?=,\s*\d+x\s+|$)""")
            .findAll(order.itemsSummary)
            .map { it.value.trim() }
            .toList()
        if (matches.isNotEmpty()) matches else listOf(order.itemsSummary)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_order_card_${order.id}")
            .clickable(onClick = onSelectDetails),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = order.merchantName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = order.zoneName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (formattedDate != null) {
                            Text(
                                text = "·",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(
                    text = strings.orderStatusLabel(st, lang),
                    bgColor = if (st == OrderStatus.DELIVERED) {
                        StatusSuccessContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    fgColor = if (st == OrderStatus.DELIVERED) {
                        StatusSuccess
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    }
                )
            }

            // Ordered Items Chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                parsedItems.forEach { itemLabel ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = itemLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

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
                        imageVector = Icons.Default.Payments,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${strings.paymentLabel(order.paymentEnum(), lang)} · ${strings.handoffLabel(order.handoffEnum(), lang)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${order.totalCustomerEgp.roundToInt()} ${strings.egp}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            if (st == OrderStatus.DELIVERED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (order.ratingStars > 0L) {
                            "${strings.ratedLabel}: ${order.ratingStars}/5"
                        } else {
                            strings.rateOrder
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row {
                        (1..5).forEach { star ->
                            IconButton(
                                onClick = { onRateOrder(star) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = if (star <= order.ratingStars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "Rate $star",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSelectDetails,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("history_details_btn_${order.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.viewReceiptBtn, maxLines = 1)
                }

                Button(
                    onClick = onReorder,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1.35f)
                        .height(48.dp)
                        .testTag("reorder_btn_${order.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.reorderBtn,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
