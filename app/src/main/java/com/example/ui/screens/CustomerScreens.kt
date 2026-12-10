package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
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
import com.example.model.DeliveryOrder
import com.example.model.FathallaBatchRun
import com.example.model.HandoffMode
import com.example.model.MenuItem
import com.example.model.Merchant
import com.example.model.MerchantCategory
import com.example.model.OrderStatus
import com.example.model.OwnershipType
import com.example.model.PaymentMethod
import com.example.model.ReviewTargetType
import com.example.model.StoreReview
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.CoastalTeal
import com.example.ui.theme.DarkCoastalContainer
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import kotlin.math.roundToInt

@Composable
fun CustomerExploreScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    selectedZoneId: String,
    selectedCategory: MerchantCategory?,
    searchQuery: String,
    merchants: List<Merchant>,
    menuItems: List<MenuItem>,
    batchRuns: List<FathallaBatchRun>,
    cartMerchant: Merchant?,
    cartItems: List<CartItem>,
    selectedBatchRun: FathallaBatchRun?,
    reviews: List<StoreReview> = emptyList(),
    isBusy: Boolean = false,
    onLanguageChange: (AppLanguage) -> Unit,
    onZoneChange: (String) -> Unit,
    onCategoryChange: (MerchantCategory?) -> Unit,
    onSearchChange: (String) -> Unit,
    onAddToCart: (Merchant, MenuItem, FathallaBatchRun?) -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onSelectBatchRun: (FathallaBatchRun?) -> Unit,
    onOpenCart: () -> Unit,
    onSubmitReview: (merchantId: String, menuItemId: String, targetType: ReviewTargetType, targetName: String, stars: Int, comment: String, onDone: () -> Unit) -> Unit = { _, _, _, _, _, _, _ -> },
    onMarkReviewHelpful: (String) -> Unit = {},
    onDeleteReview: (String, String) -> Unit = { _, _ -> }
) {
    var activeStoreId by remember { mutableStateOf<String?>(null) }
    val activeStore = remember(activeStoreId, merchants) {
        activeStoreId?.let { id -> merchants.firstOrNull { it.id == id } }
    }

    val activeZone = remember(selectedZoneId) { DabaaSeedCatalog.zoneById(selectedZoneId) }
    val filteredMerchants = remember(merchants, selectedCategory, searchQuery, menuItems) {
        val q = searchQuery.trim().lowercase()
        merchants.filter { m ->
            val matchesCat = selectedCategory == null || m.categoryEnum() == selectedCategory
            val matchesSearch = q.isEmpty() ||
                m.nameAr.lowercase().contains(q) ||
                m.nameEn.lowercase().contains(q) ||
                m.nameRu.lowercase().contains(q) ||
                menuItems.any { item ->
                    item.merchantId == m.id && (
                        item.nameAr.lowercase().contains(q) ||
                            item.nameEn.lowercase().contains(q) ||
                            item.nameRu.lowercase().contains(q)
                        )
                }
            matchesCat && matchesSearch
        }
    }

    val openBatchRuns = remember(batchRuns) {
        batchRuns.filter { it.statusEnum() == BatchRunStatus.OPEN && it.remainingSlots() > 0L }
    }
    val fathallaMerchant = remember(merchants) {
        merchants.firstOrNull { it.categoryEnum() == MerchantCategory.FATHALLA_BATCH }
    }

    val openMerchantsById = remember(merchants) {
        merchants
            .filter { it.openForOrders && it.ownershipEnum() != OwnershipType.REQUIRES_APPROVAL }
            .associateBy { it.id }
    }

    val waterAndQuickItems = remember(menuItems, openMerchantsById) {
        menuItems.filter { item ->
            val owner = openMerchantsById[item.merchantId] ?: return@filter false
            val isWaterItem = owner.categoryEnum() == MerchantCategory.BAKERY_WATER ||
                item.nameAr.contains("مياه") ||
                item.nameEn.contains("water", ignoreCase = true) ||
                item.nameRu.contains("вод", ignoreCase = true)
            item.available && isWaterItem
        }
    }

    val isDark = LocalIsDarkTheme.current

    val sectionDescriptors = remember(lang, strings, merchants, isDark) {
        listOf(
            HomeSectionDescriptor(
                category = MerchantCategory.FATHALLA_BATCH,
                title = strings.categoryLabel(MerchantCategory.FATHALLA_BATCH, lang),
                subtitle = strings.sectionSubFathalla,
                icon = Icons.Default.LocalShipping,
                accentColor = if (isDark) Color(0xFF7FD2E6) else Color(0xFF0F4E60),
                containerColor = if (isDark) Color(0xFF103744) else Color(0xFFE1F2F6),
                storeCount = merchants.count { it.categoryEnum() == MerchantCategory.FATHALLA_BATCH }
            ),
            HomeSectionDescriptor(
                category = MerchantCategory.RESTAURANT,
                title = strings.categoryLabel(MerchantCategory.RESTAURANT, lang),
                subtitle = strings.sectionSubRestaurants,
                icon = Icons.Default.Restaurant,
                accentColor = if (isDark) Color(0xFFFFB49A) else Color(0xFFC8552D),
                containerColor = if (isDark) Color(0xFF472115) else Color(0xFFFBEAE3),
                storeCount = merchants.count { it.categoryEnum() == MerchantCategory.RESTAURANT }
            ),
            HomeSectionDescriptor(
                category = MerchantCategory.BAKERY_WATER,
                title = strings.categoryLabel(MerchantCategory.BAKERY_WATER, lang),
                subtitle = strings.sectionSubWater,
                icon = Icons.Default.WaterDrop,
                accentColor = if (isDark) Color(0xFF6CD9EE) else Color(0xFF0B6E82),
                containerColor = if (isDark) Color(0xFF0D3A45) else Color(0xFFDFF4F8),
                storeCount = merchants.count { it.categoryEnum() == MerchantCategory.BAKERY_WATER }
            ),
            HomeSectionDescriptor(
                category = MerchantCategory.SUPERMARKET,
                title = strings.categoryLabel(MerchantCategory.SUPERMARKET, lang),
                subtitle = strings.sectionSubSupermarket,
                icon = Icons.Default.ShoppingBag,
                accentColor = if (isDark) Color(0xFF7ED99A) else Color(0xFF2E6F40),
                containerColor = if (isDark) Color(0xFF133622) else Color(0xFFE6F4EA),
                storeCount = merchants.count { it.categoryEnum() == MerchantCategory.SUPERMARKET }
            ),
            HomeSectionDescriptor(
                category = MerchantCategory.PHARMACY,
                title = strings.categoryLabel(MerchantCategory.PHARMACY, lang),
                subtitle = strings.sectionSubPharmacy,
                icon = Icons.Default.LocalPharmacy,
                accentColor = if (isDark) Color(0xFFF5C156) else Color(0xFF8B4B1A),
                containerColor = if (isDark) Color(0xFF3E2912) else Color(0xFFF9EFE2),
                storeCount = merchants.count { it.categoryEnum() == MerchantCategory.PHARMACY }
            )
        )
    }

    if (activeStore != null) {
        StoreDetailsScreen(
            merchant = activeStore,
            lang = lang,
            strings = strings,
            selectedZoneId = selectedZoneId,
            menuItems = menuItems,
            batchRuns = batchRuns,
            selectedBatchRun = selectedBatchRun,
            cartMerchant = cartMerchant,
            cartItems = cartItems,
            reviews = reviews,
            isBusy = isBusy,
            onBack = { activeStoreId = null },
            onLanguageChange = onLanguageChange,
            onSelectBatchRun = { onSelectBatchRun(it) },
            onAddToCart = onAddToCart,
            onUpdateCartQty = onUpdateCartQty,
            onOpenCart = onOpenCart,
            onSubmitReview = { menuItemId, targetType, targetName, stars, comment, onDone ->
                onSubmitReview(activeStore.id, menuItemId, targetType, targetName, stars, comment, onDone)
            },
            onMarkReviewHelpful = onMarkReviewHelpful,
            onDeleteReview = { reviewId -> onDeleteReview(reviewId, activeStore.id) }
        )
    } else {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = if (cartItems.isNotEmpty()) 96.dp else 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Home Welcome & Quick Trilingual Switcher Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_welcome_banner"),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    if (isDark) listOf(DarkCoastalContainer, CoastalTeal)
                                    else listOf(CoastalTeal, Color(0xFF176C83))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.homeGreeting,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = strings.storeSectionsSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFD5EFF5)
                                    )
                                }
                                Surface(
                                    color = Color(0x33FFFFFF),
                                    shape = CircleShape
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = "Language",
                                        tint = Color.White,
                                        modifier = Modifier.padding(10.dp).size(20.dp)
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppLanguage.entries.forEach { entry ->
                                    val selected = entry == lang
                                    Surface(
                                        modifier = Modifier
                                            .testTag("home_lang_${entry.code.lowercase()}")
                                            .clickable { onLanguageChange(entry) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) Color.White else Color(0x28FFFFFF)
                                    ) {
                                        Text(
                                            text = entry.nativeLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) CoastalTeal else Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Zone Picker Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = strings.selectZone,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.selectZone,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${activeZone.deliveryFeeEgp.roundToInt()} ${strings.egp}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DabaaSeedCatalog.zones.forEach { zone ->
                                FilterChip(
                                    selected = zone.id == selectedZoneId,
                                    onClick = { onZoneChange(zone.id) },
                                    label = {
                                        Text("${zone.localizedName(lang)} · ${zone.deliveryFeeEgp.roundToInt()}")
                                    },
                                    modifier = Modifier.testTag("zone_chip_${zone.id}")
                                )
                            }
                        }
                        Text(
                            text = "${activeZone.distanceLabel} · ${activeZone.localizedAccessNote(lang)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Available Store Sections Grid (Fathalla Market, Local Restaurants, Water Delivery, Supermarkets, Pharmacies)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.storeSectionsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (selectedCategory != null) {
                            TextButton(
                                onClick = { onCategoryChange(null) },
                                modifier = Modifier.testTag("clear_section_filter")
                            ) {
                                Text(strings.clearFilter)
                            }
                        }
                    }

                    // 2-column grid rows for clear scannability
                    val rows = sectionDescriptors.chunked(2)
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { section ->
                                StoreSectionCard(
                                    section = section,
                                    selected = selectedCategory == section.category,
                                    countSuffix = strings.storesCountSuffix,
                                    onClick = {
                                        onCategoryChange(
                                            if (selectedCategory == section.category) null else section.category
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) {
                                // Show "All Stores" card to complete the 3x2 grid symmetrically
                                AllSectionsCard(
                                    title = strings.clearFilter,
                                    totalCount = merchants.size,
                                    countSuffix = strings.storesCountSuffix,
                                    selected = selectedCategory == null,
                                    onClick = { onCategoryChange(null) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Fathalla Sidi Abdel Rahman Scheduled Batch Hero Card
            if (fathallaMerchant != null && openBatchRuns.isNotEmpty() &&
                (selectedCategory == null || selectedCategory == MerchantCategory.FATHALLA_BATCH)
            ) {
                item {
                    val featuredRun = openBatchRuns.first()
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fathalla_batch_card")
                            .clickable {
                                onSelectBatchRun(featuredRun)
                                activeStoreId = fathallaMerchant.id
                            },
                        shape = RoundedCornerShape(22.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(136.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_fathalla_run),
                                    contentDescription = strings.fathallaBannerTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0x33000000), Color(0xCC0D3947))
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(14.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondary,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${strings.nextDeparture}: ${featuredRun.departureWindow}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = strings.fathallaBannerTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.fathallaBannerSub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${strings.slotsLabel}: ${featuredRun.bookedSlots} / ${featuredRun.maxSlots}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = {
                                                (featuredRun.bookedSlots.toFloat() / featuredRun.maxSlots.coerceAtLeast(1L).toFloat())
                                                    .coerceIn(0f, 1f)
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            onSelectBatchRun(featuredRun)
                                            activeStoreId = fathallaMerchant.id
                                        },
                                        modifier = Modifier.testTag("order_fathalla_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(strings.orderBatchNow)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Water Delivery & Quick Essentials Strip
            if (waterAndQuickItems.isNotEmpty() && searchQuery.isBlank() &&
                (selectedCategory == null || selectedCategory == MerchantCategory.BAKERY_WATER)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.quickEssentialsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            waterAndQuickItems.forEach { item ->
                                val owner = openMerchantsById[item.merchantId] ?: return@forEach
                                val qtyInCart = if (cartMerchant?.id == owner.id) {
                                    cartItems.firstOrNull { it.menuItem.id == item.id }?.quantity ?: 0
                                } else 0

                                Card(
                                    modifier = Modifier
                                        .width(210.dp)
                                        .testTag("quick_water_card_${item.id}"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = owner.localizedName(lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.localizedName(lang),
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${item.priceEgp.roundToInt()} ${strings.egp}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            if (qtyInCart > 0) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = { onUpdateCartQty(item.id, -1) },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                                                    }
                                                    Text("$qtyInCart", style = MaterialTheme.typography.labelLarge)
                                                    IconButton(
                                                        onClick = { onUpdateCartQty(item.id, 1) },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            } else {
                                                Button(
                                                    onClick = {
                                                        onAddToCart(
                                                            owner,
                                                            item,
                                                            if (owner.categoryEnum() == MerchantCategory.FATHALLA_BATCH) {
                                                                selectedBatchRun ?: openBatchRuns.firstOrNull()
                                                            } else null
                                                        )
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.height(34.dp)
                                                ) {
                                                    Text(strings.addToCart, style = MaterialTheme.typography.labelMedium)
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

            // Search & Directory Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.availableStoresTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text(strings.searchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = strings.clearFilter)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input")
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onCategoryChange(null) },
                            label = { Text(strings.allCategories) },
                            modifier = Modifier.testTag("cat_all")
                        )
                        MerchantCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { onCategoryChange(if (selectedCategory == cat) null else cat) },
                                label = { Text(strings.categoryLabel(cat, lang)) },
                                modifier = Modifier.testTag("cat_${cat.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (filteredMerchants.isEmpty()) {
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
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = strings.noMatchingStores,
                                style = MaterialTheme.typography.titleSmall
                            )
                            OutlinedButton(onClick = {
                                onSearchChange("")
                                onCategoryChange(null)
                            }) {
                                Text(strings.clearFilter)
                            }
                        }
                    }
                }
            }

            // Merchant List
            items(filteredMerchants, key = { it.id }) { merchant ->
                val merchantZone = DabaaSeedCatalog.zoneById(merchant.zoneId)
                val requiresApproval = merchant.ownershipEnum() == OwnershipType.REQUIRES_APPROVAL
                val isOpen = merchant.openForOrders && !requiresApproval
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("merchant_card_${merchant.id}")
                        .clickable {
                            if (merchant.categoryEnum() == MerchantCategory.FATHALLA_BATCH && openBatchRuns.isNotEmpty()) {
                                onSelectBatchRun(selectedBatchRun ?: openBatchRuns.first())
                            }
                            activeStoreId = merchant.id
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOpen) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isOpen) 2.dp else 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MerchantThumb(merchant.categoryEnum())
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = merchant.localizedName(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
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
                                text = "${strings.categoryLabel(merchant.categoryEnum(), lang)} · ${merchantZone.localizedName(lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = " ${merchant.rating}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = " ${merchant.prepMinutes} ${strings.mins}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                if (merchant.multilingualMenu) {
                                    Text(
                                        text = strings.trilingualReady,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Persistent Floating Cart Bar
        AnimatedVisibility(
            visible = cartItems.isNotEmpty() && cartMerchant != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            val totalQty = cartItems.sumOf { it.quantity }
            val subtotal = cartItems.sumOf { it.menuItem.priceEgp * it.quantity }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("floating_cart_bar")
                    .clickable(onClick = onOpenCart),
                color = if (isDark) DarkCoastalContainer else CoastalTeal,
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
                        Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                            Text(
                                text = "$totalQty",
                                color = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = cartMerchant?.localizedName(lang) ?: "",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$totalQty ${strings.itemsLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD5EFF5)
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
    }
    }
}

@Composable
fun CustomerOrdersScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    orders: List<DeliveryOrder>,
    trackedOrderId: String?,
    onSelectOrder: (String) -> Unit,
    onCloseTracking: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onRateOrder: (String, Int) -> Unit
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
            onRateOrder = onRateOrder
        )
        return
    }

    if (orders.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                )
                Text(strings.noOrdersYet, style = MaterialTheme.typography.titleLarge)
                Text(
                    strings.noOrdersHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders, key = { it.id }) { order ->
            val st = order.statusEnum()
            val isActive = st != OrderStatus.DELIVERED && st != OrderStatus.CANCELLED
            val stageIdx = when (st) {
                OrderStatus.PENDING, OrderStatus.ACCEPTED -> 0
                OrderStatus.PREPARING, OrderStatus.READY_FOR_PICKUP -> 1
                OrderStatus.PICKED_UP -> 2
                OrderStatus.DELIVERED -> 3
                OrderStatus.CANCELLED -> -1
            }
            val progress = when (st) {
                OrderStatus.PENDING -> 0.16f
                OrderStatus.ACCEPTED -> 0.32f
                OrderStatus.PREPARING -> 0.52f
                OrderStatus.READY_FOR_PICKUP -> 0.72f
                OrderStatus.PICKED_UP -> 0.88f
                OrderStatus.DELIVERED -> 1.0f
                OrderStatus.CANCELLED -> 0.0f
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_card_${order.id}")
                    .clickable { onSelectOrder(order.id) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = if (isActive) BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)) else null,
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 3.dp else 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isActive) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = strings.activeOrderBannerTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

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
                                OrderStatus.DELIVERED -> StatusSuccessContainer
                                OrderStatus.CANCELLED -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.primaryContainer
                            },
                            fgColor = when (st) {
                                OrderStatus.DELIVERED -> StatusSuccess
                                OrderStatus.CANCELLED -> MaterialTheme.colorScheme.onErrorContainer
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                    }

                    if (st != OrderStatus.CANCELLED) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf(
                                strings.stageReviewTitle,
                                strings.stagePreparingTitle,
                                strings.stageOnTheWayTitle,
                                strings.stageDeliveredTitle
                            ).forEachIndexed { idx, label ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (idx == stageIdx) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        idx < stageIdx -> StatusSuccess
                                        idx == stageIdx -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Text(
                        text = order.itemsSummary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${order.zoneName} · ${strings.handoffLabel(order.handoffEnum(), lang)} · ${strings.paymentLabel(order.paymentEnum(), lang)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.totalLabel}: ${order.totalCustomerEgp.roundToInt()} ${strings.egp}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = { onSelectOrder(order.id) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("track_order_${order.id}")
                        ) {
                            Text(strings.trackOrderBtn, style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    if (st == OrderStatus.DELIVERED) {
                        HorizontalDivider()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (order.ratingStars > 0L) "${strings.ratedLabel}: ${order.ratingStars}/5" else strings.rateOrder,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Row {
                                (1..5).forEach { star ->
                                    IconButton(
                                        onClick = { onRateOrder(order.id, star) },
                                        modifier = Modifier.size(36.dp)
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

@Composable
private fun MerchantThumb(category: MerchantCategory) {
    if (category == MerchantCategory.RESTAURANT || category == MerchantCategory.BAKERY_WATER) {
        Image(
            painter = painterResource(id = R.drawable.img_local_kitchen),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(14.dp))
        )
    } else if (category == MerchantCategory.FATHALLA_BATCH) {
        Image(
            painter = painterResource(id = R.drawable.img_fathalla_run),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(14.dp))
        )
    } else {
        val icon = when (category) {
            MerchantCategory.PHARMACY -> Icons.Default.LocalPharmacy
            MerchantCategory.SUPERMARKET -> Icons.Default.ShoppingBag
            else -> Icons.Default.Storefront
        }
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun StatusPill(text: String, bgColor: Color, fgColor: Color) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fgColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private data class HomeSectionDescriptor(
    val category: MerchantCategory,
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val accentColor: Color,
    val containerColor: Color,
    val storeCount: Int
)

@Composable
private fun StoreSectionCard(
    section: HomeSectionDescriptor,
    selected: Boolean,
    countSuffix: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag("home_section_${section.category.name.lowercase()}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) section.containerColor else MaterialTheme.colorScheme.surface
        ),
        border = if (selected) BorderStroke(1.5.dp, section.accentColor) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 1.dp)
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
                Surface(
                    color = section.containerColor,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = section.icon,
                        contentDescription = section.title,
                        tint = section.accentColor,
                        modifier = Modifier.padding(8.dp).size(22.dp)
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${section.storeCount} $countSuffix",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = section.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = section.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AllSectionsCard(
    title: String,
    totalCount: Int,
    countSuffix: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag("home_section_all")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 1.dp)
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
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(8.dp).size(22.dp)
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "$totalCount $countSuffix",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "DabaaGo",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

