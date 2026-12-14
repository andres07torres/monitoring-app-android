package com.example.inframonitor.data.billing

import android.app.Activity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SubscriptionStatus {
    FREE,
    PRO_SUBSCRIBED
}

class BillingRepository {
    private val _status = MutableStateFlow(SubscriptionStatus.FREE)
    val status: Flow<SubscriptionStatus> = _status.asStateFlow()

    // Preparado para conectar Google Play Billing Client (PBL v7)
    fun launchBillingFlow(activity: Activity) {
        // En un entorno de producción, invoca billingClient.launchBillingFlow(activity, flowParams)
    }

    fun setMockProStatus(isPro: Boolean) {
        _status.value = if (isPro) SubscriptionStatus.PRO_SUBSCRIBED else SubscriptionStatus.FREE
    }
}
