package com.example.inframonitor.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.inframonitor.data.models.ServerConfig
import com.example.inframonitor.data.security.EncryptedKeyStorage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.serverDataStore: DataStore<Preferences> by preferencesDataStore(name = "server_settings")

data class ServerConfigMetadata(
    val id: String,
    val alias: String,
    val url: String,
    val lastSeen: Long = System.currentTimeMillis(),
    val isCurrent: Boolean = false
)

class ServerManager(private val context: Context) {
    private val encryptedKeyStorage = EncryptedKeyStorage(context)
    private val gson = Gson()

    companion object {
        val SERVERS_JSON_KEY = stringPreferencesKey("servers_metadata_json")
        val CURRENT_SERVER_ID_KEY = stringPreferencesKey("current_server_id")
        
        // Legacy keys for migration
        val LEGACY_SERVER_URL_KEY = stringPreferencesKey("server_url")
        val LEGACY_API_KEY_KEY = stringPreferencesKey("api_key")
    }

    val servers: Flow<List<ServerConfig>> = context.serverDataStore.data.map { preferences ->
        val json = preferences[SERVERS_JSON_KEY]
        val currentId = preferences[CURRENT_SERVER_ID_KEY]
        
        if (json.isNullOrBlank()) {
            emptyList()
        } else {
            try {
                val type = object : TypeToken<List<ServerConfigMetadata>>() {}.type
                val metadataList: List<ServerConfigMetadata> = gson.fromJson(json, type) ?: emptyList()
                metadataList.map { meta ->
                    val apiKey = encryptedKeyStorage.getApiKey(meta.id) ?: ""
                    val active = if (!currentId.isNullOrBlank()) (meta.id == currentId) else meta.isCurrent
                    ServerConfig(
                        id = meta.id,
                        alias = meta.alias,
                        url = meta.url,
                        apiKey = apiKey,
                        lastSeen = meta.lastSeen,
                        isCurrent = active
                    )
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    val currentServer: Flow<ServerConfig?> = servers.map { list ->
        list.find { it.isCurrent } ?: list.firstOrNull()
    }

    suspend fun initAndMigrateIfNeeded() {
        val prefs = context.serverDataStore.data.first()
        val currentJson = prefs[SERVERS_JSON_KEY]
        
        if (currentJson.isNullOrBlank()) {
            val legacyUrl = prefs[LEGACY_SERVER_URL_KEY] ?: SettingsManager(context).serverUrl.first()
            val legacyApiKey = prefs[LEGACY_API_KEY_KEY] ?: SettingsManager(context).apiKey.first()

            if (!legacyUrl.isNullOrBlank()) {
                val newId = UUID.randomUUID().toString()
                val server = ServerConfig(
                    id = newId,
                    alias = "Servidor Principal",
                    url = sanitizeUrl(legacyUrl),
                    apiKey = legacyApiKey ?: "",
                    isCurrent = true
                )
                saveServer(server)
            }
        }
    }

    suspend fun saveServer(server: ServerConfig): ServerConfig {
        val sanitizedUrl = sanitizeUrl(server.url)
        val finalServer = server.copy(url = sanitizedUrl)
        
        encryptedKeyStorage.saveApiKey(finalServer.id, finalServer.apiKey)

        context.serverDataStore.edit { preferences ->
            val json = preferences[SERVERS_JSON_KEY]
            val type = object : TypeToken<List<ServerConfigMetadata>>() {}.type
            val existing: MutableList<ServerConfigMetadata> = if (!json.isNullOrBlank()) {
                try { gson.fromJson(json, type) ?: mutableListOf() } catch (e: Exception) { mutableListOf() }
            } else mutableListOf()

            if (finalServer.isCurrent) {
                for (i in existing.indices) {
                    existing[i] = existing[i].copy(isCurrent = false)
                }
            }

            val existingIndex = existing.indexOfFirst { it.id == finalServer.id }
            val meta = ServerConfigMetadata(
                id = finalServer.id,
                alias = finalServer.alias.ifBlank { "Servidor" },
                url = finalServer.url,
                lastSeen = finalServer.lastSeen,
                isCurrent = finalServer.isCurrent
            )

            if (existingIndex >= 0) {
                existing[existingIndex] = meta
            } else {
                existing.add(meta)
            }

            if (finalServer.isCurrent || existing.size == 1) {
                preferences[CURRENT_SERVER_ID_KEY] = finalServer.id
            }

            preferences[SERVERS_JSON_KEY] = gson.toJson(existing)
        }
        return finalServer
    }

    suspend fun selectServer(serverId: String) {
        context.serverDataStore.edit { preferences ->
            preferences[CURRENT_SERVER_ID_KEY] = serverId
            val json = preferences[SERVERS_JSON_KEY]
            if (!json.isNullOrBlank()) {
                val type = object : TypeToken<List<ServerConfigMetadata>>() {}.type
                val existing: MutableList<ServerConfigMetadata> = try {
                    gson.fromJson(json, type) ?: mutableListOf()
                } catch (e: Exception) { mutableListOf() }

                for (i in existing.indices) {
                    existing[i] = existing[i].copy(isCurrent = (existing[i].id == serverId))
                }
                preferences[SERVERS_JSON_KEY] = gson.toJson(existing)
            }
        }
    }


    suspend fun deleteServer(serverId: String) {
        encryptedKeyStorage.removeApiKey(serverId)
        context.serverDataStore.edit { preferences ->
            val json = preferences[SERVERS_JSON_KEY]
            if (!json.isNullOrBlank()) {
                val type = object : TypeToken<List<ServerConfigMetadata>>() {}.type
                val existing: MutableList<ServerConfigMetadata> = try {
                    gson.fromJson(json, type) ?: mutableListOf()
                } catch (e: Exception) { mutableListOf() }
                
                existing.removeAll { it.id == serverId }
                preferences[SERVERS_JSON_KEY] = gson.toJson(existing)

                if (preferences[CURRENT_SERVER_ID_KEY] == serverId) {
                    val next = existing.firstOrNull()
                    if (next != null) {
                        preferences[CURRENT_SERVER_ID_KEY] = next.id
                    } else {
                        preferences.remove(CURRENT_SERVER_ID_KEY)
                    }
                }
            }
        }
    }

    suspend fun clearAll() {
        encryptedKeyStorage.clearAll()
        context.serverDataStore.edit { preferences ->
            preferences.clear()
        }
    }

    private fun sanitizeUrl(rawUrl: String): String {
        var trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return SettingsManager.DEFAULT_SERVER_URL

        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            trimmed = "https://$trimmed"
        }

        while (trimmed.endsWith("/")) {
            trimmed = trimmed.dropLast(1)
        }

        if (trimmed.endsWith("/api/v1")) {
            trimmed = trimmed.substring(0, trimmed.length - 7)
        }

        while (trimmed.endsWith("/")) {
            trimmed = trimmed.dropLast(1)
        }

        return "$trimmed/"
    }

}
