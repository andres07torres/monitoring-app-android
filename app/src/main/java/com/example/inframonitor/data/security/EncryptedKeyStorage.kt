package com.example.inframonitor.data.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class EncryptedKeyStorage(context: Context) {
    private val prefs: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                "secure_server_keys",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            context.getSharedPreferences("secure_server_keys_fallback", Context.MODE_PRIVATE)
        }
    }

    fun saveApiKey(serverId: String, apiKey: String) {
        try {
            prefs.edit().putString(serverId, apiKey).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getApiKey(serverId: String): String? {
        return try {
            prefs.getString(serverId, null)
        } catch (e: Exception) {
            null
        }
    }

    fun removeApiKey(serverId: String) {
        try {
            prefs.edit().remove(serverId).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clearAll() {
        try {
            prefs.edit().clear().apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
