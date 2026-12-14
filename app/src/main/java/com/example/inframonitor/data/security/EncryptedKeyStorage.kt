package com.example.inframonitor.data.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class EncryptedKeyStorage(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "secure_server_keys",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveApiKey(serverId: String, apiKey: String) {
        prefs.edit().putString(serverId, apiKey).apply()
    }

    fun getApiKey(serverId: String): String? {
        return prefs.getString(serverId, null)
    }

    fun removeApiKey(serverId: String) {
        prefs.edit().remove(serverId).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
