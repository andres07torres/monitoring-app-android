package com.example.inframonitor.data.billing

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.inframonitor.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.entitlementDataStore: DataStore<Preferences> by preferencesDataStore(name = "entitlements")

class EntitlementManager(private val context: Context) {
    private val billingRepository = BillingRepository()

    companion object {
        val DEBUG_PRO_KEY = booleanPreferencesKey("debug_pro_enabled")
    }

    val isPro: Flow<Boolean> = context.entitlementDataStore.data.map { prefs ->
        val debugPro = prefs[DEBUG_PRO_KEY] ?: false
        if (BuildConfig.DEBUG && debugPro) {
            true
        } else {
            // Se puede combinar con el estado real de BillingRepository en producción
            false
        }
    }

    suspend fun setDebugProEnabled(enabled: Boolean) {
        context.entitlementDataStore.edit { prefs ->
            prefs[DEBUG_PRO_KEY] = enabled
        }
        billingRepository.setMockProStatus(enabled)
    }

    fun getMaxSavedServers(isPro: Boolean): Int {
        return if (isPro) Int.MAX_VALUE else 1
    }

    fun canAccessTerminal(isPro: Boolean): Boolean = isPro

    fun canExecuteDestructiveActions(isPro: Boolean): Boolean = isPro

    fun canUseBiometrics(isPro: Boolean): Boolean = isPro

    fun canReceiveRealtimePush(isPro: Boolean): Boolean = isPro
}
