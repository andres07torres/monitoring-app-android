package com.example.inframonitor.notifications

import android.util.Log
import com.example.inframonitor.utils.NotificationHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class InfraFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "InfraFCMService"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Nuevo FCM Token recibido: $token")
        // En producción, enviar este token al agente/Push Gateway en el plan Pro
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "Mensaje FCM recibido de: ${remoteMessage.from}")

        val title = remoteMessage.notification?.title 
            ?: remoteMessage.data["title"] 
            ?: remoteMessage.data["server_name"] 
            ?: "Alerta InfraMonitor"

        val body = remoteMessage.notification?.body 
            ?: remoteMessage.data["message"] 
            ?: remoteMessage.data["body"] 
            ?: "Alerta de sistema recibida"

        val notificationHelper = NotificationHelper(applicationContext)
        notificationHelper.showNotification(title, body)
    }
}
