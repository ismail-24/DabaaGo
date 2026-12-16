package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AppLanguage
import com.example.model.CartItem
import com.example.model.DeliveryOrder
import com.example.model.DeliveryZone
import com.example.model.FinanceModelConfig
import com.example.model.HandoffMode
import com.example.model.MenuItem
import com.example.model.Merchant
import com.example.model.OrderStatus
import com.example.model.OwnershipType
import com.example.model.PaymentMethod
import com.example.model.ReviewTargetType
import com.example.model.StoreReview
import com.example.model.UserProfile
import com.example.model.WorkspaceRole
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DabaaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Google Sign-In required before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        userDoc(userId).snapshots()
            .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error -> logFlowErrorAndRethrow(error, OperationType.GET, "users/$userId") }

    fun observeMerchants(userId: String): Flow<List<Merchant>> =
        userDoc(userId).collection("merchants").snapshots()
            .map { snap -> snap.toObjects(Merchant::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error -> logFlowErrorAndRethrow(error, OperationType.LIST, "users/$userId/merchants") }

    fun observeMenuItems(userId: String): Flow<List<MenuItem>> =
        userDoc(userId).collection("menuItems").snapshots()
            .map { snap -> snap.toObjects(MenuItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error -> logFlowErrorAndRethrow(error, OperationType.LIST, "users/$userId/menuItems") }

    fun observeOrders(userId: String): Flow<List<DeliveryOrder>> =
        userDoc(userId).collection("orders").snapshots()
            .map { snap ->
                snap.toObjects(DeliveryOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error -> logFlowErrorAndRethrow(error, OperationType.LIST, "users/$userId/orders") }

    fun observeFinanceConfig(userId: String): Flow<FinanceModelConfig?> =
        userDoc(userId).collection("financeConfig").document("active_model").snapshots()
            .map { snap -> snap.toObject(FinanceModelConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error -> logFlowErrorAndRethrow(error, OperationType.GET, "users/$userId/financeConfig/active_model") }

    fun observeReviews(userId: String): Flow<List<StoreReview>> =
        userDoc(userId).collection("reviews").snapshots()
            .map { snap ->
                snap.toObjects(StoreReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error -> logFlowErrorAndRethrow(error, OperationType.LIST, "users/$userId/reviews") }

    private fun logFlowErrorAndRethrow(error: Throwable, op: OperationType, path: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    suspend fun ensureUserBootstrapped(
        userId: String,
        displayName: String,
        initialLanguage: AppLanguage = AppLanguage.AR,
        initialZoneId: String = "dabaa_center",
        initialRole: WorkspaceRole = WorkspaceRole.CUSTOMER
    ): Result<Unit> {
        val profileRef = userDoc(userId)
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val safeZone = initialZoneId.trim().ifBlank { "dabaa_center" }.take(64)
            val safeRole = if (initialRole == WorkspaceRole.ADMIN) WorkspaceRole.CUSTOMER else initialRole
            val safeName = displayName.trim().ifBlank { "El Dabaa User" }.take(80)
            val existingProfile = profileRef.get().await()
            if (!existingProfile.exists()) {
                profileRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "language" to initialLanguage.name,
                        "defaultZoneId" to safeZone,
                        "preferredRole" to safeRole.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val existingMerchants = profileRef.collection("merchants").limit(1).get().await()
            if (existingMerchants.isEmpty) {
                val merchantBatch = db.batch()
                for (m in DabaaSeedCatalog.merchants) {
                    val ref = profileRef.collection("merchants").document(m.id)
                    merchantBatch.set(
                        ref,
                        mapOf(
                            "userId" to uid,
                            "nameAr" to m.nameAr,
                            "nameEn" to m.nameEn,
                            "nameRu" to m.nameRu,
                            "category" to m.category.name,
                            "ownershipType" to m.ownershipType.name,
                            "zoneId" to m.zoneId,
                            "prepMinutes" to m.prepMinutes,
                            "commissionRate" to m.commissionRate,
                            "openForOrders" to m.openForOrders,
                            "multilingualMenu" to m.multilingualMenu,
                            "rating" to m.rating,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                merchantBatch.commit().await()

                val catalogBatch = db.batch()
                for (item in DabaaSeedCatalog.menuItems) {
                    val ref = profileRef.collection("menuItems").document(item.id)
                    catalogBatch.set(
                        ref,
                        mapOf(
                            "userId" to uid,
                            "merchantId" to item.merchantId,
                            "nameAr" to item.nameAr,
                            "nameEn" to item.nameEn,
                            "nameRu" to item.nameRu,
                            "priceEgp" to item.priceEgp,
                            "unitLabel" to item.unitLabel,
                            "available" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val financeRef = profileRef.collection("financeConfig").document("active_model")
                catalogBatch.set(
                    financeRef,
                    mapOf(
                        "userId" to uid,
                        "scenarioName" to "Moderate",
                        "avgOrderValueEgp" to 250.0,
                        "commissionRate" to 0.10,
                        "deliveryFeeEgp" to 30.0,
                        "serviceFeeEgp" to 5.0,
                        "driverPayoutEgp" to 25.0,
                        "variableOverheadEgp" to 8.0,
                        "fixedMonthlyCostEgp" to 19000.0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                catalogBatch.commit().await()
            } else {
                val newCityKitchenSnap = profileRef.collection("merchants").document("m_new_city_kitchen").get().await()
                if (!newCityKitchenSnap.exists()) {
                    val newIds = setOf("m_new_city_kitchen", "m_new_city_pharmacy")
                    val extraMerchants = DabaaSeedCatalog.merchants.filter { it.id in newIds }
                    if (extraMerchants.isNotEmpty()) {
                        val mBatch = db.batch()
                        for (m in extraMerchants) {
                            val ref = profileRef.collection("merchants").document(m.id)
                            mBatch.set(
                                ref,
                                mapOf(
                                    "userId" to uid,
                                    "nameAr" to m.nameAr,
                                    "nameEn" to m.nameEn,
                                    "nameRu" to m.nameRu,
                                    "category" to m.category.name,
                                    "ownershipType" to m.ownershipType.name,
                                    "zoneId" to m.zoneId,
                                    "prepMinutes" to m.prepMinutes,
                                    "commissionRate" to m.commissionRate,
                                    "openForOrders" to m.openForOrders,
                                    "multilingualMenu" to m.multilingualMenu,
                                    "rating" to m.rating,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                        mBatch.commit().await()

                        val extraItems = DabaaSeedCatalog.menuItems.filter { it.merchantId in newIds }
                        if (extraItems.isNotEmpty()) {
                            val iBatch = db.batch()
                            for (item in extraItems) {
                                val ref = profileRef.collection("menuItems").document(item.id)
                                iBatch.set(
                                    ref,
                                    mapOf(
                                        "userId" to uid,
                                        "merchantId" to item.merchantId,
                                        "nameAr" to item.nameAr,
                                        "nameEn" to item.nameEn,
                                        "nameRu" to item.nameRu,
                                        "priceEgp" to item.priceEgp,
                                        "unitLabel" to item.unitLabel,
                                        "available" to true,
                                        "createdAt" to FieldValue.serverTimestamp(),
                                        "updatedAt" to FieldValue.serverTimestamp()
                                    )
                                )
                            }
                            iBatch.commit().await()
                        }
                    }
                }
            }

            val existingReviews = profileRef.collection("reviews").limit(1).get().await()
            if (existingReviews.isEmpty) {
                val reviewBatch = db.batch()
                for (rev in DabaaSeedCatalog.reviews) {
                    val ref = profileRef.collection("reviews").document(rev.id)
                    reviewBatch.set(
                        ref,
                        mapOf(
                            "userId" to uid,
                            "merchantId" to rev.merchantId,
                            "menuItemId" to rev.menuItemId,
                            "targetType" to rev.targetType.name,
                            "targetName" to rev.targetName.take(100),
                            "authorName" to rev.authorName.take(80),
                            "ratingStars" to rev.ratingStars,
                            "comment" to rev.comment.take(400),
                            "helpfulCount" to 0L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                reviewBatch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profileRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(
        userId: String,
        language: AppLanguage? = null,
        defaultZoneId: String? = null,
        preferredRole: WorkspaceRole? = null,
        displayName: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "User mismatch." }
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            if (language != null) updates["language"] = language.name
            if (!defaultZoneId.isNullOrBlank()) updates["defaultZoneId"] = defaultZoneId.trim().take(64)
            if (preferredRole != null && preferredRole != WorkspaceRole.ADMIN) {
                updates["preferredRole"] = preferredRole.name
            }
            if (!displayName.isNullOrBlank()) {
                updates["displayName"] = displayName.trim().take(80)
            }
            userDoc(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMerchantOpen(userId: String, merchantId: String, openForOrders: Boolean): Result<Unit> {
        val path = "users/$userId/merchants/$merchantId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(merchantId.isNotBlank())
            userDoc(uid).collection("merchants").document(merchantId).update(
                mapOf(
                    "openForOrders" to openForOrders,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMerchantApproval(userId: String, merchantId: String, approved: Boolean): Result<Unit> {
        val path = "users/$userId/merchants/$merchantId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val ownership = if (approved) OwnershipType.INDEPENDENT.name else OwnershipType.REQUIRES_APPROVAL.name
            userDoc(uid).collection("merchants").document(merchantId).update(
                mapOf(
                    "ownershipType" to ownership,
                    "openForOrders" to approved,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addMenuItem(
        userId: String,
        merchantId: String,
        nameAr: String,
        nameEn: String,
        nameRu: String,
        priceEgp: Double,
        unitLabel: String
    ): Result<Unit> {
        val path = "users/$userId/menuItems"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanAr = nameAr.trim().take(100)
            val cleanEn = nameEn.trim().ifBlank { cleanAr }.take(100)
            val cleanRu = nameRu.trim().ifBlank { cleanEn }.take(100)
            val cleanUnit = unitLabel.trim().ifBlank { "unit" }.take(40)
            require(cleanAr.isNotEmpty()) { "Item name required" }
            require(priceEgp in 1.0..100000.0) { "Price must be 1..100000 EGP" }

            val docRef = userDoc(uid).collection("menuItems").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "merchantId" to merchantId,
                    "nameAr" to cleanAr,
                    "nameEn" to cleanEn,
                    "nameRu" to cleanRu,
                    "priceEgp" to priceEgp,
                    "unitLabel" to cleanUnit,
                    "available" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleMenuItemAvailable(userId: String, itemId: String, available: Boolean): Result<Unit> {
        val path = "users/$userId/menuItems/$itemId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            userDoc(uid).collection("menuItems").document(itemId).update(
                mapOf(
                    "available" to available,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMenuItem(
        userId: String,
        itemId: String,
        nameAr: String,
        nameEn: String,
        nameRu: String,
        priceEgp: Double,
        unitLabel: String,
        available: Boolean
    ): Result<Unit> {
        val path = "users/$userId/menuItems/$itemId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanAr = nameAr.trim().take(100)
            val cleanEn = nameEn.trim().ifBlank { cleanAr }.take(100)
            val cleanRu = nameRu.trim().ifBlank { cleanEn }.take(100)
            val cleanUnit = unitLabel.trim().ifBlank { "unit" }.take(40)
            require(cleanAr.isNotEmpty()) { "Item name required" }
            require(priceEgp in 1.0..100000.0) { "Price must be 1..100000 EGP" }

            userDoc(uid).collection("menuItems").document(itemId).update(
                mapOf(
                    "nameAr" to cleanAr,
                    "nameEn" to cleanEn,
                    "nameRu" to cleanRu,
                    "priceEgp" to priceEgp,
                    "unitLabel" to cleanUnit,
                    "available" to available,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMenuItem(userId: String, itemId: String): Result<Unit> {
        val path = "users/$userId/menuItems/$itemId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            userDoc(uid).collection("menuItems").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun placeOrder(
        userId: String,
        merchant: Merchant,
        zone: DeliveryZone,
        cartItems: List<CartItem>,
        handoffMode: HandoffMode,
        paymentMethod: PaymentMethod,
        customerNotes: String,
        lang: AppLanguage,
        batchRunId: String = ""
    ): Result<String> {
        val path = "users/$userId/orders"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(cartItems.isNotEmpty()) { "Cart is empty" }
            require(merchant.openForOrders && merchant.ownershipEnum() == OwnershipType.INDEPENDENT) {
                "Merchant not active for orders"
            }

            val cleanBatchId = batchRunId.trim().take(60)
            val batchRun = if (cleanBatchId.isNotEmpty()) DabaaSeedCatalog.batchRunById(cleanBatchId) else null
            val effectiveHandoff = if (batchRun != null) HandoffMode.FATHALLA_BATCH else handoffMode
            val subtotal = cartItems.sumOf { it.menuItem.priceEgp * it.quantity }.coerceAtLeast(1.0)
            val deliveryFee = batchRun?.batchFeeEgp ?: zone.deliveryFeeEgp
            val serviceFee = 5.0
            val commission = subtotal * merchant.commissionRate
            val driverPayout = if (batchRun != null) zone.driverPayoutEgp.coerceAtLeast(25.0) else zone.driverPayoutEgp
            val totalCustomer = subtotal + deliveryFee + serviceFee
            val itemCount = cartItems.sumOf { it.quantity }.toLong().coerceIn(1L, 100L)
            val summary = cartItems.joinToString(", ") {
                "${it.quantity}x ${it.menuItem.localizedName(lang)}"
            }.take(600)

            val orderRef = userDoc(uid).collection("orders").document()
            orderRef.set(
                mapOf(
                    "userId" to uid,
                    "merchantId" to merchant.id,
                    "merchantName" to merchant.localizedName(lang).take(100),
                    "zoneId" to zone.id,
                    "zoneName" to zone.localizedName(lang).take(100),
                    "handoffMode" to effectiveHandoff.name,
                    "paymentMethod" to paymentMethod.name,
                    "status" to OrderStatus.PENDING.name,
                    "itemsSummary" to summary,
                    "itemCount" to itemCount,
                    "subtotalEgp" to subtotal,
                    "deliveryFeeEgp" to deliveryFee,
                    "serviceFeeEgp" to serviceFee,
                    "commissionEgp" to commission,
                    "driverPayoutEgp" to driverPayout,
                    "totalCustomerEgp" to totalCustomer,
                    "customerNotes" to customerNotes.trim().take(300),
                    "batchRunId" to cleanBatchId,
                    "ratingStars" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(orderRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun advanceOrderStatus(userId: String, orderId: String, nextStatus: OrderStatus): Result<Unit> {
        val path = "users/$userId/orders/$orderId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            userDoc(uid).collection("orders").document(orderId).update(
                mapOf(
                    "status" to nextStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun rateOrder(userId: String, orderId: String, stars: Int): Result<Unit> {
        val path = "users/$userId/orders/$orderId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val clamped = stars.coerceIn(1, 5).toLong()
            userDoc(uid).collection("orders").document(orderId).update(
                mapOf(
                    "ratingStars" to clamped,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveFinanceConfig(
        userId: String,
        scenarioName: String,
        avgOrderValueEgp: Double,
        commissionRate: Double,
        deliveryFeeEgp: Double,
        serviceFeeEgp: Double,
        driverPayoutEgp: Double,
        variableOverheadEgp: Double,
        fixedMonthlyCostEgp: Double
    ): Result<Unit> {
        val path = "users/$userId/financeConfig/active_model"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            userDoc(uid).collection("financeConfig").document("active_model").update(
                mapOf(
                    "scenarioName" to scenarioName.trim().ifBlank { "Custom" }.take(40),
                    "avgOrderValueEgp" to avgOrderValueEgp.coerceIn(50.0, 5000.0),
                    "commissionRate" to commissionRate.coerceIn(0.0, 0.35),
                    "deliveryFeeEgp" to deliveryFeeEgp.coerceIn(0.0, 500.0),
                    "serviceFeeEgp" to serviceFeeEgp.coerceIn(0.0, 100.0),
                    "driverPayoutEgp" to driverPayoutEgp.coerceIn(0.0, 500.0),
                    "variableOverheadEgp" to variableOverheadEgp.coerceIn(0.0, 100.0),
                    "fixedMonthlyCostEgp" to fixedMonthlyCostEgp.coerceIn(0.0, 500000.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitReview(
        userId: String,
        merchantId: String,
        menuItemId: String,
        targetType: ReviewTargetType,
        targetName: String,
        authorName: String,
        stars: Int,
        comment: String
    ): Result<Unit> {
        val path = "users/$userId/reviews"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "User mismatch." }
            require(merchantId.isNotBlank()) { "Merchant ID required" }
            val cleanMenuItemId = if (targetType == ReviewTargetType.STORE) "" else menuItemId.trim()
            if (targetType == ReviewTargetType.PRODUCT) {
                require(cleanMenuItemId.isNotBlank()) { "Menu item ID required for product review" }
            }
            val cleanComment = comment.trim().take(400)
            require(cleanComment.isNotEmpty()) { "Comment cannot be empty" }
            val cleanTarget = targetName.trim().ifBlank { "Store" }.take(100)
            val cleanAuthor = authorName.trim().ifBlank { "El Dabaa User" }.take(80)
            val clampedStars = stars.coerceIn(1, 5).toLong()

            val reviewRef = userDoc(uid).collection("reviews").document()
            reviewRef.set(
                mapOf(
                    "userId" to uid,
                    "merchantId" to merchantId,
                    "menuItemId" to cleanMenuItemId,
                    "targetType" to targetType.name,
                    "targetName" to cleanTarget,
                    "authorName" to cleanAuthor,
                    "ratingStars" to clampedStars,
                    "comment" to cleanComment,
                    "helpfulCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            recalculateMerchantRating(uid, merchantId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markReviewHelpful(userId: String, reviewId: String): Result<Unit> {
        val path = "users/$userId/reviews/$reviewId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(reviewId.isNotBlank())
            userDoc(uid).collection("reviews").document(reviewId).update(
                mapOf(
                    "helpfulCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReview(userId: String, reviewId: String, merchantId: String): Result<Unit> {
        val path = "users/$userId/reviews/$reviewId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(reviewId.isNotBlank())
            userDoc(uid).collection("reviews").document(reviewId).delete().await()
            recalculateMerchantRating(uid, merchantId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun recalculateMerchantRating(uid: String, merchantId: String) {
        val snap = userDoc(uid).collection("reviews")
            .whereEqualTo("merchantId", merchantId)
            .get()
            .await()
        val ratings = snap.documents.mapNotNull { (it.get("ratingStars") as? Number)?.toDouble() }
        if (ratings.isNotEmpty()) {
            val avg = ((ratings.average() * 10.0).let { kotlin.math.round(it) } / 10.0).coerceIn(1.0, 5.0)
            userDoc(uid).collection("merchants").document(merchantId).update(
                mapOf(
                    "rating" to avg,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }
}
