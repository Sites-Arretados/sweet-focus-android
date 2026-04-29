package com.xiloapps.sweetfocus.data.premium

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.json.JSONObject

interface PremiumSubscriptionStore {
    fun getSnapshot(): PremiumEntitlementSnapshot?
    fun setSnapshot(snapshot: PremiumEntitlementSnapshot)
    fun clearSnapshot()
}

class SharedPreferencesPremiumSubscriptionStore(context: Context) : PremiumSubscriptionStore {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun getSnapshot(): PremiumEntitlementSnapshot? {
        val raw = preferences.getString(KEY_SNAPSHOT, null) ?: return null
        return runCatching { PremiumSubscriptionSerializer.fromJson(raw) }.getOrNull()
    }

    override fun setSnapshot(snapshot: PremiumEntitlementSnapshot) {
        preferences.edit(commit = true) {
            putString(KEY_SNAPSHOT, PremiumSubscriptionSerializer.toJson(snapshot))
        }
    }

    override fun clearSnapshot() {
        preferences.edit(commit = true) {
            remove(KEY_SNAPSHOT)
        }
    }

    companion object {
        private const val PREFERENCES_NAME = "sweet_focus_premium_subscription"
        private const val KEY_SNAPSHOT = "snapshot"
    }
}

internal object PremiumSubscriptionSerializer {
    private const val KEY_STATUS = "status"
    private const val KEY_PRODUCT_ID = "productId"
    private const val KEY_PURCHASE_TOKEN = "purchaseToken"
    private const val KEY_LAST_UPDATED_AT_MILLIS = "lastUpdatedAtMillis"
    private const val KEY_LAST_REFRESH_AT_MILLIS = "lastRefreshAtMillis"
    private const val KEY_PRODUCT_TITLE = "productTitle"
    private const val KEY_FORMATTED_PRICE = "formattedPrice"
    private const val KEY_IS_ACKNOWLEDGED = "isAcknowledged"

    fun toJson(snapshot: PremiumEntitlementSnapshot): String {
        return JSONObject()
            .put(KEY_STATUS, snapshot.status.name)
            .put(KEY_PRODUCT_ID, snapshot.productId)
            .put(KEY_PURCHASE_TOKEN, snapshot.purchaseToken)
            .put(KEY_LAST_UPDATED_AT_MILLIS, snapshot.lastUpdatedAtMillis)
            .put(KEY_LAST_REFRESH_AT_MILLIS, snapshot.lastRefreshAtMillis)
            .put(KEY_PRODUCT_TITLE, snapshot.productTitle)
            .put(KEY_FORMATTED_PRICE, snapshot.formattedPrice)
            .put(KEY_IS_ACKNOWLEDGED, snapshot.isAcknowledged)
            .toString()
    }

    fun fromJson(raw: String): PremiumEntitlementSnapshot {
        val json = JSONObject(raw)
        return PremiumEntitlementSnapshot(
            status = PremiumEntitlementStatus.valueOf(json.getString(KEY_STATUS)),
            productId = json.getStringOrNull(KEY_PRODUCT_ID),
            purchaseToken = json.getStringOrNull(KEY_PURCHASE_TOKEN),
            lastUpdatedAtMillis = json.getLong(KEY_LAST_UPDATED_AT_MILLIS),
            lastRefreshAtMillis = json.getLong(KEY_LAST_REFRESH_AT_MILLIS),
            productTitle = json.getStringOrNull(KEY_PRODUCT_TITLE),
            formattedPrice = json.getStringOrNull(KEY_FORMATTED_PRICE),
            isAcknowledged = json.getBoolean(KEY_IS_ACKNOWLEDGED)
        )
    }

    private fun JSONObject.getStringOrNull(name: String): String? {
        if (!has(name) || isNull(name)) {
            return null
        }
        return getString(name)
    }
}

