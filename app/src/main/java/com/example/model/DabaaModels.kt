package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val nativeLabel: String, val isRtl: Boolean) {
    AR("AR", "العربية", true),
    EN("EN", "English", false),
    RU("RU", "Русский", false);

    companion object {
        fun fromRaw(raw: String?): AppLanguage =
            entries.firstOrNull { it.name == raw } ?: AR
    }
}

enum class WorkspaceRole {
    CUSTOMER,
    MERCHANT,
    DRIVER,
    ADMIN;

    companion object {
        fun fromRaw(raw: String?): WorkspaceRole =
            entries.firstOrNull { it.name == raw } ?: CUSTOMER
    }
}

enum class MerchantCategory {
    RESTAURANT,
    SUPERMARKET,
    PHARMACY,
    BAKERY_WATER,
    FATHALLA_BATCH;

    companion object {
        fun fromRaw(raw: String?): MerchantCategory =
            entries.firstOrNull { it.name == raw } ?: RESTAURANT
    }
}

enum class OwnershipType {
    INDEPENDENT,
    REQUIRES_APPROVAL;

    companion object {
        fun fromRaw(raw: String?): OwnershipType =
            entries.firstOrNull { it.name == raw } ?: INDEPENDENT
    }
}

enum class HandoffMode {
    DOORSTEP,
    GATE_HANDOFF,
    FATHALLA_BATCH;

    companion object {
        fun fromRaw(raw: String?): HandoffMode =
            entries.firstOrNull { it.name == raw } ?: DOORSTEP
    }
}

enum class PaymentMethod {
    CASH,
    INSTAPAY,
    WALLET;

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: CASH
    }
}

enum class OrderStatus {
    PENDING,
    ACCEPTED,
    PREPARING,
    READY_FOR_PICKUP,
    PICKED_UP,
    DELIVERED,
    CANCELLED;

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class ReviewTargetType {
    STORE,
    PRODUCT;

    companion object {
        fun fromRaw(raw: String?): ReviewTargetType =
            entries.firstOrNull { it.name == raw } ?: STORE
    }
}

data class DeliveryZone(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val nameRu: String,
    val distanceLabel: String,
    val deliveryFeeEgp: Double,
    val driverPayoutEgp: Double,
    val defaultHandoffMode: HandoffMode,
    val accessNoteAr: String,
    val accessNoteEn: String,
    val accessNoteRu: String
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> nameAr
        AppLanguage.EN -> nameEn
        AppLanguage.RU -> nameRu
    }

    fun localizedAccessNote(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> accessNoteAr
        AppLanguage.EN -> accessNoteEn
        AppLanguage.RU -> accessNoteRu
    }
}

data class FathallaBatchRun(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val titleRu: String,
    val departureTimeLabel: String,
    val routeAr: String,
    val routeEn: String,
    val routeRu: String,
    val batchFeeEgp: Double = 30.0,
    val capacitySpots: Int = 12
) {
    fun localizedTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> titleAr
        AppLanguage.EN -> titleEn
        AppLanguage.RU -> titleRu
    }

    fun localizedRoute(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> routeAr
        AppLanguage.EN -> routeEn
        AppLanguage.RU -> routeRu
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val language: String = AppLanguage.AR.name,
    val defaultZoneId: String = "dabaa_center",
    val preferredRole: String = WorkspaceRole.CUSTOMER.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun appLanguage(): AppLanguage = AppLanguage.fromRaw(language)
    fun role(): WorkspaceRole = WorkspaceRole.fromRaw(preferredRole)
}

@Keep
@IgnoreExtraProperties
data class Merchant(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val nameRu: String = "",
    val category: String = MerchantCategory.RESTAURANT.name,
    val ownershipType: String = OwnershipType.INDEPENDENT.name,
    val zoneId: String = "dabaa_center",
    val prepMinutes: Long = 25L,
    val commissionRate: Double = 0.10,
    val openForOrders: Boolean = true,
    val multilingualMenu: Boolean = true,
    val rating: Double = 4.6,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedName(lang: AppLanguage): String {
        if (id == "m_fathalla_km136") {
            val raw = when (lang) {
                AppLanguage.AR -> nameAr.ifBlank { nameEn }
                AppLanguage.EN -> nameEn.ifBlank { nameAr }
                AppLanguage.RU -> nameRu.ifBlank { nameEn }
            }
            if (raw.contains("رحلة") || raw.contains("Batch", ignoreCase = true) || raw.contains("рейс", ignoreCase = true)) {
                return when (lang) {
                    AppLanguage.AR -> "فتح الله ماركت"
                    AppLanguage.EN -> "Fathalla Market"
                    AppLanguage.RU -> "Супермаркет Fathalla"
                }
            }
            return raw
        }
        return when (lang) {
            AppLanguage.AR -> nameAr.ifBlank { nameEn }
            AppLanguage.EN -> nameEn.ifBlank { nameAr }
            AppLanguage.RU -> nameRu.ifBlank { nameEn }
        }
    }

    fun categoryEnum(): MerchantCategory {
        val raw = MerchantCategory.fromRaw(category)
        return if (raw == MerchantCategory.FATHALLA_BATCH) MerchantCategory.SUPERMARKET else raw
    }
    fun ownershipEnum(): OwnershipType = OwnershipType.fromRaw(ownershipType)
}

@Keep
@IgnoreExtraProperties
data class MenuItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val merchantId: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val nameRu: String = "",
    val priceEgp: Double = 0.0,
    val unitLabel: String = "",
    val available: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> nameAr.ifBlank { nameEn }
        AppLanguage.EN -> nameEn.ifBlank { nameAr }
        AppLanguage.RU -> nameRu.ifBlank { nameEn }
    }
}

@Keep
@IgnoreExtraProperties
data class DeliveryOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val merchantId: String = "",
    val merchantName: String = "",
    val zoneId: String = "",
    val zoneName: String = "",
    val handoffMode: String = HandoffMode.DOORSTEP.name,
    val paymentMethod: String = PaymentMethod.CASH.name,
    val status: String = OrderStatus.PENDING.name,
    val itemsSummary: String = "",
    val itemCount: Long = 1L,
    val subtotalEgp: Double = 0.0,
    val deliveryFeeEgp: Double = 0.0,
    val serviceFeeEgp: Double = 0.0,
    val commissionEgp: Double = 0.0,
    val driverPayoutEgp: Double = 0.0,
    val totalCustomerEgp: Double = 0.0,
    val customerNotes: String = "",
    val batchRunId: String = "",
    val ratingStars: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusEnum(): OrderStatus = OrderStatus.fromRaw(status)
    fun handoffEnum(): HandoffMode = HandoffMode.fromRaw(handoffMode)
    fun paymentEnum(): PaymentMethod = PaymentMethod.fromRaw(paymentMethod)
    fun platformRevenueEgp(): Double = commissionEgp + deliveryFeeEgp + serviceFeeEgp
    fun estimatedContributionEgp(): Double = platformRevenueEgp() - driverPayoutEgp - 8.0
}

@Keep
@IgnoreExtraProperties
data class FinanceModelConfig(
    @DocumentId val id: String = "",
    val userId: String = "",
    val scenarioName: String = "Moderate",
    val avgOrderValueEgp: Double = 250.0,
    val commissionRate: Double = 0.10,
    val deliveryFeeEgp: Double = 30.0,
    val serviceFeeEgp: Double = 5.0,
    val driverPayoutEgp: Double = 25.0,
    val variableOverheadEgp: Double = 8.0,
    val fixedMonthlyCostEgp: Double = 19000.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun revenuePerOrder(): Double = (avgOrderValueEgp * commissionRate) + deliveryFeeEgp + serviceFeeEgp
    fun directCostPerOrder(): Double = driverPayoutEgp + variableOverheadEgp
    fun contributionPerOrder(): Double = revenuePerOrder() - directCostPerOrder()
    fun breakEvenOrdersPerMonth(): Int {
        val c = contributionPerOrder()
        return if (c <= 0.0) Int.MAX_VALUE else kotlin.math.ceil(fixedMonthlyCostEgp / c).toInt()
    }
    fun breakEvenOrdersPerDay(): Double {
        val monthly = breakEvenOrdersPerMonth()
        return if (monthly == Int.MAX_VALUE) Double.POSITIVE_INFINITY else monthly / 30.0
    }
}

@Keep
@IgnoreExtraProperties
data class StoreReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val merchantId: String = "",
    val menuItemId: String = "",
    val targetType: String = ReviewTargetType.STORE.name,
    val targetName: String = "",
    val authorName: String = "",
    val ratingStars: Long = 5L,
    val comment: String = "",
    val helpfulCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun targetTypeEnum(): ReviewTargetType = ReviewTargetType.fromRaw(targetType)
}

data class CartItem(
    val menuItem: MenuItem,
    val quantity: Int
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
