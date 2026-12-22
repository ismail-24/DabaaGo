package com.example.data

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.WorkspaceRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dabaaDataStore by preferencesDataStore(
    name = "dabaago_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        fun fromRaw(raw: String?): AppThemeMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

data class OnboardingState(
    val completed: Boolean = false,
    val language: AppLanguage = AppLanguage.AR,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val selectedAccountType: WorkspaceRole? = null,
    val defaultZoneId: String = "dabaa_center",
    val customDisplayName: String = "",
    val hasPendingSetup: Boolean = false,
    val orderNotificationsEnabled: Boolean = true
)

class OnboardingPreferences(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SELECTED_ACCOUNT_TYPE = stringPreferencesKey("selected_account_type")
        val DEFAULT_ZONE_ID = stringPreferencesKey("default_zone_id")
        val CUSTOM_DISPLAY_NAME = stringPreferencesKey("custom_display_name")
        val HAS_PENDING_SETUP = booleanPreferencesKey("has_pending_setup")
        val ORDER_NOTIFICATIONS_ENABLED = booleanPreferencesKey("order_notifications_enabled")
    }

    val stateFlow: Flow<OnboardingState> = context.dabaaDataStore.data.map { prefs ->
        val rawRole = prefs[Keys.SELECTED_ACCOUNT_TYPE]
        val parsedRole = when (rawRole) {
            WorkspaceRole.CUSTOMER.name -> WorkspaceRole.CUSTOMER
            WorkspaceRole.MERCHANT.name -> WorkspaceRole.MERCHANT
            WorkspaceRole.DRIVER.name -> WorkspaceRole.DRIVER
            else -> null
        }
        OnboardingState(
            completed = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            language = AppLanguage.fromRaw(prefs[Keys.PREFERRED_LANGUAGE]),
            themeMode = AppThemeMode.fromRaw(prefs[Keys.THEME_MODE]),
            selectedAccountType = parsedRole,
            defaultZoneId = prefs[Keys.DEFAULT_ZONE_ID] ?: "dabaa_center",
            customDisplayName = prefs[Keys.CUSTOM_DISPLAY_NAME] ?: "",
            hasPendingSetup = prefs[Keys.HAS_PENDING_SETUP] ?: false,
            orderNotificationsEnabled = prefs[Keys.ORDER_NOTIFICATIONS_ENABLED] ?: true
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dabaaDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_LANGUAGE] = language.name
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dabaaDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setAccountType(role: WorkspaceRole?) {
        context.dabaaDataStore.edit { prefs ->
            if (role == null || role == WorkspaceRole.ADMIN) {
                prefs.remove(Keys.SELECTED_ACCOUNT_TYPE)
            } else {
                prefs[Keys.SELECTED_ACCOUNT_TYPE] = role.name
            }
        }
    }

    suspend fun saveAuthSetupDraft(
        role: WorkspaceRole?,
        defaultZoneId: String,
        customDisplayName: String,
        markPendingSetup: Boolean
    ) {
        context.dabaaDataStore.edit { prefs ->
            if (role != null && role != WorkspaceRole.ADMIN) {
                prefs[Keys.SELECTED_ACCOUNT_TYPE] = role.name
            }
            prefs[Keys.DEFAULT_ZONE_ID] = defaultZoneId.ifBlank { "dabaa_center" }
            prefs[Keys.CUSTOM_DISPLAY_NAME] = customDisplayName.trim().take(80)
            prefs[Keys.HAS_PENDING_SETUP] = markPendingSetup
        }
    }

    suspend fun clearPendingSetup() {
        context.dabaaDataStore.edit { prefs ->
            prefs[Keys.HAS_PENDING_SETUP] = false
        }
    }

    suspend fun completeOnboarding(language: AppLanguage) {
        context.dabaaDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.PREFERRED_LANGUAGE] = language.name
        }
    }

    suspend fun setOrderNotificationsEnabled(enabled: Boolean) {
        context.dabaaDataStore.edit { prefs ->
            prefs[Keys.ORDER_NOTIFICATIONS_ENABLED] = enabled
        }
    }
}
