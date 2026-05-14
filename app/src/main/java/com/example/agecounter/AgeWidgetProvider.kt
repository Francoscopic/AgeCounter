package com.example.agecounter

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.content.ContextCompat

class AgeWidgetProvider : AppWidgetProvider() {
    companion object {
        const val ACTION_UPDATE_WIDGET = "com.example.agelivecalculator.UPDATE_WIDGET"
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)

        // Start the update service
        val intent = Intent(context, WidgetUpdateService::class.java)
        ContextCompat.startForegroundService(context, intent)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        // Start widget update service when first widget is created
        val intent = Intent(context, WidgetUpdateService::class.java)
        ContextCompat.startForegroundService(context, intent)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        // Stop service when all widgets are removed
        val intent = Intent(context, WidgetUpdateService::class.java)
        context.stopService(intent)
    }

    fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val sharedPreferences = context.getSharedPreferences("AgeCalculator", Context.MODE_PRIVATE)
        val dobString = sharedPreferences.getString("dateOfBirth", null)

        val views = RemoteViews(context.packageName, R.layout.widget_age)

        if (dobString != null) {
            val age = AgeCalculator.calculateAge(dobString)
            views.setTextViewText(R.id.widgetAgeText, String.format("%.9f", age))
        } else {
            views.setTextViewText(R.id.widgetAgeText, "Set DOB")
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
