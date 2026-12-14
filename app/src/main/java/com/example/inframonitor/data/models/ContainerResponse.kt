package com.example.inframonitor.data.models

data class ContainerResponse(
    val id: String,
    val name: String,
    val status: String,
    val cpu_usage: Double? = null,
    val ram_usage: Double? = null,
    val image: String? = null,
    val category: String? = null,
    val category_label: String? = null,
    val category_icon: String? = null
) {
    val displayCategoryLabel: String
        get() {
            if (!category_label.isNullOrBlank()) return category_label
            val cat = category?.uppercase() ?: ""
            return when (cat) {
                "DATABASE" -> "Bases de Datos"
                "MEDIA" -> "Películas y Media"
                "CLOUD" -> "Nube y Archivos"
                "WEB" -> "Servidores Web"
                "APP" -> "Aplicaciones Web"
                else -> "Otros Servicios"
            }
        }

    val isPaused: Boolean
        get() {
            val s = status.lowercase().trim()
            return s == "paused" || s.contains("paused")
        }

    val isRunning: Boolean
        get() {
            val s = status.lowercase().trim()
            return (s == "running" || s.startsWith("up")) && !isPaused
        }

    val isExited: Boolean
        get() {
            val s = status.lowercase().trim()
            return s == "exited" || s.startsWith("exited") || s.startsWith("stopped")
        }
}

data class HistoryPoint(
    val timestamp: Long,
    val cpu: Double,
    val ram: Double
)

data class SystemStatsResponse(
    val server_id: String? = null,
    val server_name: String? = null,
    val cpu_percent: Double,
    val cpu_cores: Int? = null,
    val cpu_frequency: Double? = null,
    val ram_percent: Double,
    val ram_used_gb: Double,
    val ram_total_gb: Double,
    val disk_percent: Double? = null,
    val disk_used_gb: Double? = null,
    val disk_total_gb: Double? = null,
    val os: String? = null,
    val architecture: String? = null,
    val uptime: String? = null,
    val protected_ports: String? = null,
    val zero_trust_tunnel: String? = null
)


// Tarea 2: Logs como lista de Strings
data class ContainerLogsResponse(
    val logs: List<String>
)

// Tarea 1: Modelo exacto de Alerta según JSON recibido
data class AlertResponse(
    val id: String,
    val severity: String,
    val message: String,
    val timestamp: String? = null
)
