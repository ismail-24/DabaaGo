package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DabaaSeedCatalog
import com.example.model.AppLanguage
import com.example.model.BatchRunStatus
import com.example.model.CartItem
import com.example.model.FathallaBatchRun
import com.example.model.MenuItem
import com.example.model.Merchant
import com.example.model.MerchantCategory
import com.example.model.OwnershipType
import com.example.model.ReviewTargetType
import com.example.model.StoreReview
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.CoastalTeal
import com.example.ui.theme.DarkAmber
import com.example.ui.theme.DarkCoastalContainer
import com.example.ui.theme.DarkTerracottaContainer
import com.example.ui.theme.DesertAmber
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import com.example.ui.theme.Terracotta
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun StoreDetailsScreen(
    merchant: Merchant,
    lang: AppLanguage,
    strings: DabaaStrings,
    selectedZoneId: String,
    menuItems: List<MenuItem>,
    batchRuns: List<FathallaBatchRun>,
    selectedBatchRun: FathallaBatchRun?,
    cartMerchant: Merchant?,
    cartItems: List<CartItem>,
    reviews: List<StoreReview> = emptyList(),
    isBusy: Boolean = false,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onSelectBatchRun: (FathallaBatchRun) -> Unit,
    onAddToCart: (Merchant, MenuItem, FathallaBatchRun?) -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onOpenCart: () -> Unit,
    onSubmitReview: (menuItemId: String, targetType: ReviewTargetType, targetName: String, stars: Int, comment: String, onDone: () -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onMarkReviewHelpful: (String) -> Unit = {},
    onDeleteReview: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    var storeSearch by remember(merchant.id) { mutableStateOf("") }
    var selectedAisle by remember(merchant.id) { mutableStateOf<String?>(null) }
    var reviewFilter by remember(merchant.id) { mutableStateOf(ReviewFilter.ALL) }
    var showReviewDialog by remember(merchant.id) { mutableStateOf(false) }
    var reviewInitialProduct by remember(merchant.id) { mutableStateOf<MenuItem?>(null) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val requiresApproval = merchant.ownershipEnum() == OwnershipType.REQUIRES_APPROVAL
    val isOpen = merchant.openForOrders && !requiresApproval
    val isFathalla = merchant.categoryEnum() == MerchantCategory.FATHALLA_BATCH
    val activeZone = remember(selectedZoneId, merchant.zoneId, isFathalla) {
        if (isFathalla) DabaaSeedCatalog.zoneById("sidi_abdel_rahman")
        else DabaaSeedCatalog.zoneById(selectedZoneId)
    }
    val openBatchRuns = remember(batchRuns) {
        batchRuns.filter { it.statusEnum() == BatchRunStatus.OPEN && it.remainingSlots() > 0L }
    }

    val storeItems = remember(menuItems, merchant.id) {
        menuItems.filter { it.merchantId == merchant.id && it.available }
    }

    val storeReviews = remember(reviews, merchant.id) {
        reviews.filter { it.merchantId == merchant.id }
    }
    val liveStoreRating = remember(storeReviews, merchant.rating) {
        if (storeReviews.isNotEmpty()) {
            (storeReviews.map { it.ratingStars }.average() * 10.0).roundToInt() / 10.0
        } else {
            merchant.rating
        }
    }
    val storeOnlyReviewsCount = remember(storeReviews) {
        storeReviews.count { it.targetTypeEnum() == ReviewTargetType.STORE }
    }
    val productOnlyReviewsCount = remember(storeReviews) {
        storeReviews.count { it.targetTypeEnum() == ReviewTargetType.PRODUCT }
    }
    val filteredReviews = remember(storeReviews, reviewFilter) {
        when (reviewFilter) {
            ReviewFilter.ALL -> storeReviews
            ReviewFilter.STORE -> storeReviews.filter { it.targetTypeEnum() == ReviewTargetType.STORE }
            ReviewFilter.PRODUCT -> storeReviews.filter { it.targetTypeEnum() == ReviewTargetType.PRODUCT }
        }
    }

    val aisleKeys = remember(storeItems, merchant.category) {
        storeItems.map { classifyMenuItemAisle(it, merchant.categoryEnum()) }.distinct()
    }

    val filteredItems = remember(storeItems, storeSearch, selectedAisle, merchant.category) {
        val q = storeSearch.trim().lowercase()
        storeItems.filter { item ->
            val aisle = classifyMenuItemAisle(item, merchant.categoryEnum())
            val matchesAisle = selectedAisle == null || aisle == selectedAisle
            val matchesQuery = q.isEmpty() ||
                item.nameAr.lowercase().contains(q) ||
                item.nameEn.lowercase().contains(q) ||
                item.nameRu.lowercase().contains(q)
            matchesAisle && matchesQuery
        }
    }

    val groupedItems = remember(filteredItems, merchant.category) {
        filteredItems.groupBy { classifyMenuItemAisle(it, merchant.categoryEnum()) }
    }

    val heroImageRes = when (merchant.categoryEnum()) {
        MerchantCategory.FATHALLA_BATCH -> R.drawable.img_fathalla_run
        MerchantCategory.RESTAURANT, MerchantCategory.BAKERY_WATER -> R.drawable.img_local_kitchen
        MerchantCategory.SUPERMARKET, MerchantCategory.PHARMACY -> R.drawable.img_dabaa_hero
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("store_details_screen")
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (cartItems.isNotEmpty()) 104.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Store Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(224.dp)
                ) {
                    Image(
                        painter = painterResource(id = heroImageRes),
                        contentDescription = merchant.localizedName(lang),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x8808232C), Color(0x2208232C), Color(0xE6092A34))
                                )
                            )
                    )

                    // Top Navigation & Trilingual Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("store_back_button")
                                .clickable(onClick = onBack),
                            shape = CircleShape,
                            color = Color(0xAA092A34)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.backLabel,
                                tint = Color.White,
                                modifier = Modifier.padding(10.dp).size(22.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AppLanguage.entries.forEach { entry ->
                                val selected = entry == lang
                                Surface(
                                    modifier = Modifier
                                        .testTag("store_lang_${entry.code.lowercase()}")
                                        .clickable { onLanguageChange(entry) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) Color.White else Color(0x88092A34)
                                ) {
                                    Text(
                                        text = entry.code,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) CoastalTeal else Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Store Summary Overlay
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = strings.categoryLabel(merchant.categoryEnum(), lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            StatusPill(
                                text = when {
                                    requiresApproval -> strings.approvalRequiredLabel
                                    merchant.openForOrders -> strings.openLabel
                                    else -> strings.closedLabel
                                },
                                bgColor = when {
                                    requiresApproval -> StatusWarningContainer
                                    merchant.openForOrders -> StatusSuccessContainer
                                    else -> MaterialTheme.colorScheme.errorContainer
                                },
                                fgColor = when {
                                    requiresApproval -> StatusWarning
                                    merchant.openForOrders -> StatusSuccess
                                    else -> MaterialTheme.colorScheme.onErrorContainer
                                }
                            )
                        }
                        Text(
                            text = merchant.localizedName(lang),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
                                Text(" $liveStoreRating (${storeReviews.size})", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFFD5EFF5), modifier = Modifier.size(15.dp))
                                Text(" ${merchant.prepMinutes} ${strings.mins}", color = Color(0xFFD5EFF5), style = MaterialTheme.typography.labelMedium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFD5EFF5), modifier = Modifier.size(15.dp))
                                Text(
                                    text = " ${activeZone.deliveryFeeEgp.roundToInt()} ${strings.egp}",
                                    color = Color(0xFFD5EFF5),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            // Store Closed / Approval Pending Warning
            if (!isOpen) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (requiresApproval) StatusWarningContainer else MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (requiresApproval) StatusWarning else MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = if (requiresApproval) strings.storeApprovalNotice else strings.storeClosedNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (requiresApproval) StatusWarning else MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // Store Meta Info Strip
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isFathalla) Icons.Default.LocalShipping else Icons.Default.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = activeZone.localizedName(lang),
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = activeZone.localizedAccessNote(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${strings.deliveryFeeFromZone}: ${activeZone.deliveryFeeEgp.roundToInt()} ${strings.egp}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Store Rating Summary & Quick Review Action
            item {
                StoreRatingSummaryCard(
                    averageRating = liveStoreRating,
                    totalCount = storeReviews.size,
                    strings = strings,
                    onWriteStoreReview = {
                        reviewInitialProduct = null
                        showReviewDialog = true
                    },
                    onScrollToReviews = {
                        coroutineScope.launch {
                            val totalItemsBeforeReviews = 4 +
                                (if (!isOpen) 1 else 0) +
                                (if (isFathalla && openBatchRuns.isNotEmpty()) 1 else 0) +
                                (if (groupedItems.isEmpty()) 1 else groupedItems.values.sumOf { it.size + 1 })
                            listState.animateScrollToItem(totalItemsBeforeReviews.coerceAtLeast(0))
                        }
                    }
                )
            }

            // Fathalla Batch Departure Selector
            if (isFathalla && openBatchRuns.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.selectBatchRunLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            openBatchRuns.forEach { run ->
                                val isRunSelected = (selectedBatchRun?.id ?: openBatchRuns.first().id) == run.id
                                Card(
                                    modifier = Modifier
                                        .width(210.dp)
                                        .testTag("store_batch_run_${run.id}")
                                        .clickable { onSelectBatchRun(run) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isRunSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                    ),
                                    border = if (isRunSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${strings.nextDeparture}: ${run.departureWindow}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${run.deliveryFeePerOrderEgp.roundToInt()} ${strings.egp}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.secondary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "${run.remainingSlots()} ${strings.slotsLeftSuffix}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        LinearProgressIndicator(
                                            progress = {
                                                (run.bookedSlots.toFloat() / run.maxSlots.coerceAtLeast(1L).toFloat())
                                                    .coerceIn(0f, 1f)
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // In-Store Search & Departments (Aisles)
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = storeSearch,
                        onValueChange = { storeSearch = it },
                        placeholder = { Text(strings.searchInStoreHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (storeSearch.isNotEmpty()) {
                                IconButton(onClick = { storeSearch = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = strings.clearFilter)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("store_search_input")
                    )

                    if (aisleKeys.isNotEmpty()) {
                        Text(
                            text = strings.storeDepartmentsLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedAisle == null,
                                onClick = { selectedAisle = null },
                                label = { Text(strings.allCategories) },
                                modifier = Modifier.testTag("store_aisle_all")
                            )
                            aisleKeys.forEach { aisleKey ->
                                FilterChip(
                                    selected = selectedAisle == aisleKey,
                                    onClick = {
                                        selectedAisle = if (selectedAisle == aisleKey) null else aisleKey
                                    },
                                    label = { Text(strings.storeAisleLabel(aisleKey, lang)) },
                                    modifier = Modifier.testTag("store_aisle_${aisleKey.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            if (groupedItems.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = strings.noProductsInStore,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // Sectioned Product List
            groupedItems.forEach { (aisleKey, aisleItems) ->
                item(key = "header_$aisleKey") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.storeAisleLabel(aisleKey, lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${aisleItems.size} ${strings.itemsLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                items(aisleItems, key = { it.id }) { item ->
                    val qtyInCart = if (cartMerchant?.id == merchant.id) {
                        cartItems.firstOrNull { it.menuItem.id == item.id }?.quantity ?: 0
                    } else 0
                    val productReviews = storeReviews.filter { it.menuItemId == item.id }
                    val productAvg = if (productReviews.isNotEmpty()) {
                        (productReviews.map { it.ratingStars }.average() * 10.0).roundToInt() / 10.0
                    } else null
                    val isDarkTheme = LocalIsDarkTheme.current
                    val starColor = if (isDarkTheme) DarkAmber else DesertAmber

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("store_product_card_${item.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = item.localizedName(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = item.unitLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (productAvg != null) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = starColor,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = " $productAvg (${productReviews.size})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${item.priceEgp.roundToInt()} ${strings.egp}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (qtyInCart > 0) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { onUpdateCartQty(item.id, -1) },
                                                modifier = Modifier.testTag("dec_item_${item.id}")
                                            ) {
                                                Icon(Icons.Default.Remove, contentDescription = "Decrease")
                                            }
                                            Text(
                                                text = "$qtyInCart",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            IconButton(
                                                onClick = { onUpdateCartQty(item.id, 1) },
                                                modifier = Modifier.testTag("inc_item_${item.id}")
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = "Increase")
                                            }
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            onAddToCart(
                                                merchant,
                                                item,
                                                if (isFathalla) (selectedBatchRun ?: openBatchRuns.firstOrNull()) else null
                                            )
                                        },
                                        enabled = isOpen,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("add_item_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.addToCart)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        reviewInitialProduct = item
                                        showReviewDialog = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("rate_product_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.RateReview,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${strings.rateProductBtn} · ${item.localizedName(lang).take(18)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Customer Ratings & Comments Section
            item(key = "reviews_section_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.reviewsSectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${storeReviews.size} ${strings.reviewsCountSuffix}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    StoreReviewsFilterBar(
                        selectedFilter = reviewFilter,
                        allCount = storeReviews.size,
                        storeCount = storeOnlyReviewsCount,
                        productCount = productOnlyReviewsCount,
                        strings = strings,
                        onSelectFilter = { reviewFilter = it }
                    )
                }
            }

            if (filteredReviews.isEmpty()) {
                item(key = "reviews_empty") {
                    EmptyReviewsCard(strings = strings)
                }
            } else {
                items(filteredReviews, key = { "rev_${it.id}" }) { review ->
                    StoreReviewCard(
                        review = review,
                        strings = strings,
                        onHelpful = { onMarkReviewHelpful(review.id) },
                        onDelete = { onDeleteReview(review.id) }
                    )
                }
            }
        }

        // Persistent Floating Cart Bar inside Store Details
        AnimatedVisibility(
            visible = cartItems.isNotEmpty() && cartMerchant != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            val totalQty = cartItems.sumOf { it.quantity }
            val subtotal = cartItems.sumOf { it.menuItem.priceEgp * it.quantity }
            val isDark = LocalIsDarkTheme.current
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("store_floating_cart_bar")
                    .clickable(onClick = onOpenCart),
                color = if (isDark) DarkTerracottaContainer else Terracotta,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Badge(containerColor = if (isDark) DarkCoastalContainer else CoastalTeal) {
                            Text(
                                text = "$totalQty",
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 5.dp)
                            )
                        }
                        Column {
                            Text(
                                text = strings.viewCartAndCheckout,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${cartMerchant?.localizedName(lang) ?: ""} · $totalQty ${strings.itemsLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFEFE8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${subtotal.roundToInt()} ${strings.egp}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = strings.cartTitle,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        if (showReviewDialog) {
            ReviewComposerDialog(
                merchant = merchant,
                storeItems = storeItems,
                initialProduct = reviewInitialProduct,
                lang = lang,
                strings = strings,
                isBusy = isBusy,
                onDismiss = { showReviewDialog = false },
                onSubmit = { menuItemId, targetType, targetName, stars, comment ->
                    onSubmitReview(menuItemId, targetType, targetName, stars, comment) {
                        showReviewDialog = false
                    }
                }
            )
        }
    }
}

private fun classifyMenuItemAisle(item: MenuItem, category: MerchantCategory): String {
    val text = "${item.nameAr} ${item.nameEn} ${item.nameRu}".lowercase()
    return when {
        text.contains("مياه") || text.contains("water") || text.contains("вод") || text.contains("جالون") -> "WATER_BEVERAGES"
        text.contains("قهوة") || text.contains("شاي") || text.contains("سناكس") || text.contains("coffee") || text.contains("tea") || text.contains("кофе") -> "COFFEE_SNACKS"
        text.contains("لبن") || text.contains("ألبان") || text.contains("جبن") || text.contains("أرز") || text.contains("مكرونة") || text.contains("زيت") ||
            text.contains("dairy") || text.contains("cheese") || text.contains("milk") || text.contains("rice") || text.contains("pasta") ||
            text.contains("сыр") || text.contains("молок") || text.contains("рис") -> "DAIRY_GROCERY"
        text.contains("لحوم") || text.contains("خضار") || text.contains("خضروات") || text.contains("فاكهة") ||
            text.contains("meat") || text.contains("produce") || text.contains("fruit") ||
            text.contains("мяс") || text.contains("овощ") -> "FRESH_PRODUCE"
        text.contains("مخبوزات") || text.contains("فينو") || text.contains("bread") || text.contains("хлеб") -> "BAKERY"
        text.contains("شاورما") || text.contains("ساندوتش") || text.contains("shawarma") || text.contains("wrap") || text.contains("шаурм") -> "SANDWICHES"
        text.contains("فرخة") || text.contains("كفتة") || text.contains("غداء") || text.contains("chicken") || text.contains("kofta") || text.contains("meal") || text.contains("куриц") || text.contains("кебаб") || text.contains("обед") -> "GRILLS_MEALS"
        category == MerchantCategory.PHARMACY -> "PHARMACY_CARE"
        category == MerchantCategory.RESTAURANT -> "GRILLS_MEALS"
        category == MerchantCategory.BAKERY_WATER -> "BAKERY"
        else -> "DAIRY_GROCERY"
    }
}
