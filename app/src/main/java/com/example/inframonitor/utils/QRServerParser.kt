package com.example.inframonitor.utils

import com.example.inframonitor.data.models.ServerConfig
import com.google.gson.Gson
import com.google.gson.JsonObject
import java.util.UUID

object QRServerParser {
    fun parse(qrContent: String): ServerConfig? {
        return try {
            val json = Gson().fromJson(qrContent.trim(), JsonObject::class.java) ?: return null
            val id = json.get("id")?.asString?.ifBlank { null } ?: UUID.randomUUID().toString()
            val name = json.get("name")?.asString?.ifBlank { null }
                ?: json.get("alias")?.asString?.ifBlank { null }
                ?: "Servidor Escaneado"
            val url = json.get("url")?.asString ?: return null
            val apiKey = json.get("api_key")?.asString
                ?: json.get("apiKey")?.asString
                ?: ""

            ServerConfig(
                id = id,
                alias = name,
                url = url,
                apiKey = apiKey
            )
        } catch (e: Exception) {
            null
        }
    }
}
