package com.example.ui.i18n

import com.example.model.AppLanguage
import com.example.model.BatchRunStatus
import com.example.model.HandoffMode
import com.example.model.MerchantCategory
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.WorkspaceRole

data class DabaaStrings(
    val appTitle: String,
    val tagline: String,
    val signInTitle: String,
    val signInSubtitle: String,
    val signInWithGoogle: String,
    val signOut: String,
    val egp: String,
    val mins: String,
    val selectZone: String,
    val searchHint: String,
    val allCategories: String,
    val fathallaBannerTitle: String,
    val fathallaBannerSub: String,
    val slotsLabel: String,
    val nextDeparture: String,
    val orderBatchNow: String,
    val openLabel: String,
    val closedLabel: String,
    val approvalRequiredLabel: String,
    val independentLabel: String,
    val trilingualReady: String,
    val viewMenu: String,
    val addToCart: String,
    val cartTitle: String,
    val itemsLabel: String,
    val subtotalLabel: String,
    val deliveryFeeLabel: String,
    val serviceFeeLabel: String,
    val totalLabel: String,
    val handoffLabel: String,
    val paymentLabel: String,
    val notesPlaceholder: String,
    val placeOrder: String,
    val clearCart: String,
    val orderSuccessMsg: String,
    val noOrdersYet: String,
    val noOrdersHint: String,
    val rateOrder: String,
    val ratedLabel: String,
    val tabExplore: String,
    val tabOrders: String,
    val tabMerchant: String,
    val tabDriver: String,
    val tabAdmin: String,
    val merchantQueueTitle: String,
    val acceptOrder: String,
    val startPreparing: String,
    val markReady: String,
    val cancelOrder: String,
    val storeOpenToggle: String,
    val addProductTitle: String,
    val productNameAr: String,
    val productNameEn: String,
    val productNameRu: String,
    val productPriceEgp: String,
    val productUnit: String,
    val saveProduct: String,
    val driverHeader: String,
    val driverEarningsLabel: String,
    val driverCashOnHandLabel: String,
    val driverTripsCompleted: String,
    val claimPickup: String,
    val markDelivered: String,
    val payoutLabel: String,
    val collectCashLabel: String,
    val prepaidLabel: String,
    val adminLiveKpis: String,
    val gmvLabel: String,
    val platformRevLabel: String,
    val contributionLabel: String,
    val breakEvenProgress: String,
    val unitEconSimulator: String,
    val aovLabel: String,
    val commissionLabel: String,
    val driverPayInputLabel: String,
    val fixedMonthlyLabel: String,
    val revPerOrderLabel: String,
    val contribPerOrderLabel: String,
    val breakEvenMonthlyLabel: String,
    val saveScenario: String,
    val batchControlTitle: String,
    val dispatchBatch: String,
    val completeBatch: String,
    val retry: String,
    val loadingData: String,
    val approvalToggleLabel: String,
    val splashSubtitle: String,
    val skip: String,
    val next: String,
    val getStarted: String,
    val replayIntro: String,
    val onboardTitle1: String,
    val onboardDesc1: String,
    val onboardBadge1: String,
    val onboardTitle2: String,
    val onboardDesc2: String,
    val onboardBadge2: String,
    val onboardTitle3: String,
    val onboardDesc3: String,
    val onboardBadge3: String
) {
    fun roleLabel(role: WorkspaceRole): String = when (role) {
        WorkspaceRole.CUSTOMER -> tabExplore
        WorkspaceRole.MERCHANT -> tabMerchant
        WorkspaceRole.DRIVER -> tabDriver
        WorkspaceRole.ADMIN -> tabAdmin
    }

    fun categoryLabel(cat: MerchantCategory, lang: AppLanguage): String = when (cat) {
        MerchantCategory.RESTAURANT -> when (lang) {
            AppLanguage.AR -> "مطاعم"
            AppLanguage.EN -> "Restaurants"
            AppLanguage.RU -> "Рестораны"
        }
        MerchantCategory.SUPERMARKET -> when (lang) {
            AppLanguage.AR -> "سوبر ماركت"
            AppLanguage.EN -> "Supermarkets"
            AppLanguage.RU -> "Супермаркеты"
        }
        MerchantCategory.PHARMACY -> when (lang) {
            AppLanguage.AR -> "صيدليات"
            AppLanguage.EN -> "Pharmacies"
            AppLanguage.RU -> "Аптеки"
        }
        MerchantCategory.BAKERY_WATER -> when (lang) {
            AppLanguage.AR -> "مخابز ومياه"
            AppLanguage.EN -> "Bakery & Water"
            AppLanguage.RU -> "Пекарня и вода"
        }
        MerchantCategory.FATHALLA_BATCH -> when (lang) {
            AppLanguage.AR -> "رحلات فتح الله"
            AppLanguage.EN -> "Fathalla Runs"
            AppLanguage.RU -> "Рейсы Fathalla"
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
            AppLanguage.AR -> "رحلة مجمّعة (سيدي عبد الرحمن)"
            AppLanguage.EN -> "Fathalla Group Run"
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

    fun batchStatusLabel(status: BatchRunStatus, lang: AppLanguage): String = when (status) {
        BatchRunStatus.OPEN -> when (lang) {
            AppLanguage.AR -> "مفتوح للحجز"
            AppLanguage.EN -> "Open for Orders"
            AppLanguage.RU -> "Открыт сбор"
        }
        BatchRunStatus.DEPARTED -> when (lang) {
            AppLanguage.AR -> "الرحلة انطلقت"
            AppLanguage.EN -> "En Route"
            AppLanguage.RU -> "В пути"
        }
        BatchRunStatus.COMPLETED -> when (lang) {
            AppLanguage.AR -> "مكتملة"
            AppLanguage.EN -> "Completed"
            AppLanguage.RU -> "Завершён"
        }
    }
}

fun stringsFor(lang: AppLanguage): DabaaStrings = when (lang) {
    AppLanguage.AR -> DabaaStrings(
        appTitle = "DabaaGo الضبعة",
        tagline = "توصيل الضبعة والمدينة السكنية ورحلات فتح الله",
        signInTitle = "أهلاً بك في DabaaGo",
        signInSubtitle = "اطلب أكل وبقالة وصيدلية جوا الضبعة، أو احجز مكانك في رحلة فتح الله سيدي عبد الرحمن المجمّعة بـ 3 لغات.",
        signInWithGoogle = "الدخول بحساب Google",
        signOut = "تسجيل خروج",
        egp = "ج.م",
        mins = "دقيقة",
        selectZone = "نطاق التوصيل",
        searchHint = "ابحث عن مطعم، بقالة، دواء، أو صنف...",
        allCategories = "الكل",
        fathallaBannerTitle = "رحلة فتح الله ماركت المجمّعة (ك 136)",
        fathallaBannerSub = "اطلب من سيدي عبد الرحمن بتوصيل مجمّع 55 ج.م بدل 200 ج.م للمشوار الفردي",
        slotsLabel = "الأماكن المحجوزة",
        nextDeparture = "موعد التحرك",
        orderBatchNow = "اطلب في الرحلة",
        openLabel = "مفتوح",
        closedLabel = "مغلق",
        approvalRequiredLabel = "يتطلب موافقة إدارة",
        independentLabel = "تاجر مستقل",
        trilingualReady = "منيو عربي / EN / RU",
        viewMenu = "عرض القائمة",
        addToCart = "أضف",
        cartTitle = "سلة الطلب ومراجعة التكلفة",
        itemsLabel = "أصناف",
        subtotalLabel = "قيمة الطلبات",
        deliveryFeeLabel = "رسوم التوصيل حسب النطاق",
        serviceFeeLabel = "رسوم الخدمة",
        totalLabel = "الإجمالي على العميل",
        handoffLabel = "طريقة التسليم",
        paymentLabel = "طريقة الدفع",
        notesPlaceholder = "رقم العمارة / البوابة / ملاحظات للمندوب...",
        placeOrder = "تأكيد وإرسال الطلب",
        clearCart = "تفريغ",
        orderSuccessMsg = "تم إرسال طلبك بنجاح! تقدر تتابعه لحظياً.",
        noOrdersYet = "مفيش طلبات لسه",
        noOrdersHint = "جرّب تطلب من أي متجر مستقل أو تحجز في رحلة فتح الله المجمّعة.",
        rateOrder = "قيّم تجربتك",
        ratedLabel = "تقييمك",
        tabExplore = "اطلب",
        tabOrders = "طلباتي",
        tabMerchant = "التاجر",
        tabDriver = "المندوب",
        tabAdmin = "الإدارة",
        merchantQueueTitle = "طلبات التجار الواردة",
        acceptOrder = "قبول",
        startPreparing = "بدء التجهيز",
        markReady = "جاهز للتوصيل",
        cancelOrder = "إلغاء",
        storeOpenToggle = "متاح لاستقبال الطلبات",
        addProductTitle = "إضافة صنف جديد (3 لغات)",
        productNameAr = "الاسم بالعربي",
        productNameEn = "الاسم بالإنجليزي",
        productNameRu = "الاسم بالروسي",
        productPriceEgp = "السعر (ج.م)",
        productUnit = "الوحدة (وجبة / كرتونة)",
        saveProduct = "حفظ الصنف",
        driverHeader = "لوحة المندوب والمهام النشطة",
        driverEarningsLabel = "صافي أرباحك",
        driverCashOnHandLabel = "كاش مطلوب توريده",
        driverTripsCompleted = "مشاوير مكتملة",
        claimPickup = "استلام للتوصيل",
        markDelivered = "تأكيد التسليم",
        payoutLabel = "أجر المندوب",
        collectCashLabel = "تحصيل كاش",
        prepaidLabel = "مدفوع أونلاين",
        adminLiveKpis = "مؤشرات التشغيل الحية",
        gmvLabel = "إجمالي المبيعات (GMV)",
        platformRevLabel = "إيراد المنصة",
        contributionLabel = "هامش المساهمة",
        breakEvenProgress = "التقدم لنقطة التعادل الشهرية",
        unitEconSimulator = "حاسبة اقتصاديات الطلب (Unit Economics)",
        aovLabel = "متوسط الفاتورة (AOV)",
        commissionLabel = "عمولة التاجر (%)",
        driverPayInputLabel = "أجر السائق/الطلب",
        fixedMonthlyLabel = "المصاريف الثابتة/شهر",
        revPerOrderLabel = "إيراد الطلب",
        contribPerOrderLabel = "مساهمة الطلب",
        breakEvenMonthlyLabel = "طلبات التعادل/شهر",
        saveScenario = "حفظ السيناريو",
        batchControlTitle = "إدارة رحلات فتح الله المجمّعة",
        dispatchBatch = "بدء التحرك",
        completeBatch = "إنهاء الرحلة",
        retry = "إعادة المحاولة",
        loadingData = "جاري تحميل بيانات الضبعة...",
        approvalToggleLabel = "تم توثيق موافقة الإدارة",
        splashSubtitle = "منصة التوصيل الذكية للضبعة والمدينة السكنية",
        skip = "تخطي",
        next = "التالي",
        getStarted = "ابدأ الآن",
        replayIntro = "عرض المقدمة",
        onboardBadge1 = "نطاقات الضبعة · 25–35 ج.م",
        onboardTitle1 = "توصيل سريع جوا الضبعة والمدينة السكنية",
        onboardDesc1 = "اختر منطقتك واعرف رسوم التوصيل بوضوح من قبل ما تطلب — سواء لباب البيت أو للاستلام المباشر عند البوابة.",
        onboardBadge2 = "رحلات مجمّعة · توفير ~70%",
        onboardTitle2 = "رحلات فتح الله سيدي عبد الرحمن بمواعيد ثابتة",
        onboardDesc2 = "اطلب احتياجاتك من فتح الله ك 136 في رحلتين يومياً بسعر توصيل مجمّع 55 ج.م بدل تكلفة المشوار الفردي.",
        onboardBadge3 = "عربي · English · Русский",
        onboardTitle3 = "منيو بـ 3 لغات ودفع مرن ومتابعة لحظية",
        onboardDesc3 = "تصفح المطاعم المستقلة والسوبر ماركت والصيدليات بلغتك المفضلة، وادفع كاش أو InstaPay وتابع طلبك خطوة بخطوة."
    )

    AppLanguage.EN -> DabaaStrings(
        appTitle = "DabaaGo",
        tagline = "El Dabaa, Residential City & Fathalla Group Runs",
        signInTitle = "Welcome to DabaaGo",
        signInSubtitle = "Order local food, groceries, and pharmacy items in El Dabaa, or join scheduled Fathalla Sidi Abdel Rahman runs in AR, EN & RU.",
        signInWithGoogle = "Sign in with Google",
        signOut = "Sign Out",
        egp = "EGP",
        mins = "min",
        selectZone = "Delivery Zone",
        searchHint = "Search restaurants, groceries, pharmacy, items...",
        allCategories = "All",
        fathallaBannerTitle = "Fathalla Market Group Run (Km 136)",
        fathallaBannerSub = "Batch delivery from Sidi Abdel Rahman at 55 EGP instead of 200+ EGP solo trips",
        slotsLabel = "Booked Slots",
        nextDeparture = "Departure",
        orderBatchNow = "Order on Run",
        openLabel = "Open",
        closedLabel = "Closed",
        approvalRequiredLabel = "Approval Required",
        independentLabel = "Independent",
        trilingualReady = "AR / EN / RU Menu",
        viewMenu = "Open Menu",
        addToCart = "Add",
        cartTitle = "Cart & Transparent Breakdown",
        itemsLabel = "items",
        subtotalLabel = "Items Subtotal",
        deliveryFeeLabel = "Zone Delivery Fee",
        serviceFeeLabel = "Service Fee",
        totalLabel = "Customer Total",
        handoffLabel = "Handoff Mode",
        paymentLabel = "Payment Method",
        notesPlaceholder = "Building, gate name, or driver instructions...",
        placeOrder = "Confirm & Place Order",
        clearCart = "Clear",
        orderSuccessMsg = "Order placed! Track live status updates.",
        noOrdersYet = "No orders yet",
        noOrdersHint = "Order from an independent local merchant or book a slot in the Fathalla batch run.",
        rateOrder = "Rate Delivery",
        ratedLabel = "Rated",
        tabExplore = "Order",
        tabOrders = "Orders",
        tabMerchant = "Merchant",
        tabDriver = "Driver",
        tabAdmin = "Admin",
        merchantQueueTitle = "Merchant Order Queue",
        acceptOrder = "Accept",
        startPreparing = "Preparing",
        markReady = "Mark Ready",
        cancelOrder = "Cancel",
        storeOpenToggle = "Open for Orders",
        addProductTitle = "Add Trilingual Product",
        productNameAr = "Arabic Name",
        productNameEn = "English Name",
        productNameRu = "Russian Name",
        productPriceEgp = "Price (EGP)",
        productUnit = "Unit (meal / pack)",
        saveProduct = "Save Item",
        driverHeader = "Driver Tasks & Earnings",
        driverEarningsLabel = "Driver Earnings",
        driverCashOnHandLabel = "Cash to Settle",
        driverTripsCompleted = "Completed Trips",
        claimPickup = "Accept & Pick Up",
        markDelivered = "Mark Delivered",
        payoutLabel = "Driver Payout",
        collectCashLabel = "Collect Cash",
        prepaidLabel = "Prepaid",
        adminLiveKpis = "Live Operations KPIs",
        gmvLabel = "Total GMV",
        platformRevLabel = "Platform Revenue",
        contributionLabel = "Contribution Margin",
        breakEvenProgress = "Monthly Break-Even Progress",
        unitEconSimulator = "Unit Economics Simulator",
        aovLabel = "Avg Order Value (AOV)",
        commissionLabel = "Merchant Commission (%)",
        driverPayInputLabel = "Driver Payout / Order",
        fixedMonthlyLabel = "Fixed Monthly Cost",
        revPerOrderLabel = "Rev / Order",
        contribPerOrderLabel = "Contrib / Order",
        breakEvenMonthlyLabel = "Break-Even / Mo",
        saveScenario = "Save Scenario",
        batchControlTitle = "Fathalla Batch Operations",
        dispatchBatch = "Dispatch Run",
        completeBatch = "Complete Run",
        retry = "Retry",
        loadingData = "Loading El Dabaa marketplace...",
        approvalToggleLabel = "Formal Approval Verified",
        splashSubtitle = "Local Delivery & Fathalla Runs for El Dabaa",
        skip = "Skip",
        next = "Next",
        getStarted = "Get Started",
        replayIntro = "Intro",
        onboardBadge1 = "El Dabaa Zones · 25–35 EGP",
        onboardTitle1 = "Fast Delivery Across El Dabaa & New City",
        onboardDesc1 = "Pick your exact delivery zone with transparent EGP fees upfront — doorstep drop-off or designated gate handoff.",
        onboardBadge2 = "Group Batching · Save ~70%",
        onboardTitle2 = "Scheduled Fathalla Sidi Abdel Rahman Runs",
        onboardDesc2 = "Order groceries from Fathalla Km 136 on fixed daily departures for 55 EGP instead of expensive solo highway trips.",
        onboardBadge3 = "AR · EN · RU",
        onboardTitle3 = "Trilingual Menus, Flexible Pay & Live Tracking",
        onboardDesc3 = "Browse independent restaurants, markets, and pharmacies in Arabic, English, or Russian with real-time order updates."
    )

    AppLanguage.RU -> DabaaStrings(
        appTitle = "DabaaGo",
        tagline = "Доставка по Эль-Дабаа и сборные рейсы Fathalla",
        signInTitle = "Добро пожаловать в DabaaGo",
        signInSubtitle = "Заказывайте еду, продукты и лекарства в Эль-Дабаа или участвуйте в сборных рейсах из Fathalla (136 км) с интерфейсом на русском, арабском и английском.",
        signInWithGoogle = "Войти через Google",
        signOut = "Выйти",
        egp = "EGP",
        mins = "мин",
        selectZone = "Зона доставки",
        searchHint = "Поиск ресторанов, продуктов, аптек...",
        allCategories = "Все",
        fathallaBannerTitle = "Сборный рейс Fathalla (136 км)",
        fathallaBannerSub = "Доставка из Сиди Абдель Рахман за 55 EGP вместо 200+ EGP за отдельную поездку",
        slotsLabel = "Мест занято",
        nextDeparture = "Выезд",
        orderBatchNow = "Заказать в рейс",
        openLabel = "Открыто",
        closedLabel = "Закрыто",
        approvalRequiredLabel = "Нужно согласование",
        independentLabel = "Независимый",
        trilingualReady = "Меню AR / EN / RU",
        viewMenu = "Открыть меню",
        addToCart = "В корзину",
        cartTitle = "Корзина и расчёт стоимости",
        itemsLabel = "поз.",
        subtotalLabel = "Сумма товаров",
        deliveryFeeLabel = "Доставка по зоне",
        serviceFeeLabel = "Сервисный сбор",
        totalLabel = "Итого к оплате",
        handoffLabel = "Способ передачи",
        paymentLabel = "Способ оплаты",
        notesPlaceholder = "Корпус, КПП или комментарий курьеру...",
        placeOrder = "Подтвердить заказ",
        clearCart = "Очистить",
        orderSuccessMsg = "Заказ оформлен! Отслеживайте статус в реальном времени.",
        noOrdersYet = "Пока нет заказов",
        noOrdersHint = "Выберите независимый магазин или закажите товары в сборный рейс Fathalla.",
        rateOrder = "Оценить доставку",
        ratedLabel = "Оценка",
        tabExplore = "Заказ",
        tabOrders = "Заказы",
        tabMerchant = "Магазин",
        tabDriver = "Курьер",
        tabAdmin = "Админ",
        merchantQueueTitle = "Очередь заказов магазина",
        acceptOrder = "Принять",
        startPreparing = "Готовим",
        markReady = "Готов к выдаче",
        cancelOrder = "Отменить",
        storeOpenToggle = "Открыт для заказов",
        addProductTitle = "Добавить товар (3 языка)",
        productNameAr = "Название (AR)",
        productNameEn = "Название (EN)",
        productNameRu = "Название (RU)",
        productPriceEgp = "Цена (EGP)",
        productUnit = "Ед. (порция / уп.)",
        saveProduct = "Сохранить",
        driverHeader = "Задания курьера и доход",
        driverEarningsLabel = "Доход курьера",
        driverCashOnHandLabel = "Наличные к сдаче",
        driverTripsCompleted = "Выполнено рейсов",
        claimPickup = "Забрать заказ",
        markDelivered = "Доставлен",
        payoutLabel = "Выплата курьеру",
        collectCashLabel = "Взять наличными",
        prepaidLabel = "Оплачено онлайн",
        adminLiveKpis = "Показатели операций",
        gmvLabel = "Оборот (GMV)",
        platformRevLabel = "Доход платформы",
        contributionLabel = "Маржа вклада",
        breakEvenProgress = "Путь к точке безубыточности",
        unitEconSimulator = "Симулятор юнит-экономики",
        aovLabel = "Средний чек (AOV)",
        commissionLabel = "Комиссия (%)",
        driverPayInputLabel = "Оплата курьеру",
        fixedMonthlyLabel = "Постоянные расходы",
        revPerOrderLabel = "Выручка / заказ",
        contribPerOrderLabel = "Вклад / заказ",
        breakEvenMonthlyLabel = "Безубыт. / мес",
        saveScenario = "Сохранить сценарий",
        batchControlTitle = "Управление рейсами Fathalla",
        dispatchBatch = "Отправить рейс",
        completeBatch = "Завершить рейс",
        retry = "Повторить",
        loadingData = "Загрузка маркетплейса Эль-Дабаа...",
        approvalToggleLabel = "Согласование получено",
        splashSubtitle = "Локальная доставка и рейсы Fathalla в Эль-Дабаа",
        skip = "Пропустить",
        next = "Далее",
        getStarted = "Начать",
        replayIntro = "О сервисе",
        onboardBadge1 = "Зоны Эль-Дабаа · 25–35 EGP",
        onboardTitle1 = "Доставка по Эль-Дабаа и Новому городу",
        onboardDesc1 = "Выбирайте свою зону и сразу видьте точную стоимость доставки — до двери или с передачей у нужного КПП.",
        onboardBadge2 = "Сборный рейс · Экономия ~70%",
        onboardTitle2 = "Плановые рейсы из Fathalla (Сиди Абдель Рахман)",
        onboardDesc2 = "Заказывайте продукты из гипермаркета на 136 км в регулярных рейсах за 55 EGP вместо дорогой отдельной поездки.",
        onboardBadge3 = "AR · EN · RU",
        onboardTitle3 = "Меню на 3 языках и отслеживание заказа",
        onboardDesc3 = "Независимые рестораны, супермаркеты и аптеки на русском, английском и арабском. Оплата наличными или InstaPay."
    )
}
