package com.example.data

import com.example.model.DeliveryZone
import com.example.model.FathallaBatchRun
import com.example.model.HandoffMode
import com.example.model.MerchantCategory
import com.example.model.OwnershipType
import com.example.model.ReviewTargetType

object DabaaSeedCatalog {

    val zones: List<DeliveryZone> = listOf(
        DeliveryZone(
            id = "dabaa_center",
            nameAr = "وسط مدينة الضبعة",
            nameEn = "El Dabaa City Center",
            nameRu = "Центр Эль-Дабаа",
            distanceLabel = "1–4 km",
            deliveryFeeEgp = 25.0,
            driverPayoutEgp = 22.0,
            defaultHandoffMode = HandoffMode.DOORSTEP,
            accessNoteAr = "توصيل مباشر لباب المنزل أو المحل (منطقة مفتوحة)",
            accessNoteEn = "Direct doorstep delivery (open city zone)",
            accessNoteRu = "Прямая доставка до двери (открытая зона города)"
        ),
        DeliveryZone(
            id = "new_residential",
            nameAr = "المدينة السكنية الجديدة",
            nameEn = "New Residential City",
            nameRu = "Новый жилой город",
            distanceLabel = "4–8 km",
            deliveryFeeEgp = 30.0,
            driverPayoutEgp = 25.0,
            defaultHandoffMode = HandoffMode.DOORSTEP,
            accessNoteAr = "دخول عبر تصريح تجاري أو التسليم عند البوابة",
            accessNoteEn = "Commercial permit access or gate drop-off",
            accessNoteRu = "Пропуск для курьеров или передача у КПП"
        ),
        DeliveryZone(
            id = "npp_housing_gate",
            nameAr = "سكن المشروع / البوابات",
            nameEn = "Project Housing Gates",
            nameRu = "КПП жилого сектора АЭС",
            distanceLabel = "6–12 km",
            deliveryFeeEgp = 35.0,
            driverPayoutEgp = 28.0,
            defaultHandoffMode = HandoffMode.GATE_HANDOFF,
            accessNoteAr = "يلزم تصريح ساري أو استلام مباشر عند البوابة المحددة",
            accessNoteEn = "Requires valid permit or designated gate handoff",
            accessNoteRu = "Требуется пропуск или встреча у назначенного КПП"
        ),
        DeliveryZone(
            id = "sidi_abdel_rahman",
            nameAr = "سيدي عبد الرحمن (ك 136)",
            nameEn = "Sidi Abdel Rahman (Km 136)",
            nameRu = "Сиди Абдель Рахман (136 км)",
            distanceLabel = "34 km",
            deliveryFeeEgp = 55.0,
            driverPayoutEgp = 45.0,
            defaultHandoffMode = HandoffMode.DOORSTEP,
            accessNoteAr = "توصيل مباشر من وإلى منطقة سيدي عبد الرحمن (ك 136)",
            accessNoteEn = "Direct delivery to/from Sidi Abdel Rahman (Km 136)",
            accessNoteRu = "Прямая доставка в/из Сиди Абдель Рахман (136 км)"
        )
    )

    fun zoneById(zoneId: String): DeliveryZone =
        zones.firstOrNull { it.id == zoneId } ?: zones.first()

    val fathallaBatchRuns: List<FathallaBatchRun> = listOf(
        FathallaBatchRun(
            id = "fathalla_morning_10am",
            titleAr = "رحلة الصباح المجمعة",
            titleEn = "Morning Batch Run",
            titleRu = "Утренний сборный рейс",
            departureTimeLabel = "10:00 AM",
            routeAr = "ك 136 سيدي عبد الرحمن ← وسط الضبعة والمدينة السكنية",
            routeEn = "Km 136 Fathalla → El Dabaa Center & New City",
            routeRu = "136 км Fathalla → Эль-Дабаа и Новый город",
            batchFeeEgp = 30.0,
            capacitySpots = 12
        ),
        FathallaBatchRun(
            id = "fathalla_afternoon_2pm",
            titleAr = "رحلة الظهيرة المجمعة",
            titleEn = "Afternoon Batch Run",
            titleRu = "Дневной сборный рейс",
            departureTimeLabel = "02:30 PM",
            routeAr = "ك 136 سيدي عبد الرحمن ← المدينة السكنية وبوابات المشروع",
            routeEn = "Km 136 Fathalla → New Residential City & Gates",
            routeRu = "136 км Fathalla → Новый город и КПП сектора",
            batchFeeEgp = 30.0,
            capacitySpots = 10
        ),
        FathallaBatchRun(
            id = "fathalla_evening_6pm",
            titleAr = "رحلة المساء الشاملة",
            titleEn = "Evening Express Batch",
            titleRu = "Вечерний сборный рейс",
            departureTimeLabel = "06:30 PM",
            routeAr = "ك 136 سيدي عبد الرحمن ← كل مناطق الضبعة والمدينة الجديدة",
            routeEn = "Km 136 Fathalla → All El Dabaa & New City Zones",
            routeRu = "136 км Fathalla → Все зоны Эль-Дабаа и Новый город",
            batchFeeEgp = 30.0,
            capacitySpots = 15
        )
    )

    fun batchRunById(runId: String): FathallaBatchRun? =
        fathallaBatchRuns.firstOrNull { it.id == runId }

    data class SeedMerchant(
        val id: String,
        val nameAr: String,
        val nameEn: String,
        val nameRu: String,
        val category: MerchantCategory,
        val ownershipType: OwnershipType,
        val zoneId: String,
        val prepMinutes: Long,
        val commissionRate: Double,
        val openForOrders: Boolean,
        val multilingualMenu: Boolean,
        val rating: Double
    )

    data class SeedMenuItem(
        val id: String,
        val merchantId: String,
        val nameAr: String,
        val nameEn: String,
        val nameRu: String,
        val priceEgp: Double,
        val unitLabel: String
    )

    data class SeedReview(
        val id: String,
        val merchantId: String,
        val menuItemId: String,
        val targetType: ReviewTargetType,
        val targetName: String,
        val authorName: String,
        val ratingStars: Long,
        val comment: String
    )

    val merchants = listOf(
        SeedMerchant(
            id = "m_dabaa_grill",
            nameAr = "مشويات ومطعم الضبعة",
            nameEn = "El Dabaa Grill House",
            nameRu = "Гриль-хаус Эль-Дабаа",
            category = MerchantCategory.RESTAURANT,
            ownershipType = OwnershipType.INDEPENDENT,
            zoneId = "dabaa_center",
            prepMinutes = 25L,
            commissionRate = 0.12,
            openForOrders = true,
            multilingualMenu = true,
            rating = 4.7
        ),
        SeedMerchant(
            id = "m_fathalla_km136",
            nameAr = "فتح الله ماركت",
            nameEn = "Fathalla Market",
            nameRu = "Супермаркет Fathalla",
            category = MerchantCategory.SUPERMARKET,
            ownershipType = OwnershipType.INDEPENDENT,
            zoneId = "sidi_abdel_rahman",
            prepMinutes = 35L,
            commissionRate = 0.08,
            openForOrders = true,
            multilingualMenu = true,
            rating = 4.9
        ),
        SeedMerchant(
            id = "m_coastal_mart",
            nameAr = "سوبر ماركت الساحل (المدينة الجديدة)",
            nameEn = "Al Sahel Mini-Mart",
            nameRu = "Супермаркет Аль-Сахель",
            category = MerchantCategory.SUPERMARKET,
            ownershipType = OwnershipType.INDEPENDENT,
            zoneId = "new_residential",
            prepMinutes = 15L,
            commissionRate = 0.08,
            openForOrders = true,
            multilingualMenu = true,
            rating = 4.6
        ),
        SeedMerchant(
            id = "m_new_city_kitchen",
            nameAr = "مطبخ وكافيه المدينة الجديدة",
            nameEn = "New City Kitchen & Cafe",
            nameRu = "Кухня и кафе Новый город",
            category = MerchantCategory.RESTAURANT,
            ownershipType = OwnershipType.INDEPENDENT,
            zoneId = "new_residential",
            prepMinutes = 20L,
            commissionRate = 0.11,
            openForOrders = true,
            multilingualMenu = true,
            rating = 4.7
        ),
        SeedMerchant(
            id = "m_new_city_pharmacy",
            nameAr = "صيدلية المدينة السكنية الجديدة",
            nameEn = "New Residential Pharmacy",
            nameRu = "Аптека Нового жилого города",
            category = MerchantCategory.PHARMACY,
            ownershipType = OwnershipType.INDEPENDENT,
            zoneId = "new_residential",
            prepMinutes = 12L,
            commissionRate = 0.08,
            openForOrders = true,
            multilingualMenu = true,
            rating = 4.8
        ),
        SeedMerchant(
            id = "m_noor_pharmacy",
            nameAr = "صيدلية النور الضبعة",
            nameEn = "Al Noor Pharmacy",
            nameRu = "Аптека Аль-Нур",
            category = MerchantCategory.PHARMACY,
            ownershipType = OwnershipType.INDEPENDENT,
            zoneId = "dabaa_center",
            prepMinutes = 12L,
            commissionRate = 0.08,
            openForOrders = true,
            multilingualMenu = true,
            rating = 4.8
        ),
        SeedMerchant(
            id = "m_baraka_bakery",
            nameAr = "مخبز ومياه البركة",
            nameEn = "Al Baraka Bakery & Water",
            nameRu = "Пекарня и вода Аль-Барака",
            category = MerchantCategory.BAKERY_WATER,
            ownershipType = OwnershipType.INDEPENDENT,
            zoneId = "dabaa_center",
            prepMinutes = 15L,
            commissionRate = 0.10,
            openForOrders = true,
            multilingualMenu = true,
            rating = 4.5
        ),
        SeedMerchant(
            id = "m_atom_garden_pilot",
            nameAr = "أتوم جاردن (بانتظار موافقة الإدارة)",
            nameEn = "Atom Garden (Approval Pending)",
            nameRu = "Atom Garden (ожидает согласования)",
            category = MerchantCategory.RESTAURANT,
            ownershipType = OwnershipType.REQUIRES_APPROVAL,
            zoneId = "npp_housing_gate",
            prepMinutes = 30L,
            commissionRate = 0.10,
            openForOrders = false,
            multilingualMenu = true,
            rating = 4.8
        )
    )

    val menuItems = listOf(
        // El Dabaa Grill
        SeedMenuItem("i_grill_1", "m_dabaa_grill", "نصف فرخة مشوية + أرز", "Half Grilled Chicken + Rice", "Половина курицы-гриль + рис", 195.0, "وجبة / meal"),
        SeedMenuItem("i_grill_2", "m_dabaa_grill", "كفتة مشوية ربع كيلو", "Grilled Kofta 250g", "Люля-кебаб 250г", 180.0, "250g"),
        SeedMenuItem("i_grill_3", "m_dabaa_grill", "ساندوتش شاورما سوري", "Syrian Shawarma Wrap", "Шаурма по-сирийски", 85.0, "قطعة / pc"),
        // Fathalla Market Km 136
        SeedMenuItem("i_fath_1", "m_fathalla_km136", "كرتونة مياه معدنية (12×1.5 لتر)", "Mineral Water Case (12x1.5L)", "Упаковка воды (12×1.5л)", 115.0, "كرتونة / case"),
        SeedMenuItem("i_fath_2", "m_fathalla_km136", "باقة بقالة أسبوعية (جبن + ألبان + زبدة)", "Weekly Dairy & Cheese Pack", "Набор: сыр, молоко, масло", 340.0, "باقة / pack"),
        SeedMenuItem("i_fath_3", "m_fathalla_km136", "لحوم مجمدة/طازجة + خضروات مشكلة", "Meat & Fresh Produce Basket", "Мясо и свежие овощи", 480.0, "سلة / basket"),
        SeedMenuItem("i_fath_4", "m_fathalla_km136", "قهوة + شاي + سناكس مستوردة", "Coffee, Tea & Imported Snacks", "Кофе, чай и снеки", 260.0, "باقة / pack"),
        SeedMenuItem("i_fath_5", "m_fathalla_km136", "أرز بسمتي + مكرونة + زيت زيتون", "Basmati Rice, Pasta & Olive Oil", "Рис басмати, паста и масло", 310.0, "مجموعة / bundle"),
        // Coastal Mart (New Residential City)
        SeedMenuItem("i_mart_1", "m_coastal_mart", "جالون مياه شرب 18.9 لتر", "Drinking Water Gallon 18.9L", "Бутыль воды 18.9л", 65.0, "جالون / gal"),
        SeedMenuItem("i_mart_2", "m_coastal_mart", "لبن + زبادي + بيض (كرتونة)", "Milk, Yogurt & Egg Carton", "Молоко, йогурт, яйца", 215.0, "مجموعة / set"),
        SeedMenuItem("i_mart_3", "m_coastal_mart", "فاكهة وخضار طازج (3 كيلو)", "Fresh Fruit & Veg Mix (3kg)", "Свежие овощи и фрукты 3кг", 150.0, "3 kg"),
        // New City Kitchen & Cafe
        SeedMenuItem("i_nc_1", "m_new_city_kitchen", "وجبة غداء ستيك دجاج + بطاطس", "Grilled Chicken Steak + Fries", "Куриный стейк-гриль + фри", 175.0, "وجبة / meal"),
        SeedMenuItem("i_nc_2", "m_new_city_kitchen", "كريب شاورما عائلي + مشروب", "Large Shawarma Crepe + Drink", "Большой креп с шаурмой + напиток", 130.0, "وجبة / meal"),
        SeedMenuItem("i_nc_3", "m_new_city_kitchen", "قهوة إسبريسو مزدوجة + كرواسون", "Double Espresso + Fresh Croissant", "Двойной эспрессо + круассан", 95.0, "مجموعة / set"),
        // New Residential Pharmacy
        SeedMenuItem("i_nc_4", "m_new_city_pharmacy", "واقي شمس وترطيب البشرة الساحلية", "Coastal Sunblock & Skin Care", "Солнцезащитный крем SPF 50+", 290.0, "عبوة / tube"),
        SeedMenuItem("i_nc_5", "m_new_city_pharmacy", "طقم إسعافات أولية ومطهرات", "First Aid & Antiseptic Pack", "Аптечка и антисептик", 145.0, "عبوة / box"),
        // Al Noor Pharmacy
        SeedMenuItem("i_phar_1", "m_noor_pharmacy", "فيتامينات ومعزز مناعة", "Daily Multivitamins & Zinc", "Витамины и цинк", 185.0, "عبوة / box"),
        SeedMenuItem("i_phar_2", "m_noor_pharmacy", "مسكن وخافض حرارة + شرائط طبية", "Pain Relief & First Aid Kit", "Обезболивающее и аптечка", 120.0, "عبوة / box"),
        // Al Baraka Bakery & Water
        SeedMenuItem("i_bak_1", "m_baraka_bakery", "تشكيلة مخبوزات وفينو طازج", "Fresh Bread & Rolls Assortment", "Свежий хлеб и выпечка", 75.0, "كيس / bag"),
        SeedMenuItem("i_bak_2", "m_baraka_bakery", "6 زجاجات مياه كبيرة 1.5 لتر", "6x Large Water Bottles 1.5L", "6 бутылок воды по 1.5л", 60.0, "6 pcs"),
        SeedMenuItem("i_bak_3", "m_baraka_bakery", "توصيل جالون مياه شرب 18.9 لتر", "18.9L Drinking Water Gallon Delivery", "Доставка бутыли воды 18.9л", 65.0, "جالون / gal"),
        // Atom Garden (Disabled until formally approved)
        SeedMenuItem("i_atom_1", "m_atom_garden_pilot", "وجبة غداء ساخنة (بانتظار التفعيل)", "Hot Lunch Meal (Pending Approval)", "Горячий обед (ожидает)", 210.0, "وجبة / meal")
    )

    val reviews = listOf(
        SeedReview(
            id = "rev_fathalla_store",
            merchantId = "m_fathalla_km136",
            menuItemId = "",
            targetType = ReviewTargetType.STORE,
            targetName = "فتح الله ماركت",
            authorName = "أحمد محمود — الضبعة",
            ratingStars = 5L,
            comment = "كل احتياجات البيت متوفرة والمندوب جاب الطلبات من الماركت في ميعادها وبحالة ممتازة."
        ),
        SeedReview(
            id = "rev_fathalla_water",
            merchantId = "m_fathalla_km136",
            menuItemId = "i_fath_1",
            targetType = ReviewTargetType.PRODUCT,
            targetName = "كرتونة مياه معدنية (12×1.5 لتر)",
            authorName = "Алексей К.",
            ratingStars = 5L,
            comment = "Отличная цена за упаковку воды, доставка ровно к КПП в срок."
        ),
        SeedReview(
            id = "rev_fathalla_dairy",
            merchantId = "m_fathalla_km136",
            menuItemId = "i_fath_2",
            targetType = ReviewTargetType.PRODUCT,
            targetName = "باقة بقالة أسبوعية (جبن + ألبان + زبدة)",
            authorName = "سارة حسن",
            ratingStars = 5L,
            comment = "الألبان والجبن وصلوا طازة وبحافظة مبردة ممتازة للمدينة السكنية."
        ),
        SeedReview(
            id = "rev_grill_store",
            merchantId = "m_dabaa_grill",
            menuItemId = "",
            targetType = ReviewTargetType.STORE,
            targetName = "مشويات ومطعم الضبعة",
            authorName = "كريم طارق",
            ratingStars = 5L,
            comment = "الأكل وصل سخن جداً والتوصيل في وسط الضبعة خد أقل من 25 دقيقة."
        ),
        SeedReview(
            id = "rev_grill_chicken",
            merchantId = "m_dabaa_grill",
            menuItemId = "i_grill_1",
            targetType = ReviewTargetType.PRODUCT,
            targetName = "نصف فرخة مشوية + أرز",
            authorName = "Dmitry V.",
            ratingStars = 4L,
            comment = "Very tasty grilled chicken and generous rice portion, great value."
        ),
        SeedReview(
            id = "rev_baraka_gallon",
            merchantId = "m_baraka_bakery",
            menuItemId = "i_bak_3",
            targetType = ReviewTargetType.PRODUCT,
            targetName = "توصيل جالون مياه شرب 18.9 لتر",
            authorName = "محمد السعدني",
            ratingStars = 5L,
            comment = "خدمة توصيل جوالين المياه سريعة جداً ومعتمدة يومياً في الضبعة."
        )
    )
}
