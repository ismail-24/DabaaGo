package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalPharmacy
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
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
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
    isBusy: Boolean,
    onZoneChange: (String) -> Unit,
    onCategoryChange: (MerchantCategory?) -> Unit,
    onSearchChange: (String) -> Unit,
    onAddToCart: (Merchant, MenuItem, FathallaBatchRun?) -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onSelectBatchRun: (FathallaBatchRun?) -> Unit,
    onClearCart: () -> Unit,
    onPlaceOrder: (HandoffMode, PaymentMethod, String) -> Unit
) {
    var activeMerchantForMenu by remember { mutableStateOf<Merchant?>(null) }
    var showCheckoutSheet by remember { mutableStateOf(false) }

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

            // Fathalla Sidi Abdel Rahman Scheduled Batch Hero Card
            if (fathallaMerchant != null && openBatchRuns.isNotEmpty()) {
                item {
                    val featuredRun = openBatchRuns.first()
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fathalla_batch_card")
                            .clickable {
                                onSelectBatchRun(featuredRun)
                                activeMerchantForMenu = fathallaMerchant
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
                                            color = Color.White,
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
                                            activeMerchantForMenu = fathallaMerchant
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

            // Search & Categories
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text(strings.searchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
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

            // Merchant List
            items(filteredMerchants, key = { it.id }) { merchant ->
                val merchantZone = DabaaSeedCatalog.zoneById(merchant.zoneId)
                val requiresApproval = merchant.ownershipEnum() == OwnershipType.REQUIRES_APPROVAL
                val isOpen = merchant.openForOrders && !requiresApproval
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("merchant_card_${merchant.id}")
                        .clickable(enabled = isOpen) {
                            if (merchant.categoryEnum() == MerchantCategory.FATHALLA_BATCH && openBatchRuns.isNotEmpty()) {
                                onSelectBatchRun(selectedBatchRun ?: openBatchRuns.first())
                            }
                            activeMerchantForMenu = merchant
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
                                        else -> StatusError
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
                    .clickable { showCheckoutSheet = true },
                color = MaterialTheme.colorScheme.primary,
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
                                color = Color.White,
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

    // Merchant Menu Modal Bottom Sheet
    val currentMenuMerchant = activeMerchantForMenu
    if (currentMenuMerchant != null) {
        val itemsForMerchant = remember(menuItems, currentMenuMerchant.id) {
            menuItems.filter { it.merchantId == currentMenuMerchant.id && it.available }
        }
        ModalBottomSheet(onDismissRequest = { activeMerchantForMenu = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = currentMenuMerchant.localizedName(lang),
                    style = MaterialTheme.typography.headlineSmall
                )
                if (currentMenuMerchant.categoryEnum() == MerchantCategory.FATHALLA_BATCH && openBatchRuns.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        openBatchRuns.forEach { run ->
                            FilterChip(
                                selected = selectedBatchRun?.id == run.id,
                                onClick = { onSelectBatchRun(run) },
                                label = { Text("${run.departureWindow} (${run.remainingSlots()} left)") }
                            )
                        }
                    }
                }

                HorizontalDivider()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsForMerchant.forEach { item ->
                        val qtyInCart = if (cartMerchant?.id == currentMenuMerchant.id) {
                            cartItems.firstOrNull { it.menuItem.id == item.id }?.quantity ?: 0
                        } else 0

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.localizedName(lang),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${item.priceEgp.roundToInt()} ${strings.egp} · ${item.unitLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (qtyInCart > 0) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onUpdateCartQty(item.id, -1) }) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease")
                                        }
                                        Text("$qtyInCart", style = MaterialTheme.typography.titleSmall)
                                        IconButton(onClick = { onUpdateCartQty(item.id, 1) }) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase")
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            onAddToCart(
                                                currentMenuMerchant,
                                                item,
                                                if (currentMenuMerchant.categoryEnum() == MerchantCategory.FATHALLA_BATCH) {
                                                    selectedBatchRun ?: openBatchRuns.firstOrNull()
                                                } else null
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("add_item_${item.id}")
                                    ) {
                                        Text(strings.addToCart)
                                    }
                                }
                            }
                        }
                    }
                    if (cartItems.isNotEmpty() && cartMerchant?.id == currentMenuMerchant.id) {
                        Button(
                            onClick = {
                                activeMerchantForMenu = null
                                showCheckoutSheet = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text(strings.cartTitle)
                        }
                    }
                }
            }
        }
    }

    // Checkout Sheet
    if (showCheckoutSheet && cartMerchant != null && cartItems.isNotEmpty()) {
        val isFathalla = cartMerchant.categoryEnum() == MerchantCategory.FATHALLA_BATCH
        var handoffMode by remember {
            mutableStateOf(if (isFathalla) HandoffMode.FATHALLA_BATCH else activeZone.defaultHandoffMode)
        }
        var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH) }
        var notes by remember { mutableStateOf("") }

        val subtotal = cartItems.sumOf { it.menuItem.priceEgp * it.quantity }
        val deliveryFee = if (isFathalla) (selectedBatchRun?.deliveryFeePerOrderEgp ?: 55.0) else activeZone.deliveryFeeEgp
        val serviceFee = if (isFathalla) (subtotal * 0.05).coerceAtLeast(10.0) else 5.0
        val total = subtotal + deliveryFee + serviceFee

        ModalBottomSheet(onDismissRequest = { showCheckoutSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.cartTitle, style = MaterialTheme.typography.headlineSmall)
                    TextButton(onClick = {
                        onClearCart()
                        showCheckoutSheet = false
                    }) {
                        Text(strings.clearCart)
                    }
                }

                cartItems.forEach { ci ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${ci.quantity}× ${ci.menuItem.localizedName(lang)}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${(ci.menuItem.priceEgp * ci.quantity).roundToInt()} ${strings.egp}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                HorizontalDivider()
                FeeRow(strings.subtotalLabel, "${subtotal.roundToInt()} ${strings.egp}")
                FeeRow(strings.deliveryFeeLabel, "${deliveryFee.roundToInt()} ${strings.egp}")
                FeeRow(strings.serviceFeeLabel, "${serviceFee.roundToInt()} ${strings.egp}")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.totalLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${total.roundToInt()} ${strings.egp}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!isFathalla) {
                    Text(strings.handoffLabel, style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(HandoffMode.DOORSTEP, HandoffMode.GATE_HANDOFF).forEach { mode ->
                            FilterChip(
                                selected = handoffMode == mode,
                                onClick = { handoffMode = mode },
                                label = { Text(strings.handoffLabel(mode, lang)) }
                            )
                        }
                    }
                }

                Text(strings.paymentLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PaymentMethod.entries.forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(strings.paymentLabel(method, lang)) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = { Text(strings.notesPlaceholder) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    shape = RoundedCornerShape(14.dp)
                )

                Button(
                    onClick = {
                        onPlaceOrder(handoffMode, paymentMethod, notes)
                        showCheckoutSheet = false
                    },
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("confirm_order_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(strings.placeOrder, style = MaterialTheme.typography.titleMedium)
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
    onRateOrder: (String, Int) -> Unit
) {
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
                    .testTag("order_card_${order.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = order.merchantName,
                            style = MaterialTheme.typography.titleMedium,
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
                                OrderStatus.CANCELLED -> StatusError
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
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${strings.totalLabel}: ${order.totalCustomerEgp.roundToInt()} ${strings.egp}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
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

@Composable
private fun FeeRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
