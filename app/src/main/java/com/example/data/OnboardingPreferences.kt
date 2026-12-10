package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dabaaDataStore by preferencesDataStore(name = "dabaago_prefs")

data class OnboardingState(
    val completed: Boolean = false,
    val language: AppLanguage = AppLanguage.AR
)

class OnboardingPreferences(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
    }

    val stateFlow: Flow<OnboardingState> = context.dabaaDataStore.data.map { prefs ->
        OnboardingState(
            completed = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            language = AppLanguage.fromRaw(prefs[Keys.PREFERRED_LANGUAGE])
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dabaaDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_LANGUAGE] = language.name
        }
    }

    suspend fun completeOnboarding(language: AppLanguage) {
        context.dabaaDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.PREFERRED_LANGUAGE] = language.name
        }
    }
}
