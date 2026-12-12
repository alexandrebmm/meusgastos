package com.bruthi.aleworld.meusgastos.feature.add.data.recurring

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.bruthi.aleworld.meusgastos.core.ui.R as UiR
import com.bruthi.aleworld.meusgastos.feature.add.R
import com.bruthi.aleworld.meusgastos.feature.add.domain.model.RecurringExpense
import com.bruthi.aleworld.meusgastos.feature.add.domain.repository.RecurringPrefillRequests
import dagger.hilt.android.qualifiers.ApplicationContext
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Notificações dos gastos recorrentes, no canal "Gastos recorrentes":
 * - lançado: avisa que o gasto foi gravado; o toque abre o app;
 * - lembrete: o toque abre "Adicionar" já preenchido com o gasto (ver
 *   [RecurringPrefillRequests.EXTRA_RECURRING_EXPENSE_ID]).
 * Sem a permissão de notificações (Android 13+), nada aparece; os gastos automáticos são
 * lançados mesmo assim.
 */
@Singleton
class RecurringExpenseNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    fun notifyLaunched(recurring: RecurringExpense) {
        notify(
            recurring = recurring,
            title = context.getString(UiR.string.notification_recurring_launched, recurring.place),
            text = listOfNotNull(recurring.amount?.toEuroText(), recurring.description).joinToString(" · "),
            withPrefill = false,
        )
    }

    fun notifyReminder(recurring: RecurringExpense) {
        notify(
            recurring = recurring,
            title = context.getString(UiR.string.notification_recurring_reminder, recurring.place),
            text = listOfNotNull(
                recurring.amount?.toEuroText(),
                context.getString(UiR.string.notification_recurring_tap_to_add),
            ).joinToString(" · "),
            withPrefill = true,
        )
    }

    @SuppressLint("MissingPermission") // Conferida por areNotificationsEnabled().
    private fun notify(recurring: RecurringExpense, title: String, text: String, withPrefill: Boolean) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        createChannel()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_recurring)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openAppIntent(recurring.id, withPrefill))
            .build()
        try {
            manager.notify(NOTIFICATION_TAG, recurring.id.toInt(), notification)
        } catch (e: SecurityException) {
            // Permissão retirada entre a conferência e o aviso: só não avisa.
        }
    }

    private fun openAppIntent(recurringId: Long, withPrefill: Boolean): PendingIntent? {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                if (withPrefill) putExtra(RecurringPrefillRequests.EXTRA_RECURRING_EXPENSE_ID, recurringId)
            }
            ?: return null
        return PendingIntent.getActivity(
            context,
            // Um requestCode por gasto (e por tipo), para os extras não se misturarem.
            recurringId.toInt() * 2 + if (withPrefill) 1 else 0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(UiR.string.notification_channel_recurring),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = context.getString(UiR.string.notification_channel_recurring_description) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun BigDecimal.toEuroText(): String =
        "€ " + DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale("pt", "BR"))).format(this)

    private companion object {
        const val CHANNEL_ID = "recurring_expenses"
        const val NOTIFICATION_TAG = "recurring_expense"
    }
}
