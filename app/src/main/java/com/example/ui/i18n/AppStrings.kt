package com.example.ui.i18n

import androidx.compose.runtime.Immutable
import com.example.model.AppLanguage
import com.example.model.HandoffMode
import com.example.model.MerchantCategory
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.WorkspaceRole

@Immutable
interface DabaaStrings {
    val appTitle: String
    val tagline: String
    val signInTitle: String
    val signInSubtitle: String
    val signInWithGoogle: String
    val signOut: String
    val egp: String
    val mins: String
    val selectZone: String
    val searchHint: String
    val allCategories: String
    val openLabel: String
    val closedLabel: String
    val approvalRequiredLabel: String
    val independentLabel: String
    val trilingualReady: String
    val viewMenu: String
    val addToCart: String
    val cartTitle: String
    val itemsLabel: String
    val subtotalLabel: String
    val deliveryFeeLabel: String
    val serviceFeeLabel: String
    val totalLabel: String
    val handoffLabel: String
    val paymentLabel: String
    val notesPlaceholder: String
    val placeOrder: String
    val clearCart: String
    val orderSuccessMsg: String
    val noOrdersYet: String
    val noOrdersHint: String
    val rateOrder: String
    val ratedLabel: String
    val tabExplore: String
    val tabOrders: String
    val tabMerchant: String
    val tabDriver: String
    val tabAdmin: String
    val merchantQueueTitle: String
    val acceptOrder: String
    val startPreparing: String
    val markReady: String
    val cancelOrder: String
    val storeOpenToggle: String
    val addProductTitle: String
    val productNameAr: String
    val productNameEn: String
    val productNameRu: String
    val productPriceEgp: String
    val productUnit: String
    val saveProduct: String
    val driverHeader: String
    val driverEarningsLabel: String
    val driverCashOnHandLabel: String
    val driverTripsCompleted: String
    val claimPickup: String
    val markDelivered: String
    val payoutLabel: String
    val collectCashLabel: String
    val prepaidLabel: String
    val adminLiveKpis: String
    val gmvLabel: String
    val platformRevLabel: String
    val contributionLabel: String
    val breakEvenProgress: String
    val unitEconSimulator: String
    val aovLabel: String
    val commissionLabel: String
    val driverPayInputLabel: String
    val fixedMonthlyLabel: String
    val revPerOrderLabel: String
    val contribPerOrderLabel: String
    val breakEvenMonthlyLabel: String
    val saveScenario: String
    val retry: String
    val loadingData: String
    val approvalToggleLabel: String
    val splashSubtitle: String
    val skip: String
    val next: String
    val getStarted: String
    val replayIntro: String
    val onboardTitle1: String
    val onboardDesc1: String
    val onboardBadge1: String
    val onboardTitle2: String
    val onboardDesc2: String
    val onboardBadge2: String
    val onboardTitle3: String
    val onboardDesc3: String
    val onboardBadge3: String
    val homeGreeting: String
    val storeSectionsTitle: String
    val storeSectionsSubtitle: String
    val availableStoresTitle: String
    val quickEssentialsTitle: String
    val clearFilter: String
    val noMatchingStores: String
    val storesCountSuffix: String
    val sectionSubRestaurants: String
    val sectionSubWater: String
    val sectionSubSupermarket: String
    val sectionSubPharmacy: String
    val backLabel: String
    val searchInStoreHint: String
    val storeDepartmentsLabel: String
    val viewCartAndCheckout: String
    val storeApprovalNotice: String
    val storeClosedNotice: String
    val noProductsInStore: String
    val deliveryFeeFromZone: String
    val cartScreenTitle: String
    val cartEmptyTitle: String
    val cartEmptyHint: String
    val browseStoresBtn: String
    val cartItemsSection: String
    val deliveryOptionsSection: String
    val costSummarySection: String
    val removeItemDesc: String
    val deliveryAddressLabel: String
    val deliveryAddressHint: String
    val quickLandmarksLabel: String
    val confirmAddressCardTitle: String
    val deliveringToPrefix: String
    val addMoreItemsBtn: String
    val orderTrackingTitle: String
    val liveSyncBadge: String
    val trackOrderBtn: String
    val orderDetailsSection: String
    val orderNumberLabel: String
    val orderCancelledDesc: String
    val activeOrderBannerTitle: String
    val stageReviewTitle: String
    val stageReviewDesc: String
    val stagePreparingTitle: String
    val stagePreparingDesc: String
    val stageReadyForPickupTitle: String
    val stageReadyForPickupDesc: String
    val stageOnTheWayTitle: String
    val stageOnTheWayDesc: String
    val stageDeliveredTitle: String
    val stageDeliveredDesc: String
    val courierSectionTitle: String
    val courierWaitingPrep: String
    val courierReadyPickup: String
    val courierOnWay: String
    val courierArrived: String
    val estimatedArrivalLabel: String
    val cancelPendingOrderBtn: String
    val switchToDarkMode: String
    val switchToLightMode: String
    val reviewsSectionTitle: String
    val writeStoreReviewBtn: String
    val rateProductBtn: String
    val allReviewsFilter: String
    val storeReviewsFilter: String
    val productReviewsFilter: String
    val reviewsCountSuffix: String
    val noReviewsYet: String
    val helpfulBtn: String
    val reviewDialogTitle: String
    val reviewTargetLabel: String
    val wholeStoreOption: String
    val yourRatingLabel: String
    val reviewCommentHint: String
    val submitReviewBtn: String
    val reviewPostedMsg: String
    val deleteReviewDesc: String
    val storeTargetTag: String
    val productTargetTag: String
    val chooseAccountTypeTitle: String
    val chooseAccountTypeSubtitle: String
    val roleCustomerTitle: String
    val roleCustomerDesc: String
    val roleMerchantTitle: String
    val roleMerchantDesc: String
    val roleDriverTitle: String
    val roleDriverDesc: String
    val continueToWorkspace: String
    val switchAccountType: String
    val customerBadgeLabel: String
    val merchantBadgeLabel: String
    val driverBadgeLabel: String
    val merchantTabOrders: String
    val merchantTabCatalog: String
    val driverTabTasks: String
    val pickRoleHintBeforeSignIn: String
    val activeStoreLabel: String
    val allStoresFilter: String
    val onboardRoleBadge: String
    val driverOnlineLabel: String
    val driverOfflineLabel: String
    val driverRegionAll: String
    val driverRegionDabaa: String
    val driverRegionSidi: String
    val driverStatusAvailable: String
    val driverStatusInProgress: String
    val driverStatusPreparing: String
    val driverStatusCompleted: String
    val driverPickupFromLabel: String
    val driverDeliverToLabel: String
    val driverUpdateStatusBtn: String
    val driverUpdateStatusTitle: String
    val driverAwaitingMerchantMsg: String
    val driverNoTasksInRegion: String
    val driverNoTasksHint: String
    val driverZonesCoverageTitle: String
    val rejectOrder: String
    val merchantPendingKpi: String
    val merchantPrepKpi: String
    val merchantSalesKpi: String
    val merchantOrderFilterPending: String
    val merchantOrderFilterActive: String
    val merchantOrderFilterHistory: String
    val merchantProductsTitle: String
    val editProductTitle: String
    val editPriceBtn: String
    val deleteProductTitle: String
    val deleteProductConfirm: String
    val productAvailableLabel: String
    val productOutOfStockLabel: String
    val productSavedMsg: String
    val productDeletedMsg: String
    val rejectOrderConfirmTitle: String
    val rejectOrderConfirmBody: String
    val confirmBtn: String
    val noProductsYetMerchant: String
    val areaFilterTitle: String
    val areaFilterAll: String
    val areaFilterDabaaCity: String
    val areaFilterNewResidential: String
    val areaFilterSidi: String
    val browseProductsAction: String
    val heroCoveragePill: String
    val openStoresNowSuffix: String
    val featuredStoresTitle: String
    val deliveryShortLabel: String
    val authModeSignInTab: String
    val authModeSignUpTab: String
    val createAccountWithGoogle: String
    val authFirebaseVerifiedBadge: String
    val authSignInHeading: String
    val authSignUpHeading: String
    val authSignUpSubtitle: String
    val authFullNameLabel: String
    val authFullNameHint: String
    val authPreferredZoneLabel: String
    val authAccountCoverageCustomer: String
    val authAccountCoverageDriver: String
    val authGoogleAccountNotice: String
    val authSwitchToSignUpPrompt: String
    val authSwitchToSignInPrompt: String
    val tabOrderHistory: String
    val orderHistoryTitle: String
    val orderHistorySubtitle: String
    val historyTotalOrdersLabel: String
    val historyTotalSpentLabel: String
    val historyFavoriteStoreLabel: String
    val historyFilterAll: String
    val historyFilterDelivered: String
    val historyFilterCancelled: String
    val historySearchHint: String
    val reorderBtn: String
    val viewReceiptBtn: String
    val historyEmptyTitle: String
    val historyEmptyHint: String
    val historyNoMatchesTitle: String
    val reorderSuccessMsg: String
    val reorderStoreClosedMsg: String
    val reorderItemsUnavailableMsg: String
    val viewOrderHistoryBtn: String
    val driverLiveMapTitle: String
    val driverOpenLiveMapBtn: String
    val driverTrackRouteBtn: String
    val driverSeaLabel: String
    val driverCoastalRoadLabel: String
    val driverNasserStreetLabel: String
    val driverMapZoomInDesc: String
    val driverMapZoomOutDesc: String
    val driverMapRecenterDesc: String
    val driverMapTapZoneHint: String
    val driverRouteCheckpointsTitle: String
    val driverCheckpoint1Title: String
    val driverCheckpoint2Title: String
    val driverCheckpoint3Title: String
    val driverCheckpoint4Title: String
    val driverNoActiveRouteTitle: String
    val driverNoActiveRouteDesc: String
    val fathallaBatchSectionTitle: String
    val fathallaBatchSectionSubtitle: String
    val fathallaBatchBadge: String
    val fathallaBatchSavingsNote: String
    val fathallaBatchBookBtn: String
    val fathallaBatchSelectedBtn: String
    val fathallaBatchBookedCountSuffix: String
    val fathallaBatchCartTitle: String
    val fathallaBatchSwitchDirectBtn: String
    val fathallaBatchDepartureLabel: String
    val cartSavedLocallyLabel: String
    val offlineOrdersCacheNotice: String
    val localDabaaStoresTitle: String
    val localDabaaStoresSubtitle: String
    val startingFromPricePrefix: String
    val cityProductsCatalogTitle: String
    val cityProductsCatalogSubtitle: String
    val sortLowestPriceLabel: String
    val showAllProductsBtn: String
    val showFewerProductsBtn: String
    val itemCategoriesFilterLabel: String
    val cartSelectBatchTripTitle: String
    val cartDirectDeliveryOption: String
    val cartBatchSavingsLabel: String
    val trackingNotifChannelName: String
    val trackingNotifChannelDesc: String
    val notifBodyAccepted: String
    val trackingNotifCardTitle: String
    val trackingNotifEnabledDesc: String
    val trackingNotifPausedDesc: String
    val trackingNotifPermissionTitle: String
    val trackingNotifPermissionDesc: String
    val trackingEnableNotifBtn: String
    val trackingNotifTestBtn: String
    val trackingNotifTestSentMsg: String
    val trackingNotifLogTitle: String
    val trackingNotifEmptyLog: String
    val trackingMapSectionTitle: String
    val trackingZoneAccessLabel: String
    val trackingBatchRunBadge: String

    fun roleLabel(role: WorkspaceRole): String = when (role) {
        WorkspaceRole.CUSTOMER -> roleCustomerTitle
        WorkspaceRole.MERCHANT -> roleMerchantTitle
        WorkspaceRole.DRIVER -> roleDriverTitle
        WorkspaceRole.ADMIN -> roleCustomerTitle
    }

    fun categoryLabel(cat: MerchantCategory, lang: AppLanguage): String = when (cat) {
        MerchantCategory.RESTAURANT -> when (lang) {
            AppLanguage.AR -> "المطاعم المحلية"
            AppLanguage.EN -> "Local Restaurants"
            AppLanguage.RU -> "Местные рестораны"
        }
        MerchantCategory.SUPERMARKET -> when (lang) {
            AppLanguage.AR -> "سوبر ماركت وبقالة"
            AppLanguage.EN -> "Supermarkets"
            AppLanguage.RU -> "Супермаркеты"
        }
        MerchantCategory.PHARMACY -> when (lang) {
            AppLanguage.AR -> "الصيدليات"
            AppLanguage.EN -> "Pharmacies"
            AppLanguage.RU -> "Аптеки"
        }
        MerchantCategory.BAKERY_WATER -> when (lang) {
            AppLanguage.AR -> "توصيل المياه والمخابز"
            AppLanguage.EN -> "Water Delivery & Bakery"
            AppLanguage.RU -> "Доставка воды и хлеб"
        }
        MerchantCategory.FATHALLA_BATCH -> when (lang) {
            AppLanguage.AR -> "سوبر ماركت وبقالة"
            AppLanguage.EN -> "Supermarkets"
            AppLanguage.RU -> "Супермаркеты"
        }
    }

    fun handoffLabel(mode: HandoffMode, lang: AppLanguage): String = when (mode) {
        HandoffMode.DOORSTEP -> when (lang) {
            AppLanguage.AR -> "لباب الشقة/المنزل"
            AppLanguage.EN -> "Doorstep"
            AppLanguage.RU -> "До двери"
        }
        HandoffMode.GATE_HANDOFF -> when (lang) {
            AppLanguage.AR -> "استلام عند البوابة"
            AppLanguage.EN -> "Gate Handoff"
            AppLanguage.RU -> "У КПП / ворот"
        }
        HandoffMode.FATHALLA_BATCH -> when (lang) {
            AppLanguage.AR -> "توصيل رحلة فتح الله المجمعة"
            AppLanguage.EN -> "Fathalla Batch Trip"
            AppLanguage.RU -> "Сборный рейс Fathalla"
        }
    }

    fun paymentLabel(method: PaymentMethod, lang: AppLanguage): String = when (method) {
        PaymentMethod.CASH -> when (lang) {
            AppLanguage.AR -> "كاش عند الاستلام"
            AppLanguage.EN -> "Cash on Delivery"
            AppLanguage.RU -> "Наличными (EGP)"
        }
        PaymentMethod.INSTAPAY -> "InstaPay"
        PaymentMethod.WALLET -> when (lang) {
            AppLanguage.AR -> "محفظة إلكترونية"
            AppLanguage.EN -> "Mobile Wallet"
            AppLanguage.RU -> "Эл. кошелёк"
        }
    }

    fun orderStatusLabel(status: OrderStatus, lang: AppLanguage): String = when (status) {
        OrderStatus.PENDING -> when (lang) {
            AppLanguage.AR -> "في انتظار موافقة التاجر"
            AppLanguage.EN -> "Pending Acceptance"
            AppLanguage.RU -> "Ожидает подтверждения"
        }
        OrderStatus.ACCEPTED -> when (lang) {
            AppLanguage.AR -> "تم قبول الطلب"
            AppLanguage.EN -> "Accepted"
            AppLanguage.RU -> "Принят"
        }
        OrderStatus.PREPARING -> when (lang) {
            AppLanguage.AR -> "جاري التجهيز"
            AppLanguage.EN -> "Preparing"
            AppLanguage.RU -> "Готовится"
        }
        OrderStatus.READY_FOR_PICKUP -> when (lang) {
            AppLanguage.AR -> "جاهز لاستلام المندوب"
            AppLanguage.EN -> "Ready for Pickup"
            AppLanguage.RU -> "Готов к выдаче"
        }
        OrderStatus.PICKED_UP -> when (lang) {
            AppLanguage.AR -> "في الطريق إليك"
            AppLanguage.EN -> "Out for Delivery"
            AppLanguage.RU -> "В пути к вам"
        }
        OrderStatus.DELIVERED -> when (lang) {
            AppLanguage.AR -> "تم التوصيل"
            AppLanguage.EN -> "Delivered"
            AppLanguage.RU -> "Доставлен"
        }
        OrderStatus.CANCELLED -> when (lang) {
            AppLanguage.AR -> "ملغي"
            AppLanguage.EN -> "Cancelled"
            AppLanguage.RU -> "Отменён"
        }
    }

    fun storeAisleLabel(aisleKey: String, lang: AppLanguage): String = when (aisleKey) {
        "WATER_BEVERAGES" -> when (lang) {
            AppLanguage.AR -> "المياه والمشروبات"
            AppLanguage.EN -> "Water & Drinks"
            AppLanguage.RU -> "Вода и напитки"
        }
        "DAIRY_GROCERY" -> when (lang) {
            AppLanguage.AR -> "الألبان والبقالة"
            AppLanguage.EN -> "Dairy & Pantry"
            AppLanguage.RU -> "Молочное и бакалея"
        }
        "FRESH_PRODUCE" -> when (lang) {
            AppLanguage.AR -> "اللحوم والخضروات"
            AppLanguage.EN -> "Meat & Produce"
            AppLanguage.RU -> "Мясо и овощи"
        }
        "COFFEE_SNACKS" -> when (lang) {
            AppLanguage.AR -> "القهوة والسناكس"
            AppLanguage.EN -> "Coffee & Snacks"
            AppLanguage.RU -> "Кофе и снеки"
        }
        "BAKERY" -> when (lang) {
            AppLanguage.AR -> "المخبوزات الطازجة"
            AppLanguage.EN -> "Fresh Bakery"
            AppLanguage.RU -> "Свежая выпечка"
        }
        "GRILLS_MEALS" -> when (lang) {
            AppLanguage.AR -> "المشويات والوجبات"
            AppLanguage.EN -> "Grills & Hot Meals"
            AppLanguage.RU -> "Гриль и горячие блюда"
        }
        "SANDWICHES" -> when (lang) {
            AppLanguage.AR -> "السندوتشات"
            AppLanguage.EN -> "Wraps & Sandwiches"
            AppLanguage.RU -> "Шаурма и сэндвичи"
        }
        "PHARMACY_CARE" -> when (lang) {
            AppLanguage.AR -> "الأدوية والفيتامينات"
            AppLanguage.EN -> "Vitamins & Care"
            AppLanguage.RU -> "Аптека и уход"
        }
        else -> when (lang) {
            AppLanguage.AR -> "منتجات مختارة"
            AppLanguage.EN -> "Featured Items"
            AppLanguage.RU -> "Популярные товары"
        }
    }
}

fun stringsFor(lang: AppLanguage): DabaaStrings = when (lang) {
    AppLanguage.AR -> ArDabaaStrings
    AppLanguage.EN -> EnDabaaStrings
    AppLanguage.RU -> RuDabaaStrings
}

@Immutable
private object ArDabaaStrings : DabaaStrings {
    override val appTitle = "DabaaGo الضبعة"
    override val tagline = "توصيل الضبعة والمدينة السكنية وسيدي عبد الرحمن"
    override val signInTitle = "أهلاً بك في DabaaGo"
    override val signInSubtitle = "اطلب أكل وبقالة وصيدلية من متاجر الضبعة والمدينة السكنية وفتح الله ماركت سيدي عبد الرحمن بـ 3 لغات."
    override val signInWithGoogle = "الدخول بحساب Google"
    override val signOut = "تسجيل خروج"
    override val egp = "ج.م"
    override val mins = "دقيقة"
    override val selectZone = "نطاق التوصيل"
    override val searchHint = "ابحث عن مطعم، بقالة، دواء، أو صنف..."
    override val allCategories = "الكل"
    override val openLabel = "مفتوح"
    override val closedLabel = "مغلق"
    override val approvalRequiredLabel = "يتطلب موافقة إدارة"
    override val independentLabel = "تاجر مستقل"
    override val trilingualReady = "منيو عربي / EN / RU"
    override val viewMenu = "عرض القائمة"
    override val addToCart = "أضف"
    override val cartTitle = "سلة الطلب ومراجعة التكلفة"
    override val itemsLabel = "أصناف"
    override val subtotalLabel = "قيمة الطلبات"
    override val deliveryFeeLabel = "رسوم التوصيل حسب النطاق"
    override val serviceFeeLabel = "رسوم الخدمة"
    override val totalLabel = "الإجمالي على العميل"
    override val handoffLabel = "طريقة التسليم"
    override val paymentLabel = "طريقة الدفع"
    override val notesPlaceholder = "رقم العمارة / البوابة / ملاحظات للمندوب..."
    override val placeOrder = "تأكيد وإرسال الطلب"
    override val clearCart = "تفريغ"
    override val orderSuccessMsg = "تم إرسال طلبك بنجاح! تقدر تتابعه لحظياً."
    override val noOrdersYet = "مفيش طلبات لسه"
    override val noOrdersHint = "جرّب تطلب من أي متجر أو سوبر ماركت في الضبعة وسيدي عبد الرحمن."
    override val rateOrder = "قيّم تجربتك"
    override val ratedLabel = "تقييمك"
    override val tabExplore = "الرئيسية"
    override val tabOrders = "طلباتي"
    override val tabMerchant = "التاجر"
    override val tabDriver = "المندوب"
    override val tabAdmin = "الإدارة"
    override val merchantQueueTitle = "طلبات التجار الواردة"
    override val acceptOrder = "قبول"
    override val startPreparing = "بدء التجهيز"
    override val markReady = "جاهز للتوصيل"
    override val cancelOrder = "إلغاء"
    override val storeOpenToggle = "متاح لاستقبال الطلبات"
    override val addProductTitle = "إضافة صنف جديد (3 لغات)"
    override val productNameAr = "الاسم بالعربي"
    override val productNameEn = "الاسم بالإنجليزي"
    override val productNameRu = "الاسم بالروسي"
    override val productPriceEgp = "السعر (ج.م)"
    override val productUnit = "الوحدة (وجبة / كرتونة)"
    override val saveProduct = "حفظ الصنف"
    override val driverHeader = "لوحة المندوب والمهام النشطة"
    override val driverEarningsLabel = "صافي أرباحك"
    override val driverCashOnHandLabel = "كاش مطلوب توريده"
    override val driverTripsCompleted = "مشاوير مكتملة"
    override val claimPickup = "استلام للتوصيل"
    override val markDelivered = "تأكيد التسليم"
    override val payoutLabel = "أجر المندوب"
    override val collectCashLabel = "تحصيل كاش"
    override val prepaidLabel = "مدفوع أونلاين"
    override val adminLiveKpis = "مؤشرات التشغيل الحية"
    override val gmvLabel = "إجمالي المبيعات (GMV)"
    override val platformRevLabel = "إيراد المنصة"
    override val contributionLabel = "هامش المساهمة"
    override val breakEvenProgress = "التقدم لنقطة التعادل الشهرية"
    override val unitEconSimulator = "حاسبة اقتصاديات الطلب (Unit Economics)"
    override val aovLabel = "متوسط الفاتورة (AOV)"
    override val commissionLabel = "عمولة التاجر (%)"
    override val driverPayInputLabel = "أجر السائق/الطلب"
    override val fixedMonthlyLabel = "المصاريف الثابتة/شهر"
    override val revPerOrderLabel = "إيراد الطلب"
    override val contribPerOrderLabel = "مساهمة الطلب"
    override val breakEvenMonthlyLabel = "طلبات التعادل/شهر"
    override val saveScenario = "حفظ السيناريو"
    override val retry = "إعادة المحاولة"
    override val loadingData = "جاري تحميل بيانات الضبعة..."
    override val approvalToggleLabel = "تم توثيق موافقة الإدارة"
    override val splashSubtitle = "منصة التوصيل للضبعة والمدينة السكنية وسيدي عبد الرحمن"
    override val skip = "تخطي"
    override val next = "التالي"
    override val getStarted = "ابدأ الآن"
    override val replayIntro = "عرض المقدمة"
    override val onboardBadge1 = "نطاقات الضبعة · 25–35 ج.م"
    override val onboardTitle1 = "توصيل سريع جوا الضبعة والمدينة السكنية"
    override val onboardDesc1 = "اختر منطقتك واعرف رسوم التوصيل بوضوح من قبل ما تطلب — سواء لباب البيت أو للاستلام المباشر عند البوابة."
    override val onboardBadge2 = "فتح الله ماركت · سيدي عبد الرحمن"
    override val onboardTitle2 = "اطلب من فتح الله ماركت كأي سوبر ماركت"
    override val onboardDesc2 = "اطلب احتياجاتك من فتح الله ماركت في أي وقت، وسيقوم المندوب بشرائها وتوصيلها مباشرة إليك."
    override val onboardBadge3 = "عربي · English · Русский"
    override val onboardTitle3 = "منيو بـ 3 لغات ودفع مرن ومتابعة لحظية"
    override val onboardDesc3 = "تصفح المطاعم والسوبر ماركت والصيدليات بلغتك المفضلة، وادفع كاش أو InstaPay وتابع طلبك خطوة بخطوة."
    override val homeGreeting = "أهلاً بك في الضبعة"
    override val storeSectionsTitle = "أقسام المتاجر المتاحة"
    override val storeSectionsSubtitle = "اختر القسم للطلب الفوري من متاجر الضبعة وسيدي عبد الرحمن"
    override val availableStoresTitle = "المتاجر والخدمات المتاحة"
    override val quickEssentialsTitle = "توصيل المياه والاحتياجات السريعة"
    override val clearFilter = "عرض الكل"
    override val noMatchingStores = "لا توجد متاجر مطابقة لبحثك حالياً"
    override val storesCountSuffix = "متاح"
    override val sectionSubRestaurants = "مشويات ووجبات سريعة"
    override val sectionSubWater = "جوالين 18.9 لتر ومخبوزات"
    override val sectionSubSupermarket = "بقالة وفتح الله ماركت"
    override val sectionSubPharmacy = "أدوية ومستلزمات طبية"
    override val backLabel = "رجوع"
    override val searchInStoreHint = "ابحث داخل هذا المتجر..."
    override val storeDepartmentsLabel = "أقسام المتجر"
    override val viewCartAndCheckout = "عرض السلة وإتمام الطلب"
    override val storeApprovalNotice = "هذا المتجر بانتظار موافقة الإدارة قبل فتح استقبال الطلبات."
    override val storeClosedNotice = "المتجر مغلق مؤقتاً ولا يستقبل طلبات حالياً."
    override val noProductsInStore = "لا توجد منتجات مطابقة في هذا القسم."
    override val deliveryFeeFromZone = "رسوم التوصيل"
    override val cartScreenTitle = "سلة المشتريات"
    override val cartEmptyTitle = "سلتك فارغة حالياً"
    override val cartEmptyHint = "اختر متجراً في الضبعة أو فتح الله ماركت وأضف احتياجاتك للبدء."
    override val browseStoresBtn = "تصفح المتاجر"
    override val cartItemsSection = "المنتجات المختارة"
    override val deliveryOptionsSection = "خيارات التوصيل (الضبعة وسيدي عبد الرحمن)"
    override val costSummarySection = "ملخص الحساب"
    override val removeItemDesc = "حذف الصنف"
    override val deliveryAddressLabel = "عنوان التوصيل بالتفصيل في الضبعة"
    override val deliveryAddressHint = "مثال: شارع جمال عبد الناصر، عمارة 12، الدور 3"
    override val quickLandmarksLabel = "معالم ونقاط سريعة في الضبعة"
    override val confirmAddressCardTitle = "تأكيد عنوان التوصيل والطلب"
    override val deliveringToPrefix = "التوصيل إلى"
    override val addMoreItemsBtn = "إضافة منتجات أخرى"
    override val orderTrackingTitle = "تتبع الطلب لحظياً"
    override val liveSyncBadge = "تحديث مباشر"
    override val trackOrderBtn = "تتبع الحالة"
    override val orderDetailsSection = "تفاصيل الطلب والتسليم"
    override val orderNumberLabel = "رقم الطلب"
    override val orderCancelledDesc = "تم إلغاء هذا الطلب. يمكنك تصفح المتاجر والطلب مرة أخرى."
    override val activeOrderBannerTitle = "طلب نشط قيد التنفيذ"
    override val stageReviewTitle = "قيد المراجعة"
    override val stageReviewDesc = "تم استلام طلبك ويراجعه المتجر الآن للتأكيد."
    override val stagePreparingTitle = "جاري التجهيز"
    override val stagePreparingDesc = "المتجر يقوم بتحضير وتجهيز أصناف طلبك."
    override val stageReadyForPickupTitle = "جاهز لاستلام المندوب"
    override val stageReadyForPickupDesc = "تم تجهيز طلبك وبانتظار استلام مندوب التوصيل في الضبعة."
    override val stageOnTheWayTitle = "في الطريق مع المندوب"
    override val stageOnTheWayDesc = "مندوب التوصيل استلم الطلب وفي طريقه لعنوانك بالضبعة."
    override val stageDeliveredTitle = "تم التوصيل"
    override val stageDeliveredDesc = "تم تسليم طلبك بنجاح. نتمنى لك تجربة رائعة!"
    override val courierSectionTitle = "مندوب التوصيل ومسار الرحلة في الضبعة"
    override val courierWaitingPrep = "سيتم توجيه أقرب مندوب بمجرد انتهاء المتجر من التجهيز"
    override val courierReadyPickup = "المندوب في طريقه إلى المتجر لاستلام طلبك"
    override val courierOnWay = "المندوب في طريقه إليك الآن داخل مدينة الضبعة"
    override val courierArrived = "تم تسليم الطلب عبر مندوب DabaaGo بنجاح"
    override val estimatedArrivalLabel = "الوقت المتوقع"
    override val cancelPendingOrderBtn = "إلغاء الطلب"
    override val switchToDarkMode = "الوضع الداكن"
    override val switchToLightMode = "الوضع الفاتح"
    override val reviewsSectionTitle = "التقييمات وتعليقات العملاء"
    override val writeStoreReviewBtn = "قيّم المتجر"
    override val rateProductBtn = "قيّم"
    override val allReviewsFilter = "الكل"
    override val storeReviewsFilter = "المتجر"
    override val productReviewsFilter = "المنتجات"
    override val reviewsCountSuffix = "تقييم"
    override val noReviewsYet = "لا توجد تعليقات مطابقة بعد — كن أول من يشارك تجربته!"
    override val helpfulBtn = "مفيد"
    override val reviewDialogTitle = "أضف تقييمك وتعليقك"
    override val reviewTargetLabel = "التقييم يخص"
    override val wholeStoreOption = "المتجر بالكامل"
    override val yourRatingLabel = "اختر التقييم بالنجوم"
    override val reviewCommentHint = "اكتب تجربتك حول الجودة، الأسعار، وسرعة التوصيل..."
    override val submitReviewBtn = "نشر التقييم"
    override val reviewPostedMsg = "تم نشر تقييمك بنجاح، شكراً لدعمك جودة الخدمة!"
    override val deleteReviewDesc = "حذف التعليق"
    override val storeTargetTag = "تقييم المتجر"
    override val productTargetTag = "تقييم منتج"
    override val chooseAccountTypeTitle = "اختر نوع حسابك في DabaaGo"
    override val chooseAccountTypeSubtitle = "حدد طبيعة استخدامك للدخول إلى الواجهة المخصصة لك (الإدارة لها تطبيق منفصل)."
    override val roleCustomerTitle = "عميل"
    override val roleCustomerDesc = "تصفح المتاجر والمطاعم وفتح الله ماركت، واطلب ما تحتاجه مع تتبع لحظي."
    override val roleMerchantTitle = "صاحب متجر"
    override val roleMerchantDesc = "استقبال الطلبات الواردة، تحديث حالة التجهيز، وإدارة منتجات متجرك."
    override val roleDriverTitle = "مندوب توصيل"
    override val roleDriverDesc = "استلام الطلبات الجاهزة للتوصيل، متابعة أرباحك، وتأكيد التسليم والتحصيل."
    override val continueToWorkspace = "دخول إلى الواجهة"
    override val switchAccountType = "تغيير نوع الحساب"
    override val customerBadgeLabel = "واجهة العميل"
    override val merchantBadgeLabel = "واجهة التاجر"
    override val driverBadgeLabel = "واجهة المندوب"
    override val merchantTabOrders = "طلبات المتجر"
    override val merchantTabCatalog = "المتجر والمنتجات"
    override val driverTabTasks = "مهام التوصيل"
    override val pickRoleHintBeforeSignIn = "من فضلك اختر نوع الحساب أولاً"
    override val activeStoreLabel = "متجرك النشط"
    override val allStoresFilter = "كل المتاجر"
    override val onboardRoleBadge = "الخطوة 1 · حدد نوع المستخدم"
    override val driverOnlineLabel = "متاح لاستلام الطلبات"
    override val driverOfflineLabel = "غير متاح (استراحة)"
    override val driverRegionAll = "كل المناطق"
    override val driverRegionDabaa = "مدينة الضبعة"
    override val driverRegionSidi = "سيدي عبد الرحمن"
    override val driverStatusAvailable = "جاهزة للاستلام"
    override val driverStatusInProgress = "في الطريق للتوصيل"
    override val driverStatusPreparing = "تُجهّز بالمتجر"
    override val driverStatusCompleted = "مكتملة"
    override val driverPickupFromLabel = "الاستلام من"
    override val driverDeliverToLabel = "التوصيل إلى"
    override val driverUpdateStatusBtn = "تحديث الحالة"
    override val driverUpdateStatusTitle = "تحديث حالة التوصيل"
    override val driverAwaitingMerchantMsg = "بانتظار تجهيز المتجر"
    override val driverNoTasksInRegion = "لا توجد مهام توصيل في هذا النطاق حالياً"
    override val driverNoTasksHint = "ستظهر الطلبات الجديدة من متاجر الضبعة وفتح الله ماركت فور إرسالها."
    override val driverZonesCoverageTitle = "نطاقات التوصيل وأجر المندوب (الضبعة وسيدي عبد الرحمن)"
    override val rejectOrder = "رفض الطلب"
    override val merchantPendingKpi = "بانتظار الرد"
    override val merchantPrepKpi = "قيد التجهيز"
    override val merchantSalesKpi = "المبيعات"
    override val merchantOrderFilterPending = "جديدة"
    override val merchantOrderFilterActive = "تُجهّز"
    override val merchantOrderFilterHistory = "السابقة"
    override val merchantProductsTitle = "المنتجات والأسعار"
    override val editProductTitle = "تعديل المنتج والسعر"
    override val editPriceBtn = "تعديل السعر"
    override val deleteProductTitle = "حذف المنتج"
    override val deleteProductConfirm = "هل تريد إزالة هذا المنتج من قائمة متجرك؟"
    override val productAvailableLabel = "متوفر"
    override val productOutOfStockLabel = "نفد مؤقتاً"
    override val productSavedMsg = "تم حفظ المنتج وتحديث السعر بنجاح."
    override val productDeletedMsg = "تم حذف المنتج من المتجر."
    override val rejectOrderConfirmTitle = "تأكيد رفض الطلب"
    override val rejectOrderConfirmBody = "هل أنت متأكد من رفض هذا الطلب؟ سيتم إخطار العميل بالإلغاء."
    override val confirmBtn = "تأكيد"
    override val noProductsYetMerchant = "لا توجد منتجات في هذا المتجر بعد."
    override val areaFilterTitle = "تصفية المتاجر حسب المدينة والمنطقة"
    override val areaFilterAll = "كل المناطق"
    override val areaFilterDabaaCity = "مدينة الضبعة"
    override val areaFilterNewResidential = "المدينة السكنية الجديدة"
    override val areaFilterSidi = "سيدي عبد الرحمن"
    override val browseProductsAction = "تصفح المنتجات"
    override val heroCoveragePill = "مدينة الضبعة · المدينة السكنية الجديدة"
    override val openStoresNowSuffix = "متاجر متاحة الآن"
    override val featuredStoresTitle = "متاجر مميزة في الضبعة والمدينة السكنية"
    override val deliveryShortLabel = "توصيل"
    override val authModeSignInTab = "تسجيل الدخول"
    override val authModeSignUpTab = "إنشاء حساب جديد"
    override val createAccountWithGoogle = "إنشاء حساب جديد عبر Google"
    override val authFirebaseVerifiedBadge = "موثق عبر Firebase Authentication"
    override val authSignInHeading = "تسجيل الدخول إلى حسابك في الضبعة"
    override val authSignUpHeading = "إنشاء حساب جديد في DabaaGo"
    override val authSignUpSubtitle = "سجّل كعميل أو مندوب توصيل في الضبعة والمدينة السكنية وسيدي عبد الرحمن عبر حساب Google."
    override val authFullNameLabel = "الاسم الكامل (اختياري)"
    override val authFullNameHint = "مثال: أحمد محمود — الضبعة"
    override val authPreferredZoneLabel = "منطقتك الأساسية في الضبعة"
    override val authAccountCoverageCustomer = "توصيل للمنزل أو البوابة · رسوم 25–35 ج.م (سيدي عبد الرحمن 55 ج.م)"
    override val authAccountCoverageDriver = "مهام توصيل في الضبعة وسيدي عبد الرحمن · أجر 22–45 ج.م للرحلة"
    override val authGoogleAccountNotice = "يتم إنشاء الحساب وتوثيقه فورياً عبر Firebase Authentication وحساب Google."
    override val authSwitchToSignUpPrompt = "مستخدم جديد في الضبعة؟"
    override val authSwitchToSignInPrompt = "لديك حساب بالفعل؟"
    override val tabOrderHistory = "السجل"
    override val orderHistoryTitle = "سجل الطلبات السابقة"
    override val orderHistorySubtitle = "أعد طلب منتجاتك المفضلة في مدينة الضبعة والمدينة السكنية بضغطة واحدة"
    override val historyTotalOrdersLabel = "طلبات مكتملة"
    override val historyTotalSpentLabel = "إجمالي المشتريات"
    override val historyFavoriteStoreLabel = "الأكثر طلباً"
    override val historyFilterAll = "الكل"
    override val historyFilterDelivered = "تم التوصيل"
    override val historyFilterCancelled = "ملغاة"
    override val historySearchHint = "ابحث باسم المتجر أو المنتج..."
    override val reorderBtn = "إعادة الطلب"
    override val viewReceiptBtn = "التفاصيل"
    override val historyEmptyTitle = "لا يوجد سجل طلبات سابقة بعد"
    override val historyEmptyHint = "بمجرد استلام أول طلب لك في الضبعة أو فتح الله ماركت سيظهر هنا لإعادة طلبه بسهولة."
    override val historyNoMatchesTitle = "لا توجد طلبات سابقة مطابقة للبحث"
    override val reorderSuccessMsg = "تمت إضافة منتجات طلبك السابق إلى السلة — راجع العنوان وأكّد الطلب!"
    override val reorderStoreClosedMsg = "هذا المتجر مغلق أو غير متاح للطلبات حالياً."
    override val reorderItemsUnavailableMsg = "عذراً، منتجات هذا الطلب غير متوفرة حالياً في قائمة المتجر."
    override val viewOrderHistoryBtn = "سجل الطلبات"
    override val driverLiveMapTitle = "التتبع الحي في شوارع الضبعة"
    override val driverOpenLiveMapBtn = "خريطة التتبع الحية"
    override val driverTrackRouteBtn = "تتبع على الخريطة"
    override val driverSeaLabel = "البحر المتوسط"
    override val driverCoastalRoadLabel = "الطريق الساحلي الدولي"
    override val driverNasserStreetLabel = "شارع جمال عبد الناصر"
    override val driverMapZoomInDesc = "تكبير الخريطة"
    override val driverMapZoomOutDesc = "تصغير الخريطة"
    override val driverMapRecenterDesc = "توسيط الخريطة"
    override val driverMapTapZoneHint = "اسحب للتحريك واضغط على أي منطقة في الضبعة لعرض التفاصيل"
    override val driverRouteCheckpointsTitle = "محطات المسار في شوارع الضبعة"
    override val driverCheckpoint1Title = "التوجه للمتجر واستلام الطلب"
    override val driverCheckpoint2Title = "السير عبر شوارع الضبعة والطريق الساحلي"
    override val driverCheckpoint3Title = "الوصول لنقطة تسليم العميل"
    override val driverCheckpoint4Title = "تسليم الطلب وتأكيد التحصيل"
    override val driverNoActiveRouteTitle = "خريطة نطاقات التوصيل في الضبعة"
    override val driverNoActiveRouteDesc = "لا توجد رحلة نشطة حالياً — اضغط على أي نطاق بالخريطة لمعرفة المسافة وأجر المندوب."
    override val fathallaBatchSectionTitle = "رحلات فتح الله المجمعة (ك 136)"
    override val fathallaBatchSectionSubtitle = "اطلب مع الرحلة المجمعة من سيدي عبد الرحمن إلى الضبعة والمدينة السكنية بتوصيل مخفض 30 ج.م"
    override val fathallaBatchBadge = "رحلة مجمعة · توفير 25 ج.م"
    override val fathallaBatchSavingsNote = "بدلاً من 55 ج.م للتوصيل الفردي"
    override val fathallaBatchBookBtn = "احجز في الرحلة"
    override val fathallaBatchSelectedBtn = "مختارة للطلب"
    override val fathallaBatchBookedCountSuffix = "طلبات محجوزة"
    override val fathallaBatchCartTitle = "مرتبط برحلة فتح الله المجمعة"
    override val fathallaBatchSwitchDirectBtn = "تبديل لتوصيل مباشر"
    override val fathallaBatchDepartureLabel = "موعد التحرك"
    override val cartSavedLocallyLabel = "محفوظة محلياً (DataStore)"
    override val offlineOrdersCacheNotice = "يتم عرض الطلبات الأخيرة المحفوظة محلياً لحين عودة الاتصال"
    override val localDabaaStoresTitle = "متاجر الضبعة المحلية"
    override val localDabaaStoresSubtitle = "استعرض متاجر وسط الضبعة والمدينة السكنية الجديدة مع معاينة الأسعار"
    override val startingFromPricePrefix = "يبدأ من"
    override val cityProductsCatalogTitle = "دليل المنتجات والأسعار بالمدينة"
    override val cityProductsCatalogSubtitle = "تصفح السلع حسب التصنيف وقارن الأسعار وأضف للسلة فوراً"
    override val sortLowestPriceLabel = "الأقل سعراً"
    override val showAllProductsBtn = "عرض كل المنتجات"
    override val showFewerProductsBtn = "عرض أقل"
    override val itemCategoriesFilterLabel = "تصنيفات السلع"
    override val cartSelectBatchTripTitle = "اختر رحلة فتح الله المجمعة أو التوصيل المباشر"
    override val cartDirectDeliveryOption = "توصيل مباشر"
    override val cartBatchSavingsLabel = "توفير الرحلة المجمعة"
    override val trackingNotifChannelName = "تحديثات الطلبات الحية"
    override val trackingNotifChannelDesc = "إشعارات فورية بتغير حالة التوصيل في الضبعة والمدينة السكنية الجديدة"
    override val notifBodyAccepted = "تم تأكيد طلبك من المتجر وجاري البدء في التجهيز."
    override val trackingNotifCardTitle = "إشعارات حالة الطلب الحية"
    override val trackingNotifEnabledDesc = "يتم إشعارك فوراً عند تغير حالة الطلب داخل الضبعة والمدينة السكنية الجديدة"
    override val trackingNotifPausedDesc = "إشعارات الحالة متوقفة حالياً — فعّلها لتنبيهك لحظياً"
    override val trackingNotifPermissionTitle = "فعّل إشعارات الجهاز"
    override val trackingNotifPermissionDesc = "اسمح بالإشعارات ليصلك تنبيه فوري عند قبول الطلب أو انطلاق المندوب"
    override val trackingEnableNotifBtn = "تفعيل الإشعارات"
    override val trackingNotifTestBtn = "إرسال تنبيه تجريبي"
    override val trackingNotifTestSentMsg = "تم إرسال إشعار بحالة الطلب الحالية"
    override val trackingNotifLogTitle = "سجل إشعارات وتحديثات الطلب"
    override val trackingNotifEmptyLog = "تظهر هنا تنبيهات تغير الحالة فور تحديث المتجر أو المندوب"
    override val trackingMapSectionTitle = "خريطة التوصيل الحية (الضبعة والمدينة السكنية)"
    override val trackingZoneAccessLabel = "ملاحظات الوصول"
    override val trackingBatchRunBadge = "رحلة فتح الله المجمعة"
}

@Immutable
private object EnDabaaStrings : DabaaStrings {
    override val appTitle = "DabaaGo"
    override val tagline = "El Dabaa, Residential City & Sidi Abdel Rahman Delivery"
    override val signInTitle = "Welcome to DabaaGo"
    override val signInSubtitle = "Order groceries, local food, pharmacy items, and Fathalla Market essentials across El Dabaa & Sidi Abdel Rahman in AR, EN & RU."
    override val signInWithGoogle = "Sign in with Google"
    override val signOut = "Sign Out"
    override val egp = "EGP"
    override val mins = "min"
    override val selectZone = "Delivery Zone"
    override val searchHint = "Search restaurants, groceries, pharmacy, items..."
    override val allCategories = "All"
    override val openLabel = "Open"
    override val closedLabel = "Closed"
    override val approvalRequiredLabel = "Approval Required"
    override val independentLabel = "Independent"
    override val trilingualReady = "AR / EN / RU Menu"
    override val viewMenu = "Open Menu"
    override val addToCart = "Add"
    override val cartTitle = "Cart & Transparent Breakdown"
    override val itemsLabel = "items"
    override val subtotalLabel = "Items Subtotal"
    override val deliveryFeeLabel = "Zone Delivery Fee"
    override val serviceFeeLabel = "Service Fee"
    override val totalLabel = "Customer Total"
    override val handoffLabel = "Handoff Mode"
    override val paymentLabel = "Payment Method"
    override val notesPlaceholder = "Building, gate name, or driver instructions..."
    override val placeOrder = "Confirm & Place Order"
    override val clearCart = "Clear"
    override val orderSuccessMsg = "Order placed! Track live status updates."
    override val noOrdersYet = "No orders yet"
    override val noOrdersHint = "Order from any supermarket, restaurant, or Fathalla Market in El Dabaa."
    override val rateOrder = "Rate Delivery"
    override val ratedLabel = "Rated"
    override val tabExplore = "Home"
    override val tabOrders = "Orders"
    override val tabMerchant = "Merchant"
    override val tabDriver = "Driver"
    override val tabAdmin = "Admin"
    override val merchantQueueTitle = "Merchant Order Queue"
    override val acceptOrder = "Accept"
    override val startPreparing = "Preparing"
    override val markReady = "Mark Ready"
    override val cancelOrder = "Cancel"
    override val storeOpenToggle = "Open for Orders"
    override val addProductTitle = "Add Trilingual Product"
    override val productNameAr = "Arabic Name"
    override val productNameEn = "English Name"
    override val productNameRu = "Russian Name"
    override val productPriceEgp = "Price (EGP)"
    override val productUnit = "Unit (meal / pack)"
    override val saveProduct = "Save Item"
    override val driverHeader = "Driver Tasks & Earnings"
    override val driverEarningsLabel = "Driver Earnings"
    override val driverCashOnHandLabel = "Cash to Settle"
    override val driverTripsCompleted = "Completed Trips"
    override val claimPickup = "Accept & Pick Up"
    override val markDelivered = "Mark Delivered"
    override val payoutLabel = "Driver Payout"
    override val collectCashLabel = "Collect Cash"
    override val prepaidLabel = "Prepaid"
    override val adminLiveKpis = "Live Operations KPIs"
    override val gmvLabel = "Total GMV"
    override val platformRevLabel = "Platform Revenue"
    override val contributionLabel = "Contribution Margin"
    override val breakEvenProgress = "Monthly Break-Even Progress"
    override val unitEconSimulator = "Unit Economics Simulator"
    override val aovLabel = "Avg Order Value (AOV)"
    override val commissionLabel = "Merchant Commission (%)"
    override val driverPayInputLabel = "Driver Payout / Order"
    override val fixedMonthlyLabel = "Fixed Monthly Cost"
    override val revPerOrderLabel = "Rev / Order"
    override val contribPerOrderLabel = "Contrib / Order"
    override val breakEvenMonthlyLabel = "Break-Even / Mo"
    override val saveScenario = "Save Scenario"
    override val retry = "Retry"
    override val loadingData = "Loading El Dabaa marketplace..."
    override val approvalToggleLabel = "Formal Approval Verified"
    override val splashSubtitle = "Local Delivery Across El Dabaa & Sidi Abdel Rahman"
    override val skip = "Skip"
    override val next = "Next"
    override val getStarted = "Get Started"
    override val replayIntro = "Intro"
    override val onboardBadge1 = "El Dabaa Zones · 25–35 EGP"
    override val onboardTitle1 = "Fast Delivery Across El Dabaa & New City"
    override val onboardDesc1 = "Pick your exact delivery zone with transparent EGP fees upfront — doorstep drop-off or designated gate handoff."
    override val onboardBadge2 = "Fathalla Market · Sidi Abdel Rahman"
    override val onboardTitle2 = "Shop Fathalla Market Like Any Local Store"
    override val onboardDesc2 = "Order groceries and household staples from Fathalla Market anytime and a driver picks up and delivers directly to you."
    override val onboardBadge3 = "AR · EN · RU"
    override val onboardTitle3 = "Trilingual Menus, Flexible Pay & Live Tracking"
    override val onboardDesc3 = "Browse restaurants, supermarkets, and pharmacies in Arabic, English, or Russian with real-time order updates."
    override val homeGreeting = "Welcome to El Dabaa"
    override val storeSectionsTitle = "Available Store Sections"
    override val storeSectionsSubtitle = "Browse supermarkets, restaurants, water delivery, and Fathalla Market"
    override val availableStoresTitle = "Available Stores & Services"
    override val quickEssentialsTitle = "Water Delivery & Quick Essentials"
    override val clearFilter = "View All"
    override val noMatchingStores = "No stores match your current search"
    override val storesCountSuffix = "available"
    override val sectionSubRestaurants = "Local grills & hot meals"
    override val sectionSubWater = "18.9L gallons & fresh bread"
    override val sectionSubSupermarket = "Groceries & Fathalla Market"
    override val sectionSubPharmacy = "Medicine & health care"
    override val backLabel = "Back"
    override val searchInStoreHint = "Search inside this store..."
    override val storeDepartmentsLabel = "Store Departments"
    override val viewCartAndCheckout = "View Cart & Checkout"
    override val storeApprovalNotice = "This store is pending formal approval before accepting orders."
    override val storeClosedNotice = "This store is currently closed for new orders."
    override val noProductsInStore = "No matching products found in this department."
    override val deliveryFeeFromZone = "Delivery fee"
    override val cartScreenTitle = "Shopping Cart"
    override val cartEmptyTitle = "Your cart is empty"
    override val cartEmptyHint = "Pick an El Dabaa store or Fathalla Market and add items to get started."
    override val browseStoresBtn = "Browse Stores"
    override val cartItemsSection = "Selected Items"
    override val deliveryOptionsSection = "Delivery Options (El Dabaa & Sidi Abdel Rahman)"
    override val costSummarySection = "Order Summary"
    override val removeItemDesc = "Remove item"
    override val deliveryAddressLabel = "El Dabaa Delivery Address"
    override val deliveryAddressHint = "e.g. Gamal Abdel Nasser St., Bldg 12, Apt 3"
    override val quickLandmarksLabel = "Quick El Dabaa Landmarks"
    override val confirmAddressCardTitle = "Confirm Delivery Address & Order"
    override val deliveringToPrefix = "Delivering to"
    override val addMoreItemsBtn = "Add More Items"
    override val orderTrackingTitle = "Live Order Tracking"
    override val liveSyncBadge = "Live Sync"
    override val trackOrderBtn = "Track Order"
    override val orderDetailsSection = "Order & Delivery Details"
    override val orderNumberLabel = "Order"
    override val orderCancelledDesc = "This order was cancelled. You can browse stores and place a new order."
    override val activeOrderBannerTitle = "Active Order in Progress"
    override val stageReviewTitle = "Under Review"
    override val stageReviewDesc = "Your order has been received and is awaiting store confirmation."
    override val stagePreparingTitle = "Preparing"
    override val stagePreparingDesc = "The store is preparing and packing your items."
    override val stageReadyForPickupTitle = "Ready for Courier"
    override val stageReadyForPickupDesc = "Your order is packed and awaiting courier pickup in El Dabaa."
    override val stageOnTheWayTitle = "Out for Delivery"
    override val stageOnTheWayDesc = "Your courier picked up the order and is heading to your address."
    override val stageDeliveredTitle = "Delivered"
    override val stageDeliveredDesc = "Order delivered successfully. Enjoy!"
    override val courierSectionTitle = "Delivery Courier & El Dabaa Route"
    override val courierWaitingPrep = "Assigning the nearest courier as soon as prep finishes"
    override val courierReadyPickup = "Courier is heading to the store for pickup"
    override val courierOnWay = "Courier is on the way to your El Dabaa location"
    override val courierArrived = "Delivered safely by your DabaaGo courier"
    override val estimatedArrivalLabel = "ETA"
    override val cancelPendingOrderBtn = "Cancel Order"
    override val switchToDarkMode = "Dark Mode"
    override val switchToLightMode = "Light Mode"
    override val reviewsSectionTitle = "Customer Ratings & Reviews"
    override val writeStoreReviewBtn = "Rate Store"
    override val rateProductBtn = "Rate"
    override val allReviewsFilter = "All"
    override val storeReviewsFilter = "Store"
    override val productReviewsFilter = "Products"
    override val reviewsCountSuffix = "reviews"
    override val noReviewsYet = "No reviews match this filter yet — be the first to share!"
    override val helpfulBtn = "Helpful"
    override val reviewDialogTitle = "Add Rating & Review"
    override val reviewTargetLabel = "Reviewing"
    override val wholeStoreOption = "Entire Store"
    override val yourRatingLabel = "Your Star Rating"
    override val reviewCommentHint = "Share feedback on product quality, packing, and speed..."
    override val submitReviewBtn = "Post Review"
    override val reviewPostedMsg = "Review posted! Thank you for strengthening trust in El Dabaa."
    override val deleteReviewDesc = "Delete review"
    override val storeTargetTag = "Store Review"
    override val productTargetTag = "Product"
    override val chooseAccountTypeTitle = "Choose Your DabaaGo Account Type"
    override val chooseAccountTypeSubtitle = "Select your role to open its dedicated workspace (Admin has a separate app)."
    override val roleCustomerTitle = "Customer"
    override val roleCustomerDesc = "Browse local stores, restaurants, and Fathalla Market, and track orders live."
    override val roleMerchantTitle = "Store Owner"
    override val roleMerchantDesc = "Accept incoming orders, update prep progress, and manage store items."
    override val roleDriverTitle = "Delivery Driver"
    override val roleDriverDesc = "Claim ready deliveries, track your earnings, and settle cash on hand."
    override val continueToWorkspace = "Enter Workspace"
    override val switchAccountType = "Switch Account Type"
    override val customerBadgeLabel = "Customer App"
    override val merchantBadgeLabel = "Merchant Workspace"
    override val driverBadgeLabel = "Driver Workspace"
    override val merchantTabOrders = "Store Orders"
    override val merchantTabCatalog = "Store & Catalog"
    override val driverTabTasks = "Delivery Queue"
    override val pickRoleHintBeforeSignIn = "Select your account type first"
    override val activeStoreLabel = "Active Store"
    override val allStoresFilter = "All Stores"
    override val onboardRoleBadge = "Step 1 · Choose User Type"
    override val driverOnlineLabel = "Online · Accepting Tasks"
    override val driverOfflineLabel = "Paused · Off Duty"
    override val driverRegionAll = "All Areas"
    override val driverRegionDabaa = "El Dabaa City"
    override val driverRegionSidi = "Sidi Abdel Rahman"
    override val driverStatusAvailable = "Ready for Pickup"
    override val driverStatusInProgress = "Out for Delivery"
    override val driverStatusPreparing = "Preparing at Store"
    override val driverStatusCompleted = "Completed"
    override val driverPickupFromLabel = "Pickup"
    override val driverDeliverToLabel = "Drop-off"
    override val driverUpdateStatusBtn = "Update Status"
    override val driverUpdateStatusTitle = "Update Delivery Status"
    override val driverAwaitingMerchantMsg = "Awaiting store prep"
    override val driverNoTasksInRegion = "No delivery tasks in this area yet"
    override val driverNoTasksHint = "New orders from El Dabaa stores and Fathalla Market will appear here automatically."
    override val driverZonesCoverageTitle = "El Dabaa & Sidi Abdel Rahman Zones & Payouts"
    override val rejectOrder = "Reject"
    override val merchantPendingKpi = "New Orders"
    override val merchantPrepKpi = "Preparing"
    override val merchantSalesKpi = "Sales"
    override val merchantOrderFilterPending = "Pending"
    override val merchantOrderFilterActive = "In Progress"
    override val merchantOrderFilterHistory = "Completed"
    override val merchantProductsTitle = "Products & Pricing"
    override val editProductTitle = "Edit Product & Price"
    override val editPriceBtn = "Edit Price"
    override val deleteProductTitle = "Delete Product"
    override val deleteProductConfirm = "Remove this product from your store catalog?"
    override val productAvailableLabel = "In Stock"
    override val productOutOfStockLabel = "Out of Stock"
    override val productSavedMsg = "Product and price updated."
    override val productDeletedMsg = "Product removed from store."
    override val rejectOrderConfirmTitle = "Reject Incoming Order?"
    override val rejectOrderConfirmBody = "The customer in El Dabaa will be notified that the order was declined."
    override val confirmBtn = "Confirm"
    override val noProductsYetMerchant = "No products in this store yet."
    override val areaFilterTitle = "Browse Stores by Area"
    override val areaFilterAll = "All Areas"
    override val areaFilterDabaaCity = "El Dabaa City"
    override val areaFilterNewResidential = "New Residential City"
    override val areaFilterSidi = "Sidi Abdel Rahman"
    override val browseProductsAction = "Browse Items"
    override val heroCoveragePill = "El Dabaa · New Residential City"
    override val openStoresNowSuffix = "stores open now"
    override val featuredStoresTitle = "Featured in El Dabaa & New City"
    override val deliveryShortLabel = "Delivery"
    override val authModeSignInTab = "Sign In"
    override val authModeSignUpTab = "Create Account"
    override val createAccountWithGoogle = "Create Account with Google"
    override val authFirebaseVerifiedBadge = "Secured by Firebase Authentication"
    override val authSignInHeading = "Sign in to your El Dabaa account"
    override val authSignUpHeading = "Create your new DabaaGo account"
    override val authSignUpSubtitle = "Join as a Customer or Delivery Driver in El Dabaa, New Residential City & Sidi Abdel Rahman."
    override val authFullNameLabel = "Full Name (Optional)"
    override val authFullNameHint = "e.g. Ahmed Mahmoud"
    override val authPreferredZoneLabel = "Primary El Dabaa Area"
    override val authAccountCoverageCustomer = "Doorstep or gate delivery · 25–35 EGP (Sidi Abdel Rahman 55 EGP)"
    override val authAccountCoverageDriver = "El Dabaa & Sidi Abdel Rahman tasks · 22–45 EGP payout/trip"
    override val authGoogleAccountNotice = "Your account is created and verified securely via Firebase Authentication & Google."
    override val authSwitchToSignUpPrompt = "New to DabaaGo?"
    override val authSwitchToSignInPrompt = "Already have an account?"
    override val tabOrderHistory = "History"
    override val orderHistoryTitle = "Order History"
    override val orderHistorySubtitle = "Easily reorder your favorite El Dabaa meals and groceries in one tap"
    override val historyTotalOrdersLabel = "Completed"
    override val historyTotalSpentLabel = "Total Spent"
    override val historyFavoriteStoreLabel = "Top Store"
    override val historyFilterAll = "All"
    override val historyFilterDelivered = "Delivered"
    override val historyFilterCancelled = "Cancelled"
    override val historySearchHint = "Search by store or item name..."
    override val reorderBtn = "Reorder"
    override val viewReceiptBtn = "Details"
    override val historyEmptyTitle = "No past orders yet"
    override val historyEmptyHint = "Once your first order in El Dabaa or Fathalla Market completes, it will appear here for 1-tap reordering."
    override val historyNoMatchesTitle = "No past orders match your search"
    override val reorderSuccessMsg = "Previous order items added to your cart — review your address and confirm!"
    override val reorderStoreClosedMsg = "This store is currently closed or unavailable for orders."
    override val reorderItemsUnavailableMsg = "Sorry, the items from this past order are currently unavailable."
    override val viewOrderHistoryBtn = "Order History"
    override val driverLiveMapTitle = "Live Route · El Dabaa Streets"
    override val driverOpenLiveMapBtn = "Live Street Map"
    override val driverTrackRouteBtn = "Track Route"
    override val driverSeaLabel = "Mediterranean Sea"
    override val driverCoastalRoadLabel = "Coastal Highway"
    override val driverNasserStreetLabel = "Gamal Abdel Nasser St."
    override val driverMapZoomInDesc = "Zoom In"
    override val driverMapZoomOutDesc = "Zoom Out"
    override val driverMapRecenterDesc = "Recenter Map"
    override val driverMapTapZoneHint = "Drag to pan & tap any El Dabaa zone to inspect street access"
    override val driverRouteCheckpointsTitle = "El Dabaa Street Checkpoints"
    override val driverCheckpoint1Title = "Head to Store & Pick Up"
    override val driverCheckpoint2Title = "Navigate El Dabaa Corridor"
    override val driverCheckpoint3Title = "Arrive at Customer Drop-off"
    override val driverCheckpoint4Title = "Complete Handoff & Settlement"
    override val driverNoActiveRouteTitle = "El Dabaa Interactive Street Map"
    override val driverNoActiveRouteDesc = "No active order selected — tap any zone marker on the map to inspect distance and payout."
    override val fathallaBatchSectionTitle = "Fathalla Market Batch Trips (Km 136)"
    override val fathallaBatchSectionSubtitle = "Join a scheduled batch run from Sidi Abdel Rahman to El Dabaa & New Residential City for 30 EGP"
    override val fathallaBatchBadge = "Batch Trip · Save 25 EGP"
    override val fathallaBatchSavingsNote = "Instead of 55 EGP direct trip"
    override val fathallaBatchBookBtn = "Book Batch Trip"
    override val fathallaBatchSelectedBtn = "Trip Selected"
    override val fathallaBatchBookedCountSuffix = "orders joined"
    override val fathallaBatchCartTitle = "Fathalla Batch Trip Assigned"
    override val fathallaBatchSwitchDirectBtn = "Use Direct Delivery"
    override val fathallaBatchDepartureLabel = "Departs"
    override val cartSavedLocallyLabel = "Saved locally (DataStore)"
    override val offlineOrdersCacheNotice = "Showing locally cached recent orders until connection resumes"
    override val localDabaaStoresTitle = "El Dabaa Local Stores"
    override val localDabaaStoresSubtitle = "Explore stores inside El Dabaa Center & New Residential City with starting prices"
    override val startingFromPricePrefix = "From"
    override val cityProductsCatalogTitle = "City Products & Prices Guide"
    override val cityProductsCatalogSubtitle = "Browse goods by category, compare EGP prices, and add directly to your cart"
    override val sortLowestPriceLabel = "Lowest Price"
    override val showAllProductsBtn = "Show All Products"
    override val showFewerProductsBtn = "Show Fewer"
    override val itemCategoriesFilterLabel = "Item Categories"
    override val cartSelectBatchTripTitle = "Choose Fathalla Batch Trip or Direct Delivery"
    override val cartDirectDeliveryOption = "Direct Delivery"
    override val cartBatchSavingsLabel = "Batch Trip Savings"
    override val trackingNotifChannelName = "Live Order Updates"
    override val trackingNotifChannelDesc = "Instant alerts when your delivery status changes in El Dabaa & New Residential City"
    override val notifBodyAccepted = "The store confirmed your order and is getting started."
    override val trackingNotifCardTitle = "Live Status Notifications"
    override val trackingNotifEnabledDesc = "You'll be alerted instantly as your order moves across El Dabaa & New Residential City"
    override val trackingNotifPausedDesc = "Status alerts are paused — turn them on for real-time updates"
    override val trackingNotifPermissionTitle = "Enable Device Notifications"
    override val trackingNotifPermissionDesc = "Allow notifications for instant alerts when your order is accepted or out for delivery"
    override val trackingEnableNotifBtn = "Enable Alerts"
    override val trackingNotifTestBtn = "Test Status Alert"
    override val trackingNotifTestSentMsg = "Sent a status notification for your current order"
    override val trackingNotifLogTitle = "Order Status Notification Log"
    override val trackingNotifEmptyLog = "Status-change alerts will appear here as soon as the store or courier updates your order"
    override val trackingMapSectionTitle = "Live Delivery Map (El Dabaa & New City)"
    override val trackingZoneAccessLabel = "Access Note"
    override val trackingBatchRunBadge = "Fathalla Batch Trip"
}

@Immutable
private object RuDabaaStrings : DabaaStrings {
    override val appTitle = "DabaaGo"
    override val tagline = "Доставка по Эль-Дабаа и Сиди Абдель Рахман"
    override val signInTitle = "Добро пожаловать в DabaaGo"
    override val signInSubtitle = "Заказывайте еду, продукты из супермаркетов и Fathalla Market и лекарства в Эль-Дабаа на русском, арабском и английском."
    override val signInWithGoogle = "Войти через Google"
    override val signOut = "Выйти"
    override val egp = "EGP"
    override val mins = "мин"
    override val selectZone = "Зона доставки"
    override val searchHint = "Поиск ресторанов, продуктов, аптек..."
    override val allCategories = "Все"
    override val openLabel = "Открыто"
    override val closedLabel = "Закрыто"
    override val approvalRequiredLabel = "Нужно согласование"
    override val independentLabel = "Независимый"
    override val trilingualReady = "Меню AR / EN / RU"
    override val viewMenu = "Открыть меню"
    override val addToCart = "В корзину"
    override val cartTitle = "Корзина и расчёт стоимости"
    override val itemsLabel = "поз."
    override val subtotalLabel = "Сумма товаров"
    override val deliveryFeeLabel = "Доставка по зоне"
    override val serviceFeeLabel = "Сервисный сбор"
    override val totalLabel = "Итого к оплате"
    override val handoffLabel = "Способ передачи"
    override val paymentLabel = "Способ оплаты"
    override val notesPlaceholder = "Корпус, КПП или комментарий курьеру..."
    override val placeOrder = "Подтвердить заказ"
    override val clearCart = "Очистить"
    override val orderSuccessMsg = "Заказ оформлен! Отслеживайте статус в реальном времени."
    override val noOrdersYet = "Пока нет заказов"
    override val noOrdersHint = "Выберите любой магазин, ресторан или супермаркет Fathalla."
    override val rateOrder = "Оценить доставку"
    override val ratedLabel = "Оценка"
    override val tabExplore = "Главная"
    override val tabOrders = "Заказы"
    override val tabMerchant = "Магазин"
    override val tabDriver = "Курьер"
    override val tabAdmin = "Админ"
    override val merchantQueueTitle = "Очередь заказов магазина"
    override val acceptOrder = "Принять"
    override val startPreparing = "Готовим"
    override val markReady = "Готов к выдаче"
    override val cancelOrder = "Отменить"
    override val storeOpenToggle = "Открыт для заказов"
    override val addProductTitle = "Добавить товар (3 языка)"
    override val productNameAr = "Название (AR)"
    override val productNameEn = "Название (EN)"
    override val productNameRu = "Название (RU)"
    override val productPriceEgp = "Цена (EGP)"
    override val productUnit = "Ед. (порция / уп.)"
    override val saveProduct = "Сохранить"
    override val driverHeader = "Задания курьера и доход"
    override val driverEarningsLabel = "Доход курьера"
    override val driverCashOnHandLabel = "Наличные к сдаче"
    override val driverTripsCompleted = "Выполнено рейсов"
    override val claimPickup = "Забрать заказ"
    override val markDelivered = "Доставлен"
    override val payoutLabel = "Выплата курьеру"
    override val collectCashLabel = "Взять наличными"
    override val prepaidLabel = "Оплачено онлайн"
    override val adminLiveKpis = "Показатели операций"
    override val gmvLabel = "Оборот (GMV)"
    override val platformRevLabel = "Доход платформы"
    override val contributionLabel = "Маржа вклада"
    override val breakEvenProgress = "Путь к точке безубыточности"
    override val unitEconSimulator = "Симулятор юнит-экономики"
    override val aovLabel = "Средний чек (AOV)"
    override val commissionLabel = "Комиссия (%)"
    override val driverPayInputLabel = "Оплата курьеру"
    override val fixedMonthlyLabel = "Постоянные расходы"
    override val revPerOrderLabel = "Выручка / заказ"
    override val contribPerOrderLabel = "Вклад / заказ"
    override val breakEvenMonthlyLabel = "Безубыт. / мес"
    override val saveScenario = "Сохранить сценарий"
    override val retry = "Повторить"
    override val loadingData = "Загрузка маркетплейса Эль-Дабаа..."
    override val approvalToggleLabel = "Согласование получено"
    override val splashSubtitle = "Локальная доставка по Эль-Дабаа и Сиди Абдель Рахман"
    override val skip = "Пропустить"
    override val next = "Далее"
    override val getStarted = "Начать"
    override val replayIntro = "О сервисе"
    override val onboardBadge1 = "Зоны Эль-Дабаа · 25–35 EGP"
    override val onboardTitle1 = "Доставка по Эль-Дабаа и Новому городу"
    override val onboardDesc1 = "Выбирайте свою зону и сразу видьте точную стоимость доставки — до двери или с передачей у нужного КПП."
    override val onboardBadge2 = "Супермаркет Fathalla · Сиди Абдель Рахман"
    override val onboardTitle2 = "Заказывайте в Fathalla Market как в обычном магазине"
    override val onboardDesc2 = "Выбирайте товары из супермаркета Fathalla в любое время — курьер заберёт заказ и доставит его прямо вам."
    override val onboardBadge3 = "AR · EN · RU"
    override val onboardTitle3 = "Меню на 3 языках и отслеживание заказа"
    override val onboardDesc3 = "Рестораны, супермаркеты и аптеки на русском, английском и арабском. Оплата наличными или InstaPay."
    override val homeGreeting = "Добро пожаловать в Эль-Дабаа"
    override val storeSectionsTitle = "Разделы магазинов"
    override val storeSectionsSubtitle = "Супермаркеты, рестораны, доставка воды и Fathalla Market"
    override val availableStoresTitle = "Доступные магазины и сервисы"
    override val quickEssentialsTitle = "Доставка воды и быстрые товары"
    override val clearFilter = "Все разделы"
    override val noMatchingStores = "По вашему запросу магазины не найдены"
    override val storesCountSuffix = "доступно"
    override val sectionSubRestaurants = "Гриль и горячие блюда"
    override val sectionSubWater = "Бутыли 18.9л и свежий хлеб"
    override val sectionSubSupermarket = "Продукты и Fathalla Market"
    override val sectionSubPharmacy = "Аптека и товары для здоровья"
    override val backLabel = "Назад"
    override val searchInStoreHint = "Поиск товаров в магазине..."
    override val storeDepartmentsLabel = "Отделы магазина"
    override val viewCartAndCheckout = "Корзина и оформление"
    override val storeApprovalNotice = "Магазин ожидает официального согласования перед запуском."
    override val storeClosedNotice = "Магазин временно закрыт для новых заказов."
    override val noProductsInStore = "В этом отделе нет подходящих товаров."
    override val deliveryFeeFromZone = "Доставка"
    override val cartScreenTitle = "Корзина"
    override val cartEmptyTitle = "Ваша корзина пуста"
    override val cartEmptyHint = "Выберите магазин в Эль-Дабаа или Fathalla Market и добавьте товары."
    override val browseStoresBtn = "К магазинам"
    override val cartItemsSection = "Выбранные товары"
    override val deliveryOptionsSection = "Доставка: Эль-Дабаа и Сиди Абдель Рахман"
    override val costSummarySection = "Расчёт стоимости"
    override val removeItemDesc = "Удалить товар"
    override val deliveryAddressLabel = "Точный адрес доставки в Эль-Дабаа"
    override val deliveryAddressHint = "Напр.: ул. Гамаля Абдель Насера, д. 12, кв. 3"
    override val quickLandmarksLabel = "Быстрые ориентиры"
    override val confirmAddressCardTitle = "Подтверждение адреса и заказа"
    override val deliveringToPrefix = "Доставка по адресу"
    override val addMoreItemsBtn = "Добавить товары"
    override val orderTrackingTitle = "Отслеживание заказа"
    override val liveSyncBadge = "Онлайн"
    override val trackOrderBtn = "Отследить"
    override val orderDetailsSection = "Детали заказа и доставки"
    override val orderNumberLabel = "Заказ"
    override val orderCancelledDesc = "Этот заказ отменён. Вы можете оформить новый заказ на главной."
    override val activeOrderBannerTitle = "Активный заказ"
    override val stageReviewTitle = "На рассмотрении"
    override val stageReviewDesc = "Заказ получен и ожидает подтверждения от магазина."
    override val stagePreparingTitle = "Готовится"
    override val stagePreparingDesc = "Магазин собирает и упаковывает ваши товары."
    override val stageReadyForPickupTitle = "Готов для курьера"
    override val stageReadyForPickupDesc = "Заказ собран и ожидает курьера в Эль-Дабаа."
    override val stageOnTheWayTitle = "В пути с курьером"
    override val stageOnTheWayDesc = "Курьер забрал заказ и едет к вашему адресу."
    override val stageDeliveredTitle = "Доставлен"
    override val stageDeliveredDesc = "Заказ успешно доставлен. Спасибо, что выбрали DabaaGo!"
    override val courierSectionTitle = "Курьер и маршрут по Эль-Дабаа"
    override val courierWaitingPrep = "Ближайший курьер будет назначен после сборки заказа"
    override val courierReadyPickup = "Курьер направляется в магазин за заказом"
    override val courierOnWay = "Курьер уже едет к вашему адресу в Эль-Дабаа"
    override val courierArrived = "Заказ успешно доставлен курьером DabaaGo"
    override val estimatedArrivalLabel = "Время прибытия"
    override val cancelPendingOrderBtn = "Отменить заказ"
    override val switchToDarkMode = "Тёмная тема"
    override val switchToLightMode = "Светлая тема"
    override val reviewsSectionTitle = "Отзывы и оценки покупателей"
    override val writeStoreReviewBtn = "Оценить магазин"
    override val rateProductBtn = "Оценить"
    override val allReviewsFilter = "Все"
    override val storeReviewsFilter = "Магазин"
    override val productReviewsFilter = "Товары"
    override val reviewsCountSuffix = "отзывов"
    override val noReviewsYet = "Отзывов пока нет — станьте первым, кто поделится мнением!"
    override val helpfulBtn = "Полезно"
    override val reviewDialogTitle = "Оставить отзыв и оценку"
    override val reviewTargetLabel = "Что оцениваете"
    override val wholeStoreOption = "Весь магазин"
    override val yourRatingLabel = "Ваша оценка"
    override val reviewCommentHint = "Напишите о качестве товаров, упаковке и скорости доставки..."
    override val submitReviewBtn = "Опубликовать"
    override val reviewPostedMsg = "Отзыв опубликован! Спасибо за помощь в улучшении сервиса."
    override val deleteReviewDesc = "Удалить отзыв"
    override val storeTargetTag = "Отзыв о магазине"
    override val productTargetTag = "Товар"
    override val chooseAccountTypeTitle = "Выберите тип аккаунта DabaaGo"
    override val chooseAccountTypeSubtitle = "Выберите свою роль для входа в отдельный интерфейс (для админа предусмотрено отдельное приложение)."
    override val roleCustomerTitle = "Клиент"
    override val roleCustomerDesc = "Заказывайте в магазинах, ресторанах и Fathalla Market и отслеживайте доставку."
    override val roleMerchantTitle = "Владелец магазина"
    override val roleMerchantDesc = "Принимайте заказы, обновляйте статус приготовления и добавляйте товары."
    override val roleDriverTitle = "Курьер"
    override val roleDriverDesc = "Забирайте готовые заказы, отслеживайте доход и подтверждайте доставку."
    override val continueToWorkspace = "Войти в интерфейс"
    override val switchAccountType = "Сменить тип аккаунта"
    override val customerBadgeLabel = "Клиент"
    override val merchantBadgeLabel = "Кабинет магазина"
    override val driverBadgeLabel = "Кабинет курьера"
    override val merchantTabOrders = "Заказы магазина"
    override val merchantTabCatalog = "Магазин и меню"
    override val driverTabTasks = "Задания курьера"
    override val pickRoleHintBeforeSignIn = "Сначала выберите тип аккаунта"
    override val activeStoreLabel = "Выбранный магазин"
    override val allStoresFilter = "Все магазины"
    override val onboardRoleBadge = "Шаг 1 · Выберите тип аккаунта"
    override val driverOnlineLabel = "На линии · Принимаю заказы"
    override val driverOfflineLabel = "Не на смене"
    override val driverRegionAll = "Все районы"
    override val driverRegionDabaa = "Эль-Дабаа"
    override val driverRegionSidi = "Сиди Абдель Рахман"
    override val driverStatusAvailable = "Готовы к выдаче"
    override val driverStatusInProgress = "В пути"
    override val driverStatusPreparing = "Готовятся"
    override val driverStatusCompleted = "Доставлены"
    override val driverPickupFromLabel = "Забрать"
    override val driverDeliverToLabel = "Доставить"
    override val driverUpdateStatusBtn = "Обновить статус"
    override val driverUpdateStatusTitle = "Обновление статуса доставки"
    override val driverAwaitingMerchantMsg = "Ожидает готовности"
    override val driverNoTasksInRegion = "В этом районе пока нет заданий"
    override val driverNoTasksHint = "Новые заказы из магазинов Эль-Дабаа и Fathalla Market появятся здесь сразу после оформления."
    override val driverZonesCoverageTitle = "Зоны Эль-Дабаа и Сиди Абдель Рахман"
    override val rejectOrder = "Отклонить"
    override val merchantPendingKpi = "Новые"
    override val merchantPrepKpi = "Готовятся"
    override val merchantSalesKpi = "Выручка"
    override val merchantOrderFilterPending = "Новые"
    override val merchantOrderFilterActive = "В работе"
    override val merchantOrderFilterHistory = "История"
    override val merchantProductsTitle = "Товары и цены"
    override val editProductTitle = "Редактировать товар и цену"
    override val editPriceBtn = "Изм. цену"
    override val deleteProductTitle = "Удалить товар"
    override val deleteProductConfirm = "Удалить этот товар из каталога магазина?"
    override val productAvailableLabel = "В наличии"
    override val productOutOfStockLabel = "Нет в наличии"
    override val productSavedMsg = "Товар и цена обновлены."
    override val productDeletedMsg = "Товар удалён из магазина."
    override val rejectOrderConfirmTitle = "Отклонить заказ?"
    override val rejectOrderConfirmBody = "Клиент в Эль-Дабаа получит уведомление об отмене заказа."
    override val confirmBtn = "Подтвердить"
    override val noProductsYetMerchant = "В этом магазине пока нет товаров."
    override val areaFilterTitle = "Магазины по районам"
    override val areaFilterAll = "Все районы"
    override val areaFilterDabaaCity = "Эль-Дабаа"
    override val areaFilterNewResidential = "Новый жилой город"
    override val areaFilterSidi = "Сиди Абдель Рахман"
    override val browseProductsAction = "К товарам"
    override val heroCoveragePill = "Эль-Дабаа · Новый жилой город"
    override val openStoresNowSuffix = "открыто сейчас"
    override val featuredStoresTitle = "Популярное в Эль-Дабаа и Новом городе"
    override val deliveryShortLabel = "Доставка"
    override val authModeSignInTab = "Вход"
    override val authModeSignUpTab = "Создать аккаунт"
    override val createAccountWithGoogle = "Создать аккаунт через Google"
    override val authFirebaseVerifiedBadge = "Защищено Firebase Authentication"
    override val authSignInHeading = "Вход в аккаунт DabaaGo Эль-Дабаа"
    override val authSignUpHeading = "Регистрация нового аккаунта"
    override val authSignUpSubtitle = "Для клиентов и курьеров в Эль-Дабаа, Новом городе и Сиди Абдель Рахман через Google."
    override val authFullNameLabel = "Полное имя (необязательно)"
    override val authFullNameHint = "Напр.: Алексей Иванов"
    override val authPreferredZoneLabel = "Основной район в Эль-Дабаа"
    override val authAccountCoverageCustomer = "Доставка до двери или КПП · 25–35 EGP (Сиди Абдель Рахман 55 EGP)"
    override val authAccountCoverageDriver = "Заказы в Эль-Дабаа и Сиди Абдель Рахман · 22–45 EGP за рейс"
    override val authGoogleAccountNotice = "Аккаунт создаётся и подтверждается мгновенно через Firebase Authentication и Google."
    override val authSwitchToSignUpPrompt = "Впервые в DabaaGo?"
    override val authSwitchToSignInPrompt = "Уже есть аккаунт?"
    override val tabOrderHistory = "История"
    override val orderHistoryTitle = "История заказов"
    override val orderHistorySubtitle = "Повторяйте любимые заказы в Эль-Дабаа и Новом городе в один клик"
    override val historyTotalOrdersLabel = "Выполнено"
    override val historyTotalSpentLabel = "Потрачено"
    override val historyFavoriteStoreLabel = "Частый выбор"
    override val historyFilterAll = "Все"
    override val historyFilterDelivered = "Доставлены"
    override val historyFilterCancelled = "Отменены"
    override val historySearchHint = "Поиск по магазину или товару..."
    override val reorderBtn = "Повторить"
    override val viewReceiptBtn = "Детали"
    override val historyEmptyTitle = "История заказов пока пуста"
    override val historyEmptyHint = "После завершения первого заказа в Эль-Дабаа или Fathalla Market вы сможете легко повторить его здесь."
    override val historyNoMatchesTitle = "Нет заказов по вашему запросу"
    override val reorderSuccessMsg = "Товары из прошлого заказа добавлены в корзину — проверьте адрес и оформите!"
    override val reorderStoreClosedMsg = "Этот магазин сейчас закрыт или временно недоступен."
    override val reorderItemsUnavailableMsg = "К сожалению, товары из этого заказа сейчас недоступны."
    override val viewOrderHistoryBtn = "История заказов"
    override val driverLiveMapTitle = "Живая карта · Улицы Эль-Дабаа"
    override val driverOpenLiveMapBtn = "Карта маршрута"
    override val driverTrackRouteBtn = "На карте"
    override val driverSeaLabel = "Средиземное море"
    override val driverCoastalRoadLabel = "Прибрежное шоссе"
    override val driverNasserStreetLabel = "ул. Гамаля Абдель Насера"
    override val driverMapZoomInDesc = "Увеличить"
    override val driverMapZoomOutDesc = "Уменьшить"
    override val driverMapRecenterDesc = "Центрировать"
    override val driverMapTapZoneHint = "Перетаскивайте карту и нажимайте на районы Эль-Дабаа"
    override val driverRouteCheckpointsTitle = "Точки маршрута в Эль-Дабаа"
    override val driverCheckpoint1Title = "Заезд в магазин и получение"
    override val driverCheckpoint2Title = "Движение по улицам Эль-Дабаа"
    override val driverCheckpoint3Title = "Прибытие к точке выдачи"
    override val driverCheckpoint4Title = "Передача заказа и расчёт"
    override val driverNoActiveRouteTitle = "Интерактивная карта доставки Эль-Дабаа"
    override val driverNoActiveRouteDesc = "Нет активного заказа — нажимайте на точки карты для просмотра деталей зоны."
    override val fathallaBatchSectionTitle = "Сборные рейсы Fathalla Market (136 км)"
    override val fathallaBatchSectionSubtitle = "Присоединяйтесь к сборному рейсу в Эль-Дабаа и Новый город со скидкой на доставку — 30 EGP"
    override val fathallaBatchBadge = "Сборный рейс · Экономия 25 EGP"
    override val fathallaBatchSavingsNote = "Вместо 55 EGP за отдельный рейс"
    override val fathallaBatchBookBtn = "Выбрать рейс"
    override val fathallaBatchSelectedBtn = "Рейс выбран"
    override val fathallaBatchBookedCountSuffix = "заказов в рейсе"
    override val fathallaBatchCartTitle = "Выбран сборный рейс Fathalla"
    override val fathallaBatchSwitchDirectBtn = "Обычная доставка"
    override val fathallaBatchDepartureLabel = "Отправление"
    override val cartSavedLocallyLabel = "Сохранено локально (DataStore)"
    override val offlineOrdersCacheNotice = "Показаны сохранённые заказы до восстановления сети"
    override val localDabaaStoresTitle = "Местные магазины Эль-Дабаа"
    override val localDabaaStoresSubtitle = "Магазины центра Эль-Дабаа и Нового города с обзором цен"
    override val startingFromPricePrefix = "От"
    override val cityProductsCatalogTitle = "Каталог товаров и цен города"
    override val cityProductsCatalogSubtitle = "Выбирайте товары по категориям, сравнивайте цены и добавляйте в корзину"
    override val sortLowestPriceLabel = "Сначала дешевле"
    override val showAllProductsBtn = "Показать все товары"
    override val showFewerProductsBtn = "Свернуть"
    override val itemCategoriesFilterLabel = "Категории товаров"
    override val cartSelectBatchTripTitle = "Выберите сборный рейс Fathalla или прямую доставку"
    override val cartDirectDeliveryOption = "Прямая доставка"
    override val cartBatchSavingsLabel = "Экономия на рейсе"
    override val trackingNotifChannelName = "Обновления заказов"
    override val trackingNotifChannelDesc = "Мгновенные уведомления о статусе доставки в Эль-Дабаа и Новом городе"
    override val notifBodyAccepted = "Магазин подтвердил ваш заказ и начинает сборку."
    override val trackingNotifCardTitle = "Уведомления о статусе заказа"
    override val trackingNotifEnabledDesc = "Вы мгновенно получите сигнал при смене статуса в Эль-Дабаа и Новом городе"
    override val trackingNotifPausedDesc = "Уведомления приостановлены — включите их для обновлений в реальном времени"
    override val trackingNotifPermissionTitle = "Включите уведомления"
    override val trackingNotifPermissionDesc = "Разрешите уведомления, чтобы сразу узнавать о готовности и выезде курьера"
    override val trackingEnableNotifBtn = "Включить"
    override val trackingNotifTestBtn = "Проверить уведомление"
    override val trackingNotifTestSentMsg = "Отправлено тестовое уведомление о текущем статусе"
    override val trackingNotifLogTitle = "Журнал уведомлений по заказу"
    override val trackingNotifEmptyLog = "Здесь будут появляться оповещения при каждом изменении статуса"
    override val trackingMapSectionTitle = "Живая карта доставки (Эль-Дабаа)"
    override val trackingZoneAccessLabel = "Заметка о проезде"
    override val trackingBatchRunBadge = "Сборный рейс Fathalla"
}
