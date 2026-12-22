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
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Map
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
import androidx.compose.material3.Surface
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
import com.example.data.DabaaLocalStorage
import com.example.data.DabaaRepository
import com.example.data.OnboardingPreferences
import com.example.data.OnboardingState
import com.example.model.AppLanguage
import com.example.model.OrderStatus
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
import com.example.ui.screens.OrderHistoryScreen
import com.example.ui.screens.RoleSelectionScreen
import com.example.ui.theme.DabaaGoTheme
import com.example.ui.viewmodel.DabaaViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

import android.content.Intent
import com.example.notifications.OrderStatusNotifier

class MainActivity : ComponentActivity() {
    private var pendingTrackedOrderId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingTrackedOrderId.value = intent?.getStringExtra(OrderStatusNotifier.EXTRA_TRACKED_ORDER_ID)
        enableEdgeToEdge()
        setContent {
            DabaaGoApp(
                initialTrackedOrderId = pendingTrackedOrderId.value,
                onTrackedOrderConsumed = { pendingTrackedOrderId.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(OrderStatusNotifier.EXTRA_TRACKED_ORDER_ID)?.let { orderId ->
            pendingTrackedOrderId.value = orderId
        }
    }
}

@Composable
fun DabaaGoApp(
    initialTrackedOrderId: String? = null,
    onTrackedOrderConsumed: () -> Unit = {}
) {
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
            onToggleTheme = onToggleTheme,
            initialTrackedOrderId = initialTrackedOrderId,
            onTrackedOrderConsumed = onTrackedOrderConsumed
        )
    }
}

@Composable
fun AppNavigation(
    onboardingPrefs: OnboardingPreferences,
    onboardingState: OnboardingState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    initialTrackedOrderId: String? = null,
    onTrackedOrderConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    val firebaseAuth = remember(context) {
        runCatching {
            val appCtx = context.applicationContext
            if (FirebaseApp.getApps(appCtx).isEmpty()) {
                FirebaseApp.initializeApp(appCtx)
            }
            if (FirebaseApp.getApps(appCtx).isNotEmpty()) Firebase.auth else null
        }.getOrNull()
    }

    var currentUser by remember(firebaseAuth) { mutableStateOf(firebaseAuth?.currentUser) }
    var showSplash by remember { mutableStateOf(true) }
    var forceOnboarding by remember { mutableStateOf(false) }
    var forceRoleSelection by remember { mutableStateOf(false) }

    DisposableEffect(firebaseAuth) {
        val authInstance = firebaseAuth
        if (authInstance == null) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
            }
            authInstance.addAuthStateListener(listener)
            onDispose { authInstance.removeAuthStateListener(listener) }
        }
    }

    LaunchedEffect(firebaseAuth) {
        val authInstance = firebaseAuth ?: return@LaunchedEffect
        val cm = credentialManager ?: return@LaunchedEffect
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = cm,
                onAuthSuccess = { currentUser = authInstance.currentUser },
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
        firebaseAuth == null -> {
            val strings = stringsFor(onboardingState.language)
            val layoutDirection = if (onboardingState.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.widthIn(max = 420.dp)
                    ) {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (onboardingState.language) {
                                AppLanguage.AR -> "تعذر تهيئة إعدادات Firebase داخل هذا البناء. تأكد من تطابق ملف google-services.json مع معرّف التطبيق (com.aistudio.dabaago.m4k9tx) وأعد بناء النسخة."
                                AppLanguage.RU -> "Не удалось инициализировать Firebase в этой сборке. Проверьте, что google-services.json соответствует пакету com.aistudio.dabaago.m4k9tx."
                                AppLanguage.EN -> "Firebase could not be initialized in this build. Verify that google-services.json includes com.aistudio.dabaago.m4k9tx and rebuild."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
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
                initialZoneId = onboardingState.defaultZoneId,
                initialDisplayName = onboardingState.customDisplayName,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onLanguageSelected = { lang ->
                    scope.launch { onboardingPrefs.setLanguage(lang) }
                },
                onAccountTypeSelected = { role ->
                    scope.launch { onboardingPrefs.setAccountType(role) }
                },
                onSaveSetupDraft = { role, zoneId, customName, markPending ->
                    onboardingPrefs.saveAuthSetupDraft(
                        role = role,
                        defaultZoneId = zoneId,
                        customDisplayName = customName,
                        markPendingSetup = markPending
                    )
                },
                onReplayIntro = { forceOnboarding = true },
                onAuthSuccess = { currentUser = firebaseAuth.currentUser }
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
                val resolvedName = onboardingState.customDisplayName.ifBlank {
                    user.displayName ?: user.email ?: "El Dabaa User"
                }
                val viewModel: DabaaViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val databaseId = runCatching {
                                app.getString(R.string.firestore_database_id)
                            }.getOrDefault("")
                            val db = if (databaseId.isNotBlank()) {
                                runCatching { FirebaseFirestore.getInstance(databaseId) }
                                    .getOrElse { FirebaseFirestore.getInstance() }
                            } else {
                                FirebaseFirestore.getInstance()
                            }
                            DabaaViewModel(
                                repository = DabaaRepository(db),
                                currentUserId = user.uid,
                                displayName = resolvedName,
                                initialLanguage = onboardingState.language,
                                initialZoneId = onboardingState.defaultZoneId,
                                initialRole = selectedAccountType,
                                localStorage = DabaaLocalStorage(app.applicationContext)
                            )
                        }
                    }
                )
                LaunchedEffect(user.uid, onboardingState.hasPendingSetup) {
                    if (onboardingState.hasPendingSetup) {
                        viewModel.applyAccountRegistrationSetup(
                            customName = onboardingState.customDisplayName,
                            zoneId = onboardingState.defaultZoneId,
                            role = selectedAccountType
                        )
                        onboardingPrefs.clearPendingSetup()
                    }
                }
                DabaaMainShell(
                    viewModel = viewModel,
                    accountRole = selectedAccountType,
                    isDarkTheme = isDarkTheme,
                    notificationsEnabled = onboardingState.orderNotificationsEnabled,
                    initialTrackedOrderId = initialTrackedOrderId,
                    onTrackedOrderConsumed = onTrackedOrderConsumed,
                    onToggleNotifications = { enabled ->
                        scope.launch { onboardingPrefs.setOrderNotificationsEnabled(enabled) }
                    },
                    onToggleTheme = onToggleTheme,
                    onSyncLanguage = { lang ->
                        scope.launch { onboardingPrefs.setLanguage(lang) }
                    },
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
    notificationsEnabled: Boolean,
    initialTrackedOrderId: String? = null,
    onTrackedOrderConsumed: () -> Unit = {},
    onToggleNotifications: (Boolean) -> Unit,
    onToggleTheme: () -> Unit,
    onSyncLanguage: (AppLanguage) -> Unit,
    onSwitchAccountType: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.marketplaceState.collectAsStateWithLifecycle()
    val lang by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedZoneId by viewModel.selectedZoneId.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val cartMerchant by viewModel.cartMerchant.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val selectedBatchRunId by viewModel.selectedBatchRunId.collectAsStateWithLifecycle()
    val isCartOpen by viewModel.isCartOpen.collectAsStateWithLifecycle()
    val trackedOrderId by viewModel.trackedOrderId.collectAsStateWithLifecycle()
    val statusAlerts by viewModel.statusAlerts.collectAsStateWithLifecycle()
    val latestStatusAlert by viewModel.latestStatusAlert.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val isUsingOfflineOrdersCache by viewModel.isUsingOfflineOrdersCache.collectAsStateWithLifecycle()

    val strings = stringsFor(lang)
    val layoutDirection = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by remember(accountRole) { mutableIntStateOf(0) }
    var showLangMenu by remember { mutableStateOf(false) }

    LaunchedEffect(initialTrackedOrderId, accountRole) {
        if (!initialTrackedOrderId.isNullOrBlank() && accountRole == WorkspaceRole.CUSTOMER) {
            activeTab = 1
            viewModel.closeCart()
            viewModel.openOrderTracking(initialTrackedOrderId)
            onTrackedOrderConsumed()
        }
    }

    LaunchedEffect(accountRole) {
        viewModel.setRole(accountRole)
        if (accountRole != WorkspaceRole.CUSTOMER) {
            viewModel.closeCart()
            viewModel.closeOrderTracking()
        }
    }

    LaunchedEffect(latestStatusAlert) {
        val alert = latestStatusAlert ?: return@LaunchedEffect
        if (notificationsEnabled) {
            OrderStatusNotifier.showStatusNotification(context, alert, strings)
            snackbarHostState.showSnackbar("${alert.title} — ${alert.message}")
        }
        viewModel.consumeLatestStatusAlert()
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
            Triple(strings.tabOrders, Icons.Default.ReceiptLong, "nav_orders"),
            Triple(strings.tabOrderHistory, Icons.Default.History, "nav_order_history")
        )
        WorkspaceRole.MERCHANT -> listOf(
            Triple(strings.merchantTabOrders, Icons.Default.ReceiptLong, "nav_merchant_orders"),
            Triple(strings.merchantTabCatalog, Icons.Default.Storefront, "nav_merchant_catalog")
        )
        WorkspaceRole.DRIVER -> listOf(
            Triple(strings.driverTabTasks, Icons.Default.DirectionsBike, "nav_driver_tasks"),
            Triple(strings.driverOpenLiveMapBtn, Icons.Default.Map, "nav_driver_live_map")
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
    val activeOrdersCount = remember(state, accountRole) {
        if (accountRole != WorkspaceRole.CUSTOMER) 0
        else (state as? UiState.Success)?.data?.orders?.count {
            val st = it.statusEnum()
            st != OrderStatus.DELIVERED && st != OrderStatus.CANCELLED
        } ?: 0
    }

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
                                                onSyncLanguage(entry)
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
                    if (!useRail && navItems.size > 1 && !(accountRole == WorkspaceRole.CUSTOMER && isCartOpen)) {
                        NavigationBar {
                            navItems.forEachIndexed { index, (label, icon, tag) ->
                                NavigationBarItem(
                                    selected = activeTab == index,
                                    onClick = {
                                        activeTab = index
                                        if (accountRole == WorkspaceRole.CUSTOMER && index != 1 && index != 2) {
                                            viewModel.closeOrderTracking()
                                        }
                                    },
                                    icon = {
                                        if (accountRole == WorkspaceRole.CUSTOMER && index == 1 && activeOrdersCount > 0) {
                                            BadgedBox(badge = { Badge { Text("$activeOrdersCount") } }) {
                                                Icon(icon, contentDescription = label)
                                            }
                                        } else {
                                            Icon(icon, contentDescription = label)
                                        }
                                    },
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
                    if (useRail && navItems.size > 1 && !(accountRole == WorkspaceRole.CUSTOMER && isCartOpen)) {
                        NavigationRail {
                            navItems.forEachIndexed { index, (label, icon, tag) ->
                                NavigationRailItem(
                                    selected = activeTab == index,
                                    onClick = {
                                        activeTab = index
                                        if (accountRole == WorkspaceRole.CUSTOMER && index != 1 && index != 2) {
                                            viewModel.closeOrderTracking()
                                        }
                                    },
                                    icon = {
                                        if (accountRole == WorkspaceRole.CUSTOMER && index == 1 && activeOrdersCount > 0) {
                                            BadgedBox(badge = { Badge { Text("$activeOrdersCount") } }) {
                                                Icon(icon, contentDescription = label)
                                            }
                                        } else {
                                            Icon(icon, contentDescription = label)
                                        }
                                    },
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
                        Column(modifier = Modifier.widthIn(max = 840.dp).fillMaxSize()) {
                            if (isUsingOfflineOrdersCache && accountRole == WorkspaceRole.CUSTOMER && (activeTab == 1 || activeTab == 2)) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("offline_orders_cache_banner")
                                ) {
                                    Text(
                                        text = strings.offlineOrdersCacheNotice,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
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
                                                    selectedBatchRunId = selectedBatchRunId,
                                                    isBusy = isBusy,
                                                    onBack = { viewModel.closeCart() },
                                                    onZoneChange = viewModel::setZone,
                                                    onUpdateCartQty = viewModel::updateCartQuantity,
                                                    onClearCart = viewModel::clearCart,
                                                    onClearBatchRun = { viewModel.selectBatchRun(null) },
                                                    onSelectBatchRun = viewModel::selectBatchRun,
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
                                                    onLanguageChange = { selectedLang ->
                                                        viewModel.setLanguage(selectedLang)
                                                        onSyncLanguage(selectedLang)
                                                    },
                                                    onRateOrder = viewModel::rateOrder,
                                                    onCancelOrder = { orderId ->
                                                        viewModel.advanceOrderStatus(orderId, OrderStatus.CANCELLED)
                                                    },
                                                    onOpenOrderHistory = {
                                                        viewModel.closeOrderTracking()
                                                        activeTab = 2
                                                    },
                                                    onReorder = { order ->
                                                        viewModel.reorderFromOrder(
                                                            order = order,
                                                            merchants = snapshot.merchants,
                                                            menuItems = snapshot.menuItems,
                                                            unavailableStoreMsg = strings.reorderStoreClosedMsg,
                                                            unavailableItemsMsg = strings.reorderItemsUnavailableMsg,
                                                            reorderedToast = strings.reorderSuccessMsg,
                                                            onOpenedCart = { viewModel.closeOrderTracking() }
                                                        )
                                                    },
                                                    merchants = snapshot.merchants,
                                                    statusAlerts = statusAlerts,
                                                    notificationsEnabled = notificationsEnabled,
                                                    onToggleNotifications = onToggleNotifications,
                                                    onSendTestNotification = { order ->
                                                        viewModel.emitTestStatusAlert(order)
                                                    }
                                                )
                                            } else if (activeTab == 2) {
                                                OrderHistoryScreen(
                                                    lang = lang,
                                                    strings = strings,
                                                    orders = snapshot.orders,
                                                    trackedOrderId = trackedOrderId,
                                                    onSelectOrder = viewModel::openOrderTracking,
                                                    onCloseTracking = viewModel::closeOrderTracking,
                                                    onLanguageChange = { selectedLang ->
                                                        viewModel.setLanguage(selectedLang)
                                                        onSyncLanguage(selectedLang)
                                                    },
                                                    onRateOrder = viewModel::rateOrder,
                                                    onReorder = { order ->
                                                        viewModel.reorderFromOrder(
                                                            order = order,
                                                            merchants = snapshot.merchants,
                                                            menuItems = snapshot.menuItems,
                                                            unavailableStoreMsg = strings.reorderStoreClosedMsg,
                                                            unavailableItemsMsg = strings.reorderItemsUnavailableMsg,
                                                            reorderedToast = strings.reorderSuccessMsg,
                                                            onOpenedCart = { viewModel.closeOrderTracking() }
                                                        )
                                                    },
                                                    onBrowseStores = {
                                                        viewModel.closeOrderTracking()
                                                        activeTab = 0
                                                    },
                                                    merchants = snapshot.merchants,
                                                    statusAlerts = statusAlerts,
                                                    notificationsEnabled = notificationsEnabled,
                                                    onToggleNotifications = onToggleNotifications,
                                                    onSendTestNotification = { order ->
                                                        viewModel.emitTestStatusAlert(order)
                                                    }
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
                                                    cartMerchant = cartMerchant,
                                                    cartItems = cartItems,
                                                    reviews = snapshot.reviews,
                                                    orders = snapshot.orders,
                                                    selectedBatchRunId = selectedBatchRunId,
                                                    isBusy = isBusy,
                                                    onLanguageChange = { selectedLang ->
                                                        viewModel.setLanguage(selectedLang)
                                                        onSyncLanguage(selectedLang)
                                                    },
                                                    onZoneChange = viewModel::setZone,
                                                    onCategoryChange = viewModel::setCategory,
                                                    onSearchChange = viewModel::setSearchQuery,
                                                    onSelectBatchRun = viewModel::selectBatchRun,
                                                    onAddToCart = viewModel::addToCart,
                                                    onUpdateCartQty = viewModel::updateCartQuantity,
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
                                                menuItems = snapshot.menuItems,
                                                orders = snapshot.orders,
                                                onToggleMerchantOpen = viewModel::toggleMerchantOpen,
                                                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                                onAddMenuItem = { mId, ar, en, ru, price, unit ->
                                                    viewModel.addMenuItem(
                                                        merchantId = mId,
                                                        nameAr = ar,
                                                        nameEn = en,
                                                        nameRu = ru,
                                                        priceEgp = price,
                                                        unitLabel = unit,
                                                        successToast = strings.productSavedMsg
                                                    )
                                                },
                                                onUpdateMenuItem = { itemId, ar, en, ru, price, unit, avail ->
                                                    viewModel.updateMenuItem(
                                                        itemId = itemId,
                                                        nameAr = ar,
                                                        nameEn = en,
                                                        nameRu = ru,
                                                        priceEgp = price,
                                                        unitLabel = unit,
                                                        available = avail,
                                                        successToast = strings.productSavedMsg
                                                    )
                                                },
                                                onToggleMenuItemAvailable = viewModel::toggleMenuItemAvailable,
                                                onDeleteMenuItem = { itemId ->
                                                    viewModel.deleteMenuItem(
                                                        itemId = itemId,
                                                        successToast = strings.productDeletedMsg
                                                    )
                                                }
                                            )
                                        }

                                        WorkspaceRole.DRIVER -> {
                                            DriverDashboardScreen(
                                                lang = lang,
                                                strings = strings,
                                                orders = snapshot.orders,
                                                merchants = snapshot.merchants,
                                                subTab = activeTab,
                                                onSwitchToTasksTab = { activeTab = 0 },
                                                onAdvanceOrderStatus = viewModel::advanceOrderStatus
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
}
