package com.example.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CartItem
import com.example.model.DeliveryOrder
import com.example.model.MenuItem
import com.example.model.Merchant
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.localCacheDataStore by preferencesDataStore(
    name = "dabaago_local_cache",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

data class CachedCartState(
    val merchant: Merchant,
    val items: List<CartItem>,
    val selectedBatchRunId: String? = null,
    val selectedZoneId: String? = null,
    val savedAtMillis: Long = 0L
)

class DabaaLocalStorage(private val context: Context) {

    private fun cartKey(userId: String) = stringPreferencesKey("cart_json_${safeUid(userId)}")
    private fun recentOrdersKey(userId: String) = stringPreferencesKey("recent_orders_json_${safeUid(userId)}")
    private fun ordersSyncedAtKey(userId: String) = longPreferencesKey("recent_orders_synced_at_${safeUid(userId)}")

    private fun safeUid(userId: String): String =
        userId.trim().replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "guest" }

    suspend fun saveCart(
        userId: String,
        merchant: Merchant?,
        items: List<CartItem>,
        selectedBatchRunId: String?,
        selectedZoneId: String?
    ) {
        try {
            val key = cartKey(userId)
            if (merchant == null || items.isEmpty()) {
                context.localCacheDataStore.edit { prefs ->
                    prefs.remove(key)
                }
                return
            }

            val root = JSONObject().apply {
                put("savedAtMillis", System.currentTimeMillis())
                put("selectedBatchRunId", selectedBatchRunId ?: "")
                put("selectedZoneId", selectedZoneId ?: "")
                put("merchant", merchantToJson(merchant))
                put("items", JSONArray().apply {
                    items.forEach { ci ->
                        put(
                            JSONObject().apply {
                                put("quantity", ci.quantity)
                                put("menuItem", menuItemToJson(ci.menuItem))
                            }
                        )
                    }
                })
            }

            context.localCacheDataStore.edit { prefs ->
                prefs[key] = root.toString()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("DabaaLocalStorage", "Failed to save cart locally", e)
        }
    }

    suspend fun loadCart(userId: String): CachedCartState? {
        return try {
            val prefs = context.localCacheDataStore.data
                .catch { emit(emptyPreferences()) }
                .first()
            val raw = prefs[cartKey(userId)] ?: return null
            parseCachedCart(raw)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("DabaaLocalStorage", "Failed to load cached cart", e)
            null
        }
    }

    suspend fun clearCart(userId: String) {
        try {
            context.localCacheDataStore.edit { prefs ->
                prefs.remove(cartKey(userId))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("DabaaLocalStorage", "Failed to clear cached cart", e)
        }
    }

    suspend fun saveRecentOrders(userId: String, orders: List<DeliveryOrder>) {
        try {
            val capped = orders.take(MAX_CACHED_ORDERS)
            val arr = JSONArray().apply {
                capped.forEach { put(orderToJson(it)) }
            }
            context.localCacheDataStore.edit { prefs ->
                prefs[recentOrdersKey(userId)] = arr.toString()
                prefs[ordersSyncedAtKey(userId)] = System.currentTimeMillis()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("DabaaLocalStorage", "Failed to save recent orders locally", e)
        }
    }

    suspend fun loadRecentOrders(userId: String): List<DeliveryOrder> {
        return try {
            val prefs = context.localCacheDataStore.data
                .catch { emit(emptyPreferences()) }
                .first()
            val raw = prefs[recentOrdersKey(userId)] ?: return emptyList()
            parseOrders(raw)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("DabaaLocalStorage", "Failed to load recent orders locally", e)
            emptyList()
        }
    }

    fun observeRecentOrders(userId: String): Flow<List<DeliveryOrder>> {
        val key = recentOrdersKey(userId)
        return context.localCacheDataStore.data
            .catch { emit(emptyPreferences()) }
            .map { prefs ->
                val raw = prefs[key] ?: return@map emptyList()
                runCatching { parseOrders(raw) }.getOrDefault(emptyList())
            }
    }

    private fun parseCachedCart(raw: String): CachedCartState? {
        val root = JSONObject(raw)
        val merchantObj = root.optJSONObject("merchant") ?: return null
        val merchant = jsonToMerchant(merchantObj)
        if (merchant.id.isBlank()) return null

        val itemsArr = root.optJSONArray("items") ?: return null
        val items = buildList {
            for (i in 0 until itemsArr.length()) {
                val entry = itemsArr.optJSONObject(i) ?: continue
                val qty = entry.optInt("quantity", 0)
                val itemObj = entry.optJSONObject("menuItem") ?: continue
                if (qty > 0) {
                    val menuItem = jsonToMenuItem(itemObj)
                    if (menuItem.id.isNotBlank()) {
                        add(CartItem(menuItem = menuItem, quantity = qty))
                    }
                }
            }
        }
        if (items.isEmpty()) return null

        val batchId = root.optString("selectedBatchRunId", "").takeIf { it.isNotBlank() }
        val zoneId = root.optString("selectedZoneId", "").takeIf { it.isNotBlank() }
        val savedAt = root.optLong("savedAtMillis", 0L)
        return CachedCartState(
            merchant = merchant,
            items = items,
            selectedBatchRunId = batchId,
            selectedZoneId = zoneId,
            savedAtMillis = savedAt
        )
    }

    private fun parseOrders(raw: String): List<DeliveryOrder> {
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val order = jsonToOrder(obj)
                if (order.id.isNotBlank()) {
                    add(order)
                }
            }
        }
    }

    private fun merchantToJson(m: Merchant): JSONObject = JSONObject().apply {
        put("id", m.id)
        put("userId", m.userId)
        put("nameAr", m.nameAr)
        put("nameEn", m.nameEn)
        put("nameRu", m.nameRu)
        put("category", m.category)
        put("ownershipType", m.ownershipType)
        put("zoneId", m.zoneId)
        put("prepMinutes", m.prepMinutes)
        put("commissionRate", m.commissionRate)
        put("openForOrders", m.openForOrders)
        put("multilingualMenu", m.multilingualMenu)
        put("rating", m.rating)
    }

    private fun jsonToMerchant(o: JSONObject): Merchant = Merchant(
        id = o.optString("id", ""),
        userId = o.optString("userId", ""),
        nameAr = o.optString("nameAr", ""),
        nameEn = o.optString("nameEn", ""),
        nameRu = o.optString("nameRu", ""),
        category = o.optString("category", ""),
        ownershipType = o.optString("ownershipType", ""),
        zoneId = o.optString("zoneId", "dabaa_center"),
        prepMinutes = o.optLong("prepMinutes", 25L),
        commissionRate = o.optDouble("commissionRate", 0.10),
        openForOrders = o.optBoolean("openForOrders", true),
        multilingualMenu = o.optBoolean("multilingualMenu", true),
        rating = o.optDouble("rating", 4.6)
    )

    private fun menuItemToJson(item: MenuItem): JSONObject = JSONObject().apply {
        put("id", item.id)
        put("userId", item.userId)
        put("merchantId", item.merchantId)
        put("nameAr", item.nameAr)
        put("nameEn", item.nameEn)
        put("nameRu", item.nameRu)
        put("priceEgp", item.priceEgp)
        put("unitLabel", item.unitLabel)
        put("available", item.available)
    }

    private fun jsonToMenuItem(o: JSONObject): MenuItem = MenuItem(
        id = o.optString("id", ""),
        userId = o.optString("userId", ""),
        merchantId = o.optString("merchantId", ""),
        nameAr = o.optString("nameAr", ""),
        nameEn = o.optString("nameEn", ""),
        nameRu = o.optString("nameRu", ""),
        priceEgp = o.optDouble("priceEgp", 0.0),
        unitLabel = o.optString("unitLabel", ""),
        available = o.optBoolean("available", true)
    )

    private fun orderToJson(order: DeliveryOrder): JSONObject = JSONObject().apply {
        put("id", order.id)
        put("userId", order.userId)
        put("merchantId", order.merchantId)
        put("merchantName", order.merchantName)
        put("zoneId", order.zoneId)
        put("zoneName", order.zoneName)
        put("handoffMode", order.handoffMode)
        put("paymentMethod", order.paymentMethod)
        put("status", order.status)
        put("itemsSummary", order.itemsSummary)
        put("itemCount", order.itemCount)
        put("subtotalEgp", order.subtotalEgp)
        put("deliveryFeeEgp", order.deliveryFeeEgp)
        put("serviceFeeEgp", order.serviceFeeEgp)
        put("commissionEgp", order.commissionEgp)
        put("driverPayoutEgp", order.driverPayoutEgp)
        put("totalCustomerEgp", order.totalCustomerEgp)
        put("customerNotes", order.customerNotes)
        put("batchRunId", order.batchRunId)
        put("ratingStars", order.ratingStars)
        put("createdAtSeconds", order.createdAt?.seconds ?: 0L)
        put("updatedAtSeconds", order.updatedAt?.seconds ?: 0L)
    }

    private fun jsonToOrder(o: JSONObject): DeliveryOrder {
        val createdSec = o.optLong("createdAtSeconds", 0L)
        val updatedSec = o.optLong("updatedAtSeconds", 0L)
        return DeliveryOrder(
            id = o.optString("id", ""),
            userId = o.optString("userId", ""),
            merchantId = o.optString("merchantId", ""),
            merchantName = o.optString("merchantName", ""),
            zoneId = o.optString("zoneId", ""),
            zoneName = o.optString("zoneName", ""),
            handoffMode = o.optString("handoffMode", ""),
            paymentMethod = o.optString("paymentMethod", ""),
            status = o.optString("status", ""),
            itemsSummary = o.optString("itemsSummary", ""),
            itemCount = o.optLong("itemCount", 1L),
            subtotalEgp = o.optDouble("subtotalEgp", 0.0),
            deliveryFeeEgp = o.optDouble("deliveryFeeEgp", 0.0),
            serviceFeeEgp = o.optDouble("serviceFeeEgp", 0.0),
            commissionEgp = o.optDouble("commissionEgp", 0.0),
            driverPayoutEgp = o.optDouble("driverPayoutEgp", 0.0),
            totalCustomerEgp = o.optDouble("totalCustomerEgp", 0.0),
            customerNotes = o.optString("customerNotes", ""),
            batchRunId = o.optString("batchRunId", ""),
            ratingStars = o.optLong("ratingStars", 0L),
            createdAt = if (createdSec > 0L) Timestamp(createdSec, 0) else null,
            updatedAt = if (updatedSec > 0L) Timestamp(updatedSec, 0) else null
        )
    }

    companion object {
        private const val MAX_CACHED_ORDERS = 25
    }
}
