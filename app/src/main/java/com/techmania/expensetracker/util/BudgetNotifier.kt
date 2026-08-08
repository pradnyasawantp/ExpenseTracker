package com.techmania.expensetracker.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.techmania.expensetracker.R

object BudgetNotifier {

    private const val CHANNEL_ID = "budget_alerts"
    private const val CHANNEL_NAME = "Budget Alerts"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Alerts when you approach or exceed a category budget"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    /**
     * Fires a budget threshold notification using the custom RemoteViews layout
     * (res/layout/notification_budget_alert.xml). percentUsed drives whether this
     * is an "80% used" nudge or a "budget exceeded" alert.
     */
    fun notifyBudgetThreshold(
        context: Context,
        category: String,
        percentUsed: Int,
        limit: Double
    ) {
        ensureChannel(context)

        val title = if (percentUsed >= 100) {
            context.getString(R.string.budget_alert_100, category)
        } else {
            context.getString(R.string.budget_alert_80, category)
        }

        val body = "₹%.0f monthly limit \u2014 %d%% used".format(limit, percentUsed)

        val collapsedView = RemoteViews(context.packageName, R.layout.notification_budget_alert).apply {
            setTextViewText(R.id.notification_title, title)
            setTextViewText(R.id.notification_body, body)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setCustomContentView(collapsedView)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        // Stable-ish id per category so repeat alerts update rather than stack up
        val notificationId = CHANNEL_ID.hashCode() + category.hashCode()

        if (androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
        ) {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}
