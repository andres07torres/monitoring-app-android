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
    val computedCategory: String
        get() {
            if (!category.isNullOrBlank()) return category.uppercase()
            val text = "$name ${image ?: ""}".lowercase()
            return when {
                listOf("mysql", "mariadb", "postgres", "postgresql", "pgsql", "redis", "valkey", "mongo", "mongodb", "elasticsearch", "sqlite", "clickhouse", "cockroach", "cassandra", "meilisearch", "neo4j", "memcached", "supabase", "pocketbase", "-db", "_db", "db-", "db_").any { text.contains(it) } -> "DATABASE"
                listOf("plex", "jellyfin", "emby", "radarr", "sonarr", "lidarr", "bazarr", "prowlarr", "tautulli", "overseerr", "jellyseerr", "transmission", "qbittorrent", "deluge", "sabnzbd", "rtorrent", "stremio", "navidrome", "airsonic", "movie").any { text.contains(it) } -> "MEDIA"
                listOf("nextcloud", "owncloud", "seafile", "minio", "syncthing", "rclone", "duplicati", "s3", "filebrowser", "samba", "immich", "photoprism", "drive", "cloud").any { text.contains(it) } -> "CLOUD"
                listOf("nginx", "apache", "caddy", "traefik", "cloudflare", "cloudflared", "npm", "nginx-proxy-manager", "haproxy", "envoy", "wordpress", "ghost", "drupal", "joomla", "hugo", "astro", "-web", "_web", "web-", "web_").any { text.contains(it) } -> "WEB"
                listOf("portainer", "grafana", "prometheus", "uptime-kuma", "vaultwarden", "bitwarden", "home-assistant", "homeassistant", "pihole", "adguard", "n8n", "nocodb", "node-red", "metabase", "inframonitor", "jenkins", "gitlab", "gitea", "-app", "_app", "app-", "app_").any { text.contains(it) } -> "APP"
                else -> "OTHER"
            }
        }

    val displayCategoryLabel: String
        get() {
            if (!category_label.isNullOrBlank()) return category_label
            return when (computedCategory) {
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
