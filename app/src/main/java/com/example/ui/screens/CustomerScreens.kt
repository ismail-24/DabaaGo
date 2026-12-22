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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DabaaSeedCatalog
import com.example.model.AppLanguage
import com.example.model.CartItem
import com.example.model.DeliveryOrder
import com.example.model.MenuItem
import com.example.model.Merchant
import com.example.model.MerchantCategory
import com.example.model.OrderStatus
import com.example.model.OwnershipType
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

private enum class CustomerAreaFilter {
    ALL,
    DABAA_CITY,
    NEW_RESIDENTIAL,
    SIDI_ABDEL_RAHMAN
}

@Composable
fun CustomerExploreScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    selectedZoneId: String,
    selectedCategory: MerchantCategory?,
    searchQuery: String,
    merchants: List<Merchant>,
    menuItems: List<MenuItem>,
    cartMerchant: Merchant?,
    cartItems: List<CartItem>,
    reviews: List<StoreReview> = emptyList(),
    orders: List<DeliveryOrder> = emptyList(),
    selectedBatchRunId: String? = null,
    isBusy: Boolean = false,
    onLanguageChange: (AppLanguage) -> Unit,
    onZoneChange: (String) -> Unit,
    onCategoryChange: (MerchantCategory?) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectBatchRun: (String?) -> Unit = {},
    onAddToCart: (Merchant, MenuItem) -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onOpenCart: () -> Unit,
    onSubmitReview: (merchantId: String, menuItemId: String, targetType: ReviewTargetType, targetName: String, stars: Int, comment: String, onDone: () -> Unit) -> Unit = { _, _, _, _, _, _, _ -> },
    onMarkReviewHelpful: (String) -> Unit = {},
    onDeleteReview: (String, String) -> Unit = { _, _ -> }
) {
    var activeStoreId by remember { mutableStateOf<String?>(null) }
    var areaFilter by remember { mutableStateOf(CustomerAreaFilter.ALL) }
    var selectedItemAisle by remember { mutableStateOf<String?>(null) }
    var sortByLowestPrice by remember { mutableStateOf(false) }
    var showAllCatalogItems by remember { mutableStateOf(false) }
    val activeStore = remember(activeStoreId, merchants) {
        activeStoreId?.let { id -> merchants.firstOrNull { it.id == id } }
    }

    val activeZone = remember(selectedZoneId) { DabaaSeedCatalog.zoneById(selectedZoneId) }
    val filteredMerchants = remember(merchants, selectedCategory, searchQuery, menuItems, areaFilter) {
        val q = searchQuery.trim().lowercase()
        merchants.filter { m ->
            val matchesArea = when (areaFilter) {
                CustomerAreaFilter.ALL -> true
                CustomerAreaFilter.DABAA_CITY -> m.zoneId == "dabaa_center"
                CustomerAreaFilter.NEW_RESIDENTIAL -> m.zoneId == "new_residential" || m.zoneId == "npp_housing_gate"
                CustomerAreaFilter.SIDI_ABDEL_RAHMAN -> m.zoneId == "sidi_abdel_rahman"
            }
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
            matchesArea && matchesCat && matchesSearch
        }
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
                category = MerchantCategory.SUPERMARKET,
                title = strings.categoryLabel(MerchantCategory.SUPERMARKET, lang),
                subtitle = strings.sectionSubSupermarket,
                icon = Icons.Default.ShoppingBag,
                accentColor = if (isDark) Color(0xFF7ED99A) else Color(0xFF2E6F40),
                containerColor = if (isDark) Color(0xFF133622) else Color(0xFFE6F4EA),
                storeCount = merchants.count { it.categoryEnum() == MerchantCategory.SUPERMARKET }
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

    val openStoresCount = remember(merchants) {
        merchants.count { it.openForOrders && it.ownershipEnum() != OwnershipType.REQUIRES_APPROVAL }
    }

    val reviewsByMerchant = remember(reviews) {
        reviews.groupBy { it.merchantId }
    }

    val featuredMerchants = remember(merchants) {
        merchants
            .filter { it.openForOrders && it.ownershipEnum() != OwnershipType.REQUIRES_APPROVAL }
            .sortedWith(
                compareByDescending<Merchant> {
                    it.zoneId == "dabaa_center" || it.zoneId == "new_residential"
                }.thenByDescending { it.rating }
            )
            .take(5)
    }

    val localDabaaMerchants = remember(merchants) {
        merchants
            .filter {
                it.openForOrders &&
                    it.ownershipEnum() != OwnershipType.REQUIRES_APPROVAL &&
                    (it.zoneId == "dabaa_center" || it.zoneId == "new_residential" || it.zoneId == "npp_housing_gate")
            }
            .sortedByDescending { it.rating }
    }

    val menuItemsByMerchant = remember(menuItems) {
        menuItems.filter { it.available }.groupBy { it.merchantId }
    }

    val availableItemAisles = remember(menuItems, openMerchantsById) {
        val preferredOrder = listOf(
            "GRILLS_MEALS",
            "SANDWICHES",
            "DAIRY_GROCERY",
            "FRESH_PRODUCE",
            "WATER_BEVERAGES",
            "BAKERY",
            "COFFEE_SNACKS",
            "PHARMACY_CARE"
        )
        val present = menuItems.mapNotNull { item ->
            val owner = openMerchantsById[item.merchantId] ?: return@mapNotNull null
            if (!item.available) return@mapNotNull null
            classifyMenuItemAisle(item, owner.categoryEnum())
        }.toSet()
        preferredOrder.filter { it in present }
    }

    val cityCatalogEntries = remember(
        menuItems,
        openMerchantsById,
        areaFilter,
        selectedCategory,
        searchQuery,
        selectedItemAisle,
        sortByLowestPrice
    ) {
        val q = searchQuery.trim().lowercase()
        val raw = menuItems.mapNotNull { item ->
            val owner = openMerchantsById[item.merchantId] ?: return@mapNotNull null
            if (!item.available) return@mapNotNull null
            val matchesArea = when (areaFilter) {
                CustomerAreaFilter.ALL -> true
                CustomerAreaFilter.DABAA_CITY -> owner.zoneId == "dabaa_center"
                CustomerAreaFilter.NEW_RESIDENTIAL -> owner.zoneId == "new_residential" || owner.zoneId == "npp_housing_gate"
                CustomerAreaFilter.SIDI_ABDEL_RAHMAN -> owner.zoneId == "sidi_abdel_rahman"
            }
            val matchesStoreCat = selectedCategory == null || owner.categoryEnum() == selectedCategory
            val aisle = classifyMenuItemAisle(item, owner.categoryEnum())
            val matchesAisle = selectedItemAisle == null || aisle == selectedItemAisle
            val matchesQuery = q.isEmpty() ||
                item.nameAr.lowercase().contains(q) ||
                item.nameEn.lowercase().contains(q) ||
                item.nameRu.lowercase().contains(q) ||
                owner.nameAr.lowercase().contains(q) ||
                owner.nameEn.lowercase().contains(q) ||
                owner.nameRu.lowercase().contains(q)
            if (matchesArea && matchesStoreCat && matchesAisle && matchesQuery) {
                Triple(item, owner, aisle)
            } else {
                null
            }
        }
        if (sortByLowestPrice) raw.sortedBy { it.first.priceEgp } else raw
    }

    if (activeStore != null) {
        StoreDetailsScreen(
            merchant = activeStore,
            lang = lang,
            strings = strings,
            selectedZoneId = selectedZoneId,
            menuItems = menuItems,
            cartMerchant = cartMerchant,
            cartItems = cartItems,
            reviews = reviews,
            isBusy = isBusy,
            onBack = { activeStoreId = null },
            onLanguageChange = onLanguageChange,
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Atmospheric Hero Banner with El Dabaa artwork + Language Switcher
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_welcome_banner"),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_dabaa_hero),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = if (isDark) {
                                            listOf(
                                                Color(0xD9071A21),
                                                Color(0xEC0A2E3A),
                                                Color(0xF50A222B)
                                            )
                                        } else {
                                            listOf(
                                                Color(0xCC0A3A4A),
                                                Color(0xE00F4E60),
                                                Color(0xF00B3D4C)
                                            )
                                        }
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color(0x2EFFFFFF),
                                    shape = RoundedCornerShape(50.dp),
                                    border = BorderStroke(1.dp, Color(0x3DFFFFFF))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Color(0xFFFFD685),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = strings.heroCoveragePill,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Surface(
                                    color = Color(0x331B8A5A),
                                    shape = RoundedCornerShape(50.dp),
                                    border = BorderStroke(1.dp, Color(0x667ED99A))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF6EF3A5))
                                        )
                                        Text(
                                            text = "$openStoresCount ${strings.openStoresNowSuffix}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFE6FFF0),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = strings.homeGreeting,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.storeSectionsSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFD9F1F7)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = Color(0xFFD5EFF5),
                                    modifier = Modifier.size(18.dp)
                                )
                                AppLanguage.entries.forEach { entry ->
                                    val selected = entry == lang
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("home_lang_${entry.code.lowercase()}")
                                            .clickable { onLanguageChange(entry) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) Color.White else Color(0x28FFFFFF),
                                            border = if (selected) null else BorderStroke(1.dp, Color(0x33FFFFFF))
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
            }

            // Zone Picker Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delivery_zone_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = strings.selectZone,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(8.dp).size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.selectZone,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = activeZone.localizedName(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "${strings.deliveryShortLabel} ${activeZone.deliveryFeeEgp.roundToInt()} ${strings.egp}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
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
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "${activeZone.distanceLabel} · ${activeZone.localizedAccessNote(lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Fathalla Market Scheduled Batch Trips (رحلات فتح الله المجمعة)
            if (searchQuery.isBlank() && selectedCategory == null) {
                item {
                    val fathallaMerchant = remember(merchants) {
                        merchants.firstOrNull {
                            it.id == "m_fathalla_km136" &&
                                it.openForOrders &&
                                it.ownershipEnum() != OwnershipType.REQUIRES_APPROVAL
                        }
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("fathalla_batch_section")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsBus,
                                    contentDescription = strings.fathallaBatchSectionTitle,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.fathallaBatchSectionTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = strings.fathallaBatchSectionSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .testTag("fathalla_batch_runs_carousel"),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DabaaSeedCatalog.fathallaBatchRuns.forEach { run ->
                                val isSelected = selectedBatchRunId == run.id
                                val bookedCount = remember(orders, run.id) {
                                    orders.count {
                                        it.batchRunId == run.id && it.statusEnum() != OrderStatus.CANCELLED
                                    }
                                }
                                val progress = (bookedCount.toFloat() / run.capacitySpots.coerceAtLeast(1).toFloat())
                                    .coerceIn(0f, 1f)

                                Card(
                                    modifier = Modifier
                                        .width(276.dp)
                                        .testTag("fathalla_batch_card_${run.id}")
                                        .clickable {
                                            onSelectBatchRun(run.id)
                                            if (fathallaMerchant != null) {
                                                activeStoreId = fathallaMerchant.id
                                            }
                                        },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        }
                                    ),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                        }
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp)
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(84.dp)
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_fathalla_run),
                                                contentDescription = run.localizedTitle(lang),
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                Color(0x55000000),
                                                                Color(0xC00A303C)
                                                            )
                                                        )
                                                    )
                                            )
                                            Surface(
                                                color = Color(0xCCFFFFFF),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(8.dp)
                                            ) {
                                                Text(
                                                    text = strings.fathallaBatchBadge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CoastalTeal,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            Surface(
                                                color = Color(0xDD0B4F6C),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Schedule,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = "${strings.fathallaBatchDepartureLabel}: ${run.departureTimeLabel}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = run.localizedTitle(lang),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = run.localizedRoute(lang),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    color = StatusSuccessContainer,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = "${run.batchFeeEgp.roundToInt()} ${strings.egp} · ${strings.fathallaBatchSavingsNote}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = StatusSuccess,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "$bookedCount/${run.capacitySpots} ${strings.fathallaBatchBookedCountSuffix}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                LinearProgressIndicator(
                                                    progress = { progress },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(4.dp))
                                                )
                                            }

                                            if (isSelected) {
                                                OutlinedButton(
                                                    onClick = {
                                                        if (fathallaMerchant != null) {
                                                            activeStoreId = fathallaMerchant.id
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                        .testTag("fathalla_batch_select_${run.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = strings.fathallaBatchSelectedBtn,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            } else {
                                                Button(
                                                    onClick = {
                                                        onSelectBatchRun(run.id)
                                                        if (fathallaMerchant != null) {
                                                            activeStoreId = fathallaMerchant.id
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(48.dp)
                                                        .testTag("fathalla_batch_select_${run.id}")
                                                ) {
                                                    Text(
                                                        text = strings.fathallaBatchBookBtn,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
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

            // El Dabaa Local Stores Spotlight (متاجر الضبعة المحلية)
            if (localDabaaMerchants.isNotEmpty() && searchQuery.isBlank() && selectedCategory == null) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("local_dabaa_stores_section")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = strings.localDabaaStoresTitle,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.localDabaaStoresTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = strings.localDabaaStoresSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .testTag("local_dabaa_stores_carousel"),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            localDabaaMerchants.forEach { merchant ->
                                val merchantZone = DabaaSeedCatalog.zoneById(merchant.zoneId)
                                val storeProducts = menuItemsByMerchant[merchant.id].orEmpty()
                                val minPrice = storeProducts.minOfOrNull { it.priceEgp }
                                val previewItems = storeProducts.take(2)
                                val merchantReviews = reviewsByMerchant[merchant.id].orEmpty()
                                val liveRating = if (merchantReviews.isNotEmpty()) {
                                    (merchantReviews.map { it.ratingStars }.average() * 10.0).roundToInt() / 10.0
                                } else {
                                    merchant.rating
                                }

                                Card(
                                    modifier = Modifier
                                        .width(262.dp)
                                        .testTag("local_store_card_${merchant.id}")
                                        .clickable { activeStoreId = merchant.id },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
                                    shape = RoundedCornerShape(20.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            MerchantThumb(merchant)
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    text = merchant.localizedName(lang),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = strings.categoryLabel(merchant.categoryEnum(), lang),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Star,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.tertiary,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = "$liveRating",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Text(
                                                        text = "· ${merchant.prepMinutes} ${strings.mins}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = merchantZone.localizedName(lang),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                            if (minPrice != null) {
                                                Surface(
                                                    color = StatusSuccessContainer,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = "${strings.startingFromPricePrefix} ${minPrice.roundToInt()} ${strings.egp}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = StatusSuccess,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }

                                        if (previewItems.isNotEmpty()) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    previewItems.forEach { preview ->
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = preview.localizedName(lang),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                text = "${preview.priceEgp.roundToInt()} ${strings.egp}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.secondary,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${storeProducts.size} ${strings.itemsLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = strings.browseProductsAction,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(13.dp)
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

            // Featured Stores Carousel in El Dabaa & New Residential City
            if (featuredMerchants.isNotEmpty() && searchQuery.isBlank() && selectedCategory == null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = strings.featuredStoresTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .testTag("featured_stores_carousel"),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            featuredMerchants.forEach { merchant ->
                                val merchantZone = DabaaSeedCatalog.zoneById(merchant.zoneId)
                                val merchantReviews = reviewsByMerchant[merchant.id].orEmpty()
                                val liveRating = if (merchantReviews.isNotEmpty()) {
                                    (merchantReviews.map { it.ratingStars }.average() * 10.0).roundToInt() / 10.0
                                } else {
                                    merchant.rating
                                }
                                FeaturedMerchantCard(
                                    merchant = merchant,
                                    lang = lang,
                                    strings = strings,
                                    zoneName = merchantZone.localizedName(lang),
                                    deliveryFee = merchantZone.deliveryFeeEgp,
                                    liveRating = liveRating,
                                    onClick = { activeStoreId = merchant.id }
                                )
                            }
                        }
                    }
                }
            }

            // Available Store Sections Grid (Supermarkets, Local Restaurants, Water & Bakery, Pharmacies)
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

                    // Symmetrical 2x2 grid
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
                        }
                    }
                }
            }

            // City Products & Prices Catalog by Item Categories (دليل المنتجات والأسعار وتصنيفات السلع)
            if (availableItemAisles.isNotEmpty()) {
                item {
                    val displayedEntries = if (showAllCatalogItems || selectedItemAisle != null || searchQuery.isNotBlank()) {
                        cityCatalogEntries
                    } else {
                        cityCatalogEntries.take(6)
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("city_products_catalog_section")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalOffer,
                                    contentDescription = strings.cityProductsCatalogTitle,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.cityProductsCatalogTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = strings.cityProductsCatalogSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.itemCategoriesFilterLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FilterChip(
                                selected = sortByLowestPrice,
                                onClick = { sortByLowestPrice = !sortByLowestPrice },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.SwapVert,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(strings.sortLowestPriceLabel) },
                                modifier = Modifier.testTag("catalog_sort_price_chip")
                            )
                        }

                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .testTag("item_categories_chips_row"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedItemAisle == null,
                                onClick = { selectedItemAisle = null },
                                label = { Text("${strings.allCategories} (${cityCatalogEntries.size})") },
                                modifier = Modifier.testTag("item_cat_all")
                            )
                            availableItemAisles.forEach { aisleKey ->
                                FilterChip(
                                    selected = selectedItemAisle == aisleKey,
                                    onClick = {
                                        selectedItemAisle = if (selectedItemAisle == aisleKey) null else aisleKey
                                    },
                                    label = { Text(strings.storeAisleLabel(aisleKey, lang)) },
                                    modifier = Modifier.testTag("item_cat_${aisleKey.lowercase()}")
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            displayedEntries.forEach { (item, owner, aisleKey) ->
                                val qtyInCart = if (cartMerchant?.id == owner.id) {
                                    cartItems.firstOrNull { it.menuItem.id == item.id }?.quantity ?: 0
                                } else 0

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("catalog_product_card_${item.id}"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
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
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = strings.storeAisleLabel(aisleKey, lang),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.secondary,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Surface(
                                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .clickable { activeStoreId = owner.id }
                                                ) {
                                                    Text(
                                                        text = owner.localizedName(lang),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = item.localizedName(lang),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = "${item.priceEgp.roundToInt()} ${strings.egp}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (item.unitLabel.isNotBlank()) {
                                                    Text(
                                                        text = "· ${item.unitLabel}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }

                                        if (qtyInCart > 0) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                                shape = RoundedCornerShape(14.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = { onUpdateCartQty(item.id, -1) },
                                                        modifier = Modifier.testTag("catalog_dec_${item.id}")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Remove,
                                                            contentDescription = "Decrease"
                                                        )
                                                    }
                                                    Text(
                                                        text = "$qtyInCart",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    IconButton(
                                                        onClick = { onUpdateCartQty(item.id, 1) },
                                                        modifier = Modifier.testTag("catalog_inc_${item.id}")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Add,
                                                            contentDescription = "Increase"
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Button(
                                                onClick = { onAddToCart(owner, item) },
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("catalog_add_${item.id}")
                                            ) {
                                                Text(
                                                    text = strings.addToCart,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (cityCatalogEntries.size > 6 && selectedItemAisle == null && searchQuery.isBlank()) {
                            OutlinedButton(
                                onClick = { showAllCatalogItems = !showAllCatalogItems },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("catalog_toggle_show_all")
                            ) {
                                Text(
                                    text = if (showAllCatalogItems) {
                                        strings.showFewerProductsBtn
                                    } else {
                                        "${strings.showAllProductsBtn} (${cityCatalogEntries.size})"
                                    }
                                )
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
                                                    onClick = { onAddToCart(owner, item) },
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

            // Search & Area + Category Directory Header
            item {
                val dabaaCount = remember(merchants) { merchants.count { it.zoneId == "dabaa_center" } }
                val newResCount = remember(merchants) {
                    merchants.count { it.zoneId == "new_residential" || it.zoneId == "npp_housing_gate" }
                }
                val sidiCount = remember(merchants) {
                    merchants.count { it.zoneId == "sidi_abdel_rahman" }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.availableStoresTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.areaFilterTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = areaFilter == CustomerAreaFilter.ALL,
                            onClick = { areaFilter = CustomerAreaFilter.ALL },
                            label = { Text("${strings.areaFilterAll} (${merchants.size})") },
                            modifier = Modifier.testTag("area_filter_all")
                        )
                        FilterChip(
                            selected = areaFilter == CustomerAreaFilter.DABAA_CITY,
                            onClick = { areaFilter = CustomerAreaFilter.DABAA_CITY },
                            label = { Text("${strings.areaFilterDabaaCity} ($dabaaCount)") },
                            modifier = Modifier.testTag("area_filter_dabaa")
                        )
                        FilterChip(
                            selected = areaFilter == CustomerAreaFilter.NEW_RESIDENTIAL,
                            onClick = { areaFilter = CustomerAreaFilter.NEW_RESIDENTIAL },
                            label = { Text("${strings.areaFilterNewResidential} ($newResCount)") },
                            modifier = Modifier.testTag("area_filter_new_residential")
                        )
                        FilterChip(
                            selected = areaFilter == CustomerAreaFilter.SIDI_ABDEL_RAHMAN,
                            onClick = { areaFilter = CustomerAreaFilter.SIDI_ABDEL_RAHMAN },
                            label = { Text("${strings.areaFilterSidi} ($sidiCount)") },
                            modifier = Modifier.testTag("area_filter_sidi")
                        )
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text(strings.searchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = strings.clearFilter)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ),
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
                        MerchantCategory.entries
                            .filter { it != MerchantCategory.FATHALLA_BATCH }
                            .forEach { cat ->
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
                                areaFilter = CustomerAreaFilter.ALL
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
                val merchantReviews = reviewsByMerchant[merchant.id].orEmpty()
                val liveRating = if (merchantReviews.isNotEmpty()) {
                    (merchantReviews.map { it.ratingStars }.average() * 10.0).roundToInt() / 10.0
                } else {
                    merchant.rating
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("merchant_card_${merchant.id}")
                        .clickable { activeStoreId = merchant.id },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOpen) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = if (isOpen) 0.24f else 0.14f)
                    ),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isOpen) 2.dp else 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MerchantThumb(merchant)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = merchant.localizedName(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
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

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = strings.categoryLabel(merchant.categoryEnum(), lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = merchantZone.localizedName(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (merchantReviews.isNotEmpty()) " $liveRating (${merchantReviews.size})" else " $liveRating",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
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
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${merchantZone.deliveryFeeEgp.roundToInt()} ${strings.egp}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                if (isOpen) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = strings.browseProductsAction,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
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
    onRateOrder: (String, Int) -> Unit,
    onCancelOrder: ((String) -> Unit)? = null,
    onOpenOrderHistory: (() -> Unit)? = null,
    onReorder: ((DeliveryOrder) -> Unit)? = null,
    merchants: List<Merchant> = emptyList(),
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
            onCancelOrder = onCancelOrder,
            onReorder = onReorder?.let { handler -> { handler(trackedOrder) } },
            merchants = merchants,
            statusAlerts = statusAlerts,
            notificationsEnabled = notificationsEnabled,
            onToggleNotifications = onToggleNotifications,
            onSendTestNotification = onSendTestNotification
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
        if (onOpenOrderHistory != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("orders_open_history_card")
                        .clickable(onClick = onOpenOrderHistory),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = strings.orderHistoryTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.orderHistorySubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = strings.viewOrderHistoryBtn,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if ((st == OrderStatus.DELIVERED || st == OrderStatus.CANCELLED) && onReorder != null) {
                                Button(
                                    onClick = { onReorder(order) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("orders_reorder_${order.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Replay,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.reorderBtn, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            OutlinedButton(
                                onClick = { onSelectOrder(order.id) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("track_order_${order.id}")
                            ) {
                                Text(strings.trackOrderBtn, style = MaterialTheme.typography.labelMedium)
                            }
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
private fun FeaturedMerchantCard(
    merchant: Merchant,
    lang: AppLanguage,
    strings: DabaaStrings,
    zoneName: String,
    deliveryFee: Double,
    liveRating: Double,
    onClick: () -> Unit
) {
    val category = merchant.categoryEnum()
    Card(
        modifier = Modifier
            .width(236.dp)
            .testTag("featured_merchant_${merchant.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                if (merchant.id == "m_fathalla_km136") {
                    Image(
                        painter = painterResource(id = R.drawable.img_fathalla_run),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (category == MerchantCategory.RESTAURANT || category == MerchantCategory.BAKERY_WATER) {
                    Image(
                        painter = painterResource(id = R.drawable.img_local_kitchen),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val icon = when (category) {
                        MerchantCategory.PHARMACY -> Icons.Default.LocalPharmacy
                        MerchantCategory.SUPERMARKET -> Icons.Default.ShoppingBag
                        else -> Icons.Default.Storefront
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.secondaryContainer
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0x88000000))
                            )
                        )
                )

                Surface(
                    color = Color(0xCC0D2329),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC947),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "$liveRating",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    color = Color(0xCCFFFFFF),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = zoneName,
                        style = MaterialTheme.typography.labelSmall,
                        color = CoastalTeal,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = merchant.localizedName(lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${merchant.prepMinutes} ${strings.mins}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${strings.deliveryShortLabel} ${deliveryFee.roundToInt()} ${strings.egp}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun MerchantThumb(merchant: Merchant) {
    val category = merchant.categoryEnum()
    if (merchant.id == "m_fathalla_km136") {
        Image(
            painter = painterResource(id = R.drawable.img_fathalla_run),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(16.dp))
        )
    } else if (category == MerchantCategory.RESTAURANT || category == MerchantCategory.BAKERY_WATER) {
        Image(
            painter = painterResource(id = R.drawable.img_local_kitchen),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(16.dp))
        )
    } else {
        val icon = when (category) {
            MerchantCategory.PHARMACY -> Icons.Default.LocalPharmacy
            MerchantCategory.SUPERMARKET -> Icons.Default.ShoppingBag
            else -> Icons.Default.Storefront
        }
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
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
