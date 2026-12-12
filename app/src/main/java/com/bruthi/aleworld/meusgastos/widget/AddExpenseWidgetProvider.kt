package com.bruthi.aleworld.meusgastos.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.bruthi.aleworld.meusgastos.MainActivity
import com.bruthi.aleworld.meusgastos.R

/**
 * Widget "Novo gasto" da tela inicial: um bloco 1x1 com "+" que abre o app direto em
 * "Adicionar" ([MainActivity.ACTION_ADD_EXPENSE]). Não mostra dados, então não precisa se
 * atualizar; [onUpdate] só liga o toque.
 */
class AddExpenseWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = RemoteViews(context.packageName, R.layout.widget_add_expense).apply {
            setOnClickPendingIntent(R.id.widget_add_expense_root, openAddExpenseIntent(context))
        }
        appWidgetManager.updateAppWidget(appWidgetIds, views)
    }

    private fun openAddExpenseIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .setAction(MainActivity.ACTION_ADD_EXPENSE)
            .addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
