package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.ShoppingBag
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
import com.example.ui.screens.AdminFinanceScreen
import com.example.ui.screens.CustomerExploreScreen
import com.example.ui.screens.CustomerOrdersScreen
import com.example.ui.screens.DabaaOnboardingScreen
import com.example.ui.screens.DabaaSplashScreen
import com.example.ui.screens.DriverDashboardScreen
import com.example.ui.screens.MerchantDashboardScreen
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
            DabaaGoTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val onboardingPrefs = remember(context) { OnboardingPreferences(context.applicationContext) }
    val onboardingState by onboardingPrefs.stateFlow.collectAsStateWithLifecycle(
        initialValue = OnboardingState()
    )

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var showSplash by remember { mutableStateOf(true) }
    var forceOnboarding by remember { mutableStateOf(false) }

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
    when {
        showSplash -> {
            DabaaSplashScreen(
                selectedLanguage = onboardingState.language,
                onFinished = { showSplash = false }
            )
        }
        !onboardingState.completed || forceOnboarding -> {
            DabaaOnboardingScreen(
                selectedLanguage = onboardingState.language,
                onLanguageSelected = { lang ->
                    scope.launch { onboardingPrefs.setLanguage(lang) }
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
                onLanguageSelected = { lang ->
                    scope.launch { onboardingPrefs.setLanguage(lang) }
                },
                onReplayIntro = { forceOnboarding = true },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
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
                    onSignOut = {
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
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val strings = stringsFor(lang)
    val layoutDirection = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by remember { mutableIntStateOf(0) }
    var showLangMenu by remember { mutableStateOf(false) }

    LaunchedEffect(uiMessage) {
        val msg = uiMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val navItems = listOf(
        Triple(strings.tabExplore, Icons.Default.ShoppingBag, "nav_explore"),
        Triple(strings.tabOrders, Icons.Default.ReceiptLong, "nav_orders"),
        Triple(strings.tabMerchant, Icons.Default.Storefront, "nav_merchant"),
        Triple(strings.tabDriver, Icons.Default.DirectionsBike, "nav_driver"),
        Triple(strings.tabAdmin, Icons.Default.Analytics, "nav_admin")
    )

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
                                    text = strings.tagline,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        },
                        actions = {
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
                    if (!useRail) {
                        NavigationBar {
                            navItems.forEachIndexed { index, (label, icon, tag) ->
                                NavigationBarItem(
                                    selected = activeTab == index,
                                    onClick = {
                                        activeTab = index
                                        val role = when (index) {
                                            2 -> WorkspaceRole.MERCHANT
                                            3 -> WorkspaceRole.DRIVER
                                            4 -> WorkspaceRole.ADMIN
                                            else -> WorkspaceRole.CUSTOMER
                                        }
                                        viewModel.setRole(role)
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
                    if (useRail) {
                        NavigationRail {
                            navItems.forEachIndexed { index, (label, icon, tag) ->
                                NavigationRailItem(
                                    selected = activeTab == index,
                                    onClick = { activeTab = index },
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
                                    when (activeTab) {
                                        0 -> CustomerExploreScreen(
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
                                            isBusy = isBusy,
                                            onZoneChange = viewModel::setZone,
                                            onCategoryChange = viewModel::setCategory,
                                            onSearchChange = viewModel::setSearchQuery,
                                            onAddToCart = viewModel::addToCart,
                                            onUpdateCartQty = viewModel::updateCartQuantity,
                                            onSelectBatchRun = viewModel::selectBatchRun,
                                            onClearCart = viewModel::clearCart,
                                            onPlaceOrder = { handoff, payment, notes ->
                                                viewModel.placeOrder(
                                                    handoffMode = handoff,
                                                    paymentMethod = payment,
                                                    notes = notes,
                                                    successToast = strings.orderSuccessMsg,
                                                    onSuccess = { activeTab = 1 }
                                                )
                                            }
                                        )

                                        1 -> CustomerOrdersScreen(
                                            lang = lang,
                                            strings = strings,
                                            orders = snapshot.orders,
                                            onRateOrder = viewModel::rateOrder
                                        )

                                        2 -> MerchantDashboardScreen(
                                            lang = lang,
                                            strings = strings,
                                            merchants = snapshot.merchants,
                                            orders = snapshot.orders,
                                            onToggleMerchantOpen = viewModel::toggleMerchantOpen,
                                            onToggleMerchantApproval = viewModel::toggleMerchantApproval,
                                            onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                            onAddMenuItem = viewModel::addMenuItem
                                        )

                                        3 -> DriverDashboardScreen(
                                            lang = lang,
                                            strings = strings,
                                            orders = snapshot.orders,
                                            onAdvanceOrderStatus = viewModel::advanceOrderStatus
                                        )

                                        4 -> AdminFinanceScreen(
                                            lang = lang,
                                            strings = strings,
                                            orders = snapshot.orders,
                                            batchRuns = snapshot.batchRuns,
                                            financeConfig = snapshot.financeConfig,
                                            onUpdateBatchStatus = viewModel::updateBatchStatus,
                                            onSaveFinanceConfig = viewModel::saveFinanceConfig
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
