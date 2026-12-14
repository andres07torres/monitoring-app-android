package com.example.inframonitor.data.models

import java.util.UUID

data class ServerConfig(
    val id: String = UUID.randomUUID().toString(),
    val alias: String,
    val url: String,
    val apiKey: String = "",
    val lastSeen: Long = System.currentTimeMillis(),
    val isCurrent: Boolean = false
)
