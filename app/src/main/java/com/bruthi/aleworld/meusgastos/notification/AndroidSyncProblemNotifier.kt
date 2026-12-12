package com.bruthi.aleworld.meusgastos.notification

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.bruthi.aleworld.meusgastos.R
import com.bruthi.aleworld.meusgastos.core.data.domain.service.SyncProblemNotifier
import com.bruthi.aleworld.meusgastos.core.model.AppError
import com.bruthi.aleworld.meusgastos.core.ui.R as UiR
import com.bruthi.aleworld.meusgastos.core.ui.text.asString
import com.bruthi.aleworld.meusgastos.core.ui.text.toUiText
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Notificação de que a planilha recusou uma operação da fila (ex.: ressarcimento cuja
 * linha não existe mais). Tocar nela abre o app. Sem a permissão de notificações
 * (Android 13+), nada aparece; o aviso da "Listar" mostra o mesmo motivo.
 */
@Singleton
class AndroidSyncProblemNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) : SyncProblemNotifier {

    @SuppressLint("MissingPermission") // Conferida por areNotificationsEnabled().
    override fun notifyRejected(error: AppError) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        createChannel()

        val message = error.toUiText().asString(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_sync_problem)
            .setContentTitle(context.getString(UiR.string.notification_sync_rejected_title))
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openAppIntent())
            .build()
        try {
            // Um id por aviso, para um não apagar o outro.
            manager.notify(NOTIFICATION_TAG, System.currentTimeMillis().toInt(), notification)
        } catch (e: SecurityException) {
            // Permissão retirada entre a conferência e o aviso: só não avisa.
        }
    }

    private fun openAppIntent(): PendingIntent? {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP) }
            ?: return null
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(UiR.string.notification_channel_sync),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = context.getString(UiR.string.notification_channel_sync_description) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private companion object {
        const val CHANNEL_ID = "sync_problems"
        const val NOTIFICATION_TAG = "sync_problem"
    }
}
