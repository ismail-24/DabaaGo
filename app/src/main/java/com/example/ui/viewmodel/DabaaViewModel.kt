package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DabaaRepository
import com.example.data.DabaaSeedCatalog
import com.example.model.AppLanguage
import com.example.model.BatchRunStatus
import com.example.model.CartItem
import com.example.model.DeliveryOrder
import com.example.model.DeliveryZone
import com.example.model.FathallaBatchRun
import com.example.model.FinanceModelConfig
import com.example.model.HandoffMode
import com.example.model.MenuItem
import com.example.model.Merchant
import com.example.model.MerchantCategory
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.ReviewTargetType
import com.example.model.StoreReview
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WorkspaceRole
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MarketplaceSnapshot(
    val profile: UserProfile?,
    val merchants: List<Merchant>,
    val menuItems: List<MenuItem>,
    val orders: List<DeliveryOrder>,
    val batchRuns: List<FathallaBatchRun>,
    val financeConfig: FinanceModelConfig,
    val reviews: List<StoreReview> = emptyList()
)

class DabaaViewModel(
    private val repository: DabaaRepository,
    private val currentUserId: String,
    private val displayName: String,
    private val initialLanguage: AppLanguage = AppLanguage.AR
) : ViewModel() {

    private val _selectedLanguage = MutableStateFlow(initialLanguage)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _activeRole = MutableStateFlow(WorkspaceRole.CUSTOMER)
    val activeRole: StateFlow<WorkspaceRole> = _activeRole.asStateFlow()

    private val _selectedZoneId = MutableStateFlow("dabaa_center")
    val selectedZoneId: StateFlow<String> = _selectedZoneId.asStateFlow()

    private val _selectedCategory = MutableStateFlow<MerchantCategory?>(null)
    val selectedCategory: StateFlow<MerchantCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _cartMerchant = MutableStateFlow<Merchant?>(null)
    val cartMerchant: StateFlow<Merchant?> = _cartMerchant.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _selectedBatchRun = MutableStateFlow<FathallaBatchRun?>(null)
    val selectedBatchRun: StateFlow<FathallaBatchRun?> = _selectedBatchRun.asStateFlow()

    private val _isCartOpen = MutableStateFlow(false)
    val isCartOpen: StateFlow<Boolean> = _isCartOpen.asStateFlow()

    private val _trackedOrderId = MutableStateFlow<String?>(null)
    val trackedOrderId: StateFlow<String?> = _trackedOrderId.asStateFlow()

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private var syncedProfilePrefs = false

    val marketplaceState: StateFlow<UiState<MarketplaceSnapshot>> = combine(
        repository.observeUserProfile(currentUserId),
        repository.observeMerchants(currentUserId),
        repository.observeMenuItems(currentUserId),
        repository.observeOrders(currentUserId),
        repository.observeBatchRuns(currentUserId),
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
        @Suppress("UNCHECKED_CAST")
        val batchRuns = values[4] as List<FathallaBatchRun>
        val financeConfig = (values[5] as FinanceModelConfig?) ?: FinanceModelConfig(userId = currentUserId)
        @Suppress("UNCHECKED_CAST")
        val reviews = values[6] as List<StoreReview>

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
            batchRuns = batchRuns.sortedBy { it.departureWindow },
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
        bootstrap()
    }

    fun bootstrap() {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.ensureUserBootstrapped(currentUserId, displayName, initialLanguage)
            result.onFailure { _uiMessage.value = it.localizedMessage }
            _isBusy.value = false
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

    fun addToCart(merchant: Merchant, item: MenuItem, batchRun: FathallaBatchRun? = null) {
        if (_cartMerchant.value?.id != null && _cartMerchant.value?.id != merchant.id) {
            _cartItems.value = emptyList()
            _selectedBatchRun.value = null
        }
        _cartMerchant.value = merchant
        if (merchant.categoryEnum() == MerchantCategory.FATHALLA_BATCH) {
            _selectedBatchRun.value = batchRun ?: _selectedBatchRun.value
        } else {
            _selectedBatchRun.value = null
        }

        val current = _cartItems.value.toMutableList()
        val idx = current.indexOfFirst { it.menuItem.id == item.id }
        if (idx >= 0) {
            val existing = current[idx]
            current[idx] = existing.copy(quantity = existing.quantity + 1)
        } else {
            current.add(CartItem(item, 1))
        }
        _cartItems.value = current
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
            _selectedBatchRun.value = null
        }
    }

    fun selectBatchRun(run: FathallaBatchRun?) {
        _selectedBatchRun.value = run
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
        _selectedBatchRun.value = null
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

        val zone: DeliveryZone = if (merchant.categoryEnum() == MerchantCategory.FATHALLA_BATCH) {
            DabaaSeedCatalog.zoneById("sidi_abdel_rahman")
        } else {
            DabaaSeedCatalog.zoneById(_selectedZoneId.value)
        }

        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.placeOrder(
                userId = currentUserId,
                merchant = merchant,
                zone = zone,
                cartItems = items,
                handoffMode = if (merchant.categoryEnum() == MerchantCategory.FATHALLA_BATCH) HandoffMode.FATHALLA_BATCH else handoffMode,
                paymentMethod = paymentMethod,
                customerNotes = notes,
                batchRun = _selectedBatchRun.value,
                lang = _selectedLanguage.value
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
        unitLabel: String
    ) {
        viewModelScope.launch {
            repository.addMenuItem(currentUserId, merchantId, nameAr, nameEn, nameRu, priceEgp, unitLabel)
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun toggleMenuItemAvailable(itemId: String, available: Boolean) {
        viewModelScope.launch {
            repository.toggleMenuItemAvailable(currentUserId, itemId, available)
                .onFailure { _uiMessage.value = it.localizedMessage }
        }
    }

    fun updateBatchStatus(runId: String, nextStatus: BatchRunStatus) {
        viewModelScope.launch {
            repository.updateBatchStatus(currentUserId, runId, nextStatus)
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
