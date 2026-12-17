package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DabaaSeedCatalog
import com.example.model.AppLanguage
import com.example.model.CartItem
import com.example.model.HandoffMode
import com.example.model.Merchant
import com.example.model.PaymentMethod
import com.example.ui.i18n.DabaaStrings
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import kotlin.math.roundToInt

@Composable
fun CartScreen(
    lang: AppLanguage,
    strings: DabaaStrings,
    selectedZoneId: String,
    cartMerchant: Merchant?,
    cartItems: List<CartItem>,
    selectedBatchRunId: String? = null,
    isBusy: Boolean,
    onBack: () -> Unit,
    onZoneChange: (String) -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onClearCart: () -> Unit,
    onClearBatchRun: () -> Unit = {},
    onSelectBatchRun: (String?) -> Unit = {},
    onPlaceOrder: (HandoffMode, PaymentMethod, String) -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("cart_screen")
    ) {
        // Top Header Bar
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
                        modifier = Modifier.testTag("cart_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backLabel
                        )
                    }
                    Column {
                        Text(
                            text = strings.cartScreenTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (cartMerchant != null && cartItems.isNotEmpty()) {
                            Text(
                                text = "${cartMerchant.localizedName(lang)} · ${strings.cartSavedLocallyLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (cartItems.isNotEmpty()) {
                    TextButton(
                        onClick = onClearCart,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("cart_clear_button")
                    ) {
                        Text(strings.clearCart, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        if (cartMerchant == null || cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(20.dp)
                                .size(48.dp)
                        )
                    }
                    Text(
                        text = strings.cartEmptyTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.cartEmptyHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onBack,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("cart_browse_stores_button")
                    ) {
                        Text(strings.browseStoresBtn)
                    }
                }
            }
            return
        }

        val activeZone = remember(selectedZoneId) { DabaaSeedCatalog.zoneById(selectedZoneId) }
        val quickLandmarks = remember(lang, selectedZoneId) {
            when (lang) {
                AppLanguage.AR -> when (selectedZoneId) {
                    "new_residential" -> listOf("الحي السكني الأول", "الحي السكني الثاني", "بوابة المدينة الجديدة")
                    "npp_housing_gate" -> listOf("البوابة الرئيسية للمشروع", "بوابة 2 السكنية")
                    "sidi_abdel_rahman" -> listOf("بوابة سيدي عبد الرحمن ك 136", "طريق الساحل الدولي")
                    else -> listOf("شارع جمال عبد الناصر", "أمام محطة الضبعة", "وسط المدينة / السوق")
                }
                AppLanguage.EN -> when (selectedZoneId) {
                    "new_residential" -> listOf("District 1", "District 2", "New City Gate")
                    "npp_housing_gate" -> listOf("Main Project Gate", "Housing Gate 2")
                    "sidi_abdel_rahman" -> listOf("Sidi Abdel Rahman Km 136", "Coastal Highway")
                    else -> listOf("Gamal Abdel Nasser St.", "El Dabaa Station", "City Center Market")
                }
                AppLanguage.RU -> when (selectedZoneId) {
                    "new_residential" -> listOf("Жилой квартал 1", "Жилой квартал 2", "КПП Нового города")
                    "npp_housing_gate" -> listOf("Главный КПП сектора", "Жилой КПП 2")
                    "sidi_abdel_rahman" -> listOf("Сиди Абдель Рахман 136 км", "Прибрежное шоссе")
                    else -> listOf("ул. Гамаля Абдель Насера", "Вокзал Эль-Дабаа", "Центральный рынок")
                }
            }
        }

        val activeBatchRun = remember(cartMerchant.id, selectedBatchRunId) {
            if (cartMerchant.id == "m_fathalla_km136" && !selectedBatchRunId.isNullOrBlank()) {
                DabaaSeedCatalog.batchRunById(selectedBatchRunId)
            } else {
                null
            }
        }
        var handoffMode by remember(cartMerchant.id, selectedZoneId) {
            mutableStateOf(activeZone.defaultHandoffMode)
        }
        val effectiveHandoffMode = if (activeBatchRun != null) HandoffMode.FATHALLA_BATCH else handoffMode
        var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH) }
        var deliveryAddress by remember(selectedZoneId) {
            mutableStateOf(quickLandmarks.firstOrNull().orEmpty())
        }
        var notes by remember { mutableStateOf("") }

        val subtotal = cartItems.sumOf { it.menuItem.priceEgp * it.quantity }
        val deliveryFee = activeBatchRun?.batchFeeEgp ?: activeZone.deliveryFeeEgp
        val serviceFee = 5.0
        val total = subtotal + deliveryFee + serviceFee
        val totalQty = cartItems.sumOf { it.quantity }

        val confirmedAddressSummary = remember(activeZone, deliveryAddress, lang) {
            val cleanAddr = deliveryAddress.trim()
            if (cleanAddr.isNotEmpty()) {
                "${activeZone.localizedName(lang)} — $cleanAddr"
            } else {
                activeZone.localizedName(lang)
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Store Summary Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cartMerchant.localizedName(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${strings.categoryLabel(cartMerchant.categoryEnum(), lang)} · ${cartMerchant.prepMinutes} ${strings.mins}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "$totalQty ${strings.itemsLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (cartMerchant.id == "m_fathalla_km136") {
                    item {
                        val cardBg = if (activeBatchRun != null) {
                            StatusSuccessContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                        }
                        val cardBorderColor = if (activeBatchRun != null) {
                            StatusSuccess.copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                        }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cart_batch_run_card"),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            border = BorderStroke(1.dp, cardBorderColor),
                            shape = RoundedCornerShape(18.dp)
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
                                        color = if (activeBatchRun != null) StatusSuccess else MaterialTheme.colorScheme.secondary,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DirectionsBus,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier
                                                .padding(7.dp)
                                                .size(18.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (activeBatchRun != null) strings.fathallaBatchCartTitle else strings.cartSelectBatchTripTitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (activeBatchRun != null) StatusSuccess else MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (activeBatchRun != null) {
                                                "${activeBatchRun.localizedTitle(lang)} · ${activeBatchRun.departureTimeLabel}"
                                            } else {
                                                "${strings.cartDirectDeliveryOption} · ${activeZone.deliveryFeeEgp.roundToInt()} ${strings.egp}"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (activeBatchRun != null) StatusSuccess else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .horizontalScroll(rememberScrollState())
                                        .testTag("cart_batch_chips_row"),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = activeBatchRun == null,
                                        onClick = {
                                            onSelectBatchRun(null)
                                            onClearBatchRun()
                                        },
                                        label = {
                                            Text("${strings.cartDirectDeliveryOption} · ${activeZone.deliveryFeeEgp.roundToInt()} ${strings.egp}")
                                        },
                                        modifier = Modifier.testTag("cart_batch_direct_chip")
                                    )
                                    DabaaSeedCatalog.fathallaBatchRuns.forEach { run ->
                                        FilterChip(
                                            selected = activeBatchRun?.id == run.id,
                                            onClick = { onSelectBatchRun(run.id) },
                                            label = {
                                                Text("${run.departureTimeLabel} · ${run.batchFeeEgp.roundToInt()} ${strings.egp}")
                                            },
                                            modifier = Modifier.testTag("cart_batch_chip_${run.id}")
                                        )
                                    }
                                }

                                if (activeBatchRun != null) {
                                    Text(
                                        text = activeBatchRun.localizedRoute(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StatusSuccess
                                    )
                                    Text(
                                        text = "${activeBatchRun.batchFeeEgp.roundToInt()} ${strings.egp} · ${strings.fathallaBatchSavingsNote}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StatusSuccess,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Selected Items Header + Add More Items action
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.cartItemsSection,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("cart_add_more_items_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = " ${strings.addMoreItemsBtn}",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                // Cart Items List
                items(cartItems, key = { it.menuItem.id }) { ci ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cart_item_${ci.menuItem.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingBag,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(20.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = ci.menuItem.localizedName(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${ci.menuItem.priceEgp.roundToInt()} ${strings.egp} · ${ci.menuItem.unitLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${(ci.menuItem.priceEgp * ci.quantity).roundToInt()} ${strings.egp}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onUpdateCartQty(ci.menuItem.id, -1) },
                                        modifier = Modifier.testTag("cart_dec_${ci.menuItem.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (ci.quantity == 1) Icons.Default.DeleteOutline else Icons.Default.Remove,
                                            contentDescription = if (ci.quantity == 1) strings.removeItemDesc else "Decrease",
                                            tint = if (ci.quantity == 1) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "${ci.quantity}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                    IconButton(
                                        onClick = { onUpdateCartQty(ci.menuItem.id, 1) },
                                        modifier = Modifier.testTag("cart_inc_${ci.menuItem.id}")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase")
                                    }
                                }
                            }
                        }
                    }
                }

                // Delivery Address & Options in El Dabaa
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(18.dp)
                                    )
                                }
                                Text(
                                    text = strings.deliveryOptionsSection,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Text(
                                text = strings.selectZone,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DabaaSeedCatalog.zones.forEach { zone ->
                                    FilterChip(
                                        selected = zone.id == selectedZoneId,
                                        onClick = { onZoneChange(zone.id) },
                                        label = {
                                            Text("${zone.localizedName(lang)} · ${zone.deliveryFeeEgp.roundToInt()} ${strings.egp}")
                                        },
                                        modifier = Modifier.testTag("cart_zone_${zone.id}")
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp)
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

                            // Detailed El Dabaa Delivery Address Input
                            Text(
                                text = strings.deliveryAddressLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                            OutlinedTextField(
                                value = deliveryAddress,
                                onValueChange = { deliveryAddress = it },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                placeholder = { Text(strings.deliveryAddressHint) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cart_address_input"),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                            )

                            Text(
                                text = strings.quickLandmarksLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                quickLandmarks.forEach { landmark ->
                                    FilterChip(
                                        selected = deliveryAddress.trim() == landmark,
                                        onClick = { deliveryAddress = landmark },
                                        label = { Text(landmark) }
                                    )
                                }
                            }

                            Text(
                                text = strings.handoffLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                            if (activeBatchRun != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("cart_handoff_fathalla_batch")
                                ) {
                                    Text(
                                        text = "${strings.handoffLabel(HandoffMode.FATHALLA_BATCH, lang)} · ${activeBatchRun.departureTimeLabel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(HandoffMode.DOORSTEP, HandoffMode.GATE_HANDOFF).forEach { mode ->
                                        FilterChip(
                                            selected = handoffMode == mode,
                                            onClick = { handoffMode = mode },
                                            label = { Text(strings.handoffLabel(mode, lang)) },
                                            modifier = Modifier.testTag("cart_handoff_${mode.name.lowercase()}")
                                        )
                                    }
                                }
                            }

                            HorizontalDivider()

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.paymentLabel,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PaymentMethod.entries.forEach { method ->
                                    FilterChip(
                                        selected = paymentMethod == method,
                                        onClick = { paymentMethod = method },
                                        label = { Text(strings.paymentLabel(method, lang)) },
                                        modifier = Modifier.testTag("cart_pay_${method.name.lowercase()}")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                placeholder = { Text(strings.notesPlaceholder) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cart_notes_input"),
                                maxLines = 2,
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }
                }

                // Order & El Dabaa Address Confirmation + Cost Summary Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cart_confirmation_summary"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = StatusSuccessContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = StatusSuccess,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = strings.confirmAddressCardTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = StatusSuccess,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${strings.deliveringToPrefix}: $confirmedAddressSummary",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StatusSuccess
                                        )
                                        Text(
                                            text = "${strings.handoffLabel(effectiveHandoffMode, lang)} · ${strings.paymentLabel(paymentMethod, lang)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StatusSuccess.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = strings.costSummarySection,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            SummaryRow(strings.subtotalLabel, "${subtotal.roundToInt()} ${strings.egp}")
                            SummaryRow(
                                label = if (activeBatchRun != null) {
                                    "${strings.deliveryFeeLabel} (${activeBatchRun.departureTimeLabel})"
                                } else {
                                    strings.deliveryFeeLabel
                                },
                                value = "${deliveryFee.roundToInt()} ${strings.egp}"
                            )
                            if (activeBatchRun != null) {
                                val batchSavings = (55.0 - activeBatchRun.batchFeeEgp).coerceAtLeast(0.0)
                                if (batchSavings > 0.0) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = strings.cartBatchSavingsLabel,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = StatusSuccess,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "-${batchSavings.roundToInt()} ${strings.egp}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = StatusSuccess,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            SummaryRow(strings.serviceFeeLabel, "${serviceFee.roundToInt()} ${strings.egp}")
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.totalLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${total.roundToInt()} ${strings.egp}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Sticky Confirm Order CTA Bar
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = {
                        val cleanAddr = deliveryAddress.trim()
                        val cleanNotes = notes.trim()
                        val combinedNotes = when {
                            cleanAddr.isNotEmpty() && cleanNotes.isNotEmpty() -> "$cleanAddr · $cleanNotes"
                            cleanAddr.isNotEmpty() -> cleanAddr
                            else -> cleanNotes
                        }
                        onPlaceOrder(effectiveHandoffMode, paymentMethod, combinedNotes)
                    },
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(54.dp)
                        .testTag("confirm_order_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "${strings.placeOrder} · ${total.roundToInt()} ${strings.egp}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
