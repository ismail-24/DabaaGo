package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppThemeMode
import com.example.data.DabaaRepository
import com.example.data.OnboardingPreferences
import com.example.data.OnboardingState
import com.example.model.AppLanguage
import com.example.model.UiState
import com.example.model.WorkspaceRole
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signOut
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CustomerExploreScreen
import com.example.ui.screens.CustomerOrdersScreen
import com.example.ui.screens.DabaaOnboardingScreen
import com.example.ui.screens.DabaaSplashScreen
import com.example.ui.screens.DriverDashboardScreen
import com.example.ui.screens.MerchantDashboardScreen
import com.example.ui.screens.RoleSelectionScreen
import com.example.ui.theme.DabaaGoTheme
import com.example.ui.viewmodel.DabaaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DabaaGoApp()
        }
    }
}

@Composable
fun DabaaGoApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val onboardingPrefs = remember(context) { OnboardingPreferences(context.applicationContext) }
    val onboardingState by onboardingPrefs.stateFlow.collectAsStateWithLifecycle(
        initialValue = OnboardingState()
    )
    val systemDark = isSystemInDarkTheme()
    val isDark = when (onboardingState.themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }
    val onToggleTheme: () -> Unit = {
        val nextMode = if (isDark) AppThemeMode.LIGHT else AppThemeMode.DARK
        scope.launch { onboardingPrefs.setThemeMode(nextMode) }
    }

    DabaaGoTheme(darkTheme = isDark) {
        AppNavigation(
            onboardingPrefs = onboardingPrefs,
            onboardingState = onboardingState,
            isDarkTheme = isDark,
            onToggleTheme = onToggleTheme
        )
    }
}

@Composable
fun AppNavigation(
    onboardingPrefs: OnboardingPreferences,
    onboardingState: OnboardingState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var showSplash by remember { mutableStateOf(true) }
    var forceOnboarding by remember { mutableStateOf(false) }
    var forceRoleSelection by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    val selectedAccountType = onboardingState.selectedAccountType
    when {
        showSplash -> {
            DabaaSplashScreen(
                selectedLanguage = onboardingState.language,
                onFinished = { showSplash = false }
            )
        }
        !onboardingState.completed || forceOnboarding -> {
            if (forceOnboarding && onboardingState.completed) {
                BackHandler { forceOnboarding = false }
            }
            DabaaOnboardingScreen(
                selectedLanguage = onboardingState.language,
                selectedAccountType = selectedAccountType,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onLanguageSelected = { lang ->
                    scope.launch { onboardingPrefs.setLanguage(lang) }
                },
                onAccountTypeSelected = { role ->
                    scope.launch { onboardingPrefs.setAccountType(role) }
                },
                onComplete = {
                    forceOnboarding = false
                    scope.launch { onboardingPrefs.completeOnboarding(onboardingState.language) }
                }
            )
        }
        user == null -> {
            AuthScreen(
                selectedLanguage = onboardingState.language,
                selectedAccountType = selectedAccountType,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onLanguageSelected = { lang ->
                    scope.launch { onboardingPrefs.setLanguage(lang) }
                },
                onAccountTypeSelected = { role ->
                    scope.launch { onboardingPrefs.setAccountType(role) }
                },
                onReplayIntro = { forceOnboarding = true },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
        selectedAccountType == null || selectedAccountType == WorkspaceRole.ADMIN || forceRoleSelection -> {
            RoleSelectionScreen(
                selectedLanguage = onboardingState.language,
                initialRole = selectedAccountType,
                canDismiss = selectedAccountType != null && selectedAccountType != WorkspaceRole.ADMIN,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onLanguageSelected = { lang ->
                    scope.launch { onboardingPrefs.setLanguage(lang) }
                },
                onRoleConfirmed = { role ->
                    forceRoleSelection = false
                    scope.launch { onboardingPrefs.setAccountType(role) }
                },
                onDismiss = { forceRoleSelection = false },
                onSignOut = {
                    forceRoleSelection = false
                    signOut(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
        else -> {
            key(user.uid) {
                val viewModel: DabaaViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val databaseId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(databaseId)
                            DabaaViewModel(
                                repository = DabaaRepository(db),
                                currentUserId = user.uid,
                                displayName = user.displayName ?: user.email ?: "El Dabaa User",
                                initialLanguage = onboardingState.language
                            )
                        }
                    }
                )
                DabaaMainShell(
                    viewModel = viewModel,
                    accountRole = selectedAccountType,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onSwitchAccountType = { forceRoleSelection = true },
                    onSignOut = {
                        forceRoleSelection = false
                        signOut(credentialManager, scope) {
                            currentUser = null
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DabaaMainShell(
    viewModel: DabaaViewModel,
    accountRole: WorkspaceRole,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSwitchAccountType: () -> Unit,
    onSignOut: () -> Unit
) {
    val state by viewModel.marketplaceState.collectAsStateWithLifecycle()
    val lang by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedZoneId by viewModel.selectedZoneId.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val cartMerchant by viewModel.cartMerchant.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val selectedBatchRun by viewModel.selectedBatchRun.collectAsStateWithLifecycle()
    val isCartOpen by viewModel.isCartOpen.collectAsStateWithLifecycle()
    val trackedOrderId by viewModel.trackedOrderId.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val strings = stringsFor(lang)
    val layoutDirection = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by remember(accountRole) { mutableIntStateOf(0) }
    var showLangMenu by remember { mutableStateOf(false) }

    LaunchedEffect(accountRole) {
        viewModel.setRole(accountRole)
        if (accountRole != WorkspaceRole.CUSTOMER) {
            viewModel.closeCart()
            viewModel.closeOrderTracking()
        }
    }

    LaunchedEffect(uiMessage) {
        val msg = uiMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val navItems = when (accountRole) {
        WorkspaceRole.CUSTOMER -> listOf(
            Triple(strings.tabExplore, Icons.Default.Home, "nav_explore"),
            Triple(strings.tabOrders, Icons.Default.ReceiptLong, "nav_orders")
        )
        WorkspaceRole.MERCHANT -> listOf(
            Triple(strings.merchantTabOrders, Icons.Default.ReceiptLong, "nav_merchant_orders"),
            Triple(strings.merchantTabCatalog, Icons.Default.Storefront, "nav_merchant_catalog")
        )
        WorkspaceRole.DRIVER -> listOf(
            Triple(strings.driverTabTasks, Icons.Default.DirectionsBike, "nav_driver_tasks"),
            Triple(strings.driverTabBatch, Icons.Default.LocalShipping, "nav_driver_batch")
        )
        WorkspaceRole.ADMIN -> listOf(
            Triple(strings.tabExplore, Icons.Default.Home, "nav_explore")
        )
    }

    val workspaceSubtitle = when (accountRole) {
        WorkspaceRole.CUSTOMER -> "${strings.customerBadgeLabel} · ${strings.tagline}"
        WorkspaceRole.MERCHANT -> strings.merchantBadgeLabel
        WorkspaceRole.DRIVER -> strings.driverBadgeLabel
        WorkspaceRole.ADMIN -> strings.customerBadgeLabel
    }

    val showCartAction = accountRole == WorkspaceRole.CUSTOMER && !isCartOpen

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        title = {
                            Column {
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = workspaceSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                            }
                        },
                        actions = {
                            if (showCartAction) {
                                IconButton(
                                    onClick = { viewModel.openCart() },
                                    modifier = Modifier.testTag("top_cart_button")
                                ) {
                                    val totalCartQty = cartItems.sumOf { it.quantity }
                                    BadgedBox(
                                        badge = {
                                            if (totalCartQty > 0) {
                                                Badge { Text("$totalCartQty") }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingCart,
                                            contentDescription = strings.cartScreenTitle
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = onSwitchAccountType,
                                modifier = Modifier.testTag("switch_account_type_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = strings.switchAccountType
                                )
                            }
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier.testTag("main_theme_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = if (isDarkTheme) strings.switchToLightMode else strings.switchToDarkMode
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { showLangMenu = true },
                                    modifier = Modifier.testTag("language_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Language,
                                        contentDescription = "Language"
                                    )
                                }
                                DropdownMenu(
                                    expanded = showLangMenu,
                                    onDismissRequest = { showLangMenu = false }
                                ) {
                                    AppLanguage.entries.forEach { entry ->
                                        DropdownMenuItem(
                                            text = { Text(entry.nativeLabel) },
                                            onClick = {
                                                viewModel.setLanguage(entry)
                                                showLangMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = strings.signOut
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useRail && !(accountRole == WorkspaceRole.CUSTOMER && isCartOpen)) {
                        NavigationBar {
                            navItems.forEachIndexed { index, (label, icon, tag) ->
                                NavigationBarItem(
                                    selected = activeTab == index,
                                    onClick = {
                                        activeTab = index
                                        if (accountRole == WorkspaceRole.CUSTOMER && index != 1) {
                                            viewModel.closeOrderTracking()
                                        }
                                    },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag(tag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && !(accountRole == WorkspaceRole.CUSTOMER && isCartOpen)) {
                        NavigationRail {
                            navItems.forEachIndexed { index, (label, icon, tag) ->
                                NavigationRailItem(
                                    selected = activeTab == index,
                                    onClick = {
                                        activeTab = index
                                        if (accountRole == WorkspaceRole.CUSTOMER && index != 1) {
                                            viewModel.closeOrderTracking()
                                        }
                                    },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag(tag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxSize()) {
                            when (val current = state) {
                                is UiState.Loading -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CircularProgressIndicator(modifier = Modifier.size(36.dp))
                                            Text(strings.loadingData, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }

                                is UiState.Error -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(current.message, style = MaterialTheme.typography.bodyMedium)
                                            Button(onClick = { viewModel.bootstrap() }) {
                                                Text(strings.retry)
                                            }
                                        }
                                    }
                                }

                                is UiState.Success -> {
                                    val snapshot = current.data
                                    when (accountRole) {
                                        WorkspaceRole.CUSTOMER -> {
                                            if (isCartOpen) {
                                                CartScreen(
                                                    lang = lang,
                                                    strings = strings,
                                                    selectedZoneId = selectedZoneId,
                                                    cartMerchant = cartMerchant,
                                                    cartItems = cartItems,
                                                    batchRuns = snapshot.batchRuns,
                                                    selectedBatchRun = selectedBatchRun,
                                                    isBusy = isBusy,
                                                    onBack = { viewModel.closeCart() },
                                                    onZoneChange = viewModel::setZone,
                                                    onSelectBatchRun = { viewModel.selectBatchRun(it) },
                                                    onUpdateCartQty = viewModel::updateCartQuantity,
                                                    onClearCart = viewModel::clearCart,
                                                    onPlaceOrder = { handoff, payment, notes ->
                                                        viewModel.placeOrder(
                                                            handoffMode = handoff,
                                                            paymentMethod = payment,
                                                            notes = notes,
                                                            successToast = strings.orderSuccessMsg,
                                                            onSuccess = {
                                                                viewModel.closeCart()
                                                                activeTab = 1
                                                            }
                                                        )
                                                    }
                                                )
                                            } else if (activeTab == 1) {
                                                CustomerOrdersScreen(
                                                    lang = lang,
                                                    strings = strings,
                                                    orders = snapshot.orders,
                                                    trackedOrderId = trackedOrderId,
                                                    onSelectOrder = viewModel::openOrderTracking,
                                                    onCloseTracking = viewModel::closeOrderTracking,
                                                    onLanguageChange = viewModel::setLanguage,
                                                    onRateOrder = viewModel::rateOrder
                                                )
                                            } else {
                                                CustomerExploreScreen(
                                                    lang = lang,
                                                    strings = strings,
                                                    selectedZoneId = selectedZoneId,
                                                    selectedCategory = selectedCategory,
                                                    searchQuery = searchQuery,
                                                    merchants = snapshot.merchants,
                                                    menuItems = snapshot.menuItems,
                                                    batchRuns = snapshot.batchRuns,
                                                    cartMerchant = cartMerchant,
                                                    cartItems = cartItems,
                                                    selectedBatchRun = selectedBatchRun,
                                                    reviews = snapshot.reviews,
                                                    isBusy = isBusy,
                                                    onLanguageChange = viewModel::setLanguage,
                                                    onZoneChange = viewModel::setZone,
                                                    onCategoryChange = viewModel::setCategory,
                                                    onSearchChange = viewModel::setSearchQuery,
                                                    onAddToCart = viewModel::addToCart,
                                                    onUpdateCartQty = viewModel::updateCartQuantity,
                                                    onSelectBatchRun = viewModel::selectBatchRun,
                                                    onOpenCart = { viewModel.openCart() },
                                                    onSubmitReview = { merchantId, menuItemId, targetType, targetName, stars, comment, onDone ->
                                                        viewModel.submitReview(
                                                            merchantId = merchantId,
                                                            menuItemId = menuItemId,
                                                            targetType = targetType,
                                                            targetName = targetName,
                                                            stars = stars,
                                                            comment = comment,
                                                            successToast = strings.reviewPostedMsg,
                                                            onSuccess = onDone
                                                        )
                                                    },
                                                    onMarkReviewHelpful = viewModel::markReviewHelpful,
                                                    onDeleteReview = viewModel::deleteReview
                                                )
                                            }
                                        }

                                        WorkspaceRole.MERCHANT -> {
                                            MerchantDashboardScreen(
                                                lang = lang,
                                                strings = strings,
                                                subTab = activeTab,
                                                merchants = snapshot.merchants,
                                                orders = snapshot.orders,
                                                onToggleMerchantOpen = viewModel::toggleMerchantOpen,
                                                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                                onAddMenuItem = viewModel::addMenuItem
                                            )
                                        }

                                        WorkspaceRole.DRIVER -> {
                                            DriverDashboardScreen(
                                                lang = lang,
                                                strings = strings,
                                                subTab = activeTab,
                                                orders = snapshot.orders,
                                                batchRuns = snapshot.batchRuns,
                                                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                                onUpdateBatchStatus = viewModel::updateBatchStatus,
                                                onOpenBatchTab = { activeTab = 1 }
                                            )
                                        }

                                        WorkspaceRole.ADMIN -> {
                                            // Admin panel moved to a separate application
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
}
