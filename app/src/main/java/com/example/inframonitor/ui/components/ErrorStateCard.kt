package com.example.inframonitor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.inframonitor.ui.theme.Error
import com.example.inframonitor.ui.theme.Primary
import com.example.inframonitor.ui.theme.Surface
import com.example.inframonitor.ui.theme.TextPrimary
import com.example.inframonitor.ui.theme.TextSecondary
import com.example.inframonitor.ui.theme.Warning

@Composable
fun ErrorStateCard(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOfflineOrPowerOff = message.contains("apagado", ignoreCase = true) ||
            message.contains("530", ignoreCase = true) ||
            message.contains("521", ignoreCase = true) ||
            message.contains("522", ignoreCase = true) ||
            message.contains("523", ignoreCase = true) ||
            message.contains("502", ignoreCase = true) ||
            message.contains("503", ignoreCase = true) ||
            message.contains("inalcanzable", ignoreCase = true) ||
            message.contains("conexión", ignoreCase = true)

    val cardTitle = if (isOfflineOrPowerOff) "Servidor Fuera de Línea" else "Error de Servidor"
    val cardIcon = if (isOfflineOrPowerOff) Icons.Default.AccessTime else Icons.Default.CloudOff
    val displayMessage = if (isOfflineOrPowerOff) {
        "El servidor se encuentra apagado, reiniciando o fuera de línea. Por favor espera unos momentos a que vuelva a estar disponible e intenta nuevamente."
    } else {
        message
    }

    Card(
        modifier = modifier
            .padding(24.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = CardDefaults.outlinedCardBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(if (isOfflineOrPowerOff) Warning.copy(alpha = 0.15f) else Error.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = cardIcon,
                    contentDescription = null,
                    tint = if (isOfflineOrPowerOff) Warning else Error,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = cardTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = displayMessage,
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Reintentar Conexión",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
