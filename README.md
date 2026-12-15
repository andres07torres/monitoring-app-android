<div align="center">

# 📱 InfraMonitor — Aplicación Móvil Android

**Monitoreo de infraestructura, orquestación Docker, seguridad biométrica y alertas en tiempo real.**

[![Estado](https://img.shields.io/badge/Estado-Completado-10B981?style=for-the-badge&logo=android&logoColor=white)](https://github.com/andres07torres/monitoring-app-android)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2+-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Zero Trust](https://img.shields.io/badge/Zero_Trust-Cloudflare_/_Tailscale-F38020?style=for-the-badge&logo=cloudflare&logoColor=white)](#-conexión-segura-y-zero-trust)
[![Freemium](https://img.shields.io/badge/Licencia-Open_Core_/_Freemium-6366F1?style=for-the-badge&logo=googleplay&logoColor=white)](#-modelo-freemium--pro)

*La interfaz móvil avanzada para conectarse con el [Agente Orquestador API](https://github.com/andres07torres/monitoring-agent-api), permitiendo a administradores de sistemas y DevOps controlar servidores Linux y contenedores Docker en tiempo real.*

[Características](#-características-principales) •
[Arquitectura](#-arquitectura-del-sistema) •
[Módulos](#-módulos-del-sistema) •
[Modelo Freemium](#-modelo-freemium--pro) •
[Instalación](#-instalación-y-compilación)

</div>

---

## ✨ Características Principales

| Área | Capacidades |
| :--- | :--- |
| 📊 **Dashboard en Tiempo Real** | Lectura instantánea de CPU, memoria RAM y almacenamiento con barras de progreso estilizadas e integración WebSocket WSS. |
| 🖥️ **Arquitectura Multi-Servidor** | Almacena y gestiona múltiples nodos (Producción, Staging, Homelab) con cambio dinámico en 0 ms desde el TopAppBar. |
| 🔑 **Almacenamiento Cifrado** | Claves de API (`X-API-Key`) resguardadas mediante `EncryptedSharedPreferences` y Android Keystore (AES-256 GCM). |
| 📱 **Onboarding con Código QR** | Escáner integrado (`CameraX` + `ML Kit`) para autocompletar la dirección del servidor y credenciales escaneando el QR de la terminal. |
| 🗄️ **Categorización de Servicios** | Detección e inferencia automática de categorías (Bases de Datos, Películas/Media, Nube/Archivos, Servidores Web, Aplicaciones). |
| 🔐 **Seguridad Biométrica** | Autenticación previa mediante `BiometricPrompt` (Huella o PIN del dispositivo) antes de ejecutar acciones destructivas (apagar, reiniciar, prune, eliminar contenedores). |
| 🔔 **Notificaciones Push y Fallback** | Integración con `Firebase Cloud Messaging (FCM)` para alertas instantáneas y respaldo periódico con `WorkManager`. |
| 💳 **Modelo Freemium / Pro** | Capa desacoplada `EntitlementManager` y `BillingRepository` lista para Google Play Billing con soporte de toggle Debug. |

---

## 🏗️ Arquitectura del Sistema

```mermaid
flowchart TD
    subgraph App["📱 InfraMonitor Android (Material 3 + Jetpack Compose)"]
        UI["UI Layer<br/>(Dashboard, Containers, Logs, Alerts, Diagnostics)"]
        VM["ViewModel Layer<br/>(StateFlow & Coroutines)"]
        MGR["ServerManager & EntitlementManager"]
        SEC["EncryptedKeyStorage<br/>(Android Keystore AES-256)"]
        NET["RetrofitClient & WebSocketManager<br/>(OkHttp WSS)"]
        UI <--> VM
        VM <--> MGR
        MGR <--> SEC
        VM <--> NET
    end

    subgraph Red["🛡️ Capa Zero Trust & Transporte"]
        TUNNEL["HTTPS / WSS<br/>(Cloudflare Tunnel, Tailscale, LAN)"]
    end

    subgraph Backend["⚙️ InfraMonitor Agent API (FastAPI :8001)"]
        AGENT["FastAPI Orchestrator<br/>(Docker SDK & System Telemetry)"]
    end

    NET <-->|REST & WSS| TUNNEL
    TUNNEL <-->|Puerto 8001| AGENT
```

---

## 🔄 Flujo de Vinculación con Código QR

```mermaid
sequenceDiagram
    autonumber
    actor Admin as Administrador
    participant Agent as Agent API (Servidor)
    participant App as App Móvil (CameraX)
    participant Keystore as Android Keystore

    Admin->>Agent: Ejecuta agente (Docker / Bash)
    Agent-->>Admin: Muestra Código QR ASCII en terminal
    Admin->>App: Toca 'Escanear Código QR'
    App->>App: Captura JSON {"id", "name", "url", "api_key"}
    App->>Agent: GET /api/v1/auth/verify (Header: X-API-Key)
    Agent-->>App: 200 OK { authenticated: true }
    App->>Keystore: Guarda API Key cifrada (AES-256 GCM)
    App->>Agent: WSS /ws/v1/system/stream
    Agent-->>App: Transmisión de métricas en tiempo real
```

---

## 📂 Módulos del Sistema

```text
app/src/main/java/com/example/inframonitor/
├── data/
│   ├── billing/        # EntitlementManager & BillingRepository (Free vs Pro)
│   ├── models/         # DTOs (ServerConfig, ContainerResponse, SystemStats)
│   ├── network/        # RetrofitClient, ServerApi, WebSocketManager
│   ├── security/       # EncryptedKeyStorage (EncryptedSharedPreferences)
│   └── ServerManager   # Persistencia multi-servidor y migración
├── notifications/      # InfraFirebaseMessagingService (FCM Push Alerts)
├── ui/
│   ├── components/     # Componentes reusables (SkeletonLoaders, PaywallDialog, QRScanner)
│   ├── screens/        # Dashboard, Containers, Logs, Alerts, Diagnostics, Connection
│   └── theme/          # Sistema de diseño SaaS (Colores, Tipografía, M3)
├── utils/              # BiometricAuthManager, NetworkErrorMapper, QRServerParser
├── viewmodel/          # ViewModels por pantalla (Dashboard, Containers, Connection, etc.)
└── worker/             # AlertWorker (WorkManager para respaldos en segundo plano)
```

---

## 💎 Modelo Freemium / Pro

InfraMonitor está diseñado bajo un modelo Open Core con separación clara de capacidades:

| Función | Plan Free 🆓 | Plan Pro 💎 |
| :--- | :---: | :---: |
| **Servidores Guardados** | 1 Servidor | Ilimitados |
| **Dashboard en Tiempo Real** | ✅ | ✅ |
| **Gestión de Contenedores y Logs** | ✅ | ✅ |
| **Terminal Remota Interactiva** | ❌ | ✅ |
| **Bloqueo Biométrico en Acciones Críticas** | ❌ | ✅ |
| **Limpieza Docker (Prune) & Eliminación** | ❌ | ✅ |
| **Alertas Push Instantáneas (FCM)** | ❌ | ✅ |

---

## 🛠️ Stack Tecnológico

| Tecnología | Descripción |
| :--- | :--- |
| ![Kotlin](https://img.shields.io/badge/-Kotlin_2.2-7F52FF?style=flat-square&logo=kotlin&logoColor=white) | Lenguaje de desarrollo Android moderno |
| ![Compose](https://img.shields.io/badge/-Jetpack_Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white) | Declarative UI Toolkit |
| ![Material3](https://img.shields.io/badge/-Material_3-757575?style=flat-square&logo=materialdesign&logoColor=white) | Sistema de diseño M3 |
| ![Retrofit](https://img.shields.io/badge/-Retrofit_2.11-black?style=flat-square) | Cliente REST HTTP asíncrono |
| ![CameraX](https://img.shields.io/badge/-CameraX_1.4-4285F4?style=flat-square) | Lector de cámara para QR |
| ![MLKit](https://img.shields.io/badge/-ML_Kit_17.3-4285F4?style=flat-square) | Escáner de código de barras ML Kit |
| ![Biometric](https://img.shields.io/badge/-Android_Biometric-10B981?style=flat-square) | Autenticación por Huella/PIN |

---

## ⚙️ Instalación y Compilación

1. Clona el repositorio:
   ```bash
   git clone https://github.com/andres07torres/monitoring-app-android.git
   ```
2. Abre el proyecto en **Android Studio Ladybug (2024.2.1+)** o superior.
3. Ejecuta la compilación con Gradle:
   ```bash
   ./gradlew assembleDebug
   ```

---

<div align="center">
Desarrollado con ❤️ para llevar el control de tu infraestructura en el bolsillo.
</div>
