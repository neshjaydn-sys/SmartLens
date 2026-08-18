package com.smartlens.data.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import androidx.core.app.NotificationCompat
import com.smartlens.MainActivity
import com.smartlens.R
import com.smartlens.core.common.UiState
import com.smartlens.domain.models.RiskLevel
import com.smartlens.domain.repository.ShieldRepository
import com.smartlens.domain.usecases.AnalyzeSmsUseCase
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SmsReceiver : BroadcastReceiver() {

    @Inject
    lateinit var analyzeSmsUseCase: AnalyzeSmsUseCase

    @Inject
    lateinit var shieldRepository: ShieldRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        scope.launch {
            if (!shieldRepository.isSmsShieldEnabled().first()) return@launch

            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (sms in messages) {
                val sender = sms.displayOriginatingAddress ?: "Unknown"
                val body = sms.displayMessageBody ?: continue

                analyzeSmsUseCase(sender, body).collect { state ->
                    if (state is UiState.Success) {
                        val result = state.data
                        if (result.riskLevel == RiskLevel.HIGH_RISK || result.riskLevel == RiskLevel.CRITICAL) {
                            showThreatNotification(context, sender, result.id)
                        }
                    }
                }
            }
        }
    }

    private fun showThreatNotification(context: Context, sender: String, scanId: Long) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "security_alerts"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("scanId", scanId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(context.getString(R.string.notif_threat_title))
            .setContentText("${context.getString(R.string.notif_threat_desc)} Sender: $sender")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            notificationManager.notify(scanId.toInt(), notification)
        } catch (e: SecurityException) {
            // Permission missing
        }
    }
}
