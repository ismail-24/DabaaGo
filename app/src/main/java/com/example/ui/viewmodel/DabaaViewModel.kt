package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DabaaLocalStorage
import com.example.data.DabaaRepository
import com.example.data.DabaaSeedCatalog
import com.example.model.AppLanguage
import com.example.model.CartItem
import com.example.model.DeliveryOrder
import com.example.model.DeliveryZone
import com.example.model.FinanceModelConfig
import com.example.model.HandoffMode
import com.example.model.MenuItem
import com.example.model.Merchant
import com.example.model.MerchantCategory
import com.example.model.OrderStatus
import com.example.model.OwnershipType
import com.example.model.PaymentMethod
import com.example.model.ReviewTargetType
import com.example.model.StoreReview
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WorkspaceRole
import com.example.notifications.OrderStatusAlert
import com.example.notifications.OrderStatusNotifier
import com.example.ui.i18n.stringsFor
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MarketplaceSnapshot(
    val profile: UserProfile?,
    val merchants: List<Merchant>,
    val menuItems: List<MenuItem>,
    val orders: List<DeliveryOrder>,
    val financeConfig: FinanceModelConfig,
    val reviews: List<StoreReview> = emptyList()
)

class DabaaViewModel(
    private val repository: DabaaRepository,
    private val currentUserId: String,
    private val displayName: String,
    private val initialLanguage: AppLanguage = AppLanguage.AR,
    private val initialZoneId: String = "dabaa_center",
    private val initialRole: WorkspaceRole = WorkspaceRole.CUSTOMER,
    private val localStorage: DabaaLocalStorage? = null
) : ViewModel() {

    private val _selectedLanguage = MutableStateFlow(initialLanguage)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _activeRole = MutableStateFlow(
        if (initialRole == WorkspaceRole.ADMIN) WorkspaceRole.CUSTOMER else initialRole
    )
    val activeRole: StateFlow<WorkspaceRole> = _activeRole.asStateFlow()

    private val _selectedZoneId = MutableStateFlow(initialZoneId.ifBlank { "dabaa_center" })
    val selectedZoneId: StateFlow<String> = _selectedZoneId.asStateFlow()

    private val _selectedCategory = MutableStateFlow<MerchantCategory?>(null)
    val selectedCategory: StateFlow<MerchantCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _cartMerchant = MutableStateFlow<Merchant?>(null)
    val cartMerchant: StateFlow<Merchant?> = _cartMerchant.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _isCartOpen = MutableStateFlow(false)
    val isCartOpen: StateFlow<Boolean> = _isCartOpen.asStateFlow()

    private val _trackedOrderId = MutableStateFlow<String?>(null)
    val trackedOrderId: StateFlow<String?> = _trackedOrderId.asStateFlow()

    private val _selectedBatchRunId = MutableStateFlow<String?>(null)
    val selectedBatchRunId: StateFlow<String?> = _selectedBatchRunId.asStateFlow()

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _isUsingOfflineOrdersCache = MutableStateFlow(false)
    val isUsingOfflineOrdersCache: StateFlow<Boolean> = _isUsingOfflineOrdersCache.asStateFlow()

    private val _cachedRecentOrders = MutableStateFlow<List<DeliveryOrder>>(emptyList())

    private val _statusAlerts = MutableStateFlow<List<OrderStatusAlert>>(emptyList())
    val statusAlerts: StateFlow<List<OrderStatusAlert>> = _statusAlerts.asStateFlow()

    private val _latestStatusAlert = MutableStateFlow<OrderStatusAlert?>(null)
    val latestStatusAlert: StateFlow<OrderStatusAlert?> = _latestStatusAlert.asStateFlow()

    private var syncedProfilePrefs = false
    private var hasSeededOrderStatuses = false
    private var lastKnownStatuses: Map<String, OrderStatus> = emptyMap()

    private val resilientOrdersFlow: Flow<List<DeliveryOrder>> =
        repository.observeOrders(currentUserId)
            .onEach { liveOrders ->
                _isUsingOfflineOrdersCache.value = false
                _cachedRecentOrders.value = liveOrders
                localStorage?.saveRecentOrders(currentUserId, liveOrders)
                detectOrderStatusTransitions(liveOrders)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val cached = localStorage?.loadRecentOrders(currentUserId) ?: _cachedRecentOrders.value
                _isUsingOfflineOrdersCache.value = cached.isNotEmpty()
                emit(cached)
            }

    val marketplaceState: StateFlow<UiState<MarketplaceSnapshot>> = combine(
        repository.observeUserProfile(currentUserId),
        repository.observeMerchants(currentUserId),
        repository.observeMenuItems(currentUserId),
        resilientOrdersFlow,
        repository.observeFinanceConfig(currentUserId),
        repository.observeReviews(currentUserId)
    ) { values ->
        val profile = values[0] as UserProfile?
        @Suppress("UNCHECKED_CAST")
        val merchants = values[1] as List<Merchant>
        @Suppress("UNCHECKED_CAST")
        val menuItems = values[2] as List<MenuItem>
        @Suppress("UNCHECKED_CAST")
        val orders = values[3] as List<DeliveryOrder>
        val financeConfig = (values[4] as FinanceModelConfig?) ?: FinanceModelConfig(userId = currentUserId)
        @Suppress("UNCHECKED_CAST")
        val reviews = values[5] as List<StoreReview>

        if (profile != null && !syncedProfilePrefs) {
            syncedProfilePrefs = true
            _selectedLanguage.value = profile.appLanguage()
            _selectedZoneId.value = profile.defaultZoneId
            _activeRole.value = profile.role()
        }

        MarketplaceSnapshot(
            profile = profile,
            merchants = merchants.sortedBy { it.nameEn },
            menuItems = menuItems,
            orders = orders,
            financeConfig = financeConfig,
            reviews = reviews
        )
    }
        .toUiStateFlow("marketplace")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    init {
        restoreLocalState()
        bootstrap()
    }

    private fun restoreLocalState() {
        val storage = localStorage ?: return
        viewModelScope.launch {
            val cachedCart = storage.loadCart(currentUserId)
            if (cachedCart != null && _cartItems.value.isEmpty()) {
                _cartMerchant.value = cachedCart.merchant
                _cartItems.value = cachedCart.items
                _selectedBatchRunId.value = cachedCart.selectedBatchRunId
                if (!cachedCart.selectedZoneId.isNullOrBlank()) {
                    _selectedZoneId.value = cachedCart.selectedZoneId
                }
            }
            val cachedOrders = storage.loadRecentOrders(currentUserId)
            if (cachedOrders.isNotEmpty()) {
                _cachedRecentOrders.value = cachedOrders
            }
        }
    }

    private fun persistCartLocally() {
        val storage = localStorage ?: return
        val merchant = _cartMerchant.value
        val items = _cartItems.value
        val batchId = _selectedBatchRunId.value
        val zoneId = _selectedZoneId.value
        viewModelScope.launch {
            storage.saveCart(
                userId = currentUserId,
                merchant = merchant,
                items = items,
                selectedBatchRunId = batchId,
                selectedZoneId = zoneId
            )
        }
    }

    fun bootstrap() {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.ensureUserBootstrapped(
                userId = currentUserId,
                displayName = displayName,
                initialLanguage = initialLanguage,
                initialZoneId = initialZoneId,
                initialRole = initialRole
            )
            result.onFailure { _uiMessage.value = it.localizedMessage }
            _isBusy.value = false
        }
    }

    fun applyAccountRegistrationSetup(
        customName: String,
        zoneId: String,
        role: WorkspaceRole
    ) {
        val cleanZone = zoneId.ifBlank { "dabaa_center" }
        _selectedZoneId.value = cleanZone
        if (role != WorkspaceRole.ADMIN) {
            _activeRole.value = role
        }
        viewModelScope.launch {
            repository.updateUserPreferences(
                userId = currentUserId,
                defaultZoneId = cleanZone,
                preferredRole = role,
                displayName = customName.takeIf { it.isNotBlank() }
            )
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(tagSuffix: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("DabaaVM-$tagSuffix", "Error observing $tagSuffix", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load data"))
            }

    fun clearMessage() {
        _uiMessage.value = null
    }

    fun consumeLatestStatusAlert() {
        _latestStatusAlert.value = null
    }

    fun emitTestStatusAlert(order: DeliveryOrder) {
        val lang = _selectedLanguage.value
        val strings = stringsFor(lang)
        val st = order.statusEnum()
        val (title, body) = OrderStatusNotifier.buildStatusMessage(
            status = st,
            merchantName = order.merchantName,
            zoneName = order.zoneName,
            lang = lang,
            strings = strings
        )
        val alert = OrderStatusAlert(
            id = "${order.id}_test_${System.currentTimeMillis()}",
            orderId = order.id,
            merchantName = order.merchantName,
            zoneName = order.zoneName,
            status = st,
            title = title,
            message = body,
            timestampMillis = System.currentTimeMillis()
        )
        _statusAlerts.value = (listOf(alert) + _statusAlerts.value).take(40)
        _latestStatusAlert.value = alert
    }

    private fun detectOrderStatusTransitions(liveOrders: List<DeliveryOrder>) {
        val currentMap = liveOrders.associate { it.id to it.statusEnum() }
        if (!hasSeededOrderStatuses) {
            lastKnownStatuses = currentMap
            hasSeededOrderStatuses = true
            return
        }
        val lang = _selectedLanguage.value
        val strings = stringsFor(lang)
        val now = System.currentTimeMillis()
        val newAlerts = mutableListOf<OrderStatusAlert>()

        for (order in liveOrders) {
            val newStatus = order.statusEnum()
            val prevStatus = lastKnownStatuses[order.id]
            if (prevStatus != null && prevStatus != newStatus) {
                val (title, body) = OrderStatusNotifier.buildStatusMessage(
                    status = newStatus,
                    merchantName = order.merchantName,
                    zoneName = order.zoneName,
                    lang = lang,
                    strings = strings
                )
                newAlerts.add(
                    OrderStatusAlert(
                        id = "${order.id}_${newStatus.name}_$now",
                        orderId = order.id,
                        merchantName = order.merchantName,
                        zoneName = order.zoneName,
                        status = newStatus,
                        title = title,
                        message = body,
                        timestampMillis = now
                    )
                )
            }
        }
        lastKnownStatuses = currentMap
        if (newAlerts.isNotEmpty()) {
            _statusAlerts.value = (newAlerts + _statusAlerts.value).take(40)
            _latestStatusAlert.value = newAlerts.first()
        }
    }

    fun setLanguage(lang: AppLanguage) {
        _selectedLanguage.value = lang
        viewModelScope.launch {
            repository.updateUserPreferences(currentUserId, language = lang)
        }
    }

    fun setRole(role: WorkspaceRole) {
        _activeRole.value = role
        viewModelScope.launch {
            repository.updateUserPreferences(currentUserId, preferredRole = role)
        }
    }

    fun setZone(zoneId: String) {
        _selectedZoneId.value = zoneId
        if (_cartItems.value.isNotEmpty()) {
            persistCartLocally()
        }
        viewModelScope.launch {
            repository.updateUserPreferences(currentUserId, defaultZoneId = zoneId)
        }
    }

    fun setCategory(category: MerchantCategory?) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addToCart(merchant: Merchant, item: MenuItem) {
        if (_cartMerchant.value?.id != null && _cartMerchant.value?.id != merchant.id) {
            _cartItems.value = emptyList()
            if (merchant.id != "m_fathalla_km136") {
                _selectedBatchRunId.value = null
            }
        } else if (merchant.id != "m_fathalla_km136") {
            _selectedBatchRunId.value = null
        }
        _cartMerchant.value = merchant

        val current = _cartItems.value.toMutableList()
        val idx = current.indexOfFirst { it.menuItem.id == item.id }
        if (idx >= 0) {
            val existing = current[idx]
            current[idx] = existing.copy(quantity = existing.quantity + 1)
        } else {
            current.add(CartItem(item, 1))
        }
        _cartItems.value = current
        persistCartLocally()
    }

    fun selectBatchRun(runId: String?) {
        _selectedBatchRunId.value = runId
        if (_cartMerchant.value?.id == "m_fathalla_km136" && _cartItems.value.isNotEmpty()) {
            persistCartLocally()
        }
    }

    fun updateCartQuantity(itemId: String, delta: Int) {
        val current = _cartItems.value.toMutableList()
        val idx = current.indexOfFirst { it.menuItem.id == itemId }
        if (idx >= 0) {
            val nextQty = current[idx].quantity + delta
            if (nextQty <= 0) {
                current.removeAt(idx)
            } else {
                current[idx] = current[idx].copy(quantity = nextQty)
            }
        }
        _cartItems.value = current
        if (current.isEmpty()) {
            _cartMerchant.value = null
        }
        persistCartLocally()
    }

    fun openCart() {
        _isCartOpen.value = true
    }

    fun closeCart() {
        _isCartOpen.value = false
    }

    fun openOrderTracking(orderId: String) {
        _trackedOrderId.value = orderId
    }

    fun closeOrderTracking() {
        _trackedOrderId.value = null
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _cartMerchant.value = null
        _selectedBatchRunId.value = null
        localStorage?.let { storage ->
            viewModelScope.launch { storage.clearCart(currentUserId) }
        }
    }

    fun reorderFromOrder(
        order: DeliveryOrder,
        merchants: List<Merchant>,
        menuItems: List<MenuItem>,
        unavailableStoreMsg: String,
        unavailableItemsMsg: String,
        reorderedToast: String,
        onOpenedCart: () -> Unit
    ) {
        val merchant = merchants.firstOrNull { it.id == order.merchantId }
        if (merchant == null || !merchant.openForOrders || merchant.ownershipEnum() != OwnershipType.INDEPENDENT) {
            _uiMessage.value = unavailableStoreMsg
            return
        }

        val availableItems = menuItems.filter { it.merchantId == merchant.id && it.available }
        if (availableItems.isEmpty()) {
            _uiMessage.value = unavailableItemsMsg
            return
        }

        val parsedEntries = Regex("""(\d+)x\s+(.+?)(?=,\s*\d+x\s+|$)""")
            .findAll(order.itemsSummary)
            .map { match ->
                val qty = (match.groupValues[1].toIntOrNull() ?: 1).coerceIn(1, 50)
                val rawName = match.groupValues[2].trim()
                qty to rawName
            }
            .toList()

        val matchedCartItems = mutableListOf<CartItem>()
        for ((qty, rawName) in parsedEntries) {
            val matched = availableItems.firstOrNull { item ->
                item.nameAr.trim().equals(rawName, ignoreCase = true) ||
                    item.nameEn.trim().equals(rawName, ignoreCase = true) ||
                    item.nameRu.trim().equals(rawName, ignoreCase = true)
            } ?: availableItems.firstOrNull { item ->
                val qLower = rawName.lowercase()
                (item.nameAr.isNotBlank() && qLower.contains(item.nameAr.trim().lowercase())) ||
                    (item.nameEn.isNotBlank() && qLower.contains(item.nameEn.trim().lowercase())) ||
                    (item.nameRu.isNotBlank() && qLower.contains(item.nameRu.trim().lowercase()))
            }

            if (matched != null) {
                val existingIdx = matchedCartItems.indexOfFirst { it.menuItem.id == matched.id }
                if (existingIdx >= 0) {
                    val prev = matchedCartItems[existingIdx]
                    matchedCartItems[existingIdx] = prev.copy(quantity = prev.quantity + qty)
                } else {
                    matchedCartItems.add(CartItem(menuItem = matched, quantity = qty))
                }
            }
        }

        if (matchedCartItems.isEmpty()) {
            _uiMessage.value = unavailableItemsMsg
            return
        }

        _cartMerchant.value = merchant
        _cartItems.value = matchedCartItems
        _selectedBatchRunId.value = order.batchRunId.takeIf { it.isNotBlank() }
        if (order.zoneId.isNotBlank() && DabaaSeedCatalog.zones.any { it.id == order.zoneId }) {
            setZone(order.zoneId)
        }
        persistCartLocally()
        _isCartOpen.value = true
        _uiMessage.value = reorderedToast
        onOpenedCart()
    }

    fun placeOrder(
        handoffMode: HandoffMode,
        paymentMethod: PaymentMethod,
        notes: String,
        successToast: String,
        onSuccess: () -> Unit
    ) {
        val merchant = _cartMerchant.value ?: return
        val items = _cartItems.value
        if (items.isEmpty()) return

        val zone: DeliveryZone = DabaaSeedCatalog.zoneById(_selectedZoneId.value)
        val activeBatchId = if (merchant.id == "m_fathalla_km136") _selectedBatchRunId.value.orEmpty() else ""

        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.placeOrder(
                userId = currentUserId,
                merchant = merchant,
                zone = zone,
                cartItems = items,
                handoffMode = handoffMode,
                paymentMethod = paymentMethod,
                customerNotes = notes,
                lang = _selectedLanguage.value,
                batchRunId = activeBatchId
            )
            _isBusy.value = false
            res.onSuccess { orderId ->
                clearCart()
                _isCartOpen.value = false
                _trackedOrderId.value = orderId
                _uiMessage.value = successToast
                onSuccess()
            }.onFailure { err ->
                _uiMessage.value = err.localizedMessage ?: "Order failed"
            }
        }
    }

    fun advanceOrderStatus(orderId: String, nextStatus: OrderStatus) {
        viewModelScope.launch {
            repository.advanceOrderStatus(currentUserId, orderId, nextStatus)
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun rateOrder(orderId: String, stars: Int) {
        viewModelScope.launch {
            repository.rateOrder(currentUserId, orderId, stars)
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun toggleMerchantOpen(merchantId: String, open: Boolean) {
        viewModelScope.launch {
            repository.toggleMerchantOpen(currentUserId, merchantId, open)
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun toggleMerchantApproval(merchantId: String, approved: Boolean) {
        viewModelScope.launch {
            repository.toggleMerchantApproval(currentUserId, merchantId, approved)
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun addMenuItem(
        merchantId: String,
        nameAr: String,
        nameEn: String,
        nameRu: String,
        priceEgp: Double,
        unitLabel: String,
        successToast: String? = null
    ) {
        viewModelScope.launch {
            repository.addMenuItem(currentUserId, merchantId, nameAr, nameEn, nameRu, priceEgp, unitLabel)
                .onSuccess { if (!successToast.isNullOrBlank()) _uiMessage.value = successToast }
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun updateMenuItem(
        itemId: String,
        nameAr: String,
        nameEn: String,
        nameRu: String,
        priceEgp: Double,
        unitLabel: String,
        available: Boolean,
        successToast: String? = null
    ) {
        viewModelScope.launch {
            repository.updateMenuItem(currentUserId, itemId, nameAr, nameEn, nameRu, priceEgp, unitLabel, available)
                .onSuccess { if (!successToast.isNullOrBlank()) _uiMessage.value = successToast }
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun deleteMenuItem(itemId: String, successToast: String? = null) {
        viewModelScope.launch {
            repository.deleteMenuItem(currentUserId, itemId)
                .onSuccess { if (!successToast.isNullOrBlank()) _uiMessage.value = successToast }
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun toggleMenuItemAvailable(itemId: String, available: Boolean) {
        viewModelScope.launch {
            repository.toggleMenuItemAvailable(currentUserId, itemId, available)
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun saveFinanceConfig(
        scenarioName: String,
        aov: Double,
        commissionRate: Double,
        deliveryFee: Double,
        serviceFee: Double,
        driverPayout: Double,
        variableOverhead: Double,
        fixedMonthlyCost: Double
    ) {
        viewModelScope.launch {
            repository.saveFinanceConfig(
                userId = currentUserId,
                scenarioName = scenarioName,
                avgOrderValueEgp = aov,
                commissionRate = commissionRate,
                deliveryFeeEgp = deliveryFee,
                serviceFeeEgp = serviceFee,
                driverPayoutEgp = driverPayout,
                variableOverheadEgp = variableOverhead,
                fixedMonthlyCostEgp = fixedMonthlyCost
            ).onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun submitReview(
        merchantId: String,
        menuItemId: String,
        targetType: ReviewTargetType,
        targetName: String,
        stars: Int,
        comment: String,
        successToast: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitReview(
                userId = currentUserId,
                merchantId = merchantId,
                menuItemId = menuItemId,
                targetType = targetType,
                targetName = targetName,
                authorName = displayName,
                stars = stars,
                comment = comment
            )
            _isBusy.value = false
            res.onSuccess {
                _uiMessage.value = successToast
                onSuccess()
            }.onFailure { err ->
                _uiMessage.value = err.localizedMessage ?: "Failed to post review"
            }
        }
    }

    fun markReviewHelpful(reviewId: String) {
        viewModelScope.launch {
            repository.markReviewHelpful(currentUserId, reviewId)
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun deleteReview(reviewId: String, merchantId: String) {
        viewModelScope.launch {
            repository.deleteReview(currentUserId, reviewId, merchantId)
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }
}
